package com.lagradost.cloudstream3.extractors

import com.lagradost.cloudstream3.utils.ExtractorApi
import com.lagradost.cloudstream3.utils.toLagradostSubtitleFile
import com.lagradost.cloudstream3.utils.toLagradostExtractorLink

open class YoutubeExtractor : ExtractorApi() {
    private val delegate = com.seoulentertainment.app.extractors.YoutubeExtractor()
    override val name: String get() = delegate.name
    override val mainUrl: String get() = delegate.mainUrl
    override val requiresReferer: Boolean get() = delegate.requiresReferer
    override suspend fun getUrl(
        url: String,
        referer: String?,
        subtitleCallback: (com.lagradost.cloudstream3.SubtitleFile) -> Unit,
        callback: (com.lagradost.cloudstream3.utils.ExtractorLink) -> Unit
    ) {
        delegate.getUrl(url, referer, { subtitleCallback(it.toLagradostSubtitleFile()) }, { callback(it.toLagradostExtractorLink()) })
    }
}

open class Gofile : ExtractorApi() {
    private val delegate = com.seoulentertainment.app.extractors.Gofile()
    override val name: String get() = delegate.name
    override val mainUrl: String get() = delegate.mainUrl
    override val requiresReferer: Boolean get() = delegate.requiresReferer
    override suspend fun getUrl(
        url: String,
        referer: String?,
        subtitleCallback: (com.lagradost.cloudstream3.SubtitleFile) -> Unit,
        callback: (com.lagradost.cloudstream3.utils.ExtractorLink) -> Unit
    ) {
        delegate.getUrl(url, referer, { subtitleCallback(it.toLagradostSubtitleFile()) }, { callback(it.toLagradostExtractorLink()) })
    }
}

open class FileMoon : ExtractorApi() {
    private val delegate = com.seoulentertainment.app.extractors.FileMoon()
    override val name: String get() = delegate.name
    override val mainUrl: String get() = delegate.mainUrl
    override val requiresReferer: Boolean get() = delegate.requiresReferer
    override suspend fun getUrl(
        url: String,
        referer: String?,
        subtitleCallback: (com.lagradost.cloudstream3.SubtitleFile) -> Unit,
        callback: (com.lagradost.cloudstream3.utils.ExtractorLink) -> Unit
    ) {
        delegate.getUrl(url, referer, { subtitleCallback(it.toLagradostSubtitleFile()) }, { callback(it.toLagradostExtractorLink()) })
    }
}

open class OkRuSSL : ExtractorApi() {
    private val delegate = com.seoulentertainment.app.extractors.OkRuSSL()
    override val name: String get() = delegate.name
    override val mainUrl: String get() = delegate.mainUrl
    override val requiresReferer: Boolean get() = delegate.requiresReferer
    override suspend fun getUrl(
        url: String,
        referer: String?,
        subtitleCallback: (com.lagradost.cloudstream3.SubtitleFile) -> Unit,
        callback: (com.lagradost.cloudstream3.utils.ExtractorLink) -> Unit
    ) {
        delegate.getUrl(url, referer, { subtitleCallback(it.toLagradostSubtitleFile()) }, { callback(it.toLagradostExtractorLink()) })
    }
}

open class PixelDrain : ExtractorApi() {
    private val delegate = com.seoulentertainment.app.extractors.PixelDrain()
    override val name: String get() = delegate.name
    override val mainUrl: String get() = delegate.mainUrl
    override val requiresReferer: Boolean get() = delegate.requiresReferer
    override suspend fun getUrl(
        url: String,
        referer: String?,
        subtitleCallback: (com.lagradost.cloudstream3.SubtitleFile) -> Unit,
        callback: (com.lagradost.cloudstream3.utils.ExtractorLink) -> Unit
    ) {
        delegate.getUrl(url, referer, { subtitleCallback(it.toLagradostSubtitleFile()) }, { callback(it.toLagradostExtractorLink()) })
    }
}

