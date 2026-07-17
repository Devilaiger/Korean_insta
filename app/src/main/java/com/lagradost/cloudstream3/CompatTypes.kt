@file:Suppress("DEPRECATION", "DEPRECATION_ERROR")
package com.lagradost.cloudstream3

import com.seoulentertainment.app.TrailerData
import com.seoulentertainment.app.ActorData as HostActorData
import com.seoulentertainment.app.SearchQuality as HostSearchQuality
import com.seoulentertainment.app.Score as HostScore
import com.seoulentertainment.app.TvType as HostTvType
import com.seoulentertainment.app.Episode as HostEpisode
import com.seoulentertainment.app.LoadResponse as HostLoadResponse
import com.seoulentertainment.app.SearchResponse as HostSearchResponse
import com.seoulentertainment.app.EpisodeResponse as HostEpisodeResponse

object BuildConfig {
    val SIMKL_CLIENT_ID: String get() = com.seoulentertainment.app.BuildConfig.SIMKL_CLIENT_ID
    val SIMKL_CLIENT_SECRET: String get() = com.seoulentertainment.app.BuildConfig.SIMKL_CLIENT_SECRET
    val TMDB_KEY: String get() = com.seoulentertainment.app.BuildConfig.TMDB_KEY
}

enum class TvType(val value: Int?) {
    Movie(1),
    AnimeMovie(2),
    TvSeries(3),
    Cartoon(4),
    Anime(5),
    OVA(6),
    Torrent(7),
    Documentary(8),
    AsianDrama(9),
    Live(10),
    NSFW(11),
    Others(12),
    Music(13),
    AudioBook(14),
    CustomMedia(15),
    Audio(16),
    Podcast(17),
    Video(18);

    fun toHostTvType(): HostTvType {
        return try {
            HostTvType.valueOf(this.name)
        } catch (e: Exception) {
            HostTvType.Others
        }
    }
}

fun HostTvType.toLagradostTvType(): TvType {
    return try {
        TvType.valueOf(this.name)
    } catch (e: Exception) {
        TvType.Others
    }
}


enum class ProviderType {
    DirectProvider,
    TorrentProvider,
    MetaProvider;
}

fun ProviderType.toHostProviderType(): com.seoulentertainment.app.ProviderType {
    return com.seoulentertainment.app.ProviderType.valueOf(this.name)
}


enum class SearchQuality(val value: Int) {
    Cam(1),
    CamRip(2),
    HdCam(3),
    Telesync(4),
    WorkPrint(5),
    Telecine(6),
    HQ(7),
    HD(8),
    HDR(9),
    BlueRay(10),
    DVD(11),
    SD(12),
    FourK(13),
    UHD(14),
    SDR(15),
    WebRip(16);

    companion object {
        fun getQualityFromName(qualityName: String?): SearchQuality {
            val value = com.seoulentertainment.app.utils.getQualityFromName(qualityName)
            return values().firstOrNull { it.value == value } ?: HD
        }
    }

    fun toHostSearchQuality(): HostSearchQuality? {
        return try {
            HostSearchQuality.valueOf(this.name)
        } catch (e: Exception) {
            HostSearchQuality.HD
        }
    }
}

fun HostSearchQuality.toLagradostSearchQuality(): SearchQuality? {
    return try {
        SearchQuality.valueOf(this.name)
    } catch (e: Exception) {
        SearchQuality.HD
    }
}

class Score private constructor(
    private val data: Int,
) {
    fun toByte(maxScore: Int): Byte = toLong(maxScore).toByte()
    fun toInt(maxScore: Int = 10): Int = toLong(maxScore).toInt()
    fun toLong(maxScore: Int = 10): Long = (data.toLong() * maxScore.toLong()) / MAX.toLong()
    fun toFloat(maxScore: Int = 10): Float = (data.toFloat() / MAX.toFloat()) * maxScore.toFloat()
    fun toDouble(maxScore: Int = 10): Double = (data.toDouble() / MAX.toDouble()) * maxScore.toDouble()
    override fun toString(): String = this.toString(10)

    fun toString(
        maxScore: Int,
        decimals: Int = 1,
        removeTrailingZeros: Boolean = true,
        decimalChar: Char = '.'
    ): String {
        return toHostScore().toString(maxScore, decimals, removeTrailingZeros, decimalChar)
    }

    fun toHostScore(): HostScore {
        val scoreVal = toDouble(10).coerceIn(0.0, 10.0)
        return HostScore.from(scoreVal, 10) ?: HostScore.from(0.0, 10)!!
    }

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is Score) return false
        return this.data == other.data
    }

    override fun hashCode(): Int {
        return data.hashCode()
    }

    companion object {
        const val MAX: Int = 1000_000_000
        fun from(value: Int?, maxScore: Int): Score? = value?.let { 
            if (maxScore <= 0) return null
            val calculated = (MAX.toLong() / maxScore.toLong()) * it.toLong()
            val coerced = calculated.coerceIn(0L, MAX.toLong()).toInt()
            Score(coerced)
        }
        fun from(value: Double?, maxScore: Int): Score? = value?.let { 
            if (maxScore <= 0 || it.isNaN()) return null
            val calculated = (MAX.toDouble() / maxScore.toDouble()) * it
            val coerced = calculated.coerceIn(0.0, MAX.toDouble()).toInt()
            Score(coerced)
        }
        fun from10(value: Float?): Score? = from(value?.toDouble(), 10)
        fun from100(value: Float?): Score? = from(value?.toDouble(), 100)
        fun from100(value: Int?): Score? = from(value, 100)
        fun from10(value: Double?): Score? = from(value, 10)
        fun from10(value: Int?): Score? = from(value, 10)
        fun from5(value: Double?): Score? = from(value, 5)
        fun from5(value: Int?): Score? = from(value, 5)
        fun from5(value: String?): Score? = from(value?.toDoubleOrNull(), 5)
        fun from10(value: String?): Score? = from(value?.toDoubleOrNull(), 10)
        fun from100(value: String?): Score? = from(value?.toDoubleOrNull(), 100)
    }
}

