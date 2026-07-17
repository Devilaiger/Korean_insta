package com.seoulentertainment.app.ui.home

import android.os.Build
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.seoulentertainment.app.APIHolder.apis
import com.seoulentertainment.app.APIHolder.getApiFromNameNull
import com.seoulentertainment.app.SeoulEntertainmentApp.Companion.context
import com.seoulentertainment.app.SeoulEntertainmentApp.Companion.getKey
import com.seoulentertainment.app.SeoulEntertainmentApp.Companion.setKey
import com.seoulentertainment.app.CommonActivity.activity
import com.seoulentertainment.app.HomePageList
import com.seoulentertainment.app.LoadResponse
import com.seoulentertainment.app.MainAPI
import com.seoulentertainment.app.MainActivity
import com.seoulentertainment.app.SearchResponse
import com.seoulentertainment.app.TvType
import com.seoulentertainment.app.amap
import com.seoulentertainment.app.mvvm.Resource
import com.seoulentertainment.app.mvvm.debugAssert
import com.seoulentertainment.app.mvvm.debugWarning
import com.seoulentertainment.app.mvvm.launchSafe
import com.seoulentertainment.app.mvvm.logError
import com.seoulentertainment.app.plugins.PluginManager
import com.seoulentertainment.app.ui.APIRepository
import com.seoulentertainment.app.ui.APIRepository.Companion.noneApi
import com.seoulentertainment.app.ui.APIRepository.Companion.randomApi
import com.seoulentertainment.app.ui.WatchType
import com.seoulentertainment.app.ui.quicksearch.QuickSearchFragment
import com.seoulentertainment.app.ui.search.SEARCH_ACTION_FOCUSED
import com.seoulentertainment.app.ui.search.SearchClickCallback
import com.seoulentertainment.app.ui.search.SearchHelper
import com.seoulentertainment.app.ui.search.MergedSearchResultHelper.alternativeProviders
import com.seoulentertainment.app.utils.AppUtils.toJson
import com.seoulentertainment.app.utils.AppUtils.parseJson
import com.seoulentertainment.app.SeoulEntertainmentApp.Companion.removeKey
import com.seoulentertainment.app.SearchQuality
import com.seoulentertainment.app.Score
import com.seoulentertainment.app.ui.settings.Globals.TV
import com.seoulentertainment.app.ui.settings.Globals.isLayout
import com.seoulentertainment.app.utils.AppContextUtils.addProgramsToContinueWatching
import com.seoulentertainment.app.utils.AppContextUtils.filterHomePageListByFilmQuality
import com.seoulentertainment.app.utils.AppContextUtils.filterProviderByPreferredMedia
import com.seoulentertainment.app.utils.AppContextUtils.filterSearchResultByFilmQuality
import com.seoulentertainment.app.utils.AppContextUtils.loadResult
import com.seoulentertainment.app.utils.Coroutines.ioSafe
import com.seoulentertainment.app.utils.DOWNLOAD_HEADER_CACHE
import com.seoulentertainment.app.utils.DOWNLOAD_HEADER_CACHE_BACKUP
import com.seoulentertainment.app.utils.DataStoreHelper
import com.seoulentertainment.app.utils.DataStoreHelper.deleteAllResumeStateIds
import com.seoulentertainment.app.utils.DataStoreHelper.getAllResumeStateIds
import com.seoulentertainment.app.utils.DataStoreHelper.getAllWatchStateIds
import com.seoulentertainment.app.utils.DataStoreHelper.getBookmarkedData
import com.seoulentertainment.app.utils.DataStoreHelper.getCurrentAccount
import com.seoulentertainment.app.utils.DataStoreHelper.getLastWatched
import com.seoulentertainment.app.utils.DataStoreHelper.getResultWatchState
import com.seoulentertainment.app.utils.DataStoreHelper.getViewPos
import com.seoulentertainment.app.utils.downloader.DownloadObjects
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.withContext
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import java.util.EnumSet
import java.util.concurrent.CopyOnWriteArrayList

