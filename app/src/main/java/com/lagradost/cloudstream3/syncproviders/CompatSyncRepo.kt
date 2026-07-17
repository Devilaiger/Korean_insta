package com.lagradost.cloudstream3.syncproviders

import com.seoulentertainment.app.syncproviders.SyncAPI as BaseSyncAPI
import com.seoulentertainment.app.syncproviders.SyncRepo as BaseSyncRepo
import com.seoulentertainment.app.syncproviders.AuthUser as BaseAuthUser
import com.lagradost.cloudstream3.SearchResponse
import com.lagradost.cloudstream3.TvType
import com.lagradost.cloudstream3.SearchQuality
import com.lagradost.cloudstream3.Score

class AuthUser(
    val id: Int,
    val name: String?,
    val avatarUrl: String? = null
)

abstract class SyncAPI {
    class LibraryMetadata(
        val allLibraryLists: List<LibraryList>
    )

    class LibraryList(
        val name: com.lagradost.cloudstream3.utils.UiText,
        val items: List<LibraryItem>
    )

    class LibraryItem(
        override val name: String,
        override val url: String,
        val syncId: String,
        val episodesCompleted: Int?,
        val episodesTotal: Int?,
        val personalRating: Score?,
        val lastUpdatedUnixTime: Long?,
        override val apiName: String,
        override var type: TvType?,
        override var posterUrl: String?,
        override var posterHeaders: Map<String, String>?,
        override var quality: SearchQuality?,
        val releaseDate: java.util.Date?,
        override var id: Int? = null,
        val plot: String? = null,
        override var score: Score? = null,
        val tags: List<String>? = null
    ) : SearchResponse
}

class SyncRepo(val base: BaseSyncRepo) {
    constructor(api: BaseSyncAPI) : this(BaseSyncRepo(api))

    fun authUser(): AuthUser? {
        val user = base.authUser() ?: return null
        return AuthUser(user.id, user.name, user.profilePicture)
    }

    suspend fun library(): Result<SyncAPI.LibraryMetadata?> {
        return base.library().map { metadata ->
            metadata?.let {
                SyncAPI.LibraryMetadata(
                    allLibraryLists = it.allLibraryLists.map { list ->
                        SyncAPI.LibraryList(
                            object : com.lagradost.cloudstream3.utils.UiText() {
                                override fun asString(context: android.content.Context): String {
                                    return list.name.asString(context)
                                }
                            },
                            list.items.map { item ->
                                SyncAPI.LibraryItem(
                                    name = item.name,
                                    url = item.url,
                                    syncId = item.syncId,
                                    episodesCompleted = item.episodesCompleted,
                                    episodesTotal = item.episodesTotal,
                                    personalRating = Score.from(item.personalRating?.toDouble(10), 10),
                                    lastUpdatedUnixTime = item.lastUpdatedUnixTime,
                                    apiName = item.apiName,
                                    type = item.type?.let { t -> TvType.valueOf(t.name) },
                                    posterUrl = item.posterUrl,
                                    posterHeaders = item.posterHeaders,
                                    quality = item.quality?.let { q -> SearchQuality.valueOf(q.name) },
                                    releaseDate = item.releaseDate,
                                    id = item.id,
                                    plot = item.plot,
                                    score = Score.from(item.score?.toDouble(10), 10),
                                    tags = item.tags
                                )
                            }
                        )
                    }
                )
            }
        }
    }
}

object AccountManager {
    val simklApi: BaseSyncAPI
        get() = com.seoulentertainment.app.syncproviders.AccountManager.simklApi
    val malApi: BaseSyncAPI
        get() = com.seoulentertainment.app.syncproviders.AccountManager.malApi
    val kitsuApi: BaseSyncAPI
        get() = com.seoulentertainment.app.syncproviders.AccountManager.kitsuApi
    val aniListApi: BaseSyncAPI
        get() = com.seoulentertainment.app.syncproviders.AccountManager.aniListApi
    val localListApi: BaseSyncAPI
        get() = com.seoulentertainment.app.syncproviders.AccountManager.localListApi
}
