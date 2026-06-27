package com.seoulentertainment.app.utils.premium

import com.fasterxml.jackson.annotation.JsonProperty
import com.seoulentertainment.app.SeoulEntertainmentApp.Companion.getKey
import com.seoulentertainment.app.SeoulEntertainmentApp.Companion.setKey
import com.seoulentertainment.app.utils.DataStoreHelper
import com.seoulentertainment.app.utils.AppUtils.toJson
import com.seoulentertainment.app.utils.AppUtils.parseJson
import com.seoulentertainment.app.utils.AppUtils.tryParseJson
import com.seoulentertainment.app.syncproviders.AccountManager
import com.seoulentertainment.app.ui.WatchType
import com.seoulentertainment.app.MainActivity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject

object BookmarkSyncManager {

    data class SyncRecord(
        @JsonProperty("id") val id: Int,
        @JsonProperty("watchState") val watchState: Int,
        @JsonProperty("bookmarkedData") val bookmarkedData: DataStoreHelper.BookmarkedData
    )

    suspend fun syncBookmarks() = withContext(Dispatchers.IO) {
        val token = FirebaseManager.getJwtToken() ?: return@withContext
        val bookmarkedItems = DataStoreHelper.getAllBookmarkedData()

        val localRecords = bookmarkedItems.mapNotNull { bookmarkedData ->
            val id = bookmarkedData.id ?: return@mapNotNull null
            val watchState = DataStoreHelper.getResultWatchState(id).internalId
            SyncRecord(id, watchState, bookmarkedData)
        }

        val client = OkHttpClient()
        val jsonPayload = JSONObject().apply {
            val localBookmarksArray = JSONArray()
            localRecords.forEach { record ->
                localBookmarksArray.put(JSONObject(record.toJson()))
            }
            put("localBookmarks", localBookmarksArray)
        }

        val requestBody = jsonPayload.toString().toRequestBody("application/json".toMediaTypeOrNull())
        val request = Request.Builder()
            .url("${PremiumManager.WORKER_BASE_URL}/user/bookmarks/sync")
            .header("Authorization", "Bearer $token")
            .post(requestBody)
            .build()

        try {
            client.newCall(request).execute().use { response ->
                if (response.isSuccessful) {
                    val body = response.body.string()
                    val jsonResponse = JSONObject(body)
                    val bookmarksArray = jsonResponse.getJSONArray("bookmarks")

                    // Apply merged bookmarks locally
                    for (i in 0 until bookmarksArray.length()) {
                        val recordObj = bookmarksArray.getJSONObject(i)
                        val record = tryParseJson<SyncRecord>(recordObj.toString()) ?: continue

                        // Save watch state
                        DataStoreHelper.setResultWatchState(record.id, record.watchState)

                        // Save bookmarked data if it's not NONE
                        if (record.watchState != WatchType.NONE.internalId) {
                            DataStoreHelper.setBookmarkedData(record.id, record.bookmarkedData)
                        } else {
                            DataStoreHelper.deleteBookmarkedData(record.id)
                        }
                    }
                    AccountManager.localListApi.requireLibraryRefresh = true

                    withContext(Dispatchers.Main) {
                        MainActivity.bookmarksUpdatedEvent.invoke(true)
                        MainActivity.reloadLibraryEvent.invoke(true)
                    }
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}
