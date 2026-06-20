package com.seoulentertainment.app.ui.search

import android.annotation.SuppressLint
import android.content.Context
import android.content.res.ColorStateList
import android.view.View
import android.widget.ImageView
import android.widget.ProgressBar
import android.widget.TextView
import androidx.cardview.widget.CardView
import androidx.core.view.isVisible
import androidx.palette.graphics.Palette
import androidx.preference.PreferenceManager
import com.seoulentertainment.app.AnimeSearchResponse
import com.seoulentertainment.app.DubStatus
import com.seoulentertainment.app.LiveSearchResponse
import com.seoulentertainment.app.R
import com.seoulentertainment.app.SearchQuality
import com.seoulentertainment.app.SearchResponse
import com.seoulentertainment.app.TvType
import com.seoulentertainment.app.isMovieType
import com.seoulentertainment.app.syncproviders.SyncAPI
import com.seoulentertainment.app.ui.settings.Globals.TV
import com.seoulentertainment.app.ui.settings.Globals.isLayout
import com.seoulentertainment.app.utils.AppContextUtils.getNameFull
import com.seoulentertainment.app.utils.AppContextUtils.getShortSeasonText
import com.seoulentertainment.app.utils.DataStoreHelper
import com.seoulentertainment.app.utils.DataStoreHelper.fixVisual
import com.seoulentertainment.app.utils.ImageLoader.loadImage
import com.seoulentertainment.app.utils.SubtitleHelper
import com.seoulentertainment.app.utils.UIHelper.colorFromAttribute
import com.seoulentertainment.app.utils.getImageFromDrawable

object SearchResultBuilder {
    private val showCache: MutableMap<String, Boolean> = mutableMapOf()

    private fun getCardTypeName(card: SearchResponse): String? {
        return try {
            val typeObj = card.javaClass.getMethod("getType").invoke(card)
            typeObj?.javaClass?.getMethod("name")?.invoke(typeObj) as? String
        } catch (e: Exception) {
            try {
                val typeField = card.javaClass.getDeclaredField("type")
                typeField.isAccessible = true
                val typeObj = typeField.get(card)
                typeObj?.javaClass?.getMethod("name")?.invoke(typeObj) as? String
            } catch (e2: Exception) {
                null
            }
        }
    }

    private fun isMovieType(typeName: String?): Boolean {
        return when (typeName) {
            "AnimeMovie", "Live", "Movie", "Torrent", "Video" -> true
            else -> false
        }
    }

    fun parseAudioAndQuality(card: SearchResponse): Pair<String?, SearchQuality?> {
        val name = card.name
        val lower = name.lowercase()
        var audio = when {
            lower.contains("dual audio") || lower.contains("dual") || lower.contains("hindi+english") || lower.contains("hindi + english") -> "dual"
            lower.contains("multi audio") || lower.contains("multi") || lower.contains("multiaudio") -> "multi"
            lower.contains("hindi") || lower.contains("hin") -> "hin"
            lower.contains("english") || lower.contains("eng") -> "eng"
            lower.contains("korean") || lower.contains("kor") -> "kor"
            lower.contains("tamil") || lower.contains("tam") -> "tam"
            lower.contains("telugu") || lower.contains("tel") -> "tel"
            lower.contains("japanese") || lower.contains("jap") -> "jap"
            lower.contains("chinese") || lower.contains("chi") -> "chi"
            else -> null
        }

        if (audio == null) {
            val typeName = getCardTypeName(card)
            // Default based on type/provider/context
            val isChinese = lower.contains("chinese") || lower.contains("china") || lower.contains("cdrama") || lower.contains("c-drama")
            val isJapanese = lower.contains("japanese") || lower.contains("japan") || lower.contains("jdrama") || lower.contains("j-drama") || typeName == "Anime" || typeName == "AnimeMovie" || typeName == "OVA"
            val isThai = lower.contains("thai") || lower.contains("thailand")
            val isKorean = lower.contains("korean") || lower.contains("kor") || lower.contains("k-drama") || lower.contains("kdrama") || typeName == "AsianDrama" || card.apiName.contains("kisskh", ignoreCase = true) || card.apiName.contains("seoul", ignoreCase = true)

            audio = when {
                isChinese -> "chi"
                isJapanese -> "jap"
                isThai -> "tha"
                isKorean -> "kor"
                typeName == "Anime" || typeName == "AnimeMovie" || typeName == "OVA" -> "jap"
                typeName == "AsianDrama" || card.apiName.contains("kisskh", ignoreCase = true) -> "kor"
                else -> null
            }
        }

        val quality = when {
            lower.contains("2160p") || lower.contains("4k") || lower.contains("uhd") -> SearchQuality.FourK
            lower.contains("1080p") || lower.contains("fhd") -> SearchQuality.HD
            lower.contains("720p") || lower.contains("hd") -> SearchQuality.HD
            lower.contains("web-dl") || lower.contains("webdl") || lower.contains("webrip") -> SearchQuality.WebRip
            lower.contains("cam") || lower.contains("rip") -> SearchQuality.Cam
            else -> null
        }
        return Pair(audio, quality)
    }

