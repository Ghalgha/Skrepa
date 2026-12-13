package dev.skrp.client.profiles.links

import dev.skrp.client.ConnectionProfile

/**
 * Dispatches supported profile-link formats to their independent parsers.
 * The three link formats currently produce profiles for the Skrepa backend.
 */
object ConnectionDispatcher {
    fun parsePrimaryUriPayload(rawText: String): ConnectionProfile? =
        SkrepaLink.parseLink(rawText) ?: QwdttLink.parsePrimaryUriPayload(rawText)

    fun parseSingleProfileUri(rawText: String): ConnectionProfile? =
        WdttLink.parse(rawText) ?: QwdttLink.parseSingleProfileUri(rawText)

    /** HTTP(S) subscription bodies retain the qwdtt-only URI contract. */
    fun parseHttpSubscriptionUriPayload(rawText: String): ConnectionProfile? =
        QwdttLink.parsePrimaryUriPayload(rawText)
}