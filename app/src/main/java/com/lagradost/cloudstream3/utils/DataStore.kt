package com.lagradost.cloudstream3.utils

import android.content.Context
import android.content.SharedPreferences
import com.fasterxml.jackson.annotation.JsonProperty
import com.seoulentertainment.app.SearchQuality as HostSearchQuality
import com.seoulentertainment.app.Score as HostScore
import com.seoulentertainment.app.TvType as HostTvType
import com.seoulentertainment.app.utils.DataStoreHelper as HostDataStoreHelper
import com.seoulentertainment.app.utils.DataStore as HostDataStore

object DataStore {
    @JvmStatic
    fun Context.getDefaultSharedPrefs(): SharedPreferences {
        return with(HostDataStore) {
            this@getDefaultSharedPrefs.getDefaultSharedPrefs()
        }
    }

    @JvmStatic
    fun Context.getSharedPrefs(): SharedPreferences {
        return with(HostDataStore) {
            this@getSharedPrefs.getSharedPrefs()
        }
    }
}

object DataStoreHelper {
    data class ResumeWatchingResult(
        @JsonProperty("name") val name: String,
        @JsonProperty("url") val url: String,
        @JsonProperty("apiName") val apiName: String,
        @JsonProperty("type") var type: HostTvType? = null,
        @JsonProperty("posterUrl") var posterUrl: String?,
        @JsonProperty("watchPos") val watchPos: PosDur?,
        @JsonProperty("id") var id: Int?,
        @JsonProperty("parentId") val parentId: Int?,
        @JsonProperty("episode") val episode: Int?,
        @JsonProperty("season") val season: Int?,
        @JsonProperty("isFromDownload") val isFromDownload: Boolean,
        @JsonProperty("quality") var quality: HostSearchQuality? = null,
        @JsonProperty("posterHeaders") var posterHeaders: Map<String, String>? = null,
        @JsonProperty("score") var score: HostScore? = null,
    )

    data class PosDur(
        @JsonProperty("position") val position: Long,
        @JsonProperty("duration") val duration: Long
    )
}
