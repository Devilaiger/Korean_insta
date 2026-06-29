@file:Suppress("DEPRECATION", "DEPRECATION_ERROR")
package com.lagradost.cloudstream3

import com.seoulentertainment.app.HomePageResponse as HostHomePageResponse
import com.seoulentertainment.app.addDate
import com.seoulentertainment.app.LoadResponse as HostLoadResponse
import com.seoulentertainment.app.MainPageRequest as HostMainPageRequest
import com.seoulentertainment.app.SearchResponse as HostSearchResponse
import com.seoulentertainment.app.SearchResponseList as HostSearchResponseList
import com.seoulentertainment.app.SubtitleFile as HostSubtitleFile
import com.seoulentertainment.app.utils.ExtractorLink as HostExtractorLink
import com.seoulentertainment.app.TrailerData
import com.seoulentertainment.app.ActorData
import com.seoulentertainment.app.TvType as HostTvType
import com.seoulentertainment.app.Score as HostScore
import com.seoulentertainment.app.SearchQuality as HostSearchQuality
import com.seoulentertainment.app.utils.AppUtils.toJson
import com.seoulentertainment.app.fixUrl
import com.seoulentertainment.app.fixUrlNull
import com.lagradost.cloudstream3.SubtitleFile
import com.lagradost.cloudstream3.utils.ExtractorLink

data class MainPageData(
    val name: String,
    val data: String,
    val horizontalImages: Boolean = false
)

data class MainPageRequest(
    override val name: String,
    override val data: String,
    override val horizontalImages: Boolean
) : com.seoulentertainment.app.MainPageRequest(name, data, horizontalImages)

data class HomePageResponse(
    val items: List<HomePageList>,
    val hasNext: Boolean = false
)

data class HomePageList(
    val name: String,
    var list: List<SearchResponse>,
    val isHorizontalImages: Boolean = false
)

data class SearchResponseList(
    val list: List<SearchResponse>,
    override val hasNext: Boolean
) : com.seoulentertainment.app.SearchResponseList(list, hasNext)

abstract class MainAPI : com.seoulentertainment.app.MainAPI() {

    open val mainPageCompat: List<MainPageData> = emptyList()

    override val mainPage: List<com.seoulentertainment.app.MainPageData>
        get() = mainPageCompat.map {
            com.seoulentertainment.app.MainPageData(it.name, it.data, it.horizontalImages)
        }

    open suspend fun getMainPage(
        page: Int,
        request: MainPageRequest
    ): HomePageResponse? {
        throw NotImplementedError()
    }

    override suspend fun getMainPage(
        page: Int,
        request: HostMainPageRequest
    ): HostHomePageResponse? {
        val compatRequest = request as? MainPageRequest ?: MainPageRequest(request.name, request.data, request.horizontalImages)
        val result = getMainPage(page, compatRequest) ?: return null
        return HostHomePageResponse(
            items = result.items.map { item ->
                com.seoulentertainment.app.HomePageList(
                    name = item.name,
                    list = item.list,
                    isHorizontalImages = item.isHorizontalImages
                )
            },
            hasNext = result.hasNext
        )
    }

    override suspend fun search(query: String): List<SearchResponse>? {
        throw NotImplementedError()
    }

    override suspend fun search(query: String, page: Int): SearchResponseList? {
        val searchResults = search(query) ?: return null
        return SearchResponseList(searchResults, false)
    }

    override suspend fun quickSearch(query: String): List<SearchResponse>? {
        throw NotImplementedError()
    }

    override suspend fun load(url: String): LoadResponse? {
        throw NotImplementedError()
    }

    open suspend fun loadLinks(
        data: String,
        isCasting: Boolean,
        subtitleCallback: (SubtitleFile) -> Unit,
        callback: (ExtractorLink) -> Unit,
        compatibilityDummy: Boolean
    ): Boolean {
        return false
    }

