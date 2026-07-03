package com.seoulentertainment.app.ui.settings

import android.content.Intent
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.util.Log
import android.view.View
import android.widget.ImageView
import android.widget.Toast
import androidx.annotation.StringRes
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.launch
import com.seoulentertainment.app.utils.premium.PremiumManager
import com.seoulentertainment.app.utils.premium.WatchHistorySyncManager
import com.seoulentertainment.app.ui.premium.PremiumSubscriptionActivity
import com.seoulentertainment.app.ui.premium.ProfileEditActivity
import com.seoulentertainment.app.ui.premium.LoginActivity
import com.seoulentertainment.app.ui.premium.UnlockHistoryActivity
import androidx.core.view.children
import androidx.core.view.updateLayoutParams
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.seoulentertainment.app.app
import com.seoulentertainment.app.databinding.DialogFollowListBinding
import com.seoulentertainment.app.databinding.ItemInstaUserBinding
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import androidx.preference.Preference
import androidx.preference.PreferenceFragmentCompat
import com.google.android.material.appbar.AppBarLayout
import com.google.android.material.appbar.MaterialToolbar
import com.seoulentertainment.app.BuildConfig
import com.seoulentertainment.app.R
import com.seoulentertainment.app.databinding.MainSettingsBinding
import com.seoulentertainment.app.mvvm.logError
import com.seoulentertainment.app.mvvm.safe
import com.seoulentertainment.app.syncproviders.AccountManager
import com.seoulentertainment.app.syncproviders.AuthRepo
import com.seoulentertainment.app.ui.BaseFragment
import com.seoulentertainment.app.ui.home.HomeFragment.Companion.errorProfilePic
import com.seoulentertainment.app.ui.settings.Globals.EMULATOR
import com.seoulentertainment.app.ui.settings.Globals.PHONE
import com.seoulentertainment.app.ui.settings.Globals.TV
import com.seoulentertainment.app.ui.settings.Globals.isLandscape
import com.seoulentertainment.app.ui.settings.Globals.isLayout
import com.seoulentertainment.app.utils.DataStoreHelper
import com.seoulentertainment.app.utils.GitInfo.currentCommitHash
import com.seoulentertainment.app.utils.ImageLoader.loadImage
import com.seoulentertainment.app.utils.UIHelper.clipboardHelper
import com.seoulentertainment.app.utils.UIHelper.fixSystemBarsPadding
import com.seoulentertainment.app.utils.UIHelper.navigate
import com.seoulentertainment.app.utils.UIHelper.toPx
import com.seoulentertainment.app.ui.insta.InstaFragment.InstaFeedItem
import com.seoulentertainment.app.ui.insta.ProfilePostGridAdapter
import com.seoulentertainment.app.ui.insta.UserProfileActivity
import com.seoulentertainment.app.ui.insta.FollowListActivity
import com.seoulentertainment.app.ui.player.DownloadedPlayerActivity
import com.seoulentertainment.app.utils.premium.FirebaseManager
import android.widget.TextView
import android.graphics.Typeface
import android.net.Uri
import android.content.res.ColorStateList
import androidx.core.content.ContextCompat
import com.seoulentertainment.app.utils.getImageFromDrawable
import com.seoulentertainment.app.utils.txt
import java.io.File
import java.text.DateFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

