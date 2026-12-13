package dev.skrp.client

import android.net.Uri
import android.util.Base64
import org.json.JSONObject
import java.util.UUID

/**
 * Parses one profile representation. Subscription documents are handled separately.
 * Parsing behavior intentionally preserves the existing Android import paths.
 */
object ProfileConfigImport {

    fun parsePrimaryUriPayload(rawText: String): ConnectionProfile? {
        val trimmed = rawText.trim()
        if (trimmed.isEmpty()) return null

        ProfileLinkCodec.parseLink(trimmed)?.let { return it }
        return parsePrimaryQwdttUriPayload(trimmed)
    }

    fun parsePrimaryQwdttUriPayload(rawText: String): ConnectionProfile? {
        val trimmed = rawText.trim()
        if (trimmed.isEmpty()) return null

        var candidate = trimmed
        if (!trimmed.startsWith("[") && !trimmed.startsWith("{") && !trimmed.startsWith("qwdtt:")) {
            try {
                candidate = String(Base64.decode(trimmed, Base64.DEFAULT), Charsets.UTF_8).trim()
            } catch (_: Exception) {
            }
        }

        if (!candidate.startsWith("qwdtt://config") && !candidate.startsWith("qwdtt:config")) {
            return null
        }

        return parsePrimaryQwdttUri(candidate)
    }

    fun parseSingleProfile(rawText: String): ConnectionProfile? {
        val trimmed = rawText.trim()
        if (trimmed.isEmpty()) return null

        if (trimmed.startsWith("wdtt://")) {
            try {
                // wdtt://<server_ip>:<dtls_port>:<wg_port>:<local_port>:<password>:<vk_hash>
                val parts = trimmed.removePrefix("wdtt://").split(":")
                if (parts.size >= 6) {
                    val ip = parts[0]
                    val dtlsPort = parts[1]
                    val localPort = parts[3].toIntOrNull() ?: 9000
                    val pass = parts[4]
                    val hash = parts.drop(5).joinToString(":")
                    return ConnectionProfile(
                        id = UUID.randomUUID().toString(),
                        name = "Skrepa $ip",
                        peer = "$ip:$dtlsPort",
                        vkHashes = hash,
                        workersPerHash = 9,
                        listenPort = localPort,
                        password = pass
                    )
                }
            } catch (_: Exception) {
                // Continue with the remaining single-profile formats.
            }
        }

        if (trimmed.startsWith("qwdtt://config") || trimmed.startsWith("qwdtt:config")) {
            try {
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
                return ConnectionProfile(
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
                // Continue with the single-JSON fallback.
            }
        }

        var jsonStr = trimmed
        if (!trimmed.startsWith("{")) {
            try {
                val decodedBytes = Base64.decode(trimmed, Base64.DEFAULT)
                jsonStr = String(decodedBytes, Charsets.UTF_8).trim()
            } catch (_: Exception) {
                // Not Base64 JSON.
            }
        }

        if (jsonStr.startsWith("{")) {
            try {
                val jsonObj = JSONObject(jsonStr)
                val name = jsonObj.optString("name", "QR Профиль")
                val peer = jsonObj.getString("peer")
                val hashes = jsonObj.optString("hashes", jsonObj.optString("vkHashes", ""))
                val workers = jsonObj.optInt("workers", jsonObj.optInt("workersPerHash", 18))
                val port = jsonObj.optInt("port", jsonObj.optInt("listenPort", 9000))
                val pass = jsonObj.optString("password", jsonObj.optString("pass", ""))
                return ConnectionProfile(
                    id = UUID.randomUUID().toString(),
                    name = name,
                    peer = peer,
                    vkHashes = hashes,
                    workersPerHash = workers,
                    listenPort = port,
                    password = pass,
                    diagKey = jsonObj.optString("diagKey", jsonObj.optString("dk", "")).trim()
                )
            } catch (_: Exception) {
                // Invalid JSON.
            }
        }

        return null
    }

    private fun parsePrimaryQwdttUri(rawText: String): ConnectionProfile? {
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
