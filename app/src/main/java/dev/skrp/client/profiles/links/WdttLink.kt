package dev.skrp.client.profiles.links

import dev.skrp.client.ConnectionProfile
import java.util.UUID

/** Parser for the positional legacy wdtt:// profile-link format. */
object WdttLink : ProfileLinkParser {
    override val schemes: Set<String> = setOf("wdtt")

    override fun parseSingleProfileUri(rawText: String): ConnectionProfile? {
        val trimmed = normalizeProfileUriScheme(rawText)
        if (!trimmed.startsWith("wdtt://")) return null

        return try {
            // wdtt://<server_ip>:<dtls_port>:<wg_port>:<local_port>:<password>:<vk_hash>
            val parts = trimmed.removePrefix("wdtt://").split(":")
            if (parts.size < 6) return null
            val ip = parts[0]
            val dtlsPort = parts[1]
            val localPort = parts[3].toIntOrNull() ?: 9000
            val pass = parts[4]
            val hash = parts.drop(5).joinToString(":")
            ConnectionProfile(
                id = UUID.randomUUID().toString(),
                name = "WDTT $ip",
                peer = "$ip:$dtlsPort",
                vkHashes = hash,
                workersPerHash = 9,
                listenPort = localPort,
                password = pass
            )
        } catch (_: Exception) {
            null
        }
    }
}