open class Voe : ExtractorApi() {
    private val delegate = com.seoulentertainment.app.extractors.Voe()
    override val name: String get() = delegate.name
    override val mainUrl: String get() = delegate.mainUrl
    override val requiresReferer: Boolean get() = delegate.requiresReferer
    override suspend fun getUrl(
        url: String,
        referer: String?,
        subtitleCallback: (com.lagradost.cloudstream3.SubtitleFile) -> Unit,
        callback: (com.lagradost.cloudstream3.utils.ExtractorLink) -> Unit
    ) {
        delegate.getUrl(url, referer, { subtitleCallback(it.toLagradostSubtitleFile()) }, { callback(it.toLagradostExtractorLink()) })
    }
}

open class Filesim : ExtractorApi() {
    private val delegate = com.seoulentertainment.app.extractors.Filesim()
    override val name: String get() = delegate.name
    override val mainUrl: String get() = delegate.mainUrl
    override val requiresReferer: Boolean get() = delegate.requiresReferer
    override suspend fun getUrl(
        url: String,
        referer: String?,
        subtitleCallback: (com.lagradost.cloudstream3.SubtitleFile) -> Unit,
        callback: (com.lagradost.cloudstream3.utils.ExtractorLink) -> Unit
    ) {
        delegate.getUrl(url, referer, { subtitleCallback(it.toLagradostSubtitleFile()) }, { callback(it.toLagradostExtractorLink()) })
    }
}

open class DoodLaExtractor : ExtractorApi() {
    private val delegate = com.seoulentertainment.app.extractors.DoodLaExtractor()
    override val name: String get() = delegate.name
    override val mainUrl: String get() = delegate.mainUrl
    override val requiresReferer: Boolean get() = delegate.requiresReferer
    override suspend fun getUrl(
        url: String,
        referer: String?,
        subtitleCallback: (com.lagradost.cloudstream3.SubtitleFile) -> Unit,
        callback: (com.lagradost.cloudstream3.utils.ExtractorLink) -> Unit
    ) {
        delegate.getUrl(url, referer, { subtitleCallback(it.toLagradostSubtitleFile()) }, { callback(it.toLagradostExtractorLink()) })
    }
}

open class DoodExtractor : DoodLaExtractor()

open class MixDrop : ExtractorApi() {
    private val delegate = com.seoulentertainment.app.extractors.MixDrop()
    override val name: String get() = delegate.name
    override val mainUrl: String get() = delegate.mainUrl
    override val requiresReferer: Boolean get() = delegate.requiresReferer
    override suspend fun getUrl(
        url: String,
        referer: String?,
        subtitleCallback: (com.lagradost.cloudstream3.SubtitleFile) -> Unit,
        callback: (com.lagradost.cloudstream3.utils.ExtractorLink) -> Unit
    ) {
        delegate.getUrl(url, referer, { subtitleCallback(it.toLagradostSubtitleFile()) }, { callback(it.toLagradostExtractorLink()) })
    }
}

open class StreamTape : ExtractorApi() {
    private val delegate = com.seoulentertainment.app.extractors.StreamTape()
    override val name: String get() = delegate.name
    override val mainUrl: String get() = delegate.mainUrl
    override val requiresReferer: Boolean get() = delegate.requiresReferer
    override suspend fun getUrl(
        url: String,
        referer: String?,
        subtitleCallback: (com.lagradost.cloudstream3.SubtitleFile) -> Unit,
        callback: (com.lagradost.cloudstream3.utils.ExtractorLink) -> Unit
    ) {
        delegate.getUrl(url, referer, { subtitleCallback(it.toLagradostSubtitleFile()) }, { callback(it.toLagradostExtractorLink()) })
    }
}

open class StreamWishExtractor : ExtractorApi() {
    private val delegate = com.seoulentertainment.app.extractors.StreamWishExtractor()
    override val name: String get() = delegate.name
    override val mainUrl: String get() = delegate.mainUrl
    override val requiresReferer: Boolean get() = delegate.requiresReferer
    override suspend fun getUrl(
        url: String,
        referer: String?,
        subtitleCallback: (com.lagradost.cloudstream3.SubtitleFile) -> Unit,
        callback: (com.lagradost.cloudstream3.utils.ExtractorLink) -> Unit
    ) {
        delegate.getUrl(url, referer, { subtitleCallback(it.toLagradostSubtitleFile()) }, { callback(it.toLagradostExtractorLink()) })
    }
}