fun HostScore.toLagradostScore(): Score? {
    return Score.from(this.toDouble(), 10)
}

enum class DubStatus(val id: Int) {
    None(-1),
    Dubbed(1),
    Subbed(0);

    fun toHostDubStatus(): com.seoulentertainment.app.DubStatus {
        return com.seoulentertainment.app.DubStatus.valueOf(this.name)
    }
}

enum class ShowStatus {
    Completed,
    Ongoing;

    fun toHostShowStatus(): com.seoulentertainment.app.ShowStatus {
        return com.seoulentertainment.app.ShowStatus.valueOf(this.name)
    }
}

fun com.seoulentertainment.app.ShowStatus.toLagradostShowStatus(): ShowStatus {
    return ShowStatus.valueOf(this.name)
}

data class NextAiring(
    val episode: Int,
    val unixTime: Long,
    val season: Int? = null,
) {
    fun toHostNextAiring(): com.seoulentertainment.app.NextAiring {
        return com.seoulentertainment.app.NextAiring(episode, unixTime, season)
    }
}

fun com.seoulentertainment.app.NextAiring.toLagradostNextAiring(): NextAiring {
    return NextAiring(episode, unixTime, season)
}

data class SeasonData(
    val season: Int,
    val name: String? = null,
    val displaySeason: Int? = null,
) {
    fun toHostSeasonData(): com.seoulentertainment.app.SeasonData {
        return com.seoulentertainment.app.SeasonData(season, name, displaySeason)
    }
}

fun com.seoulentertainment.app.SeasonData.toLagradostSeasonData(): SeasonData {
    return SeasonData(season, name, displaySeason)
}

data class Episode(
    var data: String,
    var name: String? = null,
    var season: Int? = null,
    var episode: Int? = null,
    var posterUrl: String? = null,
    var score: Score? = null,
    var description: String? = null,
    var date: Long? = null,
    var runTime: Int? = null,
) {
    var rating: Int?
        get() = score?.toInt(100)
        set(value) {
            this.score = Score.from(value, 100)
        }

    fun toHostEpisode(): HostEpisode {
        @Suppress("DEPRECATION_ERROR")
        val hostEp = HostEpisode(data)
        hostEp.name = name
        hostEp.season = season
        hostEp.episode = episode
        hostEp.posterUrl = posterUrl
        hostEp.score = score?.toHostScore()
        hostEp.description = description
        hostEp.date = date
        hostEp.runTime = runTime
        return hostEp
    }
}

interface SearchResponse {
    val name: String
    val url: String
    val apiName: String
    var type: TvType?
    var posterUrl: String?
    var posterHeaders: Map<String, String>?
    var id: Int?
    var quality: SearchQuality?
    var score: Score?
}

data class MovieSearchResponse(
    override val name: String,
    override val url: String,
    override val apiName: String,
    override var type: TvType? = null,
    override var posterUrl: String? = null,
    override var posterHeaders: Map<String, String>? = null,
    override var id: Int? = null,
    override var quality: SearchQuality? = null,
    override var score: Score? = null,
    var year: Int? = null
) : SearchResponse

data class TvSeriesSearchResponse(
    override val name: String,
    override val url: String,
    override val apiName: String,
    override var type: TvType? = null,
    override var posterUrl: String? = null,
    override var posterHeaders: Map<String, String>? = null,
    override var id: Int? = null,
    override var quality: SearchQuality? = null,
    override var score: Score? = null,
    var year: Int? = null,
    var episodes: Int? = null
) : SearchResponse

data class AnimeSearchResponse(
    override val name: String,
    override val url: String,
    override val apiName: String,
    override var type: TvType? = null,
    override var posterUrl: String? = null,
    override var posterHeaders: Map<String, String>? = null,
    override var id: Int? = null,
    override var quality: SearchQuality? = null,
    override var score: Score? = null,
    var year: Int? = null,
    var dubStatus: java.util.EnumSet<com.seoulentertainment.app.DubStatus>? = null,
    var episodes: MutableMap<com.seoulentertainment.app.DubStatus, Int> = mutableMapOf(),
    var otherName: String? = null
    ) : SearchResponse

data class TorrentSearchResponse(
    override val name: String,
    override val url: String,
    override val apiName: String,
    override var type: TvType? = null,
    override var posterUrl: String? = null,
    override var posterHeaders: Map<String, String>? = null,
    override var id: Int? = null,
    override var quality: SearchQuality? = null,
    override var score: Score? = null,
    var year: Int? = null
) : SearchResponse

data class LiveSearchResponse(
    override val name: String,
    override val url: String,
    override val apiName: String,
    override var type: TvType? = null,
    override var posterUrl: String? = null,
    override var posterHeaders: Map<String, String>? = null,
    override var id: Int? = null,
    override var quality: SearchQuality? = null,
    override var score: Score? = null,
    var year: Int? = null,
    var lang: String? = null
) : SearchResponse

