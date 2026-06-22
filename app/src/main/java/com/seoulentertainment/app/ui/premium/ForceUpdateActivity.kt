package com.seoulentertainment.app.ui.premium

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.activity.OnBackPressedCallback
import androidx.appcompat.app.AppCompatActivity
import com.seoulentertainment.app.databinding.ActivityForceUpdateBinding

class ForceUpdateActivity : AppCompatActivity() {

    private lateinit var binding: ActivityForceUpdateBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityForceUpdateBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val updateUrl = intent.getStringExtra(EXTRA_UPDATE_URL) ?: "https://github.com"

        binding.updateNowBtn.setOnClickListener {
            try {
                val intent = Intent(Intent.ACTION_VIEW, Uri.parse(updateUrl))
                startActivity(intent)
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }

        // Intercept back button to prevent dismissing the force update screen
        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                // Do nothing to block back button
            }
        })
    }

    companion object {
        const val EXTRA_UPDATE_URL = "extra_update_url"
    }
}