open class ByseSX : ExtractorApi() {
    private val delegate = com.seoulentertainment.app.extractors.ByseSX()
    override val name: String get() = delegate.name
    override val mainUrl: String get() = delegate.mainUrl
    override val requiresReferer: Boolean get() = delegate.requiresReferer
    override suspend fun getUrl(
        url: String,
        referer: String?,
        subtitleCallback: (com.lagradost.cloudstream3.SubtitleFile) -> Unit,
        callback: (com.lagradost.cloudstream3.utils.ExtractorLink) -> Unit
    ) {
        delegate.getUrl(url, referer, { subtitleCallback(it.toLagradostSubtitleFile()) }, { callback(it.toLagradostExtractorLink()) })
    }
}

open class Dailymotion : ExtractorApi() {
    private val delegate = com.seoulentertainment.app.extractors.Dailymotion()
    override val name: String get() = delegate.name
    override val mainUrl: String get() = delegate.mainUrl
    override val requiresReferer: Boolean get() = delegate.requiresReferer
    override suspend fun getUrl(
        url: String,
        referer: String?,
        subtitleCallback: (com.lagradost.cloudstream3.SubtitleFile) -> Unit,
        callback: (com.lagradost.cloudstream3.utils.ExtractorLink) -> Unit
    ) {
        delegate.getUrl(url, referer, { subtitleCallback(it.toLagradostSubtitleFile()) }, { callback(it.toLagradostExtractorLink()) })
    }
}

open class DoodYtExtractor : ExtractorApi() {
    private val delegate = com.seoulentertainment.app.extractors.DoodYtExtractor()
    override val name: String get() = delegate.name
    override val mainUrl: String get() = delegate.mainUrl
    override val requiresReferer: Boolean get() = delegate.requiresReferer
    override suspend fun getUrl(
        url: String,
        referer: String?,
        subtitleCallback: (com.lagradost.cloudstream3.SubtitleFile) -> Unit,
        callback: (com.lagradost.cloudstream3.utils.ExtractorLink) -> Unit
    ) {
        delegate.getUrl(url, referer, { subtitleCallback(it.toLagradostSubtitleFile()) }, { callback(it.toLagradostExtractorLink()) })
    }
}

open class EmturbovidExtractor : ExtractorApi() {
    private val delegate = com.seoulentertainment.app.extractors.EmturbovidExtractor()
    override val name: String get() = delegate.name
    override val mainUrl: String get() = delegate.mainUrl
    override val requiresReferer: Boolean get() = delegate.requiresReferer
    override suspend fun getUrl(
        url: String,
        referer: String?,
        subtitleCallback: (com.lagradost.cloudstream3.SubtitleFile) -> Unit,
        callback: (com.lagradost.cloudstream3.utils.ExtractorLink) -> Unit
    ) {
        delegate.getUrl(url, referer, { subtitleCallback(it.toLagradostSubtitleFile()) }, { callback(it.toLagradostExtractorLink()) })
    }
}

open class FilemoonV2 : ExtractorApi() {
    private val delegate = com.seoulentertainment.app.extractors.FilemoonV2()
    override val name: String get() = delegate.name
    override val mainUrl: String get() = delegate.mainUrl
    override val requiresReferer: Boolean get() = delegate.requiresReferer
    override suspend fun getUrl(
        url: String,
        referer: String?,
        subtitleCallback: (com.lagradost.cloudstream3.SubtitleFile) -> Unit,
        callback: (com.lagradost.cloudstream3.utils.ExtractorLink) -> Unit
    ) {
        delegate.getUrl(url, referer, { subtitleCallback(it.toLagradostSubtitleFile()) }, { callback(it.toLagradostExtractorLink()) })
    }
}

