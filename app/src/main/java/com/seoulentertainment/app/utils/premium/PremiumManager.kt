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
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError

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

    private var dynamicallyFetchedUrl: String? = null

    val WORKER_BASE_URL: String
        get() {
            if (BuildConfig.DEBUG && isEmulator()) {
                return "http://10.0.2.2:8787"
            }
            return dynamicallyFetchedUrl ?: "https://seoul-insta-premium.anuragchauhan00108.workers.dev"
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
        val premiumBadge: String? = null,
        val profileEmoji: String? = null,
        val premiumBadgeChar: String? = null,
        val profileEmojiChar: String? = null,
        val profileEmojiAnim: String? = null,
        val followersCount: Int? = 0,
        val followingCount: Int? = 0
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
    private var cachedProfileEmoji: String = "none"
    private var cachedPremiumBadgeChar: String = ""
    private var cachedProfileEmojiChar: String = ""
    private var cachedProfileEmojiAnim: String = "none"
    private var cachedUsername: String = ""
    private var cachedDisplayName: String = ""
    private var cachedProfilePicUrl: String = ""
    private var cachedBio: String = ""
    private var cachedHasShownCreditWarning: Boolean = false
    private var cachedFollowersCount: Int = 0
    private var cachedFollowingCount: Int = 0

    private const val PREFS_NAME = "premium_manager_prefs"
    private const val KEY_ROLE = "cached_role"
    private const val KEY_CREDITS_REMAINING = "cached_credits_remaining"
    private const val KEY_CREDITS_CONSUMED = "cached_credits_consumed"
    private const val KEY_UNLOCKED_TITLES_COUNT = "cached_unlocked_titles_count"
    private const val KEY_NEXT_REFRESH_SECONDS = "cached_next_refresh_seconds"
    private const val KEY_UNLOCKED_IDS = "cached_unlocked_ids"
    private const val KEY_IS_SUPPORTER = "cached_is_supporter"
    private const val KEY_PREMIUM_BADGE = "cached_premium_badge"
    private const val KEY_PROFILE_EMOJI = "cached_profile_emoji"
    private const val KEY_PREMIUM_BADGE_CHAR = "cached_premium_badge_char"
    private const val KEY_PROFILE_EMOJI_CHAR = "cached_profile_emoji_char"
    private const val KEY_PROFILE_EMOJI_ANIM = "cached_profile_emoji_anim"
    private const val KEY_USERNAME = "cached_username"
    private const val KEY_DISPLAY_NAME = "cached_display_name"
    private const val KEY_PROFILE_PIC_URL = "cached_profile_pic_url"
    private const val KEY_BIO = "cached_bio"
    private const val KEY_HAS_SHOWN_CREDIT_WARNING = "cached_has_shown_credit_warning"
    private const val KEY_FOLLOWERS_COUNT = "cached_followers_count"
    private const val KEY_FOLLOWING_COUNT = "cached_following_count"
    private const val KEY_DYNAMIC_WORKER_URL = "dynamic_worker_url"

    private val _profilePicLive = MutableLiveData<String>()
    val profilePicLive: LiveData<String> get() = _profilePicLive

    init {
        loadFromCache()
        startListeningForWorkerUrl()
    }

    private fun startListeningForWorkerUrl() {
        if (BuildConfig.DEBUG && isEmulator()) return
        try {
            val database = FirebaseDatabase.getInstance()
            val ref = database.getReference("config/premium_worker_url")
            ref.addValueEventListener(object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    val url = snapshot.value as? String
                    if (!url.isNullOrBlank() && url.startsWith("https://")) {
                        dynamicallyFetchedUrl = url
                        saveToCache()
                    }
                }

                override fun onCancelled(error: DatabaseError) {
                    // Fail silently
                }
            })
        } catch (e: Exception) {
            e.printStackTrace()
        }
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
        cachedProfileEmoji = prefs.getString(KEY_PROFILE_EMOJI, "none") ?: "none"
        cachedPremiumBadgeChar = prefs.getString(KEY_PREMIUM_BADGE_CHAR, "") ?: ""
        cachedProfileEmojiChar = prefs.getString(KEY_PROFILE_EMOJI_CHAR, "") ?: ""
        cachedProfileEmojiAnim = prefs.getString(KEY_PROFILE_EMOJI_ANIM, "none") ?: "none"
        cachedUsername = prefs.getString(KEY_USERNAME, "") ?: ""
        cachedDisplayName = prefs.getString(KEY_DISPLAY_NAME, "") ?: ""
        cachedProfilePicUrl = prefs.getString(KEY_PROFILE_PIC_URL, "") ?: ""
        _profilePicLive.postValue(cachedProfilePicUrl)
        cachedBio = prefs.getString(KEY_BIO, "") ?: ""
        cachedHasShownCreditWarning = prefs.getBoolean(KEY_HAS_SHOWN_CREDIT_WARNING, false)
        cachedFollowersCount = prefs.getInt(KEY_FOLLOWERS_COUNT, 0)
        cachedFollowingCount = prefs.getInt(KEY_FOLLOWING_COUNT, 0)
        dynamicallyFetchedUrl = prefs.getString(KEY_DYNAMIC_WORKER_URL, null)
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
        prefs.putString(KEY_PROFILE_EMOJI, cachedProfileEmoji)
        prefs.putString(KEY_PREMIUM_BADGE_CHAR, cachedPremiumBadgeChar)
        prefs.putString(KEY_PROFILE_EMOJI_CHAR, cachedProfileEmojiChar)
        prefs.putString(KEY_PROFILE_EMOJI_ANIM, cachedProfileEmojiAnim)
        prefs.putString(KEY_USERNAME, cachedUsername)
        prefs.putString(KEY_DISPLAY_NAME, cachedDisplayName)
        prefs.putString(KEY_PROFILE_PIC_URL, cachedProfilePicUrl)
        prefs.putString(KEY_BIO, cachedBio)
        prefs.putBoolean(KEY_HAS_SHOWN_CREDIT_WARNING, cachedHasShownCreditWarning)
        prefs.putInt(KEY_FOLLOWERS_COUNT, cachedFollowersCount)
        prefs.putInt(KEY_FOLLOWING_COUNT, cachedFollowingCount)
        prefs.putString(KEY_UNLOCKED_IDS, cachedUnlockedTitleIds.joinToString(","))
        prefs.putString(KEY_DYNAMIC_WORKER_URL, dynamicallyFetchedUrl)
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
        cachedProfileEmoji = "none"
        cachedPremiumBadgeChar = ""
        cachedProfileEmojiChar = ""
        cachedProfileEmojiAnim = "none"
        cachedUsername = ""
        cachedDisplayName = ""
        cachedProfilePicUrl = ""
        cachedBio = ""
        cachedHasShownCreditWarning = false
        cachedFollowersCount = 0
        cachedFollowingCount = 0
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
    fun getProfileEmoji(): String = cachedProfileEmoji
    fun getPremiumBadgeChar(): String = cachedPremiumBadgeChar
    fun getProfileEmojiChar(): String = cachedProfileEmojiChar
    fun getProfileEmojiAnim(): String = cachedProfileEmojiAnim
    fun getUsername(): String = cachedUsername
    fun getDisplayName(): String = cachedDisplayName
    fun getProfilePicUrl(): String = cachedProfilePicUrl
    fun getBio(): String = cachedBio
    fun getFollowersCount(): Int = cachedFollowersCount
    fun getFollowingCount(): Int = cachedFollowingCount

    val ALL_BADGE_IDS = listOf(
        "none", "gold_crown", "supporter_star", "verified_badge", "fire_badge",
        "heart_badge", "rocket_badge", "developer_badge", "vip_badge",
        "staff_badge", "partner_badge", "og_badge"
    )

    val ALL_EMOJI_IDS = listOf(
        "none", "happy", "sad", "angry", "cool", "love", "laugh", "party",
        "fire", "heart", "rocket"
    )

    fun getBadgeLabel(id: String): String {
        return getOfflineDefaultOptions().badges.firstOrNull { it.id == id }?.label ?: "None"
    }

    fun getBadgeEmoji(id: String): String {
        return getOfflineDefaultOptions().badges.firstOrNull { it.id == id }?.character ?: ""
    }

    fun getProfileEmojiLabel(id: String): String {
        return getOfflineDefaultOptions().emojis.firstOrNull { it.id == id }?.label ?: "None"
    }

    fun getProfileEmojiCharacter(id: String): String {
        return getOfflineDefaultOptions().emojis.firstOrNull { it.id == id }?.character ?: ""
    }

    data class ProfileBadgeOption(
        val id: String,
        val character: String,
        val label: String
    )

    data class ProfileEmojiOption(
        val id: String,
        val character: String,
        val label: String,
        val animationType: String
    )

    data class ProfileOptionsResponse(
        val badges: List<ProfileBadgeOption>,
        val emojis: List<ProfileEmojiOption>
    )

    data class UnlockHistoryItem(
        val titleId: Int,
        val titleName: String,
        val tvType: String,
        val poster_url: String? = null,
        val unlockedAt: String? = null
    )

    data class UnlockHistoryResponse(
        val success: Boolean,
        val history: List<UnlockHistoryItem>
    )

    private var cachedBadgeOptions: List<ProfileBadgeOption>? = null
    private var cachedEmojiOptions: List<ProfileEmojiOption>? = null

    suspend fun fetchProfileOptions(): ProfileOptionsResponse = withContext(Dispatchers.IO) {
        val token = FirebaseManager.getJwtToken() ?: throw IllegalStateException("User not logged in")
        val response = app.get(
            url = "$WORKER_BASE_URL/user/profile/options",
            headers = mapOf("Authorization" to "Bearer $token")
        )
        if (!response.isSuccessful) {
            throw Exception("Failed to fetch profile options: ${response.code}")
        }
        val options = parseJson<ProfileOptionsResponse>(response.text)
        cachedBadgeOptions = options.badges
        cachedEmojiOptions = options.emojis
        options
    }

    suspend fun fetchUnlockHistory(): List<UnlockHistoryItem> = withContext(Dispatchers.IO) {
        val token = FirebaseManager.getJwtToken() ?: throw IllegalStateException("User not logged in")
        val response = app.get(
            url = "$WORKER_BASE_URL/user/unlock-history",
            headers = mapOf("Authorization" to "Bearer $token")
        )
        if (!response.isSuccessful) {
            throw Exception("Failed to fetch unlock history: ${response.code}")
        }
        val res = parseJson<UnlockHistoryResponse>(response.text)
        res.history
    }

    fun getOfflineDefaultOptions(): ProfileOptionsResponse {
        val defaultBadges = listOf(
            ProfileBadgeOption("none", "", "None"),
            ProfileBadgeOption("gold_crown", "👑", "👑 Premium Supporter"),
            ProfileBadgeOption("supporter_star", "⭐", "⭐ App Donator"),
            ProfileBadgeOption("verified_badge", "✔", "✔ Verified Account"),
            ProfileBadgeOption("fire_badge", "🔥", "🔥 Hot / Active User"),
            ProfileBadgeOption("heart_badge", "💖", "💖 Beloved Supporter"),
            ProfileBadgeOption("rocket_badge", "🚀", "🚀 Early Supporter"),
            ProfileBadgeOption("developer_badge", "💻", "💻 Developer/PC Geek"),
            ProfileBadgeOption("vip_badge", "✨", "✨ VIP Member"),
            ProfileBadgeOption("staff_badge", "🛡️", "🛡️ Staff Member"),
            ProfileBadgeOption("partner_badge", "🤝", "🤝 Official Partner"),
            ProfileBadgeOption("og_badge", "🥇", "🥇 OG Supporter")
        )
        val defaultEmojis = listOf(
            ProfileEmojiOption("none", "", "None", "none"),
            ProfileEmojiOption("happy", "😊", "😊 Happy", "happy"),
            ProfileEmojiOption("sad", "😢", "😢 Sad", "sad"),
            ProfileEmojiOption("angry", "😡", "😡 Angry", "angry"),
            ProfileEmojiOption("cool", "😎", "😎 Cool", "cool"),
            ProfileEmojiOption("love", "😍", "😍 In Love", "love"),
            ProfileEmojiOption("laugh", "😄", "😄 Laughing", "laugh"),
            ProfileEmojiOption("party", "🥳", "🥳 Party", "party"),
            ProfileEmojiOption("fire", "🔥", "🔥 Fire", "fire"),
            ProfileEmojiOption("heart", "💖", "💖 Heart", "love"),
            ProfileEmojiOption("rocket", "🚀", "🚀 Rocket", "rocket")
        )
        return ProfileOptionsResponse(defaultBadges, defaultEmojis)
    }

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
        cachedProfileEmoji = dashboard.profileEmoji ?: "none"
        cachedPremiumBadgeChar = dashboard.premiumBadgeChar ?: ""
        cachedProfileEmojiChar = dashboard.profileEmojiChar ?: ""
        cachedProfileEmojiAnim = dashboard.profileEmojiAnim ?: "none"
        cachedUsername = dashboard.username ?: ""
        cachedDisplayName = dashboard.displayName ?: ""
        cachedProfilePicUrl = dashboard.profilePicUrl ?: ""
        _profilePicLive.postValue(cachedProfilePicUrl)
        cachedBio = dashboard.bio ?: ""
        cachedFollowersCount = dashboard.followersCount ?: 0
        cachedFollowingCount = dashboard.followingCount ?: 0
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

    suspend fun unlockTitle(titleId: Int, titleName: String, tvType: TvType, posterUrl: String? = null): Boolean = withContext(Dispatchers.IO) {
        val token = FirebaseManager.getJwtToken() ?: return@withContext false
        val response = app.post(
            url = "$WORKER_BASE_URL/title/unlock",
            headers = mapOf("Authorization" to "Bearer $token"),
            json = mapOf(
                "titleId" to titleId,
                "titleName" to titleName,
                "tvType" to tvType.name,
                "posterUrl" to (posterUrl ?: "")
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


