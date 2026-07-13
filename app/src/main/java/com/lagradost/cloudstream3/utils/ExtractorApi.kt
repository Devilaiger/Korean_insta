@file:Suppress("DEPRECATION")
package com.lagradost.cloudstream3.utils

import com.seoulentertainment.app.utils.ExtractorLinkType as HostExtractorLinkType
import com.seoulentertainment.app.AudioFile as HostAudioFile
import com.lagradost.cloudstream3.SubtitleFile
import com.lagradost.cloudstream3.AudioFile
import com.lagradost.cloudstream3.toLagradostAudioFile

val INFER_TYPE: ExtractorLinkType? = null

abstract class ExtractorApi {
    abstract val name: String
    abstract val mainUrl: String
    abstract val requiresReferer: Boolean
    var sourcePlugin: String? = null

    open suspend fun getUrl(
        url: String,
        referer: String? = null,
        subtitleCallback: (SubtitleFile) -> Unit,
        callback: (ExtractorLink) -> Unit
    ) {
        getUrl(url, referer)?.forEach(callback)
    }

    open suspend fun getUrl(
        url: String,
        referer: String? = null
    ): List<ExtractorLink>? {
        return null
    }

    open fun getExtractorUrl(id: String): String {
        return id
    }
}

class ExtractorApiProxy(val compatApi: ExtractorApi) : com.seoulentertainment.app.utils.ExtractorApi() {
    override val name: String get() = compatApi.name
    override val mainUrl: String get() = compatApi.mainUrl
    override val requiresReferer: Boolean get() = compatApi.requiresReferer

    init {
        this.sourcePlugin = compatApi.sourcePlugin
    }

    override fun getExtractorUrl(id: String): String {
        return compatApi.getExtractorUrl(id)
    }

    override suspend fun getUrl(
        url: String,
        referer: String?,
        subtitleCallback: (com.seoulentertainment.app.SubtitleFile) -> Unit,
        callback: (com.seoulentertainment.app.utils.ExtractorLink) -> Unit
    ) {
        compatApi.getUrl(url, referer, { sub ->
            subtitleCallback(com.seoulentertainment.app.SubtitleFile(sub.lang, sub.url, sub.headers))
        }, { link ->
            callback(link.toHostExtractorLink())
        })
    }

    override suspend fun getUrl(url: String, referer: String?): List<com.seoulentertainment.app.utils.ExtractorLink>? {
        return compatApi.getUrl(url, referer)?.map { it.toHostExtractorLink() }
    }
}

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
    open val source: String,
    open val name: String,
    open val url: String,
    open var referer: String,
    open var quality: Int,
    open var headers: Map<String, String> = mapOf(),
    open var extractorData: String? = null,
    open var type: ExtractorLinkType? = null,
    open var audioTracks: List<com.lagradost.cloudstream3.AudioFile> = emptyList()
) {
    val isM3u8: Boolean get() = type == ExtractorLinkType.M3U8

    fun toHostExtractorLink(): com.seoulentertainment.app.utils.ExtractorLink {
        if (this is DrmExtractorLink) {
            return this.toHostDrmExtractorLink()
        }
        return com.seoulentertainment.app.utils.ExtractorLink(
            source = source,
            name = name,
            url = url,
            referer = referer,
            quality = quality,
            headers = headers,
            extractorData = extractorData,
            type = (type ?: inferTypeFromUrl(url)).toHostExtractorLinkType(),
            audioTracks = audioTracks.map { it.toHostAudioFile() }
        )
    }
}

val CLEARKEY_UUID: java.util.UUID = com.seoulentertainment.app.utils.CLEARKEY_UUID