open class GDMirrorbot : ExtractorApi() {
    private val delegate = com.seoulentertainment.app.extractors.GDMirrorbot()
    override val name: String get() = delegate.name
    override val mainUrl: String get() = delegate.mainUrl
    override val requiresReferer: Boolean get() = delegate.requiresReferer
    override suspend fun getUrl(
        url: String,
        referer: String?,
        subtitleCallback: (com.lagradost.cloudstream3.SubtitleFile) -> Unit,
        callback: (com.lagradost.cloudstream3.utils.ExtractorLink) -> Unit
    ) {
        delegate.getUrl(url, referer, { subtitleCallback(it.toLagradostSubtitleFile()) }, { callback(it.toLagradostExtractorLink()) })
    }
}

open class Geodailymotion : ExtractorApi() {
    private val delegate = com.seoulentertainment.app.extractors.Geodailymotion()
    override val name: String get() = delegate.name
    override val mainUrl: String get() = delegate.mainUrl
    override val requiresReferer: Boolean get() = delegate.requiresReferer
    override suspend fun getUrl(
        url: String,
        referer: String?,
        subtitleCallback: (com.lagradost.cloudstream3.SubtitleFile) -> Unit,
        callback: (com.lagradost.cloudstream3.utils.ExtractorLink) -> Unit
    ) {
        delegate.getUrl(url, referer, { subtitleCallback(it.toLagradostSubtitleFile()) }, { callback(it.toLagradostExtractorLink()) })
    }
}

open class Jeniusplay : ExtractorApi() {
    private val delegate = com.seoulentertainment.app.extractors.Jeniusplay()
    override val name: String get() = delegate.name
    override val mainUrl: String get() = delegate.mainUrl
    override val requiresReferer: Boolean get() = delegate.requiresReferer
    override suspend fun getUrl(
        url: String,
        referer: String?,
        subtitleCallback: (com.lagradost.cloudstream3.SubtitleFile) -> Unit,
        callback: (com.lagradost.cloudstream3.utils.ExtractorLink) -> Unit
    ) {
        delegate.getUrl(url, referer, { subtitleCallback(it.toLagradostSubtitleFile()) }, { callback(it.toLagradostExtractorLink()) })
    }
}

open class Krakenfiles : ExtractorApi() {
    private val delegate = com.seoulentertainment.app.extractors.Krakenfiles()
    override val name: String get() = delegate.name
    override val mainUrl: String get() = delegate.mainUrl
    override val requiresReferer: Boolean get() = delegate.requiresReferer
    override suspend fun getUrl(
        url: String,
        referer: String?,
        subtitleCallback: (com.lagradost.cloudstream3.SubtitleFile) -> Unit,
        callback: (com.lagradost.cloudstream3.utils.ExtractorLink) -> Unit
    ) {
        delegate.getUrl(url, referer, { subtitleCallback(it.toLagradostSubtitleFile()) }, { callback(it.toLagradostExtractorLink()) })
    }
}

open class LuluStream : ExtractorApi() {
    private val delegate = com.seoulentertainment.app.extractors.LuluStream()
    override val name: String get() = delegate.name
    override val mainUrl: String get() = delegate.mainUrl
    override val requiresReferer: Boolean get() = delegate.requiresReferer
    override suspend fun getUrl(
        url: String,
        referer: String?,
        subtitleCallback: (com.lagradost.cloudstream3.SubtitleFile) -> Unit,
        callback: (com.lagradost.cloudstream3.utils.ExtractorLink) -> Unit
    ) {
        delegate.getUrl(url, referer, { subtitleCallback(it.toLagradostSubtitleFile()) }, { callback(it.toLagradostExtractorLink()) })
    }
}

open class Mediafire : ExtractorApi() {
    private val delegate = com.seoulentertainment.app.extractors.Mediafire()
    override val name: String get() = delegate.name
    override val mainUrl: String get() = delegate.mainUrl
    override val requiresReferer: Boolean get() = delegate.requiresReferer
    override suspend fun getUrl(
        url: String,
        referer: String?,
        subtitleCallback: (com.lagradost.cloudstream3.SubtitleFile) -> Unit,
        callback: (com.lagradost.cloudstream3.utils.ExtractorLink) -> Unit
    ) {
        delegate.getUrl(url, referer, { subtitleCallback(it.toLagradostSubtitleFile()) }, { callback(it.toLagradostExtractorLink()) })
    }
}

