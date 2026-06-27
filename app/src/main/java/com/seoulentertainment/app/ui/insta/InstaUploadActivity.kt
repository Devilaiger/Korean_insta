package com.seoulentertainment.app.ui.insta

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.seoulentertainment.app.app
import com.seoulentertainment.app.databinding.ActivityInstaUploadBinding
import com.seoulentertainment.app.utils.premium.FirebaseManager
import com.seoulentertainment.app.utils.premium.PremiumManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONObject

import com.seoulentertainment.app.utils.UIHelper.getStatusBarHeight

class InstaUploadActivity : AppCompatActivity() {

    private lateinit var binding: ActivityInstaUploadBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityInstaUploadBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val topBar = binding.uploadTopBar
        val statusBarHeight = getStatusBarHeight()
        topBar.setPadding(
            topBar.paddingLeft,
            statusBarHeight,
            topBar.paddingRight,
            topBar.paddingBottom
        )

        binding.uploadBtnBack.setOnClickListener {
            finish()
        }

        binding.uploadBtnPublish.setOnClickListener {
            publishPost()
        }
    }

    private fun publishPost() {
        val caption = binding.uploadInputCaption.text?.toString()?.trim() ?: ""
        val url = binding.uploadInputUrl.text?.toString()?.trim() ?: ""
        val isReel = binding.uploadRadioReel.isChecked
        val isStory = binding.uploadRadioStory.isChecked
        val isPremium = binding.uploadSwitchPremium.isChecked

        if (url.isEmpty()) {
            Toast.makeText(this, "Media URL is required", Toast.LENGTH_SHORT).show()
            return
        }

        binding.uploadBtnPublish.isEnabled = false
        binding.uploadBtnPublish.text = "Publishing..."

        lifecycleScope.launch {
            try {
                val token = FirebaseManager.getJwtToken()
                if (token == null) {
                    Toast.makeText(this@InstaUploadActivity, "Authentication error. Please login again.", Toast.LENGTH_SHORT).show()
                    binding.uploadBtnPublish.isEnabled = true
                    binding.uploadBtnPublish.text = "Publish Post"
                    return@launch
                }

                val endpoint = when {
                    isReel -> "/reel/create"
                    isStory -> "/story/create"
                    else -> "/post/create"
                }
                val payload = when {
                    isReel -> mapOf(
                        "reelUrl" to url,
                        "reelUrl1080p" to url,
                        "reelCaption" to caption,
                        "reelType" to "video",
                        "isPremium" to isPremium
                    )
                    isStory -> mapOf(
                        "storyUrl" to url,
                        "storyLink" to "",
                        "storyCaption" to caption,
                        "storyType" to "image",
                        "isPremium" to isPremium
                    )
                    else -> mapOf(
                        "postUrl" to url,
                        "postUrl1080p" to url,
                        "postCaption" to caption,
                        "postType" to "image",
                        "isPremium" to isPremium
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
                    Toast.makeText(this@InstaUploadActivity, "Post published successfully!", Toast.LENGTH_SHORT).show()
                    setResult(RESULT_OK)
                    finish()
                } else {
                    val errorText = try {
                        JSONObject(response.text).optString("error", "Unknown error")
                    } catch (e: Exception) {
                        "Server error"
                    }
                    Toast.makeText(this@InstaUploadActivity, "Failed to publish: $errorText", Toast.LENGTH_SHORT).show()
                    binding.uploadBtnPublish.isEnabled = true
                    binding.uploadBtnPublish.text = "Publish Post"
                }
            } catch (e: Exception) {
                Toast.makeText(this@InstaUploadActivity, "Error: ${e.message}", Toast.LENGTH_SHORT).show()
                binding.uploadBtnPublish.isEnabled = true
                binding.uploadBtnPublish.text = "Publish Post"
            }
        }
    }
}
