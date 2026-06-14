@file:Suppress("DEPRECATION")
package com.lagradost.cloudstream3.utils

import com.seoulentertainment.app.utils.ExtractorLinkType as HostExtractorLinkType
import com.seoulentertainment.app.AudioFile as HostAudioFile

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

open class ExtractorLink(
    override val source: String,
    override val name: String,
    override val url: String,
    override var referer: String,
    override var quality: Int,
    override var headers: Map<String, String> = mapOf(),
    override var extractorData: String? = null,
    type: ExtractorLinkType = ExtractorLinkType.VIDEO,
    override var audioTracks: List<HostAudioFile> = emptyList()
) : com.seoulentertainment.app.utils.ExtractorLink(
    source = source,
    name = name,
    url = url,
    referer = referer,
    quality = quality,
    headers = headers,
    extractorData = extractorData,
    type = type.toHostExtractorLinkType(),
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
        type = type ?: ExtractorLinkType.VIDEO
    )
    builder.initializer()
    return builder
}