open class Mp4Upload : ExtractorApi() {
    private val delegate = com.seoulentertainment.app.extractors.Mp4Upload()
    override val name: String get() = delegate.name
    override val mainUrl: String get() = delegate.mainUrl
    override val requiresReferer: Boolean get() = delegate.requiresReferer
    override suspend fun getUrl(
        url: String,
        referer: String?,
        subtitleCallback: (com.lagradost.cloudstream3.SubtitleFile) -> Unit,
        callback: (com.lagradost.cloudstream3.utils.ExtractorLink) -> Unit
    ) {
        delegate.getUrl(url, referer, { subtitleCallback(it.toLagradostSubtitleFile()) }, { callback(it.toLagradostExtractorLink()) })
    }
}

open class OkRuHTTP : ExtractorApi() {
    private val delegate = com.seoulentertainment.app.extractors.OkRuHTTP()
    override val name: String get() = delegate.name
    override val mainUrl: String get() = delegate.mainUrl
    override val requiresReferer: Boolean get() = delegate.requiresReferer
    override suspend fun getUrl(
        url: String,
        referer: String?,
        subtitleCallback: (com.lagradost.cloudstream3.SubtitleFile) -> Unit,
        callback: (com.lagradost.cloudstream3.utils.ExtractorLink) -> Unit
    ) {
        delegate.getUrl(url, referer, { subtitleCallback(it.toLagradostSubtitleFile()) }, { callback(it.toLagradostExtractorLink()) })
    }
}

open class Streamlare : ExtractorApi() {
    private val delegate = com.seoulentertainment.app.extractors.Streamlare()
    override val name: String get() = delegate.name
    override val mainUrl: String get() = delegate.mainUrl
    override val requiresReferer: Boolean get() = delegate.requiresReferer
    override suspend fun getUrl(
        url: String,
        referer: String?,
        subtitleCallback: (com.lagradost.cloudstream3.SubtitleFile) -> Unit,
        callback: (com.lagradost.cloudstream3.utils.ExtractorLink) -> Unit
    ) {
        delegate.getUrl(url, referer, { subtitleCallback(it.toLagradostSubtitleFile()) }, { callback(it.toLagradostExtractorLink()) })
    }
}

open class StreamSB : ExtractorApi() {
    private val delegate = com.seoulentertainment.app.extractors.StreamSB()
    override val name: String get() = delegate.name
    override val mainUrl: String get() = delegate.mainUrl
    override val requiresReferer: Boolean get() = delegate.requiresReferer
    override suspend fun getUrl(
        url: String,
        referer: String?,
        subtitleCallback: (com.lagradost.cloudstream3.SubtitleFile) -> Unit,
        callback: (com.lagradost.cloudstream3.utils.ExtractorLink) -> Unit
    ) {
        delegate.getUrl(url, referer, { subtitleCallback(it.toLagradostSubtitleFile()) }, { callback(it.toLagradostExtractorLink()) })
    }
}

open class StreamSB8 : ExtractorApi() {
    private val delegate = com.seoulentertainment.app.extractors.StreamSB8()
    override val name: String get() = delegate.name
    override val mainUrl: String get() = delegate.mainUrl
    override val requiresReferer: Boolean get() = delegate.requiresReferer
    override suspend fun getUrl(
        url: String,
        referer: String?,
        subtitleCallback: (com.lagradost.cloudstream3.SubtitleFile) -> Unit,
        callback: (com.lagradost.cloudstream3.utils.ExtractorLink) -> Unit
    ) {
        delegate.getUrl(url, referer, { subtitleCallback(it.toLagradostSubtitleFile()) }, { callback(it.toLagradostExtractorLink()) })
    }
}

open class Streamwish2 : ExtractorApi() {
    private val delegate = com.seoulentertainment.app.extractors.Streamwish2()
    override val name: String get() = delegate.name
    override val mainUrl: String get() = delegate.mainUrl
    override val requiresReferer: Boolean get() = delegate.requiresReferer
    override suspend fun getUrl(
        url: String,
        referer: String?,
        subtitleCallback: (com.lagradost.cloudstream3.SubtitleFile) -> Unit,
        callback: (com.lagradost.cloudstream3.utils.ExtractorLink) -> Unit
    ) {
        delegate.getUrl(url, referer, { subtitleCallback(it.toLagradostSubtitleFile()) }, { callback(it.toLagradostExtractorLink()) })
    }
}

