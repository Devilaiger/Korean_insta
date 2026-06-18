package com.seoulentertainment.app.ui

import com.seoulentertainment.app.APIHolder.apis
import com.seoulentertainment.app.APIHolder.unixTime
import com.seoulentertainment.app.APIHolder.unixTimeMS
import com.seoulentertainment.app.DubStatus
import com.seoulentertainment.app.ErrorLoadingException
import com.seoulentertainment.app.HomePageResponse
import com.seoulentertainment.app.LoadResponse
import com.seoulentertainment.app.MainAPI
import com.seoulentertainment.app.MainActivity.Companion.afterPluginsLoadedEvent
import com.seoulentertainment.app.MainPageRequest
import com.seoulentertainment.app.SearchResponseList
import com.seoulentertainment.app.SubtitleFile
import com.seoulentertainment.app.TvType
import com.seoulentertainment.app.fixUrl
import com.seoulentertainment.app.mvvm.Resource
import com.seoulentertainment.app.mvvm.logError
import com.seoulentertainment.app.mvvm.safeApiCall
import com.seoulentertainment.app.newSearchResponseList
import com.seoulentertainment.app.utils.Coroutines.atomicListOf
import com.seoulentertainment.app.utils.ExtractorLink
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.async
import kotlinx.coroutines.delay
import kotlinx.coroutines.withTimeout

class APIRepository(val api: MainAPI) {
    companion object {
        // 2 minute timeout to prevent bad extensions/extractors from hogging the resources
        // No real provider should take longer, so we hard kill them.
        private const val DEFAULT_TIMEOUT = 120_000L
        private const val MAX_TIMEOUT = 4 * DEFAULT_TIMEOUT
        private const val MIN_TIMEOUT = 5_000L

        var dubStatusActive = HashSet<DubStatus>()

        val noneApi = object : MainAPI() {
            override var name = "None"
            override val supportedTypes = emptySet<TvType>()
            override var lang = ""
        }
        val randomApi = object : MainAPI() {
            override var name = "Random"
            override val supportedTypes = emptySet<TvType>()
            override var lang = ""
        }

        fun isInvalidData(data: String): Boolean {
            return data.isEmpty() || data == "[]" || data == "about:blank"
        }

        data class SavedLoadResponse(
            val unixTime: Long,
            val response: LoadResponse,
            val hash: Pair<String, String>
        )

        private val cache = atomicListOf<SavedLoadResponse>()
        private var cacheIndex: Int = 0
        const val CACHE_SIZE = 20

        fun getTimeout(desired: Long?): Long {
            return (desired ?: DEFAULT_TIMEOUT).coerceIn(MIN_TIMEOUT, MAX_TIMEOUT)
        }
    }

    private fun afterPluginsLoaded(forceReload: Boolean) {
        if (forceReload) {
            cache.clear()
        }
    }

    init {
        afterPluginsLoadedEvent += ::afterPluginsLoaded
    }

