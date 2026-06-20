package com.seoulentertainment.app.ui.home

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.view.isGone
import androidx.core.graphics.toColorInt
import com.seoulentertainment.app.LoadResponse
import com.seoulentertainment.app.R
import com.seoulentertainment.app.databinding.HomeScrollViewBinding
import com.seoulentertainment.app.databinding.HomeScrollViewTvBinding
import com.seoulentertainment.app.ui.BaseDiffCallback
import com.seoulentertainment.app.ui.NoStateAdapter
import com.seoulentertainment.app.ui.ViewHolderState
import com.seoulentertainment.app.ui.result.ResultFragment.bindLogo
import com.seoulentertainment.app.ui.result.START_ACTION_RESUME_LATEST
import com.seoulentertainment.app.ui.result.getId
import com.seoulentertainment.app.ui.settings.Globals.EMULATOR
import com.seoulentertainment.app.ui.settings.Globals.TV
import com.seoulentertainment.app.ui.settings.Globals.isLayout
import com.seoulentertainment.app.utils.AppContextUtils.html
import com.seoulentertainment.app.utils.DataStoreHelper
import com.seoulentertainment.app.utils.ImageLoader.loadImage

class HomeScrollAdapter(
    val callback: ((View, Int, LoadResponse, Int) -> Unit)
) : NoStateAdapter<LoadResponse>(diffCallback = BaseDiffCallback(itemSame = { a, b ->
    a.uniqueUrl == b.uniqueUrl && a.name == b.name
})) {
    var hasMoreItems: Boolean = false

    override fun onCreateContent(parent: ViewGroup): ViewHolderState<Any> {
        val inflater = LayoutInflater.from(parent.context)
        val binding = if (isLayout(TV or EMULATOR)) {
            HomeScrollViewTvBinding.inflate(inflater, parent, false)
        } else {
            HomeScrollViewBinding.inflate(inflater, parent, false)
        }

        return ViewHolderState(binding)
    }

    override fun onClearView(holder: ViewHolderState<Any>) {
        when (val binding = holder.view) {
            is HomeScrollViewBinding -> {
                clearImage(binding.homeScrollPreview)
            }

            is HomeScrollViewTvBinding -> {
                clearImage(binding.homeScrollPreview)
            }
        }
    }

    override fun onBindContent(
        holder: ViewHolderState<Any>,
        item: LoadResponse,
        position: Int,
    ) {
        val binding = holder.view

        val posterUrl = item.backgroundPosterUrl ?: item.posterUrl

        when (binding) {
            is HomeScrollViewBinding -> {
                binding.homeScrollPreview.loadImage(posterUrl)
                binding.homeScrollPreviewTags.apply {
                    text = item.tags?.joinToString(" • ") ?: ""
                    isGone = item.tags.isNullOrEmpty()
                    maxLines = 2
                }
                binding.homeScrollPreviewTitle.text = item.name.html()

                bindLogo(
                    url = item.logoUrl,
                    headers = item.posterHeaders,
                    titleView = binding.homeScrollPreviewTitle,
                    logoView = binding.homePreviewLogo
                )

                // Bind metadata: score, year, duration
                val scoreText = item.score?.toStringNull(0.1, 10, 1, false)
                binding.homeScrollPreviewScore.text = scoreText
                binding.homeScrollPreviewScore.isGone = scoreText == null
                scoreText?.let { score ->
                    val rating = score.toDoubleOrNull() ?: item.score?.toDouble() ?: 0.0
                    val color = when {
                        rating < 5.0 -> "#eb2f2f".toColorInt()
                        rating < 8.0 -> "#eda009".toColorInt()
                        else -> "#3bb33b".toColorInt()
                    }
                    binding.homeScrollPreviewScore.backgroundTintList =
                        android.content.res.ColorStateList.valueOf(color)
                }

                binding.homeScrollPreviewYear.text = item.year?.toString()
                binding.homeScrollPreviewYear.isGone = item.year == null

                val duration = item.duration
                binding.homeScrollPreviewDuration.text = if (duration != null && duration > 0) {
                    binding.homeScrollPreviewDuration.context.getString(R.string.duration_format, duration)
                } else null
                binding.homeScrollPreviewDuration.isGone = duration == null || duration <= 0

                // Bind quality badges (DUB, 4K UHD, HDR)
                val nameLower = item.name.lowercase()
                val tagsJoined = item.tags?.joinToString(" ")?.lowercase() ?: ""
                val isDub = nameLower.contains("dub") || tagsJoined.contains("dub")
                val is4k = nameLower.contains("4k") || nameLower.contains("uhd") || tagsJoined.contains("4k") || tagsJoined.contains("uhd")
                val isHdr = nameLower.contains("hdr") || tagsJoined.contains("hdr")

                binding.homeScrollPreviewDub.isGone = !isDub
                binding.homeScrollPreviewUhd.isGone = !is4k
                binding.homeScrollPreviewHdr.isGone = !isHdr

                // Bind click listeners
                binding.homeScrollPreview.setOnClickListener { view ->
                    callback.invoke(view, position, item, 0)
                }

                binding.homeScrollPlayButton.setOnClickListener { view ->
                    callback.invoke(view, position, item, START_ACTION_RESUME_LATEST)
                }

                // Bookmark watch status configuration
                val id = item.getId()
                val watchType = DataStoreHelper.getResultWatchState(id)
                binding.homeScrollBookmarkButton.setText(watchType.stringRes)
                binding.homeScrollBookmarkButton.setIconResource(watchType.iconRes)
                binding.homeScrollBookmarkButton.setOnClickListener { view ->
                    callback.invoke(view, position, item, 3)
                }
            }

            is HomeScrollViewTvBinding -> {
                binding.homeScrollPreview.isFocusable = false
                binding.homeScrollPreview.setOnClickListener { view ->
                    callback.invoke(view ?: return@setOnClickListener, position, item, 0)
                }
                binding.homeScrollPreview.loadImage(posterUrl)
            }
        }
    }
}
