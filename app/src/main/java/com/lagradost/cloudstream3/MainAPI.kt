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
import com.seoulentertainment.app.fixUrlNull
import com.lagradost.cloudstream3.SubtitleFile
import com.lagradost.cloudstream3.utils.ExtractorLink
import com.lagradost.cloudstream3.utils.toLagradostExtractorLink
import com.lagradost.cloudstream3.syncproviders.toHostSyncIdName
import com.lagradost.cloudstream3.syncproviders.toLagradostSyncIdName
import com.seoulentertainment.app.addDub
import com.seoulentertainment.app.addSub
import com.lagradost.cloudstream3.toHostSearchResponse

fun MainAPI.fixUrl(url: String): String {
    if (url.startsWith("http://") || url.startsWith("https://") || url.startsWith("{") || url.startsWith("[")) {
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

fun MainAPI.fixUrlNull(url: String?): String? {
    if (url == null) return null
    return fixUrl(url)
}

const val USER_AGENT = "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/124.0.0.0 Safari/537.36"

fun fixTitle(str: String): String = com.seoulentertainment.app.fixTitle(str)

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
    val items: List<SearchResponse>,
    val hasNext: Boolean
) {
    val list: List<SearchResponse> get() = items
}

abstract class MainAPI {
    companion object {
        var settingsForProvider: com.seoulentertainment.app.SettingsJson = com.seoulentertainment.app.SettingsJson()
    }

    open var name = "NONE"
    open var mainUrl = "NONE"
    open var storedCredentials: String? = null
    open var canBeOverridden: Boolean = true
    open var sequentialMainPage: Boolean = false
    open var sequentialMainPageDelay: Long = 0L
    open var sequentialMainPageScrollDelay: Long = 0L
    open var lang = "en"
    open val instantLinkLoading = false
    open val hasChromecastSupport = true
    open val hasDownloadSupport = true
    open val usesWebView = false
    var sourcePlugin: String? = null
    open val hasMainPage = false
    open val hasQuickSearch = false
    open val loadLinksTimeoutMs: Long? = null
    open val getMainPageTimeoutMs: Long? = null
    open val searchTimeoutMs: Long? = null
    open val quickSearchTimeoutMs: Long? = null
    open val loadTimeoutMs: Long? = null

    open val supportedSyncNames = setOf<com.lagradost.cloudstream3.syncproviders.SyncIdName>()
    open val supportedTypes = setOf(
        TvType.Movie,
        TvType.TvSeries,
        TvType.Cartoon,
        TvType.Anime,
        TvType.OVA,
    )
    open val vpnStatus = VPNStatus.None
    open val providerType = ProviderType.DirectProvider
    open val mainPage = listOf(MainPageData("", "", false))

    open suspend fun getMainPage(
        page: Int,
        request: MainPageRequest,
    ): HomePageResponse? {
        throw NotImplementedError()
    }

    open suspend fun search(query: String, page: Int): SearchResponseList? {
        val searchResults = search(query) ?: return null
        return SearchResponseList(items = searchResults, hasNext = false)
    }

    open suspend fun search(query: String): List<SearchResponse>? {
        throw NotImplementedError()
    }

    open suspend fun quickSearch(query: String): List<SearchResponse>? {
        throw NotImplementedError()
    }

    open suspend fun load(url: String): LoadResponse? {
        throw NotImplementedError()
    }

    open suspend fun extractorVerifierJob(extractorData: String?) {
        throw NotImplementedError()
    }

    open suspend fun loadLinks(
        data: String,
        isCasting: Boolean,
        subtitleCallback: (SubtitleFile) -> Unit,
        callback: (ExtractorLink) -> Unit
    ): Boolean {
        throw NotImplementedError()
    }

    open suspend fun getLoadUrl(name: com.lagradost.cloudstream3.syncproviders.SyncIdName, id: String): String? {
        return null
    }

    open fun getVideoInterceptor(extractorLink: com.lagradost.cloudstream3.utils.ExtractorLink): okhttp3.Interceptor? {
        return null
    }
}

class MainAPIProxy(val compatApi: MainAPI) : com.seoulentertainment.app.MainAPI() {
    override var name: String
        get() = compatApi.name
        set(value) { compatApi.name = value }

    override var mainUrl: String
        get() = compatApi.mainUrl
        set(value) { compatApi.mainUrl = value }

    override var storedCredentials: String?
        get() = compatApi.storedCredentials
        set(value) { compatApi.storedCredentials = value }

    override var canBeOverridden: Boolean
        get() = compatApi.canBeOverridden
        set(value) { compatApi.canBeOverridden = value }

    override var sequentialMainPage: Boolean
        get() = compatApi.sequentialMainPage
        set(value) { compatApi.sequentialMainPage = value }

    override var sequentialMainPageDelay: Long
        get() = compatApi.sequentialMainPageDelay
        set(value) { compatApi.sequentialMainPageDelay = value }

    override var sequentialMainPageScrollDelay: Long
        get() = compatApi.sequentialMainPageScrollDelay
        set(value) { compatApi.sequentialMainPageScrollDelay = value }

    override var lang: String
        get() = compatApi.lang
        set(value) { compatApi.lang = value }

    override val instantLinkLoading: Boolean
        get() = compatApi.instantLinkLoading

    override val hasChromecastSupport: Boolean
        get() = compatApi.hasChromecastSupport

    override val hasDownloadSupport: Boolean
        get() = compatApi.hasDownloadSupport

    override val usesWebView: Boolean
        get() = compatApi.usesWebView

    init {
        this.sourcePlugin = compatApi.sourcePlugin
    }

    override val hasMainPage: Boolean
        get() = compatApi.hasMainPage

    override val hasQuickSearch: Boolean
        get() = compatApi.hasQuickSearch

    override val loadLinksTimeoutMs: Long?
        get() = compatApi.loadLinksTimeoutMs

    override val getMainPageTimeoutMs: Long?
        get() = compatApi.getMainPageTimeoutMs

    override val searchTimeoutMs: Long?
        get() = compatApi.searchTimeoutMs

    override val quickSearchTimeoutMs: Long?
        get() = compatApi.quickSearchTimeoutMs

    override val loadTimeoutMs: Long?
        get() = compatApi.loadTimeoutMs

    override val supportedSyncNames: Set<com.seoulentertainment.app.syncproviders.SyncIdName>
        get() = compatApi.supportedSyncNames.map { it.toHostSyncIdName() }.toSet()

    override val supportedTypes: Set<com.seoulentertainment.app.TvType>
        get() = compatApi.supportedTypes.map { it.toHostTvType() }.toSet()

    override val vpnStatus: com.seoulentertainment.app.VPNStatus
        get() = compatApi.vpnStatus.toHostVPNStatus()

    override val providerType: com.seoulentertainment.app.ProviderType
        get() = compatApi.providerType.toHostProviderType()

    override val mainPage: List<com.seoulentertainment.app.MainPageData>
        get() = compatApi.mainPage.map {
            com.seoulentertainment.app.MainPageData(it.name, it.data, it.horizontalImages)
        }

    override suspend fun getMainPage(
        page: Int,
        request: com.seoulentertainment.app.MainPageRequest,
    ): com.seoulentertainment.app.HomePageResponse? {
        val compatRequest = MainPageRequest(request.name, request.data, request.horizontalImages)
        val result = compatApi.getMainPage(page, compatRequest) ?: return null
        return com.seoulentertainment.app.HomePageResponse(
            items = result.items.map { item ->
                com.seoulentertainment.app.HomePageList(
                    name = item.name,
                    list = item.list.map { it.toHostSearchResponse() },
                    isHorizontalImages = item.isHorizontalImages
                )
            },
            hasNext = result.hasNext
        )
    }

    override suspend fun search(query: String, page: Int): com.seoulentertainment.app.SearchResponseList? {
        val result = compatApi.search(query, page) ?: return null
        return com.seoulentertainment.app.SearchResponseList(
            items = result.list.map { it.toHostSearchResponse() },
            hasNext = result.hasNext
        )
    }

    override suspend fun search(query: String): List<com.seoulentertainment.app.SearchResponse>? {
        return compatApi.search(query)?.map { it.toHostSearchResponse() }
    }

    override suspend fun quickSearch(query: String): List<com.seoulentertainment.app.SearchResponse>? {
        return compatApi.quickSearch(query)?.map { it.toHostSearchResponse() }
    }

    override suspend fun load(url: String): com.seoulentertainment.app.LoadResponse? {
        return compatApi.load(url)?.toHostLoadResponse()
    }

    override suspend fun extractorVerifierJob(extractorData: String?) {
        compatApi.extractorVerifierJob(extractorData)
    }

    override suspend fun loadLinks(
        data: String,
        isCasting: Boolean,
        subtitleCallback: (com.seoulentertainment.app.SubtitleFile) -> Unit,
        callback: (com.seoulentertainment.app.utils.ExtractorLink) -> Unit
    ): Boolean {
        return compatApi.loadLinks(data, isCasting, { sub ->
            subtitleCallback(com.seoulentertainment.app.SubtitleFile(sub.lang, sub.url, sub.headers))
        }, { link ->
            callback(link.toHostExtractorLink())
        })
    }

    override suspend fun getLoadUrl(name: com.seoulentertainment.app.syncproviders.SyncIdName, id: String): String? {
        return compatApi.getLoadUrl(name.toLagradostSyncIdName(), id)
    }

    override fun getVideoInterceptor(extractorLink: com.seoulentertainment.app.utils.ExtractorLink): okhttp3.Interceptor? {
        return compatApi.getVideoInterceptor(extractorLink.toLagradostExtractorLink())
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
        type = type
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
        type = type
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
        type = type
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
        type = type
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
        type = type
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
        type = type,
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
        type = type,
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
        type = type,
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
        type = type,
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
        type = type,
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
    dataUrl: String,
    initializer: suspend LiveStreamLoadResponse.() -> Unit = { }
): LiveStreamLoadResponse {
    val builder = LiveStreamLoadResponse(
        name = name,
        url = url,
        apiName = this.name,
        type = TvType.Live,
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
        items = list,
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

fun com.lagradost.cloudstream3.AnimeSearchResponse.addDub(episodes: Int?) {
    if (episodes == null || episodes <= 0) return
    val status = com.seoulentertainment.app.DubStatus.Dubbed
    this.dubStatus = this.dubStatus?.also { it.add(status) } ?: java.util.EnumSet.of(status)
    if (episodes > 0) {
        this.episodes[status] = episodes
    }
}

fun com.lagradost.cloudstream3.AnimeSearchResponse.addSub(episodes: Int?) {
    if (episodes == null || episodes <= 0) return
    val status = com.seoulentertainment.app.DubStatus.Subbed
    this.dubStatus = this.dubStatus?.also { it.add(status) } ?: java.util.EnumSet.of(status)
    if (episodes > 0) {
        this.episodes[status] = episodes
    }
}

fun AnimeLoadResponse.addEpisodes(status: DubStatus, episodes: List<Episode>?) {
    if (episodes.isNullOrEmpty()) return
    this.episodes[status] = (this.episodes[status] ?: emptyList()) + episodes
}

fun SearchResponse.addQuality(quality: String) {
    this.quality = getQualityFromString(quality)
}

fun SearchResponse.addPoster(url: String?, headers: Map<String, String>? = null) {
    this.posterUrl = url
    this.posterHeaders = headers
}

fun LoadResponse.addPoster(url: String?, headers: Map<String, String>? = null) {
    this.posterUrl = url
    this.posterHeaders = headers
}



