package com.lagradost.cloudstream3.metaproviders

import com.lagradost.cloudstream3.MainAPI

open class TmdbProvider : MainAPI() {
    open val includeAdult: Boolean = false
    open val useMetaLoadResponse: Boolean = false
    open val apiName: String = "TMDB"
    open val disableSeasonZero: Boolean = true
}
