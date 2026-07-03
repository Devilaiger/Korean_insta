package com.seoulentertainment.app.ui.premium

import com.seoulentertainment.app.BuildConfig
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.seoulentertainment.app.utils.ImageLoader.loadImage
import com.google.firebase.auth.FirebaseAuth
import com.seoulentertainment.app.MainActivity
import com.seoulentertainment.app.databinding.ActivityProfileSetupBinding
import com.seoulentertainment.app.utils.premium.FirebaseManager
import com.seoulentertainment.app.utils.premium.PremiumManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject

class ProfileSetupActivity : AppCompatActivity() {

    private lateinit var binding: ActivityProfileSetupBinding
    private var googlePhotoUrl: String = ""
    private var selectedImageUri: android.net.Uri? = null

    private val imagePickerLauncher = registerForActivityResult(
        androidx.activity.result.contract.ActivityResultContracts.GetContent()
    ) { uri: android.net.Uri? ->
        uri?.let {
            selectedImageUri = it
            binding.profilePicPreview.colorFilter = null
            binding.profilePicPreview.imageTintList = null
            binding.profilePicPreview.setImageURI(it)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityProfileSetupBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val user = FirebaseAuth.getInstance().currentUser
        if (user == null) {
            finish()
            return
        }

        // Prefill display name and photo from Firebase account
        binding.displayNameInput.setText(user.displayName ?: "")
        user.photoUrl?.let {
            googlePhotoUrl = it.toString()
            binding.profilePicPreview.colorFilter = null
            binding.profilePicPreview.imageTintList = null
            binding.profilePicPreview.loadImage(googlePhotoUrl)
        }

        binding.avatarCard.setOnClickListener {
            imagePickerLauncher.launch("image/*")
        }

        binding.saveBtn.setOnClickListener {
            saveProfile(user.uid, user.email ?: "")
        }
    }

    private fun saveProfile(uid: String, email: String) {
        val displayName = binding.displayNameInput.text.toString().trim()
        val username = binding.usernameInput.text.toString().trim().lowercase()
        val bio = binding.bioInput.text.toString().trim()

        if (displayName.isEmpty() || username.isEmpty()) {
            showError("Display name and username are required")
            return
        }

        if (username.contains(" ") || username.contains("@")) {
            showError("Username cannot contain spaces or @ symbols")
            return
        }

        showLoading(true)

        lifecycleScope.launch {
            try {
                // 1. Verify username uniqueness
                val usernameAvailable = checkUsernameAvailable(username)
                if (!usernameAvailable) {
                    showError("Username is already taken")
                    return@launch
                }

                // 2. Upload image if selected
                var finalPhotoUrl = googlePhotoUrl
                selectedImageUri?.let { uri ->
                    val uploadedUrl = uploadImageToCloudinary(uri, username)
                    if (uploadedUrl.isNotEmpty()) {
                        finalPhotoUrl = uploadedUrl
                    }
                }

                // 3. Register profile in MongoDB
                val success = registerUserInBackend(uid, email, username, displayName, finalPhotoUrl, bio)

                if (success) {
                    // Sync premium state locally
                    try {
                        PremiumManager.checkVersionAndFetchDashboard()
                    } catch (e: Exception) {
                        e.printStackTrace()
                    }
                    onSetupSuccess()
                } else {
                    showError("Failed to save profile. Please try again.")
                }
            } catch (e: Exception) {
                e.printStackTrace()
                showError("Error: ${e.message}")
            }
        }
    }

    private suspend fun checkUsernameAvailable(username: String): Boolean = withContext(Dispatchers.IO) {
        val client = OkHttpClient()
        val request = Request.Builder()
            .url("${PremiumManager.WORKER_BASE_URL}/user/check-username?username=$username")
            .header("X-App-Version", BuildConfig.VERSION_NAME)
            .get()
            .build()

        try {
            client.newCall(request).execute().use { response ->
                if (response.isSuccessful) {
                    val body = response.body.string()
                    val json = JSONObject(body)
                    return@withContext json.getBoolean("available")
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        false
    }

    private suspend fun registerUserInBackend(
        uid: String,
        email: String,
        username: String,
        displayName: String,
        profilePicUrl: String,
        bio: String
    ): Boolean = withContext(Dispatchers.IO) {
        val token = FirebaseManager.getJwtToken() ?: return@withContext false
        val client = OkHttpClient()
        val jsonPayload = JSONObject().apply {
            put("uid", uid)
            put("email", email)
            put("username", username)
            put("displayName", displayName)
            put("profilePicUrl", profilePicUrl)
            put("bio", bio)
        }

        val requestBody = jsonPayload.toString().toRequestBody("application/json".toMediaTypeOrNull())
        val request = Request.Builder()
            .url("${PremiumManager.WORKER_BASE_URL}/user/register")
            .header("Authorization", "Bearer $token")
            .header("X-App-Version", BuildConfig.VERSION_NAME)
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

    private suspend fun uploadImageToCloudinary(uri: android.net.Uri, username: String): String = withContext(Dispatchers.IO) {
        val inputStream = contentResolver.openInputStream(uri) ?: return@withContext ""
        val byteBuffer = java.io.ByteArrayOutputStream()
        val buffer = ByteArray(1024)
        var len: Int
        while (inputStream.read(buffer).also { len = it } != -1) {
            byteBuffer.write(buffer, 0, len)
        }
        val imageBytes = byteBuffer.toByteArray()

        val token = FirebaseManager.getJwtToken() ?: return@withContext ""
        val client = OkHttpClient()
        val fileBody = imageBytes.toRequestBody("image/*".toMediaTypeOrNull())
        val requestBody = okhttp3.MultipartBody.Builder()
            .setType(okhttp3.MultipartBody.FORM)
            .addFormDataPart("file", "profile_${System.currentTimeMillis()}.jpg", fileBody)
            .build()

        val request = Request.Builder()
            .url("${PremiumManager.WORKER_BASE_URL}/upload/image?username=$username")
            .header("Authorization", "Bearer $token")
            .header("X-App-Version", BuildConfig.VERSION_NAME)
            .post(requestBody)
            .build()

        try {
            client.newCall(request).execute().use { response ->
                if (response.isSuccessful) {
                    val body = response.body.string()
                    val json = JSONObject(body)
                    return@withContext json.getString("secure_url")
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        ""
    }

    private fun onSetupSuccess() {
        Toast.makeText(this, "Profile Setup Complete!", Toast.LENGTH_SHORT).show()
        val intent = Intent(this, MainActivity::class.java)
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
        startActivity(intent)
        finish()
    }

    private fun showLoading(show: Boolean) {
        binding.loadingSpinner.visibility = if (show) View.VISIBLE else View.GONE
        binding.formCard.isEnabled = !show
    }

    private fun showError(message: String) {
        showLoading(false)
        Toast.makeText(this, message, Toast.LENGTH_LONG).show()
    }
}
