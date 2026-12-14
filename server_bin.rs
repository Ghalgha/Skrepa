#[tokio::main]
async fn main() {
    if let Err(error) = skrepa::server_main::run().await {
        skrepa::server_log!("{error}");
        std::process::exit(1);
    }
}
