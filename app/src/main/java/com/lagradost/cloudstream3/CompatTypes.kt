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

    fun toHostTvType(): HostTvType? {
        return try {
            HostTvType.valueOf(this.name)
        } catch (e: Exception) {
            null
        }
    }
}

fun HostTvType.toLagradostTvType(): TvType? {
    return try {
        TvType.valueOf(this.name)
    } catch (e: Exception) {
        null
    }
}

enum class SearchQuality(val value: Int) {
    Reserved(-1),
    Cam(0),
    CamRip(1),
    HdCam(2),
    DVD(3),
    SD(4),
    HQ(5),
    HD(6),
    FullHD(7),
    WebRip(8),
    BlueRay(9),
    FourK(10);

    fun toHostSearchQuality(): HostSearchQuality? {
        return try {
            HostSearchQuality.valueOf(this.name)
        } catch (e: Exception) {
            when (this) {
                FullHD -> HostSearchQuality.HD
                else -> HostSearchQuality.HD
            }
        }
    }
}

fun HostSearchQuality.toLagradostSearchQuality(): SearchQuality? {
    return try {
        SearchQuality.valueOf(this.name)
    } catch (e: Exception) {
        when (this) {
            HostSearchQuality.HDR -> SearchQuality.HD
            HostSearchQuality.UHD -> SearchQuality.FourK
            HostSearchQuality.SDR -> SearchQuality.HD
            else -> SearchQuality.HD
        }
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

interface SearchResponse : HostSearchResponse {
    override val name: String
    override val url: String
    override val apiName: String
    override var type: HostTvType?
    override var posterUrl: String?
    override var posterHeaders: Map<String, String>?
    override var id: Int?
    override var quality: HostSearchQuality?
    override var score: HostScore?

    fun getType(): TvType?
    fun setType(newType: TvType?)
    fun getQuality(): SearchQuality?
    fun setQuality(newQuality: SearchQuality?)
    fun getScore(): Score?
    fun setScore(newScore: Score?)
}

data class MovieSearchResponse(
    override val name: String,
    override val url: String,
    override val apiName: String,
    override var type: HostTvType? = null,
    override var posterUrl: String? = null,
    override var posterHeaders: Map<String, String>? = null,
    override var id: Int? = null,
    override var quality: HostSearchQuality? = null,
    override var score: HostScore? = null,
    var year: Int? = null
) : SearchResponse {
    override fun getType(): TvType? = type?.toLagradostTvType()
    override fun setType(newType: TvType?) { type = newType?.toHostTvType() }
    override fun getQuality(): SearchQuality? = quality?.toLagradostSearchQuality()
    override fun setQuality(newQuality: SearchQuality?) { quality = newQuality?.toHostSearchQuality() }
    override fun getScore(): Score? = score?.toLagradostScore()
    override fun setScore(newScore: Score?) { score = newScore?.toHostScore() }
}

data class TvSeriesSearchResponse(
    override val name: String,
    override val url: String,
    override val apiName: String,
    override var type: HostTvType? = null,
    override var posterUrl: String? = null,
    override var posterHeaders: Map<String, String>? = null,
    override var id: Int? = null,
    override var quality: HostSearchQuality? = null,
    override var score: HostScore? = null,
    var year: Int? = null,
    var episodes: Int? = null
) : SearchResponse {
    override fun getType(): TvType? = type?.toLagradostTvType()
    override fun setType(newType: TvType?) { type = newType?.toHostTvType() }
    override fun getQuality(): SearchQuality? = quality?.toLagradostSearchQuality()
    override fun setQuality(newQuality: SearchQuality?) { quality = newQuality?.toHostSearchQuality() }
    override fun getScore(): Score? = score?.toLagradostScore()
    override fun setScore(newScore: Score?) { score = newScore?.toHostScore() }
}

data class AnimeSearchResponse(
    override val name: String,
    override val url: String,
    override val apiName: String,
    override var type: HostTvType? = null,
    override var posterUrl: String? = null,
    override var posterHeaders: Map<String, String>? = null,
    override var id: Int? = null,
    override var quality: HostSearchQuality? = null,
    override var score: HostScore? = null,
    var year: Int? = null
) : SearchResponse {
    override fun getType(): TvType? = type?.toLagradostTvType()
    override fun setType(newType: TvType?) { type = newType?.toHostTvType() }
    override fun getQuality(): SearchQuality? = quality?.toLagradostSearchQuality()
    override fun setQuality(newQuality: SearchQuality?) { quality = newQuality?.toHostSearchQuality() }
    override fun getScore(): Score? = score?.toLagradostScore()
    override fun setScore(newScore: Score?) { score = newScore?.toHostScore() }
}

data class TorrentSearchResponse(
    override val name: String,
    override val url: String,
    override val apiName: String,
    override var type: HostTvType? = null,
    override var posterUrl: String? = null,
    override var posterHeaders: Map<String, String>? = null,
    override var id: Int? = null,
    override var quality: HostSearchQuality? = null,
    override var score: HostScore? = null,
    var year: Int? = null
) : SearchResponse {
    override fun getType(): TvType? = type?.toLagradostTvType()
    override fun setType(newType: TvType?) { type = newType?.toHostTvType() }
    override fun getQuality(): SearchQuality? = quality?.toLagradostSearchQuality()
    override fun setQuality(newQuality: SearchQuality?) { quality = newQuality?.toHostSearchQuality() }
    override fun getScore(): Score? = score?.toLagradostScore()
    override fun setScore(newScore: Score?) { score = newScore?.toHostScore() }
}

data class LiveSearchResponse(
    override val name: String,
    override val url: String,
    override val apiName: String,
    override var type: HostTvType? = null,
    override var posterUrl: String? = null,
    override var posterHeaders: Map<String, String>? = null,
    override var id: Int? = null,
    override var quality: HostSearchQuality? = null,
    override var score: HostScore? = null,
    var year: Int? = null
) : SearchResponse {
    override fun getType(): TvType? = type?.toLagradostTvType()
    override fun setType(newType: TvType?) { type = newType?.toHostTvType() }
    override fun getQuality(): SearchQuality? = quality?.toLagradostSearchQuality()
    override fun setQuality(newQuality: SearchQuality?) { quality = newQuality?.toHostSearchQuality() }
    override fun getScore(): Score? = score?.toLagradostScore()
    override fun setScore(newScore: Score?) { score = newScore?.toHostScore() }
}

class SearchResponseWrapper(val original: SearchResponse) : HostSearchResponse {
    override val name: String get() = original.name
    override val url: String get() = original.url
    override val apiName: String get() = original.apiName
    override var type: HostTvType?
        get() = original.type
        set(value) { original.type = value }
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
        get() = original.quality
        set(value) { original.quality = value }
    override var score: HostScore?
        get() = original.score
        set(value) { original.score = value }
}

interface LoadResponse : HostLoadResponse {
    companion object {
        fun LoadResponse.addImdbId(id: String?) {
            com.seoulentertainment.app.LoadResponse.Companion.run {
                this@addImdbId.addImdbId(id)
            }
        }

        fun LoadResponse.addTMDbId(id: String?) {
            com.seoulentertainment.app.LoadResponse.Companion.run {
                this@addTMDbId.addTMDbId(id)
            }
        }
    }

    override var name: String
    override var url: String
    override var apiName: String
    override var type: HostTvType
    override var posterUrl: String?
    override var year: Int?
    override var plot: String?
    override var score: HostScore?
    override var tags: List<String>?
    override var duration: Int?
    override var trailers: MutableList<TrailerData>
    override var recommendations: List<HostSearchResponse>?
    override var actors: List<HostActorData>?
    override var comingSoon: Boolean
    override var syncData: MutableMap<String, String>
    override var posterHeaders: Map<String, String>?
    override var backgroundPosterUrl: String?
    override var logoUrl: String?
    override var contentRating: String?
    override var uniqueUrl: String

    fun getType(): TvType
    fun setType(newType: TvType)
    fun getScore(): Score?
    fun setScore(newScore: Score?)
}

data class MovieLoadResponse(
    override var name: String,
    override var url: String,
    override var apiName: String,
    override var type: HostTvType,
    var dataUrl: String,
    override var posterUrl: String? = null,
    override var year: Int? = null,
    override var plot: String? = null,
    override var score: HostScore? = null,
    override var tags: List<String>? = null,
    override var duration: Int? = null,
    override var trailers: MutableList<TrailerData> = mutableListOf(),
    override var recommendations: List<HostSearchResponse>? = null,
    override var actors: List<HostActorData>? = null,
    override var comingSoon: Boolean = false,
    override var syncData: MutableMap<String, String> = mutableMapOf(),
    override var posterHeaders: Map<String, String>? = null,
    override var backgroundPosterUrl: String? = null,
    override var logoUrl: String? = null,
    override var contentRating: String? = null,
    override var uniqueUrl: String = url
) : LoadResponse {
    override fun getType(): TvType = type.toLagradostTvType() ?: TvType.Movie
    override fun setType(newType: TvType) { type = newType.toHostTvType() ?: HostTvType.Movie }
    override fun getScore(): Score? = score?.toLagradostScore()
    override fun setScore(newScore: Score?) { score = newScore?.toHostScore() }
}

interface EpisodeResponse : HostEpisodeResponse {
    override var showStatus: com.seoulentertainment.app.ShowStatus?
    override var nextAiring: com.seoulentertainment.app.NextAiring?
    override var seasonNames: List<com.seoulentertainment.app.SeasonData>?
}

data class TvSeriesLoadResponse(
    override var name: String,
    override var url: String,
    override var apiName: String,
    override var type: HostTvType,
    val episodes: List<Episode>,
    override var posterUrl: String? = null,
    override var year: Int? = null,
    override var plot: String? = null,
    var showStatusCompat: ShowStatus? = null,
    override var score: HostScore? = null,
    override var tags: List<String>? = null,
    override var duration: Int? = null,
    override var trailers: MutableList<TrailerData> = mutableListOf(),
    override var recommendations: List<HostSearchResponse>? = null,
    override var actors: List<HostActorData>? = null,
    override var comingSoon: Boolean = false,
    override var syncData: MutableMap<String, String> = mutableMapOf(),
    override var posterHeaders: Map<String, String>? = null,
    var nextAiringCompat: NextAiring? = null,
    var seasonNamesCompat: List<SeasonData>? = null,
    override var backgroundPosterUrl: String? = null,
    override var logoUrl: String? = null,
    override var contentRating: String? = null,
    override var uniqueUrl: String = url
) : LoadResponse, EpisodeResponse {
    override var showStatus: com.seoulentertainment.app.ShowStatus?
        get() = showStatusCompat?.toHostShowStatus()
        set(value) { showStatusCompat = value?.toLagradostShowStatus() }

    override var nextAiring: com.seoulentertainment.app.NextAiring?
        get() = nextAiringCompat?.toHostNextAiring()
        set(value) { nextAiringCompat = value?.toLagradostNextAiring() }

    override var seasonNames: List<com.seoulentertainment.app.SeasonData>?
        get() = seasonNamesCompat?.map { it.toHostSeasonData() }
        set(value) { seasonNamesCompat = value?.map { it.toLagradostSeasonData() } }

    override fun getType(): TvType = type.toLagradostTvType() ?: TvType.TvSeries
    override fun setType(newType: TvType) { type = newType.toHostTvType() ?: HostTvType.TvSeries }
    override fun getScore(): Score? = score?.toLagradostScore()
    override fun setScore(newScore: Score?) { score = newScore?.toHostScore() }

    fun getShowStatus(): ShowStatus? = showStatusCompat
    fun setShowStatus(value: ShowStatus?) { showStatusCompat = value }
    fun getNextAiring(): NextAiring? = nextAiringCompat
    fun setNextAiring(value: NextAiring?) { nextAiringCompat = value }

    override fun getLatestEpisodes(): Map<com.seoulentertainment.app.DubStatus, Int?> {
        val maxSeason = episodes.maxOfOrNull { it.season ?: Int.MIN_VALUE }
            .takeUnless { it == Int.MIN_VALUE }
        val maxEp = episodes.filter { it.season == maxSeason }
            .maxOfOrNull { it.episode ?: Int.MIN_VALUE }
            .takeUnless { it == Int.MIN_VALUE }
        return mapOf(com.seoulentertainment.app.DubStatus.None to maxEp)
    }

    override fun getTotalEpisodeIndex(episode: Int, season: Int): Int {
        return episodes.count { (it.season ?: 1) < season } + episode
    }
}

data class AnimeLoadResponse(
    var engName: String? = null,
    var japName: String? = null,
    override var name: String,
    override var url: String,
    override var apiName: String,
    override var type: HostTvType,
    override var posterUrl: String? = null,
    override var year: Int? = null,
    val episodes: MutableMap<DubStatus, List<Episode>> = mutableMapOf(),
    var showStatusCompat: ShowStatus? = null,
    override var plot: String? = null,
    override var tags: List<String>? = null,
    var synonyms: List<String>? = null,
    override var score: HostScore? = null,
    override var duration: Int? = null,
    override var trailers: MutableList<TrailerData> = mutableListOf(),
    override var recommendations: List<HostSearchResponse>? = null,
    override var actors: List<HostActorData>? = null,
    override var comingSoon: Boolean = false,
    override var syncData: MutableMap<String, String> = mutableMapOf(),
    override var posterHeaders: Map<String, String>? = null,
    var nextAiringCompat: NextAiring? = null,
    var seasonNamesCompat: List<SeasonData>? = null,
    override var backgroundPosterUrl: String? = null,
    override var logoUrl: String? = null,
    override var contentRating: String? = null,
    override var uniqueUrl: String = url
) : LoadResponse, EpisodeResponse {
    override var showStatus: com.seoulentertainment.app.ShowStatus?
        get() = showStatusCompat?.toHostShowStatus()
        set(value) { showStatusCompat = value?.toLagradostShowStatus() }

    override var nextAiring: com.seoulentertainment.app.NextAiring?
        get() = nextAiringCompat?.toHostNextAiring()
        set(value) { nextAiringCompat = value?.toLagradostNextAiring() }

    override var seasonNames: List<com.seoulentertainment.app.SeasonData>?
        get() = seasonNamesCompat?.map { it.toHostSeasonData() }
        set(value) { seasonNamesCompat = value?.map { it.toLagradostSeasonData() } }

    override fun getType(): TvType = type.toLagradostTvType() ?: TvType.Anime
    override fun setType(newType: TvType) { type = newType.toHostTvType() ?: HostTvType.Anime }
    override fun getScore(): Score? = score?.toLagradostScore()
    override fun setScore(newScore: Score?) { score = newScore?.toHostScore() }

    fun getShowStatus(): ShowStatus? = showStatusCompat
    fun setShowStatus(value: ShowStatus?) { showStatusCompat = value }
    fun getNextAiring(): NextAiring? = nextAiringCompat
    fun setNextAiring(value: NextAiring?) { nextAiringCompat = value }

    override fun getLatestEpisodes(): Map<com.seoulentertainment.app.DubStatus, Int?> {
        return episodes.map { (status, episodesList) ->
            val maxSeason = episodesList.maxOfOrNull { it.season ?: Int.MIN_VALUE }
                .takeUnless { it == Int.MIN_VALUE }
            status.toHostDubStatus() to episodesList
                .filter { it.season == maxSeason }
                .maxOfOrNull { it.episode ?: Int.MIN_VALUE }
                .takeUnless { it == Int.MIN_VALUE }
        }.toMap()
    }

    override fun getTotalEpisodeIndex(episode: Int, season: Int): Int {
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
    override var type: HostTvType = HostTvType.Torrent,
    override var posterUrl: String? = null,
    override var year: Int? = null,
    override var score: HostScore? = null,
    override var tags: List<String>? = null,
    override var duration: Int? = null,
    override var trailers: MutableList<TrailerData> = mutableListOf(),
    override var recommendations: List<HostSearchResponse>? = null,
    override var actors: List<HostActorData>? = null,
    override var comingSoon: Boolean = false,
    override var syncData: MutableMap<String, String> = mutableMapOf(),
    override var posterHeaders: Map<String, String>? = null,
    override var backgroundPosterUrl: String? = null,
    override var logoUrl: String? = null,
    override var contentRating: String? = null,
    override var uniqueUrl: String = url
) : LoadResponse {
    override fun getType(): TvType = type.toLagradostTvType() ?: TvType.Torrent
    override fun setType(newType: TvType) { type = newType.toHostTvType() ?: HostTvType.Torrent }
    override fun getScore(): Score? = score?.toLagradostScore()
    override fun setScore(newScore: Score?) { score = newScore?.toHostScore() }
}

data class LiveStreamLoadResponse(
    override var name: String,
    override var url: String,
    override var apiName: String,
    override var type: HostTvType,
    var dataUrl: String,
    override var posterUrl: String? = null,
    override var year: Int? = null,
    override var plot: String? = null,
    override var score: HostScore? = null,
    override var tags: List<String>? = null,
    override var duration: Int? = null,
    override var trailers: MutableList<TrailerData> = mutableListOf(),
    override var recommendations: List<HostSearchResponse>? = null,
    override var actors: List<HostActorData>? = null,
    override var comingSoon: Boolean = false,
    override var syncData: MutableMap<String, String> = mutableMapOf(),
    override var posterHeaders: Map<String, String>? = null,
    override var backgroundPosterUrl: String? = null,
    override var logoUrl: String? = null,
    override var contentRating: String? = null,
    override var uniqueUrl: String = url
) : LoadResponse {
    override fun getType(): TvType = type.toLagradostTvType() ?: TvType.Live
    override fun setType(newType: TvType) { type = newType.toHostTvType() ?: HostTvType.Live }
    override fun getScore(): Score? = score?.toLagradostScore()
    override fun setScore(newScore: Score?) { score = newScore?.toHostScore() }
}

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
        get() = original.type
        set(value) { original.type = value }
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
        get() = original.score
        set(value) { original.score = value }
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
        get() = original.recommendations
        set(value) { original.recommendations = value }
    override var actors: List<HostActorData>?
        get() = original.actors
        set(value) { original.actors = value }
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

fun translateLoadResponse(result: HostLoadResponse): HostLoadResponse {
    if (result is LoadResponse) {
        return when (result) {
            is MovieLoadResponse -> {
                com.seoulentertainment.app.MovieLoadResponse(
                    name = result.name,
                    url = result.url,
                    apiName = result.apiName,
                    type = result.type,
                    dataUrl = result.dataUrl,
                    posterUrl = result.posterUrl,
                    year = result.year,
                    plot = result.plot,
                    score = result.score,
                    tags = result.tags,
                    duration = result.duration,
                    trailers = result.trailers,
                    recommendations = result.recommendations,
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
                    type = result.type,
                    episodes = result.episodes.map { it.toHostEpisode() },
                    posterUrl = result.posterUrl,
                    year = result.year,
                    plot = result.plot,
                    showStatus = result.showStatus,
                    score = result.score,
                    tags = result.tags,
                    duration = result.duration,
                    trailers = result.trailers,
                    recommendations = result.recommendations,
                    actors = result.actors.toHostActorDataList(),
                    comingSoon = result.comingSoon,
                    syncData = result.syncData,
                    posterHeaders = result.posterHeaders,
                    nextAiring = result.nextAiring,
                    seasonNames = result.seasonNames,
                    backgroundPosterUrl = result.backgroundPosterUrl,
                    logoUrl = result.logoUrl,
                    contentRating = result.contentRating,
                    uniqueUrl = result.uniqueUrl
                )
            }
            is AnimeLoadResponse -> {
                val hostEpisodes = result.episodes.map { (key, value) ->
                    key.toHostDubStatus() to value.map { it.toHostEpisode() }
                }.toMap().toMutableMap()

                com.seoulentertainment.app.AnimeLoadResponse(
                    name = result.name,
                    url = result.url,
                    apiName = result.apiName,
                    type = result.type,
                    episodes = hostEpisodes,
                    posterUrl = result.posterUrl,
                    year = result.year,
                    plot = result.plot,
                    score = result.score,
                    tags = result.tags,
                    duration = result.duration,
                    trailers = result.trailers,
                    recommendations = result.recommendations,
                    actors = result.actors.toHostActorDataList(),
                    comingSoon = result.comingSoon,
                    syncData = result.syncData,
                    posterHeaders = result.posterHeaders,
                    backgroundPosterUrl = result.backgroundPosterUrl,
                    logoUrl = result.logoUrl,
                    contentRating = result.contentRating,
                    uniqueUrl = result.uniqueUrl
                ).apply {
                    showStatus = result.showStatus
                    nextAiring = result.nextAiring
                    seasonNames = result.seasonNames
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
                    type = result.type,
                    posterUrl = result.posterUrl,
                    year = result.year,
                    score = result.score,
                    tags = result.tags,
                    duration = result.duration,
                    trailers = result.trailers,
                    recommendations = result.recommendations,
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
                    type = result.type,
                    dataUrl = result.dataUrl,
                    posterUrl = result.posterUrl,
                    year = result.year,
                    plot = result.plot,
                    score = result.score,
                    tags = result.tags,
                    duration = result.duration,
                    trailers = result.trailers,
                    recommendations = result.recommendations,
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
            else -> result
        }
    }
    return result
}

enum class VPNStatus {
    None,
    MightBeNeeded,
    Torrent;

    fun toHostVPNStatus(): com.seoulentertainment.app.VPNStatus {
        return com.seoulentertainment.app.VPNStatus.valueOf(this.name)
    }
}