class SearchResponseWrapper(val original: SearchResponse) : HostSearchResponse {
    override val name: String get() = original.name
    override val url: String get() = original.url
    override val apiName: String get() = original.apiName
    override var type: HostTvType?
        get() = original.type?.toHostTvType()
        set(value) { original.type = value?.toLagradostTvType() }
    override var posterUrl: String?
        get() = original.posterUrl
        set(value) { original.posterUrl = value }
    override var posterHeaders: Map<String, String>?
        get() = original.posterHeaders
        set(value) { original.posterHeaders = value }
    override var id: Int?
        get() = original.id
        set(value) { original.id = value }
    override var quality: HostSearchQuality?
        get() = original.quality?.toHostSearchQuality()
        set(value) { original.quality = value?.toLagradostSearchQuality() }
    override var score: HostScore?
        get() = original.score?.toHostScore()
        set(value) { original.score = value?.toLagradostScore() }
}

interface LoadResponse {
    companion object {
        fun LoadResponse.addImdbId(id: String?) {
            // No-op or map appropriately if needed, but since it's compatibility-only, we can just save it or map to uniqueUrl
            if (id != null) {
                this.syncData["imdb"] = id
            }
        }

        fun LoadResponse.addTMDbId(id: String?) {
            if (id != null) {
                this.syncData["tmdb"] = id
            }
        }

        fun LoadResponse.addTrailer(
            trailerUrl: String?,
            referer: String? = null,
            addRaw: Boolean = false
        ) {
            if (trailerUrl.isNullOrBlank()) return
            this.trailers.add(com.seoulentertainment.app.TrailerData(trailerUrl, referer, addRaw))
        }

        fun LoadResponse.addTrailer(
            trailerUrls: List<String>?,
            referer: String? = null,
            addRaw: Boolean = false
        ) {
            if (trailerUrls == null) return
            this.trailers.addAll(trailerUrls.map { com.seoulentertainment.app.TrailerData(it, referer, addRaw) })
        }

        @JvmName("addActorsString")
        fun LoadResponse.addActors(actors: List<String>?) {
            if (actors == null) return
            val compatActors = actors.map { 
                ActorData(
                    Actor(it, null),
                    null
                )
            }
            this.actors = (this.actors ?: emptyList()) + compatActors
        }

        @JvmName("addActorsPair")
        fun LoadResponse.addActors(actors: List<Pair<com.lagradost.cloudstream3.Actor, com.lagradost.cloudstream3.ActorRole?>>?) {
            if (actors == null) return
            val compatActors = actors.map { (actor, role) ->
                ActorData(
                    actor,
                    role
                )
            }
            this.actors = (this.actors ?: emptyList()) + compatActors
        }

        @JvmName("addActorsList")
        fun LoadResponse.addActors(actors: List<com.lagradost.cloudstream3.Actor>?) {
            if (actors == null) return
            val compatActors = actors.map { 
                ActorData(it, null)
            }
            this.actors = (this.actors ?: emptyList()) + compatActors
        }

        @JvmName("addActorsPairString")
        fun LoadResponse.addActors(actors: List<Pair<com.lagradost.cloudstream3.Actor, String?>>?) {
            if (actors == null) return
            val compatActors = actors.map { (actor, role) ->
                ActorData(actor, null)
            }
            this.actors = (this.actors ?: emptyList()) + compatActors
        }

        fun LoadResponse.addMalId(id: Int?) {
            if (id != null) {
                this.syncData["mal"] = id.toString()
            }
        }

        fun LoadResponse.addAniListId(id: Int?) {
            if (id != null) {
                this.syncData["anilist"] = id.toString()
            }
        }

        fun LoadResponse.addAniListId(id: String?) {
            if (id != null) {
                this.syncData["anilist"] = id
            }
        }

        fun LoadResponse.addImdbUrl(url: String?) {
            val id = com.seoulentertainment.app.imdbUrlToIdNullable(url)
            if (id != null) {
                this.syncData["imdb"] = id
            }
        }

        fun LoadResponse.addSimklId(id: Int?) {
            if (id != null) {
                this.syncData["simkl"] = id.toString()
            }
        }

        fun LoadResponse.addKitsuId(id: Int?) {
            if (id != null) {
                this.syncData["kitsu"] = id.toString()
            }
        }

        fun LoadResponse.addKitsuId(id: String?) {
            if (id != null) {
                this.syncData["kitsu"] = id
            }
        }

        fun LoadResponse.addScore(score: String?, maxValue: Int = 10) {
            this.score = Score.from(score?.toDoubleOrNull(), maxValue)
        }

        fun LoadResponse.addScore(score: Score?) {
            this.score = score
        }
    }

    var name: String
    var url: String
    var apiName: String
    var type: TvType
    var posterUrl: String?
    var year: Int?
    var plot: String?
    var score: Score?
    var tags: List<String>?
    var duration: Int?
    var trailers: MutableList<TrailerData>
    var recommendations: List<SearchResponse>?
    var actors: List<ActorData>?
    var comingSoon: Boolean
    var syncData: MutableMap<String, String>
    var posterHeaders: Map<String, String>?
    var backgroundPosterUrl: String?
    var logoUrl: String?
    var contentRating: String?
    var uniqueUrl: String
}

