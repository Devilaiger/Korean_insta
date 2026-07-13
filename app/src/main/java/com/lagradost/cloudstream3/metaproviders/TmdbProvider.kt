package com.lagradost.cloudstream3.metaproviders

import com.lagradost.cloudstream3.MainAPI

import com.lagradost.cloudstream3.MainPageRequest
import com.lagradost.cloudstream3.HomePageResponse

open class TmdbProvider : MainAPI() {
    open val includeAdult: Boolean = false
    open val useMetaLoadResponse: Boolean = false
    open val apiName: String = "TMDB"
    open val disableSeasonZero: Boolean = true

    override suspend fun getMainPage(
        page: Int,
        request: MainPageRequest,
    ): HomePageResponse {
        throw NotImplementedError()
    }
}