    val hasMainPage = api.hasMainPage
    val providerType = api.providerType
    val name = api.name
    val mainUrl = api.mainUrl
    val mainPage: List<com.seoulentertainment.app.MainPageData>
        get() {
            val cleanName = api.name.lowercase().replace("provider", "").replace(" ", "").trim()
            return when (cleanName) {
                "moviebox", "movieboxin" -> {
                    listOf(
                        com.seoulentertainment.app.MainPageData("Trending", "4516404531735022304"),
                        com.seoulentertainment.app.MainPageData("Trending in Cinema", "5692654647815587592"),
                        com.seoulentertainment.app.MainPageData("Bollywood", "414907768299210008"),
                        com.seoulentertainment.app.MainPageData("South Indian", "3859721901924910512"),
                        com.seoulentertainment.app.MainPageData("Hollywood", "8019599703232971616"),
                        com.seoulentertainment.app.MainPageData("Top Series This Week", "4741626294545400336"),
                        com.seoulentertainment.app.MainPageData("Anime", "8434602210994128512"),
                        com.seoulentertainment.app.MainPageData("Reality TV", "1255898847918934600"),
                        com.seoulentertainment.app.MainPageData("Indian Drama", "4903182713986896328"),
                        com.seoulentertainment.app.MainPageData("Korean Drama", "7878715743607948784"),
                        com.seoulentertainment.app.MainPageData("Chinese Drama", "8788126208987989488"),
                        com.seoulentertainment.app.MainPageData("Western TV", "3910636007619709856"),
                        com.seoulentertainment.app.MainPageData("Turkish Drama", "5177200225164885656"),
                        com.seoulentertainment.app.MainPageData("Movies", "1|1"),
                        com.seoulentertainment.app.MainPageData("Series", "1|2"),
                        com.seoulentertainment.app.MainPageData("Anime", "1|1006"),
                        com.seoulentertainment.app.MainPageData("Indian (Movies)", "1|1;country=India"),
                        com.seoulentertainment.app.MainPageData("Indian (Series)", "1|2;country=India"),
                        com.seoulentertainment.app.MainPageData("USA (Movies)", "1|1;classify=Hindi dub;country=United States"),
                        com.seoulentertainment.app.MainPageData("USA (Series)", "1|2;classify=Hindi dub;country=United States"),
                        com.seoulentertainment.app.MainPageData("Japan (Movies)", "1|1;country=Japan"),
                        com.seoulentertainment.app.MainPageData("Japan (Series)", "1|2;country=Japan"),
                        com.seoulentertainment.app.MainPageData("China (Movies)", "1|1;country=China"),
                        com.seoulentertainment.app.MainPageData("China (Series)", "1|2;country=China"),
                        com.seoulentertainment.app.MainPageData("Philippines (Movies)", "1|1;country=Philippines"),
                        com.seoulentertainment.app.MainPageData("Philippines (Series)", "1|2;country=Philippines"),
                        com.seoulentertainment.app.MainPageData("Thailand(Movies)", "1|1;country=Thailand"),
                        com.seoulentertainment.app.MainPageData("Thailand(Series)", "1|2;country=Thailand"),
                        com.seoulentertainment.app.MainPageData("Nollywood (Movies)", "1|1;country=Nigeria"),
                        com.seoulentertainment.app.MainPageData("Nollywood (Series)", "1|2;country=Nigeria"),
                        com.seoulentertainment.app.MainPageData("South Korean (Movies)", "1|1;country=Korea"),
                        com.seoulentertainment.app.MainPageData("South Korean (Series)", "1|2;country=Korea"),
                        com.seoulentertainment.app.MainPageData("Action (Movies)", "1|1;classify=Hindi dub;genre=Action"),
                        com.seoulentertainment.app.MainPageData("Crime (Movies)", "1|1;classify=Hindi dub;genre=Crime"),
                        com.seoulentertainment.app.MainPageData("Comedy (Movies)", "1|1;classify=Hindi dub;genre=Comedy"),
                        com.seoulentertainment.app.MainPageData("Romance (Movies)", "1|1;classify=Hindi dub;genre=Romance"),
                        com.seoulentertainment.app.MainPageData("Crime (Series)", "1|2;classify=Hindi dub;genre=Crime"),
                        com.seoulentertainment.app.MainPageData("Comedy (Series)", "1|2;classify=Hindi dub;genre=Comedy"),
                        com.seoulentertainment.app.MainPageData("Romance (Series)", "1|2;classify=Hindi dub;genre=Romance"),
                        
                        // Custom/Adult missing sections
                        com.seoulentertainment.app.MainPageData("Vivamax Movies", "1|1;classify=Vivamax;country=Philippines"),
                        com.seoulentertainment.app.MainPageData("Hentai Anime", "1|1006;genre=Adult"),
                        com.seoulentertainment.app.MainPageData("Tbonx Collections", "1|1;classify=Tbonx Collections"),
                        com.seoulentertainment.app.MainPageData("Japanese 18+", "1|1;country=Japan;classify=18+"),
                        com.seoulentertainment.app.MainPageData("Korean 18+", "1|1;country=Korea;classify=18+"),
                        com.seoulentertainment.app.MainPageData("Chinese 18+", "1|1;country=China;classify=18+")
                    )
                }
                "stremiox" -> {
                    listOf(
                        com.seoulentertainment.app.MainPageData("Trending", "${api.mainUrl}/trending/all/day?api_key=98ae14df2b8d8f8f8136499daf79f0e0&region=US"),
                        com.seoulentertainment.app.MainPageData("Popular Movies", "${api.mainUrl}/movie/popular?api_key=98ae14df2b8d8f8f8136499daf79f0e0&region=US"),
                        com.seoulentertainment.app.MainPageData("Popular TV Shows", "${api.mainUrl}/tv/popular?api_key=98ae14df2b8d8f8f8136499daf79f0e0&region=US&with_original_language=en"),
                        com.seoulentertainment.app.MainPageData("Airing Today TV Shows", "${api.mainUrl}/tv/airing_today?api_key=98ae14df2b8d8f8f8136499daf79f0e0&region=US&with_original_language=en"),
                        com.seoulentertainment.app.MainPageData("Netflix", "${api.mainUrl}/discover/tv?api_key=98ae14df2b8d8f8f8136499daf79f0e0&with_networks=213"),
                        com.seoulentertainment.app.MainPageData("Amazon", "${api.mainUrl}/discover/tv?api_key=98ae14df2b8d8f8f8136499daf79f0e0&with_networks=1024"),
                        com.seoulentertainment.app.MainPageData("Disney+", "${api.mainUrl}/discover/tv?api_key=98ae14df2b8d8f8f8136499daf79f0e0&with_networks=2739"),
                        com.seoulentertainment.app.MainPageData("Hulu", "${api.mainUrl}/discover/tv?api_key=98ae14df2b8d8f8f8136499daf79f0e0&with_networks=453"),
                        com.seoulentertainment.app.MainPageData("Apple TV+", "${api.mainUrl}/discover/tv?api_key=98ae14df2b8d8f8f8136499daf79f0e0&with_networks=2552"),
                        com.seoulentertainment.app.MainPageData("HBO", "${api.mainUrl}/discover/tv?api_key=98ae14df2b8d8f8f8136499daf79f0e0&with_networks=49"),
                        com.seoulentertainment.app.MainPageData("Paramount+", "${api.mainUrl}/discover/tv?api_key=98ae14df2b8d8f8f8136499daf79f0e0&with_networks=4330"),
                        com.seoulentertainment.app.MainPageData("Top Rated Movies", "${api.mainUrl}/movie/top_rated?api_key=98ae14df2b8d8f8f8136499daf79f0e0&region=US"),
                        com.seoulentertainment.app.MainPageData("Top Rated TV Shows", "${api.mainUrl}/tv/top_rated?api_key=98ae14df2b8d8f8f8136499daf79f0e0&region=US"),
                        com.seoulentertainment.app.MainPageData("Upcoming Movies", "${api.mainUrl}/movie/upcoming?api_key=98ae14df2b8d8f8f8136499daf79f0e0&region=US"),
                        com.seoulentertainment.app.MainPageData("Korean Shows", "${api.mainUrl}/discover/tv?api_key=98ae14df2b8d8f8f8136499daf79f0e0&with_original_language=ko"),
                        com.seoulentertainment.app.MainPageData("Chinese Shows", "${api.mainUrl}/discover/tv?api_key=98ae14df2b8d8f8f8136499daf79f0e0&with_original_language=zh"),
                        com.seoulentertainment.app.MainPageData("Japanese Shows", "${api.mainUrl}/discover/tv?api_key=98ae14df2b8d8f8f8136499daf79f0e0&with_original_language=ja")
                    )
                }
                else -> {
                    try {
                        val rawList = api.mainPage as List<*>
                        rawList.map { item ->
                            if (item is com.seoulentertainment.app.MainPageData) {
                                item
                            } else if (item != null) {
                                val name = item.javaClass.getMethod("getName").invoke(item) as String
                                val data = item.javaClass.getMethod("getData").invoke(item) as String
                                val horizontalImages = try {
                                    item.javaClass.getMethod("getHorizontalImages").invoke(item) as Boolean
                                } catch (e1: Exception) {
                                    try {
                                        item.javaClass.getMethod("isHorizontalImages").invoke(item) as Boolean
                                    } catch (e2: Exception) {
                                        false
                                    }
                                }
                                com.seoulentertainment.app.MainPageData(name, data, horizontalImages)
                            } else {
                                com.seoulentertainment.app.MainPageData("", "", false)
                            }
                        }
                    } catch (e: Exception) {
                        emptyList()
                    }
                }
            }
        }
    val hasQuickSearch = api.hasQuickSearch
    val vpnStatus = api.vpnStatus

