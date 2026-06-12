@file:OptIn(ExperimentalUuidApi::class)

package com.seoulentertainment.app.utils

import com.fasterxml.jackson.annotation.JsonIgnore
import com.seoulentertainment.app.AudioFile
import com.seoulentertainment.app.IDownloadableMinimum
import com.seoulentertainment.app.Prerelease
import com.seoulentertainment.app.SubtitleFile
import com.seoulentertainment.app.USER_AGENT
import com.seoulentertainment.app.app
import com.seoulentertainment.app.extractors.Acefile
import com.seoulentertainment.app.extractors.Ahvsh
import com.seoulentertainment.app.extractors.Aico
import com.seoulentertainment.app.extractors.Asnwish
import com.seoulentertainment.app.extractors.Auvexiug
import com.seoulentertainment.app.extractors.Awish
import com.seoulentertainment.app.extractors.BgwpCC
import com.seoulentertainment.app.extractors.BigwarpArt
import com.seoulentertainment.app.extractors.BigwarpIO
import com.seoulentertainment.app.extractors.Blogger
import com.seoulentertainment.app.extractors.ByseSX
import com.seoulentertainment.app.extractors.Bysezejataos
import com.seoulentertainment.app.extractors.ByseBuho
import com.seoulentertainment.app.extractors.ByseVepoin
import com.seoulentertainment.app.extractors.ByseQekaho
import com.seoulentertainment.app.extractors.Cavanhabg
import com.seoulentertainment.app.extractors.Cda
import com.seoulentertainment.app.extractors.Cdnplayer
import com.seoulentertainment.app.extractors.CdnwishCom
import com.seoulentertainment.app.extractors.CloudMailRu
import com.seoulentertainment.app.extractors.ContentX
import com.seoulentertainment.app.extractors.CsstOnline
import com.seoulentertainment.app.extractors.D0000d
import com.seoulentertainment.app.extractors.D000dCom
import com.seoulentertainment.app.extractors.DBfilm
import com.seoulentertainment.app.extractors.Dailymotion
import com.seoulentertainment.app.extractors.DatabaseGdrive
import com.seoulentertainment.app.extractors.DatabaseGdrive2
import com.seoulentertainment.app.extractors.DesuArcg
import com.seoulentertainment.app.extractors.DesuDrive
import com.seoulentertainment.app.extractors.DesuOdchan
import com.seoulentertainment.app.extractors.DesuOdvip
import com.seoulentertainment.app.extractors.Dhcplay
import com.seoulentertainment.app.extractors.Dhtpre
import com.seoulentertainment.app.extractors.Dokicloud
import com.seoulentertainment.app.extractors.DoodCxExtractor
import com.seoulentertainment.app.extractors.DoodLaExtractor
import com.seoulentertainment.app.extractors.DoodPmExtractor
import com.seoulentertainment.app.extractors.DoodShExtractor
import com.seoulentertainment.app.extractors.DoodSoExtractor
import com.seoulentertainment.app.extractors.DoodToExtractor
import com.seoulentertainment.app.extractors.DoodWatchExtractor
import com.seoulentertainment.app.extractors.DoodWfExtractor
import com.seoulentertainment.app.extractors.DoodWsExtractor
import com.seoulentertainment.app.extractors.DoodYtExtractor
import com.seoulentertainment.app.extractors.Doodspro
import com.seoulentertainment.app.extractors.Dsvplay
import com.seoulentertainment.app.extractors.Doodporn
import com.seoulentertainment.app.extractors.DoodstreamCom
import com.seoulentertainment.app.extractors.Dooood
import com.seoulentertainment.app.extractors.Ds2play
import com.seoulentertainment.app.extractors.Ds2video
import com.seoulentertainment.app.extractors.DsstOnline
import com.seoulentertainment.app.extractors.Dumbalag
import com.seoulentertainment.app.extractors.Dwish
import com.seoulentertainment.app.extractors.Embedgram
import com.seoulentertainment.app.extractors.EmturbovidExtractor
import com.seoulentertainment.app.extractors.Evoload
import com.seoulentertainment.app.extractors.Evoload1
import com.seoulentertainment.app.extractors.Ewish
import com.seoulentertainment.app.extractors.FEmbed
import com.seoulentertainment.app.extractors.FEnet
import com.seoulentertainment.app.extractors.Fastream
import com.seoulentertainment.app.extractors.FeHD
import com.seoulentertainment.app.extractors.Fembed9hd
import com.seoulentertainment.app.extractors.FileMoon
import com.seoulentertainment.app.extractors.FileMoonIn
import com.seoulentertainment.app.extractors.FileMoonSx
import com.seoulentertainment.app.extractors.FilemoonV2
import com.seoulentertainment.app.extractors.Filesim
import com.seoulentertainment.app.extractors.Multimoviesshg
import com.seoulentertainment.app.extractors.FlaswishCom
import com.seoulentertainment.app.extractors.FourCX
import com.seoulentertainment.app.extractors.FourPichive
import com.seoulentertainment.app.extractors.FourPlayRu
import com.seoulentertainment.app.extractors.Fplayer
import com.seoulentertainment.app.extractors.FsstOnline
import com.seoulentertainment.app.extractors.GDMirrorbot
import com.seoulentertainment.app.extractors.GUpload
import com.seoulentertainment.app.extractors.GamoVideo
import com.seoulentertainment.app.extractors.Gdriveplayer
import com.seoulentertainment.app.extractors.Gdriveplayerapi
import com.seoulentertainment.app.extractors.Gdriveplayerapp
import com.seoulentertainment.app.extractors.Gdriveplayerbiz
import com.seoulentertainment.app.extractors.Gdriveplayerco
import com.seoulentertainment.app.extractors.Gdriveplayerfun
import com.seoulentertainment.app.extractors.Gdriveplayerio
import com.seoulentertainment.app.extractors.Gdriveplayerme
import com.seoulentertainment.app.extractors.Gdriveplayerorg
import com.seoulentertainment.app.extractors.Gdriveplayerus
import com.seoulentertainment.app.extractors.Geodailymotion
import com.seoulentertainment.app.extractors.Gofile
import com.seoulentertainment.app.extractors.GoodstreamExtractor
import com.seoulentertainment.app.extractors.Guccihide
import com.seoulentertainment.app.extractors.Guxhag
import com.seoulentertainment.app.extractors.HDMomPlayer
import com.seoulentertainment.app.extractors.HDPlayerSystem
import com.seoulentertainment.app.extractors.HDStreamAble
import com.seoulentertainment.app.extractors.Habetar
import com.seoulentertainment.app.extractors.Haxloppd
import com.seoulentertainment.app.extractors.Hgcloudto
import com.seoulentertainment.app.extractors.HglinkTo
import com.seoulentertainment.app.extractors.HgplayCDN
import com.seoulentertainment.app.extractors.Hotlinger
import com.seoulentertainment.app.extractors.HubCloud
import com.seoulentertainment.app.extractors.Hxfile
import com.seoulentertainment.app.extractors.HlsWish
import com.seoulentertainment.app.extractors.InternetArchive
import com.seoulentertainment.app.extractors.JWPlayer
import com.seoulentertainment.app.extractors.Jeniusplay
import com.seoulentertainment.app.extractors.Jodwish
import com.seoulentertainment.app.extractors.Keephealth
import com.seoulentertainment.app.extractors.KotakAnimeid
import com.seoulentertainment.app.extractors.Kotakajair
import com.seoulentertainment.app.extractors.Krakenfiles
import com.seoulentertainment.app.extractors.Kswplayer
import com.seoulentertainment.app.extractors.LayarKaca
import com.seoulentertainment.app.extractors.Linkbox
import com.seoulentertainment.app.extractors.LuluStream
import com.seoulentertainment.app.extractors.Lulustream1
import com.seoulentertainment.app.extractors.Lulustream2
import com.seoulentertainment.app.extractors.Luluvdoo
import com.seoulentertainment.app.extractors.Luxubu
import com.seoulentertainment.app.extractors.Lvturbo
import com.seoulentertainment.app.extractors.MailRu
import com.seoulentertainment.app.extractors.Maxstream
import com.seoulentertainment.app.extractors.Mediafire
import com.seoulentertainment.app.extractors.Megacloud
import com.seoulentertainment.app.extractors.Meownime
import com.seoulentertainment.app.extractors.MetaGnathTuggers
import com.seoulentertainment.app.extractors.MixDrop
import com.seoulentertainment.app.extractors.MixDropAg
import com.seoulentertainment.app.extractors.MixDropBz
import com.seoulentertainment.app.extractors.MixDropCh
import com.seoulentertainment.app.extractors.MixDropTo
import com.seoulentertainment.app.extractors.MixDropPs
import com.seoulentertainment.app.extractors.Mdy
import com.seoulentertainment.app.extractors.MixDropSi
import com.seoulentertainment.app.extractors.MxDropTo
import com.seoulentertainment.app.extractors.Movhide
import com.seoulentertainment.app.extractors.Moviehab
import com.seoulentertainment.app.extractors.MoviehabNet
import com.seoulentertainment.app.extractors.Moviesm4u
import com.seoulentertainment.app.extractors.Mp4Upload
import com.seoulentertainment.app.extractors.Multimovies
import com.seoulentertainment.app.extractors.Mvidoo
import com.seoulentertainment.app.extractors.MyVidPlay
import com.seoulentertainment.app.extractors.Mwish
import com.seoulentertainment.app.extractors.NathanFromSubject
import com.seoulentertainment.app.extractors.Nekostream
import com.seoulentertainment.app.extractors.Nekowish
import com.seoulentertainment.app.extractors.Neonime7n
import com.seoulentertainment.app.extractors.Neonime8n
import com.seoulentertainment.app.extractors.Obeywish
import com.seoulentertainment.app.extractors.Odnoklassniki
import com.seoulentertainment.app.extractors.OkRuHTTP
import com.seoulentertainment.app.extractors.OkRuHTTPMobile
import com.seoulentertainment.app.extractors.OkRuSSL
import com.seoulentertainment.app.extractors.OkRuSSLMobile
import com.seoulentertainment.app.extractors.PeaceMakerst
import com.seoulentertainment.app.extractors.Peytonepre
import com.seoulentertainment.app.extractors.Pichive
import com.seoulentertainment.app.extractors.PixelDrain
import com.seoulentertainment.app.extractors.PixelDrainDev
import com.seoulentertainment.app.extractors.PlayLtXyz
import com.seoulentertainment.app.extractors.PlayRu
import com.seoulentertainment.app.extractors.PlayerVoxzer
import com.seoulentertainment.app.extractors.Playerwish
import com.seoulentertainment.app.extractors.Playmogo
import com.seoulentertainment.app.extractors.Rabbitstream
import com.seoulentertainment.app.extractors.RapidVid
import com.seoulentertainment.app.extractors.Rasacintaku
import com.seoulentertainment.app.extractors.SBfull
import com.seoulentertainment.app.extractors.Sbasian
import com.seoulentertainment.app.extractors.Sbface
import com.seoulentertainment.app.extractors.Sbflix
import com.seoulentertainment.app.extractors.Sblona
import com.seoulentertainment.app.extractors.Sblongvu
import com.seoulentertainment.app.extractors.Sbnet
import com.seoulentertainment.app.extractors.Sbrapid
import com.seoulentertainment.app.extractors.Sbsonic
import com.seoulentertainment.app.extractors.Sbspeed
import com.seoulentertainment.app.extractors.Sbthe
import com.seoulentertainment.app.extractors.SecvideoOnline
import com.seoulentertainment.app.extractors.Sendvid
import com.seoulentertainment.app.extractors.Server1uns
import com.seoulentertainment.app.extractors.SfastwishCom
import com.seoulentertainment.app.extractors.ShaveTape
import com.seoulentertainment.app.extractors.SibNet
import com.seoulentertainment.app.extractors.Simpulumlamerop
import com.seoulentertainment.app.extractors.Smoothpre
import com.seoulentertainment.app.extractors.Sobreatsesuyp
import com.seoulentertainment.app.extractors.Ssbstream
import com.seoulentertainment.app.extractors.StreamEmbed
import com.seoulentertainment.app.extractors.StreamHLS
import com.seoulentertainment.app.extractors.StreamM4u
import com.seoulentertainment.app.extractors.StreamSB
import com.seoulentertainment.app.extractors.StreamSB1
import com.seoulentertainment.app.extractors.StreamSB10
import com.seoulentertainment.app.extractors.StreamSB11
import com.seoulentertainment.app.extractors.StreamSB2
import com.seoulentertainment.app.extractors.StreamSB3
import com.seoulentertainment.app.extractors.StreamSB4
import com.seoulentertainment.app.extractors.StreamSB5
import com.seoulentertainment.app.extractors.StreamSB6
import com.seoulentertainment.app.extractors.StreamSB7
import com.seoulentertainment.app.extractors.StreamSB8
import com.seoulentertainment.app.extractors.StreamSB9
import com.seoulentertainment.app.extractors.StreamSilk
import com.seoulentertainment.app.extractors.StreamTape
import com.seoulentertainment.app.extractors.StreamTapeNet
import com.seoulentertainment.app.extractors.StreamTapeXyz
import com.seoulentertainment.app.extractors.Watchadsontape
import com.seoulentertainment.app.extractors.StreamWishExtractor
import com.seoulentertainment.app.extractors.StreamhideCom
import com.seoulentertainment.app.extractors.StreamhideTo
import com.seoulentertainment.app.extractors.Streamhub2
import com.seoulentertainment.app.extractors.Streamix
import com.seoulentertainment.app.extractors.Streamlare
import com.seoulentertainment.app.extractors.StreamoUpload
import com.seoulentertainment.app.extractors.Streamplay
import com.seoulentertainment.app.extractors.Streamsss
import com.seoulentertainment.app.extractors.Streamup
import com.seoulentertainment.app.extractors.Streamwish2
import com.seoulentertainment.app.extractors.Strwish
import com.seoulentertainment.app.extractors.Strwish2
import com.seoulentertainment.app.extractors.Supervideo
import com.seoulentertainment.app.extractors.Swdyu
import com.seoulentertainment.app.extractors.Swhoi
import com.seoulentertainment.app.extractors.TRsTX
import com.seoulentertainment.app.extractors.Tantifilm
import com.seoulentertainment.app.extractors.TauVideo
import com.seoulentertainment.app.extractors.Techinmind
import com.seoulentertainment.app.extractors.Tubeless
import com.seoulentertainment.app.extractors.Uasopt
import com.seoulentertainment.app.extractors.Up4FunTop
import com.seoulentertainment.app.extractors.Up4Stream
import com.seoulentertainment.app.extractors.Upstream
import com.seoulentertainment.app.extractors.UpstreamExtractor
import com.seoulentertainment.app.extractors.Uqload
import com.seoulentertainment.app.extractors.Uqload1
import com.seoulentertainment.app.extractors.Uqload2
import com.seoulentertainment.app.extractors.Uqloadcx
import com.seoulentertainment.app.extractors.Uqloadbz
import com.seoulentertainment.app.extractors.UqloadsXyz
import com.seoulentertainment.app.extractors.Urochsunloath
import com.seoulentertainment.app.extractors.Userload
import com.seoulentertainment.app.extractors.Userscloud
import com.seoulentertainment.app.extractors.Uservideo
import com.seoulentertainment.app.extractors.Videa
import com.seoulentertainment.app.extractors.Vicloud
import com.seoulentertainment.app.extractors.VidHidePro
import com.seoulentertainment.app.extractors.VidHidePro1
import com.seoulentertainment.app.extractors.VidHidePro2
import com.seoulentertainment.app.extractors.VidHidePro3
import com.seoulentertainment.app.extractors.VidHidePro4
import com.seoulentertainment.app.extractors.VidHidePro5
import com.seoulentertainment.app.extractors.VidHidePro6
import com.seoulentertainment.app.extractors.VidHideHub
import com.seoulentertainment.app.extractors.Ryderjet
import com.seoulentertainment.app.extractors.VidMoxy
import com.seoulentertainment.app.extractors.VidStack
import com.seoulentertainment.app.extractors.VideoSeyred
import com.seoulentertainment.app.extractors.Videzz
import com.seoulentertainment.app.extractors.Vidgomunime
import com.seoulentertainment.app.extractors.Vidgomunimesb
import com.seoulentertainment.app.extractors.VidhideExtractor
import com.seoulentertainment.app.extractors.Vidmoly
import com.seoulentertainment.app.extractors.Vidmolyme
import com.seoulentertainment.app.extractors.Vidmolyto
import com.seoulentertainment.app.extractors.Vidmolybiz
import com.seoulentertainment.app.extractors.Vido
import com.seoulentertainment.app.extractors.Vidoza
import com.seoulentertainment.app.extractors.VinovoSi
import com.seoulentertainment.app.extractors.VinovoTo
import com.seoulentertainment.app.extractors.VidNest
import com.seoulentertainment.app.extractors.Vidara
import com.seoulentertainment.app.extractors.Vide0Net
import com.seoulentertainment.app.extractors.Vidsonic
import com.seoulentertainment.app.extractors.VkExtractor
import com.seoulentertainment.app.extractors.Voe
import com.seoulentertainment.app.extractors.Voe1
import com.seoulentertainment.app.extractors.Voe2
import com.seoulentertainment.app.extractors.Vtbe
import com.seoulentertainment.app.extractors.Wibufile
import com.seoulentertainment.app.extractors.WishembedPro
import com.seoulentertainment.app.extractors.Wishfast
import com.seoulentertainment.app.extractors.Wishonly
import com.seoulentertainment.app.extractors.XStreamCdn
import com.seoulentertainment.app.extractors.Xenolyzb
import com.seoulentertainment.app.extractors.Yipsu
import com.seoulentertainment.app.extractors.YourUpload
import com.seoulentertainment.app.extractors.YoutubeExtractor
import com.seoulentertainment.app.extractors.YoutubeMobileExtractor
import com.seoulentertainment.app.extractors.YoutubeNoCookieExtractor
import com.seoulentertainment.app.extractors.YoutubeShortLinkExtractor
import com.seoulentertainment.app.extractors.Yufiles
import com.seoulentertainment.app.extractors.Yuguaab
import com.seoulentertainment.app.extractors.Zplayer
import com.seoulentertainment.app.extractors.ZplayerV2
import com.seoulentertainment.app.extractors.Ztreamhub
import com.seoulentertainment.app.mvvm.logError
import com.seoulentertainment.app.utils.Coroutines.atomicListOf
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.ensureActive
import org.jsoup.Jsoup
import java.net.URI
import kotlin.coroutines.cancellation.CancellationException
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid
import kotlin.uuid.toJavaUuid
import kotlin.uuid.toKotlinUuid

