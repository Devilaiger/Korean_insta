package com.seoulentertainment.app.ui.search

import com.seoulentertainment.app.SearchResponse
import kotlinx.serialization.Serializable
import java.util.WeakHashMap

@Serializable
data class ProviderInfo(
    val name: String,
    val url: String,
    val apiName: String,
    val posterUrl: String? = null,
    val score: Double? = null,
    val quality: String? = null
)

object MergedSearchResultHelper {
    private val altProvidersMap = WeakHashMap<SearchResponse, String>()

    var SearchResponse.alternativeProviders: String?
        get() = altProvidersMap[this]
        set(value) {
            if (value != null) {
                altProvidersMap[this] = value
            } else {
                altProvidersMap.remove(this)
            }
        }
}