class HomeViewModel : ViewModel() {
    companion object {
        suspend fun getResumeWatching(): List<DataStoreHelper.ResumeWatchingResult>? {
            val resumeWatching = withContext(Dispatchers.IO) {
                getAllResumeStateIds()?.mapNotNull { id ->
                    getLastWatched(id)
                }?.sortedBy { -it.updateTime }
            }
            val resumeWatchingResult = withContext(Dispatchers.IO) {
                resumeWatching?.mapNotNull { resume ->
                    val headerCache = getKey<DownloadObjects.DownloadHeaderCached>(
                        DOWNLOAD_HEADER_CACHE,
                        resume.parentId.toString()
                    )

                    val data = if (headerCache == null) {
                        // We store resume watching data in download header cache
                        // Because downloads automatically pruned outdated download headers we
                        // removed resume watching data. We should restore the data for affected users.
                        val oldData = getKey<DownloadObjects.DownloadHeaderCached>(
                            DOWNLOAD_HEADER_CACHE_BACKUP,
                            resume.parentId.toString()
                        ) ?: return@mapNotNull null

                        // Restore data
                        setKey(DOWNLOAD_HEADER_CACHE, resume.parentId.toString(), oldData)
                        oldData
                    } else {
                        headerCache
                    }

                    val watchPos = getViewPos(resume.episodeId)

                    DataStoreHelper.ResumeWatchingResult(
                        data.name,
                        data.url,
                        data.apiName,
                        data.type,
                        data.poster,
                        watchPos,
                        resume.episodeId,
                        resume.parentId,
                        resume.episode,
                        resume.season,
                        resume.isFromDownload
                    )
                }
            }
            return resumeWatchingResult
        }

        val tabExtensionMapping = mapOf(
            0 to mapOf( // Korean
                "vegamovies" to listOf("korean"),
                "moviebox" to listOf("k-drama", "korean", "south korea", "mostpoular K-Drama", "most popular K-Drama", "korean Mystery drama", "korean workplace romance", "korean fantasy romance", "k-drama shorts"),
                "movieboxin" to listOf("k-drama", "korean", "south korea", "most popular K-Drama", "korean costume drama", "korean mystery drama", "korean workplace romance", "korean fantasy romance", "k-drama shorts"),
                "hindimoviez" to listOf("korean"),
                "hindmoviez" to listOf("korean"),
                "movies4u" to listOf("k-drama"),
                "moviesdrive" to listOf("k drama", "netflix"),
                "multimovies" to listOf("k drama", "netflix"),
                "rtally" to listOf("korean"),
                "streamplay" to listOf("korean"),
                "kisskh" to listOf(
                    "Top K-Drama",
                    "Movie Popular",
                    "Movie Last Update",
                    "TVSeries Last Update",
                    "Upcoming",
                    "Latest"
                ),
                "cinestream" to listOf("korean", "netflix", "amazon", "disney", "hotstar"),
                "stremiox" to listOf("korean"),
                "4khdhub" to listOf("korean", "korean drama"),
                "watch32" to listOf("korean", "korean drama"),
                "zinkmovies" to listOf("korean", "korean drama", "kdrama"),
                "cinesimkl" to listOf("top rated korean shows", "trending korean shows", "treanding korean shows")
            ),
            1 to mapOf( // Asian
                "moviebox" to listOf("c-drama", "chinese", "china", "thai", "thailand", "chinese immortal world", "most popular c-drama", "gril's love story", "girl's love story", "treanding thai drama", "trending thai drama", "bromance", "chinese mordern love", "chinese costume drama", "asian", "japanese 18+", "chinese 18+"),
                "movieboxin" to listOf("c-drama", "chinese", "china", "thai", "thailand", "chinese immortal world", "most popular c-drama", "gril's love story", "girl's love story", "treanding thai drama", "trending thai drama", "bromance", "chinese mordern love", "chinese costume drama", "asian", "japanese 18+", "chinese 18+"),
                "hindimoviez" to listOf("chinese"),
                "hindmoviez" to listOf("chinese"),
                "stremiox" to listOf("chinese", "japanese"),
                "kisskh" to listOf("top c-drama", "chinese", "thailand", "japanese", "taiwan", "hong kong"),
                "moviemod" to listOf("chinese", "japanese", "thailand"),
                "moviesmod" to listOf("chinese", "japanese", "thailand")
            ),
            2 to mapOf( // Anime
                "animedekho" to listOf("anime", "crunchyroll"),
                "animecloud" to listOf("anime", "english sub"),
                "animesalt" to listOf("anime", "crunchyroll", "netflix"),
                "toonhub4u" to listOf("anime series", "anime movies", "animated movies", "animated series", "crunchyroll"),
                "anichi" to listOf("new series", "latest anime", "latest donghua", "popular", "movie"),
                "donghuastream" to listOf("donghua series", "recent updated", "popular completed", "popular complted", "recently updated", "completed"),
                "donghuaword" to listOf("donghua series", "recent updated", "popular completed", "popular complted", "recently updated", "completed"),
                "donghuaworld" to listOf("donghua series", "recent updated", "popular completed", "popular complted", "recently updated", "completed"),
                "allmovieland" to listOf("cartoons"),
                "cinestream" to listOf("top airing anime", "top anime"),
                "cinesimkl" to listOf("trending anime today", "airing anime today", "top rated anime")
            ),
            3 to mapOf( // Hollywood
                "allmovieland" to listOf("movies", "hollywood movies", "tv shows"),
                "cinetmdb" to listOf(
                    "trending",
                    "popular movies",
                    "popular tv shows",
                    "netflix",
                    "amazon",
                    "disney+",
                    "jiohotstar",
                    "apple tv+",
                    "hbo"
                ),
                "cinestream" to listOf(
                    "Top horror movies",
                    "top horror series",
                    "top series",
                    "top movies"
                )
            ),
            4 to mapOf( // KTV
                "sometv" to listOf("*")
            ),
            5 to mapOf( // Adult
                "dudefilms" to listOf("*"),
                "hdhub4u" to listOf("adult"),
                "moviebox" to listOf("philippines", "vivamax movies", "hentai anime", "tbonx collections", "japanese 18+", "korean 18+", "chinese 18+"),
                "movieboxin" to listOf("philippines", "vivamax movies", "hentai anime", "tbonx collections", "japanese 18+", "korean 18+", "chinese 18+")
            )
        )

        fun getCleanApiName(apiName: String): String {
            return apiName.lowercase()
                .replace("provider", "")
                .replace(" ", "")
                .trim()
        }

        fun cleanForMatch(text: String): String {
            return text.lowercase()
                .replace(" ", "")
                .replace("-", "")
                .replace("_", "")
                .trim()
        }

        fun isSectionAllowedForApi(apiName: String, sectionName: String, tabIndex: Int): Boolean {
            val cleanSection = cleanForMatch(sectionName)
            if (tabIndex == 2 && (cleanSection.contains("animeseries") || cleanSection.contains("animemovies"))) {
                val cleanName = getCleanApiName(apiName)
                if (cleanName != "toonhub4u" &&
                    cleanName != "anichi" &&
                    cleanName != "animedekho" &&
                    cleanName != "animecloud" &&
                    cleanName != "animesalt" &&
                    cleanName != "donghuastream" &&
                    cleanName != "donghuaword" &&
                    cleanName != "donghuaworld" &&
                    cleanName != "allmovieland") {
                    return false
                }
            }
            if (tabIndex == 1 && getCleanApiName(apiName) == "kisskh" && cleanSection.contains("bestchinesedramas")) {
                return false
            }
            if (tabIndex != 5) {
                if (tabIndex == 1) {
                    if (cleanSection.contains("korean18") || 
                        cleanSection.contains("hentai") || 
                        cleanSection.contains("vivamax") || 
                        cleanSection.contains("adult")) {
                        return false
                    }
                    if (cleanSection.contains("18") && 
                        !cleanSection.contains("japanese18") && 
                        !cleanSection.contains("chinese18")) {
                        return false
                    }
                } else {
                    if (cleanSection.contains("18") || 
                        cleanSection.contains("adult") || 
                        cleanSection.contains("hentai") || 
                        cleanSection.contains("vivamax")) {
                        return false
                    }
                }
            }

            val mapping = tabExtensionMapping[tabIndex] ?: return false
            val cleanName = getCleanApiName(apiName)
            val keywords = mapping[cleanName] ?: return false
            
            if (keywords.contains("*")) return true
            
            val isKissKhKorean = cleanName == "kisskh" && tabIndex == 0
            val isExactMatch = isKissKhKorean || cleanName == "allmovieland"
            
            return keywords.any { keyword ->
                val cleanKeyword = cleanForMatch(keyword)
                if (isExactMatch) {
                    cleanSection == cleanKeyword
                } else {
                    cleanSection.contains(cleanKeyword)
                }
            }
        }
    }

    fun deleteResumeWatching() {
        deleteAllResumeStateIds()
        loadResumeWatching()
    }

    fun deleteBookmarks(list: List<SearchResponse>) {
        list.forEach { DataStoreHelper.deleteBookmarkedData(it.id) }
        loadStoredData()
    }

    var repo: APIRepository? = null

    private val _apiName = MutableLiveData<String>()
    val apiName: LiveData<String> = _apiName

    private val _currentAccount = MutableLiveData<DataStoreHelper.Account?>()
    val currentAccount: MutableLiveData<DataStoreHelper.Account?> = _currentAccount

    private val _randomItems = MutableLiveData<List<SearchResponse>?>(null)
    val randomItems: LiveData<List<SearchResponse>?> = _randomItems

    private var currentShuffledList: List<SearchResponse> = listOf()

    private fun autoloadRepo(): APIRepository {
        return APIRepository(apis.withLock { apis.first { it.hasMainPage } })
    }

    private val _availableWatchStatusTypes =
        MutableLiveData<Pair<Set<WatchType>, Set<WatchType>>>()
    val availableWatchStatusTypes: LiveData<Pair<Set<WatchType>, Set<WatchType>>> =
        _availableWatchStatusTypes
    private val _bookmarks = MutableLiveData<Pair<Boolean, List<SearchResponse>>>()
    val bookmarks: LiveData<Pair<Boolean, List<SearchResponse>>> = _bookmarks