/**
 * For use in the ConcatenatingMediaSource.
 * If features are missing (headers), please report and we can add it.
 * @param durationUs use Long.toUs() for easier input
 * */
data class PlayListItem(
    val url: String,
    val durationUs: Long,
)

/**
 * Converts Seconds to MicroSeconds, multiplication by 1_000_000
 * */
fun Long.toUs(): Long {
    return this * 1_000_000
}

/**
 * If your site has an unorthodox m3u8-like system where there are multiple smaller videos concatenated
 * use this.
 * */
@Suppress("DEPRECATION")
data class ExtractorLinkPlayList(
    override val source: String,
    override val name: String,
    val playlist: List<PlayListItem>,
    override var referer: String,
    override var quality: Int,
    override var headers: Map<String, String> = mapOf(),
    /** Used for getExtractorVerifierJob() */
    override var extractorData: String? = null,
    override var type: ExtractorLinkType,
    override var audioTracks: List<AudioFile> = emptyList(),
) : ExtractorLink(
    source = source,
    name = name,
    url = "",
    referer = referer,
    quality = quality,
    headers = headers,
    extractorData = extractorData,
    type = type,
    audioTracks = audioTracks
) {
    constructor(
        source: String,
        name: String,
        playlist: List<PlayListItem>,
        referer: String,
        quality: Int,
        isM3u8: Boolean = false,
        headers: Map<String, String> = mapOf(),
        extractorData: String? = null,
    ) : this(
        source = source,
        name = name,
        playlist = playlist,
        referer = referer,
        quality = quality,
        type = if (isM3u8) ExtractorLinkType.M3U8 else ExtractorLinkType.VIDEO,
        headers = headers,
        extractorData = extractorData,
    )
}

