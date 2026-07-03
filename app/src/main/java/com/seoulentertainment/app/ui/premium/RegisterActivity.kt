package com.seoulentertainment.app.ui.premium

import com.seoulentertainment.app.BuildConfig
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.google.firebase.auth.FirebaseAuth
import com.seoulentertainment.app.MainActivity
import com.seoulentertainment.app.databinding.ActivityRegisterBinding
import com.seoulentertainment.app.utils.premium.FirebaseManager
import com.seoulentertainment.app.utils.premium.PremiumManager
import com.seoulentertainment.app.utils.AppUtils.parseJson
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

class RegisterActivity : AppCompatActivity() {

    private lateinit var binding: ActivityRegisterBinding
    private lateinit var auth: FirebaseAuth
    private var selectedImageUri: Uri? = null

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
        binding = ActivityRegisterBinding.inflate(layoutInflater)
        setContentView(binding.root)

        auth = FirebaseAuth.getInstance()

        binding.avatarCard.setOnClickListener {
            imagePickerLauncher.launch("image/*")
        }

        binding.registerBtn.setOnClickListener {
            performRegistration()
        }

        binding.cancelBtn.setOnClickListener {
            finish()
        }
    }

    private fun performRegistration() {
        val displayName = binding.displayNameInput.text.toString().trim()
        val username = binding.usernameInput.text.toString().trim().lowercase()
        val email = binding.emailInput.text.toString().trim()
        val password = binding.passwordInput.text.toString().trim()
        val confirmPassword = binding.confirmPasswordInput.text.toString().trim()
        val bio = binding.bioInput.text.toString().trim()

        if (displayName.isEmpty() || username.isEmpty() || email.isEmpty() || password.isEmpty() || confirmPassword.isEmpty()) {
            showError("Please fill in all required fields")
            return
        }

        if (password != confirmPassword) {
            showError("Passwords do not match")
            return
        }

        if (password.length < 6) {
            showError("Password must be at least 6 characters")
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

                // 2. Create Firebase Auth user
                val authResult = withContext(Dispatchers.IO) {
                    val task = auth.createUserWithEmailAndPassword(email, password)
                    com.google.android.gms.tasks.Tasks.await(task)
                }

                val firebaseUser = authResult.user
                if (firebaseUser == null) {
                    showError("Registration failed: could not create user account")
                    return@launch
                }

                // 3. Upload Profile Pic if selected
                var profilePicUrl = ""
                selectedImageUri?.let { uri ->
                    profilePicUrl = uploadImageToCloudinary(uri, username)
                }

                // 4. Save custom user profile in MongoDB
                val registrationSuccess = registerUserInBackend(
                    firebaseUser.uid,
                    email,
                    username,
                    displayName,
                    profilePicUrl,
                    bio
                )

                if (registrationSuccess) {
                    // Sync premium state locally
                    try {
                        PremiumManager.checkVersionAndFetchDashboard()
                    } catch (e: Exception) {
                        e.printStackTrace()
                    }
                    onRegistrationSuccess()
                } else {
                    // Cleanup user in Firebase if DB registration fails
                    withContext(Dispatchers.IO) {
                        firebaseUser.delete()
                    }
                    showError("Registration failed on server database. Please try again.")
                }

            } catch (e: Exception) {
                e.printStackTrace()
                val rootCause = e.cause ?: e
                val friendlyMsg = when (rootCause) {
                    is com.google.firebase.auth.FirebaseAuthUserCollisionException -> {
                        "An account with this email already exists."
                    }
                    is com.google.firebase.auth.FirebaseAuthWeakPasswordException -> {
                        "Password is too weak. Please use a stronger password."
                    }
                    is com.google.firebase.auth.FirebaseAuthInvalidCredentialsException -> {
                        "Invalid email address format."
                    }
                    else -> {
                        rootCause.localizedMessage ?: "Registration failed"
                    }
                }
                showError("Error: $friendlyMsg")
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

    private suspend fun uploadImageToCloudinary(uri: Uri, username: String): String = withContext(Dispatchers.IO) {
        val inputStream = contentResolver.openInputStream(uri) ?: return@withContext ""
        val byteBuffer = ByteArrayOutputStream()
        val buffer = ByteArray(1024)
        var len: Int
        while (inputStream.read(buffer).also { len = it } != -1) {
            byteBuffer.write(buffer, 0, len)
        }
        val imageBytes = byteBuffer.toByteArray()

        val token = FirebaseManager.getJwtToken() ?: return@withContext ""
        val client = OkHttpClient()
        val fileBody = imageBytes.toRequestBody("image/*".toMediaTypeOrNull())
        val requestBody = MultipartBody.Builder()
            .setType(MultipartBody.FORM)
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

    private fun onRegistrationSuccess() {
        Toast.makeText(this, "Registration Successful!", Toast.LENGTH_SHORT).show()
        val intent = Intent(this, MainActivity::class.java)
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
        startActivity(intent)
        finish()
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