    private val _resumeWatching = MutableLiveData<List<SearchResponse>>()
    private val _preview = MutableLiveData<Resource<Pair<Boolean, List<LoadResponse>>>>()
    private val previewResponses = CopyOnWriteArrayList<LoadResponse>()
    private val previewResponsesAdded = mutableSetOf<String>()

    val resumeWatching: LiveData<List<SearchResponse>> = _resumeWatching
    val preview: LiveData<Resource<Pair<Boolean, List<LoadResponse>>>> = _preview

    private fun loadResumeWatching() = viewModelScope.launchSafe {
        val resumeWatchingResult = getResumeWatching()
        if (isLayout(TV) && resumeWatchingResult != null && Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            ioSafe {
                // this WILL crash on non tvs, so keep this inside a try catch
                activity?.addProgramsToContinueWatching(resumeWatchingResult)
            }
        }
        resumeWatchingResult?.let {
            _resumeWatching.postValue(it)
        }
    }

    fun loadStoredData(preferredWatchStatus: Set<WatchType>?) = viewModelScope.launchSafe {
        val watchStatusIds = withContext(Dispatchers.IO) {
            getAllWatchStateIds()?.map { id ->
                Pair(id, getResultWatchState(id))
            }
        }?.distinctBy { it.first } ?: return@launchSafe

        val length = WatchType.entries.size
        val currentWatchTypes = mutableSetOf<WatchType>()

        for (watch in watchStatusIds) {
            currentWatchTypes.add(watch.second)
            if (currentWatchTypes.size >= length) {
                break
            }
        }

        currentWatchTypes.remove(WatchType.NONE)

        if (currentWatchTypes.size <= 0) {
            DataStoreHelper.homeBookmarkedList = intArrayOf()
            _availableWatchStatusTypes.postValue(setOf<WatchType>() to setOf())
            _bookmarks.postValue(Pair(false, ArrayList()))
            return@launchSafe
        }

        val watchPrefNotNull = preferredWatchStatus ?: EnumSet.of(currentWatchTypes.first())
        //if (currentWatchTypes.any { watchPrefNotNull.contains(it) }) watchPrefNotNull else listOf(currentWatchTypes.first())

        DataStoreHelper.homeBookmarkedList = watchPrefNotNull.map { it.internalId }.toIntArray()
        _availableWatchStatusTypes.postValue(

            watchPrefNotNull to
                    currentWatchTypes,

            )

        val list = withContext(Dispatchers.IO) {
            watchStatusIds.filter { watchPrefNotNull.contains(it.second) }
                .mapNotNull { getBookmarkedData(it.first) }
                .sortedBy { -it.latestUpdatedTime }
        }
        _bookmarks.postValue(Pair(true, list))
    }

    private var onGoingLoad: Job? = null
    private var isCurrentlyLoadingName: String? = null
    private fun loadAndCancel(api: MainAPI) {
        //println("loaded ${api.name}")
        onGoingLoad?.cancel()
        isCurrentlyLoadingName = api.name
        onGoingLoad = load(api)
    }

    class TabState(
        val tabIndex: Int,
        val consolidatedRows: CopyOnWriteArrayList<HomePageList> = CopyOnWriteArrayList(),
        val expandable: MutableMap<String, ExpandableHomepageList> = java.util.Collections.synchronizedMap(mutableMapOf()),
        val previewResponses: CopyOnWriteArrayList<LoadResponse> = CopyOnWriteArrayList(),
        val previewResponsesAdded: MutableSet<String> = java.util.Collections.synchronizedSet(mutableSetOf()),
        var currentShuffledList: List<SearchResponse> = listOf(),
        var isLoaded: Boolean = false,
        var isLoading: Boolean = false,
        var errorString: String? = null,
        var lastRefreshTime: Long = 0L
    )

    private fun isQualityProvider(name: String): Boolean {
        val lower = name.lowercase()
        return lower.contains("movie") ||
               lower.contains("anime") ||
               lower.contains("4k") ||
               lower.contains("hdhub") ||
               lower.contains("movierulz") ||
               lower.contains("allmovieland") ||
               lower.contains("bolly") ||
               lower.contains("cinema") ||
               lower.contains("simkl") ||
               lower.contains("cinestream") ||
               lower.contains("cinstream") ||
               lower.contains("cinetv") ||
               lower.contains("doflix") ||
               lower.contains("doflux") ||
               lower.contains("disney") ||
               lower.contains("fibwatch") ||
               lower.contains("drama") ||
               lower.contains("hdmovie") ||
               lower.contains("hotstar") ||
               lower.contains("kishkh") ||
               lower.contains("kisskh") ||
               lower.contains("m player") ||
               lower.contains("mplayer") ||
               lower.contains("multimovies") ||
               lower.contains("netflix") ||
               lower.contains("netfilx") ||
               lower.contains("prime") ||
               lower.contains("streamplay") ||
               lower.contains("vegamovies") ||
               lower.contains("vega") ||
               lower.contains("donghua") ||
               lower.contains("sometv") ||
               lower.contains("some") ||
               lower.contains("tmdb")
    }

    val tabStates = Array(6) { index -> TabState(index) }
    private val tabLoadJobs = Array<Job?>(6) { null }

    private val _currentTab = MutableLiveData<Int>(0)
    val currentTab: LiveData<Int> = _currentTab

    private fun getCardTypeName(item: SearchResponse): String? {
        return try {
            val typeObj = item.javaClass.getMethod("getType").invoke(item)
            typeObj?.javaClass?.getMethod("name")?.invoke(typeObj) as? String
        } catch (e: Exception) {
            try {
                val typeField = item.javaClass.getDeclaredField("type")
                typeField.isAccessible = true
                val typeObj = typeField.get(item)
                typeObj?.javaClass?.getMethod("name")?.invoke(typeObj) as? String
            } catch (e2: Exception) {
                null
            }
        }
    }

    private fun getCardQualityName(item: SearchResponse): String? {
        return try {
            val qualObj = item.javaClass.getMethod("getQuality").invoke(item)
            qualObj?.javaClass?.getMethod("name")?.invoke(qualObj) as? String
        } catch (e: Exception) {
            try {
                val qualField = item.javaClass.getDeclaredField("quality")
                qualField.isAccessible = true
                val qualObj = qualField.get(item)
                qualObj?.javaClass?.getMethod("name")?.invoke(qualObj) as? String
            } catch (e2: Exception) {
                null
            }
        }
    }

    private fun getCardScoreValue(item: SearchResponse): Double? {
        return try {
            val scoreObj = item.javaClass.getMethod("getScore").invoke(item)
            scoreObj?.javaClass?.getMethod("toDouble", Int::class.javaPrimitiveType)?.invoke(scoreObj, 10) as? Double
        } catch (e: Exception) {
            try {
                val scoreField = item.javaClass.getDeclaredField("score")
                scoreField.isAccessible = true
                val scoreObj = scoreField.get(item)
                scoreObj?.javaClass?.getMethod("toDouble", Int::class.javaPrimitiveType)?.invoke(scoreObj, 10) as? Double
            } catch (e2: Exception) {
                null
            }
        }
    }

