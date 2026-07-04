package com.seoulentertainment.app.ui.insta

import android.content.Intent
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.media.MediaPlayer
import android.media.PlaybackParams
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.SeekBar
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.google.android.material.card.MaterialCardView
import com.seoulentertainment.app.app
import com.seoulentertainment.app.MainActivity
import com.seoulentertainment.app.databinding.ActivityMediaEditorBinding
import com.seoulentertainment.app.utils.ImageLoader.loadImage
import com.seoulentertainment.app.utils.UIHelper.getStatusBarHeight
import com.seoulentertainment.app.utils.premium.FirebaseManager
import com.seoulentertainment.app.utils.premium.PremiumManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.io.File

class MediaEditorActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMediaEditorBinding
    private var mediaPlayer: MediaPlayer? = null
    
    private var targetType: String = "post"
    private var sourceType: String = "gallery"
    private var mediaPath: String? = null
    private var showTitle: String? = null
    private var showPosterUrl: String? = null
    private var caption: String = ""
    private var isPremium: Boolean = false
    private var postLink: String? = null

    private var selectedMusicUrl: String? = null
    private var selectedMusicName: String? = null
    private var musicVolume: Float = 0.8f
    private var musicSpeed: Float = 1.0f

    // Draggable Views
    private var posterStickerCard: MaterialCardView? = null
    private var titleStickerText: TextView? = null

    private val selectAudioLauncher = registerForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
        uri?.let {
            setupCustomMusic(it)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMediaEditorBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Status bar padding
        val topBar = binding.editorTopBar
        val statusBarHeight = getStatusBarHeight()
        topBar.setPadding(
            topBar.paddingLeft,
            statusBarHeight,
            topBar.paddingRight,
            topBar.paddingBottom
        )

        // Parse Intent Params
        targetType = intent.getStringExtra("target_type") ?: "post"
        sourceType = intent.getStringExtra("source_type") ?: "gallery"
        mediaPath = intent.getStringExtra("media_path")
        showTitle = intent.getStringExtra("show_title")
        showPosterUrl = intent.getStringExtra("show_poster_url")
        caption = intent.getStringExtra("caption") ?: ""
        isPremium = intent.getBooleanExtra("is_premium", false)
        postLink = intent.getStringExtra("post_link")

        setupCanvasBackground()
        binding.editorCaptionInput.setText(caption)

        binding.editorBtnBack.setOnClickListener {
            finish()
        }

        binding.editorBtnSelectMusic.setOnClickListener {
            showMusicSelectionDialog()
        }

        binding.editorBtnPublish.setOnClickListener {
            publishContent()
        }

        // Setup volume & speed mixers
        binding.musicVolumeSeekbar.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(seekBar: SeekBar?, progress: Int, fromUser: Boolean) {
                musicVolume = progress / 100f
                mediaPlayer?.setVolume(musicVolume, musicVolume)
            }
            override fun onStartTrackingTouch(seekBar: SeekBar?) {}
            override fun onStopTrackingTouch(seekBar: SeekBar?) {}
        })

        binding.musicSpeedSeekbar.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(seekBar: SeekBar?, progress: Int, fromUser: Boolean) {
                musicSpeed = maxOf(0.5f, progress / 100f)
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                    try {
                        mediaPlayer?.playbackParams = mediaPlayer?.playbackParams?.setSpeed(musicSpeed)
                            ?: PlaybackParams().setSpeed(musicSpeed)
                    } catch (e: Exception) {
                        e.printStackTrace()
                    }
                }
            }
            override fun onStartTrackingTouch(seekBar: SeekBar?) {}
            override fun onStopTrackingTouch(seekBar: SeekBar?) {}
        })
    }

    private fun setupCanvasBackground() {
        when (sourceType) {
            "gallery", "clip" -> {
                val file = File(mediaPath ?: "")
                val hasMedia = file.exists() || (mediaPath?.startsWith("content://") == true)
                if (hasMedia) {
                    val isVideo = isVideoPath(mediaPath)
                    if (isVideo) {
                        binding.canvasBgVideo.visibility = View.VISIBLE
                        binding.canvasBgVideo.setVideoPath(mediaPath)
                        binding.canvasBgVideo.setOnPreparedListener { mp ->
                            mp.isLooping = true
                            binding.canvasBgVideo.start()
                        }
                    } else {
                        binding.canvasBgImage.visibility = View.VISIBLE
                        binding.canvasBgImage.loadImage(file)
                    }
                }
                binding.canvasBgColor.visibility = View.GONE
            }
            "poster" -> {
                binding.canvasBgColor.visibility = View.VISIBLE
                binding.canvasBgVideo.visibility = View.GONE
                binding.canvasBgImage.visibility = View.GONE

                // Dynamically add a Poster Sticker Card
                val card = MaterialCardView(this).apply {
                    layoutParams = FrameLayout.LayoutParams(
                        dpToPx(200),
                        dpToPx(300)
                    ).apply {
                        gravity = Gravity.CENTER
                        width = dpToPx(200)
                        height = dpToPx(300)
                    }
                    cardElevation = 20f
                    radius = 24f
                    strokeColor = Color.WHITE
                    strokeWidth = 4
                }

                val imageView = ImageView(this).apply {
                    layoutParams = FrameLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.MATCH_PARENT
                    )
                    scaleType = ImageView.ScaleType.CENTER_CROP
                }

                card.addView(imageView)
                imageView.loadImage(showPosterUrl)

                // Attach gestures
                card.setOnTouchListener(MultiTouchListener())
                binding.canvasFrame.addView(card)
                posterStickerCard = card

                // Dynamically add a Title Text Sticker
                val titleTv = TextView(this).apply {
                    layoutParams = FrameLayout.LayoutParams(
                        ViewGroup.LayoutParams.WRAP_CONTENT,
                        ViewGroup.LayoutParams.WRAP_CONTENT
                    ).apply {
                        gravity = Gravity.CENTER
                        topMargin = 400
                    }
                    text = showTitle
                    setTextColor(Color.WHITE)
                    textSize = 24f
                    setShadowLayer(10f, 0f, 0f, Color.BLACK)
                    setPadding(16, 8, 16, 8)
                }

                titleTv.setOnTouchListener(MultiTouchListener())
                binding.canvasFrame.addView(titleTv)
                titleStickerText = titleTv
            }
        }
    }

    private fun showMusicSelectionDialog() {
        val options = arrayOf(
            "Stay With Me (Chanyeol & Punch)",
            "Beautiful (Crush)",
            "Everytime (Chen & Punch)",
            "You Are My Everything (Gummy)",
            "Custom Audio (Choose from Device)"
        )

        AlertDialog.Builder(this, com.seoulentertainment.app.R.style.AlertDialogCustom)
            .setTitle("Select Background Music")
            .setItems(options) { dialog, which ->
                when (which) {
                    4 -> {
                        selectAudioLauncher.launch("audio/*")
                    }
                    else -> {
                        val urls = arrayOf(
                            "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-1.mp3",
                            "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-2.mp3",
                            "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-3.mp3",
                            "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-4.mp3"
                        )
                        setupMusicPlayer(urls[which], options[which])
                    }
                }
                dialog.dismiss()
            }
            .show()
    }

    private fun setupMusicPlayer(url: String, name: String) {
        selectedMusicUrl = url
        selectedMusicName = name

        binding.musicTrackTitle.text = name
        binding.musicDetailsLayout.visibility = View.VISIBLE

        mediaPlayer?.release()
        mediaPlayer = MediaPlayer().apply {
            setDataSource(url)
            setOnPreparedListener {
                isLooping = true
                setVolume(musicVolume, musicVolume)
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                    playbackParams = PlaybackParams().setSpeed(musicSpeed)
                }
                start()
            }
            prepareAsync()
        }
    }

    private fun setupCustomMusic(uri: Uri) {
        try {
            selectedMusicUrl = uri.toString()
            selectedMusicName = "Custom Audio Track"

            binding.musicTrackTitle.text = selectedMusicName
            binding.musicDetailsLayout.visibility = View.VISIBLE

            mediaPlayer?.release()
            mediaPlayer = MediaPlayer().apply {
                setDataSource(this@MediaEditorActivity, uri)
                setOnPreparedListener {
                    isLooping = true
                    setVolume(musicVolume, musicVolume)
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                        playbackParams = PlaybackParams().setSpeed(musicSpeed)
                    }
                    start()
                }
                prepareAsync()
            }
        } catch (e: Exception) {
            Toast.makeText(this, "Failed to load custom audio", Toast.LENGTH_SHORT).show()
        }
    }

    private fun publishContent() {
        binding.editorBtnPublish.isEnabled = false
        binding.editorBtnPublish.text = "Publishing..."

        caption = binding.editorCaptionInput.text?.toString() ?: ""

        lifecycleScope.launch {
            try {
                var finalMediaUrl = ""

                // 1. Upload local file if applicable
                if (sourceType == "gallery" || sourceType == "clip") {
                    mediaPath?.let { path ->
                        val isVideo = isVideoPath(path)
                        val mimeType = if (isVideo) "video/mp4" else "image/jpeg"
                        val file = File(path)
                        val uploadedUrl = uploadUri(Uri.fromFile(file), file.name, mimeType)
                        if (uploadedUrl == null) {
                            Toast.makeText(this@MediaEditorActivity, "Failed to upload file to storage", Toast.LENGTH_SHORT).show()
                            binding.editorBtnPublish.isEnabled = true
                            binding.editorBtnPublish.text = "Publish"
                            return@launch
                        }
                        finalMediaUrl = uploadedUrl
                    }
                } else {
                    // poster sourceType
                    finalMediaUrl = showPosterUrl ?: ""
                }

                // 2. Upload local custom music if applicable
                var finalMusicUrl = selectedMusicUrl
                if (selectedMusicUrl != null && (selectedMusicUrl!!.startsWith("content://") || selectedMusicUrl!!.startsWith("file://"))) {
                    val musicUri = Uri.parse(selectedMusicUrl)
                    val uploadedMusicUrl = uploadUri(musicUri, "custom_music.mp3", "audio/mpeg")
                    if (uploadedMusicUrl != null) {
                        finalMusicUrl = uploadedMusicUrl
                    } else {
                        Toast.makeText(this@MediaEditorActivity, "Failed to upload custom music file", Toast.LENGTH_SHORT).show()
                        binding.editorBtnPublish.isEnabled = true
                        binding.editorBtnPublish.text = "Publish"
                        return@launch
                    }
                }

                // 3. Build Layout coordinate metadata
                val layoutJson = JSONObject().apply {
                    put("source_type", sourceType)
                    if (sourceType == "poster") {
                        val stickersArray = JSONArray()
                        
                        posterStickerCard?.let { card ->
                            val posterObj = JSONObject().apply {
                                put("type", "poster")
                                put("url", showPosterUrl)
                                put("x", card.x / binding.canvasFrame.width)
                                put("y", card.y / binding.canvasFrame.height)
                                put("scale", card.scaleX)
                                put("rotation", card.rotation)
                            }
                            stickersArray.put(posterObj)
                        }

                        titleStickerText?.let { text ->
                            val titleObj = JSONObject().apply {
                                put("type", "title")
                                put("text", showTitle)
                                put("x", text.x / binding.canvasFrame.width)
                                put("y", text.y / binding.canvasFrame.height)
                                put("scale", text.scaleX)
                                put("rotation", text.rotation)
                            }
                            stickersArray.put(titleObj)
                        }
                        put("stickers", stickersArray)
                    }
                }

                // 4. Build Music Mixer metadata
                val musicJson = if (finalMusicUrl != null) {
                    JSONObject().apply {
                        put("musicUrl", finalMusicUrl)
                        put("musicName", selectedMusicName)
                        put("volume", musicVolume.toDouble())
                        put("speed", musicSpeed.toDouble())
                    }
                } else null

                // 5. Send API Request to worker
                val token = FirebaseManager.getJwtToken()
                if (token == null) {
                    Toast.makeText(this@MediaEditorActivity, "Authentication error. Login again.", Toast.LENGTH_SHORT).show()
                    binding.editorBtnPublish.isEnabled = true
                    binding.editorBtnPublish.text = "Publish"
                    return@launch
                }

                val endpoint = when (targetType) {
                    "reel" -> "/reel/create"
                    "story" -> "/story/create"
                    else -> "/post/create"
                }

                val payload = when (targetType) {
                    "reel" -> mapOf(
                        "reelUrl" to finalMediaUrl,
                        "reelUrl1080p" to finalMediaUrl,
                        "reelCaption" to caption,
                        "reelType" to "video",
                        "isPremium" to isPremium,
                        "layoutMetadata" to layoutJson.toString(),
                        "musicMetadata" to (musicJson?.toString() ?: "")
                    )
                    "story" -> mapOf(
                        "storyUrl" to finalMediaUrl,
                        "storyLink" to (postLink ?: ""),
                        "storyCaption" to caption,
                        "storyType" to if (isVideoPath(mediaPath) || selectedMusicUrl != null) "video" else "image",
                        "isPremium" to isPremium,
                        "layoutMetadata" to layoutJson.toString(),
                        "musicMetadata" to (musicJson?.toString() ?: "")
                    )
                    else -> mapOf(
                        "postUrl" to finalMediaUrl,
                        "postUrl1080p" to finalMediaUrl,
                        "postLink" to (postLink ?: ""),
                        "postCaption" to caption,
                        "postType" to if (isVideoPath(mediaPath) || selectedMusicUrl != null) "video" else "image",
                        "isPremium" to isPremium,
                        "layoutMetadata" to layoutJson.toString(),
                        "musicMetadata" to (musicJson?.toString() ?: "")
                    )
                }

                val response = withContext(Dispatchers.IO) {
                    app.post(
                        url = "${PremiumManager.WORKER_BASE_URL}$endpoint",
                        headers = mapOf("Authorization" to "Bearer $token"),
                        json = payload
                    )
                }

                if (response.isSuccessful) {
                    Toast.makeText(this@MediaEditorActivity, "Published successfully!", Toast.LENGTH_SHORT).show()
                    val intent = Intent(this@MediaEditorActivity, MainActivity::class.java).apply {
                        flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_NEW_TASK
                    }
                    startActivity(intent)
                    finish()
                } else {
                    Toast.makeText(this@MediaEditorActivity, "Publish failed: ${response.text}", Toast.LENGTH_SHORT).show()
                    binding.editorBtnPublish.isEnabled = true
                    binding.editorBtnPublish.text = "Publish"
                }
            } catch (e: Exception) {
                Toast.makeText(this@MediaEditorActivity, "Error: ${e.message}", Toast.LENGTH_SHORT).show()
                binding.editorBtnPublish.isEnabled = true
                binding.editorBtnPublish.text = "Publish"
            }
        }
    }

    private suspend fun uploadUri(uri: Uri, name: String, mimeType: String): String? = withContext(Dispatchers.IO) {
        val inputStream = try {
            contentResolver.openInputStream(uri)
        } catch (e: Exception) {
            e.printStackTrace()
            null
        } ?: return@withContext null

        val bytes = inputStream.use { it.readBytes() }
        if (bytes.isEmpty()) return@withContext null

        val fileBody = bytes.toRequestBody(mimeType.toMediaTypeOrNull())
        val requestBody = MultipartBody.Builder()
            .setType(MultipartBody.FORM)
            .addFormDataPart("file", name, fileBody)
            .build()

        val token = FirebaseManager.getJwtToken() ?: return@withContext null
        val client = OkHttpClient()

        val request = Request.Builder()
            .url("${PremiumManager.WORKER_BASE_URL}/upload/image")
            .header("Authorization", "Bearer $token")
            .post(requestBody)
            .build()

        try {
            client.newCall(request).execute().use { response ->
                if (response.isSuccessful) {
                    val body = response.body?.string() ?: return@withContext null
                    val json = JSONObject(body)
                    return@withContext json.getString("secure_url")
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return@withContext null
    }

    private fun dpToPx(dp: Int): Int {
        return (dp * resources.displayMetrics.density).toInt()
    }

    private fun isVideoPath(path: String?): Boolean {
        if (path == null) return false
        val lower = path.lowercase()
        return lower.endsWith(".mp4") || lower.endsWith(".mkv") || lower.endsWith(".webm") || 
               lower.endsWith(".ts") || lower.endsWith(".mov") || lower.endsWith(".avi") || 
               lower.endsWith(".3gp") || lower.endsWith(".m4v") ||
               (path.startsWith("content://") && path.contains("/video"))
    }

    override fun onDestroy() {
        super.onDestroy()
        mediaPlayer?.release()
    }
}