/** Metadata about the file type used for downloads and exoplayer hint,
 * if you respond with the wrong one the file will fail to download or be played */
enum class ExtractorLinkType {
    /** Single stream of bytes no matter the actual file type */
    VIDEO,

    /** Split into several .ts files, has support for encrypted m3u8s */
    M3U8,

    /** Like m3u8 but uses xml, currently no download support */
    DASH,

    /** No support at the moment */
    TORRENT,

    /** No support at the moment */
    MAGNET;

    // See https://www.iana.org/assignments/media-types/media-types.xhtml
    fun getMimeType(): String {
        return when (this) {
            VIDEO -> "video/mp4"
            M3U8 -> "application/x-mpegURL"
            DASH -> "application/dash+xml"
            TORRENT -> "application/x-bittorrent"
            MAGNET -> "application/x-bittorrent"
        }
    }
}

private fun inferTypeFromUrl(url: String): ExtractorLinkType {
    val path = try {
        URI(url).path
    } catch (_: Throwable) {
        // don't log magnet links as errors
        null
    }
    return when {
        path?.endsWith(".m3u8") == true -> ExtractorLinkType.M3U8
        path?.endsWith(".mpd") == true -> ExtractorLinkType.DASH
        path?.endsWith(".torrent") == true -> ExtractorLinkType.TORRENT
        url.startsWith("magnet:") -> ExtractorLinkType.MAGNET
        else -> ExtractorLinkType.VIDEO
    }
}