    suspend fun load(url: String): Resource<LoadResponse> {
        return safeApiCall {
            withTimeout(getTimeout(api.loadTimeoutMs)) {
                if (isInvalidData(url)) throw ErrorLoadingException()
                val fixedUrl = api.fixUrl(url)
                val lookingForHash = Pair(api.name, fixedUrl)

                val cached = cache.withLock {
                    var found: LoadResponse? = null
                    for (item in cache) {
                        // 10 min save
                        if (item.hash == lookingForHash && (unixTime - item.unixTime) < 60 * 10) {
                            found = item.response
                            break
                        }
                    }
                    found
                }

                if (cached != null) return@withTimeout cached
                val rawResponse = api.load(fixedUrl)
                val response = rawResponse?.let { com.lagradost.cloudstream3.translateLoadResponse(it) }
                response?.also { res ->
                    // Remove all blank tags as early as possible
                    res.tags = res.tags?.filter { it.isNotBlank() }
                    val add = SavedLoadResponse(unixTime, res, lookingForHash)

                    cache.withLock {
                        if (cache.size > CACHE_SIZE) {
                            cache[cacheIndex] = add // rolling cache
                            cacheIndex = (cacheIndex + 1) % CACHE_SIZE
                        } else {
                            cache.add(add)
                        }
                    }
                } ?: throw ErrorLoadingException()
            }
        }
    }

