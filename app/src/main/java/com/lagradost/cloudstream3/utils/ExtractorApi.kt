@file:Suppress("DEPRECATION")
package com.lagradost.cloudstream3.utils

import com.seoulentertainment.app.utils.ExtractorLinkType as HostExtractorLinkType
import com.seoulentertainment.app.AudioFile as HostAudioFile

val INFER_TYPE: ExtractorLinkType? = null

abstract class ExtractorApi : com.seoulentertainment.app.utils.ExtractorApi()

enum class ExtractorLinkType {
    VIDEO,
    M3U8,
    DASH,
    TORRENT,
    MAGNET;

    fun toHostExtractorLinkType(): HostExtractorLinkType {
        return HostExtractorLinkType.valueOf(this.name)
    }
}

fun HostExtractorLinkType.toLagradostExtractorLinkType(): ExtractorLinkType {
    return ExtractorLinkType.valueOf(this.name)
}

private fun inferTypeFromUrl(url: String): ExtractorLinkType {
    val cleanUrl = url.substringBefore("?").substringBefore("#")
    return when {
        cleanUrl.endsWith(".m3u8") || cleanUrl.contains(".m3u8") -> ExtractorLinkType.M3U8
        cleanUrl.endsWith(".mpd") || cleanUrl.contains(".mpd") -> ExtractorLinkType.DASH
        cleanUrl.endsWith(".torrent") -> ExtractorLinkType.TORRENT
        cleanUrl.startsWith("magnet:") -> ExtractorLinkType.MAGNET
        else -> ExtractorLinkType.VIDEO
    }
}

open class ExtractorLink(
    override val source: String,
    override val name: String,
    override val url: String,
    override var referer: String,
    override var quality: Int,
    override var headers: Map<String, String> = mapOf(),
    override var extractorData: String? = null,
    type: ExtractorLinkType? = null,
    override var audioTracks: List<HostAudioFile> = emptyList()
) : com.seoulentertainment.app.utils.ExtractorLink(
    source = source,
    name = name,
    url = url,
    referer = referer,
    quality = quality,
    headers = headers,
    extractorData = extractorData,
    type = (type ?: inferTypeFromUrl(url)).toHostExtractorLinkType(),
    audioTracks = audioTracks
) {
    var compatType: ExtractorLinkType
        @JvmName("getType") get() = super.type.toLagradostExtractorLinkType()
        @JvmName("setType") set(value) { super.type = value.toHostExtractorLinkType() }
}

suspend fun newExtractorLink(
    source: String,
    name: String,
    url: String,
    type: ExtractorLinkType? = null,
    initializer: suspend ExtractorLink.() -> Unit = { }
): ExtractorLink {
    val builder = ExtractorLink(
        source = source,
        name = name,
        url = url,
        referer = "",
        quality = 0,
        headers = mapOf(),
        extractorData = null,
        type = type ?: inferTypeFromUrl(url)
    )
    builder.initializer()
    return builder
}

enum class Qualities(var value: Int) {
    Unknown(400),
    P144(144),
    P240(240),
    P360(360),
    P480(480),
    P720(720),
    P1080(1080),
    P1440(1440),
    P2160(2160);

    companion object {
        fun getStringByInt(qual: Int?): String {
            return com.seoulentertainment.app.utils.Qualities.getStringByInt(qual)
        }

        fun getStringByIntFull(quality: Int): String {
            return com.seoulentertainment.app.utils.Qualities.getStringByIntFull(quality)
        }
    }
}
