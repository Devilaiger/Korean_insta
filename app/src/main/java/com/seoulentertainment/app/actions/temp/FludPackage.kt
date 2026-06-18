package com.seoulentertainment.app.actions.temp

import android.app.Activity
import android.content.Context
import android.content.Intent
import androidx.core.net.toUri
import com.seoulentertainment.app.actions.OpenInAppAction
import com.seoulentertainment.app.ui.result.LinkLoadingResult
import com.seoulentertainment.app.ui.result.ResultEpisode
import com.seoulentertainment.app.utils.ExtractorLinkType
import com.seoulentertainment.app.utils.txt

/** https://play.google.com/store/apps/details?id=com.delphicoder.flud */
class FludPackage : OpenInAppAction(
    appName = txt("Flud"),
    packageName = "com.delphicoder.flud"
) {
    // Only torrents are supported by the app
    override val sourceTypes: Set<ExtractorLinkType> =
        setOf(ExtractorLinkType.MAGNET, ExtractorLinkType.TORRENT)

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
        intent.data = result.links[index!!].url.toUri()
    }

    override fun onResult(activity: Activity, intent: Intent?) = Unit
}