    override suspend fun loadLinks(
        data: String,
        isCasting: Boolean,
        subtitleCallback: (HostSubtitleFile) -> Unit,
        callback: (HostExtractorLink) -> Unit
    ): Boolean = kotlin.coroutines.intrinsics.suspendCoroutineUninterceptedOrReturn { cont ->
        val method = this.javaClass.methods.firstOrNull { m ->
            m.name == "loadLinks" &&
            m.parameterCount == 5 &&
            m.parameterTypes[0] == String::class.java &&
            m.parameterTypes[1] == java.lang.Boolean.TYPE &&
            m.parameterTypes[2] == kotlin.jvm.functions.Function1::class.java &&
            m.parameterTypes[3] == kotlin.jvm.functions.Function1::class.java &&
            kotlin.coroutines.Continuation::class.java.isAssignableFrom(m.parameterTypes[4])
        }

        if (method != null) {
            val wrappedSubtitleCallback = { subtitle: Any ->
                subtitleCallback(subtitle as HostSubtitleFile)
            }
            val wrappedCallback = { link: Any ->
                callback(link as HostExtractorLink)
            }
            try {
                val res = method.invoke(this, data, isCasting, wrappedSubtitleCallback, wrappedCallback, cont)
                if (res === kotlin.coroutines.intrinsics.COROUTINE_SUSPENDED) {
                    kotlin.coroutines.intrinsics.COROUTINE_SUSPENDED
                } else {
                    res as Boolean
                }
            } catch (e: Exception) {
                false
            }
        } else {
            false
        }
    }

    override val supportedTypes: Set<com.seoulentertainment.app.TvType>
        get() {
            val rawTypes = getRawSupportedTypes()
            return rawTypes.mapNotNull {
                val name = try {
                    it?.javaClass?.getMethod("name")?.invoke(it) as? String
                } catch (e: Exception) {
                    null
                }
                if (name != null) {
                    try {
                        com.seoulentertainment.app.TvType.valueOf(name)
                    } catch (e: Exception) {
                        null
                    }
                } else null
            }.toSet()
        }

    private fun getRawSupportedTypes(): Set<*> {
        return try {
            this::class.java.getMethod("getSupportedTypes").invoke(this) as Set<*>
        } catch (e: Exception) {
            emptySet<Any>()
        }
    }
}

// Package-level helper functions for MainAPIKt:

fun MainAPI.newMovieSearchResponse(
    name: String,
    url: String,
    type: TvType = TvType.Movie,
    fix: Boolean = true,
    initializer: MovieSearchResponse.() -> Unit = { },
): MovieSearchResponse {
    val builder = MovieSearchResponse(
        name = name,
        url = if (fix) fixUrl(url) else url,
        apiName = this.name,
        type = type.toHostTvType()
    )
    builder.initializer()
    return builder
}

fun MainAPI.newTvSeriesSearchResponse(
    name: String,
    url: String,
    type: TvType = TvType.TvSeries,
    fix: Boolean = true,
    initializer: TvSeriesSearchResponse.() -> Unit = { },
): TvSeriesSearchResponse {
    val builder = TvSeriesSearchResponse(
        name = name,
        url = if (fix) fixUrl(url) else url,
        apiName = this.name,
        type = type.toHostTvType()
    )
    builder.initializer()
    return builder
}

fun MainAPI.newAnimeSearchResponse(
    name: String,
    url: String,
    type: TvType = TvType.Anime,
    fix: Boolean = true,
    initializer: AnimeSearchResponse.() -> Unit = { },
): AnimeSearchResponse {
    val builder = AnimeSearchResponse(
        name = name,
        url = if (fix) fixUrl(url) else url,
        apiName = this.name,
        type = type.toHostTvType()
    )
    builder.initializer()
    return builder
}

fun MainAPI.newTorrentSearchResponse(
    name: String,
    url: String,
    type: TvType = TvType.Torrent,
    fix: Boolean = true,
    initializer: TorrentSearchResponse.() -> Unit = { },
): TorrentSearchResponse {
    val builder = TorrentSearchResponse(
        name = name,
        url = if (fix) fixUrl(url) else url,
        apiName = this.name,
        type = type.toHostTvType()
    )
    builder.initializer()
    return builder
}

fun MainAPI.newLiveSearchResponse(
    name: String,
    url: String,
    type: TvType = TvType.Live,
    fix: Boolean = true,
    initializer: LiveSearchResponse.() -> Unit = { },
): LiveSearchResponse {
    val builder = LiveSearchResponse(
        name = name,
        url = if (fix) fixUrl(url) else url,
        apiName = this.name,
        type = type.toHostTvType()
    )
    builder.initializer()
    return builder
}

