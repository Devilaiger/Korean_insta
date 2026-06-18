package com.seoulentertainment.app.actions.temp

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.core.net.toUri
import com.seoulentertainment.app.actions.OpenInAppAction
import com.seoulentertainment.app.ui.result.LinkLoadingResult
import com.seoulentertainment.app.ui.result.ResultEpisode
import com.seoulentertainment.app.utils.ExtractorLinkType
import com.seoulentertainment.app.utils.txt

open class IDMPackage(
    appName: String = "1DM",
    packageName: String = "idm.internet.download.manager"
) : OpenInAppAction(
    appName = txt(appName),
    packageName = packageName
) {
    override val sourceTypes: Set<ExtractorLinkType> = ExtractorLinkType.entries.toSet()
    override val isPlayer = false
    override val isDownloader = true
    override val oneSource: Boolean = true

    override suspend fun putExtra(
        context: Context,
        intent: Intent,
        video: ResultEpisode,
        result: LinkLoadingResult,
        index: Int?
    ) {
        val link = result.links[index!!]
        intent.data = link.url.toUri()
        
        // Pass title/filename
        intent.putExtra("extra_filename", video.name ?: "Video")
        
        // Pass custom headers to 1DM
        val headersBundle = Bundle()
        link.headers.forEach { (k, v) ->
            headersBundle.putString(k, v)
        }
        intent.putExtra("extra_headers", headersBundle)
        intent.putExtra("android.media.intent.extra.HTTP_HEADERS", headersBundle)
    }

    override fun onResult(activity: Activity, intent: Intent?) = Unit
}

class IDMPlusPackage : IDMPackage("1DM+", "idm.internet.download.manager.plus")
