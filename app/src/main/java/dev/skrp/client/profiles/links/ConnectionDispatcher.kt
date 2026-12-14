package dev.skrp.client.profiles.links

import dev.skrp.client.ConnectionProfile
import java.util.Locale

/**
 * Detects a link's URI scheme and dispatches it to the registered parser.
 *
 * Scheme-less wrapped payloads are offered only to parsers that explicitly
 * declare support for them. This keeps protocol selection separate from
 * format-specific decoding and prevents unrelated parsers from claiming a URI.
 */
object ConnectionDispatcher {
    fun parsePrimaryUriPayload(rawText: String): ConnectionProfile? {
        val normalized = normalizeProfileUriScheme(rawText)
        val parser = parserForUri(normalized)
        return if (parser != null) {
            parser.parsePrimaryUriPayload(normalized)
        } else {
            ProfileLinkRegistry.schemeLessPayloadParsers().firstNotNullOfOrNull {
                it.parsePrimaryUriPayload(rawText)
            }
        }
    }

    fun parseSingleProfileUri(rawText: String): ConnectionProfile? {
        val normalized = normalizeProfileUriScheme(rawText)
        val parser = parserForUri(normalized) ?: return null
        return parser.parseSingleProfileUri(normalized)
    }

    fun parseHttpSubscriptionUriPayload(rawText: String): ConnectionProfile? {
        val normalized = normalizeProfileUriScheme(rawText)
        val parser = parserForUri(normalized)
        return if (parser != null) {
            parser.parseHttpSubscriptionUriPayload(normalized)
        } else {
            ProfileLinkRegistry.schemeLessPayloadParsers().firstNotNullOfOrNull {
                it.parseHttpSubscriptionUriPayload(rawText)
            }
        }
    }

    private fun parserForUri(rawText: String): ProfileLinkParser? {
        val candidate = rawText.trim()
        val colon = candidate.indexOf(':')
        if (colon <= 0) return null

        val scheme = candidate.substring(0, colon)
        if (!scheme.matches(Regex("[A-Za-z][A-Za-z0-9+.-]*"))) return null
        return ProfileLinkRegistry.parserForScheme(scheme.lowercase(Locale.ROOT))
    }
}

/** Normalizes only the URI scheme; the rest of the original link is preserved. */
internal fun normalizeProfileUriScheme(rawText: String): String {
    val candidate = rawText.trim()
    val colon = candidate.indexOf(':')
    if (colon <= 0) return rawText
    return candidate.substring(0, colon).lowercase(Locale.ROOT) + candidate.substring(colon)
}