open class DrmExtractorLink(
    source: String,
    name: String,
    url: String,
    referer: String,
    quality: Int,
    headers: Map<String, String> = mapOf(),
    extractorData: String? = null,
    type: ExtractorLinkType,
    var kid: String? = null,
    var key: String? = null,
    var uuid: java.util.UUID = CLEARKEY_UUID,
    var kty: String? = "oct",
    var keyRequestParameters: HashMap<String, String> = hashMapOf(),
    var licenseUrl: String? = null,
) : ExtractorLink(source, name, url, referer, quality, headers, extractorData, type) {

    fun toHostDrmExtractorLink(): com.seoulentertainment.app.utils.DrmExtractorLink {
        val constructor = com.seoulentertainment.app.utils.DrmExtractorLink::class.java.declaredConstructors.first {
            it.parameterCount == 15
        }
        constructor.isAccessible = true
        val kotlinUuid = kotlin.uuid.Uuid.parse(uuid.toString())
        return constructor.newInstance(
            source,
            name,
            url,
            referer,
            quality,
            headers,
            extractorData,
            (type ?: ExtractorLinkType.VIDEO).toHostExtractorLinkType(),
            kid,
            key,
            kotlinUuid,
            kty,
            keyRequestParameters,
            licenseUrl,
            audioTracks.map { it.toHostAudioFile() }
        ) as com.seoulentertainment.app.utils.DrmExtractorLink
    }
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

suspend fun newExtractorLink(
    source: String,
    name: String,
    url: String,
    type: com.seoulentertainment.app.utils.ExtractorLinkType,
    initializer: suspend ExtractorLink.() -> Unit = { }
): ExtractorLink {
    return newExtractorLink(
        source = source,
        name = name,
        url = url,
        type = type.toLagradostExtractorLinkType(),
        initializer = initializer
    )
}

suspend fun newDrmExtractorLink(
    source: String,
    name: String,
    url: String,
    type: ExtractorLinkType? = null,
    uuid: java.util.UUID,
    initializer: suspend DrmExtractorLink.() -> Unit = { }
): DrmExtractorLink {
    val builder = DrmExtractorLink(
        source = source,
        name = name,
        url = url,
        referer = "",
        quality = 0,
        headers = mapOf(),
        extractorData = null,
        type = type ?: ExtractorLinkType.VIDEO,
        uuid = uuid
    )
    builder.initializer()
    return builder
}

suspend fun newDrmExtractorLink(
    source: String,
    name: String,
    url: String,
    type: com.seoulentertainment.app.utils.ExtractorLinkType,
    uuid: java.util.UUID,
    initializer: suspend DrmExtractorLink.() -> Unit = { }
): DrmExtractorLink {
    return newDrmExtractorLink(
        source = source,
        name = name,
        url = url,
        type = type.toLagradostExtractorLinkType(),
        uuid = uuid,
        initializer = initializer
    )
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

// SubtitleFile and ExtractorLink conversion helpers
fun com.seoulentertainment.app.SubtitleFile.toLagradostSubtitleFile(): SubtitleFile {
    if (this is SubtitleFile) return this
    return SubtitleFile(this.lang, this.url, this.headers)
}

fun com.seoulentertainment.app.utils.ExtractorLink.toLagradostExtractorLink(): ExtractorLink {
    if (this is com.seoulentertainment.app.utils.DrmExtractorLink) {
        return DrmExtractorLink(
            source = this.source,
            name = this.name,
            url = this.url,
            referer = this.referer,
            quality = this.quality,
            headers = this.headers,
            extractorData = this.extractorData,
            type = this.type.toLagradostExtractorLinkType(),
            kid = this.kid,
            key = this.key,
            uuid = java.util.UUID.fromString(this.uuid.toString()),
            kty = this.kty,
            keyRequestParameters = this.keyRequestParameters,
            licenseUrl = this.licenseUrl
        )
    }
    return ExtractorLink(
        source = this.source,
        name = this.name,
        url = this.url,
        referer = this.referer,
        quality = this.quality,
        headers = this.headers,
        extractorData = this.extractorData,
        type = this.type.toLagradostExtractorLinkType(),
        audioTracks = this.audioTracks.map { it.toLagradostAudioFile() }
    )
}

fun getCurrentLocale(): String {
    return com.seoulentertainment.app.utils.getCurrentLocale()
}

// Top-level compatibility helper functions
fun getPacked(string: String): String? = com.seoulentertainment.app.utils.getPacked(string)

fun httpsify(url: String): String = com.seoulentertainment.app.utils.httpsify(url)

suspend fun loadExtractor(
    url: String,
    referer: String?,
    subtitleCallback: (SubtitleFile) -> Unit,
    callback: (ExtractorLink) -> Unit
): Boolean = com.seoulentertainment.app.utils.loadExtractor(
    url,
    referer ?: "",
    { subtitleCallback(it.toLagradostSubtitleFile()) },
    { callback(it.toLagradostExtractorLink()) }
)

suspend fun loadExtractor(
    url: String,
    subtitleCallback: (SubtitleFile) -> Unit,
    callback: (ExtractorLink) -> Unit
): Boolean = com.seoulentertainment.app.utils.loadExtractor(
    url,
    { subtitleCallback(it.toLagradostSubtitleFile()) },
    { callback(it.toLagradostExtractorLink()) }
)

fun getQualityFromName(qualityName: String?): Int {
    return com.seoulentertainment.app.utils.getQualityFromName(qualityName)
}

fun ExtractorApi.fixUrl(url: String): String {
    if (url.startsWith("http://") || url.startsWith("https://")) {
        return url
    }
    if (url.startsWith("//")) {
        return "https:$url"
    }
    return if (mainUrl.endsWith("/")) {
        mainUrl + url.removePrefix("/")
    } else {
        "$mainUrl/${url.removePrefix("/")}"
    }
}