    fun updateCache(context: Context?) {
        if (context == null) return
        val settingsManager = PreferenceManager.getDefaultSharedPreferences(context)

        for (k in context.resources.getStringArray(R.array.poster_ui_options_values)) {
            showCache[k] = settingsManager.getBoolean(k, showCache[k] ?: true)
        }
    }

    fun cleanTitle(name: String): String {
        var cleaned = name
        
        // 1. Extract year in brackets/parentheses if present (e.g. (2008) or [2008])
        val yearRegex = """\s*[(\[]\s*(19\d{2}|20\d{2})\s*[)\]]""".toRegex()
        val yearMatch = yearRegex.find(cleaned)
        val extractedYear = yearMatch?.groupValues?.get(1)
        if (extractedYear != null) {
            cleaned = cleaned.replace(yearRegex, "")
        }
        
        // 2. Remove "Download" prefix (case-insensitive, optional trailing space, dash, colon, etc.)
        cleaned = cleaned.replace(Regex("""^Download\b\s*[-:|/]?\s*""", RegexOption.IGNORE_CASE), "")
        
        // 3. Remove Season patterns like "(Season X & Y)", "Season X", "S1", "S01-S02", "Season X to Y"
        cleaned = cleaned.replace(Regex("""\s*[(\[]?\b(?:Season|S)\s*\d+(?:\s*(?:&|and|to|-)\s*(?:Season|S)?\s*\d+)*[)\]]?""", RegexOption.IGNORE_CASE), "")

        // 4. Remove parenthesized/bracketed metadata (e.g. [Hindi Dubbed], (1080p), etc.)
        val metaKeywordsPattern = """\s*[(\[][^\])]*(?:1080p|720p|480p|4k|2160p|uhd|fhd|hd|sd|cam|rip|bluray|blu-ray|brrip|hdrip|webrip|dvdrip|hindi|english|korean|japanese|chinese|tamil|telugu|dual|multi|dub|sub|eng|hin|kor|jap|chi|tha|org)[^\])]*[)\]]""".toRegex(RegexOption.IGNORE_CASE)
        cleaned = metaKeywordsPattern.replace(cleaned, "")
        
        // 5. Remove loose metadata words outside brackets
        val qualityRangePattern = """\b(?:480p|720p|1080p|2160p|4k|uhd|fhd|hd|sd)\s*(?:&|and|or|,|\+)?\s*(?:480p|720p|1080p|2160p|4k|uhd|fhd|hd|sd)*\b""".toRegex(RegexOption.IGNORE_CASE)
        cleaned = qualityRangePattern.replace(cleaned, "")
        
        val formatPattern = """\b(?:web-dl|webdl|bluray|blu-ray|brrip|hdrip|webrip|dvdrip|nf|amzn|dsnp|hmax)\b""".toRegex(RegexOption.IGNORE_CASE)
        cleaned = formatPattern.replace(cleaned, "")
        
        val audioPattern = """\b(?:hindi|org|dubbed|dub|subbed|sub|dual|multi|audio|english|eng|korean|kor|japanese|jap|chinese|chi|tamil|telugu|malayalam|bengali|marathi|bhojpuri|punjabi|gujarati|spanish|french)\b""".toRegex(RegexOption.IGNORE_CASE)
        cleaned = audioPattern.replace(cleaned, "")
        
        cleaned = cleaned.replace(Regex("""\b(?:c-drama|cdrama|j-drama|jdrama|k-drama|kdrama)\b""", RegexOption.IGNORE_CASE), "")

        // 6. Clean empty parentheses/brackets
        cleaned = cleaned.replace("()", "").replace("[]", "")

        // 7. Clean up punctuation and spacing
        cleaned = cleaned.replace(Regex("""\s+"""), " ").trim()
        cleaned = cleaned.trimEnd('-', ',', ':', '|', '/', '&')
        cleaned = cleaned.trim()

        // 8. Re-append the extracted year in brackets if we found one
        if (extractedYear != null && cleaned.isNotEmpty()) {
            cleaned = "$cleaned ($extractedYear)"
        }
        
        return if (cleaned.isEmpty()) name else cleaned
    }