val INFER_TYPE: ExtractorLinkType? = null

/**
 * [Uuid] for the ClearKey DRM scheme.
 *
 *
 * ClearKey is supported on Android devices running Android 5.0 (API Level 21) and up.
 */
@Prerelease
val CLEARKEY_DRM_UUID = Uuid.fromLongs(-0x1d8e62a7567a4c37L, 0x781AB030AF78D30EL)

/**
 * [Uuid] for the Widevine DRM scheme.
 *
 *
 * Widevine is supported on Android devices running Android 4.3 (API Level 18) and up.
 */
@Prerelease
val WIDEVINE_DRM_UUID = Uuid.fromLongs(-0x121074568629b532L, -0x5c37d8232ae2de13L)

/**
 * [Uuid] for the PlayReady DRM scheme.
 *
 *
 * PlayReady is supported on all AndroidTV devices. Note that most other Android devices do not
 * provide PlayReady support.
 */
@Prerelease
val PLAYREADY_DRM_UUID = Uuid.fromLongs(-0x65fb0f8667bfbd7aL, -0x546d19a41f77a06bL)

// Deprecate after next stable

// @Deprecated("Use CLEARKEY_DRM_UUID", ReplaceWith("CLEARKEY_DRM_UUID"), level = DeprecationLevel.WARNING)
val CLEARKEY_UUID = CLEARKEY_DRM_UUID.toJavaUuid()

// @Deprecated("Use WIDEVINE_DRM_UUID", ReplaceWith("WIDEVINE_DRM_UUID"), level = DeprecationLevel.WARNING)
val WIDEVINE_UUID = WIDEVINE_DRM_UUID.toJavaUuid()

// @Deprecated("Use PLAYREADY_DRM_UUID", ReplaceWith("PLAYREADY_DRM_UUID"), level = DeprecationLevel.WARNING)
val PLAYREADY_UUID = PLAYREADY_DRM_UUID.toJavaUuid()

suspend fun newExtractorLink(
    source: String,
    name: String,
    url: String,
    type: ExtractorLinkType? = null,
    initializer: suspend ExtractorLink.() -> Unit = { }
): ExtractorLink {

    @Suppress("DEPRECATION_ERROR")
    val builder =
        ExtractorLink(
            source = source,
            name = name,
            url = url,
            type = type ?: INFER_TYPE
        )

    builder.initializer()
    return builder
}

// Deprecate after next stable
/* @Deprecated(
    message = "Use Kotlin Uuid (kotlin.uuid.Uuid) instead of Java UUID.",
    level = DeprecationLevel.WARNING,
) */
suspend fun newDrmExtractorLink(
    source: String,
    name: String,
    url: String,
    type: ExtractorLinkType? = null,
    uuid: java.util.UUID,
    initializer: suspend DrmExtractorLink.() -> Unit = { }
): DrmExtractorLink {
    @Suppress("DEPRECATION_ERROR")
    val builder =
        DrmExtractorLink(
            source = source,
            name = name,
            url = url,
            uuid = uuid.toKotlinUuid(),
            type = type ?: INFER_TYPE
        )

    builder.initializer()
    return builder
}

