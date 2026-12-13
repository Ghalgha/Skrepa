package dev.skrp.client.profiles.links

import dev.skrp.client.ConnectionProfile

/**
 * Parser contract for links that configure the native Skrepa transport.
 *
 * A parser may support only the import routes that belong to its source
 * application. The routes stay separate because legacy formats can have
 * different parsing rules depending on where the payload was received.
 */
interface ProfileLinkParser {
    /** URI schemes owned by this parser, without the trailing colon. */
    val schemes: Set<String>

    /**
     * Whether this parser also accepts scheme-less wrapped payloads, such as
     * Base64 text that decodes to one of its URI formats.
     */
    val acceptsSchemeLessPayloads: Boolean
        get() = false

    fun parsePrimaryUriPayload(rawText: String): ConnectionProfile? = null

    fun parseSingleProfileUri(rawText: String): ConnectionProfile? = null

    fun parseHttpSubscriptionUriPayload(rawText: String): ConnectionProfile? = null
}
