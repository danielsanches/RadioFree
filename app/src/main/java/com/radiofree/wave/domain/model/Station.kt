package com.radiofree.wave.domain.model

/**
 * Representa uma estação de rádio e seus metadados técnicos.
 */
data class Station(
    val stationUuid: String,
    val name: String,
    val url: String? = null,
    val urlResolved: String? = null,
    val homepage: String? = null,
    val favicon: String? = null,
    val tags: String? = null,
    val country: String? = null,
    val countryCode: String? = null,
    val state: String? = null,
    val language: String? = null,
    val languageCodes: String? = null,
    val votes: Int? = null,
    val codec: String? = null,
    val bitrate: Int? = null,
    val hls: Int? = null,
    val clickCount: Int? = null,
    val clickTrend: Int? = null,
) {
    /**
     * URL preferencial para reprodução, priorizando a URL já resolvida.
     */
    val preferredStreamUrl: String?
        get() = urlResolved?.trim()?.takeIf { it.isNotEmpty() }
            ?: url?.trim()?.takeIf { it.isNotEmpty() }

    /**
     * Indica se o stream utiliza protocolo HLS.
     */
    val isHlsStream: Boolean
        get() = hls == 1 || preferredStreamUrl?.lowercase()?.contains(".m3u8") == true

    /**
     * Subtítulo técnico padronizado: "País · Codec · Bitrate kbps" ou "—".
     */
    val technicalSubtitle: String
        get() {
            val parts = buildList {
                country?.trim()?.takeIf { it.isNotEmpty() }?.let(::add)
                codec?.trim()?.takeIf { it.isNotEmpty() }?.let(::add)
                bitrate?.takeIf { it > 0 }?.let { add("$it kbps") }
            }
            return if (parts.isEmpty()) "—" else parts.joinToString(" · ")
        }
}
