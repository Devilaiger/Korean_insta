package com.seoulentertainment.app.ui.player

import android.app.Dialog
import android.graphics.Color
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.view.WindowManager
import android.widget.SeekBar
import androidx.annotation.OptIn
import androidx.core.content.edit
import androidx.core.view.isVisible
import androidx.fragment.app.FragmentActivity
import androidx.media3.common.util.UnstableApi
import androidx.preference.PreferenceManager
import com.jaredrummler.android.colorpicker.ColorPickerDialog
import com.seoulentertainment.app.CommonActivity.onColorSelectedEvent
import com.seoulentertainment.app.R
import com.seoulentertainment.app.databinding.DialogPlayerQuickSettingsBinding
import com.seoulentertainment.app.ui.subtitles.SaveCaptionStyle
import com.seoulentertainment.app.ui.subtitles.SubtitlesFragment
import com.seoulentertainment.app.ui.subtitles.SubtitlesFragment.Companion.getCurrentSavedStyle
import com.seoulentertainment.app.ui.subtitles.SubtitlesFragment.Companion.saveStyle
import android.text.format.Formatter.formatShortFileSize
import com.seoulentertainment.app.actions.VideoClickActionHolder
import com.seoulentertainment.app.ui.settings.SettingsFragment.Companion.getFolderSize
import com.seoulentertainment.app.utils.SingleSelectionHelper.showBottomDialog
import com.seoulentertainment.app.utils.SingleSelectionHelper.showDialog
import com.seoulentertainment.app.mvvm.logError
import java.io.File
import com.seoulentertainment.app.ui.insta.WatchTogetherManager
import com.seoulentertainment.app.utils.premium.FirebaseManager
import com.google.firebase.database.FirebaseDatabase
import android.view.inputmethod.EditorInfo
@OptIn(UnstableApi::class)
class PlayerQuickSettingsDialog(
    private val activity: FragmentActivity,
    private val playerView: PlayerView
) : Dialog(activity, R.style.DialogFullscreenPlayer) {

    private lateinit var binding: DialogPlayerQuickSettingsBinding
    private val settingsManager = PreferenceManager.getDefaultSharedPreferences(activity)
    private lateinit var subtitleStyle: SaveCaptionStyle

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = DialogPlayerQuickSettingsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Sidebar Dialog Window Setup
        window?.let { win ->
            win.setBackgroundDrawableResource(android.R.color.transparent)
            val lp = win.attributes
            lp.width = WindowManager.LayoutParams.MATCH_PARENT
            lp.height = WindowManager.LayoutParams.MATCH_PARENT
            win.attributes = lp
            win.setWindowAnimations(R.style.DialogFullscreenPlayer)
            win.setDimAmount(0.3f)
        }

        subtitleStyle = getCurrentSavedStyle()

        setupHeader()
        setupMainMenu()
        setupPlaybackPanel()
        setupAdvancedPlaybackPanel()
        setupSubtitlesPanel()
        setupAdvancedSubtitlesPanel()
        setupDisplayPanel()
        setupWatchTogetherPanel()

        // Register for Color Picker selections
        onColorSelectedEvent += ::onColorSelected
    }

    override fun onStop() {
        super.onStop()
        onColorSelectedEvent -= ::onColorSelected
    }

    private fun setupHeader() {
        binding.quickSettingsDismissArea.setOnClickListener {
            dismiss()
        }
        binding.quickSettingsCloseButton.setOnClickListener {
            dismiss()
        }
        binding.quickSettingsBackButton.setOnClickListener {
            val visiblePanel = getVisibleSubPanel()
            if (visiblePanel == binding.panelAdvancedSubtitles) {
                // Advanced Subtitles goes back to Subtitles
                showPanel(binding.panelSubtitles, "Subtitles Settings")
            } else if (visiblePanel == binding.panelAdvancedPlayback) {
                // Advanced Playback goes back to Playback
                showPanel(binding.panelPlayback, "Playback Settings")
            } else {
                // Any other sub-panel goes back to Main Menu
                showPanel(binding.panelMain, "Quick Settings")
                binding.quickSettingsBackButton.isVisible = false
            }
        }
    }

    private fun getVisibleSubPanel(): View? {
        return when {
            binding.panelPlayback.isVisible -> binding.panelPlayback
            binding.panelSubtitles.isVisible -> binding.panelSubtitles
            binding.panelAdvancedSubtitles.isVisible -> binding.panelAdvancedSubtitles
            binding.panelAdvancedPlayback.isVisible -> binding.panelAdvancedPlayback
            binding.panelDisplay.isVisible -> binding.panelDisplay
            binding.panelWatchTogether.isVisible -> binding.panelWatchTogether
            else -> null
        }
    }

    private fun showPanel(panel: View, title: String) {
        binding.panelMain.isVisible = panel == binding.panelMain
        binding.panelPlayback.isVisible = panel == binding.panelPlayback
        binding.panelSubtitles.isVisible = panel == binding.panelSubtitles
        binding.panelAdvancedSubtitles.isVisible = panel == binding.panelAdvancedSubtitles
        binding.panelAdvancedPlayback.isVisible = panel == binding.panelAdvancedPlayback
        binding.panelDisplay.isVisible = panel == binding.panelDisplay
        binding.panelWatchTogether.isVisible = panel == binding.panelWatchTogether

        binding.quickSettingsTitle.text = title
        binding.quickSettingsBackButton.isVisible = panel != binding.panelMain
    }

    private fun setupMainMenu() {
        binding.btnCategoryPlayback.setOnClickListener {
            showPanel(binding.panelPlayback, "Playback Settings")
        }
        binding.btnCategorySubtitles.setOnClickListener {
            showPanel(binding.panelSubtitles, "Subtitles Settings")
        }
        binding.btnCategoryDisplay.setOnClickListener {
            showPanel(binding.panelDisplay, "Display Settings")
        }
        if (WatchTogetherManager.activeRoomId != null) {
            binding.btnCategoryWatchTogether.isVisible = true
            binding.btnCategoryWatchTogether.setOnClickListener {
                showPanel(binding.panelWatchTogether, "Watch Together")
            }
        } else {
            binding.btnCategoryWatchTogether.isVisible = false
        }
    }

    private fun setupPlaybackPanel() {
        // Autoplay Next
        val autoplayKey = activity.getString(R.string.autoplay_next_key)
        binding.switchAutoplay.isChecked = settingsManager.getBoolean(autoplayKey, true)
        binding.switchAutoplay.setOnCheckedChangeListener { _, isChecked ->
            settingsManager.edit { putBoolean(autoplayKey, isChecked) }
        }

        // Skip OP
        val skipOpKey = activity.getString(R.string.enable_skip_op_from_database)
        binding.switchSkipOp.isChecked = settingsManager.getBoolean(skipOpKey, true)
        binding.switchSkipOp.setOnCheckedChangeListener { _, isChecked ->
            settingsManager.edit { putBoolean(skipOpKey, isChecked) }
        }

        // PiP
        val pipKey = activity.getString(R.string.pip_enabled_key)
        binding.switchPip.isChecked = settingsManager.getBoolean(pipKey, true)
        binding.switchPip.setOnCheckedChangeListener { _, isChecked ->
            settingsManager.edit { putBoolean(pipKey, isChecked) }
        }

        // Double Tap Seek Amount
        val seekTimeKey = activity.getString(R.string.double_tap_seek_time_key)
        val currentSeek = settingsManager.getInt(seekTimeKey, 10)
        updateSeekButtonsHighlight(currentSeek)

        val seekButtons = mapOf(
            binding.seek5s to 5,
            binding.seek10s to 10,
            binding.seek15s to 15,
            binding.seek30s to 30,
            binding.seek60s to 60
        )

        seekButtons.forEach { (button, seconds) ->
            button.setOnClickListener {
                settingsManager.edit { putInt(seekTimeKey, seconds) }
                updateSeekButtonsHighlight(seconds)

                // Update active player configuration dynamically
                playerView.seekTime = seconds.toLong() * 1000L
                playerView.gestureHelper.fastForwardTime = seconds.toLong() * 1000L
                playerView.exoRewText?.text = activity.getString(R.string.rew_text_regular_format).format(seconds)
                playerView.exoFfwdText?.text = activity.getString(R.string.ffw_text_regular_format).format(seconds)
            }
        }
    }

    private fun updateSeekButtonsHighlight(selectedSeconds: Int) {
        val activeColor = activity.getColor(R.color.colorPrimary)
        val inactiveColor = Color.TRANSPARENT

        val seekButtons = mapOf(
            5 to binding.seek5s,
            10 to binding.seek10s,
            15 to binding.seek15s,
            30 to binding.seek30s,
            60 to binding.seek60s
        )

        seekButtons.forEach { (seconds, button) ->
            if (seconds == selectedSeconds) {
                button.setBackgroundColor(activeColor)
                button.setTextColor(Color.WHITE)
            } else {
                button.setBackgroundColor(inactiveColor)
                button.setTextColor(Color.WHITE)
            }
        }
    }

    private fun setupSubtitlesPanel() {
        // Preset select
        updatePresetButtonsHighlight()
        binding.presetDefault.setOnClickListener { applyPreset("Default") }
        binding.presetKdrama.setOnClickListener { applyPreset("Drama") }
        binding.presetAnime.setOnClickListener { applyPreset("Anime") }
        binding.presetMinimal.setOnClickListener { applyPreset("Minimal") }

        // Font Size select (+ and -)
        updateSizeDisplay()
        binding.btnSizeMinus.setOnClickListener {
            val currentSize = subtitleStyle.fixedTextSize ?: 25f
            val newSize = (currentSize - 1f).coerceAtLeast(6f)
            applyFontSize(if (newSize == 25f) null else newSize)
        }
        binding.btnSizePlus.setOnClickListener {
            val currentSize = subtitleStyle.fixedTextSize ?: 25f
            val newSize = (currentSize + 1f).coerceAtMost(60f)
            applyFontSize(if (newSize == 25f) null else newSize)
        }

        // Horizontal Alignment (+ and -)
        updateAlignmentDisplay()
        binding.btnAlignMinus.setOnClickListener {
            val displayMetrics = activity.resources.displayMetrics
            val maxDim = maxOf(displayMetrics.widthPixels, displayMetrics.heightPixels)
            val maxOffset = (maxDim / displayMetrics.density).toInt()
            subtitleStyle.horizontalOffset = (subtitleStyle.horizontalOffset - 5).coerceAtLeast(-maxOffset)
            updateSubtitleStyle()
            updateAlignmentDisplay()
            updatePresetButtonsHighlight()
        }
        binding.btnAlignPlus.setOnClickListener {
            val displayMetrics = activity.resources.displayMetrics
            val maxDim = maxOf(displayMetrics.widthPixels, displayMetrics.heightPixels)
            val maxOffset = (maxDim / displayMetrics.density).toInt()
            subtitleStyle.horizontalOffset = (subtitleStyle.horizontalOffset + 5).coerceAtMost(maxOffset)
            updateSubtitleStyle()
            updateAlignmentDisplay()
            updatePresetButtonsHighlight()
        }

        // Vertical Offset (Elevation Slider)
        val displayMetrics = activity.resources.displayMetrics
        val minDim = minOf(displayMetrics.widthPixels, displayMetrics.heightPixels)
        val screenHeightDp = (minDim / displayMetrics.density).toInt()
        val maxElevation = (screenHeightDp - 60).coerceAtLeast(100)
        binding.sliderElevation.max = maxElevation
        binding.sliderElevation.progress = subtitleStyle.elevation.coerceAtMost(maxElevation)
        binding.sliderElevation.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(seekBar: SeekBar?, progress: Int, fromUser: Boolean) {
                if (fromUser) {
                    subtitleStyle.elevation = progress
                    updateSubtitleStyle()
                    updatePresetButtonsHighlight()
                }
            }
            override fun onStartTrackingTouch(seekBar: SeekBar?) {}
            override fun onStopTrackingTouch(seekBar: SeekBar?) {}
        })

        // Advanced Styling link
        binding.btnAdvancedSubtitles.setOnClickListener {
            showPanel(binding.panelAdvancedSubtitles, "Advanced Styling")
        }
    }

    private fun applyPreset(presetName: String) {
        when (presetName) {
            "Default" -> {
                subtitleStyle.foregroundColor = Color.WHITE
                subtitleStyle.edgeColor = Color.BLACK
                subtitleStyle.edgeType = 1 // EDGE_TYPE_OUTLINE
                subtitleStyle.backgroundColor = Color.TRANSPARENT
                subtitleStyle.windowColor = Color.TRANSPARENT
                subtitleStyle.bold = false
                subtitleStyle.italic = false
                subtitleStyle.backgroundRadius = null
                subtitleStyle.elevation = 20
                subtitleStyle.fixedTextSize = null
                subtitleStyle.horizontalOffset = 0
            }
            "Drama" -> {
                subtitleStyle.foregroundColor = Color.WHITE
                subtitleStyle.edgeColor = Color.BLACK
                subtitleStyle.edgeType = 1 // EDGE_TYPE_OUTLINE
                subtitleStyle.backgroundColor = Color.TRANSPARENT
                subtitleStyle.windowColor = Color.TRANSPARENT
                subtitleStyle.bold = true
                subtitleStyle.italic = false
                subtitleStyle.backgroundRadius = null
                subtitleStyle.elevation = 20
                subtitleStyle.fixedTextSize = 30f
                subtitleStyle.horizontalOffset = 0
            }
            "Anime" -> {
                subtitleStyle.foregroundColor = Color.WHITE
                subtitleStyle.edgeColor = Color.BLACK
                subtitleStyle.edgeType = 1 // EDGE_TYPE_OUTLINE
                subtitleStyle.backgroundColor = Color.TRANSPARENT
                subtitleStyle.windowColor = Color.TRANSPARENT
                subtitleStyle.bold = false
                subtitleStyle.italic = false
                subtitleStyle.backgroundRadius = null
                subtitleStyle.elevation = 20
                subtitleStyle.fixedTextSize = 22f
                subtitleStyle.horizontalOffset = 0
            }
            "Minimal" -> {
                subtitleStyle.foregroundColor = Color.WHITE
                subtitleStyle.edgeColor = Color.TRANSPARENT
                subtitleStyle.edgeType = 0 // EDGE_TYPE_NONE
                subtitleStyle.backgroundColor = Color.TRANSPARENT
                subtitleStyle.windowColor = Color.TRANSPARENT
                subtitleStyle.bold = false
                subtitleStyle.italic = false
                subtitleStyle.backgroundRadius = null
                subtitleStyle.elevation = 20
                subtitleStyle.fixedTextSize = 16f
                subtitleStyle.horizontalOffset = 0
            }
        }
        updateSubtitleStyle()
        updatePresetButtonsHighlight()
        updateSizeDisplay()
        updateAlignmentDisplay()
        updateAdvancedSubtitlesPanelViews()
        binding.sliderElevation.progress = subtitleStyle.elevation.coerceAtMost(binding.sliderElevation.max)
    }

    private fun updatePresetButtonsHighlight() {
        val activeColor = activity.getColor(R.color.colorPrimary)
        val inactiveColor = Color.TRANSPARENT

        val isDefault = subtitleStyle.foregroundColor == Color.WHITE &&
                subtitleStyle.edgeColor == Color.BLACK &&
                subtitleStyle.edgeType == 1 &&
                subtitleStyle.backgroundColor == Color.TRANSPARENT &&
                subtitleStyle.windowColor == Color.TRANSPARENT &&
                !subtitleStyle.bold &&
                !subtitleStyle.italic &&
                subtitleStyle.backgroundRadius == null &&
                subtitleStyle.elevation == 20 &&
                subtitleStyle.fixedTextSize == null &&
                subtitleStyle.horizontalOffset == 0

        val isDrama = subtitleStyle.foregroundColor == Color.WHITE &&
                subtitleStyle.edgeColor == Color.BLACK &&
                subtitleStyle.edgeType == 1 &&
                subtitleStyle.backgroundColor == Color.TRANSPARENT &&
                subtitleStyle.windowColor == Color.TRANSPARENT &&
                subtitleStyle.bold &&
                !subtitleStyle.italic &&
                subtitleStyle.backgroundRadius == null &&
                subtitleStyle.elevation == 20 &&
                subtitleStyle.fixedTextSize == 30f &&
                subtitleStyle.horizontalOffset == 0

        val isAnime = subtitleStyle.foregroundColor == Color.WHITE &&
                subtitleStyle.edgeColor == Color.BLACK &&
                subtitleStyle.edgeType == 1 &&
                subtitleStyle.backgroundColor == Color.TRANSPARENT &&
                subtitleStyle.windowColor == Color.TRANSPARENT &&
                !subtitleStyle.bold &&
                !subtitleStyle.italic &&
                subtitleStyle.backgroundRadius == null &&
                subtitleStyle.elevation == 20 &&
                subtitleStyle.fixedTextSize == 22f &&
                subtitleStyle.horizontalOffset == 0

        val isMinimal = subtitleStyle.foregroundColor == Color.WHITE &&
                subtitleStyle.edgeColor == Color.TRANSPARENT &&
                subtitleStyle.edgeType == 0 &&
                subtitleStyle.backgroundColor == Color.TRANSPARENT &&
                subtitleStyle.windowColor == Color.TRANSPARENT &&
                !subtitleStyle.bold &&
                !subtitleStyle.italic &&
                subtitleStyle.backgroundRadius == null &&
                subtitleStyle.elevation == 20 &&
                subtitleStyle.fixedTextSize == 16f &&
                subtitleStyle.horizontalOffset == 0

        binding.presetDefault.setBackgroundColor(if (isDefault) activeColor else inactiveColor)
        binding.presetKdrama.setBackgroundColor(if (isDrama) activeColor else inactiveColor)
        binding.presetAnime.setBackgroundColor(if (isAnime) activeColor else inactiveColor)
        binding.presetMinimal.setBackgroundColor(if (isMinimal) activeColor else inactiveColor)
    }

    private fun applyFontSize(size: Float?) {
        subtitleStyle.fixedTextSize = size
        updateSubtitleStyle()
        updatePresetButtonsHighlight()
        updateSizeDisplay()
    }
 
    private fun updateSizeDisplay() {
        val currentSize = subtitleStyle.fixedTextSize
        if (currentSize == null) {
            binding.txtSizeDisplay.text = "Default"
        } else {
            binding.txtSizeDisplay.text = "${currentSize.toInt()}sp"
        }
    }
 
    private fun updateAlignmentDisplay() {
        val offset = subtitleStyle.horizontalOffset
        binding.txtAlignDisplay.text = when {
            offset == 0 -> "Center"
            offset > 0 -> "+$offset"
            else -> "$offset"
        }
    }

    private fun setupAdvancedSubtitlesPanel() {
        // Setup Color clickers
        binding.rowTextColor.setOnClickListener { showColorPicker(0, subtitleStyle.foregroundColor) }
        binding.rowOutlineColor.setOnClickListener { showColorPicker(1, subtitleStyle.edgeColor) }
        binding.rowBackgroundColor.setOnClickListener { showColorPicker(2, subtitleStyle.backgroundColor) }
        binding.rowWindowColor.setOnClickListener { showColorPicker(3, subtitleStyle.windowColor) }

        // Setup Seekbars
        binding.sliderBgRadius.progress = subtitleStyle.backgroundRadius?.toInt() ?: 0
        binding.sliderBgRadius.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(seekBar: SeekBar?, progress: Int, fromUser: Boolean) {
                if (fromUser) {
                    subtitleStyle.backgroundRadius = if (progress == 0) null else progress.toFloat()
                    updateSubtitleStyle()
                    updatePresetButtonsHighlight()
                }
            }
            override fun onStartTrackingTouch(seekBar: SeekBar?) {}
            override fun onStopTrackingTouch(seekBar: SeekBar?) {}
        })

        binding.sliderEdgeSize.progress = subtitleStyle.edgeSize?.toInt() ?: 0
        binding.sliderEdgeSize.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(seekBar: SeekBar?, progress: Int, fromUser: Boolean) {
                if (fromUser) {
                    subtitleStyle.edgeSize = if (progress == 0) null else progress.toFloat()
                    updateSubtitleStyle()
                    updatePresetButtonsHighlight()
                }
            }
            override fun onStartTrackingTouch(seekBar: SeekBar?) {}
            override fun onStopTrackingTouch(seekBar: SeekBar?) {}
        })

        // Edge Type Buttons
        updateEdgeTypeButtonsHighlight()
        binding.edgeTypeNone.setOnClickListener { applyEdgeType(0) }
        binding.edgeTypeOutline.setOnClickListener { applyEdgeType(1) }
        binding.edgeTypeShadow.setOnClickListener { applyEdgeType(2) }
        binding.edgeTypeDepressed.setOnClickListener { applyEdgeType(3) }
        binding.edgeTypeRaised.setOnClickListener { applyEdgeType(4) }

        // Switches
        binding.switchBold.isChecked = subtitleStyle.bold
        binding.switchBold.setOnCheckedChangeListener { _, isChecked ->
            subtitleStyle.bold = isChecked
            updateSubtitleStyle()
            updatePresetButtonsHighlight()
        }

        binding.switchItalic.isChecked = subtitleStyle.italic
        binding.switchItalic.setOnCheckedChangeListener { _, isChecked ->
            subtitleStyle.italic = isChecked
            updateSubtitleStyle()
            updatePresetButtonsHighlight()
        }

        binding.switchRemoveBloat.isChecked = subtitleStyle.removeBloat
        binding.switchRemoveBloat.setOnCheckedChangeListener { _, isChecked ->
            subtitleStyle.removeBloat = isChecked
            updateSubtitleStyle()
            updatePresetButtonsHighlight()
        }

        binding.switchRemoveCaptions.isChecked = subtitleStyle.removeCaptions
        binding.switchRemoveCaptions.setOnCheckedChangeListener { _, isChecked ->
            subtitleStyle.removeCaptions = isChecked
            updateSubtitleStyle()
            updatePresetButtonsHighlight()
        }

        val filterSubLangKey = activity.getString(R.string.subtitles_filter_lang)
        binding.switchFilterLang.isChecked = settingsManager.getBoolean(filterSubLangKey, false)
        binding.switchFilterLang.setOnCheckedChangeListener { _, isChecked ->
            settingsManager.edit { putBoolean(filterSubLangKey, isChecked) }
            // SubtitlesFragment also saves this directly to Datastore
            SubtitlesFragment.applyStyleEvent.invoke(subtitleStyle)
        }

        binding.switchUppercase.isChecked = subtitleStyle.upperCase
        binding.switchUppercase.setOnCheckedChangeListener { _, isChecked ->
            subtitleStyle.upperCase = isChecked
            updateSubtitleStyle()
            updatePresetButtonsHighlight()
        }

        updateAdvancedSubtitlesPanelViews()
    }

    private fun showColorPicker(id: Int, currentColor: Int) {
        val pickerColor = if (currentColor == Color.TRANSPARENT) Color.BLACK else currentColor
        ColorPickerDialog.newBuilder()
            .setDialogId(id)
            .setShowAlphaSlider(true)
            .setColor(pickerColor)
            .show(activity)
    }

    private fun onColorSelected(stuff: Pair<Int, Int>) {
        val id = stuff.first
        val color = stuff.second
        val realColor = if (color == Color.BLACK && (id == 2 || id == 3)) Color.TRANSPARENT else color
        when (id) {
            0 -> subtitleStyle.foregroundColor = realColor
            1 -> subtitleStyle.edgeColor = realColor
            2 -> subtitleStyle.backgroundColor = realColor
            3 -> subtitleStyle.windowColor = realColor
        }
        updateSubtitleStyle()
        updateAdvancedSubtitlesPanelViews()
        updatePresetButtonsHighlight()
    }

    private fun applyEdgeType(type: Int) {
        subtitleStyle.edgeType = type
        updateSubtitleStyle()
        updateEdgeTypeButtonsHighlight()
        updatePresetButtonsHighlight()
    }

    private fun updateEdgeTypeButtonsHighlight() {
        val activeColor = activity.getColor(R.color.colorPrimary)
        val inactiveColor = Color.TRANSPARENT

        val currentEdge = subtitleStyle.edgeType
        binding.edgeTypeNone.setBackgroundColor(if (currentEdge == 0) activeColor else inactiveColor)
        binding.edgeTypeOutline.setBackgroundColor(if (currentEdge == 1) activeColor else inactiveColor)
        binding.edgeTypeShadow.setBackgroundColor(if (currentEdge == 2) activeColor else inactiveColor)
        binding.edgeTypeDepressed.setBackgroundColor(if (currentEdge == 3) activeColor else inactiveColor)
        binding.edgeTypeRaised.setBackgroundColor(if (currentEdge == 4) activeColor else inactiveColor)
    }

    private fun updateAdvancedSubtitlesPanelViews() {
        binding.previewTextColor.setBackgroundColor(subtitleStyle.foregroundColor)
        binding.previewOutlineColor.setBackgroundColor(subtitleStyle.edgeColor)
        binding.previewBackgroundColor.setBackgroundColor(subtitleStyle.backgroundColor)
        binding.previewWindowColor.setBackgroundColor(subtitleStyle.windowColor)

        binding.sliderBgRadius.progress = subtitleStyle.backgroundRadius?.toInt() ?: 0
        binding.sliderEdgeSize.progress = subtitleStyle.edgeSize?.toInt() ?: 0

        binding.switchBold.isChecked = subtitleStyle.bold
        binding.switchItalic.isChecked = subtitleStyle.italic
        binding.switchRemoveBloat.isChecked = subtitleStyle.removeBloat
        binding.switchRemoveCaptions.isChecked = subtitleStyle.removeCaptions
        binding.switchUppercase.isChecked = subtitleStyle.upperCase

        updateEdgeTypeButtonsHighlight()
    }

    private fun updateSubtitleStyle() {
        context.saveStyle(subtitleStyle)
        SubtitlesFragment.applyStyleEvent.invoke(subtitleStyle)
    }

    private fun setupDisplayPanel() {
        // Extra Brightness
        val brightnessKey = activity.getString(R.string.extra_brightness_key)
        binding.switchExtraBrightness.isChecked = settingsManager.getBoolean(brightnessKey, false)
        binding.switchExtraBrightness.setOnCheckedChangeListener { _, isChecked ->
            settingsManager.edit { putBoolean(brightnessKey, isChecked) }
            playerView.gestureHelper.extraBrightnessEnabled = isChecked
        }

        // Seekbar Preview
        val seekbarPreviewKey = activity.getString(R.string.preview_seekbar_key)
        binding.switchSeekbarPreview.isChecked = settingsManager.getBoolean(seekbarPreviewKey, true)
        binding.switchSeekbarPreview.setOnCheckedChangeListener { _, isChecked ->
            settingsManager.edit { putBoolean(seekbarPreviewKey, isChecked) }
        }
    }

    private fun setupAdvancedPlaybackPanel() {
        // Link from Playback Panel
        binding.btnAdvancedPlayback.setOnClickListener {
            showPanel(binding.panelAdvancedPlayback, "Advanced Settings")
        }

        updateAdvancedPlaybackViews()


        // 2. Software decoding click listener
        binding.rowSoftwareDecoding.setOnClickListener {
            val prefNames = activity.resources.getStringArray(R.array.software_decoding_switch)
            val prefValues = activity.resources.getIntArray(R.array.software_decoding_switch_values)
            val current = settingsManager.getInt(activity.getString(R.string.software_decoding_key), -1)

            activity.showBottomDialog(
                prefNames.toList(),
                prefValues.indexOf(current),
                activity.getString(R.string.software_decoding),
                true,
                {}
            ) {
                settingsManager.edit {
                    putInt(activity.getString(R.string.software_decoding_key), prefValues[it])
                }
                updateAdvancedPlaybackViews()
            }
        }

        // 3. Video cache on disk click listener
        binding.rowVideoCacheDisk.setOnClickListener {
            val prefNames = activity.resources.getStringArray(R.array.video_buffer_size_names)
            val prefValues = activity.resources.getIntArray(R.array.video_buffer_size_values)
            val currentPrefSize = settingsManager.getInt(activity.getString(R.string.video_buffer_disk_key), 0)

            activity.showDialog(
                prefNames.toList(),
                prefValues.indexOf(currentPrefSize),
                activity.getString(R.string.video_buffer_disk_settings),
                true,
                {}
            ) {
                settingsManager.edit {
                    putInt(activity.getString(R.string.video_buffer_disk_key), prefValues[it])
                }
                // Update player cache settings dynamically
                val cs3 = playerView.player as? SeoulEntertainmentIPlayer
                if (cs3 != null) {
                    cs3.simpleCacheSize = prefValues[it].toLong() * 1024L * 1024L
                }
                updateAdvancedPlaybackViews()
            }
        }

        // 4. Video buffer size click listener
        binding.rowVideoBufferSize.setOnClickListener {
            val prefNames = activity.resources.getStringArray(R.array.video_buffer_size_names)
            val prefValues = activity.resources.getIntArray(R.array.video_buffer_size_values)
            val currentPrefSize = settingsManager.getInt(activity.getString(R.string.video_buffer_size_key), 0)

            activity.showDialog(
                prefNames.toList(),
                prefValues.indexOf(currentPrefSize),
                activity.getString(R.string.video_buffer_size_settings),
                true,
                {}
            ) {
                settingsManager.edit {
                    putInt(activity.getString(R.string.video_buffer_size_key), prefValues[it])
                }
                // Update player cache settings dynamically
                val cs3 = playerView.player as? SeoulEntertainmentIPlayer
                if (cs3 != null) {
                    cs3.cacheSize = prefValues[it].toLong() * 1024L * 1024L
                }
                updateAdvancedPlaybackViews()
            }
        }

        // 5. Video buffer length click listener
        binding.rowVideoBufferLength.setOnClickListener {
            val prefNames = activity.resources.getStringArray(R.array.video_buffer_length_names)
            val prefValues = activity.resources.getIntArray(R.array.video_buffer_length_values)
            val currentPrefSize = settingsManager.getInt(activity.getString(R.string.video_buffer_length_key), 0)

            activity.showDialog(
                prefNames.toList(),
                prefValues.indexOf(currentPrefSize),
                activity.getString(R.string.video_buffer_length_settings),
                true,
                {}
            ) {
                settingsManager.edit {
                    putInt(activity.getString(R.string.video_buffer_length_key), prefValues[it])
                }
                // Update player cache settings dynamically
                val cs3 = playerView.player as? SeoulEntertainmentIPlayer
                if (cs3 != null) {
                    cs3.videoBufferMs = prefValues[it].toLong() * 1000L
                }
                updateAdvancedPlaybackViews()
            }
        }

    }

    private fun updateAdvancedPlaybackViews() {
        // Software Decoding Val
        val prefNamesDec = activity.resources.getStringArray(R.array.software_decoding_switch)
        val prefValuesDec = activity.resources.getIntArray(R.array.software_decoding_switch_values)
        val currentDec = settingsManager.getInt(activity.getString(R.string.software_decoding_key), -1)
        val indexDec = prefValuesDec.indexOf(currentDec).coerceAtLeast(0)
        binding.txtSoftwareDecodingVal.text = prefNamesDec.getOrElse(indexDec) { "Automatic" }

        // Cache on disk Val
        val prefNamesDisk = activity.resources.getStringArray(R.array.video_buffer_size_names)
        val prefValuesDisk = activity.resources.getIntArray(R.array.video_buffer_size_values)
        val currentDisk = settingsManager.getInt(activity.getString(R.string.video_buffer_disk_key), 0)
        val indexDisk = prefValuesDisk.indexOf(currentDisk).coerceAtLeast(0)
        binding.txtVideoCacheDiskVal.text = prefNamesDisk.getOrElse(indexDisk) { "Automatic" }

        // Buffer size Val
        val currentSize = settingsManager.getInt(activity.getString(R.string.video_buffer_size_key), 0)
        val indexSize = prefValuesDisk.indexOf(currentSize).coerceAtLeast(0)
        binding.txtVideoBufferSizeVal.text = prefNamesDisk.getOrElse(indexSize) { "Automatic" }

        // Buffer length Val
        val prefNamesLen = activity.resources.getStringArray(R.array.video_buffer_length_names)
        val prefValuesLen = activity.resources.getIntArray(R.array.video_buffer_length_values)
        val currentLen = settingsManager.getInt(activity.getString(R.string.video_buffer_length_key), 0)
        val indexLen = prefValuesLen.indexOf(currentLen).coerceAtLeast(0)
        binding.txtVideoBufferLengthVal.text = prefNamesLen.getOrElse(indexLen) { "Automatic" }
    }

    private fun setupWatchTogetherPanel() {
        // Toggle chat overlay visibility in the player fragment based on switch state
        val chatRecycler = activity.findViewById<View>(R.id.player_chat_recycler)
            ?: playerView.rootView.findViewById<View>(R.id.player_chat_recycler)
        if (chatRecycler != null) {
            binding.switchShowChat.isChecked = chatRecycler.visibility == View.VISIBLE
        }

        binding.switchShowChat.setOnCheckedChangeListener { _, isChecked ->
            val recycler = activity.findViewById<View>(R.id.player_chat_recycler)
                ?: playerView.rootView.findViewById<View>(R.id.player_chat_recycler)
            recycler?.visibility = if (isChecked) View.VISIBLE else View.GONE
        }

        val roomId = WatchTogetherManager.activeRoomId
        if (roomId != null) {
            val sendMessageAction = {
                val text = binding.quickSettingsChatInput.text?.toString()?.trim() ?: ""
                if (text.isNotEmpty()) {
                    val uid = FirebaseManager.currentUser?.uid ?: "guest"
                    var username = FirebaseManager.currentUser?.displayName ?: "Guest User"
                    if (username.isEmpty()) {
                        username = "User_" + uid.takeLast(4)
                    }
                    val timestamp = System.currentTimeMillis()
                    val messageData = mapOf(
                        "senderName" to username,
                        "messageText" to text,
                        "timestamp" to timestamp,
                        "senderUid" to uid
                    )
                    FirebaseDatabase.getInstance().reference
                        .child("watch_rooms")
                        .child(roomId)
                        .child("chat")
                        .push()
                        .setValue(messageData)
                    binding.quickSettingsChatInput.setText("")
                }
            }

            binding.quickSettingsChatSend.setOnClickListener {
                sendMessageAction()
            }

            binding.quickSettingsChatInput.setOnEditorActionListener { _, actionId, _ ->
                if (actionId == EditorInfo.IME_ACTION_SEND || actionId == EditorInfo.IME_ACTION_DONE) {
                    sendMessageAction()
                    true
                } else {
                    false
                }
            }
        }
    }
}