data class MovieLoadResponse(
    override var name: String,
    override var url: String,
    override var apiName: String,
    override var type: TvType,
    var dataUrl: String,
    override var posterUrl: String? = null,
    override var year: Int? = null,
    override var plot: String? = null,
    override var score: Score? = null,
    override var tags: List<String>? = null,
    override var duration: Int? = null,
    override var trailers: MutableList<TrailerData> = mutableListOf(),
    override var recommendations: List<SearchResponse>? = null,
    override var actors: List<ActorData>? = null,
    override var comingSoon: Boolean = false,
    override var syncData: MutableMap<String, String> = mutableMapOf(),
    override var posterHeaders: Map<String, String>? = null,
    override var backgroundPosterUrl: String? = null,
    override var logoUrl: String? = null,
    override var contentRating: String? = null,
    override var uniqueUrl: String = url
) : LoadResponse

interface EpisodeResponse {
    var showStatus: ShowStatus?
    var nextAiring: NextAiring?
    var seasonNames: List<SeasonData>?
}

data class TvSeriesLoadResponse(
    override var name: String,
    override var url: String,
    override var apiName: String,
    override var type: TvType,
    var episodes: List<Episode>,
    override var posterUrl: String? = null,
    override var year: Int? = null,
    override var plot: String? = null,
    override var showStatus: ShowStatus? = null,
    override var score: Score? = null,
    override var tags: List<String>? = null,
    override var duration: Int? = null,
    override var trailers: MutableList<TrailerData> = mutableListOf(),
    override var recommendations: List<SearchResponse>? = null,
    override var actors: List<ActorData>? = null,
    override var comingSoon: Boolean = false,
    override var syncData: MutableMap<String, String> = mutableMapOf(),
    override var posterHeaders: Map<String, String>? = null,
    override var nextAiring: NextAiring? = null,
    override var seasonNames: List<SeasonData>? = null,
    override var backgroundPosterUrl: String? = null,
    override var logoUrl: String? = null,
    override var contentRating: String? = null,
    override var uniqueUrl: String = url
) : LoadResponse, EpisodeResponse {

    fun getLatestEpisodes(): Map<com.seoulentertainment.app.DubStatus, Int?> {
        val maxSeason = episodes.maxOfOrNull { it.season ?: Int.MIN_VALUE }
            .takeUnless { it == Int.MIN_VALUE }
        val maxEp = episodes.filter { it.season == maxSeason }
            .maxOfOrNull { it.episode ?: Int.MIN_VALUE }
            .takeUnless { it == Int.MIN_VALUE }
        return mapOf(com.seoulentertainment.app.DubStatus.None to maxEp)
    }

    fun getTotalEpisodeIndex(episode: Int, season: Int): Int {
        return episodes.count { (it.season ?: 1) < season } + episode
    }
}

data class AnimeLoadResponse(
    var engName: String? = null,
    var japName: String? = null,
    override var name: String,
    override var url: String,
    override var apiName: String,
    override var type: TvType,
    override var posterUrl: String? = null,
    override var year: Int? = null,
    var episodes: MutableMap<DubStatus, List<Episode>> = mutableMapOf(),
    override var showStatus: ShowStatus? = null,
    override var plot: String? = null,
    override var tags: List<String>? = null,
    var synonyms: List<String>? = null,
    override var score: Score? = null,
    override var duration: Int? = null,
    override var trailers: MutableList<TrailerData> = mutableListOf(),
    override var recommendations: List<SearchResponse>? = null,
    override var actors: List<ActorData>? = null,
    override var comingSoon: Boolean = false,
    override var syncData: MutableMap<String, String> = mutableMapOf(),
    override var posterHeaders: Map<String, String>? = null,
    override var nextAiring: NextAiring? = null,
    override var seasonNames: List<SeasonData>? = null,
    override var backgroundPosterUrl: String? = null,
    override var logoUrl: String? = null,
    override var contentRating: String? = null,
    override var uniqueUrl: String = url
) : LoadResponse, EpisodeResponse {

    fun getLatestEpisodes(): Map<com.seoulentertainment.app.DubStatus, Int?> {
        return episodes.map { (status, episodesList) ->
            val maxSeason = episodesList.maxOfOrNull { it.season ?: Int.MIN_VALUE }
                .takeUnless { it == Int.MIN_VALUE }
            status.toHostDubStatus() to episodesList
                .filter { it.season == maxSeason }
                .maxOfOrNull { it.episode ?: Int.MIN_VALUE }
                .takeUnless { it == Int.MIN_VALUE }
        }.toMap()
    }

    fun getTotalEpisodeIndex(episode: Int, season: Int): Int {
        val allEpisodes = episodes.values.flatten()
        return allEpisodes.count { (it.season ?: 1) < season } + episode
    }
}

data class TorrentLoadResponse(
    override var name: String,
    override var url: String,
    override var apiName: String,
    var magnet: String? = null,
    var torrent: String? = null,
    override var plot: String? = null,
    override var type: TvType = TvType.Torrent,
    override var posterUrl: String? = null,
    override var year: Int? = null,
    override var score: Score? = null,
    override var tags: List<String>? = null,
    override var duration: Int? = null,
    override var trailers: MutableList<TrailerData> = mutableListOf(),
    override var recommendations: List<SearchResponse>? = null,
    override var actors: List<ActorData>? = null,
    override var comingSoon: Boolean = false,
    override var syncData: MutableMap<String, String> = mutableMapOf(),
    override var posterHeaders: Map<String, String>? = null,
    override var backgroundPosterUrl: String? = null,
    override var logoUrl: String? = null,
    override var contentRating: String? = null,
    override var uniqueUrl: String = url
) : LoadResponse

