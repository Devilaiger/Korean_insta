package com.seoulentertainment.app.ui.premium

import android.annotation.SuppressLint
import android.os.Bundle
import android.webkit.JavascriptInterface
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.google.firebase.auth.FirebaseAuth
import com.seoulentertainment.app.MainActivity
import com.seoulentertainment.app.utils.premium.PremiumManager
import kotlinx.coroutines.launch

class PremiumSubscriptionActivity : AppCompatActivity() {

    private lateinit var webView: WebView

    @SuppressLint("SetJavaScriptEnabled")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        webView = WebView(this)
        setContentView(webView)

        webView.settings.apply {
            javaScriptEnabled = true
            domStorageEnabled = true
            useWideViewPort = true
            loadWithOverviewMode = true
        }

        webView.webViewClient = WebViewClient()

        // Expose JavaScript Interface to verify success callbacks
        webView.addJavascriptInterface(PaymentInterface(), "Android")

        val uid = FirebaseAuth.getInstance().currentUser?.uid ?: ""
        val email = FirebaseAuth.getInstance().currentUser?.email ?: ""
        val checkoutUrl = "${PremiumManager.WORKER_BASE_URL}/payment/checkout?uid=$uid&email=$email"

        webView.loadUrl(checkoutUrl)
    }

    inner class PaymentInterface {
        @JavascriptInterface
        fun onPaymentSuccess() {
            runOnUiThread {
                Toast.makeText(this@PremiumSubscriptionActivity, "Processing payment success...", Toast.LENGTH_SHORT).show()
                lifecycleScope.launch {
                    try {
                        PremiumManager.checkVersionAndFetchDashboard()
                        Toast.makeText(this@PremiumSubscriptionActivity, "Premium Upgraded successfully!", Toast.LENGTH_LONG).show()
                        MainActivity.reloadAccountEvent.invoke(true)
                        MainActivity.reloadHomeEvent.invoke(true)
                    } catch (e: Exception) {
                        e.printStackTrace()
                        Toast.makeText(this@PremiumSubscriptionActivity, "Syncing upgraded status failed. Please reload dashboard.", Toast.LENGTH_LONG).show()
                    }
                    finish()
                }
            }
        }
    }

    override fun onDestroy() {
        webView.destroy()
        super.onDestroy()
    }
}
