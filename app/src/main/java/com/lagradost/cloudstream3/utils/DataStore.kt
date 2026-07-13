package com.lagradost.cloudstream3.utils

import android.content.Context
import android.content.SharedPreferences
import com.fasterxml.jackson.annotation.JsonProperty
import com.seoulentertainment.app.SearchQuality as HostSearchQuality
import com.seoulentertainment.app.Score as HostScore
import com.seoulentertainment.app.TvType as HostTvType
import com.seoulentertainment.app.utils.DataStoreHelper as HostDataStoreHelper
import com.seoulentertainment.app.utils.DataStore as HostDataStore
import com.lagradost.cloudstream3.toLagradostTvType
import com.lagradost.cloudstream3.toLagradostSearchQuality
import com.lagradost.cloudstream3.toLagradostScore

const val USER_PROVIDER_API = "user_custom_sites"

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
        @JsonProperty("name") override val name: String,
        @JsonProperty("url") override val url: String,
        @JsonProperty("apiName") override val apiName: String,
        @JsonProperty("type") var hostType: HostTvType? = null,
        @JsonProperty("posterUrl") override var posterUrl: String?,
        @JsonProperty("watchPos") val watchPos: PosDur?,
        @JsonProperty("id") override var id: Int?,
        @JsonProperty("parentId") val parentId: Int?,
        @JsonProperty("episode") val episode: Int?,
        @JsonProperty("season") val season: Int?,
        @JsonProperty("isFromDownload") val isFromDownload: Boolean,
        @JsonProperty("quality") var hostQuality: HostSearchQuality? = null,
        @JsonProperty("posterHeaders") override var posterHeaders: Map<String, String>? = null,
        @JsonProperty("score") var hostScore: HostScore? = null,
    ) : com.lagradost.cloudstream3.SearchResponse {
        override var type: com.lagradost.cloudstream3.TvType?
            get() = hostType?.toLagradostTvType()
            set(value) { hostType = value?.toHostTvType() }

        override var quality: com.lagradost.cloudstream3.SearchQuality?
            get() = hostQuality?.toLagradostSearchQuality()
            set(value) { hostQuality = value?.toHostSearchQuality() }

        override var score: com.lagradost.cloudstream3.Score?
            get() = hostScore?.toLagradostScore()
            set(value) { hostScore = value?.toHostScore() }
    }

    data class PosDur(
        @JsonProperty("position") val position: Long,
        @JsonProperty("duration") val duration: Long
    )
}
