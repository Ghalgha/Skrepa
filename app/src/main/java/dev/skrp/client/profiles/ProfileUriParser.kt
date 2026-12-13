package dev.skrp.client

import android.net.Uri
import java.util.UUID

/**
 * Decodes profile URI formats independently from file/content URI handling.
 *
 * skrepa://config uses the current query format. qwdtt://config remains its
 * compatible predecessor; wdtt:// retains its positional legacy format.
 */
object ProfileUriParser {

    fun isSupportedLink(rawText: String): Boolean {
        val value = rawText.trim().lowercase()
        return value.startsWith("skrepa://") ||
            value.startsWith("skrepa:config") ||
            value.startsWith("qwdtt://") ||
            value.startsWith("qwdtt:config") ||
            value.startsWith("wdtt://")
    }

    fun parse(rawText: String): ConnectionProfile? {
        val trimmed = rawText.trim()
        if (trimmed.isEmpty()) return null

        if (trimmed.startsWith("wdtt://", ignoreCase = true)) {
            return parseLegacyWdtt(trimmed)
        }

        val normalized = when {
            trimmed.startsWith("skrepa:config", ignoreCase = true) ->
                trimmed.replaceFirst(Regex("^skrepa:config", RegexOption.IGNORE_CASE), "skrepa://config")
            trimmed.startsWith("qwdtt:config", ignoreCase = true) ->
                trimmed.replaceFirst(Regex("^qwdtt:config", RegexOption.IGNORE_CASE), "qwdtt://config")
            else -> trimmed
        }

        return try {
            val uri = Uri.parse(normalized)
            when (uri.scheme?.lowercase()) {
                "skrepa", "qwdtt" -> parseQueryLink(uri)
                else -> null
            }
        } catch (_: Exception) {
            null
        }
    }

    private fun parseQueryLink(uri: Uri): ConnectionProfile? {
        val name = uri.getQueryParameter("name") ?: "QR Профиль"
        val peer = uri.getQueryParameter("peer") ?: return null
        val hashes = uri.getQueryParameter("hashes") ?: ""
        val workers = uri.getQueryParameter("workers")?.toIntOrNull() ?: 9
        val port = uri.getQueryParameter("port")?.toIntOrNull() ?: 9000
        val password = uri.getQueryParameter("pass")
            ?: uri.getQueryParameter("password")
            ?: ""

        return ConnectionProfile(
            id = UUID.randomUUID().toString(),
            name = name,
            peer = peer,
            vkHashes = hashes,
            workersPerHash = workers,
            listenPort = port,
            password = password,
            useGlobalHashes = hashes.isBlank(),
            diagKey = uri.getQueryParameter("dk").orEmpty().trim()
        )
    }

    private fun parseLegacyWdtt(rawText: String): ConnectionProfile? {
        return try {
            // wdtt://<server_ip>:<dtls_port>:<wg_port>:<local_port>:<password>:<vk_hash>
            val parts = rawText.substringAfter("://").split(":")
            if (parts.size < 6) return null

            val ip = parts[0]
            val dtlsPort = parts[1]
            val localPort = parts[3].toIntOrNull() ?: 9000
            val password = parts[4]
            val hash = parts.drop(5).joinToString(":")

            ConnectionProfile(
                id = UUID.randomUUID().toString(),
                name = "Skrepa $ip",
                peer = "$ip:$dtlsPort",
                vkHashes = hash,
                workersPerHash = 9,
                listenPort = localPort,
                password = password,
                useGlobalHashes = hash.isBlank()
            )
        } catch (_: Exception) {
            null
        }
    }
}
