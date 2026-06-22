package com.seoulentertainment.app.utils.premium

import android.content.Context
import com.seoulentertainment.app.app
import com.seoulentertainment.app.TvType
import com.seoulentertainment.app.BuildConfig
import com.seoulentertainment.app.ui.result.ResultEpisode
import com.seoulentertainment.app.SeoulEntertainmentApplication
import com.seoulentertainment.app.utils.AppUtils.parseJson
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.seoulentertainment.app.utils.DataStoreHelper
import com.seoulentertainment.app.MainActivity

object PremiumManager {
    private fun isEmulator(): Boolean {
        val brand = android.os.Build.BRAND
        val device = android.os.Build.DEVICE
        val fingerprint = android.os.Build.FINGERPRINT
        val hardware = android.os.Build.HARDWARE
        val model = android.os.Build.MODEL
        val manufacturer = android.os.Build.MANUFACTURER
        val product = android.os.Build.PRODUCT
        return (brand.startsWith("generic") && device.startsWith("generic"))
                || fingerprint.startsWith("generic")
                || fingerprint.startsWith("unknown")
                || hardware.contains("goldfish")
                || hardware.contains("ranchu")
                || model.contains("google_sdk")
                || model.contains("Emulator")
                || model.contains("Android SDK built for x86")
                || manufacturer.contains("Genymotion")
                || product.contains("sdk_gphone")
                || product.contains("google_sdk")
                || product.contains("sdk")
                || product.contains("sdk_x86")
                || product.contains("vbox86p")
                || product.contains("emulator")
                || product.contains("simulator")
    }

    private val devPcIp = BuildConfig.DEVELOPER_PC_IP
    var WORKER_BASE_URL = if (isEmulator()) {
        "http://10.0.2.2:8787"
    } else {
        if (BuildConfig.DEBUG && devPcIp != "127.0.0.1") {
            "http://$devPcIp:8787"
        } else {
            "https://seoul-insta-premium.workers.dev"
        }
    }

    enum class UserRole {
        GUEST, FREE, PREMIUM
    }

    data class DashboardResult(
        val role: String,
        val creditsRemaining: Int,
        val creditsConsumed: Int,
        val unlockedTitlesCount: Int,
        val nextRefreshSeconds: Long,
        val unlockedTitleIds: List<Int>? = null,
        val username: String? = null,
        val displayName: String? = null,
        val bio: String? = null,
        val profilePicUrl: String? = null,
        val isSupporter: Boolean? = false,
        val premiumBadge: String? = null
    )

    data class UnlockResponse(
        val success: Boolean,
        val message: String?
    )

    data class DownloadValidateResponse(
        val allowed: Boolean,
        val count: Int,
        val message: String?
    )

    data class VersionCheckResponse(
        val status: String,
        val updateUrl: String?
    )

    // Cached states
    private var cachedRole: UserRole = UserRole.GUEST
    private var cachedCreditsRemaining: Int = 0
    private var cachedCreditsConsumed: Int = 0
    private var cachedUnlockedTitlesCount: Int = 0
    private var cachedNextRefreshSeconds: Long = 0L
    private var cachedUnlockedTitleIds: HashSet<Int> = hashSetOf()
    private var cachedIsSupporter: Boolean = false
    private var cachedPremiumBadge: String = "none"
    private var cachedUsername: String = ""
    private var cachedDisplayName: String = ""
    private var cachedProfilePicUrl: String = ""
    private var cachedBio: String = ""
    private var cachedHasShownCreditWarning: Boolean = false

    private const val PREFS_NAME = "premium_manager_prefs"
    private const val KEY_ROLE = "cached_role"
    private const val KEY_CREDITS_REMAINING = "cached_credits_remaining"
    private const val KEY_CREDITS_CONSUMED = "cached_credits_consumed"
    private const val KEY_UNLOCKED_TITLES_COUNT = "cached_unlocked_titles_count"
    private const val KEY_NEXT_REFRESH_SECONDS = "cached_next_refresh_seconds"
    private const val KEY_UNLOCKED_IDS = "cached_unlocked_ids"
    private const val KEY_IS_SUPPORTER = "cached_is_supporter"
    private const val KEY_PREMIUM_BADGE = "cached_premium_badge"
    private const val KEY_USERNAME = "cached_username"
    private const val KEY_DISPLAY_NAME = "cached_display_name"
    private const val KEY_PROFILE_PIC_URL = "cached_profile_pic_url"
    private const val KEY_BIO = "cached_bio"
    private const val KEY_HAS_SHOWN_CREDIT_WARNING = "cached_has_shown_credit_warning"