    private fun toSearchResponse(
        name: String,
        url: String,
        apiName: String,
        typeName: String?,
        posterUrl: String?,
        id: Int?,
        qualityName: String?,
        scoreValue: Double?
    ): SearchResponse {
        val typeEnum = typeName?.let {
            try { com.seoulentertainment.app.TvType.valueOf(it) } catch (e: Exception) { null }
        }
        val qualityEnum = qualityName?.let {
            try { com.seoulentertainment.app.SearchQuality.valueOf(it) } catch (e: Exception) { null }
        }
        val scoreObj = scoreValue?.let {
            com.seoulentertainment.app.Score.from(it, 10)
        }

        @Suppress("DEPRECATION_ERROR")
        return com.seoulentertainment.app.MovieSearchResponse(
            name = name,
            url = url,
            apiName = apiName,
            type = typeEnum,
            posterUrl = posterUrl,
            id = id,
            quality = qualityEnum,
            score = scoreObj
        )
    }

    private val CACHE_VERSION = 100

    private fun writeSearchResponse(dos: java.io.DataOutputStream, item: SearchResponse) {
        dos.writeUTF(item.name)
        dos.writeUTF(item.url)
        dos.writeUTF(item.apiName)
        
        val typeName = getCardTypeName(item)
        dos.writeBoolean(typeName != null)
        if (typeName != null) dos.writeUTF(typeName)
        
        val posterUrl = item.posterUrl
        dos.writeBoolean(posterUrl != null)
        if (posterUrl != null) dos.writeUTF(posterUrl)
        
        val id = item.id
        dos.writeBoolean(id != null)
        if (id != null) dos.writeInt(id)
        
        val qualName = getCardQualityName(item)
        dos.writeBoolean(qualName != null)
        if (qualName != null) dos.writeUTF(qualName)
        
        val scoreVal = getCardScoreValue(item)
        dos.writeBoolean(scoreVal != null)
        if (scoreVal != null) dos.writeDouble(scoreVal)
    }

    private fun readSearchResponse(dis: java.io.DataInputStream): SearchResponse {
        val itemName = dis.readUTF()
        val itemUrl = dis.readUTF()
        val itemApiName = dis.readUTF()
        
        val hasTypeName = dis.readBoolean()
        val typeName = if (hasTypeName) dis.readUTF() else null
        
        val hasPosterUrl = dis.readBoolean()
        val posterUrl = if (hasPosterUrl) dis.readUTF() else null
        
        val hasId = dis.readBoolean()
        val id = if (hasId) dis.readInt() else null
        
        val hasQualName = dis.readBoolean()
        val qualName = if (hasQualName) dis.readUTF() else null
        
        val hasScoreVal = dis.readBoolean()
        val scoreVal = if (hasScoreVal) dis.readDouble() else null
        
        return toSearchResponse(
            name = itemName,
            url = itemUrl,
            apiName = itemApiName,
            typeName = typeName,
            posterUrl = posterUrl,
            id = id,
            qualityName = qualName,
            scoreValue = scoreVal
        )
    }

    private fun writeLoadResponse(dos: java.io.DataOutputStream, item: LoadResponse) {
        dos.writeUTF(item.name)
        dos.writeUTF(item.url)
        dos.writeUTF(item.apiName)
        dos.writeUTF(item.type.name)
        
        val posterUrl = item.posterUrl
        dos.writeBoolean(posterUrl != null)
        if (posterUrl != null) dos.writeUTF(posterUrl)
        
        val year = item.year
        dos.writeBoolean(year != null)
        if (year != null) dos.writeInt(year)
        
        val plot = item.plot
        dos.writeBoolean(plot != null)
        if (plot != null) dos.writeUTF(plot)
        
        val scoreVal = item.score?.toDouble()
        dos.writeBoolean(scoreVal != null)
        if (scoreVal != null) dos.writeDouble(scoreVal)
        
        val tags = item.tags
        dos.writeBoolean(tags != null)
        if (tags != null) {
            dos.writeInt(tags.size)
            for (t in tags) {
                dos.writeUTF(t)
            }
        }
        
        val duration = item.duration
        dos.writeBoolean(duration != null)
        if (duration != null) dos.writeInt(duration)
        
        val backgroundPosterUrl = item.backgroundPosterUrl
        dos.writeBoolean(backgroundPosterUrl != null)
        if (backgroundPosterUrl != null) dos.writeUTF(backgroundPosterUrl)
        
        val logoUrl = item.logoUrl
        dos.writeBoolean(logoUrl != null)
        if (logoUrl != null) dos.writeUTF(logoUrl)
    }

    private fun readLoadResponse(dis: java.io.DataInputStream): LoadResponse {
        val name = dis.readUTF()
        val url = dis.readUTF()
        val apiName = dis.readUTF()
        val typeStr = dis.readUTF()
        val type = try { com.seoulentertainment.app.TvType.valueOf(typeStr) } catch(e: Exception) { com.seoulentertainment.app.TvType.Movie }
        
        val posterUrl = if (dis.readBoolean()) dis.readUTF() else null
        val year = if (dis.readBoolean()) dis.readInt() else null
        val plot = if (dis.readBoolean()) dis.readUTF() else null
        val scoreVal = if (dis.readBoolean()) dis.readDouble() else null
        val scoreObj = scoreVal?.let { Score.from(it, 10) }
        
        val tags = if (dis.readBoolean()) {
            val size = dis.readInt()
            val list = ArrayList<String>(size)
            for (i in 0 until size) {
                list.add(dis.readUTF())
            }
            list
        } else null
        
        val duration = if (dis.readBoolean()) dis.readInt() else null
        val backgroundPosterUrl = if (dis.readBoolean()) dis.readUTF() else null
        val logoUrl = if (dis.readBoolean()) dis.readUTF() else null
        
        @Suppress("DEPRECATION_ERROR")
        return com.seoulentertainment.app.MovieLoadResponse(
            name = name,
            url = url,
            apiName = apiName,
            type = type,
            dataUrl = url,
            posterUrl = posterUrl,
            year = year,
            plot = plot,
            score = scoreObj,
            tags = tags,
            duration = duration,
            backgroundPosterUrl = backgroundPosterUrl,
            logoUrl = logoUrl
        )
    }

    private fun saveTabCache(tabIndex: Int, expandable: Map<String, ExpandableHomepageList>) {
        val ctx = context ?: return
        val tempFile = ctx.filesDir.resolve("home_tab_cache_$tabIndex.bin.tmp")
        val targetFile = ctx.filesDir.resolve("home_tab_cache_$tabIndex.bin")
        try {
            java.io.FileOutputStream(tempFile).use { fos ->
                java.io.BufferedOutputStream(fos).use { bos ->
                    java.io.DataOutputStream(bos).use { dos ->
                        dos.writeInt(CACHE_VERSION)
                        dos.writeInt(tabIndex)
                        dos.writeInt(expandable.size)
                        for ((key, value) in expandable) {
                            dos.writeUTF(key)
                            dos.writeInt(value.currentPage)
                            dos.writeBoolean(value.hasNext)
                            
                            val list = value.list
                            dos.writeUTF(list.name)
                            dos.writeBoolean(list.isHorizontalImages)
                            dos.writeInt(list.list.size)
                            for (item in list.list) {
                                writeSearchResponse(dos, item)
                            }
                        }
                        
                        val state = tabStates.getOrNull(tabIndex)
                        val previews = state?.previewResponses ?: emptyList()
                        dos.writeInt(previews.size)
                        for (item in previews) {
                            writeLoadResponse(dos, item)
                        }
                        
                        val shuffled = state?.currentShuffledList ?: emptyList()
                        dos.writeInt(shuffled.size)
                        for (item in shuffled) {
                            writeSearchResponse(dos, item)
                        }
                    }
                }
            }
            tempFile.renameTo(targetFile)
        } catch (e: Exception) {
            logError(e)
            try { tempFile.delete() } catch (_: Exception) {}
        }
    }