suspend fun <T> MainAPI.newMovieLoadResponse(
    name: String,
    url: String,
    type: TvType,
    data: T,
    initializer: suspend MovieLoadResponse.() -> Unit = { }
): MovieLoadResponse {
    val dataUrl = if (data is String) data else data?.toJson() ?: ""
    val builder = MovieLoadResponse(
        name = name,
        url = url,
        apiName = this.name,
        type = type.toHostTvType() ?: HostTvType.Movie,
        dataUrl = dataUrl,
        comingSoon = dataUrl.isBlank()
    )
    builder.initializer()
    return builder
}

suspend fun MainAPI.newMovieLoadResponse(
    name: String,
    url: String,
    type: TvType,
    dataUrl: String,
    initializer: suspend MovieLoadResponse.() -> Unit = { }
): MovieLoadResponse {
    return newMovieLoadResponse<String>(
        name = name,
        url = url,
        type = type,
        data = dataUrl,
        initializer = initializer
    )
}

suspend fun MainAPI.newTvSeriesLoadResponse(
    name: String,
    url: String,
    type: TvType,
    episodes: List<Episode>,
    initializer: suspend TvSeriesLoadResponse.() -> Unit = { }
): TvSeriesLoadResponse {
    val builder = TvSeriesLoadResponse(
        name = name,
        url = url,
        apiName = this.name,
        type = type.toHostTvType() ?: HostTvType.TvSeries,
        episodes = episodes,
        comingSoon = episodes.isEmpty()
    )
    builder.initializer()
    return builder
}

suspend fun MainAPI.newAnimeLoadResponse(
    name: String,
    url: String,
    type: TvType,
    episodes: Map<DubStatus, List<Episode>>,
    initializer: suspend AnimeLoadResponse.() -> Unit = { }
): AnimeLoadResponse {
    val builder = AnimeLoadResponse(
        name = name,
        url = url,
        apiName = this.name,
        type = type.toHostTvType() ?: HostTvType.Anime,
        episodes = episodes.toMutableMap(),
        comingSoon = episodes.isEmpty()
    )
    builder.initializer()
    return builder
}

suspend fun MainAPI.newAnimeLoadResponse(
    name: String,
    url: String,
    type: TvType,
    comingSoonIfNone: Boolean = true,
    initializer: suspend AnimeLoadResponse.() -> Unit = { }
): AnimeLoadResponse {
    val builder = AnimeLoadResponse(
        name = name,
        url = url,
        apiName = this.name,
        type = type.toHostTvType() ?: HostTvType.Anime,
        comingSoon = comingSoonIfNone
    )
    builder.initializer()
    return builder
}

suspend fun MainAPI.newTorrentLoadResponse(
    name: String,
    url: String,
    type: TvType,
    magnet: String?,
    torrent: String?,
    initializer: suspend TorrentLoadResponse.() -> Unit = { }
): TorrentLoadResponse {
    val builder = TorrentLoadResponse(
        name = name,
        url = url,
        apiName = this.name,
        type = type.toHostTvType() ?: HostTvType.Torrent,
        magnet = magnet,
        torrent = torrent,
        comingSoon = magnet.isNullOrBlank() && torrent.isNullOrBlank()
    )
    builder.initializer()
    return builder
}

suspend fun MainAPI.newLiveStreamLoadResponse(
    name: String,
    url: String,
    type: TvType,
    dataUrl: String,
    initializer: suspend LiveStreamLoadResponse.() -> Unit = { }
): LiveStreamLoadResponse {
    val builder = LiveStreamLoadResponse(
        name = name,
        url = url,
        apiName = this.name,
        type = type.toHostTvType() ?: HostTvType.Live,
        dataUrl = dataUrl,
        comingSoon = dataUrl.isBlank()
    )
    builder.initializer()
    return builder
}


fun MainAPI.newEpisode(
    url: String,
    initializer: Episode.() -> Unit = { },
    fix: Boolean = true,
): Episode {
    val builder = Episode(
        data = if (fix) fixUrl(url) else url
    )
    builder.initializer()
    return builder
}

