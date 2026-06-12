package com.seoulentertainment.app.ui.search

import com.seoulentertainment.app.Score
import com.seoulentertainment.app.SearchQuality
import com.seoulentertainment.app.SearchResponse
import com.seoulentertainment.app.TvType

//TODO Relevance of this class since it's not used
class SyncSearchViewModel {
    data class SyncSearchResultSearchResponse(
        override val name: String,
        override val url: String,
        override val apiName: String,
        override var type: TvType?,
        override var posterUrl: String?,
        override var id: Int?,
        override var quality: SearchQuality? = null,
        override var posterHeaders: Map<String, String>? = null,
        override var score: Score? = null,
    ) : SearchResponse
}
