package com.lagradost.cloudstream3.extractors

import com.lagradost.cloudstream3.utils.ExtractorApi
import com.seoulentertainment.app.SubtitleFile
import com.seoulentertainment.app.utils.ExtractorLink

open class YoutubeExtractor : ExtractorApi() {
    private val delegate = com.seoulentertainment.app.extractors.YoutubeExtractor()
    override val name: String get() = delegate.name
    override val mainUrl: String get() = delegate.mainUrl
    override val requiresReferer: Boolean get() = delegate.requiresReferer
    override suspend fun getUrl(url: String, referer: String?, subtitleCallback: (SubtitleFile) -> Unit, callback: (ExtractorLink) -> Unit) {
        delegate.getUrl(url, referer, subtitleCallback, callback)
    }
}

open class Gofile : ExtractorApi() {
    private val delegate = com.seoulentertainment.app.extractors.Gofile()
    override val name: String get() = delegate.name
    override val mainUrl: String get() = delegate.mainUrl
    override val requiresReferer: Boolean get() = delegate.requiresReferer
    override suspend fun getUrl(url: String, referer: String?, subtitleCallback: (SubtitleFile) -> Unit, callback: (ExtractorLink) -> Unit) {
        delegate.getUrl(url, referer, subtitleCallback, callback)
    }
}

open class FileMoon : ExtractorApi() {
    private val delegate = com.seoulentertainment.app.extractors.FileMoon()
    override val name: String get() = delegate.name
    override val mainUrl: String get() = delegate.mainUrl
    override val requiresReferer: Boolean get() = delegate.requiresReferer
    override suspend fun getUrl(url: String, referer: String?, subtitleCallback: (SubtitleFile) -> Unit, callback: (ExtractorLink) -> Unit) {
        delegate.getUrl(url, referer, subtitleCallback, callback)
    }
}

open class OkRuSSL : ExtractorApi() {
    private val delegate = com.seoulentertainment.app.extractors.OkRuSSL()
    override val name: String get() = delegate.name
    override val mainUrl: String get() = delegate.mainUrl
    override val requiresReferer: Boolean get() = delegate.requiresReferer
    override suspend fun getUrl(url: String, referer: String?, subtitleCallback: (SubtitleFile) -> Unit, callback: (ExtractorLink) -> Unit) {
        delegate.getUrl(url, referer, subtitleCallback, callback)
    }
}

open class PixelDrain : ExtractorApi() {
    private val delegate = com.seoulentertainment.app.extractors.PixelDrain()
    override val name: String get() = delegate.name
    override val mainUrl: String get() = delegate.mainUrl
    override val requiresReferer: Boolean get() = delegate.requiresReferer
    override suspend fun getUrl(url: String, referer: String?, subtitleCallback: (SubtitleFile) -> Unit, callback: (ExtractorLink) -> Unit) {
        delegate.getUrl(url, referer, subtitleCallback, callback)
    }
}

open class Voe : ExtractorApi() {
    private val delegate = com.seoulentertainment.app.extractors.Voe()
    override val name: String get() = delegate.name
    override val mainUrl: String get() = delegate.mainUrl
    override val requiresReferer: Boolean get() = delegate.requiresReferer
    override suspend fun getUrl(url: String, referer: String?, subtitleCallback: (SubtitleFile) -> Unit, callback: (ExtractorLink) -> Unit) {
        delegate.getUrl(url, referer, subtitleCallback, callback)
    }
}

open class Filesim : ExtractorApi() {
    private val delegate = com.seoulentertainment.app.extractors.Filesim()
    override val name: String get() = delegate.name
    override val mainUrl: String get() = delegate.mainUrl
    override val requiresReferer: Boolean get() = delegate.requiresReferer
    override suspend fun getUrl(url: String, referer: String?, subtitleCallback: (SubtitleFile) -> Unit, callback: (ExtractorLink) -> Unit) {
        delegate.getUrl(url, referer, subtitleCallback, callback)
    }
}

open class DoodLaExtractor : ExtractorApi() {
    private val delegate = com.seoulentertainment.app.extractors.DoodLaExtractor()
    override val name: String get() = delegate.name
    override val mainUrl: String get() = delegate.mainUrl
    override val requiresReferer: Boolean get() = delegate.requiresReferer
    override suspend fun getUrl(url: String, referer: String?, subtitleCallback: (SubtitleFile) -> Unit, callback: (ExtractorLink) -> Unit) {
        delegate.getUrl(url, referer, subtitleCallback, callback)
    }
}

open class DoodExtractor : DoodLaExtractor()

open class MixDrop : ExtractorApi() {
    private val delegate = com.seoulentertainment.app.extractors.MixDrop()
    override val name: String get() = delegate.name
    override val mainUrl: String get() = delegate.mainUrl
    override val requiresReferer: Boolean get() = delegate.requiresReferer
    override suspend fun getUrl(url: String, referer: String?, subtitleCallback: (SubtitleFile) -> Unit, callback: (ExtractorLink) -> Unit) {
        delegate.getUrl(url, referer, subtitleCallback, callback)
    }
}

open class StreamTape : ExtractorApi() {
    private val delegate = com.seoulentertainment.app.extractors.StreamTape()
    override val name: String get() = delegate.name
    override val mainUrl: String get() = delegate.mainUrl
    override val requiresReferer: Boolean get() = delegate.requiresReferer
    override suspend fun getUrl(url: String, referer: String?, subtitleCallback: (SubtitleFile) -> Unit, callback: (ExtractorLink) -> Unit) {
        delegate.getUrl(url, referer, subtitleCallback, callback)
    }
}

open class StreamWishExtractor : ExtractorApi() {
    private val delegate = com.seoulentertainment.app.extractors.StreamWishExtractor()
    override val name: String get() = delegate.name
    override val mainUrl: String get() = delegate.mainUrl
    override val requiresReferer: Boolean get() = delegate.requiresReferer
    override suspend fun getUrl(url: String, referer: String?, subtitleCallback: (SubtitleFile) -> Unit, callback: (ExtractorLink) -> Unit) {
        delegate.getUrl(url, referer, subtitleCallback, callback)
    }
}

