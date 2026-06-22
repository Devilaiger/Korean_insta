package com.seoulentertainment.app.ui.premium

import android.content.Intent
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.View
import android.widget.Toast
import androidx.core.view.isVisible
import androidx.lifecycle.lifecycleScope
import com.seoulentertainment.app.MainActivity
import com.seoulentertainment.app.databinding.FragmentPremiumDashboardBinding
import com.seoulentertainment.app.ui.BaseFragment
import com.seoulentertainment.app.utils.premium.FirebaseManager
import com.seoulentertainment.app.utils.premium.PremiumManager
import kotlinx.coroutines.launch

class DashboardFragment : BaseFragment<FragmentPremiumDashboardBinding>(
    BindingCreator.Inflate(FragmentPremiumDashboardBinding::inflate)
) {
    private var handler: Handler? = null
    private var countdownRunnable: Runnable? = null
    private var secondsRemaining = 0L

    override fun fixLayout(view: View) = Unit

    override fun onBindingCreated(binding: FragmentPremiumDashboardBinding) {
        setupClickListeners()
        updateUiFromCache()
        refreshDashboardData()
    }

    private fun setupClickListeners() {
        binding?.apply {
            upgradePremiumBtn.setOnClickListener {
                val intent = Intent(requireContext(), PremiumSubscriptionActivity::class.java)
                startActivity(intent)
            }

            editProfileBtn.setOnClickListener {
                val intent = Intent(requireContext(), ProfileEditActivity::class.java)
                startActivity(intent)
            }

            logoutBtn.setOnClickListener {
                FirebaseManager.logout()
                Toast.makeText(requireContext(), "Logged out successfully", Toast.LENGTH_SHORT).show()
                val intent = Intent(requireContext(), LoginActivity::class.java)
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
                startActivity(intent)
                activity?.finish()
            }
        }
    }


    private fun updateUiFromCache() {
        val binding = binding ?: return
        val role = PremiumManager.getUserRole()
        val email = FirebaseManager.currentUser?.email ?: "Not logged in"
        val badge = PremiumManager.getPremiumBadge()

        val badgeText = when (badge) {
            "gold_crown" -> " 👑 Premium Supporter"
            "supporter_star" -> " ⭐ App Donator"
            else -> ""
        }
        binding.userEmailText.text = "$email$badgeText"

        if (role == PremiumManager.UserRole.PREMIUM || PremiumManager.isSupporter()) {
            binding.roleBadgeText.text = if (role == PremiumManager.UserRole.PREMIUM) "Premium Member" else "Donation Supporter"
            setCardGradient(binding.statusCardBg, "#6c5ce7", "#a8a5e6")
            binding.creditsCard.isVisible = false
            binding.upgradePremiumBtn.text = "Premium Active"
            binding.upgradePremiumBtn.isEnabled = false
        } else {
            binding.roleBadgeText.text = "Free Tier Member"
            setCardGradient(binding.statusCardBg, "#2c3e50", "#34495e")
            binding.creditsCard.isVisible = true
            binding.upgradePremiumBtn.text = "Upgrade to Premium (₹99)"
            binding.upgradePremiumBtn.isEnabled = true

            val remaining = PremiumManager.getCreditsRemaining()
            val consumed = PremiumManager.getCreditsConsumed()
            val unlocked = PremiumManager.getUnlockedTitlesCount()

            binding.creditsRemainingText.text = "$remaining / 5 Remaining"
            binding.creditsProgress.progress = remaining
            binding.creditsConsumedText.text = consumed.toString()
            binding.unlockedTitlesText.text = unlocked.toString()

            secondsRemaining = PremiumManager.getNextRefreshSeconds()
            startCountdownTimer()
        }
    }

    private fun setCardGradient(view: View, startColorHex: String, endColorHex: String) {
        val gd = GradientDrawable(
            GradientDrawable.Orientation.TL_BR,
            intArrayOf(Color.parseColor(startColorHex), Color.parseColor(endColorHex))
        )
        gd.cornerRadius = 0f
        view.background = gd
    }

    private fun refreshDashboardData() {
        lifecycleScope.launch {
            try {
                PremiumManager.checkVersionAndFetchDashboard()
                updateUiFromCache()
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    private fun startCountdownTimer() {
        stopCountdownTimer()
        if (secondsRemaining <= 0) {
            binding?.refreshTimerText?.text = "+1 Credit refresh is due!"
            return
        }

        handler = Handler(Looper.getMainLooper())
        countdownRunnable = object : Runnable {
            override fun run() {
                if (secondsRemaining <= 0) {
                    binding?.refreshTimerText?.text = "Credit refreshing..."
                    refreshDashboardData()
                    return
                }

                val days = secondsRemaining / (24 * 3600)
                val hours = (secondsRemaining % (24 * 3600)) / 3600
                val minutes = (secondsRemaining % 3600) / 60
                val seconds = secondsRemaining % 60

                binding?.refreshTimerText?.text = String.format(
                    "+1 Credit in %dd %02dh %02dm %02ds",
                    days, hours, minutes, seconds
                )

                secondsRemaining--
                handler?.postDelayed(this, 1000)
            }
        }
        handler?.post(countdownRunnable!!)
    }

    private fun stopCountdownTimer() {
        handler?.removeCallbacksAndMessages(null)
        handler = null
        countdownRunnable = null
    }

    override fun onResume() {
        super.onResume()
        refreshDashboardData()
    }

    override fun onDestroyView() {
        stopCountdownTimer()
        super.onDestroyView()
    }
}
