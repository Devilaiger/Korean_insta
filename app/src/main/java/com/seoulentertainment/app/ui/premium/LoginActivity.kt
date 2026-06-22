package com.seoulentertainment.app.ui.premium

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.auth.api.signin.GoogleSignInAccount
import com.google.android.gms.auth.api.signin.GoogleSignInClient
import com.google.android.gms.auth.api.signin.GoogleSignInOptions
import com.google.android.gms.common.api.ApiException
import com.google.firebase.FirebaseException
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.auth.PhoneAuthCredential
import com.google.firebase.auth.PhoneAuthOptions
import com.google.firebase.auth.PhoneAuthProvider
import com.seoulentertainment.app.MainActivity
import com.seoulentertainment.app.R
import com.seoulentertainment.app.databinding.ActivityLoginBinding
import com.seoulentertainment.app.utils.premium.PremiumManager
import com.seoulentertainment.app.utils.premium.ProfileNotCreatedException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.util.concurrent.TimeUnit


class LoginActivity : AppCompatActivity() {

    private lateinit var binding: ActivityLoginBinding
    private lateinit var auth: FirebaseAuth
    private var googleSignInClient: GoogleSignInClient? = null

    private var verificationId: String? = null
    private var forceResendingToken: PhoneAuthProvider.ForceResendingToken? = null
    private lateinit var callbacks: PhoneAuthProvider.OnVerificationStateChangedCallbacks

