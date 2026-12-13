package dev.skrp.client.profiles.links

import java.util.Locale

/**
 * Registry of link parsers for the native Skrepa transport.
 *
 * Another application using this same transport can add its own independent
 * parser with [register], without changing ConnectionDispatcher or existing
 * format parsers.
 */
object ProfileLinkRegistry {
    private val parsers = mutableListOf<ProfileLinkParser>()

    init {
        register(SkrepaLink)
        register(QwdttLink)
        register(WdttLink)
    }

    @Synchronized
    fun register(parser: ProfileLinkParser) {
        require(parser.schemes.isNotEmpty()) { "A link parser must declare at least one URI scheme" }

        val normalizedSchemes = parser.schemes.map { it.lowercase(Locale.ROOT) }
        require(normalizedSchemes.all { it.matches(Regex("[a-z][a-z0-9+.-]*")) }) {
            "A link parser declares an invalid URI scheme"
        }

        val existingSchemes = parsers.flatMap { it.schemes }
            .map { it.lowercase(Locale.ROOT) }
            .toSet()
        val conflicts = normalizedSchemes.filter { it in existingSchemes }.toSet()
        require(conflicts.isEmpty()) {
            "URI scheme already has a registered parser: ${conflicts.joinToString()}"
        }

        parsers.add(parser)
    }

    @Synchronized
    fun supportsScheme(scheme: String): Boolean =
        parserForScheme(scheme) != null

    @Synchronized
    internal fun parserForScheme(scheme: String): ProfileLinkParser? {
        val normalized = scheme.lowercase(Locale.ROOT)
        return parsers.firstOrNull { parser ->
            parser.schemes.any { it.lowercase(Locale.ROOT) == normalized }
        }
    }

    @Synchronized
    internal fun schemeLessPayloadParsers(): List<ProfileLinkParser> =
        parsers.filter { it.acceptsSchemeLessPayloads }
}
