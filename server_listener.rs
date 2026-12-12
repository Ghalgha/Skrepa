use std::collections::HashMap;
use std::io;
use std::net::{SocketAddr, UdpSocket};
use std::sync::atomic::{AtomicBool, AtomicUsize, Ordering};
use std::sync::{Arc, Mutex, OnceLock, Weak, mpsc};
use std::ops::Deref;
use std::thread::{self, JoinHandle};
use std::time::{Duration, Instant};

use crate::credential_connections::CredentialConnection;
use crate::server_obfs::WrapPacketSession;
use crate::wrap_key_store::WrapKeyStore;

static WRAP_PACKET_POOL: OnceLock<Mutex<Vec<Vec<u8>>>> = OnceLock::new();

struct PooledPacket(Vec<u8>);

impl PooledPacket {
    fn receive_buffer() -> Vec<u8> {
        let mut buffer = WRAP_PACKET_POOL
            .get_or_init(|| Mutex::new(Vec::new()))
            .lock().unwrap()
            .pop().unwrap_or_default();
        if buffer.capacity() < 8192 {
            buffer.reserve(8192 - buffer.capacity());
        }
        buffer.resize(8192, 0);
        buffer
    }

    fn queued_size(&self) -> usize {
        self.0.capacity() + 2
    }
}

impl Deref for PooledPacket {
    type Target = [u8];
    fn deref(&self) -> &Self::Target { &self.0 }
}

impl Drop for PooledPacket {
    fn drop(&mut self) {
        self.0.clear();
        let mut pool = WRAP_PACKET_POOL
            .get_or_init(|| Mutex::new(Vec::new()))
            .lock().unwrap();
        if pool.len() < 256 {
            pool.push(std::mem::take(&mut self.0));
        }
    }
}

enum IncomingMessage {
    Packet(PooledPacket),
    NetworkError(io::ErrorKind, String),
    DeadlineChanged,
}

pub struct WrappedPacketConnection {
    socket: Mutex<Option<Arc<UdpSocket>>>,
    session: Mutex<WrapPacketSession>,
    outgoing: Mutex<Vec<u8>>,
    incoming: Mutex<mpsc::Receiver<IncomingMessage>>,
    incoming_tx: Mutex<Option<mpsc::Sender<IncomingMessage>>>,
    incoming_size: AtomicUsize,
    keys: &'static WrapKeyStore,
    listener: String,
    remote: SocketAddr,
    local: SocketAddr,
    read_deadline: Mutex<Option<Instant>>,
    write_deadline: Mutex<Option<Instant>>,
    closed: AtomicBool,
    auth_log: AtomicBool,
    peers: Weak<Mutex<HashMap<SocketAddr, Arc<WrappedPacketConnection>>>>,
    accepting: Arc<AtomicBool>,
    listener_thread: Arc<Mutex<Option<JoinHandle<()>>>>,
}

impl WrappedPacketConnection {
    fn new(
        socket: Arc<UdpSocket>,
        session: WrapPacketSession,
        incoming: mpsc::Receiver<IncomingMessage>,
        incoming_tx: mpsc::Sender<IncomingMessage>,
        keys: &'static WrapKeyStore,
        listener: String,
        peers: Weak<Mutex<HashMap<SocketAddr, Arc<WrappedPacketConnection>>>>,
        accepting: Arc<AtomicBool>,
        listener_thread: Arc<Mutex<Option<JoinHandle<()>>>>,
        remote: SocketAddr,
        local: SocketAddr,
    ) -> Self {
        Self {
            socket: Mutex::new(Some(socket)),
            session: Mutex::new(session),
            outgoing: Mutex::new(Vec::with_capacity(1800)),
            incoming: Mutex::new(incoming),
            incoming_tx: Mutex::new(Some(incoming_tx)),
            incoming_size: AtomicUsize::new(0),
            keys,
            listener,
            remote,
            local,
            read_deadline: Mutex::new(None),
            write_deadline: Mutex::new(None),
            closed: AtomicBool::new(false),
            auth_log: AtomicBool::new(false),
            peers,
            accepting,
            listener_thread,
        }
    }

    pub fn remote_addr(&self) -> SocketAddr {
        self.remote
    }
}