data class LiveStreamLoadResponse(
    override var name: String,
    override var url: String,
    override var apiName: String,
    override var type: TvType,
    var dataUrl: String,
    override var posterUrl: String? = null,
    override var year: Int? = null,
    override var plot: String? = null,
    override var score: Score? = null,
    override var tags: List<String>? = null,
    override var duration: Int? = null,
    override var trailers: MutableList<TrailerData> = mutableListOf(),
    override var recommendations: List<SearchResponse>? = null,
    override var actors: List<ActorData>? = null,
    override var comingSoon: Boolean = false,
    override var syncData: MutableMap<String, String> = mutableMapOf(),
    override var posterHeaders: Map<String, String>? = null,
    override var backgroundPosterUrl: String? = null,
    override var logoUrl: String? = null,
    override var contentRating: String? = null,
    override var uniqueUrl: String = url
) : LoadResponse

class LoadResponseWrapper(val original: LoadResponse) : HostLoadResponse {
    override var name: String
        get() = original.name
        set(value) { original.name = value }
    override var url: String
        get() = original.url
        set(value) { original.url = value }
    override var apiName: String
        get() = original.apiName
        set(value) { original.apiName = value }
    override var type: HostTvType
        get() = original.type.toHostTvType()
        set(value) { original.type = value.toLagradostTvType() }
    override var posterUrl: String?
        get() = original.posterUrl
        set(value) { original.posterUrl = value }
    override var year: Int?
        get() = original.year
        set(value) { original.year = value }
    override var plot: String?
        get() = original.plot
        set(value) { original.plot = value }
    override var score: HostScore?
        get() = original.score?.toHostScore()
        set(value) { original.score = value?.toLagradostScore() }
    override var tags: List<String>?
        get() = original.tags
        set(value) { original.tags = value }
    override var duration: Int?
        get() = original.duration
        set(value) { original.duration = value }
    override var trailers: MutableList<TrailerData>
        get() = original.trailers
        set(value) { original.trailers = value }
    override var recommendations: List<HostSearchResponse>?
        get() = original.recommendations?.map { it.toHostSearchResponse() }
        set(value) { original.recommendations = value?.map { it.toLagradostSearchResponse() } }
    override var actors: List<HostActorData>?
        get() = original.actors.toHostActorDataList()
        set(value) { original.actors = value?.map { it.toLagradostActorData() } }
    override var comingSoon: Boolean
        get() = original.comingSoon
        set(value) { original.comingSoon = value }
    override var syncData: MutableMap<String, String>
        get() = original.syncData
        set(value) { original.syncData = value }
    override var posterHeaders: Map<String, String>?
        get() = original.posterHeaders
        set(value) { original.posterHeaders = value }
    override var backgroundPosterUrl: String?
        get() = original.backgroundPosterUrl
        set(value) { original.backgroundPosterUrl = value }
    override var logoUrl: String?
        get() = original.logoUrl
        set(value) { original.logoUrl = value }
    override var contentRating: String?
        get() = original.contentRating
        set(value) { original.contentRating = value }
    override var uniqueUrl: String
        get() = original.uniqueUrl
        set(value) { original.uniqueUrl = value }
}

data class SubtitleFile(
    var langCompat: String,
    var urlCompat: String,
    var headersCompat: Map<String, String>? = null
) : com.seoulentertainment.app.SubtitleFile(langCompat, urlCompat) {
    override var lang: String
        get() = langCompat
        set(value) { langCompat = value }

    override var url: String
        get() = urlCompat
        set(value) { urlCompat = value }

    override var headers: Map<String, String>?
        get() = headersCompat
        set(value) { headersCompat = value }

    init {
        this.headers = headersCompat
    }

    constructor(
        lang: String,
        url: String,
        headers: Map<String, String>? = null,
        @Suppress("UNUSED_PARAMETER") dummy: Unit? = null
    ) : this(
        langCompat = lang,
        urlCompat = url,
        headersCompat = headers
    )

    fun toHostSubtitleFile(): com.seoulentertainment.app.SubtitleFile {
        return this
    }
}

enum class ActorRole {
    Main,
    Supporting,
    Background;

    fun toHostActorRole(): com.seoulentertainment.app.ActorRole {
        return com.seoulentertainment.app.ActorRole.valueOf(this.name)
    }
}

fun com.seoulentertainment.app.ActorRole.toLagradostActorRole(): ActorRole {
    return ActorRole.valueOf(this.name)
}

data class Actor(
    val name: String,
    val image: String? = null,
) {
    fun toHostActor(): com.seoulentertainment.app.Actor {
        return com.seoulentertainment.app.Actor(name, image)
    }
}

fun com.seoulentertainment.app.Actor.toLagradostActor(): Actor {
    return Actor(name, image)
}

data class ActorData(
    val actor: Actor,
    val role: ActorRole? = null,
    val roleString: String? = null,
    val voiceActor: Actor? = null,
) {
    fun toHostActorData(): HostActorData {
        return HostActorData(
            actor.toHostActor(),
            role?.toHostActorRole(),
            roleString,
            voiceActor?.toHostActor()
        )
    }
}

fun HostActorData.toLagradostActorData(): ActorData {
    return ActorData(
        actor.toLagradostActor(),
        role?.toLagradostActorRole(),
        roleString,
        voiceActor?.toLagradostActor()
    )
}