class SettingsFragment : BaseFragment<MainSettingsBinding>(
    BaseFragment.BindingCreator.Inflate(MainSettingsBinding::inflate)
) {
    private var handler: Handler? = null
    private var countdownRunnable: Runnable? = null
    private var secondsRemaining = 0L
    private var isCreditsExpanded = false
    private val postsList = mutableListOf<InstaFeedItem>()
    private lateinit var gridAdapter: ProfilePostGridAdapter
    companion object {
        fun PreferenceFragmentCompat?.getPref(id: Int): Preference? {
            if (this == null) return null
            return try {
                findPreference(getString(id))
            } catch (e: Exception) {
                logError(e)
                null
            }
        }

        /**
         * Hide many Preferences on selected layouts.
         **/
        fun PreferenceFragmentCompat?.hidePrefs(ids: List<Int>, layoutFlags: Int) {
            if (this == null) return

            try {
                ids.forEach {
                    getPref(it)?.isVisible = !isLayout(layoutFlags)
                }
            } catch (e: Exception) {
                logError(e)
            }
        }

        /**
         * Hide the [Preference] on selected layouts.
         * @return [Preference] if visible otherwise null.
         *
         * [hideOn] is usually followed by some actions on the preference which are mostly
         * unnecessary when the preference is disabled for the said layout thus returning null.
         **/
        fun Preference?.hideOn(layoutFlags: Int): Preference? {
            if (this == null) return null
            this.isVisible = !isLayout(layoutFlags)
            return if(this.isVisible) this else null
        }

        /**
         * On TV you cannot properly scroll to the bottom of settings, this fixes that.
         * */
        fun PreferenceFragmentCompat.setPaddingBottom() {
            if (isLayout(TV or EMULATOR)) {
                listView?.setPadding(0, 0, 0, 100.toPx)
            }
        }

        fun PreferenceFragmentCompat.setToolBarScrollFlags() {
            if (isLayout(TV or EMULATOR)) {
                val settingsAppbar = view?.findViewById<MaterialToolbar>(R.id.settings_toolbar)

                settingsAppbar?.updateLayoutParams<AppBarLayout.LayoutParams> {
                    scrollFlags = AppBarLayout.LayoutParams.SCROLL_FLAG_NO_SCROLL
                }
            }
        }

        fun Fragment?.setToolBarScrollFlags() {
            if (isLayout(TV or EMULATOR)) {
                val settingsAppbar = this?.view?.findViewById<MaterialToolbar>(R.id.settings_toolbar)

                settingsAppbar?.updateLayoutParams<AppBarLayout.LayoutParams> {
                    scrollFlags = AppBarLayout.LayoutParams.SCROLL_FLAG_NO_SCROLL
                }
            }
        }

        fun Fragment?.setUpToolbar(title: String) {
            if (this == null) return
            val settingsToolbar = view?.findViewById<MaterialToolbar>(R.id.settings_toolbar) ?: return

            settingsToolbar.apply {
                setTitle(title)
                if (isLayout(PHONE or EMULATOR)) {
                    setNavigationIcon(R.drawable.ic_baseline_arrow_back_24)
                    setNavigationOnClickListener {
                        activity?.onBackPressedDispatcher?.onBackPressed()
                    }
                }
            }
        }

        fun Fragment?.setUpToolbar(@StringRes title: Int) {
            if (this == null) return
            val settingsToolbar = view?.findViewById<MaterialToolbar>(R.id.settings_toolbar) ?: return

            settingsToolbar.apply {
                setTitle(title)
                if (isLayout(PHONE or EMULATOR)) {
                    setNavigationIcon(R.drawable.ic_baseline_arrow_back_24)
                    children.firstOrNull { it is ImageView }?.tag = getString(R.string.tv_no_focus_tag)
                    setNavigationOnClickListener {
                        safe { activity?.onBackPressedDispatcher?.onBackPressed() }
                    }
                }
            }
        }

        fun Fragment.setSystemBarsPadding() {
            view?.let {
                fixSystemBarsPadding(
                    it,
                    padLeft = isLayout(TV or EMULATOR),
                    padBottom = isLandscape()
                )
            }
        }

        fun getFolderSize(dir: File): Long {
            var size: Long = 0
            dir.listFiles()?.let {
                for (file in it) {
                    size += if (file.isFile) {
                        // System.out.println(file.getName() + " " + file.length());
                        file.length()
                    } else getFolderSize(file)
                }
            }

            return size
        }
    }


    override fun fixLayout(view: View) {
        fixSystemBarsPadding(
            view,
            padBottom = isLandscape(),
            padLeft = isLayout(TV or EMULATOR)
        )
    }

    override fun onBindingCreated(binding: MainSettingsBinding) {
        fun navigate(id: Int) {
            activity?.navigate(id, Bundle())
        }

        setupClickListeners(binding)
        updateUiFromCache()
        setupRecyclerView(binding)
        loadUserPosts()
        refreshDashboardData()

        binding.swipeRefreshLayout.setOnRefreshListener {
            lifecycleScope.launch {
                try {
                    PremiumManager.checkVersionAndFetchDashboard()
                    updateUiFromCache()
                    loadUserPosts()
                    WatchHistorySyncManager.syncWatchHistory()
                    com.seoulentertainment.app.utils.premium.BookmarkSyncManager.syncBookmarks()
                } catch (e: Exception) {
                    e.printStackTrace()
                } finally {
                    binding.swipeRefreshLayout.isRefreshing = false
                }
            }
        }

        binding.apply {
            // Default focus on TV
            if (isLayout(TV)) {
                editProfileBtn.requestFocus()
            }
        }

        val appVersion = BuildConfig.VERSION_NAME
        val commitHash = activity?.currentCommitHash() ?: ""
        val buildTimestamp = SimpleDateFormat.getDateTimeInstance(DateFormat.LONG, DateFormat.LONG,
            Locale.getDefault()
        ).apply { timeZone = TimeZone.getTimeZone("UTC")
        }.format(Date(BuildConfig.BUILD_DATE)).replace("UTC", "")

        binding.appVersion.text = appVersion
        binding.buildDate.text = buildTimestamp
        binding.commitHash.text = commitHash
        binding.appVersionInfo.setOnLongClickListener {
            clipboardHelper(txt(R.string.extension_version), "$appVersion $commitHash $buildTimestamp")
            true
        }
    }

    private fun setupClickListeners(binding: MainSettingsBinding) {
        binding.apply {
            editProfileBtn.setOnClickListener {
                val intent = Intent(requireContext(), ProfileEditActivity::class.java)
                startActivity(intent)
            }


            settingsMenuBtn.setOnClickListener { view ->
                showSettingsMenu(view)
            }

            creditsToggleHeader.setOnClickListener {
                isCreditsExpanded = !isCreditsExpanded
                updateCreditsExpansionState(binding)
            }

            settingsProfilePic.setOnClickListener {
                val dialog = android.app.Dialog(requireContext(), android.R.style.Theme_Translucent_NoTitleBar_Fullscreen)
                dialog.setContentView(R.layout.dialog_profile_zoom)
                
                val zoomImage = dialog.findViewById<ImageView>(R.id.zoom_image)
                val zoomRoot = dialog.findViewById<View>(R.id.zoom_root)
                val zoomContainer = dialog.findViewById<View>(R.id.zoom_container)
                val zoomEditBtn = dialog.findViewById<View>(R.id.zoom_edit_btn)
                
                val profilePicUrl = PremiumManager.getProfilePicUrl()
                if (profilePicUrl.isNotEmpty()) {
                    zoomImage.loadImage(profilePicUrl)
                } else {
                    val currentAccount = try {
                        DataStoreHelper.accounts.firstOrNull {
                            it.keyIndex == DataStoreHelper.selectedKeyIndex
                        } ?: activity?.let { DataStoreHelper.getDefaultAccount(it) }
                    } catch (t: IllegalStateException) {
                        null
                    }
                    zoomImage.loadImage(currentAccount?.image)
                }
                
                zoomContainer.setOnClickListener { }
                
                zoomRoot.setOnClickListener {
                    zoomContainer.animate()
                        .scaleX(0f)
                        .scaleY(0f)
                        .alpha(0f)
                        .setDuration(250)
                        .setInterpolator(android.view.animation.AccelerateInterpolator())
                        .withEndAction {
                            dialog.dismiss()
                        }
                        .start()
                }
                
                zoomEditBtn.setOnClickListener {
                    zoomContainer.animate()
                        .scaleX(0f)
                        .scaleY(0f)
                        .alpha(0f)
                        .setDuration(250)
                        .setInterpolator(android.view.animation.AccelerateInterpolator())
                        .withEndAction {
                            dialog.dismiss()
                            val intent = Intent(requireContext(), ProfileEditActivity::class.java)
                            startActivity(intent)
                        }
                        .start()
                }
                
                dialog.show()
                
                zoomContainer.scaleX = 0f
                zoomContainer.scaleY = 0f
                zoomContainer.alpha = 0f
                zoomContainer.animate()
                    .scaleX(1f)
                    .scaleY(1f)
                    .alpha(1f)
                    .setDuration(300)
                    .setInterpolator(android.view.animation.DecelerateInterpolator())
                    .start()
            }
        }
    }

    private fun showSettingsMenu(anchor: View) {
        val context = requireContext()
        val inflater = android.view.LayoutInflater.from(context)
        val popupView = inflater.inflate(R.layout.popup_settings_menu, null)
        
        val menuEditProfile = popupView.findViewById<View>(R.id.menu_edit_profile)
        val menuGeneral = popupView.findViewById<View>(R.id.menu_general)
        val menuUpdates = popupView.findViewById<View>(R.id.menu_updates)
        val menuUpgrade = popupView.findViewById<View>(R.id.menu_upgrade)
        val menuUpgradeText = popupView.findViewById<android.widget.TextView>(R.id.menu_upgrade_text)
        val menuLogout = popupView.findViewById<View>(R.id.menu_logout)
        val menuDivider = popupView.findViewById<View>(R.id.menu_divider)

        val role = PremiumManager.getUserRole()
        val isPremium = role == PremiumManager.UserRole.PREMIUM || PremiumManager.isSupporter()

        if (isPremium) {
            menuUpgrade.visibility = View.GONE
            menuDivider.visibility = View.GONE
        } else {
            menuUpgrade.visibility = View.VISIBLE
            menuDivider.visibility = View.VISIBLE
            menuUpgradeText.text = "Upgrade to Premium (₹99)"
        }

        val popupWindow = android.widget.PopupWindow(
            popupView,
            android.view.ViewGroup.LayoutParams.WRAP_CONTENT,
            android.view.ViewGroup.LayoutParams.WRAP_CONTENT,
            true
        )

        popupWindow.setBackgroundDrawable(android.graphics.drawable.ColorDrawable(android.graphics.Color.TRANSPARENT))
        popupWindow.elevation = 8.toPx.toFloat()

        menuEditProfile.setOnClickListener {
            popupWindow.dismiss()
            val intent = Intent(context, ProfileEditActivity::class.java)
            startActivity(intent)
        }

        menuGeneral.setOnClickListener {
            popupWindow.dismiss()
            activity?.navigate(R.id.action_navigation_global_to_navigation_settings_general)
        }

        menuUpdates.setOnClickListener {
            popupWindow.dismiss()
            activity?.navigate(R.id.action_navigation_global_to_navigation_settings_updates)
        }

        menuUpgrade.setOnClickListener {
            popupWindow.dismiss()
            val intent = Intent(context, PremiumSubscriptionActivity::class.java)
            startActivity(intent)
        }

        menuLogout.setOnClickListener {
            popupWindow.dismiss()
            com.seoulentertainment.app.utils.premium.FirebaseManager.logout()
            Toast.makeText(context, "Logged out successfully", Toast.LENGTH_SHORT).show()
            val intent = Intent(context, LoginActivity::class.java)
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
            startActivity(intent)
            activity?.finish()
        }

        popupWindow.showAsDropDown(anchor, (-180).toPx, 8.toPx)
    }

    private fun updateUiFromCache() {
        val binding = binding ?: return
        val role = PremiumManager.getUserRole()
        val email = com.seoulentertainment.app.utils.premium.FirebaseManager.currentUser?.email ?: "Not logged in"
        
        // The free tier box (statusCard) is always hidden/gone
        binding.statusCard.visibility = View.GONE

        // Bind Followers and Following counts and click listeners
        binding.profileFollowersCount.text = PremiumManager.getFollowersCount().toString()
        binding.profileFollowingCount.text = PremiumManager.getFollowingCount().toString()

        binding.profileFollowersLayout.setOnClickListener {
            val username = PremiumManager.getUsername()
            if (username.isNotEmpty()) {
                val intent = Intent(requireContext(), FollowListActivity::class.java).apply {
                    putExtra("username", username)
                    putExtra("isFollowers", true)
                }
                startActivity(intent)
            }
        }
        binding.profileFollowingLayout.setOnClickListener {
            val username = PremiumManager.getUsername()
            if (username.isNotEmpty()) {
                val intent = Intent(requireContext(), FollowListActivity::class.java).apply {
                    putExtra("username", username)
                    putExtra("isFollowers", false)
                }
                startActivity(intent)
            }
        }

        binding.editProfileBtn.visibility = View.GONE

        if (role == PremiumManager.UserRole.PREMIUM || PremiumManager.isSupporter()) {
            binding.creditsToggleHeader.visibility = View.GONE
            binding.creditsContentLayout.visibility = View.GONE
        } else {
            binding.creditsToggleHeader.visibility = View.VISIBLE
            updateCreditsExpansionState(binding)

            binding.creditsCard.visibility = View.VISIBLE
            binding.statsLayout.visibility = View.VISIBLE

            val remaining = PremiumManager.getCreditsRemaining()
            val consumed = PremiumManager.getCreditsConsumed()
            val unlocked = PremiumManager.getUnlockedTitlesCount()

            binding.creditsRemainingText.text = "$remaining / 5 Remaining"
            binding.creditsProgress.progress = remaining
            binding.creditsConsumedText.text = consumed.toString()
            binding.unlockedTitlesText.text = unlocked.toString()

            binding.unlockedTitlesCard.setOnClickListener {
                val intent = Intent(requireContext(), UnlockHistoryActivity::class.java)
                startActivity(intent)
            }

            secondsRemaining = PremiumManager.getNextRefreshSeconds()
            startCountdownTimer()
        }

        // Bind profile picture, display name, username from PremiumManager
        val profilePicUrl = PremiumManager.getProfilePicUrl()
        val displayName = PremiumManager.getDisplayName()
        val username = PremiumManager.getUsername()

        // 1. Top Header Title displays the username (no @ prefix, My Profile is gone)
        if (username.isNotEmpty()) {
            binding.settingsHeaderTitle.text = username
        } else {
            binding.settingsHeaderTitle.text = if (displayName.isNotEmpty()) displayName else "My Profile"
        }

        if (profilePicUrl.isNotEmpty()) {
            binding.settingsProfilePic.loadImage(profilePicUrl) {
                error { getImageFromDrawable(context ?: return@error null, errorProfilePic) }
            }
        } else {
            // display local or account manager picture if empty
            if (!hasProfilePictureFromAccountManagers(AccountManager.allApis)) {
                val currentAccount = try {
                    DataStoreHelper.accounts.firstOrNull {
                        it.keyIndex == DataStoreHelper.selectedKeyIndex
                    } ?: activity?.let { DataStoreHelper.getDefaultAccount(it) }
                } catch (t: IllegalStateException) {
                    null
                }
                binding.settingsProfilePic.loadImage(currentAccount?.image)
            }
        }

        // 2. Profile name beside the badge
        if (displayName.isNotEmpty()) {
            binding.settingsProfileText.text = displayName
        } else {
            // fallback
            if (!hasProfilePictureFromAccountManagers(AccountManager.allApis)) {
                val currentAccount = try {
                    DataStoreHelper.accounts.firstOrNull {
                        it.keyIndex == DataStoreHelper.selectedKeyIndex
                    } ?: activity?.let { DataStoreHelper.getDefaultAccount(it) }
                } catch (t: IllegalStateException) {
                    null
                }
                binding.settingsProfileText.text = currentAccount?.name
            }
        }

        // 3. Show a shining badge beside the name for premium members or donators
        if (role == PremiumManager.UserRole.PREMIUM) {
            binding.settingsProfileBadge.visibility = View.VISIBLE
            binding.settingsProfileBadge.text = "👑 PREMIUM"
            binding.settingsProfileBadge.setBackgroundResource(R.drawable.bg_premium_badge)
        } else if (PremiumManager.isSupporter()) {
            binding.settingsProfileBadge.visibility = View.VISIBLE
            binding.settingsProfileBadge.text = "⭐ DONATOR"
            binding.settingsProfileBadge.setBackgroundResource(R.drawable.bg_donator_badge)
        } else {
            binding.settingsProfileBadge.visibility = View.GONE
        }

        // Show custom live emoji

        val profileEmoji = PremiumManager.getProfileEmoji()
        val emojiChar = PremiumManager.getProfileEmojiCharacter(profileEmoji)
        if (emojiChar.isNotEmpty()) {
            binding.settingsProfileEmoji.text = emojiChar
            binding.settingsProfileEmoji.visibility = View.VISIBLE
            com.seoulentertainment.app.utils.premium.LiveEmojiAnimator.startLiveAnimation(binding.settingsProfileEmoji, profileEmoji)
        } else {
            com.seoulentertainment.app.utils.premium.LiveEmojiAnimator.stopAnimation(binding.settingsProfileEmoji)
            binding.settingsProfileEmoji.visibility = View.GONE
        }

        val triggerAction = View.OnClickListener {
            if (profileEmoji != "none" && profileEmoji.isNotEmpty()) {
                com.seoulentertainment.app.utils.premium.LiveEmojiAnimator.playTappedAction(binding.settingsProfileEmoji, profileEmoji)
            }
        }
        binding.settingsProfileEmoji.setOnClickListener(triggerAction)
        binding.settingsProfileText.setOnClickListener(triggerAction)

        // 4. Email address takes the username's place
        if (email.isNotEmpty() && email != "Not logged in") {
            binding.settingsProfileUsername.text = email
            binding.settingsProfileUsername.visibility = View.VISIBLE
        } else {
            binding.settingsProfileUsername.visibility = View.GONE
        }
    }

    private fun updateCreditsExpansionState(binding: MainSettingsBinding) {
        if (isCreditsExpanded) {
            binding.creditsContentLayout.visibility = View.VISIBLE
            binding.creditsToggleArrow.animate().rotation(180f).setDuration(200).start()
        } else {
            binding.creditsContentLayout.visibility = View.GONE
            binding.creditsToggleArrow.animate().rotation(0f).setDuration(200).start()
        }
    }

    private fun hasProfilePictureFromAccountManagers(accountManagers: Array<AuthRepo>): Boolean {
        val binding = binding ?: return false
        for (syncApi in accountManagers) {
            val login = syncApi.authUser()
            val pic = login?.profilePicture ?: continue

            binding.settingsProfilePic.loadImage(pic) {
                error { getImageFromDrawable(context ?: return@error null, errorProfilePic) }
            }
            binding.settingsProfileText.text = login.name
            return true
        }
        return false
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
        updateUiFromCache()
        refreshDashboardData()
    }

    override fun onDestroyView() {
        stopCountdownTimer()
        super.onDestroyView()
    }

    private fun showFollowListBottomSheet(isFollowers: Boolean) {
        val bottomSheet = BottomSheetDialog(requireContext())
        val sheetBinding = DialogFollowListBinding.inflate(layoutInflater)
        bottomSheet.setContentView(sheetBinding.root)

        sheetBinding.followListTitle.text = if (isFollowers) "Followers" else "Following"

        val followUsers = mutableListOf<FollowUserItem>()
        val adapter = FollowListAdapter(followUsers) { user, pos ->
            toggleFollowUser(user, pos)
        }

        sheetBinding.followListRecycler.layoutManager = LinearLayoutManager(context)
        sheetBinding.followListRecycler.adapter = adapter

        sheetBinding.followListBtnClose.setOnClickListener {
            bottomSheet.dismiss()
        }

        lifecycleScope.launch {
            try {
                val token = com.seoulentertainment.app.utils.premium.FirebaseManager.getJwtToken() ?: return@launch
                val path = if (isFollowers) "/user/followers" else "/user/following"
                val response = withContext(Dispatchers.IO) {
                    app.get(
                        url = "${PremiumManager.WORKER_BASE_URL}$path",
                        headers = mapOf("Authorization" to "Bearer $token")
                    )
                }

                if (response.isSuccessful) {
                    val jsonRes = JSONObject(response.text)
                    val key = if (isFollowers) "followers" else "following"
                    val array = jsonRes.optJSONArray(key)
                    followUsers.clear()
                    if (array != null) {
                        for (i in 0 until array.length()) {
                            val obj = array.getJSONObject(i)
                            followUsers.add(
                                FollowUserItem(
                                    username = obj.getString("username"),
                                    displayName = obj.optString("displayName", ""),
                                    profilePicUrl = obj.optString("profilePicUrl", ""),
                                    bio = obj.optString("bio", ""),
                                    isFollowingByMe = obj.optBoolean("isFollowingByMe", false)
                                )
                            )
                        }
                    }
                    adapter.notifyDataSetChanged()
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }

        bottomSheet.show()
    }

    private fun toggleFollowUser(user: FollowUserItem, position: Int) {
        lifecycleScope.launch {
            try {
                val token = com.seoulentertainment.app.utils.premium.FirebaseManager.getJwtToken() ?: return@launch
                val response = withContext(Dispatchers.IO) {
                    app.post(
                        url = "${PremiumManager.WORKER_BASE_URL}/user/follow-toggle",
                        headers = mapOf("Authorization" to "Bearer $token"),
                        json = mapOf("targetUsername" to user.username)
                    )
                }

                if (response.isSuccessful) {
                    val jsonRes = JSONObject(response.text)
                    val following = jsonRes.optBoolean("following", false)
                    user.isFollowingByMe = following
                    refreshDashboardData()
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    data class FollowUserItem(
        val username: String,
        val displayName: String,
        val profilePicUrl: String,
        val bio: String,
        var isFollowingByMe: Boolean
    )

    private inner class FollowListAdapter(
        private val list: List<FollowUserItem>,
        private val onFollowToggle: (FollowUserItem, Int) -> Unit
    ) : RecyclerView.Adapter<FollowListAdapter.ViewHolder>() {

        inner class ViewHolder(val binding: ItemInstaUserBinding) : RecyclerView.ViewHolder(binding.root)

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
            val binding = ItemInstaUserBinding.inflate(LayoutInflater.from(parent.context), parent, false)
            return ViewHolder(binding)
        }

        override fun onBindViewHolder(holder: ViewHolder, position: Int) {
            val item = list[position]
            val binding = holder.binding

            binding.userDisplayName.text = if (item.displayName.isNotEmpty()) item.displayName else item.username
            binding.userUsername.text = "@${item.username}"
            binding.userBio.text = item.bio
            binding.userBio.visibility = if (item.bio.isNotEmpty()) View.VISIBLE else View.GONE

            if (item.profilePicUrl.isNotEmpty()) {
                binding.userProfilePic.loadImage(item.profilePicUrl)
            } else {
                binding.userProfilePic.setImageResource(R.drawable.ic_outline_account_circle_24)
            }

            binding.userBtnFollow.text = if (item.isFollowingByMe) "Following" else "Follow"
            binding.userBtnFollow.setOnClickListener {
                onFollowToggle(item, position)
            }
        }

        override fun getItemCount(): Int = list.size
    }

    private fun setupRecyclerView(binding: MainSettingsBinding) {
        binding.settingsPostsRecycler.layoutManager = androidx.recyclerview.widget.GridLayoutManager(requireContext(), 3)
        gridAdapter = ProfilePostGridAdapter(postsList) { item ->
            showPostDetailDialog(item)
        }
        binding.settingsPostsRecycler.adapter = gridAdapter
    }

    private fun loadUserPosts() {
        lifecycleScope.launch {
            try {
                val username = PremiumManager.getUsername()
                if (username.isEmpty()) return@launch
                val token = FirebaseManager.getJwtToken() ?: return@launch
                val (isSuccessful, responseText) = withContext(Dispatchers.IO) {
                    val resp = app.get(
                        url = "${PremiumManager.WORKER_BASE_URL}/feed?username=${android.net.Uri.encode(username)}",
                        headers = mapOf("Authorization" to "Bearer $token")
                    )
                    resp.isSuccessful to if (resp.isSuccessful) resp.text else null
                }

                if (isSuccessful && responseText != null) {
                    val jsonResponse = JSONObject(responseText)
                    val feedArray = jsonResponse.optJSONArray("feed")
                    postsList.clear()

                    if (feedArray != null) {
                        for (i in 0 until feedArray.length()) {
                            val obj = feedArray.getJSONObject(i)
                            postsList.add(
                                InstaFeedItem(
                                    id = obj.getString("id"),
                                    username = obj.getString("username"),
                                    displayName = obj.optString("displayName", ""),
                                    profilePicUrl = obj.optString("profilePicUrl", ""),
                                    link = obj.optString("link", ""),
                                    url = obj.optString("url", ""),
                                    url1080p = obj.optString("url_1080p", ""),
                                    caption = obj.optString("caption", ""),
                                    likes = obj.optInt("likes", 0),
                                    comments = obj.optInt("comments", 0),
                                    shares = obj.optInt("shares", 0),
                                    views = obj.optInt("views", 0),
                                    postType = obj.optString("postType", "image"),
                                    itemType = obj.optString("itemType", "post"),
                                    createdAt = obj.optString("createdAt", ""),
                                    isPremium = obj.optBoolean("isPremium", false),
                                    isLiked = obj.optBoolean("isLiked", false),
                                    isFollowingByMe = obj.optBoolean("isFollowingByMe", false)
                                )
                            )
                        }
                    }

                    gridAdapter.notifyDataSetChanged()
                    binding?.settingsEmptyPostsText?.visibility = if (postsList.isEmpty()) View.VISIBLE else View.GONE
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    private fun showPostDetailDialog(item: InstaFeedItem) {
        val context = requireContext()
        val dialog = com.google.android.material.bottomsheet.BottomSheetDialog(context)
        val binding = com.seoulentertainment.app.databinding.ItemInstaPostBinding.inflate(layoutInflater)
        
        binding.postDisplayName.text = if (item.displayName.isNotEmpty()) item.displayName else item.username
        binding.postUsername.text = "@${item.username}"
        binding.postCaption.text = item.caption
        binding.postLikesCount.text = item.likes.toString()
        binding.postCommentsCount.text = item.comments.toString()
        binding.postTime.text = formatRelativeTime(item.createdAt)

        if (item.profilePicUrl.isNotEmpty()) {
            binding.postProfilePic.loadImage(item.profilePicUrl)
        } else {
            binding.postProfilePic.setImageResource(R.drawable.ic_outline_account_circle_24)
        }

        if (item.url.isNotEmpty()) {
            binding.postMediaImage.loadImage(item.url)
        } else {
            binding.postMediaImage.setImageResource(R.drawable.default_cover)
        }

        binding.postPlayOverlay.visibility = if (item.postType == "video") View.VISIBLE else View.GONE
        binding.postPremiumBadge.visibility = if (item.isPremium) View.VISIBLE else View.GONE

        // For owner posts, no follow button
        binding.postBtnFollow.visibility = View.GONE

        // Like button setup
        val likeColor = ContextCompat.getColor(context, if (item.isLiked) R.color.colorPrimary else R.color.iconColor)
        binding.postBtnLike.imageTintList = android.content.res.ColorStateList.valueOf(likeColor)
        binding.postBtnLike.setOnClickListener {
            toggleLike(item)
            dialog.dismiss()
        }

        binding.postBtnComment.setOnClickListener {
            dialog.dismiss()
            showCommentsDialog(item)
        }

        binding.postBtnShare.setOnClickListener {
            dialog.dismiss()
            showShareDialog(item)
        }

        binding.postMediaContainer.setOnClickListener {
            dialog.dismiss()
            playMedia(item)
        }

        binding.postBtnMore.visibility = View.VISIBLE
        binding.postBtnMore.setOnClickListener { view ->
            val popup = androidx.appcompat.widget.PopupMenu(context, view)
            popup.menu.add("Delete")
            popup.setOnMenuItemClickListener { menuItem ->
                if (menuItem.title == "Delete") {
                    deletePost(item.id, dialog)
                }
                true
            }
            popup.show()
        }

        dialog.setContentView(binding.root)
        dialog.show()
    }

    private fun deletePost(postId: String, dialogToDismiss: android.app.Dialog) {
        lifecycleScope.launch {
            try {
                val token = FirebaseManager.getJwtToken() ?: return@launch
                val (isSuccessful, responseText) = withContext(Dispatchers.IO) {
                    val resp = app.post(
                        url = "${PremiumManager.WORKER_BASE_URL}/post/delete",
                        headers = mapOf("Authorization" to "Bearer $token"),
                        json = mapOf("postId" to postId)
                    )
                    resp.isSuccessful to resp.text
                }

                if (isSuccessful) {
                    Toast.makeText(requireContext(), "Post deleted successfully", Toast.LENGTH_SHORT).show()
                    dialogToDismiss.dismiss()
                    loadUserPosts()
                } else {
                    val serverMsg = try { JSONObject(responseText).optString("error") } catch(ex: Exception) { null }
                    val finalMsg = if (!serverMsg.isNullOrBlank()) serverMsg else "Failed to delete post"
                    Toast.makeText(requireContext(), finalMsg, Toast.LENGTH_SHORT).show()
                }
            } catch (e: Exception) {
                e.printStackTrace()
                Toast.makeText(requireContext(), "Error deleting post", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun toggleLike(item: InstaFeedItem) {
        lifecycleScope.launch {
            try {
                val token = FirebaseManager.getJwtToken() ?: return@launch
                val (isSuccessful, responseText) = withContext(Dispatchers.IO) {
                    val resp = app.post(
                        url = "${PremiumManager.WORKER_BASE_URL}/post/like-toggle",
                        headers = mapOf("Authorization" to "Bearer $token"),
                        json = mapOf("itemId" to item.id, "itemType" to item.itemType)
                    )
                    resp.isSuccessful to if (resp.isSuccessful) resp.text else null
                }

                if (isSuccessful && responseText != null) {
                    val jsonRes = JSONObject(responseText)
                    val liked = jsonRes.optBoolean("liked", false)
                    item.isLiked = liked
                    if (liked) {
                        item.likes += 1
                    } else {
                        item.likes = Math.max(0, item.likes - 1)
                    }
                    val pos = postsList.indexOf(item)
                    if (pos != -1) {
                        gridAdapter.notifyItemChanged(pos)
                    }
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    private fun showCommentsDialog(item: InstaFeedItem) {
        val context = requireContext()
        val bottomSheet = com.google.android.material.bottomsheet.BottomSheetDialog(context)
        val sheetBinding = com.seoulentertainment.app.databinding.DialogCommentsBottomSheetBinding.inflate(layoutInflater)
        bottomSheet.setContentView(sheetBinding.root)

        val commentsList = mutableListOf<UserProfileActivity.InstaCommentItem>()
        val adapter = CommentsAdapter(item, commentsList)
        sheetBinding.commentsRecycler.layoutManager = LinearLayoutManager(context)
        sheetBinding.commentsRecycler.adapter = adapter

        fun loadComments() {
            lifecycleScope.launch {
                try {
                    val token = FirebaseManager.getJwtToken() ?: return@launch
                    val (isSuccessful, responseText) = withContext(Dispatchers.IO) {
                        val resp = app.get(
                            url = "${PremiumManager.WORKER_BASE_URL}/comment/get?itemId=${item.id}",
                            headers = mapOf("Authorization" to "Bearer $token")
                        )
                        resp.isSuccessful to if (resp.isSuccessful) resp.text else null
                    }

                    if (isSuccessful && responseText != null) {
                        val json = JSONObject(responseText)
                        val array = json.optJSONArray("comments")
                        commentsList.clear()
                        if (array != null) {
                            for (i in 0 until array.length()) {
                                val obj = array.getJSONObject(i)
                                commentsList.add(
                                    UserProfileActivity.InstaCommentItem(
                                        commentId = obj.getString("id"),
                                        commentText = obj.getString("commentText"),
                                        createdAt = obj.optString("createdAt", ""),
                                        username = obj.getString("username"),
                                        displayName = obj.optString("displayName", ""),
                                        profilePicUrl = obj.optString("profilePicUrl", "")
                                    )
                                )
                            }
                        }
                        adapter.notifyDataSetChanged()
                    }
                } catch (e: Exception) {
                    e.printStackTrace()
                }
            }
        }

        sheetBinding.commentBtnSend.setOnClickListener {
            val text = sheetBinding.commentInput.text.toString().trim()
            if (text.isEmpty()) return@setOnClickListener
            sheetBinding.commentBtnSend.isEnabled = false
            lifecycleScope.launch {
                try {
                    val token = FirebaseManager.getJwtToken() ?: return@launch
                    val (isSuccessful, responseText) = withContext(Dispatchers.IO) {
                        val resp = app.post(
                            url = "${PremiumManager.WORKER_BASE_URL}/comment/create",
                            headers = mapOf("Authorization" to "Bearer $token"),
                            json = mapOf("itemId" to item.id, "itemType" to item.itemType, "commentText" to text)
                        )
                        resp.isSuccessful to if (resp.isSuccessful) resp.text else null
                    }

                    if (isSuccessful) {
                        sheetBinding.commentInput.text?.clear()
                        loadComments()
                        item.comments += 1
                        val pos = postsList.indexOf(item)
                        if (pos != -1) {
                            gridAdapter.notifyItemChanged(pos)
                        }
                    }
                } catch (e: Exception) {
                    e.printStackTrace()
                } finally {
                    sheetBinding.commentBtnSend.isEnabled = true
                }
            }
        }

        loadComments()
        bottomSheet.show()
    }

    private fun showShareDialog(item: InstaFeedItem) {
        val context = requireContext()
        val bottomSheet = com.google.android.material.bottomsheet.BottomSheetDialog(context)
        val density = resources.displayMetrics.density
        val layout = android.widget.LinearLayout(context).apply {
            orientation = android.widget.LinearLayout.VERTICAL
            setPadding((16 * density).toInt(), (16 * density).toInt(), (16 * density).toInt(), (16 * density).toInt())
            layoutParams = ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            )
        }

        val titleView = TextView(context).apply {
            text = "Share Post"
            textSize = 18f
            typeface = Typeface.DEFAULT_BOLD
            val tv = android.util.TypedValue()
            context.theme.resolveAttribute(R.attr.textColor, tv, true)
            setTextColor(if (tv.data != 0) tv.data else ContextCompat.getColor(context, R.color.textColor))
            setPadding(0, 0, 0, (12 * density).toInt())
        }
        layout.addView(titleView)

        val customInput = android.widget.EditText(context).apply {
            hint = "Enter username to share directly..."
            setSingleLine()
            val tv = android.util.TypedValue()
            context.theme.resolveAttribute(R.attr.textColor, tv, true)
            setTextColor(if (tv.data != 0) tv.data else ContextCompat.getColor(context, R.color.textColor))
            context.theme.resolveAttribute(R.attr.grayTextColor, tv, true)
            setHintTextColor(if (tv.data != 0) tv.data else ContextCompat.getColor(context, R.color.grayTextColor))
            setPadding((12 * density).toInt(), (8 * density).toInt(), (12 * density).toInt(), (8 * density).toInt())
        }
        val inputContainer = android.widget.FrameLayout(context).apply {
            setPadding(0, 0, 0, (12 * density).toInt())
        }
        inputContainer.addView(customInput)
        layout.addView(inputContainer)

        val sendCustomBtn = android.widget.Button(context).apply {
            text = "Send to Username"
            background = ContextCompat.getDrawable(context, R.drawable.bg_premium_badge)
            setTextColor(Color.WHITE)
        }
        sendCustomBtn.setOnClickListener {
            val targetUser = customInput.text?.toString()?.trim() ?: ""
            if (targetUser.isNotEmpty()) {
                sendDirectMessage(targetUser, item)
                bottomSheet.dismiss()
            } else {
                Toast.makeText(context, "Please enter a username", Toast.LENGTH_SHORT).show()
            }
        }
        layout.addView(sendCustomBtn)

        val activeChatsLabel = TextView(context).apply {
            text = "Active Chats"
            textSize = 14f
            typeface = Typeface.DEFAULT_BOLD
            val tv = android.util.TypedValue()
            context.theme.resolveAttribute(R.attr.grayTextColor, tv, true)
            setTextColor(if (tv.data != 0) tv.data else ContextCompat.getColor(context, R.color.grayTextColor))
            setPadding(0, (16 * density).toInt(), 0, (8 * density).toInt())
        }
        layout.addView(activeChatsLabel)

        val scrollView = android.widget.ScrollView(context).apply {
            layoutParams = android.widget.LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                (250 * density).toInt()
            )
        }
        val conversationsContainer = android.widget.LinearLayout(context).apply {
            orientation = android.widget.LinearLayout.VERTICAL
        }
        scrollView.addView(conversationsContainer)
        layout.addView(scrollView)

        bottomSheet.setContentView(layout)
        bottomSheet.window?.setSoftInputMode(android.view.WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE)

        lifecycleScope.launch {
            try {
                val token = FirebaseManager.getJwtToken() ?: return@launch
                val (isSuccessful, responseText) = withContext(Dispatchers.IO) {
                    val resp = app.get(
                        url = "${PremiumManager.WORKER_BASE_URL}/message/conversations",
                        headers = mapOf("Authorization" to "Bearer $token")
                    )
                    resp.isSuccessful to if (resp.isSuccessful) resp.text else null
                }

                if (isSuccessful && responseText != null) {
                    val jsonObj = JSONObject(responseText)
                    val array = jsonObj.optJSONArray("conversations")
                    if (array != null && array.length() > 0) {
                        for (i in 0 until array.length()) {
                            val obj = array.getJSONObject(i)
                            val username = obj.getString("username")
                            val displayName = obj.optString("displayName", "")
                            val profilePicUrl = obj.optString("profilePicUrl", "")

                            val itemView = android.widget.LinearLayout(context).apply {
                                orientation = android.widget.LinearLayout.HORIZONTAL
                                setPadding(0, (8 * density).toInt(), 0, (8 * density).toInt())
                                gravity = android.view.Gravity.CENTER_VERTICAL
                                isClickable = true
                                isFocusable = true
                                setBackgroundResource(android.R.drawable.list_selector_background)
                            }

                            val avatar = com.google.android.material.imageview.ShapeableImageView(context).apply {
                                layoutParams = android.widget.LinearLayout.LayoutParams(
                                    (40 * density).toInt(),
                                    (40 * density).toInt()
                                ).apply {
                                    rightMargin = (12 * density).toInt()
                                }
                                shapeAppearanceModel = shapeAppearanceModel.toBuilder()
                                    .setAllCornerSizes(20 * density)
                                    .build()
                            }

                            if (profilePicUrl.isNotEmpty()) {
                                avatar.loadImage(profilePicUrl)
                            } else {
                                avatar.setImageResource(R.drawable.ic_outline_account_circle_24)
                            }
                            itemView.addView(avatar)

                            val nameLayout = android.widget.LinearLayout(context).apply {
                                orientation = android.widget.LinearLayout.VERTICAL
                            }
                            val nameText = TextView(context).apply {
                                text = if (displayName.isNotEmpty()) displayName else username
                                typeface = Typeface.DEFAULT_BOLD
                                val tv = android.util.TypedValue()
                                context.theme.resolveAttribute(R.attr.textColor, tv, true)
                                setTextColor(if (tv.data != 0) tv.data else ContextCompat.getColor(context, R.color.textColor))
                            }
                            nameLayout.addView(nameText)
                            itemView.addView(nameLayout)

                            itemView.setOnClickListener {
                                sendDirectMessage(username, item)
                                bottomSheet.dismiss()
                            }

                            conversationsContainer.addView(itemView)
                        }
                    } else {
                        val noChatsText = TextView(context).apply {
                            text = "No active conversations yet"
                            gravity = android.view.Gravity.CENTER
                            val tv = android.util.TypedValue()
                            context.theme.resolveAttribute(R.attr.grayTextColor, tv, true)
                            setTextColor(if (tv.data != 0) tv.data else ContextCompat.getColor(context, R.color.grayTextColor))
                            setPadding(0, (24 * density).toInt(), 0, 0)
                        }
                        conversationsContainer.addView(noChatsText)
                    }
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
        bottomSheet.show()
    }

    private fun sendDirectMessage(recipient: String, item: InstaFeedItem) {
        val shareMsg = "[SharedPost] id=${android.net.Uri.encode(item.id)}&username=${android.net.Uri.encode(item.username)}&caption=${android.net.Uri.encode(item.caption)}&url=${android.net.Uri.encode(item.url)}&link=${android.net.Uri.encode(item.link)}"
        lifecycleScope.launch {
            try {
                val token = FirebaseManager.getJwtToken() ?: return@launch
                val isSuccessful = withContext(Dispatchers.IO) {
                    val resp = app.post(
                        url = "${PremiumManager.WORKER_BASE_URL}/message/send",
                        headers = mapOf("Authorization" to "Bearer $token"),
                        json = mapOf("recipientUsername" to recipient, "messageText" to shareMsg)
                    )
                    resp.isSuccessful
                }
                if (isSuccessful) {
                    Toast.makeText(context, "Post shared successfully", Toast.LENGTH_SHORT).show()
                } else {
                    Toast.makeText(context, "Failed to share post", Toast.LENGTH_SHORT).show()
                }
            } catch (e: Exception) {
                e.printStackTrace()
                Toast.makeText(context, "Error: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun playMedia(item: InstaFeedItem) {
        if (item.postType == "video") {
            try {
                val intent = Intent(requireContext(), DownloadedPlayerActivity::class.java).apply {
                    action = Intent.ACTION_VIEW
                    data = android.net.Uri.parse(item.url)
                }
                startActivity(intent)
            } catch (e: Exception) {
                e.printStackTrace()
                Toast.makeText(context, "Could not open video player", Toast.LENGTH_SHORT).show()
            }
        } else {
            val dialog = android.app.Dialog(requireContext(), android.R.style.Theme_Translucent_NoTitleBar_Fullscreen)
            dialog.setContentView(R.layout.dialog_profile_zoom)
            val zoomImage = dialog.findViewById<ImageView>(R.id.zoom_image)
            val zoomRoot = dialog.findViewById<View>(R.id.zoom_root)
            val zoomContainer = dialog.findViewById<View>(R.id.zoom_container)
            val zoomEditBtn = dialog.findViewById<View>(R.id.zoom_edit_btn)
            zoomEditBtn.visibility = View.GONE

            zoomImage.loadImage(item.url)
            zoomContainer.setOnClickListener { }
            zoomRoot.setOnClickListener {
                zoomContainer.animate()
                    .scaleX(0f)
                    .scaleY(0f)
                    .alpha(0f)
                    .setDuration(250)
                    .setInterpolator(android.view.animation.AccelerateInterpolator())
                    .withEndAction { dialog.dismiss() }
                    .start()
            }
            dialog.show()
            zoomContainer.scaleX = 0f
            zoomContainer.scaleY = 0f
            zoomContainer.alpha = 0f
            zoomContainer.animate()
                .scaleX(1f)
                .scaleY(1f)
                .alpha(1f)
                .setDuration(300)
                .setInterpolator(android.view.animation.DecelerateInterpolator())
                .start()
        }
    }

    private fun formatRelativeTime(createdAtStr: String): String {
        try {
            val sdf = java.text.SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", java.util.Locale.US)
            sdf.timeZone = java.util.TimeZone.getTimeZone("UTC")
            val date = sdf.parse(createdAtStr) ?: return ""
            val diff = System.currentTimeMillis() - date.time
            val seconds = diff / 1000
            val minutes = seconds / 60
            val hours = minutes / 60
            val days = hours / 24

            return when {
                seconds < 60 -> "Just now"
                minutes < 60 -> "${minutes}m ago"
                hours < 24 -> "${hours}h ago"
                else -> "${days}d ago"
            }
        } catch (e: Exception) {
            return ""
        }
    }

    private inner class CommentsAdapter(
        val parentPost: InstaFeedItem,
        val list: MutableList<UserProfileActivity.InstaCommentItem>
    ) : RecyclerView.Adapter<CommentsAdapter.ViewHolder>() {

        inner class ViewHolder(val binding: com.seoulentertainment.app.databinding.ItemInstaCommentBinding) : RecyclerView.ViewHolder(binding.root)

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
            val binding = com.seoulentertainment.app.databinding.ItemInstaCommentBinding.inflate(LayoutInflater.from(parent.context), parent, false)
            return ViewHolder(binding)
        }

        override fun onBindViewHolder(holder: ViewHolder, position: Int) {
            val item = list[position]
            val binding = holder.binding

            binding.commentUsername.text = "@${item.username}"
            binding.commentText.text = item.commentText
            binding.commentTime.text = formatRelativeTime(item.createdAt)

            if (item.profilePicUrl.isNotEmpty()) {
                binding.commentProfilePic.loadImage(item.profilePicUrl)
            } else {
                binding.commentProfilePic.setImageResource(R.drawable.ic_outline_account_circle_24)
            }

            binding.root.setOnLongClickListener {
                showCommentDeleteConfirmDialog(parentPost, item, position, this)
                true
            }
        }

        override fun getItemCount(): Int = list.size
    }

    private fun showCommentDeleteConfirmDialog(
        parentPost: InstaFeedItem,
        comment: UserProfileActivity.InstaCommentItem,
        position: Int,
        adapter: CommentsAdapter
    ) {
        val context = requireContext()
        val dialog = android.app.AlertDialog.Builder(context)
            .setTitle("Delete Comment")
            .setMessage("Are you sure you want to delete this comment?")
            .setPositiveButton("Delete") { d, _ ->
                lifecycleScope.launch {
                    try {
                        val token = FirebaseManager.getJwtToken() ?: return@launch
                        val isSuccessful = withContext(Dispatchers.IO) {
                            val resp = app.post(
                                url = "${PremiumManager.WORKER_BASE_URL}/comment/delete",
                                headers = mapOf("Authorization" to "Bearer $token"),
                                json = mapOf("commentId" to comment.commentId)
                            )
                            resp.isSuccessful
                        }

                        if (isSuccessful) {
                            adapter.list.removeAt(position)
                            adapter.notifyItemRemoved(position)
                            parentPost.comments = Math.max(0, parentPost.comments - 1)
                            val pos = postsList.indexOf(parentPost)
                            if (pos != -1) {
                                gridAdapter.notifyItemChanged(pos)
                            }
                            Toast.makeText(context, "Comment deleted", Toast.LENGTH_SHORT).show()
                        }
                    } catch (e: Exception) {
                        e.printStackTrace()
                    }
                }
                d.dismiss()
            }
            .setNegativeButton("Cancel") { d, _ -> d.dismiss() }
            .create()
        dialog.show()
    }
}
