package dev.skrp.client.profiles.links

import android.util.Base64
import dev.skrp.client.ConnectionProfile
import org.json.JSONObject
import java.security.MessageDigest
import java.security.SecureRandom
import java.util.UUID
import javax.crypto.Cipher
import javax.crypto.spec.GCMParameterSpec
import javax.crypto.spec.SecretKeySpec

/** Versioned encrypted Skrepa profile links. */
object SkrepaLink : ProfileLinkParser {
    private const val SCHEME_PREFIX = "skrepa://"
    private const val FORMAT_VERSION = 1
    private const val KEY_SEED = "skrepa-profile-link-key-v1"
    private const val IV_SIZE = 12
    private const val TAG_SIZE_BITS = 128
    private val key: SecretKeySpec by lazy {
        SecretKeySpec(MessageDigest.getInstance("SHA-256").digest(KEY_SEED.toByteArray(Charsets.UTF_8)), "AES")
    }

    override val schemes: Set<String> = setOf("skrepa")

    override fun parsePrimaryUriPayload(rawText: String): ConnectionProfile? = parseLink(rawText)

    fun createLink(profile: ConnectionProfile): String {
        require(profile.name.isNotBlank()) { "Profile name is empty" }
        require(profile.peer.isNotBlank()) { "Profile peer is empty" }
        require(profile.workersPerHash > 0) { "Invalid workers count" }
        require(profile.listenPort in 1..65535) { "Invalid local port" }
        val payload = JSONObject().apply {
            put("version", FORMAT_VERSION); put("name", profile.name); put("peer", profile.peer)
            put("hashes", profile.vkHashes); put("workers", profile.workersPerHash)
            put("port", profile.listenPort); put("password", profile.password); put("diagKey", profile.diagKey)
        }.toString().toByteArray(Charsets.UTF_8)
        val iv = ByteArray(IV_SIZE).also { SecureRandom().nextBytes(it) }
        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        cipher.init(Cipher.ENCRYPT_MODE, key, GCMParameterSpec(TAG_SIZE_BITS, iv))
        val encrypted = cipher.doFinal(payload)
        val combined = iv + encrypted
        val token = Base64.encodeToString(combined, Base64.URL_SAFE or Base64.NO_PADDING or Base64.NO_WRAP)
        return SCHEME_PREFIX + token
    }

    fun parseLink(rawLink: String): ConnectionProfile? {
        val trimmed = rawLink.trim()
        if (!trimmed.startsWith(SCHEME_PREFIX, ignoreCase = true)) return null
        val token = trimmed.substring(SCHEME_PREFIX.length)
        if (token.isEmpty() || token.any { !(it.isLetterOrDigit() || it == '-' || it == '_') }) return null
        return try {
            val combined = Base64.decode(token, Base64.URL_SAFE or Base64.NO_PADDING or Base64.NO_WRAP)
            if (combined.size < IV_SIZE + 16) return null
            val iv = combined.copyOfRange(0, IV_SIZE)
            val cipher = Cipher.getInstance("AES/GCM/NoPadding")
            cipher.init(Cipher.DECRYPT_MODE, key, GCMParameterSpec(TAG_SIZE_BITS, iv))
            val json = JSONObject(String(cipher.doFinal(combined, IV_SIZE, combined.size - IV_SIZE), Charsets.UTF_8))
            if (json.getInt("version") != FORMAT_VERSION) return null
            val name = json.getString("name"); val peer = json.getString("peer")
            val hashes = json.getString("hashes"); val workers = json.getInt("workers")
            val port = json.getInt("port"); val password = json.getString("password")
            val diagKey = json.getString("diagKey")
            if (name.isBlank() || peer.isBlank() || workers <= 0 || port !in 1..65535) return null
            ConnectionProfile(
                id = UUID.randomUUID().toString(), name = name, peer = peer,
                vkHashes = hashes, workersPerHash = workers, listenPort = port,
                password = password, useGlobalHashes = hashes.isBlank(), diagKey = diagKey
            )
        } catch (_: Exception) { null }
    }
}