fun List<*>?.toHostActorDataList(): List<HostActorData>? {
    if (this == null) return null
    return this.map {
        when (it) {
            is HostActorData -> it
            is ActorData -> it.toHostActorData()
            else -> throw IllegalArgumentException("Unknown actor data type: ${it?.javaClass}")
        }
    }
}

fun translateLoadResponse(result: Any): com.seoulentertainment.app.LoadResponse {
    if (result is LoadResponse) {
        return result.toHostLoadResponse()
    }
    return result as com.seoulentertainment.app.LoadResponse
}

fun LoadResponse.toHostLoadResponse(): com.seoulentertainment.app.LoadResponse {
    val result = this
    return when (result) {
        is MovieLoadResponse -> {
            com.seoulentertainment.app.MovieLoadResponse(
                name = result.name,
                url = result.url,
                apiName = result.apiName,
                type = result.type.toHostTvType(),
                dataUrl = result.dataUrl,
                posterUrl = result.posterUrl,
                year = result.year,
                plot = result.plot,
                score = result.score?.toHostScore(),
                tags = result.tags,
                duration = result.duration,
                trailers = result.trailers,
                recommendations = result.recommendations?.map { it.toHostSearchResponse() },
                actors = result.actors.toHostActorDataList(),
                comingSoon = result.comingSoon,
                syncData = result.syncData,
                posterHeaders = result.posterHeaders,
                backgroundPosterUrl = result.backgroundPosterUrl,
                logoUrl = result.logoUrl,
                contentRating = result.contentRating,
                uniqueUrl = result.uniqueUrl
            )
        }
        is TvSeriesLoadResponse -> {
            com.seoulentertainment.app.TvSeriesLoadResponse(
                name = result.name,
                url = result.url,
                apiName = result.apiName,
                type = result.type.toHostTvType(),
                episodes = result.episodes.map { it.toHostEpisode() },
                posterUrl = result.posterUrl,
                year = result.year,
                plot = result.plot,
                showStatus = result.showStatus?.toHostShowStatus(),
                score = result.score?.toHostScore(),
                tags = result.tags,
                duration = result.duration,
                trailers = result.trailers,
                recommendations = result.recommendations?.map { it.toHostSearchResponse() },
                actors = result.actors.toHostActorDataList(),
                comingSoon = result.comingSoon && result.episodes.isEmpty(),
                syncData = result.syncData,
                posterHeaders = result.posterHeaders,
                nextAiring = result.nextAiring?.toHostNextAiring(),
                seasonNames = result.seasonNames?.map { it.toHostSeasonData() },
                backgroundPosterUrl = result.backgroundPosterUrl,
                logoUrl = result.logoUrl,
                contentRating = result.contentRating,
                uniqueUrl = result.uniqueUrl
            )
        }
        is AnimeLoadResponse -> {
            val hostEpisodes = mutableMapOf<com.seoulentertainment.app.DubStatus, List<com.seoulentertainment.app.Episode>>()
            result.episodes.forEach { (status, episodesList) ->
                hostEpisodes[status.toHostDubStatus()] = episodesList.map { it.toHostEpisode() }
            }
            com.seoulentertainment.app.AnimeLoadResponse(
                name = result.name,
                url = result.url,
                apiName = result.apiName,
                type = result.type.toHostTvType(),
                episodes = hostEpisodes,
                posterUrl = result.posterUrl,
                year = result.year,
                plot = result.plot,
                score = result.score?.toHostScore(),
                tags = result.tags,
                duration = result.duration,
                trailers = result.trailers,
                recommendations = result.recommendations?.map { it.toHostSearchResponse() },
                actors = result.actors.toHostActorDataList(),
                comingSoon = result.comingSoon && result.episodes.values.flatten().isEmpty(),
                syncData = result.syncData,
                posterHeaders = result.posterHeaders,
                backgroundPosterUrl = result.backgroundPosterUrl,
                logoUrl = result.logoUrl,
                contentRating = result.contentRating,
                uniqueUrl = result.uniqueUrl
            ).apply {
                showStatus = result.showStatus?.toHostShowStatus()
                nextAiring = result.nextAiring?.toHostNextAiring()
                seasonNames = result.seasonNames?.map { it.toHostSeasonData() }
            }
        }
        is TorrentLoadResponse -> {
            com.seoulentertainment.app.TorrentLoadResponse(
                name = result.name,
                url = result.url,
                apiName = result.apiName,
                magnet = result.magnet,
                torrent = result.torrent,
                plot = result.plot,
                type = result.type.toHostTvType(),
                posterUrl = result.posterUrl,
                year = result.year,
                score = result.score?.toHostScore(),
                tags = result.tags,
                duration = result.duration,
                trailers = result.trailers,
                recommendations = result.recommendations?.map { it.toHostSearchResponse() },
                actors = result.actors.toHostActorDataList(),
                comingSoon = result.comingSoon,
                syncData = result.syncData,
                posterHeaders = result.posterHeaders,
                backgroundPosterUrl = result.backgroundPosterUrl,
                logoUrl = result.logoUrl,
                contentRating = result.contentRating,
                uniqueUrl = result.uniqueUrl
            )
        }
        is LiveStreamLoadResponse -> {
            com.seoulentertainment.app.LiveStreamLoadResponse(
                name = result.name,
                url = result.url,
                apiName = result.apiName,
                type = result.type.toHostTvType(),
                dataUrl = result.dataUrl,
                posterUrl = result.posterUrl,
                year = result.year,
                plot = result.plot,
                score = result.score?.toHostScore(),
                tags = result.tags,
                duration = result.duration,
                trailers = result.trailers,
                recommendations = result.recommendations?.map { it.toHostSearchResponse() },
                actors = result.actors.toHostActorDataList(),
                comingSoon = result.comingSoon,
                syncData = result.syncData,
                posterHeaders = result.posterHeaders,
                backgroundPosterUrl = result.backgroundPosterUrl,
                logoUrl = result.logoUrl,
                contentRating = result.contentRating,
                uniqueUrl = result.uniqueUrl
            )
        }
        else -> throw IllegalArgumentException("Unknown load response type: ${result.javaClass}")
    }
}