@Prerelease
suspend fun newDrmExtractorLink(
    source: String,
    name: String,
    url: String,
    type: ExtractorLinkType? = null,
    uuid: Uuid,
    initializer: suspend DrmExtractorLink.() -> Unit = {},
): DrmExtractorLink {
    @Suppress("DEPRECATION_ERROR")
    val builder =
        DrmExtractorLink(
            source = source,
            name = name,
            url = url,
            uuid = uuid,
            type = type ?: INFER_TYPE
        )

    builder.initializer()
    return builder
}

/** Class holds extracted DRM media info to be passed to the player.
 * @property source Name of the media source, appears on player layout.
 * @property name Title of the media, appears on player layout.
 * @property url Url string of media file
 * @property referer Referer that will be used by network request.
 * @property quality Quality of the media file
 * @property headers Headers <String, String> map that will be used by network request.
 * @property extractorData Used for getExtractorVerifierJob()
 * @property type the type of the media, use [INFER_TYPE] if you want to auto infer the type from the url
 * @property kid  Base64 value of The KID element (Key Id) contains the identifier of the key associated with a license.
 * @property key Base64 value of Key to be used to decrypt the media file.
 * @property uuid Drm [Uuid] [WIDEVINE_DRM_UUID], [PLAYREADY_DRM_UUID], [CLEARKEY_DRM_UUID] (by default) .. etc
 * @property kty Key type "oct" (octet sequence) by default
 * @property keyRequestParameters Parameters that will used to request the key.
 * @see newDrmExtractorLink
 * */
@Suppress("DEPRECATION")
open class DrmExtractorLink private constructor(
    override val source: String,
    override val name: String,
    override val url: String,
    override var referer: String,
    override var quality: Int,
    override var headers: Map<String, String> = mapOf(),
    /** Used for getExtractorVerifierJob() */
    override var extractorData: String? = null,
    override var type: ExtractorLinkType,
    open var kid: String? = null,
    open var key: String? = null,
    open var uuid: Uuid,
    open var kty: String? = null,
    open var keyRequestParameters: HashMap<String, String>,
    open var licenseUrl: String? = null,
    override var audioTracks: List<AudioFile> = emptyList(),
) : ExtractorLink(
    source, name, url, referer, quality, headers, extractorData, type, audioTracks
) {
    @Deprecated("Use newDrmExtractorLink", level = DeprecationLevel.ERROR)
    constructor(
        source: String,
        name: String,
        url: String,
        referer: String? = null,
        quality: Int? = null,
        /** the type of the media, use INFER_TYPE if you want to auto infer the type from the url */
        type: ExtractorLinkType? = INFER_TYPE,
        headers: Map<String, String> = mapOf(),
        /** Used for getExtractorVerifierJob() */
        extractorData: String? = null,
        kid: String? = null,
        key: String? = null,
        uuid: Uuid = CLEARKEY_DRM_UUID,
        kty: String? = "oct",
        keyRequestParameters: HashMap<String, String> = hashMapOf(),
        licenseUrl: String? = null,
    ) : this(
        source = source,
        name = name,
        url = url,
        referer = referer ?: "",
        quality = quality ?: Qualities.Unknown.value,
        headers = headers,
        extractorData = extractorData,
        type = type ?: inferTypeFromUrl(url),
        kid = kid,
        key = key,
        uuid = uuid,
        keyRequestParameters = keyRequestParameters,
        kty = kty,
        licenseUrl = licenseUrl,
    )

    @Deprecated("Use newDrmExtractorLink", level = DeprecationLevel.ERROR)
    constructor(
        source: String,
        name: String,
        url: String,
        referer: String,
        quality: Int,
        /** the type of the media, use INFER_TYPE if you want to auto infer the type from the url */
        type: ExtractorLinkType?,
        headers: Map<String, String> = mapOf(),
        /** Used for getExtractorVerifierJob() */
        extractorData: String? = null,
        kid: String? = null,
        key: String? = null,
        uuid: Uuid = CLEARKEY_DRM_UUID,
        kty: String? = "oct",
        keyRequestParameters: HashMap<String, String> = hashMapOf(),
        licenseUrl: String? = null,
    ) : this(
        source = source,
        name = name,
        url = url,
        referer = referer,
        quality = quality,
        headers = headers,
        extractorData = extractorData,
        type = type ?: inferTypeFromUrl(url),
        kid = kid,
        key = key,
        uuid = uuid,
        keyRequestParameters = keyRequestParameters,
        kty = kty,
        licenseUrl = licenseUrl,
    )

    @Deprecated(message = "Use Kotlin Uuid", level = DeprecationLevel.HIDDEN)
    fun setUuid(uuid: java.util.UUID) {
        this.uuid = uuid.toKotlinUuid()
    }

    @Deprecated(message = "Use Kotlin Uuid", level = DeprecationLevel.HIDDEN)
    fun getUuid(): java.util.UUID = this.uuid.toJavaUuid()
}

/** Class holds extracted media info to be passed to the player.
 * @property source Name of the media source, appears on player layout.
 * @property name Title of the media, appears on player layout.
 * @property url Url string of media file
 * @property referer Referer that will be used by network request.
 * @property quality Quality of the media file
 * @property headers Headers <String, String> map that will be used by network request.
 * @property extractorData Used for getExtractorVerifierJob()
 * @property type Extracted link type (Video, M3u8, Dash, Torrent or Magnet)
 * @property audioTracks List of separate audio tracks that can be used with this video
 * @see newExtractorLink
 * */
