package com.seoulentertainment.app.ui.insta

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import androidx.appcompat.app.AppCompatActivity
import com.seoulentertainment.app.databinding.ActivityStoryViewerBinding
import com.seoulentertainment.app.ui.player.DownloadedPlayerActivity
import com.seoulentertainment.app.utils.ImageLoader.loadImage

class StoryViewerActivity : AppCompatActivity() {

    private lateinit var binding: ActivityStoryViewerBinding
    private val handler = Handler(Looper.getMainLooper())
    private var progress = 0
    private val totalDurationMs = 5000L // 5 seconds
    private val intervalMs = 50L // Update progress every 50ms
    private val progressIncrement = (intervalMs * 100 / totalDurationMs).toInt()

    private val timerRunnable = object : Runnable {
        override fun run() {
            progress += progressIncrement
            if (progress >= 100) {
                binding.storyViewerProgress.progress = 100
                finish()
            } else {
                binding.storyViewerProgress.progress = progress
                handler.postDelayed(this, intervalMs)
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityStoryViewerBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val username = intent.getStringExtra("username") ?: ""
        val displayName = intent.getStringExtra("displayName") ?: ""
        val profilePicUrl = intent.getStringExtra("profilePicUrl") ?: ""
        val storyUrl = intent.getStringExtra("storyUrl") ?: ""
        val storyType = intent.getStringExtra("storyType") ?: ""

        val isVideo = storyType == "video" || storyUrl.contains(".mp4") || storyUrl.contains(".ts") ||
                storyUrl.contains("goodstream.one") || storyUrl.contains("vidaraa.cc")

        if (isVideo && storyUrl.isNotEmpty()) {
            try {
                val finalUrl = if (storyUrl.contains("?")) {
                    "${storyUrl}&aspect_ratio=story"
                } else {
                    "${storyUrl}?aspect_ratio=story"
                }
                val playerIntent = Intent(this, DownloadedPlayerActivity::class.java).apply {
                    action = Intent.ACTION_VIEW
                    data = Uri.parse(finalUrl)
                }
                startActivity(playerIntent)
            } catch (e: Exception) {
                e.printStackTrace()
            }
            finish()
            return
        }

        binding.storyViewerUsername.text = if (displayName.isNotEmpty()) displayName else username
        if (profilePicUrl.isNotEmpty()) {
            binding.storyViewerAvatar.loadImage(profilePicUrl)
        }
        if (storyUrl.isNotEmpty()) {
            binding.storyViewerImage.loadImage(storyUrl)
        }

        binding.storyViewerBtnClose.setOnClickListener {
            finish()
        }

        handler.post(timerRunnable)
    }

    override fun onDestroy() {
        handler.removeCallbacksAndMessages(null)
        super.onDestroy()
    }
}