    private fun loadTabCache(tabIndex: Int): Map<String, ExpandableHomepageList>? {
        val ctx = context ?: return null
        val state = tabStates.getOrNull(tabIndex) ?: return null
        val file = ctx.filesDir.resolve("home_tab_cache_$tabIndex.bin")
        if (!file.exists()) return null
        return try {
            java.io.FileInputStream(file).use { fis ->
                java.io.BufferedInputStream(fis).use { bis ->
                    java.io.DataInputStream(bis).use { dis ->
                        val readVersion = dis.readInt()
                        if (readVersion != CACHE_VERSION) return null
                        val readTabIdx = dis.readInt()
                        if (readTabIdx != tabIndex) return null
                        val mapSize = dis.readInt()
                        val map = LinkedHashMap<String, ExpandableHomepageList>()
                        for (i in 0 until mapSize) {
                            val key = dis.readUTF()
                            val currentPage = dis.readInt()
                            val hasNext = dis.readBoolean()
                            
                            val name = dis.readUTF()
                            val isHorizontalImages = dis.readBoolean()
                            val listSize = dis.readInt()
                            val list = java.util.concurrent.CopyOnWriteArrayList<SearchResponse>()
                            for (j in 0 until listSize) {
                                val searchResponse = readSearchResponse(dis)
                                list.add(searchResponse)
                            }
                            map[key] = ExpandableHomepageList(
                                list = HomePageList(name, list, isHorizontalImages),
                                currentPage = currentPage,
                                hasNext = hasNext
                            )
                        }
                        
                        val previewsSize = dis.readInt()
                        val previews = ArrayList<LoadResponse>(previewsSize)
                        for (i in 0 until previewsSize) {
                            previews.add(readLoadResponse(dis))
                        }
                        state.previewResponses.clear()
                        state.previewResponses.addAll(previews)
                        state.previewResponsesAdded.clear()
                        state.previewResponsesAdded.addAll(previews.map { it.url })
                        
                        val shuffledSize = dis.readInt()
                        val shuffled = ArrayList<SearchResponse>(shuffledSize)
                        for (i in 0 until shuffledSize) {
                            shuffled.add(readSearchResponse(dis))
                        }
                        state.currentShuffledList = shuffled
                        
                        map
                    }
                }
            }
        } catch (e: Exception) {
            logError(e)
            null
        }
    }



    fun showMatchesTab(item: SearchResponse, tabIndex: Int, rowName: String): Boolean {
        return isSectionAllowedForApi(item.apiName, rowName, tabIndex)
    }

    fun getApisForTab(tabIndex: Int): List<MainAPI> {
        val active = apis.filter { it.hasMainPage && isQualityProvider(it.name) }
        val mapping = tabExtensionMapping[tabIndex] ?: return emptyList()
        return active.filter { api ->
            val cleanName = getCleanApiName(api.name)
            mapping.containsKey(cleanName)
        }
    }

    fun selectTab(position: Int) {
        _currentTab.value = position
        val state = tabStates[position]
        
        viewModelScope.launchSafe {
            // Immediately load cache (memory or disk) and display it
            if (state.expandable.isNotEmpty()) {
                _page.postValue(Resource.Success(state.expandable))
                if (state.previewResponses.isNotEmpty()) {
                    _preview.postValue(Resource.Success((state.previewResponsesAdded.size < state.currentShuffledList.size) to state.previewResponses))
                }
                _randomItems.postValue(state.currentShuffledList)
            } else {
                val cachedData = withContext(Dispatchers.IO) { loadTabCache(position) }
                if (position == _currentTab.value) {
                    if (cachedData != null) {
                        state.expandable.clear()
                        state.expandable.putAll(cachedData)
                        _page.postValue(Resource.Success(state.expandable))
                        if (state.previewResponses.isNotEmpty()) {
                            _preview.postValue(Resource.Success((state.previewResponsesAdded.size < state.currentShuffledList.size) to state.previewResponses))
                        }
                        _randomItems.postValue(state.currentShuffledList)
                    } else {
                        _page.postValue(Resource.Loading())
                        _preview.postValue(Resource.Loading())
                    }
                }
            }

            // Always fetch latest from network in the background to update the cache/UI if TTL has expired
            val shouldRefresh = (System.currentTimeMillis() - state.lastRefreshTime > 300000L || state.expandable.isEmpty()) && !state.isLoading
            if (shouldRefresh && position == _currentTab.value) {
                tabLoadJobs[position]?.cancel()
                tabLoadJobs[position] = viewModelScope.launchSafe {
                    loadTabContentInternal(position)
                }
            }
        }
    }

    data class ExpandableHomepageList(
        var list: HomePageList,
        var currentPage: Int,
        var hasNext: Boolean,
    )

    private val _page =
        MutableLiveData<Resource<Map<String, ExpandableHomepageList>>>(Resource.Loading())
    val page: LiveData<Resource<Map<String, ExpandableHomepageList>>> = _page

    val lock: MutableSet<String> = java.util.Collections.synchronizedSet(mutableSetOf())

    suspend fun expandAndReturn(name: String): ExpandableHomepageList? {
        val tabIndex = _currentTab.value ?: 0
        val state = tabStates[tabIndex]

        if (lock.contains(name)) return null
        lock += name

        state.expandable[name]?.let { current ->
            val currentShows = current.list.list
            val uniqueApiNames = currentShows.map { it.apiName }.distinct()
            val uniqueApis = uniqueApiNames.mapNotNull { getApiFromNameNull(it) }
            val nextPage = current.currentPage + 1

            if (uniqueApis.isNotEmpty()) {
                var originalName = name
                if (tabIndex == 1) {
                    if (name.equals("Japanese", ignoreCase = true)) {
                        originalName = "Japanese 18+"
                    } else if (name.equals("Chinese", ignoreCase = true)) {
                        originalName = "Chinese 18+"
                    }
                }

                val results = coroutineScope {
                    uniqueApis.map { api ->
                        async {
                            try {
                                val apiRepo = APIRepository(api)
                                val nameIndex = apiRepo.mainPage.indexOfFirst { it.name == originalName }
                                when (val next = apiRepo.getMainPage(nextPage, if (nameIndex != -1) nameIndex else null)) {
                                    is Resource.Success -> {
                                        next.value.filterNotNull().flatMap { it.items }
                                            .filter { row -> row.name.equals(originalName, ignoreCase = true) }
                                            .flatMap { it.list }
                                    }
                                    else -> emptyList()
                                }
                            } catch (e: Exception) {
                                emptyList()
                            }
                        }
                    }.awaitAll()
                }.flatten().distinctBy { it.url }

                val filteredNewShows = results.filter { show ->
                    showMatchesTab(show, tabIndex, originalName)
                }

                if (filteredNewShows.isNotEmpty()) {
                    current.currentPage = nextPage
                    current.list.list = deduplicateList(current.list.list + filteredNewShows)
                    current.hasNext = true
                } else {
                    current.hasNext = false
                }
            } else {
                current.hasNext = false
            }
        }

        if (tabIndex == _currentTab.value) {
            _page.postValue(Resource.Success(state.expandable))
        }
        lock -= name

        return state.expandable[name]
    }

