package com.seoulentertainment.app.ui.premium

import android.net.Uri
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.seoulentertainment.app.utils.ImageLoader.loadImage
import com.seoulentertainment.app.R
import com.seoulentertainment.app.databinding.ActivityProfileEditBinding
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
import org.json.JSONObject
import java.io.ByteArrayOutputStream

import android.content.res.ColorStateList
import com.seoulentertainment.app.utils.UIHelper.colorFromAttribute

class ProfileEditActivity : AppCompatActivity() {

    private lateinit var binding: ActivityProfileEditBinding
    private var selectedImageUri: Uri? = null
    private var currentProfilePicUrl: String = ""

    private val imagePickerLauncher = registerForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let {
            selectedImageUri = it
            binding.profilePicPreview.colorFilter = null
            binding.profilePicPreview.imageTintList = null
            binding.profilePicPreview.setImageURI(it)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityProfileEditBinding.inflate(layoutInflater)
        setContentView(binding.root)

        loadCurrentProfile()

        binding.backBtn.setOnClickListener {
            finish()
        }

        binding.avatarCard.setOnClickListener {
            imagePickerLauncher.launch("image/*")
        }

        binding.saveBtn.setOnClickListener {
            saveProfileChanges()
        }
    }

    private fun loadCurrentProfile() {
        lifecycleScope.launch {
            try {
                // Fetch dashboard details to populate form
                val dashboard = PremiumManager.checkVersionAndFetchDashboard()
                
                val badge = PremiumManager.getPremiumBadge()
                val badgeEmoji = when (badge) {
                    "gold_crown" -> " 👑"
                    "supporter_star" -> " ⭐"
                    else -> ""
                }
                binding.usernameLabel.text = "@${dashboard.username}$badgeEmoji"
                binding.displayNameInput.setText(dashboard.displayName)
                binding.bioInput.setText(dashboard.bio)
                currentProfilePicUrl = dashboard.profilePicUrl ?: ""
                if (currentProfilePicUrl.isNotEmpty()) {
                    binding.profilePicPreview.colorFilter = null
                    binding.profilePicPreview.imageTintList = null
                    binding.profilePicPreview.loadImage(currentProfilePicUrl)
                } else {
                    binding.profilePicPreview.imageTintList = ColorStateList.valueOf(colorFromAttribute(R.attr.grayTextColor))
                    binding.profilePicPreview.setImageResource(R.drawable.ic_outline_account_circle_24)
                }
            } catch (e: Exception) {
                e.printStackTrace()
                // Fallback to offline defaults or close
                Toast.makeText(this@ProfileEditActivity, "Could not load profile info", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun saveProfileChanges() {
        val displayName = binding.displayNameInput.text.toString().trim()
        val bio = binding.bioInput.text.toString().trim()

        if (displayName.isEmpty()) {
            showError("Display name is required")
            return
        }

        showLoading(true)

        lifecycleScope.launch {
            try {
                var finalProfilePicUrl = currentProfilePicUrl

                // 1. Upload new image if chosen
                selectedImageUri?.let { uri ->
                    val username = PremiumManager.getUsername()
                    val uploadedUrl = uploadImageToCloudinary(uri, username)
                    if (uploadedUrl.isNotEmpty()) {
                        finalProfilePicUrl = uploadedUrl
                    }
                }

                // 2. Save profile updates in MongoDB
                val success = updateBackendProfile(displayName, bio, finalProfilePicUrl)

                if (success) {
                    // Sync premium state locally
                    try {
                        PremiumManager.checkVersionAndFetchDashboard()
                    } catch (e: Exception) {
                        e.printStackTrace()
                    }
                    Toast.makeText(this@ProfileEditActivity, "Profile updated successfully!", Toast.LENGTH_SHORT).show()
                    finish()
                } else {
                    showError("Failed to update profile. Please try again.")
                }

            } catch (e: Exception) {
                e.printStackTrace()
                showError("Error: ${e.message}")
            }
        }
    }

    private suspend fun uploadImageToCloudinary(uri: Uri, username: String): String = withContext(Dispatchers.IO) {
        val inputStream = contentResolver.openInputStream(uri) ?: return@withContext ""
        val byteBuffer = ByteArrayOutputStream()
        val buffer = ByteArray(1024)
        var len: Int
        while (inputStream.read(buffer).also { len = it } != -1) {
            byteBuffer.write(buffer, 0, len)
        }
        val imageBytes = byteBuffer.toByteArray()

        val client = OkHttpClient()
        val fileBody = imageBytes.toRequestBody("image/*".toMediaTypeOrNull())
        val requestBody = MultipartBody.Builder()
            .setType(MultipartBody.FORM)
            .addFormDataPart("file", "profile_${System.currentTimeMillis()}.jpg", fileBody)
            .build()

        val request = Request.Builder()
            .url("${PremiumManager.WORKER_BASE_URL}/upload/image?username=$username")
            .post(requestBody)
            .build()

        try {
            client.newCall(request).execute().use { response ->
                if (response.isSuccessful) {
                    val body = response.body?.string() ?: ""
                    val json = JSONObject(body)
                    return@withContext json.getString("secure_url")
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        ""
    }

    private suspend fun updateBackendProfile(
        displayName: String,
        bio: String,
        profilePicUrl: String
    ): Boolean = withContext(Dispatchers.IO) {
        val token = FirebaseManager.getJwtToken() ?: return@withContext false
        val client = OkHttpClient()
        val jsonPayload = JSONObject().apply {
            put("displayName", displayName)
            put("bio", bio)
            put("profilePicUrl", profilePicUrl)
        }

        val requestBody = jsonPayload.toString().toRequestBody("application/json".toMediaTypeOrNull())
        val request = Request.Builder()
            .url("${PremiumManager.WORKER_BASE_URL}/user/profile/update")
            .header("Authorization", "Bearer $token")
            .post(requestBody)
            .build()

        try {
            client.newCall(request).execute().use { response ->
                return@withContext response.isSuccessful
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        false
    }

    private fun showLoading(show: Boolean) {
        binding.loadingSpinner.visibility = if (show) View.VISIBLE else View.GONE
        binding.formCard.isEnabled = !show
        binding.avatarCard.isEnabled = !show
    }

    private fun showError(message: String) {
        showLoading(false)
        Toast.makeText(this, message, Toast.LENGTH_LONG).show()
    }
}
