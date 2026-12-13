package dev.skrp.client

import android.util.Base64
import org.json.JSONObject
import java.util.UUID

/** Parses one JSON profile representation. URI formats are handled by ConnectionDispatcher. */
object ProfileConfigImport {
    fun parseSingleProfile(rawText: String): ConnectionProfile? {
        val trimmed = rawText.trim()
        if (trimmed.isEmpty()) return null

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
}