fun <T> MainAPI.newEpisode(
    data: T,
    initializer: Episode.() -> Unit = { }
): Episode {
    if (data is String) return newEpisode(
        url = data,
        initializer = initializer
    )

    val builder = Episode(
        data = data?.toJson() ?: throw com.seoulentertainment.app.ErrorLoadingException("invalid newEpisode")
    )
    builder.initializer()
    return builder
}

fun newEpisode(
    data: String,
    initializer: Episode.() -> Unit = { }
): Episode {
    val builder = Episode(data)
    builder.initializer()
    return builder
}

fun newHomePageResponse(
    name: String,
    list: List<SearchResponse>,
    hasNext: Boolean? = null,
): HomePageResponse {
    return HomePageResponse(
        listOf(HomePageList(name, list)),
        hasNext = hasNext ?: list.isNotEmpty()
    )
}

fun newHomePageResponse(
    data: MainPageRequest,
    list: List<SearchResponse>,
    hasNext: Boolean? = null,
): HomePageResponse {
    return HomePageResponse(
        listOf(HomePageList(data.name, list, data.horizontalImages)),
        hasNext = hasNext ?: list.isNotEmpty()
    )
}

fun newHomePageResponse(list: HomePageList, hasNext: Boolean? = null): HomePageResponse {
    return HomePageResponse(listOf(list), hasNext = hasNext ?: list.list.isNotEmpty())
}

fun newHomePageResponse(list: List<HomePageList>, hasNext: Boolean? = null): HomePageResponse {
    return HomePageResponse(list, hasNext = hasNext ?: list.any { it.list.isNotEmpty() })
}

fun newSearchResponseList(
    list: List<SearchResponse>,
    hasNext: Boolean? = null,
): SearchResponseList {
    return SearchResponseList(
        list,
        hasNext = hasNext ?: list.isNotEmpty()
    )
}

fun List<SearchResponse>.toNewSearchResponseList(hasNext: Boolean? = null) : SearchResponseList {
    return newSearchResponseList(this, hasNext)
}

fun mainPage(url: String, name: String, horizontalImages: Boolean = false): MainPageData {
    return MainPageData(name = name, data = url, horizontalImages = horizontalImages)
}

fun mainPageOf(vararg elements: MainPageData): List<MainPageData> {
    return elements.toList()
}

fun mainPageOf(vararg elements: Pair<String, String>): List<MainPageData> {
    return elements.map { (url, name) -> MainPageData(name = name, data = url) }
}

fun base64Decode(string: String): String {
    return com.seoulentertainment.app.base64Decode(string)
}

fun base64DecodeArray(string: String): ByteArray {
    return com.seoulentertainment.app.base64DecodeArray(string)
}

fun base64Encode(array: ByteArray): String {
    return com.seoulentertainment.app.base64Encode(array)
}

suspend fun newSubtitleFile(
    lang: String,
    url: String,
    headers: Map<String, String>? = null,
    initializer: suspend SubtitleFile.() -> Unit = { }
): SubtitleFile {
    val builder = SubtitleFile(
        langCompat = lang,
        urlCompat = url,
        headersCompat = headers
    )
    builder.initializer()
    return builder
}

@Deprecated("Backwards compatibility", level = DeprecationLevel.HIDDEN)
suspend fun newSubtitleFile(
    lang: String,
    url: String,
    initializer: suspend SubtitleFile.() -> Unit = { }
): SubtitleFile {
    val builder = SubtitleFile(
        langCompat = lang,
        urlCompat = url,
        headersCompat = null
    )
    builder.initializer()
    return builder
}

class ErrorLoadingException(message: String? = null) : com.seoulentertainment.app.ErrorLoadingException(message)

val mapper: com.fasterxml.jackson.databind.json.JsonMapper
    get() = com.seoulentertainment.app.mapper

fun Episode.addDate(date: String?, format: String = "yyyy-MM-dd") {
    val hostEp = this.toHostEpisode()
    hostEp.addDate(date, format)
    this.date = hostEp.date
}

fun Episode.addDate(date: java.util.Date?) {
    val hostEp = this.toHostEpisode()
    hostEp.addDate(date)
    this.date = hostEp.date
}