    fun expand(name: String) = viewModelScope.launchSafe {
        expandAndReturn(name)
    }

    private suspend fun updatePreviewResponses(
        current: MutableList<LoadResponse>,
        alreadyAdded: MutableSet<String>,
        shuffledList: List<SearchResponse>,
        size: Int
    ): Int {
        var count = 0

        val addItems = arrayListOf<SearchResponse>()
        for (searchResponse in shuffledList) {
            if (!alreadyAdded.contains(searchResponse.url)) {
                addItems.add(searchResponse)
                alreadyAdded.add(searchResponse.url)
                if (++count >= size) {
                    break
                }
            }
        }

        val add = addItems.amap { searchResponse ->
            val providerApi = getApiFromNameNull(searchResponse.apiName)
            if (providerApi != null) {
                try {
                    APIRepository(providerApi).load(searchResponse.url)
                } catch (e: Exception) {
                    null
                }
            } else null
        }.mapNotNull { if (it != null && it is Resource.Success) it.value else null }
        current.addAll(add)
        return add.size
    }

    private var addJob: Job? = null
    fun loadMoreHomeScrollResponses() {
        val tabIndex = _currentTab.value ?: 0
        val state = tabStates[tabIndex]
        addJob = ioSafe {
            updatePreviewResponses(state.previewResponses, state.previewResponsesAdded, state.currentShuffledList, 1)
            _preview.postValue(Resource.Success((state.previewResponsesAdded.size < state.currentShuffledList.size) to state.previewResponses))
        }
    }

    private fun getDeduplicationKey(name: String): String {
        return com.seoulentertainment.app.ui.search.SearchResultBuilder.cleanTitle(name)
            .lowercase()
            .replace(Regex("[^a-z0-9]"), "")
            .trim()
    }

    private fun isRowMatchingTab(rowName: String, tabIndex: Int): Boolean {
        val cleanSection = cleanForMatch(rowName)
        if (tabIndex != 5) {
            if (tabIndex == 1) {
                if (cleanSection.contains("korean18") || 
                    cleanSection.contains("hentai") || 
                    cleanSection.contains("vivamax") || 
                    cleanSection.contains("adult")) {
                    return false
                }
                if (cleanSection.contains("18") && 
                    !cleanSection.contains("japanese18") && 
                    !cleanSection.contains("chinese18")) {
                    return false
                }
            } else {
                if (cleanSection.contains("18") || 
                    cleanSection.contains("adult") || 
                    cleanSection.contains("hentai") || 
                    cleanSection.contains("vivamax")) {
                    return false
                }
            }
        }

        val mapping = tabExtensionMapping[tabIndex] ?: return false
        return mapping.any { (apiName, keywords) ->
            val cleanApiName = getCleanApiName(apiName)
            if (tabIndex == 2 && (cleanSection.contains("animeseries") || cleanSection.contains("animemovies"))) {
                if (cleanApiName != "toonhub4u" &&
                    cleanApiName != "anichi" &&
                    cleanApiName != "animedekho" &&
                    cleanApiName != "animecloud" &&
                    cleanApiName != "animesalt" &&
                    cleanApiName != "donghuastream" &&
                    cleanApiName != "donghuaword" &&
                    cleanApiName != "donghuaworld" &&
                    cleanApiName != "allmovieland") {
                    return@any false
                }
            }
            val isKissKhKorean = cleanApiName == "kisskh" && tabIndex == 0
            val isExactMatch = isKissKhKorean || cleanApiName == "allmovieland"
            keywords.contains("*") || keywords.any { keyword ->
                val cleanKeyword = cleanForMatch(keyword)
                if (isExactMatch) {
                    cleanSection == cleanKeyword
                } else {
                    cleanSection.contains(cleanKeyword)
                }
            }
        }
    }

    private fun deduplicateList(items: List<SearchResponse>): List<SearchResponse> {
        val seen = mutableSetOf<String>()
        return items.filter { item ->
            val urlKey = item.url
            val titleKey = getDeduplicationKey(item.name)
            val isDuplicate = seen.contains(urlKey) || (titleKey.isNotEmpty() && seen.contains(titleKey))
            if (!isDuplicate) {
                seen.add(urlKey)
                if (titleKey.isNotEmpty()) {
                    seen.add(titleKey)
                }
                true
            } else {
                false
            }
        }
    }

