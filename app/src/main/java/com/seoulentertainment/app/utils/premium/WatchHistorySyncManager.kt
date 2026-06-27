package com.seoulentertainment.app.utils.premium

import com.fasterxml.jackson.annotation.JsonProperty
import com.seoulentertainment.app.SeoulEntertainmentApp.Companion.getKey
import com.seoulentertainment.app.SeoulEntertainmentApp.Companion.setKey
import com.seoulentertainment.app.utils.DataStoreHelper
import com.seoulentertainment.app.utils.downloader.DownloadObjects
import com.seoulentertainment.app.utils.AppUtils.toJson
import com.seoulentertainment.app.utils.AppUtils.parseJson
import com.seoulentertainment.app.utils.AppUtils.tryParseJson
import com.seoulentertainment.app.utils.DOWNLOAD_HEADER_CACHE
import com.seoulentertainment.app.syncproviders.AccountManager
import com.seoulentertainment.app.MainActivity
import android.util.Log
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject

object WatchHistorySyncManager {

    data class SyncRecord(
        @JsonProperty("parentId") val parentId: Int,
        @JsonProperty("resumeWatching") val resumeWatching: DownloadObjects.ResumeWatching,
        @JsonProperty("headerCached") val headerCached: DownloadObjects.DownloadHeaderCached?,
        @JsonProperty("posDur") val posDur: DataStoreHelper.PosDur?
    )

    suspend fun syncWatchHistory() = withContext(Dispatchers.IO) {
        val token = FirebaseManager.getJwtToken() ?: return@withContext
        try {
            val parentIds = DataStoreHelper.getAllResumeStateIds() ?: emptyList()
            val localRecords = parentIds.mapNotNull { parentId ->
                val resumeWatching = DataStoreHelper.getLastWatched(parentId) ?: return@mapNotNull null
                val headerCached = getKey<DownloadObjects.DownloadHeaderCached>(
                    DOWNLOAD_HEADER_CACHE,
                    parentId.toString()
                )
                val posDur = resumeWatching.episodeId?.let { DataStoreHelper.getViewPos(it) }
                SyncRecord(parentId, resumeWatching, headerCached, posDur)
            }

            val client = OkHttpClient()
            val jsonPayload = JSONObject().apply {
                val localHistoryArray = JSONArray()
                localRecords.forEach { record ->
                    localHistoryArray.put(JSONObject(record.toJson()))
                }
                put("localHistory", localHistoryArray)
            }

            val requestBody = jsonPayload.toString().toRequestBody("application/json".toMediaTypeOrNull())
            val request = Request.Builder()
                .url("${PremiumManager.WORKER_BASE_URL}/user/watch-history/sync")
                .header("Authorization", "Bearer $token")
                .post(requestBody)
                .build()

            client.newCall(request).execute().use { response ->
                if (response.isSuccessful) {
                    val body = response.body.string()
                    val jsonResponse = JSONObject(body)
                    val watchHistoryArray = jsonResponse.getJSONArray("watchHistory")

                    // Apply merged watch history locally
                    for (i in 0 until watchHistoryArray.length()) {
                        val recordObj = watchHistoryArray.getJSONObject(i)
                        val record = tryParseJson<SyncRecord>(recordObj.toString()) ?: continue

                        // Save resume watching
                        DataStoreHelper.setLastWatched(
                            record.resumeWatching.parentId,
                            record.resumeWatching.episodeId,
                            record.resumeWatching.episode,
                            record.resumeWatching.season,
                            record.resumeWatching.isFromDownload,
                            record.resumeWatching.updateTime
                        )

                        // Save header cache
                        record.headerCached?.let {
                            setKey(DOWNLOAD_HEADER_CACHE, record.parentId.toString(), it)
                        }

                        // Save position duration
                        if (record.resumeWatching.episodeId != null && record.posDur != null) {
                            DataStoreHelper.setViewPos(
                                record.resumeWatching.episodeId,
                                record.posDur.position,
                                record.posDur.duration
                            )
                        }
                    }
                    AccountManager.localListApi.requireLibraryRefresh = true

                    withContext(Dispatchers.Main) {
                        MainActivity.reloadHomeEvent.invoke(true)
                    }
                } else {
                    Log.e("WatchHistorySync", "Sync failed: ${response.message}")
                }
            }
        } catch (e: Exception) {
            Log.e("WatchHistorySync", "Error during watch history sync", e)
            e.printStackTrace()
        }
    }
}