fun SearchResponse.toHostSearchResponse(): com.seoulentertainment.app.SearchResponse {
    return when (this) {
        is MovieSearchResponse -> {
            @Suppress("DEPRECATION_ERROR")
            com.seoulentertainment.app.MovieSearchResponse(
                name = this.name,
                url = this.url,
                apiName = this.apiName,
                type = this.type?.toHostTvType(),
                posterUrl = this.posterUrl,
                posterHeaders = this.posterHeaders,
                id = this.id,
                quality = this.quality?.toHostSearchQuality(),
                score = this.score?.toHostScore()
            ).apply {
                year = this@toHostSearchResponse.year
            }
        }
        is TvSeriesSearchResponse -> {
            @Suppress("DEPRECATION_ERROR")
            com.seoulentertainment.app.TvSeriesSearchResponse(
                name = this.name,
                url = this.url,
                apiName = this.apiName,
                type = this.type?.toHostTvType(),
                posterUrl = this.posterUrl,
                posterHeaders = this.posterHeaders,
                id = this.id,
                quality = this.quality?.toHostSearchQuality(),
                score = this.score?.toHostScore()
            ).apply {
                year = this@toHostSearchResponse.year
                episodes = this@toHostSearchResponse.episodes
            }
        }
        is AnimeSearchResponse -> {
            @Suppress("DEPRECATION_ERROR")
            com.seoulentertainment.app.AnimeSearchResponse(
                name = this.name,
                url = this.url,
                apiName = this.apiName,
                type = this.type?.toHostTvType(),
                posterUrl = this.posterUrl,
                posterHeaders = this.posterHeaders,
                id = this.id,
                quality = this.quality?.toHostSearchQuality(),
                score = this.score?.toHostScore()
            ).apply {
                year = this@toHostSearchResponse.year
                dubStatus = this@toHostSearchResponse.dubStatus
                otherName = this@toHostSearchResponse.otherName
                episodes = this@toHostSearchResponse.episodes
            }
        }
        is TorrentSearchResponse -> {
            @Suppress("DEPRECATION_ERROR")
            com.seoulentertainment.app.TorrentSearchResponse(
                name = this.name,
                url = this.url,
                apiName = this.apiName,
                type = this.type?.toHostTvType(),
                posterUrl = this.posterUrl,
                id = this.id,
                quality = this.quality?.toHostSearchQuality(),
                posterHeaders = this.posterHeaders,
                score = this.score?.toHostScore()
            )
        }
        is LiveSearchResponse -> {
            @Suppress("DEPRECATION_ERROR")
            com.seoulentertainment.app.LiveSearchResponse(
                name = this.name,
                url = this.url,
                apiName = this.apiName,
                type = this.type?.toHostTvType(),
                posterUrl = this.posterUrl,
                posterHeaders = this.posterHeaders,
                id = this.id,
                quality = this.quality?.toHostSearchQuality(),
                lang = this.lang,
                score = this.score?.toHostScore()
            )
        }
        else -> this as com.seoulentertainment.app.SearchResponse
    }
}

enum class VPNStatus {
    None,
    MightBeNeeded,
    Torrent;

    fun toHostVPNStatus(): com.seoulentertainment.app.VPNStatus {
        return com.seoulentertainment.app.VPNStatus.valueOf(this.name)
    }
}

fun HostSearchResponse.toLagradostSearchResponse(): SearchResponse {
    return when (this) {
        is com.seoulentertainment.app.MovieSearchResponse -> {
            MovieSearchResponse(
                name = this.name,
                url = this.url,
                apiName = this.apiName,
                type = this.type?.toLagradostTvType(),
                posterUrl = this.posterUrl,
                posterHeaders = this.posterHeaders,
                year = this.year,
                id = this.id,
                quality = this.quality?.toLagradostSearchQuality(),
                score = this.score?.toLagradostScore()
            )
        }
        is com.seoulentertainment.app.TvSeriesSearchResponse -> {
            TvSeriesSearchResponse(
                name = this.name,
                url = this.url,
                apiName = this.apiName,
                type = this.type?.toLagradostTvType(),
                posterUrl = this.posterUrl,
                posterHeaders = this.posterHeaders,
                year = this.year,
                episodes = this.episodes,
                id = this.id,
                quality = this.quality?.toLagradostSearchQuality(),
                score = this.score?.toLagradostScore()
            )
        }
        is com.seoulentertainment.app.AnimeSearchResponse -> {
            AnimeSearchResponse(
                name = this.name,
                url = this.url,
                apiName = this.apiName,
                type = this.type?.toLagradostTvType(),
                posterUrl = this.posterUrl,
                posterHeaders = this.posterHeaders,
                year = this.year,
                dubStatus = this.dubStatus,
                episodes = this.episodes ?: mutableMapOf(),
                otherName = this.otherName,
                id = this.id,
                quality = this.quality?.toLagradostSearchQuality(),
                score = this.score?.toLagradostScore()
            )
        }
        is com.seoulentertainment.app.TorrentSearchResponse -> {
            TorrentSearchResponse(
                name = this.name,
                url = this.url,
                apiName = this.apiName,
                type = this.type?.toLagradostTvType(),
                posterUrl = this.posterUrl,
                posterHeaders = this.posterHeaders,
                id = this.id,
                quality = this.quality?.toLagradostSearchQuality(),
                score = this.score?.toLagradostScore()
            )
        }
        is com.seoulentertainment.app.LiveSearchResponse -> {
            LiveSearchResponse(
                name = this.name,
                url = this.url,
                apiName = this.apiName,
                type = this.type?.toLagradostTvType(),
                posterUrl = this.posterUrl,
                id = this.id,
                quality = this.quality?.toLagradostSearchQuality(),
                score = this.score?.toLagradostScore(),
                lang = this.lang
            )
        }
        else -> throw IllegalArgumentException("Unknown search response type: ${this.javaClass}")
    }
}

