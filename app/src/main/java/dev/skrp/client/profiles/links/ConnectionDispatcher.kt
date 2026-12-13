package dev.skrp.client.profiles.links

import dev.skrp.client.ConnectionProfile

/**
 * Dispatches link payloads to independently registered parsers.
 *
 * This dispatcher handles links that produce a profile for the native Skrepa
 * transport. Parsers retain separate entry points where legacy import routes
 * have different contracts.
 */
object ConnectionDispatcher {
    fun parsePrimaryUriPayload(rawText: String): ConnectionProfile? =
        ProfileLinkRegistry.snapshot().firstNotNullOfOrNull {
            it.parsePrimaryUriPayload(rawText)
        }

    fun parseSingleProfileUri(rawText: String): ConnectionProfile? =
        ProfileLinkRegistry.snapshot().firstNotNullOfOrNull {
            it.parseSingleProfileUri(rawText)
        }

    fun parseHttpSubscriptionUriPayload(rawText: String): ConnectionProfile? =
        ProfileLinkRegistry.snapshot().firstNotNullOfOrNull {
            it.parseHttpSubscriptionUriPayload(rawText)
        }
}
