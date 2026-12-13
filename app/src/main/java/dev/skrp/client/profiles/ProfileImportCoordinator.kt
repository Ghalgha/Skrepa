package dev.skrp.client

import dev.skrp.client.profiles.links.ConnectionDispatcher

/**
 * Selects the profile or subscription parser while keeping transport-specific
 * import behavior separate from the payload formats.
 */
object ProfileImportCoordinator {
    fun parseTextPayload(rawText: String): ParsedRemoteSubscription? {
        val primaryUriProfile = ConnectionDispatcher.parsePrimaryUriPayload(rawText)
        if (primaryUriProfile != null) {
            return ParsedRemoteSubscription(
                profiles = listOf(primaryUriProfile),
                subscriptionName = primaryUriProfile.name
            )
        }

        val subscription = SubscriptionImport.parseSubscriptionDocument(rawText)
        if (subscription != null) return subscription

        val singleProfile = ConnectionDispatcher.parseSingleProfileUri(rawText)
            ?: ProfileConfigImport.parseSingleProfile(rawText)
            ?: return null
        return ParsedRemoteSubscription(
            profiles = listOf(singleProfile),
            subscriptionName = singleProfile.name
        )
    }

    /**
     * HTTP(S) subscription bodies retain their existing contract:
     * qwdtt URI or subscription JSON/array, but not WDTT, Skrepa URI or standalone JSON profile.
     */
    fun parseHttpSubscriptionBody(rawText: String): ParsedRemoteSubscription? {
        val primaryUriProfile = ConnectionDispatcher.parseHttpSubscriptionUriPayload(rawText)
        if (primaryUriProfile != null) {
            return ParsedRemoteSubscription(
                profiles = listOf(primaryUriProfile),
                subscriptionName = primaryUriProfile.name
            )
        }
        return SubscriptionImport.parseSubscriptionDocument(rawText)
    }
}