    private suspend fun loadTabContentInternal(tabIndex: Int) {
        val state = tabStates[tabIndex]
        state.isLoading = true
        state.isLoaded = false
        state.errorString = null

        val targetApis = getApisForTab(tabIndex)
        if (targetApis.isEmpty()) {
            state.isLoading = false
            // If plugins are still loading, do not clear cache or mark as loaded. Just wait.
            val pluginsLoaded = PluginManager.loadedOnlinePlugins || PluginManager.loadedLocalPlugins
            if (!pluginsLoaded) {
                return
            }
            // If plugins are fully loaded and we have no active providers, clear rows/expandable
            state.consolidatedRows.clear()
            state.expandable.clear()
            state.isLoaded = true
            state.lastRefreshTime = System.currentTimeMillis()
            if (tabIndex == _currentTab.value) {
                _page.postValue(Resource.Success(state.expandable))
                _preview.postValue(Resource.Failure(false, "No active providers for this tab"))
            }
            return
        }

        // Fetch from target APIs in parallel
        val results = coroutineScope {
            targetApis.map { activeApi ->
                async {
                    try {
                        kotlinx.coroutines.withTimeoutOrNull(8000L) {
                            val apiRepo = APIRepository(activeApi)
                            when (val res = apiRepo.getMainPage(page = 1, nameIndex = null, tabIndex = tabIndex)) {
                                is Resource.Success -> {
                                    res.value.filterNotNull().flatMap { it.items }.filter { row ->
                                        isSectionAllowedForApi(activeApi.name, row.name, tabIndex)
                                    }
                                }
                                else -> null
                            }
                        }
                    } catch (e: Exception) {
                        null
                    }
                }
            }.awaitAll()
        }

        val successfulResults = results.filterNotNull()
        val fetchedRows = successfulResults.flatten()

        if (fetchedRows.isEmpty()) {
            // All API requests failed or returned empty. Keep existing cache and exit.
            state.isLoading = false
            state.isLoaded = true
            state.lastRefreshTime = System.currentTimeMillis()
            if (tabIndex == _currentTab.value) {
                _page.postValue(Resource.Success(state.expandable))
                if (state.previewResponses.isNotEmpty()) {
                    _preview.postValue(Resource.Success((state.previewResponsesAdded.size < state.currentShuffledList.size) to state.previewResponses))
                }
            }
            return
        }

        // Populate a temporary map first to ensure we do not overwrite cache with empty data
        val temporaryMap = mutableMapOf<String, ExpandableHomepageList>()
        val grouped = fetchedRows.groupBy { it.name }

        grouped.forEach { (rowName, rows) ->
            if (!isRowMatchingTab(rowName, tabIndex)) return@forEach

            val allShows = rows.flatMap { it.list }
            val filteredShows = allShows.filter { show ->
                showMatchesTab(show, tabIndex, rowName)
            }

            val deduplicatedShows = deduplicateList(filteredShows)

            if (deduplicatedShows.isNotEmpty()) {
                val baseRow = rows.first()
                var displayName = rowName
                if (tabIndex == 1) {
                    if (rowName.equals("Japanese 18+", ignoreCase = true)) {
                        displayName = "Japanese"
                    } else if (rowName.equals("Chinese 18+", ignoreCase = true)) {
                        displayName = "Chinese"
                    }
                }
                val mergedList = HomePageList(
                    name = displayName,
                    list = deduplicatedShows,
                    isHorizontalImages = baseRow.isHorizontalImages
                )
                val filteredList = context?.filterHomePageListByFilmQuality(mergedList) ?: mergedList
                val existing = temporaryMap[displayName]
                if (existing != null) {
                    existing.list = existing.list.copy(
                        list = CopyOnWriteArrayList(deduplicateList(existing.list.list + filteredList.list))
                    )
                } else {
                    temporaryMap[displayName] = ExpandableHomepageList(
                        filteredList.copy(
                            list = CopyOnWriteArrayList(filteredList.list)
                        ), 1, true
                    )
                }
            }
        }

        if (temporaryMap.isEmpty()) {
            // All fetched items were filtered out or empty. Keep the existing cached data and do NOT emit empty.
            state.isLoading = false
            state.isLoaded = true
            state.lastRefreshTime = System.currentTimeMillis()
            if (tabIndex == _currentTab.value) {
                _page.postValue(Resource.Success(state.expandable))
                if (state.previewResponses.isNotEmpty()) {
                    _preview.postValue(Resource.Success((state.previewResponsesAdded.size < state.currentShuffledList.size) to state.previewResponses))
                }
            }
            return
        }

        state.consolidatedRows.clear()
        state.consolidatedRows.addAll(fetchedRows)

        state.expandable.clear()
        state.expandable.putAll(temporaryMap)

        synchronized(state.expandable) {
            val orderedMap = LinkedHashMap<String, ExpandableHomepageList>()
            state.expandable.forEach { (name, value) ->
                val hasMovieMod = value.list.list.any {
                    val clean = getCleanApiName(it.apiName)
                    clean == "moviemod" || clean == "moviesmod"
                }
                if (!hasMovieMod) {
                    orderedMap[name] = value
                }
            }
            state.expandable.forEach { (name, value) ->
                val hasMovieMod = value.list.list.any {
                    val clean = getCleanApiName(it.apiName)
                    clean == "moviemod" || clean == "moviesmod"
                }
                if (hasMovieMod) {
                    orderedMap[name] = value
                }
            }
            state.expandable.clear()
            state.expandable.putAll(orderedMap)
        }

        state.isLoaded = true
        state.isLoading = false
        state.lastRefreshTime = System.currentTimeMillis()
        withContext(Dispatchers.IO) {
            saveTabCache(tabIndex, state.expandable)
        }

        if (tabIndex == _currentTab.value) {
            _page.postValue(Resource.Success(state.expandable))

            // Now load the preview banner using items from this tab's expandable rows
            val allItems = state.expandable.values.flatMap { it.list.list }
            if (allItems.isNotEmpty()) {
                val deduplicatedItems = deduplicateList(allItems)
                val shuffledList = deduplicatedItems.shuffled().distinctBy { it.url }
                if (shuffledList.isNotEmpty()) {
                    val randomItems = context?.filterSearchResultByFilmQuality(shuffledList) ?: shuffledList
                    state.previewResponses.clear()
                    state.previewResponsesAdded.clear()

                    val addItems = randomItems.take(3)
                    val previewAdd = addItems.amap { item ->
                        val providerApi = getApiFromNameNull(item.apiName)
                        if (providerApi != null) {
                            try {
                                kotlinx.coroutines.withTimeoutOrNull(5000L) {
                                    APIRepository(providerApi).load(item.url)
                                }
                            } catch (e: Exception) {
                                null
                            }
                        } else null
                    }.mapNotNull { if (it != null && it is Resource.Success) it.value else null }

                    state.previewResponses.addAll(previewAdd)
                    state.previewResponsesAdded.addAll(addItems.map { it.url })
                    state.currentShuffledList = randomItems
                    _randomItems.postValue(randomItems)
                }
            }

            if (state.previewResponses.isEmpty()) {
                _preview.postValue(Resource.Failure(false, "No preview items loaded"))
            } else {
                _preview.postValue(Resource.Success((state.previewResponsesAdded.size < state.currentShuffledList.size) to state.previewResponses))
            }
        }
    }

    private fun load(api: MainAPI): Job = ioSafe {
        _apiName.postValue("All Sources")
        _randomItems.postValue(listOf())

        val currentIdx = _currentTab.value ?: 0
        val currentTabState = tabStates[currentIdx]

        if (currentTabState.expandable.isEmpty()) {
            val cachedData = loadTabCache(currentIdx)
            if (cachedData != null) {
                currentTabState.expandable.putAll(cachedData)
            }
        }

        if (currentTabState.expandable.isNotEmpty()) {
            _page.postValue(Resource.Success(currentTabState.expandable))
            if (currentTabState.previewResponses.isNotEmpty()) {
                _preview.postValue(Resource.Success((currentTabState.previewResponsesAdded.size < currentTabState.currentShuffledList.size) to currentTabState.previewResponses))
            }
            _randomItems.postValue(currentTabState.currentShuffledList)
        } else {
            _page.postValue(Resource.Loading())
            _preview.postValue(Resource.Loading())
        }
        addJob?.cancel()

        // Reset all tabs
        for (i in 0 until 6) {
            tabStates[i].isLoaded = false
            tabStates[i].isLoading = false
            tabStates[i].lastRefreshTime = 0L
            
            // Only clear tab state details if they are empty (i.e. no cached content)
            if (tabStates[i].expandable.isEmpty()) {
                tabStates[i].consolidatedRows.clear()
                tabStates[i].previewResponses.clear()
                tabStates[i].previewResponsesAdded.clear()
                tabStates[i].currentShuffledList = emptyList()
            }
        }

        // Load the currently selected tab
        loadTabContentInternal(currentIdx)
        isCurrentlyLoadingName = null
    }

    fun click(callback: SearchClickCallback) {
        if (callback.action != SEARCH_ACTION_FOCUSED) {
            SearchHelper.handleSearchClickCallback(callback)
        }
    }

