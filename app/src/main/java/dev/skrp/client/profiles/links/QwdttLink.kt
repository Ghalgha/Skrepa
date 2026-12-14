package dev.skrp.client.profiles.links

import android.net.Uri
import android.util.Base64
import dev.skrp.client.ConnectionProfile
import dev.skrp.client.PeerAddress
import java.util.UUID

/** Parser for the qwdtt://config profile-link format. */
object QwdttLink : ProfileLinkParser {
    override val schemes: Set<String> = setOf("qwdtt")
    override val acceptsSchemeLessPayloads: Boolean = true

    override fun parsePrimaryUriPayload(rawText: String): ConnectionProfile? {
        val trimmed = rawText.trim()
        if (trimmed.isEmpty()) return null

        var candidate = trimmed
        if (!trimmed.startsWith("[") && !trimmed.startsWith("{") && !trimmed.startsWith("qwdtt:", ignoreCase = true)) {
            try {
                candidate = String(Base64.decode(trimmed, Base64.DEFAULT), Charsets.UTF_8).trim()
            } catch (_: Exception) {
            }
        }
        candidate = normalizeProfileUriScheme(candidate)

        if (!candidate.startsWith("qwdtt://config") && !candidate.startsWith("qwdtt:config")) {
            return null
        }

        return parsePrimaryUri(candidate)
    }

    override fun parseSingleProfileUri(rawText: String): ConnectionProfile? {
        val trimmed = normalizeProfileUriScheme(rawText)
        if (!trimmed.startsWith("qwdtt://config") && !trimmed.startsWith("qwdtt:config")) return null

        return try {
            val uri = Uri.parse(trimmed.replace("qwdtt:config", "qwdtt://config"))
            val name = uri.getQueryParameter("name") ?: "QR Профиль"
            val peerRaw = uri.getQueryParameter("peer") ?: return null
            val dtlsPortParam = uri.getQueryParameter("dtls_port") ?: uri.getQueryParameter("server_port")
            val peer = if (dtlsPortParam != null) {
                PeerAddress.ensurePort(peerRaw, dtlsPortParam.toIntOrNull()?.coerceIn(1, 65535) ?: 56000)
            } else {
                peerRaw
            }
            val hashes = uri.getQueryParameter("hashes") ?: ""
            val workers = uri.getQueryParameter("workers")?.toIntOrNull() ?: 18
            val port = uri.getQueryParameter("port")?.toIntOrNull() ?: 9000
            val pass = uri.getQueryParameter("pass") ?: ""
            ConnectionProfile(
                id = UUID.randomUUID().toString(),
                name = name,
                peer = peer,
                vkHashes = hashes,
                workersPerHash = workers,
                listenPort = port,
                password = pass,
                diagKey = uri.getQueryParameter("dk").orEmpty().trim()
            )
        } catch (_: Exception) {
            null
        }
    }

    override fun parseHttpSubscriptionUriPayload(rawText: String): ConnectionProfile? =
        parsePrimaryUriPayload(rawText)

    private fun parsePrimaryUri(rawText: String): ConnectionProfile? {
        return try {
            val uri = Uri.parse(rawText.replace("qwdtt:config", "qwdtt://config"))
            val name = uri.getQueryParameter("name") ?: "QR Профиль"
            val peer = uri.getQueryParameter("peer") ?: return null
            val hashes = uri.getQueryParameter("hashes") ?: ""
            val workers = uri.getQueryParameter("workers")?.toIntOrNull() ?: 9
            val port = uri.getQueryParameter("port")?.toIntOrNull() ?: 9000
            val pass = uri.getQueryParameter("pass") ?: uri.getQueryParameter("password") ?: ""
            ConnectionProfile(
                id = UUID.randomUUID().toString(),
                name = name,
                peer = peer,
                vkHashes = hashes,
                workersPerHash = workers,
                listenPort = port,
                password = pass,
                useGlobalHashes = hashes.isBlank(),
                diagKey = uri.getQueryParameter("dk").orEmpty().trim()
            )
        } catch (_: Exception) {
            null
        }
    }
}