open class Upstream : ExtractorApi() {
    private val delegate = com.seoulentertainment.app.extractors.Upstream()
    override val name: String get() = delegate.name
    override val mainUrl: String get() = delegate.mainUrl
    override val requiresReferer: Boolean get() = delegate.requiresReferer
    override suspend fun getUrl(
        url: String,
        referer: String?,
        subtitleCallback: (com.lagradost.cloudstream3.SubtitleFile) -> Unit,
        callback: (com.lagradost.cloudstream3.utils.ExtractorLink) -> Unit
    ) {
        delegate.getUrl(url, referer, { subtitleCallback(it.toLagradostSubtitleFile()) }, { callback(it.toLagradostExtractorLink()) })
    }
}

open class VidhideExtractor : ExtractorApi() {
    private val delegate = com.seoulentertainment.app.extractors.VidhideExtractor()
    override val name: String get() = delegate.name
    override val mainUrl: String get() = delegate.mainUrl
    override val requiresReferer: Boolean get() = delegate.requiresReferer
    override suspend fun getUrl(
        url: String,
        referer: String?,
        subtitleCallback: (com.lagradost.cloudstream3.SubtitleFile) -> Unit,
        callback: (com.lagradost.cloudstream3.utils.ExtractorLink) -> Unit
    ) {
        delegate.getUrl(url, referer, { subtitleCallback(it.toLagradostSubtitleFile()) }, { callback(it.toLagradostExtractorLink()) })
    }
}

open class VidHidePro : ExtractorApi() {
    private val delegate = com.seoulentertainment.app.extractors.VidHidePro()
    override val name: String get() = delegate.name
    override val mainUrl: String get() = delegate.mainUrl
    override val requiresReferer: Boolean get() = delegate.requiresReferer
    override suspend fun getUrl(
        url: String,
        referer: String?,
        subtitleCallback: (com.lagradost.cloudstream3.SubtitleFile) -> Unit,
        callback: (com.lagradost.cloudstream3.utils.ExtractorLink) -> Unit
    ) {
        delegate.getUrl(url, referer, { subtitleCallback(it.toLagradostSubtitleFile()) }, { callback(it.toLagradostExtractorLink()) })
    }
}

open class VidHidePro3 : ExtractorApi() {
    private val delegate = com.seoulentertainment.app.extractors.VidHidePro3()
    override val name: String get() = delegate.name
    override val mainUrl: String get() = delegate.mainUrl
    override val requiresReferer: Boolean get() = delegate.requiresReferer
    override suspend fun getUrl(
        url: String,
        referer: String?,
        subtitleCallback: (com.lagradost.cloudstream3.SubtitleFile) -> Unit,
        callback: (com.lagradost.cloudstream3.utils.ExtractorLink) -> Unit
    ) {
        delegate.getUrl(url, referer, { subtitleCallback(it.toLagradostSubtitleFile()) }, { callback(it.toLagradostExtractorLink()) })
    }
}

open class VidHidePro5 : ExtractorApi() {
    private val delegate = com.seoulentertainment.app.extractors.VidHidePro5()
    override val name: String get() = delegate.name
    override val mainUrl: String get() = delegate.mainUrl
    override val requiresReferer: Boolean get() = delegate.requiresReferer
    override suspend fun getUrl(
        url: String,
        referer: String?,
        subtitleCallback: (com.lagradost.cloudstream3.SubtitleFile) -> Unit,
        callback: (com.lagradost.cloudstream3.utils.ExtractorLink) -> Unit
    ) {
        delegate.getUrl(url, referer, { subtitleCallback(it.toLagradostSubtitleFile()) }, { callback(it.toLagradostExtractorLink()) })
    }
}