    private val _popup = MutableLiveData<Pair<ExpandableHomepageList, (() -> Unit)?>?>(null)
    val popup: LiveData<Pair<ExpandableHomepageList, (() -> Unit)?>?> = _popup

    fun popup(list: ExpandableHomepageList?, deleteCallback: (() -> Unit)? = null) {
        if (list == null)
            _popup.postValue(null)
        else
            _popup.postValue(list to deleteCallback)
    }

    private fun bookmarksUpdated(unused: Boolean) {
        reloadStored()
    }

    private fun afterPluginsLoaded(forceReload: Boolean) {
        loadAndCancel(DataStoreHelper.currentHomePage, forceReload)
    }

    private fun afterMainPluginsLoaded(unused: Boolean = false) {
        loadAndCancel(DataStoreHelper.currentHomePage, false)
    }

    private fun reloadHome(unused: Boolean = false) {
        loadAndCancel(DataStoreHelper.currentHomePage, true)
    }

    private fun reloadAccount(unused: Boolean = false) {
        _currentAccount.postValue(
            getCurrentAccount()
        )
    }

    init {
        MainActivity.bookmarksUpdatedEvent += ::bookmarksUpdated
        MainActivity.afterPluginsLoadedEvent += ::afterPluginsLoaded
        MainActivity.mainPluginsLoadedEvent += ::afterMainPluginsLoaded
        MainActivity.reloadHomeEvent += ::reloadHome
        MainActivity.reloadAccountEvent += ::reloadAccount

        // Preload all caches asynchronously into memory state
        viewModelScope.launchSafe {
            withContext(Dispatchers.IO) {
                for (i in 0 until 6) {
                    try {
                        val cachedData = loadTabCache(i)
                        if (cachedData != null) {
                            val state = tabStates[i]
                            if (state.expandable.isEmpty()) {
                                state.expandable.putAll(cachedData)
                            }
                        }
                    } catch (e: Exception) {
                        logError(e)
                    }
                }
            }
            // Once preloaded, if the current tab is still loading, notify success if we have the cached data
            val currentIdx = _currentTab.value ?: 0
            val state = tabStates[currentIdx]
            if (state.expandable.isNotEmpty() && _page.value is Resource.Loading) {
                _page.postValue(Resource.Success(state.expandable))
            }
        }
    }

    override fun onCleared() {
        MainActivity.bookmarksUpdatedEvent -= ::bookmarksUpdated
        MainActivity.afterPluginsLoadedEvent -= ::afterPluginsLoaded
        MainActivity.mainPluginsLoadedEvent -= ::afterMainPluginsLoaded
        MainActivity.reloadHomeEvent -= ::reloadHome
        MainActivity.reloadAccountEvent -= ::reloadAccount
        super.onCleared()
    }

    fun queryTextSubmit(query: String) {
        QuickSearchFragment.pushSearch(
            query,
            repo?.name?.let { arrayOf(it) })
    }

    fun queryTextChange(newText: String) {
        // do nothing
    }

    fun loadStoredData() {
        val list = EnumSet.noneOf(WatchType::class.java)
        DataStoreHelper.homeBookmarkedList.map { WatchType.fromInternalId(it) }.let {
            list.addAll(it)
        }
        loadStoredData(list)
    }

    fun reloadStored() {
        loadResumeWatching()
        loadStoredData()
    }

    fun click(load: LoadClickCallback) {
        loadResult(load.response.url, load.response.apiName, load.response.name, load.action)
    }

    // only save the key if it is from UI, as we don't want internal functions changing the setting
    fun loadAndCancel(
        preferredApiName: String?,
        forceReload: Boolean = true,
        fromUI: Boolean = false
    ) =
        ioSafe {
            //println("trying to load $preferredApiName")
            // Since plugins are loaded in stages this function can get called multiple times.
            // The issue with this is that the homepage may be fetched multiple times while the first request is loading
            // api?.let { expandable[it.name]?.list?.list?.isNotEmpty() } == true
            val currentPage = page.value

            // if we don't need to reload and we have a valid homepage or currently loading the same thing then return
            val currentLoading = isCurrentlyLoadingName
            if (!forceReload && (currentPage is Resource.Success && currentPage.value.isNotEmpty() || (currentLoading != null && currentLoading == preferredApiName))) {
                return@ioSafe
            }

            val api = getApiFromNameNull(preferredApiName)
            if (preferredApiName == noneApi.name) {
                // just set to random
                if (fromUI) DataStoreHelper.currentHomePage = noneApi.name
                loadAndCancel(noneApi)
            } else if (preferredApiName == randomApi.name) {
                // randomize the api, if none exist like if not loaded or not installed
                // then use nothing
                val validAPIs = context?.filterProviderByPreferredMedia()
                if (validAPIs.isNullOrEmpty()) {
                    loadAndCancel(noneApi)
                } else {
                    val apiRandom = validAPIs.random()
                    loadAndCancel(apiRandom)
                    if (fromUI) DataStoreHelper.currentHomePage = apiRandom.name
                }
            } else if (api == null) {
                // API is not found aka not loaded or removed, post the loading
                // progress if waiting for plugins, otherwise nothing
                if (PluginManager.loadedOnlinePlugins || PluginManager.isSafeMode()) {
                    loadAndCancel(noneApi)
                } else {
                    _page.postValue(Resource.Loading())
                    if (preferredApiName != null)
                        _apiName.postValue(preferredApiName)
                }
            } else {
                // if the api is found, then set it to it and save key
                if (fromUI) DataStoreHelper.currentHomePage = api.name
                loadAndCancel(api)
            }
            reloadAccount()
        }

    fun reloadCurrentTab() {
        val currentIdx = _currentTab.value ?: 0
        val state = tabStates[currentIdx]
        state.isLoaded = false
        state.isLoading = false
        state.lastRefreshTime = 0L
        state.expandable.clear()
        state.previewResponses.clear()
        state.previewResponsesAdded.clear()
        removeKey("home_tab_cache_$currentIdx")
        val ctx = context
        if (ctx != null) {
            val file = ctx.filesDir.resolve("home_tab_cache_$currentIdx.bin")
            if (file.exists()) {
                try {
                    file.delete()
                } catch (e: Exception) {
                    logError(e)
                }
            }
        }
        viewModelScope.launchSafe {
            _page.postValue(Resource.Loading())
            _preview.postValue(Resource.Loading())
            loadTabContentInternal(currentIdx)
        }
    }
}

// Serialization helper classes for homepage caching
data class SimpleSearchResponse(
    val name: String = "",
    val url: String = "",
    val apiName: String = "",
    val typeName: String? = null,
    val posterUrl: String? = null,
    val id: Int? = null,
    val qualityName: String? = null,
    val scoreValue: Double? = null
)

data class SimpleHomePageList(
    val name: String = "",
    val list: List<SimpleSearchResponse> = emptyList(),
    val isHorizontalImages: Boolean = false
)

data class SimpleExpandableHomepageList(
    val list: SimpleHomePageList = SimpleHomePageList(),
    val currentPage: Int = 1,
    val hasNext: Boolean = false
)

data class CachedHomepageMap(
    val data: Map<String, SimpleExpandableHomepageList> = emptyMap()
)