impl crate::server_connections::PacketConnection for WrappedPacketConnection {
    fn read_from(&self, buffer: &mut [u8]) -> io::Result<(usize, SocketAddr)> {
        let packet = loop {
            let deadline = *self.read_deadline.lock().unwrap();
            if deadline.is_some_and(|deadline| Instant::now() >= deadline) {
                return Err(io::Error::new(
                    io::ErrorKind::TimedOut,
                    "packet read deadline",
                ));
            }
            let message = {
                let receiver = self.incoming.lock().unwrap();
                match deadline {
                    Some(deadline) => {
                        let timeout = deadline.saturating_duration_since(Instant::now());
                        receiver.recv_timeout(timeout).map_err(|error| match error {
                            mpsc::RecvTimeoutError::Timeout => io::Error::new(
                                io::ErrorKind::TimedOut,
                                "packet read deadline",
                            ),
                            mpsc::RecvTimeoutError::Disconnected => {
                                crate::server_connections::network_read_error(
                                    io::ErrorKind::UnexpectedEof,
                                    "packet connection closed",
                                )
                            },
                        })?
                    }
                    None => receiver.recv().map_err(|_| {
                        crate::server_connections::network_read_error(
                            io::ErrorKind::UnexpectedEof,
                            "packet connection closed",
                        )
                    })?,
                }
            };
            match message {
                IncomingMessage::Packet(packet) => {
                    self.incoming_size.fetch_sub(packet.queued_size(), Ordering::AcqRel);
                    break packet;
                }
                IncomingMessage::NetworkError(kind, message) => {
                    return Err(crate::server_connections::network_read_error(kind, message));
                }
                IncomingMessage::DeadlineChanged => continue,
            }
        };

        // Pion's packetio.Buffer.Read discards a datagram and returns
        // io.ErrShortBuffer when the destination is smaller than the packet.
        if packet.len() > buffer.len().saturating_add(128) {
            return Err(io::Error::new(
                io::ErrorKind::InvalidData,
                "packet read buffer too small",
            ));
        }

        let mut session = self.session.lock().unwrap();
        if !session.is_selected() {
            match self.keys.unwrap(&packet, buffer) {
                Ok((mut key, key_id, size)) => {
                    if let Some(request) =
                        crate::server_netdiag::parse_diag_request(&buffer[..size])
                    {
                        if let Some(reply) = crate::server_netdiag::server_diag().answer_diag_probe_with_info(
                            &self.listener,
                            &packet,
                            &request,
                            &key,
                            &key_id,
                            &self.remote.to_string(),
                        ) {
                            if let Some(socket) = self.socket.lock().unwrap().as_ref() {
                                if socket.send_to(&reply.packet, self.remote).is_ok() {
                                    crate::server_netdiag::server_diag().note_probe(
                                        &self.listener, &self.remote.to_string(), &reply.key_kind,
                                        &reply.status, reply.reply_len,
                                    );
                                }
                            }
                        }
                        crate::wrap_key_store::zero_bytes(&mut key);
                        return Err(io::Error::new(
                            io::ErrorKind::InvalidData,
                            "diagnostic probe",
                        ));
                    }

                    let size = session.read_first_packet(
                        key,
                        key_id,
                        &packet,
                        size,
                        &self.local.to_string(),
                        &self.remote.to_string(),
                    ).map_err(|error| io::Error::new(io::ErrorKind::InvalidData, error))?;
                    if self.auth_log.compare_exchange(
                        false, true, Ordering::AcqRel, Ordering::Acquire,
                    ).is_ok() {
                        crate::server_log!(
                            "[WRAP] OK: ключ выбран для {} (keys={})",
                            self.remote, self.keys.count()
                        );
                    }
                    return Ok((size, self.remote));
                }
                Err(error) => {
                    match crate::server_netdiag::server_diag().try_diag_key(
                        &self.listener,
                        &packet,
                        &self.remote.to_string(),
                        buffer,
                    ) {
                        crate::server_netdiag::DiagProbeResult::Reply(reply) => {
                            if let Some(socket) = self.socket.lock().unwrap().as_ref() {
                                if socket.send_to(&reply.packet, self.remote).is_ok() {
                                    crate::server_netdiag::server_diag().note_probe(
                                        &self.listener, &self.remote.to_string(), &reply.key_kind,
                                        &reply.status, reply.reply_len,
                                    );
                                }
                            }
                        }
                        crate::server_netdiag::DiagProbeResult::Consumed => {}
                        crate::server_netdiag::DiagProbeResult::NotProbe => {
                            if crate::server_obfs::is_wrapped_rtp_packet(&packet) {
                                crate::server_netdiag::server_diag()
                                    .note_auth_failure(&self.listener, &self.remote.to_string());
                            }
                            if self.auth_log.compare_exchange(
                                false, true, Ordering::AcqRel, Ordering::Acquire,
                            ).is_ok() {
                                crate::server_log!(
                                    "[WRAP] Отказ: RTP AEAD auth failed from {} (keys={})",
                                    self.remote, self.keys.count()
                                );
                            }
                        }
                    }
                    return Err(io::Error::new(io::ErrorKind::InvalidData, error));
                }
            }
        }

        let previous_key_id = session.key_id().to_owned();
        let size = session.read_packet(
            self.keys,
            &packet,
            buffer,
            &self.local.to_string(),
            &self.remote.to_string(),
        ).map_err(|error| io::Error::new(io::ErrorKind::InvalidData, error))?;
        if session.key_id() != previous_key_id {
            crate::server_log!(
                "[WRAP] Обновлен ключ на лету для {} (пароль изменился/обновился)",
                self.remote
            );
        }

        Ok((size, self.remote))
    }