open class ExtractorLink
@Deprecated("Use newExtractorLink", level = DeprecationLevel.WARNING)
constructor(
    open val source: String,
    open val name: String,
    override val url: String,
    override var referer: String,
    open var quality: Int,
    override var headers: Map<String, String> = mapOf(),
    /** Used for getExtractorVerifierJob() */
    open var extractorData: String? = null,
    open var type: ExtractorLinkType,
    /** List of separate audio tracks that can be merged with this video */
    open var audioTracks: List<AudioFile> = emptyList(),
) : IDownloadableMinimum {
    val isM3u8: Boolean get() = type == ExtractorLinkType.M3U8
    val isDash: Boolean get() = type == ExtractorLinkType.DASH

    // Cached video size
    private var videoSize: Long? = null

    /**
     * Get video size in bytes with one head request. Only available for ExtractorLinkType.Video
     * @param timeoutSeconds timeout of the head request.
     */
    suspend fun getVideoSize(timeoutSeconds: Long = 3L): Long? {
        // Content-Length is not applicable to other types of formats
        if (this.type != ExtractorLinkType.VIDEO) return null

        videoSize = videoSize ?: runCatching {
            val response =
                app.head(this.url, headers = headers, referer = referer, timeout = timeoutSeconds)
            response.headers["Content-Length"]?.toLong()
        }.getOrNull()

        return videoSize
    }

    @JsonIgnore
    fun getAllHeaders(): Map<String, String> {
        if (referer.isBlank()) {
            return headers
        } else if (headers.keys.none { it.equals("referer", ignoreCase = true) }) {
            return headers + mapOf("referer" to referer)
        }
        return headers
    }

    @Suppress("DEPRECATION")
    @Deprecated("Use newExtractorLink", level = DeprecationLevel.ERROR)
    constructor(
        source: String,
        name: String,
        url: String,
        referer: String? = null,
        quality: Int? = null,
        /** the type of the media, use INFER_TYPE if you want to auto infer the type from the url */
        type: ExtractorLinkType? = INFER_TYPE,
        headers: Map<String, String> = mapOf(),
        /** Used for getExtractorVerifierJob() */
        extractorData: String? = null,
    ) : this(
        source = source,
        name = name,
        url = url,
        referer = referer ?: "",
        quality = quality ?: Qualities.Unknown.value,
        headers = headers,
        extractorData = extractorData,
        type = type ?: inferTypeFromUrl(url)
    )

    @Suppress("DEPRECATION")
    @Deprecated("Use newExtractorLink", level = DeprecationLevel.ERROR)
    constructor(
        source: String,
        name: String,
        url: String,
        referer: String,
        quality: Int,
        /** the type of the media, use INFER_TYPE if you want to auto infer the type from the url */
        type: ExtractorLinkType?,
        headers: Map<String, String> = mapOf(),
        /** Used for getExtractorVerifierJob() */
        extractorData: String? = null,
    ) : this(
        source = source,
        name = name,
        url = url,
        referer = referer,
        quality = quality,
        headers = headers,
        extractorData = extractorData,
        type = type ?: inferTypeFromUrl(url)
    )

    /**
     * Old constructor without isDash, allows for backwards compatibility with extensions.
     * Should be removed after all extensions have updated their seoulentertainment.jar
     **/
    @Suppress("DEPRECATION_ERROR")
    @Deprecated("Use newExtractorLink", level = DeprecationLevel.ERROR)
    constructor(
        source: String,
        name: String,
        url: String,
        referer: String,
        quality: Int,
        isM3u8: Boolean = false,
        headers: Map<String, String> = mapOf(),
        /** Used for getExtractorVerifierJob() */
        extractorData: String? = null
    ) : this(source, name, url, referer, quality, isM3u8, headers, extractorData, false)

    @Suppress("DEPRECATION")
    @Deprecated("Use newExtractorLink", level = DeprecationLevel.ERROR)
    constructor(
        source: String,
        name: String,
        url: String,
        referer: String,
        quality: Int,
        isM3u8: Boolean = false,
        headers: Map<String, String> = mapOf(),
        /** Used for getExtractorVerifierJob() */
        extractorData: String? = null,
        isDash: Boolean,
    ) : this(
        source = source,
        name = name,
        url = url,
        referer = referer,
        quality = quality,
        headers = headers,
        extractorData = extractorData,
        type = if (isDash) ExtractorLinkType.DASH else if (isM3u8) ExtractorLinkType.M3U8 else ExtractorLinkType.VIDEO
    )

    override fun toString(): String {
        return "ExtractorLink(name=$name, url=$url, referer=$referer, type=$type)"
    }
}

/**
 * Removes https:// and www.
 * To match urls regardless of schema, perhaps Uri() can be used?
 */
val schemaStripRegex = Regex("""^(https:|)//(www\.|)""")

enum class Qualities(var value: Int, val defaultPriority: Int) {
    Unknown(400, 4),
    P144(144, 0), // 144p
    P240(240, 2), // 240p
    P360(360, 3), // 360p
    P480(480, 4), // 480p
    P720(720, 5), // 720p
    P1080(1080, 6), // 1080p
    P1440(1440, 7), // 1440p
    P2160(2160, 8); // 4k or 2160p

    companion object {
        fun getStringByInt(qual: Int?): String {
            return when (qual) {
                0 -> "Auto"
                Unknown.value -> ""
                P2160.value -> "4K"
                null -> ""
                else -> "${qual}p"
            }
        }

        fun getStringByIntFull(quality: Int): String {
            return when (quality) {
                0 -> "Auto"
                Unknown.value -> "Unknown"
                P2160.value -> "4K"
                else -> "${quality}p"
            }
        }
    }
}

fun getQualityFromName(qualityName: String?): Int {
    if (qualityName == null)
        return Qualities.Unknown.value

    val match = qualityName.lowercase().replace("p", "").trim()
    return when (match) {
        "4k" -> Qualities.P2160
        else -> null
    }?.value ?: match.toIntOrNull() ?: Qualities.Unknown.value
}

private val packedRegex = Regex("""eval\(function\(p,a,c,k,e,.*\)\)""")
fun getPacked(string: String): String? {
    return packedRegex.find(string)?.value
}

fun getAndUnpack(string: String): String {
    val packedText = getPacked(string)
    return JsUnpacker(packedText).unpack() ?: string
}

suspend fun unshortenLinkSafe(url: String): String {
    return try {
        if (ShortLink.isShortLink(url))
            ShortLink.unshorten(url)
        else url
    } catch (e: Exception) {
        logError(e)
        url
    }
}

suspend fun loadExtractor(
    url: String,
    subtitleCallback: (SubtitleFile) -> Unit,
    callback: (ExtractorLink) -> Unit
): Boolean {
    return loadExtractor(
        url = url,
        referer = null,
        subtitleCallback = subtitleCallback,
        callback = callback
    )
}


/**
 * Tries to load the appropriate extractor based on link, returns true if any extractor is loaded.
 * */
