package com.lagradost.cloudstream3.syncproviders

enum class SyncIdName {
    Mal,
    Anilist,
    MyAnimeList,
    Imdb,
    Tmdb,
    LocalList,
    Simkl,
    Kitsu,
    Trakt;
}

fun SyncIdName.toHostSyncIdName(): com.seoulentertainment.app.syncproviders.SyncIdName {
    return when (this) {
        SyncIdName.Mal -> com.seoulentertainment.app.syncproviders.SyncIdName.MyAnimeList
        else -> com.seoulentertainment.app.syncproviders.SyncIdName.valueOf(this.name)
    }
}

fun com.seoulentertainment.app.syncproviders.SyncIdName.toLagradostSyncIdName(): SyncIdName {
    return try {
        SyncIdName.valueOf(this.name)
    } catch (e: Exception) {
        SyncIdName.MyAnimeList
    }
}