    fn write_to(&self, buffer: &[u8], address: SocketAddr) -> io::Result<usize> {
        if self.write_deadline.lock().unwrap().is_some_and(|deadline| Instant::now() >= deadline) {
            return Err(io::Error::new(io::ErrorKind::TimedOut, "packet write deadline"));
        }
        let mut session = self.session.lock().unwrap();
        let mut wrapped = self.outgoing.lock().unwrap();
        session.write_packet_into(buffer, &mut wrapped)
            .map_err(|error| io::Error::new(io::ErrorKind::InvalidData, error))?;
        self.socket.lock().unwrap()
            .as_ref()
            .ok_or_else(|| io::Error::new(io::ErrorKind::NotConnected, "UDP listener closed"))?
            .send_to(&wrapped, address)
            .map(|_| buffer.len())
    }

    fn local_addr(&self) -> io::Result<SocketAddr> {
        Ok(self.local)
    }

    fn set_deadline(&self, deadline: Option<Duration>) -> io::Result<()> {
        let deadline = deadline.map(|value| Instant::now() + value);
        *self.read_deadline.lock().unwrap() = deadline;
        *self.write_deadline.lock().unwrap() = deadline;
        self.notify_deadline_changed();
        Ok(())
    }

    fn set_read_deadline(&self, deadline: Option<Duration>) -> io::Result<()> {
        *self.read_deadline.lock().unwrap() = deadline.map(|value| Instant::now() + value);
        self.notify_deadline_changed();
        Ok(())
    }

    fn set_write_deadline(&self, deadline: Option<Duration>) -> io::Result<()> {
        *self.write_deadline.lock().unwrap() = deadline.map(|value| Instant::now() + value);
        Ok(())
    }

    fn close(&self) {
        if !self.closed.swap(true, Ordering::AcqRel) {
            self.session.lock().unwrap().close();
            self.incoming_tx.lock().unwrap().take();
            self.socket.lock().unwrap().take();
            let last_peer = if let Some(peers) = self.peers.upgrade() {
                let mut peers = peers.lock().unwrap();
                peers.remove(&self.remote);
                peers.is_empty()
            } else {
                false
            };
            if last_peer && !self.accepting.load(Ordering::Acquire) {
                if let Some(thread) = self.listener_thread.lock().unwrap().take() {
                    let _ = thread.join();
                }
            }
        }
    }
}

impl WrappedPacketConnection {
    fn notify_deadline_changed(&self) {
        if let Some(sender) = self.incoming_tx.lock().unwrap().as_ref() {
            let _ = sender.send(IncomingMessage::DeadlineChanged);
        }
    }
}

impl CredentialConnection for WrappedPacketConnection {
    fn close(&self) {
        <Self as crate::server_connections::PacketConnection>::close(self);
    }
}

pub struct WrappedUdpListener {
    accept_rx: Mutex<mpsc::Receiver<(Arc<WrappedPacketConnection>, SocketAddr)>>,
    accepting: Arc<AtomicBool>,
    accept_error: Arc<Mutex<Option<(io::ErrorKind, String)>>>,
    thread: Arc<Mutex<Option<JoinHandle<()>>>>,
    socket: Option<Arc<UdpSocket>>,
    peers: Arc<Mutex<HashMap<SocketAddr, Arc<WrappedPacketConnection>>>>,
    local: SocketAddr,
}