@Throws(CancellationException::class)
suspend fun loadExtractor(
    url: String,
    referer: String? = null,
    subtitleCallback: (SubtitleFile) -> Unit,
    callback: (ExtractorLink) -> Unit
): Boolean {
    // Ensure this coroutine has not timed out
    coroutineScope { ensureActive() }

    val currentUrl = unshortenLinkSafe(url)
    val compareUrl = currentUrl.lowercase().replace(schemaStripRegex, "")

    // Iterate in reverse order so the new registered ExtractorApi takes priority
    for (index in extractorApis.lastIndex downTo 0) {
        val extractor = extractorApis[index]
        if (compareUrl.startsWith(extractor.mainUrl.replace(schemaStripRegex, ""))) {
            try {
                extractor.getUrl(currentUrl, referer, subtitleCallback, callback)
            } catch (e: Exception) {
                logError(e)
                // Rethrow if we have timed out
                if (e is CancellationException) {
                    throw e
                }
            }
            return true
        }
    }

    // this is to match mirror domains - like example.com, example.net
    for (index in extractorApis.lastIndex downTo 0) {
        val extractor = extractorApis[index]
        if (Levenshtein.partialRatio(
                extractor.mainUrl,
                currentUrl
            ) > 80
        ) {
            try {
                extractor.getUrl(currentUrl, referer, subtitleCallback, callback)
            } catch (e: Exception) {
                logError(e)
                // Rethrow if we have timed out
                if (e is CancellationException) {
                    throw e
                }
            }
            return true
        }
    }

    return false
}

val extractorApis: AtomicMutableList<ExtractorApi> = atomicListOf(
    //AllProvider(),
    Mp4Upload(),
    StreamTape(),
    StreamTapeNet(),
    ShaveTape(),
    StreamTapeXyz(),
    Watchadsontape(),

    //mixdrop extractors
    MixDropBz(),
    MixDropCh(),
    MixDropTo(),
    MixDropAg(),
    MixDrop(),
    MixDropPs(),
    Mdy(),
    MxDropTo(),
    MixDropSi(),

    XStreamCdn(),

    StreamSB(),
    Sblona(),
    Vidgomunimesb(),
    StreamSilk(),
    StreamSB1(),
    StreamSB2(),
    StreamSB3(),
    StreamSB4(),
    StreamSB5(),
    StreamSB6(),
    StreamSB7(),
    StreamSB8(),
    StreamSB9(),
    StreamSB10(),
    StreamSB11(),
    SBfull(),
    // Streamhub(), cause Streamhub2() works
    Streamhub2(),
    Ssbstream(),
    Sbthe(),
    Vidgomunime(),
    Sbflix(),
    Streamsss(),
    Sbspeed(),
    Sbsonic(),
    Sbface(),
    Sbrapid(),
    Lvturbo(),

    Fastream(),
    Videa(),
    FEmbed(),
    FeHD(),
    Fplayer(),
    DBfilm(),
    Luxubu(),
    LayarKaca(),
    Rasacintaku(),
    FEnet(),
    Kotakajair(),
    Cdnplayer(),
    //  WatchSB(), 'cause StreamSB.kt works
    Uqload(),
    Uqload1(),
    Uqload2(),
    Uqloadcx(),
    Uqloadbz(),
    Evoload(),
    Evoload1(),
    UpstreamExtractor(),

    Odnoklassniki(),
    TauVideo(),
    SibNet(),
    ContentX(),
    Hotlinger(),
    FourCX(),
    PlayRu(),
    FourPlayRu(),
    Pichive(),
    FourPichive(),
    HDMomPlayer(),
    HDPlayerSystem(),
    VideoSeyred(),
    PeaceMakerst(),
    HDStreamAble(),
    RapidVid(),
    TRsTX(),
    VidMoxy(),
    Sobreatsesuyp(),
    PixelDrain(),
    PixelDrainDev(),
    MailRu(),

    OkRuSSL(),
    OkRuSSLMobile(),
    OkRuHTTP(),
    OkRuHTTPMobile(),
    Sendvid(),

    // dood extractors
    DoodCxExtractor(),
    DoodPmExtractor(),
    DoodToExtractor(),
    DoodSoExtractor(),
    DoodLaExtractor(),
    Dooood(),
    D0000d(),
    D000dCom(),
    DoodstreamCom(),
    DoodWsExtractor(),
    DoodShExtractor(),
    DoodWatchExtractor(),
    DoodWfExtractor(),
    DoodYtExtractor(),
    Doodspro(),
    Dsvplay(),

    // GenericM3U8(),
    Zplayer(),
    ZplayerV2(),
    Upstream(),

    Maxstream(),
    Tantifilm(),
    Userload(),
    Supervideo(),

    // StreamSB.kt works
    //  SBPlay(),
    //  SBPlay1(),
    //  SBPlay2(),

    PlayerVoxzer(),

    Blogger(),
    YourUpload(),

    Hxfile(),
    KotakAnimeid(),
    Neonime8n(),
    Neonime7n(),
    Yufiles(),
    Aico(),

    JWPlayer(),
    Meownime(),
    DesuArcg(),
    DesuOdchan(),
    DesuOdvip(),
    DesuDrive(),


    Keephealth(),
    Sbnet(),
    Sbasian(),
    Sblongvu(),
    Fembed9hd(),
    StreamM4u(),
    Krakenfiles(),
    Gofile(),
    Vicloud(),
    Uservideo(),
    Userscloud(),

    Movhide(),
    StreamhideCom(),
    StreamhideTo(),
    Wibufile(),
    FileMoonIn(),
    Moviesm4u(),
    Filesim(),
    Multimoviesshg(),
    Ahvsh(),
    Guccihide(),
    FileMoon(),
    FileMoonSx(),
    FilemoonV2(),

    Vido(),
    Linkbox(),
    Acefile(),
    Embedgram(),
    Mvidoo(),
    Streamplay(),
    Vidmoly(),
    Vidmolyme(),
    Vidmolyto(),
    Vidmolybiz(),
    Voe(),
    Voe1(),
    Voe2(),
    Tubeless(),
    Moviehab(),
    MoviehabNet(),
    Jeniusplay(),
    StreamoUpload(),
    Streamup(),
    Streamix(),
    Vidara(),

    GamoVideo(),
    Gdriveplayerapi(),
    Gdriveplayerapp(),
    Gdriveplayerfun(),
    Gdriveplayerio(),
    Gdriveplayerme(),
    Gdriveplayerbiz(),
    Gdriveplayerorg(),
    Gdriveplayerus(),
    Gdriveplayerco(),
    GoodstreamExtractor(),
    Gdriveplayer(),
    DatabaseGdrive(),
    DatabaseGdrive2(),
    Mediafire(),

    YoutubeExtractor(),
    YoutubeShortLinkExtractor(),
    YoutubeMobileExtractor(),
    YoutubeNoCookieExtractor(),
    Streamlare(),
    PlayLtXyz(),

    Cda(),
    Dailymotion(),
    Ztreamhub(),
    Rabbitstream(),
    Dokicloud(),
    Megacloud(),
    VidhideExtractor(),
    VidHidePro(),
    VidHidePro1(),
    VidHidePro2(),
    VidHidePro3(),
    VidHidePro4(),
    VidHidePro5(),
    VidHidePro6(),
    VidHideHub(),
    Ryderjet(),
    VidNest(),
    Dhtpre(),

    // CineMM Redirects
    Dhcplay(),
    HglinkTo(),

    // CineMM mirrors
    HgplayCDN(),
    Habetar(),
    Yuguaab(),
    Guxhag(),
    Auvexiug(),
    Xenolyzb(),
    Haxloppd(),
    Cavanhabg(),
    Dumbalag(),
    Uasopt(),

    Smoothpre(),
    Peytonepre(),
    LuluStream(),
    Lulustream1(),
    Lulustream2(),
    Luluvdoo(),
    StreamWishExtractor(),
    StreamHLS(),
    BigwarpIO(),
    BigwarpArt(),
    BgwpCC(),
    WishembedPro(),
    CdnwishCom(),
    FlaswishCom(),
    SfastwishCom(),
    Playerwish(),
    StreamEmbed(),
    EmturbovidExtractor(),
    Vtbe(),
    SecvideoOnline(),
    FsstOnline(),
    CsstOnline(),
    DsstOnline(),
    Simpulumlamerop(),
    Urochsunloath(),
    NathanFromSubject(),
    Yipsu(),
    MetaGnathTuggers(),
    Geodailymotion(),
    Mwish(),
    Hgcloudto(),
    Dwish(),
    Ewish(),
    Kswplayer(),
    Wishfast(),
    Streamwish2(),
    Strwish(),
    Strwish2(),
    Awish(),
    Obeywish(),
    Jodwish(),
    Swhoi(),
    Multimovies(),
    UqloadsXyz(),
    Doodporn(),
    Asnwish(),
    Nekowish(),
    Nekostream(),
    Swdyu(),
    Wishonly(),
    Ds2play(),
    Ds2video(),
    Vidsonic(),
    InternetArchive(),
    VidStack(),
    GDMirrorbot(),
    Techinmind(),
    Server1uns(),
    VinovoSi(),
    VinovoTo(),
    Vidoza(),
    Videzz(),
    CloudMailRu(),
    HubCloud(),
    VkExtractor(),
    Bysezejataos(),
    ByseSX(),
    ByseVepoin(),
    ByseBuho(),
    MyVidPlay(),
    Playmogo(),
    Vide0Net(),
    Up4Stream(),
    Up4FunTop(),
    GUpload(),
    HlsWish(),
    ByseQekaho(),
)