    private val googleSignInLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == RESULT_OK) {
            val task = GoogleSignIn.getSignedInAccountFromIntent(result.data)
            try {
                val account = task.getResult(ApiException::class.java)!!
                firebaseAuthWithGoogle(account)
            } catch (e: ApiException) {
                showError("Google sign in failed: ${e.message}")
            }
        } else {
            showLoading(false)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)

        auth = FirebaseAuth.getInstance()
        setupGoogleSignIn()
        setupPhoneAuthCallbacks()

        // Toggle between Email and Phone views
        binding.phoneToggleBtn.setOnClickListener {
            binding.emailLoginContainer.visibility = View.GONE
            binding.phoneLoginContainer.visibility = View.VISIBLE
        }

        binding.backToEmailBtn.setOnClickListener {
            binding.phoneLoginContainer.visibility = View.GONE
            binding.emailLoginContainer.visibility = View.VISIBLE
        }

        binding.loginBtn.setOnClickListener {
            performEmailOrUsernameLogin()
        }

        binding.registerBtn.setOnClickListener {
            // Launch RegisterActivity instead of inline register
            startActivity(Intent(this, RegisterActivity::class.java))
        }

        binding.googleSignInBtn.setOnClickListener {
            startGoogleSignIn()
        }

        binding.phoneAuthBtn.setOnClickListener {
            if (verificationId == null) {
                startPhoneVerification()
            } else {
                verifyOtpCode()
            }
        }
    }

    private fun setupGoogleSignIn() {
        try {
            val gso = GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
                .requestIdToken(getString(R.string.default_web_client_id))
                .requestEmail()
                .build()
            googleSignInClient = GoogleSignIn.getClient(this, gso)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun startGoogleSignIn() {
        googleSignInClient?.let { client ->
            showLoading(true)
            val signInIntent = client.signInIntent
            googleSignInLauncher.launch(signInIntent)
        } ?: run {
            showError("Google Play Services not available. Please use Email/Password.")
        }
    }

    private fun firebaseAuthWithGoogle(acct: GoogleSignInAccount) {
        val credential = GoogleAuthProvider.getCredential(acct.idToken, null)
        auth.signInWithCredential(credential)
            .addOnCompleteListener(this) { task ->
                if (task.isSuccessful) {
                    checkUserProfileAndRedirect()
                } else {
                    showError("Firebase Google Auth Failed: ${task.exception?.message}")
                }
            }
    }

    private fun performEmailOrUsernameLogin() {
        val input = binding.emailInput.text.toString().trim()
        val password = binding.passwordInput.text.toString().trim()

        if (input.isEmpty() || password.isEmpty()) {
            showError("Please fill in all fields")
            return
        }

        showLoading(true)

        lifecycleScope.launch {
            try {
                val email = if (input.contains("@")) {
                    input
                } else {
                    // It's a username, look up the email
                    val resolvedEmail = lookupEmailByUsername(input)
                    if (resolvedEmail == null) {
                        showError("Username not found. First time use? Create an account.")
                        return@launch
                    }
                    resolvedEmail
                }

                auth.signInWithEmailAndPassword(email, password)
                    .addOnCompleteListener(this@LoginActivity) { task ->
                        if (task.isSuccessful) {
                            checkUserProfileAndRedirect()
                        } else {
                            val exception = task.exception
                            val friendlyMsg = when (exception) {
                                is com.google.firebase.auth.FirebaseAuthInvalidUserException -> {
                                    "Account does not exist. Please tap 'Create Account' first."
                                }
                                is com.google.firebase.auth.FirebaseAuthInvalidCredentialsException -> {
                                    "Incorrect password or email. Please check your credentials."
                                }
                                else -> {
                                    exception?.localizedMessage ?: "Unknown error"
                                }
                            }
                            showError("Login Failed: $friendlyMsg")
                        }
                    }
            } catch (e: Exception) {
                e.printStackTrace()
                showError("Login failed: ${e.message}")
            }
        }
    }

    private suspend fun lookupEmailByUsername(username: String): String? = withContext(Dispatchers.IO) {
        val client = okhttp3.OkHttpClient()
        val request = okhttp3.Request.Builder()
            .url("${PremiumManager.WORKER_BASE_URL}/user/lookup-email?username=${username.lowercase()}")
            .get()
            .build()

        try {
            client.newCall(request).execute().use { response ->
                if (response.isSuccessful) {
                    val body = response.body?.string() ?: ""
                    val json = JSONObject(body)
                    return@withContext json.getString("email")
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        null
    }

    private fun checkUserProfileAndRedirect() {
        lifecycleScope.launch {
            try {
                // Fetch dashboard to see if user exists in MongoDB
                PremiumManager.checkVersionAndFetchDashboard()
                onLoginSuccess()
            } catch (e: ProfileNotCreatedException) {
                // User profile does not exist in MongoDB, redirect to setup
                Toast.makeText(this@LoginActivity, "Welcome! Let's setup your profile.", Toast.LENGTH_SHORT).show()
                val intent = Intent(this@LoginActivity, ProfileSetupActivity::class.java)
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
                startActivity(intent)
                finish()
            } catch (e: Exception) {
                e.printStackTrace()
                // In case of other errors (e.g. server temporary down), log in to main anyway
                onLoginSuccess()
            }
        }
    }

    private fun onLoginSuccess() {
        Toast.makeText(this, "Welcome!", Toast.LENGTH_SHORT).show()
        val intent = Intent(this, MainActivity::class.java)
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
        startActivity(intent)
        finish()
    }

    private fun setupPhoneAuthCallbacks() {
        callbacks = object : PhoneAuthProvider.OnVerificationStateChangedCallbacks() {
            override fun onVerificationCompleted(credential: PhoneAuthCredential) {
                signInWithPhoneAuthCredential(credential)
            }

            override fun onVerificationFailed(e: FirebaseException) {
                showError("Phone verification failed: ${e.message}")
            }

            override fun onCodeSent(
                verId: String,
                token: PhoneAuthProvider.ForceResendingToken
            ) {
                verificationId = verId
                forceResendingToken = token
                
                binding.phoneInput.isEnabled = false
                binding.otpInput.visibility = View.VISIBLE
                binding.phoneAuthBtn.text = "Verify Code"
                showLoading(false)
                Toast.makeText(this@LoginActivity, "Verification code sent!", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun startPhoneVerification() {
        val phoneNumber = binding.phoneInput.text.toString().trim()
        if (phoneNumber.isEmpty()) {
            showError("Please enter a phone number with country code")
            return
        }

        showLoading(true)
        val options = PhoneAuthOptions.newBuilder(auth)
            .setPhoneNumber(phoneNumber)
            .setTimeout(60L, TimeUnit.SECONDS)
            .setActivity(this)
            .setCallbacks(callbacks)
            .build()
        PhoneAuthProvider.verifyPhoneNumber(options)
    }

    private fun verifyOtpCode() {
        val code = binding.otpInput.text.toString().trim()
        if (code.isEmpty()) {
            showError("Please enter the verification code")
            return
        }
        val id = verificationId ?: return
        showLoading(true)
        val credential = PhoneAuthProvider.getCredential(id, code)
        signInWithPhoneAuthCredential(credential)
    }

    private fun signInWithPhoneAuthCredential(credential: PhoneAuthCredential) {
        auth.signInWithCredential(credential)
            .addOnCompleteListener(this) { task ->
                if (task.isSuccessful) {
                    checkUserProfileAndRedirect()
                } else {
                    showError("Phone verification sign in failed: ${task.exception?.message}")
                }
            }
    }

    private fun showLoading(show: Boolean) {
        binding.loadingSpinner.visibility = if (show) View.VISIBLE else View.GONE
        binding.inputCard.isEnabled = !show
        binding.googleSignInBtn.isEnabled = !show
        binding.phoneToggleBtn.isEnabled = !show
        binding.phoneInput.isEnabled = !show && verificationId == null
        binding.otpInput.isEnabled = !show
        binding.phoneAuthBtn.isEnabled = !show
    }

    private fun showError(message: String) {
        showLoading(false)
        Toast.makeText(this, message, Toast.LENGTH_LONG).show()
    }
}

