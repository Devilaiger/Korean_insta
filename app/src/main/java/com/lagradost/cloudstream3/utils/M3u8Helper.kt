package com.lagradost.cloudstream3.utils

import com.seoulentertainment.app.utils.M3u8Helper as BaseM3u8Helper
import com.lagradost.cloudstream3.utils.ExtractorLink as LegacyExtractorLink
import com.lagradost.cloudstream3.utils.toLagradostExtractorLinkType

class M3u8Helper {
    companion object {
        suspend fun generateM3u8(
            source: String,
            streamUrl: String,
            referer: String,
            quality: Int? = null,
            headers: Map<String, String> = mapOf(),
            name: String = source
        ): List<LegacyExtractorLink> {
            val hostLinks = BaseM3u8Helper.generateM3u8(source, streamUrl, referer, quality, headers, name)
            return hostLinks.map { hostLink ->
                LegacyExtractorLink(
                    source = hostLink.source,
                    name = hostLink.name,
                    url = hostLink.url,
                    referer = hostLink.referer,
                    quality = hostLink.quality,
                    headers = hostLink.headers,
                    extractorData = hostLink.extractorData,
                    type = hostLink.type?.toLagradostExtractorLinkType()
                )
            }
        }
    }

    data class M3u8Stream(
        val streamUrl: String,
        val quality: Int? = null,
        val headers: Map<String, String> = mapOf()
    ) {
        fun toBaseM3u8Stream(): BaseM3u8Helper.M3u8Stream {
            return BaseM3u8Helper.M3u8Stream(streamUrl, quality, headers)
        }
    }

    private val base = BaseM3u8Helper()

    suspend fun m3u8Generation(m3u8: M3u8Stream, returnThis: Boolean? = true): List<M3u8Stream> {
        val baseStream = m3u8.toBaseM3u8Stream()
        val results = base.m3u8Generation(baseStream, returnThis)
        return results.map { stream ->
            M3u8Stream(
                streamUrl = stream.streamUrl,
                quality = stream.quality,
                headers = stream.headers
            )
        }
    }
}