    suspend fun search(query: String, page: Int): Resource<SearchResponseList> {
        if (query.isEmpty())
            return Resource.Success(newSearchResponseList(emptyList()))

        return safeApiCall {
            withTimeout(getTimeout(api.searchTimeoutMs)) {
                (api.search(query, page)
                    ?: throw ErrorLoadingException())
                //                .filter { typesActive.contains(it.type) }
            }
        }
    }

    suspend fun quickSearch(query: String): Resource<SearchResponseList> {
        if (query.isEmpty())
            return Resource.Success(newSearchResponseList(emptyList()))

        return safeApiCall {
            withTimeout(getTimeout(api.quickSearchTimeoutMs)) {
                newSearchResponseList(
                    api.quickSearch(query) ?: throw ErrorLoadingException(),
                    false
                )
            }
        }
    }

    suspend fun waitForHomeDelay() {
        val delta = api.sequentialMainPageScrollDelay + api.lastHomepageRequest - unixTimeMS
        if (delta < 0) return
        delay(delta)
    }

    suspend fun getMainPage(page: Int, nameIndex: Int? = null, tabIndex: Int? = null): Resource<List<HomePageResponse?>> {
        val cleanName = api.name.lowercase().replace("provider", "").replace(" ", "").trim()
        if (cleanName == "movieboxin") {
            return safeApiCall {
                withTimeout(getTimeout(api.getMainPageTimeoutMs)) {
                    api.lastHomepageRequest = unixTimeMS
                    val movieBoxInstance = apis.withLock {
                        apis.firstOrNull { it.name == "MovieBox" }
                    }
                    if (movieBoxInstance != null) {
                        val req = nameIndex?.let { mainPage.getOrNull(it) }
                        val responses = if (req != null) {
                            listOf(
                                movieBoxInstance.getMainPage(
                                    page,
                                    MainPageRequest(req.name, req.data, req.horizontalImages)
                                )
                            )
                        } else {
                            val filteredMainPage = if (tabIndex != null) {
                                mainPage.filter { data ->
                                    com.seoulentertainment.app.ui.home.HomeViewModel.isSectionAllowedForApi("MovieBox", data.name, tabIndex)
                                }
                            } else {
                                mainPage
                            }
                            if (api.sequentialMainPage) {
                                var first = true
                                filteredMainPage.map { data ->
                                    if (!first)
                                        delay(api.sequentialMainPageDelay)
                                    first = false
                                    movieBoxInstance.getMainPage(
                                        page,
                                        MainPageRequest(data.name, data.data, data.horizontalImages)
                                    )
                                }
                            } else {
                                with(CoroutineScope(coroutineContext)) {
                                    filteredMainPage.map { data ->
                                        async {
                                            movieBoxInstance.getMainPage(
                                                page,
                                                MainPageRequest(data.name, data.data, data.horizontalImages)
                                            )
                                        }
                                    }.map { it.await() }
                                }
                            }
                        }
                        responses.map { response ->
                            response?.let { res ->
                                res.items.forEach { row ->
                                    row.list.forEach { item ->
                                        try {
                                            val field = item.javaClass.getDeclaredField("apiName")
                                            field.isAccessible = true
                                            field.set(item, api.name)
                                        } catch (e: Exception) {
                                            try {
                                                val field = item.javaClass.superclass?.getDeclaredField("apiName")
                                                field?.isAccessible = true
                                                field?.set(item, api.name)
                                            } catch (e2: Exception) {
                                                // ignore
                                            }
                                        }
                                    }
                                }
                                res
                            }
                        }
                    } else {
                        // Fallback
                        nameIndex?.let { mainPage.getOrNull(it) }?.let { data ->
                            listOf(
                                api.getMainPage(
                                    page,
                                    MainPageRequest(data.name, data.data, data.horizontalImages)
                                )
                            )
                        } ?: run {
                            // Since MovieBoxProviderIN's getMainPage returns all sections in a single request, we only need to call it ONCE!
                            listOf(
                                api.getMainPage(
                                    page,
                                    MainPageRequest("", "", false)
                                )
                            )
                        }
                    }
                }
            }
        }

        return safeApiCall {
            withTimeout(getTimeout(api.getMainPageTimeoutMs)) {
                api.lastHomepageRequest = unixTimeMS

                val responses = nameIndex?.let { mainPage.getOrNull(it) }?.let { data ->
                    listOf(
                        api.getMainPage(
                            page,
                            MainPageRequest(data.name, data.data, data.horizontalImages)
                        )
                    )
                } ?: run {
                    val filteredMainPage = if (tabIndex != null) {
                        mainPage.filter { data ->
                            com.seoulentertainment.app.ui.home.HomeViewModel.isSectionAllowedForApi(api.name, data.name, tabIndex)
                        }
                    } else {
                        mainPage
                    }
                    if (api.sequentialMainPage) {
                        var first = true
                        filteredMainPage.map { data ->
                            if (!first) // dont want to sleep on first request
                                delay(api.sequentialMainPageDelay)
                            first = false

                            api.getMainPage(
                                page,
                                MainPageRequest(data.name, data.data, data.horizontalImages)
                            )
                        }
                    } else {
                        with(CoroutineScope(coroutineContext)) {
                            filteredMainPage.map { data ->
                                async {
                                    api.getMainPage(
                                        page,
                                        MainPageRequest(data.name, data.data, data.horizontalImages)
                                    )
                                }
                            }.map { it.await() }
                        }
                    }
                }

                responses.map { response ->
                    response?.let { res ->
                        res.items.forEach { row ->
                            row.list.forEach { item ->
                                try {
                                    val field = item.javaClass.getDeclaredField("apiName")
                                    field.isAccessible = true
                                    field.set(item, api.name)
                                } catch (e: Exception) {
                                    try {
                                        val field = item.javaClass.superclass?.getDeclaredField("apiName")
                                        field?.isAccessible = true
                                        field?.set(item, api.name)
                                    } catch (e2: Exception) {
                                        // ignore
                                    }
                                }
                            }
                        }
                        res
                    }
                }
            }
        }
    }

    suspend fun extractorVerifierJob(extractorData: String?) {
        safeApiCall {
            api.extractorVerifierJob(extractorData)
        }
    }

    suspend fun loadLinks(
        data: String,
        isCasting: Boolean,
        subtitleCallback: (SubtitleFile) -> Unit,
        callback: (ExtractorLink) -> Unit,
    ): Boolean {
        if (isInvalidData(data)) return false // this makes providers cleaner
        return try {
            withTimeout(getTimeout(api.loadLinksTimeoutMs)) {
                api.loadLinks(data, isCasting, subtitleCallback, callback)
            }
        } catch (throwable: Throwable) {
            logError(throwable)
            return false
        }
    }
}