    private val _profilePicLive = MutableLiveData<String>()
    val profilePicLive: LiveData<String> get() = _profilePicLive

    init {
        loadFromCache()
    }

    private fun getPrefs() = SeoulEntertainmentApplication.context?.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    private fun loadFromCache() {
        val prefs = getPrefs() ?: return
        cachedRole = UserRole.valueOf(prefs.getString(KEY_ROLE, UserRole.GUEST.name) ?: UserRole.GUEST.name)
        cachedCreditsRemaining = prefs.getInt(KEY_CREDITS_REMAINING, 0)
        cachedCreditsConsumed = prefs.getInt(KEY_CREDITS_CONSUMED, 0)
        cachedUnlockedTitlesCount = prefs.getInt(KEY_UNLOCKED_TITLES_COUNT, 0)
        cachedNextRefreshSeconds = prefs.getLong(KEY_NEXT_REFRESH_SECONDS, 0L)
        cachedIsSupporter = prefs.getBoolean(KEY_IS_SUPPORTER, false)
        cachedPremiumBadge = prefs.getString(KEY_PREMIUM_BADGE, "none") ?: "none"
        cachedUsername = prefs.getString(KEY_USERNAME, "") ?: ""
        cachedDisplayName = prefs.getString(KEY_DISPLAY_NAME, "") ?: ""
        cachedProfilePicUrl = prefs.getString(KEY_PROFILE_PIC_URL, "") ?: ""
        _profilePicLive.postValue(cachedProfilePicUrl)
        cachedBio = prefs.getString(KEY_BIO, "") ?: ""
        cachedHasShownCreditWarning = prefs.getBoolean(KEY_HAS_SHOWN_CREDIT_WARNING, false)
        val idsString = prefs.getString(KEY_UNLOCKED_IDS, null)
        if (!idsString.isNullOrBlank()) {
            try {
                val idsArray = idsString.split(",").mapNotNull { it.toIntOrNull() }
                cachedUnlockedTitleIds = HashSet(idsArray)
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    private fun saveToCache() {
        val prefs = getPrefs()?.edit() ?: return
        prefs.putString(KEY_ROLE, cachedRole.name)
        prefs.putInt(KEY_CREDITS_REMAINING, cachedCreditsRemaining)
        prefs.putInt(KEY_CREDITS_CONSUMED, cachedCreditsConsumed)
        prefs.putInt(KEY_UNLOCKED_TITLES_COUNT, cachedUnlockedTitlesCount)
        prefs.putLong(KEY_NEXT_REFRESH_SECONDS, cachedNextRefreshSeconds)
        prefs.putBoolean(KEY_IS_SUPPORTER, cachedIsSupporter)
        prefs.putString(KEY_PREMIUM_BADGE, cachedPremiumBadge)
        prefs.putString(KEY_USERNAME, cachedUsername)
        prefs.putString(KEY_DISPLAY_NAME, cachedDisplayName)
        prefs.putString(KEY_PROFILE_PIC_URL, cachedProfilePicUrl)
        prefs.putString(KEY_BIO, cachedBio)
        prefs.putBoolean(KEY_HAS_SHOWN_CREDIT_WARNING, cachedHasShownCreditWarning)
        prefs.putString(KEY_UNLOCKED_IDS, cachedUnlockedTitleIds.joinToString(","))
        prefs.apply()
    }

    fun clearCache() {
        cachedRole = UserRole.GUEST
        cachedCreditsRemaining = 0
        cachedCreditsConsumed = 0
        cachedUnlockedTitlesCount = 0
        cachedNextRefreshSeconds = 0L
        cachedUnlockedTitleIds.clear()
        cachedIsSupporter = false
        cachedPremiumBadge = "none"
        cachedUsername = ""
        cachedDisplayName = ""
        cachedProfilePicUrl = ""
        cachedBio = ""
        cachedHasShownCreditWarning = false
        saveToCache()
        _profilePicLive.postValue("")

        try {
            val currentAccounts = DataStoreHelper.accounts.toMutableList()
            val index = currentAccounts.indexOfFirst { it.keyIndex == DataStoreHelper.selectedKeyIndex }
            if (index != -1) {
                val account = currentAccounts[index]
                val updatedAccount = account.copy(customImage = null)
                currentAccounts[index] = updatedAccount
                DataStoreHelper.accounts = currentAccounts.toTypedArray()
                MainActivity.reloadAccountEvent.invoke(true)
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun getUserRole(): UserRole = cachedRole
    fun getCreditsRemaining(): Int = cachedCreditsRemaining
    fun getCreditsConsumed(): Int = cachedCreditsConsumed
    fun getUnlockedTitlesCount(): Int = cachedUnlockedTitlesCount
    fun getNextRefreshSeconds(): Long = cachedNextRefreshSeconds
    fun isTitleUnlocked(titleId: Int): Boolean = cachedUnlockedTitleIds.contains(titleId)
    fun isSupporter(): Boolean = cachedIsSupporter
    fun getPremiumBadge(): String = cachedPremiumBadge
    fun getUsername(): String = cachedUsername
    fun getDisplayName(): String = cachedDisplayName
    fun getProfilePicUrl(): String = cachedProfilePicUrl
    fun getBio(): String = cachedBio

    suspend fun checkVersionAndFetchDashboard(): DashboardResult = withContext(Dispatchers.IO) {
        val token = FirebaseManager.getJwtToken() ?: throw IllegalStateException("User not logged in")
        val version = BuildConfig.VERSION_NAME

        val response = app.get(
            url = "$WORKER_BASE_URL/user/dashboard",
            headers = mapOf(
                "Authorization" to "Bearer $token",
                "X-App-Version" to version
            )
        )

        if (response.code == 426) {
            val body = response.text
            val verCheck = parseJson<VersionCheckResponse>(body)
            if (verCheck.status == "blocked") {
                throw VersionDeprecatedException(verCheck.updateUrl ?: "https://github.com")
            }
        }

        if (response.code == 404) {
            throw ProfileNotCreatedException()
        }

        if (!response.isSuccessful) {
            throw Exception("Failed to fetch dashboard: ${response.code}")
        }

        val dashboard = parseJson<DashboardResult>(response.text)
        cachedRole = when (dashboard.role.lowercase()) {
            "premium" -> UserRole.PREMIUM
            "free" -> UserRole.FREE
            else -> UserRole.GUEST
        }
        cachedCreditsRemaining = dashboard.creditsRemaining
        cachedCreditsConsumed = dashboard.creditsConsumed
        cachedUnlockedTitlesCount = dashboard.unlockedTitlesCount
        cachedNextRefreshSeconds = dashboard.nextRefreshSeconds
        cachedIsSupporter = dashboard.isSupporter ?: (cachedRole == UserRole.PREMIUM)
        cachedPremiumBadge = dashboard.premiumBadge ?: "none"
        cachedUsername = dashboard.username ?: ""
        cachedDisplayName = dashboard.displayName ?: ""
        cachedProfilePicUrl = dashboard.profilePicUrl ?: ""
        _profilePicLive.postValue(cachedProfilePicUrl)
        cachedBio = dashboard.bio ?: ""
        dashboard.unlockedTitleIds?.let { ids ->
            cachedUnlockedTitleIds = HashSet(ids)
        }
        saveToCache()

        try {
            val localName = if (cachedDisplayName.isNotEmpty()) cachedDisplayName else cachedUsername
            if (localName.isNotEmpty() || cachedProfilePicUrl.isNotEmpty()) {
                withContext(Dispatchers.Main) {
                    val currentAccounts = DataStoreHelper.accounts.toMutableList()
                    val index = currentAccounts.indexOfFirst { it.keyIndex == DataStoreHelper.selectedKeyIndex }
                    if (index != -1) {
                        val account = currentAccounts[index]
                        val updatedAccount = account.copy(
                            name = if (localName.isNotEmpty()) localName else account.name,
                            customImage = if (cachedProfilePicUrl.isNotEmpty()) cachedProfilePicUrl else account.customImage
                        )
                        currentAccounts[index] = updatedAccount
                        DataStoreHelper.accounts = currentAccounts.toTypedArray()
                        MainActivity.reloadAccountEvent.invoke(true)
                    }
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }

        dashboard
    }

    suspend fun unlockTitle(titleId: Int, titleName: String, tvType: TvType): Boolean = withContext(Dispatchers.IO) {
        val token = FirebaseManager.getJwtToken() ?: return@withContext false
        val response = app.post(
            url = "$WORKER_BASE_URL/title/unlock",
            headers = mapOf("Authorization" to "Bearer $token"),
            json = mapOf(
                "titleId" to titleId,
                "titleName" to titleName,
                "tvType" to tvType.name
            )
        )

        if (response.isSuccessful) {
            val body = parseJson<UnlockResponse>(response.text)
            if (body.success) {
                cachedUnlockedTitleIds.add(titleId)
                cachedCreditsRemaining = maxOf(0, cachedCreditsRemaining - 1)
                cachedCreditsConsumed += 1
                saveToCache()
                return@withContext true
            }
        }
        false
    }

    suspend fun validateDownload(episodeId: Int): Boolean = withContext(Dispatchers.IO) {
        if (cachedRole != UserRole.PREMIUM) return@withContext false
        val token = FirebaseManager.getJwtToken() ?: return@withContext false
        val response = app.post(
            url = "$WORKER_BASE_URL/download/validate",
            headers = mapOf("Authorization" to "Bearer $token"),
            json = mapOf("episodeId" to episodeId)
        )

        if (response.isSuccessful) {
            val body = parseJson<DownloadValidateResponse>(response.text)
            return@withContext body.allowed
        }
        false
    }

    fun hasShownCreditWarning(): Boolean = cachedHasShownCreditWarning
    fun setShownCreditWarning(shown: Boolean) {
        cachedHasShownCreditWarning = shown
        saveToCache()
    }

    fun checkCanPlay(episode: ResultEpisode): PlayCheckResult {
        if (!FirebaseManager.isUserLoggedIn()) return PlayCheckResult.REQUIRE_LOGIN
        if (cachedRole == UserRole.PREMIUM) return PlayCheckResult.ALLOW

        val isMovie = episode.tvType == TvType.Movie || episode.tvType == TvType.AnimeMovie
        val titleId = if (isMovie) episode.id else episode.parentId

        if (isTitleUnlocked(titleId)) {
            return PlayCheckResult.ALLOW
        }

        if (cachedCreditsRemaining <= 0) {
            return PlayCheckResult.REQUIRE_PREMIUM
        }

        if (!cachedHasShownCreditWarning) {
            return PlayCheckResult.SHOW_WARNING_POPUP
        }

        return PlayCheckResult.ALLOW
    }

    fun mockUnlockAll() {
        cachedRole = UserRole.PREMIUM
        saveToCache()
    }

    fun mockResetToFree() {
        cachedRole = UserRole.FREE
        cachedCreditsRemaining = 5
        cachedCreditsConsumed = 0
        cachedUnlockedTitleIds.clear()
        saveToCache()
    }

    suspend fun checkCanDownload(episode: ResultEpisode): DownloadCheckResult {
        if (!FirebaseManager.isUserLoggedIn()) return DownloadCheckResult.REQUIRE_LOGIN
        if (cachedRole != UserRole.PREMIUM) return DownloadCheckResult.REQUIRE_PREMIUM

        val allowed = validateDownload(episode.id)
        return if (allowed) DownloadCheckResult.ALLOW else DownloadCheckResult.LIMIT_EXCEEDED
    }
}

class VersionDeprecatedException(val updateUrl: String) : Exception("App version is outdated. Update required.")
class ProfileNotCreatedException : Exception("User profile not found in database.")

enum class PlayCheckResult {
    ALLOW, REQUIRE_LOGIN, REQUIRE_PREMIUM, SHOW_WARNING_POPUP, BLOCKED_EPISODE
}

enum class DownloadCheckResult {
    ALLOW, REQUIRE_LOGIN, REQUIRE_PREMIUM, LIMIT_EXCEEDED
}