    @SuppressLint("StringFormatInvalid")
    fun bind(
        clickCallback: (SearchClickCallback) -> Unit,
        card: SearchResponse,
        position: Int,
        itemView: View,
        nextFocusUp: Int? = null,
        nextFocusDown: Int? = null,
        colorCallback: ((Palette) -> Unit)? = null
    ) {
        val cardView: ImageView = itemView.findViewById(R.id.imageView)
        val cardText: TextView? = itemView.findViewById(R.id.imageText)

        val textIsDub: TextView? = itemView.findViewById(R.id.text_is_dub)
        val textIsSub: TextView? = itemView.findViewById(R.id.text_is_sub)
        val textFlag: TextView? = itemView.findViewById(R.id.text_flag)
        val rating: TextView? = itemView.findViewById(R.id.text_rating)

        val textQuality: TextView? = itemView.findViewById(R.id.text_quality)
        val shadow: View? = itemView.findViewById(R.id.title_shadow)

        val bg: CardView = itemView.findViewById(R.id.background_card)

        val bar: ProgressBar? = itemView.findViewById(R.id.watchProgress)
        val playImg: ImageView? = itemView.findViewById(R.id.search_item_download_play)
        val episodeText: TextView? = itemView.findViewById(R.id.episode_text)
        val watchRemainingText: TextView? = itemView.findViewById(R.id.watch_remaining_text)
        val episodeNameText: TextView? = itemView.findViewById(R.id.episode_name_text)

        // Do logic

        bar?.isVisible = false
        playImg?.isVisible = false
        textIsDub?.isVisible = false
        textIsSub?.isVisible = false
        textFlag?.isVisible = false
        rating?.isVisible = false
        episodeText?.isVisible = false
        watchRemainingText?.isVisible = false
        episodeNameText?.isVisible = false

        val context = itemView.context
        val showSub = showCache[context.getString(R.string.show_sub_key)] ?: true
        val showDub = showCache[context.getString(R.string.show_dub_key)] ?: true
        val showTitle = showCache[context.getString(R.string.show_title_key)] ?: true
        val showEpisodeText = showCache[context.getString(R.string.show_episode_text_key)] ?: true
        val showHd = showCache[context.getString(R.string.show_hd_key)] ?: true
        val showRatingView = showCache[context.getString(R.string.show_rating_key)] ?: true
        if (card is SyncAPI.LibraryItem) {
            val ratingText = card.personalRating?.toStringNull(0.1, 10, 1)
            val showRating = !ratingText.isNullOrBlank()
            rating?.isVisible = showRating
            if (showRating) {
                rating?.text = ratingText
            }
        } else if (showRatingView) {
            val ratingText = card.score?.toStringNull(0.1, 10, 1)
            val showRating = !ratingText.isNullOrBlank()
            rating?.isVisible = showRating
            if (showRating) {
                rating?.text = ratingText
            }
        }

        shadow?.isVisible = showTitle

        val (parsedAudio, _) = parseAudioAndQuality(card)
        val displayQuality = card.quality

        when (displayQuality) {
            SearchQuality.BlueRay -> R.string.quality_blueray
            SearchQuality.Cam -> R.string.quality_cam
            SearchQuality.CamRip -> R.string.quality_cam_rip
            SearchQuality.DVD -> R.string.quality_dvd
            SearchQuality.HD -> R.string.quality_hd
            SearchQuality.HQ -> R.string.quality_hq
            SearchQuality.HdCam -> R.string.quality_cam_hd
            SearchQuality.Telecine -> R.string.quality_tc
            SearchQuality.Telesync -> R.string.quality_ts
            SearchQuality.WorkPrint -> R.string.quality_workprint
            SearchQuality.SD -> R.string.quality_sd
            SearchQuality.FourK -> R.string.quality_4k
            SearchQuality.UHD -> R.string.quality_uhd
            SearchQuality.SDR -> R.string.quality_sdr
            SearchQuality.HDR -> R.string.quality_hdr
            SearchQuality.WebRip -> R.string.quality_webrip
            null -> null
        }?.let { textRes ->
            textQuality?.setText(textRes)
            textQuality?.isVisible = showHd
        } ?: run {
            textQuality?.isVisible = false
        }

        val cleanName = cleanTitle(card.name)
        cardText?.text = cleanName
        cardText?.isVisible = showTitle
        cardView.isVisible = true
        if (!card.posterUrl.isNullOrEmpty()) {
            cardView.loadImage(card.posterUrl, card.posterHeaders) {
                error { getImageFromDrawable(itemView.context, R.drawable.default_cover) }
            }
        } else cardView.loadImage(R.drawable.default_cover)

        fun click(view: View?) {
            clickCallback.invoke(
                SearchClickCallback(
                    if (card is DataStoreHelper.ResumeWatchingResult) SEARCH_ACTION_PLAY_FILE else SEARCH_ACTION_LOAD,
                    view ?: return,
                    position,
                    card
                )
            )
        }

        fun longClick(view: View?) {
            clickCallback.invoke(
                SearchClickCallback(
                    SEARCH_ACTION_SHOW_METADATA,
                    view ?: return,
                    position,
                    card
                )
            )
        }

        fun focus(view: View?, focus: Boolean) {
            if (focus) {
                clickCallback.invoke(
                    SearchClickCallback(
                        SEARCH_ACTION_FOCUSED,
                        view ?: return,
                        position,
                        card
                    )
                )
            }
        }

        bg.isFocusable = false
        bg.isFocusableInTouchMode = false
        if (!isLayout(TV)) {
            bg.setOnClickListener {
                click(it)
            }
            bg.setOnLongClickListener {
                longClick(it)
                return@setOnLongClickListener true
            }
        }
        //
        //
        //

        itemView.setOnClickListener {
            click(it)
        }
        if (nextFocusUp != null) {
            itemView.nextFocusUpId = nextFocusUp
        }

        if (nextFocusDown != null) {
            itemView.nextFocusDownId = nextFocusDown
        }

        /*when (nextFocusBehavior) {
            true -> itemView.nextFocusLeftId = bg.id
            false -> itemView.nextFocusRightId = bg.id
            null -> {
                bg.nextFocusRightId = -1
                bg.nextFocusLeftId = -1
            }
        }*/

        /*if (nextFocusUp != null) {
            bg.nextFocusUpId = nextFocusUp
        }

        if (nextFocusDown != null) {
            bg.nextFocusDownId = nextFocusDown
        }

        */

        if (isLayout(TV)) {
            // bg.isFocusable = true
            // bg.isFocusableInTouchMode = true
            // bg.touchscreenBlocksFocus = false
            itemView.isFocusableInTouchMode = true
            itemView.isFocusable = true
        }

        /**/

        itemView.setOnLongClickListener {
            longClick(it)
            return@setOnLongClickListener true
        }

        /*bg.setOnFocusChangeListener { view, b ->
            focus(view, b)
        }*/

        itemView.setOnFocusChangeListener { view, b ->
            focus(view, b)
        }

        if (parsedAudio != null && card !is AnimeSearchResponse) {
            textIsDub?.apply {
                text = parsedAudio.uppercase()
                isVisible = showDub
            }
        }

        when (card) {
            is LiveSearchResponse -> {
                SubtitleHelper.getFlagFromIso(card.lang)?.let { flagEmoji ->
                    textFlag?.apply {
                        isVisible = true
                        text = flagEmoji
                    }
                }
            }

            is DataStoreHelper.ResumeWatchingResult -> {
                val pos = card.watchPos?.fixVisual()
                if (pos != null) {
                    bar?.max = (pos.duration / 1000).toInt()
                    bar?.progress = (pos.position / 1000).toInt()
                    bar?.visibility = View.VISIBLE

                    if (watchRemainingText != null) {
                        val remainingMs = maxOf(0L, pos.duration - pos.position)
                        val remainingMin = remainingMs / 60000L
                        val hours = remainingMin / 60
                        val mins = remainingMin % 60
                        val remainingText = if (hours > 0) {
                            if (mins > 0) "${hours}h ${mins}min left" else "${hours}h left"
                        } else {
                            "${mins}min left"
                        }
                        watchRemainingText.text = remainingText
                        watchRemainingText.isVisible = true
                    }
                }
                playImg?.visibility = View.VISIBLE

                if (episodeNameText != null) {
                    episodeNameText.text = if (card.episode != null) "Episode ${card.episode}" else "Movie"
                    episodeNameText.isVisible = true
                }

                if (isMovieType(getCardTypeName(card)) == false && showEpisodeText) {
                    episodeText?.context?.getShortSeasonText(card.episode, card.season)?.let {text->
                        episodeText.text = text
                        episodeText.isVisible = true
                    }
                }
            }

            is AnimeSearchResponse -> {
                val dubStatus = card.dubStatus
                if (!dubStatus.isNullOrEmpty()) {
                    if (dubStatus.contains(DubStatus.Dubbed)) {
                        textIsDub?.isVisible = showDub
                    }
                    if (dubStatus.contains(DubStatus.Subbed)) {
                        textIsSub?.isVisible = showSub
                    }
                }

                val dubEpisodes = card.episodes[DubStatus.Dubbed]
                val subEpisodes = card.episodes[DubStatus.Subbed]

                textIsDub?.apply {
                    val dubText = context.getString(R.string.app_dubbed_text)
                    text = if (dubEpisodes != null && dubEpisodes > 0) {
                        context.getString(R.string.app_dub_sub_episode_text_format)
                            .format(dubText, dubEpisodes)
                    } else {
                        dubText
                    }
                }

                textIsSub?.apply {
                    val subText = context.getString(R.string.app_subbed_text)
                    text = if (subEpisodes != null && subEpisodes > 0) {
                        context.getString(R.string.app_dub_sub_episode_text_format)
                            .format(subText, subEpisodes)
                    } else {
                        subText
                    }
                }
            }
        }

        // This is the logic for making the rounded corners more round on the top and bottom element
        // a bit dirty to do memory allocation, but it makes it more extensible and is easier to reason about
        // then a large if statement

        // Requires that the ordering here is the same as in the xml
        val boxes = arrayListOf<TextView>()
        for (view in arrayOf(textIsDub, textIsSub, rating)) {
            if (view?.isVisible == true) {
                boxes.add(view)
            }
        }
        if (boxes.size == 1) {
            boxes[0].setBackgroundResource(R.drawable.bg_color_both)
        } else if (boxes.size > 1) {
            boxes[0].setBackgroundResource(R.drawable.bg_color_top)
            for (i in 1 until boxes.size) {
                boxes[i].setBackgroundResource(R.drawable.bg_color_center)
            }
            boxes[boxes.size - 1].setBackgroundResource(R.drawable.bg_color_bottom)
        }
        textIsDub?.apply {
            backgroundTintList = ColorStateList.valueOf(context.colorFromAttribute(R.attr.textColor))
        }

        if (card is DataStoreHelper.ResumeWatchingResult) {
            textQuality?.isVisible = false
            textIsDub?.isVisible = false
            textIsSub?.isVisible = false
            rating?.isVisible = false
            textFlag?.isVisible = false
        }
    }
}