impl WrappedUdpListener {
    pub fn bind(
        name: impl Into<String>,
        address: SocketAddr,
        keys: &'static WrapKeyStore,
    ) -> io::Result<Self> {
        if keys.count() == 0 {
            return Err(io::Error::new(io::ErrorKind::InvalidInput, "wrap: no active keys"));
        }
        let socket = Arc::new(UdpSocket::bind(address)?);
        {
            let socket_ref = socket2::SockRef::from(&*socket);
            let _ = socket_ref.set_recv_buffer_size(8 * 1024 * 1024);
            let _ = socket_ref.set_send_buffer_size(8 * 1024 * 1024);
        }
        socket.set_read_timeout(Some(Duration::from_millis(100)))?;
        let local = socket.local_addr()?;
        let (accept_tx, accept_rx) = mpsc::sync_channel(128);
        let peers: Arc<Mutex<HashMap<SocketAddr, Arc<WrappedPacketConnection>>>> =
            Arc::new(Mutex::new(HashMap::new()));
        let thread_peers = Arc::clone(&peers);
        let accepting = Arc::new(AtomicBool::new(true));
        let thread_accepting = Arc::clone(&accepting);
        let accept_error = Arc::new(Mutex::new(None));
        let thread_accept_error = Arc::clone(&accept_error);
        let thread_socket = Arc::clone(&socket);
        let listener_thread = Arc::new(Mutex::new(None));
        let thread_listener_thread = Arc::clone(&listener_thread);
        let name = name.into();

        let thread = thread::Builder::new()
            .name(format!("wrapped-udp-{name}"))
            .spawn(move || {
                let mut wire = PooledPacket::receive_buffer();

                loop {
                    if !thread_accepting.load(Ordering::Acquire)
                        && thread_peers.lock().unwrap().is_empty()
                    {
                        break;
                    }

                    let (count, remote) = match thread_socket.recv_from(&mut wire) {
                        Ok(value) => value,
                        Err(error) if error.kind() == io::ErrorKind::WouldBlock
                            || error.kind() == io::ErrorKind::TimedOut
                            || error.kind() == io::ErrorKind::Interrupted => continue,
                        Err(error) => {
                            crate::server_log!("[WRAP] UDP receive error on {name}: {error}");
                            let kind = error.kind();
                            let message = error.to_string();
                            *thread_accept_error.lock().unwrap() =
                                Some((kind, message.clone()));
                            for peer in thread_peers.lock().unwrap().values() {
                                if let Some(sender) = peer.incoming_tx.lock().unwrap().as_ref() {
                                    let _ = sender.send(IncomingMessage::NetworkError(
                                        kind,
                                        message.clone(),
                                    ));
                                }
                            }
                            break;
                        }
                    };
                    if count >= 0x10000 {
                        continue;
                    }
                    wire.truncate(count);
                    let packet = PooledPacket(std::mem::replace(&mut wire, PooledPacket::receive_buffer()));

                    let existing = thread_peers.lock().unwrap().get(&remote).cloned();
                    if let Some(peer) = existing {
                        if let Some(sender) = peer.incoming_tx.lock().unwrap().as_ref() {
                            let packet_size = packet.queued_size();
                            let mut queued = peer.incoming_size.load(Ordering::Acquire);
                            loop {
                                if queued + packet_size > 4 * 1024 * 1024 {
                                    break;
                                }
                                match peer.incoming_size.compare_exchange_weak(
                                    queued,
                                    queued + packet_size,
                                    Ordering::AcqRel,
                                    Ordering::Acquire,
                                ) {
                                    Ok(_) => {
                                        if sender.send(IncomingMessage::Packet(packet)).is_err() {
                                            peer.incoming_size.fetch_sub(packet_size, Ordering::AcqRel);
                                        }
                                        break;
                                    }
                                    Err(actual) => queued = actual,
                                }
                            }
                        }
                        continue;
                    }
                    if !thread_accepting.load(Ordering::Acquire) {
                        continue;
                    }

                    let (packet_tx, packet_rx) = mpsc::channel();
                    let connection = Arc::new(WrappedPacketConnection::new(
                        Arc::clone(&thread_socket),
                        WrapPacketSession::default(),
                        packet_rx,
                        packet_tx.clone(),
                        keys,
                        name.clone(),
                        Arc::downgrade(&thread_peers),
                        Arc::clone(&thread_accepting),
                        Arc::clone(&thread_listener_thread),
                        remote,
                        local,
                    ));

                    let packet_size = packet.queued_size();
                    connection.incoming_size.store(packet_size, Ordering::Release);
                    if packet_tx.send(IncomingMessage::Packet(packet)).is_err() {
                        continue;
                    }
                    let mut peer_map = thread_peers.lock().unwrap();
                    if !thread_accepting.load(Ordering::Acquire) {
                        continue;
                    }
                    peer_map.insert(remote, Arc::clone(&connection));
                    if accept_tx.try_send((Arc::clone(&connection), remote)).is_err() {
                        peer_map.remove(&remote);
                    }
                }
            })?;
        *listener_thread.lock().unwrap() = Some(thread);

        Ok(Self {
            accept_rx: Mutex::new(accept_rx),
            accepting,
            accept_error,
            thread: listener_thread,
            socket: Some(socket),
            peers,
            local,
        })
    }