open class VidHidePro6 : ExtractorApi() {
    private val delegate = com.seoulentertainment.app.extractors.VidHidePro6()
    override val name: String get() = delegate.name
    override val mainUrl: String get() = delegate.mainUrl
    override val requiresReferer: Boolean get() = delegate.requiresReferer
    override suspend fun getUrl(
        url: String,
        referer: String?,
        subtitleCallback: (com.lagradost.cloudstream3.SubtitleFile) -> Unit,
        callback: (com.lagradost.cloudstream3.utils.ExtractorLink) -> Unit
    ) {
        delegate.getUrl(url, referer, { subtitleCallback(it.toLagradostSubtitleFile()) }, { callback(it.toLagradostExtractorLink()) })
    }
}

open class Vidmoly : ExtractorApi() {
    private val delegate = com.seoulentertainment.app.extractors.Vidmoly()
    override val name: String get() = delegate.name
    override val mainUrl: String get() = delegate.mainUrl
    override val requiresReferer: Boolean get() = delegate.requiresReferer
    override suspend fun getUrl(
        url: String,
        referer: String?,
        subtitleCallback: (com.lagradost.cloudstream3.SubtitleFile) -> Unit,
        callback: (com.lagradost.cloudstream3.utils.ExtractorLink) -> Unit
    ) {
        delegate.getUrl(url, referer, { subtitleCallback(it.toLagradostSubtitleFile()) }, { callback(it.toLagradostExtractorLink()) })
    }
}

open class Vidmolyme : ExtractorApi() {
    private val delegate = com.seoulentertainment.app.extractors.Vidmolyme()
    override val name: String get() = delegate.name
    override val mainUrl: String get() = delegate.mainUrl
    override val requiresReferer: Boolean get() = delegate.requiresReferer
    override suspend fun getUrl(
        url: String,
        referer: String?,
        subtitleCallback: (com.lagradost.cloudstream3.SubtitleFile) -> Unit,
        callback: (com.lagradost.cloudstream3.utils.ExtractorLink) -> Unit
    ) {
        delegate.getUrl(url, referer, { subtitleCallback(it.toLagradostSubtitleFile()) }, { callback(it.toLagradostExtractorLink()) })
    }
}

open class VidStack : ExtractorApi() {
    private val delegate = com.seoulentertainment.app.extractors.VidStack()
    override val name: String get() = delegate.name
    override val mainUrl: String get() = delegate.mainUrl
    override val requiresReferer: Boolean get() = delegate.requiresReferer
    override suspend fun getUrl(
        url: String,
        referer: String?,
        subtitleCallback: (com.lagradost.cloudstream3.SubtitleFile) -> Unit,
        callback: (com.lagradost.cloudstream3.utils.ExtractorLink) -> Unit
    ) {
        delegate.getUrl(url, referer, { subtitleCallback(it.toLagradostSubtitleFile()) }, { callback(it.toLagradostExtractorLink()) })
    }
}

open class Vtbe : ExtractorApi() {
    private val delegate = com.seoulentertainment.app.extractors.Vtbe()
    override val name: String get() = delegate.name
    override val mainUrl: String get() = delegate.mainUrl
    override val requiresReferer: Boolean get() = delegate.requiresReferer
    override suspend fun getUrl(
        url: String,
        referer: String?,
        subtitleCallback: (com.lagradost.cloudstream3.SubtitleFile) -> Unit,
        callback: (com.lagradost.cloudstream3.utils.ExtractorLink) -> Unit
    ) {
        delegate.getUrl(url, referer, { subtitleCallback(it.toLagradostSubtitleFile()) }, { callback(it.toLagradostExtractorLink()) })
    }
}

open class XStreamCdn : ExtractorApi() {
    private val delegate = com.seoulentertainment.app.extractors.XStreamCdn()
    override val name: String get() = delegate.name
    override val mainUrl: String get() = delegate.mainUrl
    override val requiresReferer: Boolean get() = delegate.requiresReferer
    override suspend fun getUrl(
        url: String,
        referer: String?,
        subtitleCallback: (com.lagradost.cloudstream3.SubtitleFile) -> Unit,
        callback: (com.lagradost.cloudstream3.utils.ExtractorLink) -> Unit
    ) {
        delegate.getUrl(url, referer, { subtitleCallback(it.toLagradostSubtitleFile()) }, { callback(it.toLagradostExtractorLink()) })
    }
}

