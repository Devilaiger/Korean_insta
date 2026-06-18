package com.seoulentertainment.app.ui.home

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.lagradost.api.Log
import com.seoulentertainment.app.APIHolder.apis
import com.seoulentertainment.app.HomePageList
import com.seoulentertainment.app.MainAPI
import com.seoulentertainment.app.SearchResponse
import com.seoulentertainment.app.mvvm.Resource
import com.seoulentertainment.app.ui.APIRepository
import com.seoulentertainment.app.utils.AppContextUtils.filterHomePageListByFilmQuality
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.coroutines.delay
import java.io.FileOutputStream
import java.io.BufferedOutputStream
import java.io.DataOutputStream
import java.util.concurrent.CopyOnWriteArrayList

class HomeSyncWorker(
    val context: Context,
    workerParams: WorkerParameters
) : CoroutineWorker(context, workerParams) {

    companion object {
        private const val TAG = "HomeSyncWorker"
    }

    override suspend fun doWork(): Result = withContext(Dispatchers.IO) {
        Log.i(TAG, "Starting HomeSyncWorker background synchronization")
        
        try {
            // Sequential tab loading
            for (tabIndex in 0 until 5) { // Sync top 5 tabs (Korean, Asian, Anime, Hollywood, KTV)
                val targetApis = getApisForTab(tabIndex)
                if (targetApis.isEmpty()) continue

                val temporaryMap = mutableMapOf<String, HomeViewModel.ExpandableHomepageList>()
                
                // Sequential API requests per extension to prevent IP block
                for (activeApi in targetApis) {
                    try {
                        val apiRepo = APIRepository(activeApi)
                        val res = apiRepo.getMainPage(page = 1, nameIndex = null, tabIndex = tabIndex)
                        if (res is Resource.Success) {
                            val items = res.value.filterNotNull().flatMap { it.items }.filter { row ->
                                HomeViewModel.isSectionAllowedForApi(activeApi.name, row.name, tabIndex)
                            }
                            
                            val grouped = items.groupBy { it.name }
                            grouped.forEach { (rowName, rows) ->
                                val allShows = rows.flatMap { it.list }
                                val filteredShows = allShows.filter { show ->
                                    HomeViewModel.isSectionAllowedForApi(show.apiName, rowName, tabIndex)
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
                                    val filteredList = context.filterHomePageListByFilmQuality(mergedList)
                                    val existing = temporaryMap[displayName]
                                    if (existing != null) {
                                        existing.list = existing.list.copy(
                                            list = CopyOnWriteArrayList(deduplicateList(existing.list.list + filteredList.list))
                                        )
                                    } else {
                                        temporaryMap[displayName] = HomeViewModel.ExpandableHomepageList(
                                            filteredList.copy(
                                                list = CopyOnWriteArrayList(filteredList.list)
                                            ), 1, true
                                        )
                                    }
                                }
                            }
                        }
                    } catch (e: Exception) {
                        Log.e(TAG, "Error fetching API ${activeApi.name} for tab $tabIndex: $e")
                    }
                    
                    // Throttling between extensions to prevent heavy concurrent spikes
                    delay(300L)
                }

                if (temporaryMap.isNotEmpty()) {
                    val orderedMap = LinkedHashMap<String, HomeViewModel.ExpandableHomepageList>()
                    temporaryMap.forEach { (name, value) ->
                        val hasMovieMod = value.list.list.any {
                            val clean = HomeViewModel.getCleanApiName(it.apiName)
                            clean == "moviemod" || clean == "moviesmod"
                        }
                        if (!hasMovieMod) orderedMap[name] = value
                    }
                    temporaryMap.forEach { (name, value) ->
                        val hasMovieMod = value.list.list.any {
                            val clean = HomeViewModel.getCleanApiName(it.apiName)
                            clean == "moviemod" || clean == "moviesmod"
                        }
                        if (hasMovieMod) orderedMap[name] = value
                    }

                    saveTabCache(tabIndex, orderedMap)
                    Log.i(TAG, "Successfully synced and cached tab $tabIndex")
                }
            }
            Result.success()
        } catch (e: Exception) {
            Log.e(TAG, "HomeSyncWorker failed: $e")
            Result.retry()
        }
    }

    private fun getApisForTab(tabIndex: Int): List<MainAPI> {
        val active = apis.filter { it.hasMainPage && isQualityProvider(it.name) }
        val mapping = HomeViewModel.tabExtensionMapping[tabIndex] ?: return emptyList()
        return active.filter { api ->
            val cleanName = HomeViewModel.getCleanApiName(api.name)
            mapping.containsKey(cleanName)
        }
    }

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
               lower.contains("some")
    }

    private fun getDeduplicationKey(name: String): String {
        return com.seoulentertainment.app.ui.search.SearchResultBuilder.cleanTitle(name)
            .lowercase()
            .replace(Regex("[^a-z0-9]"), "")
            .trim()
    }

    private fun deduplicateList(items: List<SearchResponse>): List<SearchResponse> {
        val seen = mutableSetOf<String>()
        return items.filter { item ->
            val urlKey = item.url
            val titleKey = getDeduplicationKey(item.name)
            val isDuplicate = seen.contains(urlKey) || (titleKey.isNotEmpty() && seen.contains(titleKey))
            if (!isDuplicate) {
                seen.add(urlKey)
                if (titleKey.isNotEmpty()) seen.add(titleKey)
                true
            } else false
        }
    }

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
            } catch (e2: Exception) { null }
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
            } catch (e2: Exception) { null }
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
            } catch (e2: Exception) { null }
        }
    }

    private fun saveTabCache(tabIndex: Int, expandable: Map<String, HomeViewModel.ExpandableHomepageList>) {
        val file = context.filesDir.resolve("home_tab_cache_$tabIndex.bin")
        try {
            FileOutputStream(file).use { fos ->
                BufferedOutputStream(fos).use { bos ->
                    DataOutputStream(bos).use { dos ->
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
                        }
                    }
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "saveTabCache failed: $e")
        }
    }
}