    pub fn accept(&self) -> io::Result<(Arc<WrappedPacketConnection>, SocketAddr)> {
        loop {
            if !self.accepting.load(Ordering::Acquire) {
                return Err(io::Error::new(io::ErrorKind::UnexpectedEof, "wrapped UDP listener closed"));
            }
            match self.accept_rx.lock().unwrap().recv_timeout(Duration::from_millis(100)) {
                Ok(connection) => return Ok(connection),
                Err(mpsc::RecvTimeoutError::Timeout) => continue,
                Err(_) => {
                    if let Some((kind, message)) = self.accept_error.lock().unwrap().as_ref() {
                        return Err(io::Error::new(*kind, message.clone()));
                    }
                    return Err(io::Error::new(io::ErrorKind::UnexpectedEof, "wrapped UDP listener closed"));
                }
            }
        }
    }

    pub fn local_addr(&self) -> io::Result<SocketAddr> {
        Ok(self.local)
    }

    pub fn shutdown(&self) {
        self.accepting.store(false, Ordering::Release);
        // Synchronize with peer creation, then close every accepted and
        // unaccepted peer so blocked connection handlers exit during shutdown.
        let peers: Vec<_> = self.peers.lock().unwrap().values().cloned().collect();
        for connection in peers {
            <WrappedPacketConnection as crate::server_connections::PacketConnection>::close(&connection);
        }
        if let Ok(receiver) = self.accept_rx.lock() {
            while let Ok((connection, _)) = receiver.try_recv() {
                <WrappedPacketConnection as crate::server_connections::PacketConnection>::close(&connection);
            }
        }
        if let Some(socket) = self.socket.as_ref() {
            let _ = socket.set_read_timeout(Some(Duration::from_millis(10)));
        }
    }

    pub fn close(&mut self) {
        self.shutdown();
        // Pion waits for the receive loop only when no accepted connections remain.
        if self.peers.lock().unwrap().is_empty() {
            if let Some(thread) = self.thread.lock().unwrap().take() {
                let _ = thread.join();
            }
        }
        drop(self.socket.take());
    }
}

impl Drop for WrappedUdpListener {
    fn drop(&mut self) {
        self.close();
    }
}


#[cfg(test)]
mod wrapped_udp_listener_tests {
    use super::*;
    use crate::obfs::{new_obfs_config, new_obfs_state, unwrap_packet, wrap_packet};
    use crate::server_connections::PacketConnection;
    use crate::wrap::derive_wrap_key;

    #[test]
    fn udp_listener_round_trip_honors_the_write_destination() {
        let keys = Box::leak(Box::new(WrapKeyStore::new()));
        keys.set_passwords("listener-integration", &[]).unwrap();
        let mut listener = WrappedUdpListener::bind(
            "test",
            "127.0.0.1:0".parse().unwrap(),
            keys,
        ).unwrap();

        let source = UdpSocket::bind("127.0.0.1:0").unwrap();
        let destination = UdpSocket::bind("127.0.0.1:0").unwrap();
        source.set_read_timeout(Some(Duration::from_secs(2))).unwrap();
        destination.set_read_timeout(Some(Duration::from_secs(2))).unwrap();

        let key = derive_wrap_key("listener-integration").unwrap();
        let config = new_obfs_config("audio").unwrap();
        let mut client_state = new_obfs_state().unwrap();
        let first = wrap_packet(&key, b"client-packet", &config, &mut client_state).unwrap();
        source.send_to(&first, listener.local_addr().unwrap()).unwrap();

        let (connection, remote) = listener.accept().unwrap();
        assert_eq!(remote, source.local_addr().unwrap());
        let mut plain = [0u8; 2048];
        let (size, packet_remote) = connection.read_from(&mut plain).unwrap();
        assert_eq!(packet_remote, remote);
        assert_eq!(&plain[..size], b"client-packet");

        connection.write_to(b"server-reply", destination.local_addr().unwrap()).unwrap();
        let mut wire = [0u8; 2048];
        let (count, sender) = destination.recv_from(&mut wire).unwrap();
        assert_eq!(sender, listener.local_addr().unwrap());
        let mut decoded = [0u8; 2048];
        let decoded_size = unwrap_packet(&key, &wire[..count], &mut decoded).unwrap();
        assert_eq!(&decoded[..decoded_size], b"server-reply");

        connection.close();
        listener.close();
    }
}