fun getExtractorApiFromName(name: String): ExtractorApi {
    for (api in extractorApis) {
        if (api.name == name) return api
    }
    return extractorApis[0]
}

fun requireReferer(name: String): Boolean {
    return getExtractorApiFromName(name).requiresReferer
}

fun httpsify(url: String): String {
    return if (url.startsWith("//")) "https:$url" else url
}

suspend fun getPostForm(requestUrl: String, html: String): String? {
    val document = Jsoup.parse(html)
    val inputs = document.select("Form > input")
    if (inputs.size < 4) return null
    var op: String? = null
    var id: String? = null
    var mode: String? = null
    var hash: String? = null

    for (input in inputs) {
        val value = input.attr("value")
        when (input.attr("name")) {
            "op" -> op = value
            "id" -> id = value
            "mode" -> mode = value
            "hash" -> hash = value
            else -> Unit
        }
    }
    if (op == null || id == null || mode == null || hash == null) {
        return null
    }
    delay(5000) // ye this is needed, wont work with 0 delay

    return app.post(
        requestUrl,
        headers = mapOf(
            "content-type" to "application/x-www-form-urlencoded",
            "referer" to requestUrl,
            "user-agent" to USER_AGENT,
            "accept" to "text/html,application/xhtml+xml,application/xml;q=0.9,image/avif,image/webp,image/apng,*/*;q=0.8,application/signed-exchange;v=b3;q=0.9"
        ),
        data = mapOf("op" to op, "id" to id, "mode" to mode, "hash" to hash)
    ).text
}

fun ExtractorApi.fixUrl(url: String): String {
    if (url.startsWith("http") ||
        // Do not fix JSON objects when passed as urls.
        url.startsWith("{\"")
    ) {
        return url
    }
    if (url.isEmpty()) {
        return ""
    }

    val startsWithNoHttp = url.startsWith("//")
    if (startsWithNoHttp) {
        return "https:$url"
    } else {
        if (url.startsWith('/')) {
            return mainUrl + url
        }
        return "$mainUrl/$url"
    }
}

abstract class ExtractorApi {
    abstract val name: String
    abstract val mainUrl: String
    abstract val requiresReferer: Boolean

    /** Determines which plugin a given provider is from. This is the full path to the plugin. */
    var sourcePlugin: String? = null

    //suspend fun getSafeUrl(url: String, referer: String? = null): List<ExtractorLink>? {
    //    return safeAsync { getUrl(url, referer) }
    //}

    // this is the new extractorapi, override to add subtitles and stuff
    @Throws
    open suspend fun getUrl(
        url: String,
        referer: String? = null,
        subtitleCallback: (SubtitleFile) -> Unit,
        callback: (ExtractorLink) -> Unit
    ) {
        getUrl(url, referer)?.forEach(callback)
    }

    suspend fun getSafeUrl(
        url: String,
        referer: String? = null,
        subtitleCallback: (SubtitleFile) -> Unit,
        callback: (ExtractorLink) -> Unit
    ) {
        try {
            getUrl(url, referer, subtitleCallback, callback)
        } catch (e: Exception) {
            logError(e)
        }
    }

    /**
     * Will throw errors, use getSafeUrl if you don't want to handle the exception yourself
     */
    @Throws
    open suspend fun getUrl(url: String, referer: String? = null): List<ExtractorLink>? {
        return emptyList()
    }

    open fun getExtractorUrl(id: String): String {
        return id
    }
}