fun AnimeSearchResponse.addDubStatus(status: DubStatus, episodesCount: Int? = null) {
    if (episodesCount != null && episodesCount > 0) {
        this.episodes[status.toHostDubStatus()] = episodesCount
    }
}

fun AnimeSearchResponse.addDubStatus(isDub: Boolean, episodesCount: Int? = null) {
    val status = if (isDub) DubStatus.Dubbed else DubStatus.Subbed
    addDubStatus(status, episodesCount)
}

fun SearchResponse.addDubStatus(status: DubStatus, episodesCount: Int? = null) {
    if (this is AnimeSearchResponse) {
        this.addDubStatus(status, episodesCount)
    }
}

fun SearchResponse.addDubStatus(isDub: Boolean, episodesCount: Int? = null) {
    if (this is AnimeSearchResponse) {
        this.addDubStatus(isDub, episodesCount)
    }
}

fun AnimeSearchResponse.addDubStatus(
    dubExist: Boolean,
    subExist: Boolean,
    dubEpisodes: Int? = null,
    subEpisodes: Int? = null
) {
    if (dubExist) {
        addDubStatus(DubStatus.Dubbed, dubEpisodes)
    }
    if (subExist) {
        addDubStatus(DubStatus.Subbed, subEpisodes)
    }
}

fun SearchResponse.addDubStatus(
    dubExist: Boolean,
    subExist: Boolean,
    dubEpisodes: Int? = null,
    subEpisodes: Int? = null
) {
    if (this is AnimeSearchResponse) {
        this.addDubStatus(dubExist, subExist, dubEpisodes, subEpisodes)
    }
}

fun LoadResponse.addImdbUrl(url: String?) {
    val id = com.seoulentertainment.app.imdbUrlToIdNullable(url)
    if (id != null) {
        this.syncData["imdb"] = id
    }
}

@JvmName("addActorsListPkg")
fun LoadResponse.addActors(actors: List<com.lagradost.cloudstream3.Actor>?) {
    with(LoadResponse.Companion) {
        this@addActors.addActors(actors)
    }
}

@JvmName("addActorsPairStringPkg")
fun LoadResponse.addActors(actors: List<Pair<com.lagradost.cloudstream3.Actor, String?>>?) {
    with(LoadResponse.Companion) {
        this@addActors.addActors(actors)
    }
}

@JvmName("addActorsStringPkg")
fun LoadResponse.addActors(actors: List<String>?) {
    with(LoadResponse.Companion) {
        this@addActors.addActors(actors)
    }
}

fun LoadResponse.addTrailer(trailer: String?) {
    with(LoadResponse.Companion) {
        this@addTrailer.addTrailer(trailer)
    }
}

fun LoadResponse.addSimklId(id: Int?) {
    with(LoadResponse.Companion) {
        this@addSimklId.addSimklId(id)
    }
}

data class AudioFile(
    var url: String,
    var headers: Map<String, String>? = null
) {
    fun toHostAudioFile(): com.seoulentertainment.app.AudioFile {
        val constructor = com.seoulentertainment.app.AudioFile::class.java.getDeclaredConstructor(String::class.java, Map::class.java)
        constructor.isAccessible = true
        return constructor.newInstance(this.url, this.headers)
    }
}

fun com.seoulentertainment.app.AudioFile.toLagradostAudioFile(): AudioFile {
    return AudioFile(this.url, this.headers)
}

suspend fun newAudioFile(
    url: String,
    initializer: suspend AudioFile.() -> Unit = { }
): AudioFile {
    val builder = AudioFile(url)
    builder.initializer()
    return builder
}

fun getQualityFromString(qualityName: String?): SearchQuality? {
    val value = com.seoulentertainment.app.utils.getQualityFromName(qualityName)
    return SearchQuality.values().firstOrNull { it.value == value }
}

fun imdbUrlToIdNullable(url: String?): String? {
    return com.seoulentertainment.app.imdbUrlToIdNullable(url)
}

fun LoadResponse.addScore(score: String?, maxValue: Int = 10) {
    this.score = Score.from(score?.toDoubleOrNull(), maxValue)
}

fun LoadResponse.addScore(score: Score?) {
    this.score = score
}

fun getDurationFromString(input: String?): Int? {
    return com.seoulentertainment.app.getDurationFromString(input)
}
