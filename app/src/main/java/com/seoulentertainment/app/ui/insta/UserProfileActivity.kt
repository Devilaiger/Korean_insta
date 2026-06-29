package com.seoulentertainment.app.ui.insta

import android.content.Context
import android.content.Intent
import android.content.res.ColorStateList
import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.seoulentertainment.app.R
import com.seoulentertainment.app.app
import com.seoulentertainment.app.databinding.ActivityUserProfileBinding
import com.seoulentertainment.app.databinding.DialogCommentsBottomSheetBinding
import com.seoulentertainment.app.databinding.DialogFollowListBinding
import com.seoulentertainment.app.databinding.ItemInstaCommentBinding
import com.seoulentertainment.app.databinding.ItemInstaPostBinding
import com.seoulentertainment.app.databinding.ItemInstaUserBinding
import com.seoulentertainment.app.ui.player.DownloadedPlayerActivity
import com.seoulentertainment.app.utils.DataStoreHelper
import com.seoulentertainment.app.utils.ImageLoader.loadImage
import com.seoulentertainment.app.utils.premium.FirebaseManager
import com.seoulentertainment.app.utils.premium.LiveEmojiAnimator
import com.seoulentertainment.app.utils.premium.PremiumManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.TimeZone

import com.seoulentertainment.app.utils.UIHelper.getStatusBarHeight

class UserProfileActivity : AppCompatActivity() {

    private lateinit var binding: ActivityUserProfileBinding
    private var targetUsername: String = ""
    private var isFollowingByMe: Boolean = false
    private val postsList = mutableListOf<InstaFeedItem>()
    private lateinit var feedAdapter: FeedAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityUserProfileBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val appBar = binding.userProfileAppbar
        val statusBarHeight = getStatusBarHeight()
        appBar.setPadding(
            appBar.paddingLeft,
            statusBarHeight,
            appBar.paddingRight,
            appBar.paddingBottom
        )

        targetUsername = intent.getStringExtra("username") ?: ""
        if (targetUsername.isEmpty()) {
            Toast.makeText(this, "User not specified", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        binding.userProfileToolbar.title = targetUsername
        binding.userProfileToolbar.setNavigationOnClickListener {
            finish()
        }

        setupRecyclerView()
        setupClickListeners()

        loadUserProfile()
        loadUserPosts()
    }

    private fun setupRecyclerView() {
        binding.userProfilePostsRecycler.layoutManager = LinearLayoutManager(this)
        feedAdapter = FeedAdapter(
            postsList,
            onLikeClick = { item, pos -> toggleLike(item, pos) },
            onCommentClick = { item -> showCommentsDialog(item) },
            onFollowClick = { item, pos -> toggleFollowPostUser(item, pos) },
            onMediaClick = { item -> playMedia(item) }
        )
        binding.userProfilePostsRecycler.adapter = feedAdapter
    }

    private fun setupClickListeners() {
        binding.userProfileFollowersLayout.setOnClickListener {
            showFollowListBottomSheet(true, targetUsername)
        }
        binding.userProfileFollowingLayout.setOnClickListener {
            showFollowListBottomSheet(false, targetUsername)
        }
        binding.userProfileBtnFollow.setOnClickListener {
            toggleFollowMainUser(targetUsername)
        }

        val currentUserObj = DataStoreHelper.accounts.firstOrNull { it.keyIndex == DataStoreHelper.selectedKeyIndex }
        val currentUsername = currentUserObj?.name ?: ""
        if (targetUsername == currentUsername) {
            binding.userProfileBtnFollow.visibility = View.GONE
        }
    }

    private fun loadUserProfile() {
        lifecycleScope.launch {
            try {
                val token = FirebaseManager.getJwtToken() ?: return@launch
                val response = withContext(Dispatchers.IO) {
                    app.get(
                        url = "${PremiumManager.WORKER_BASE_URL}/user/info?username=${Uri.encode(targetUsername)}",
                        headers = mapOf("Authorization" to "Bearer $token")
                    )
                }

                if (response.isSuccessful) {
                    val userObj = JSONObject(response.text)
                    val displayName = userObj.optString("displayName", "")
                    val profilePicUrl = userObj.optString("profilePicUrl", "")
                    val bio = userObj.optString("bio", "")
                    val followersCount = userObj.optInt("followersCount", 0)
                    val followingCount = userObj.optInt("followingCount", 0)
                    isFollowingByMe = userObj.optBoolean("isFollowingByMe", false)

                    binding.userProfileName.text = if (displayName.isNotEmpty()) displayName else targetUsername
                    binding.userProfileUsername.text = "@$targetUsername"

                    if (bio.isNotEmpty()) {
                        binding.userProfileBio.text = bio
                        binding.userProfileBio.visibility = View.VISIBLE
                    } else {
                        binding.userProfileBio.visibility = View.GONE
                    }

                    binding.userProfileFollowersCount.text = followersCount.toString()
                    binding.userProfileFollowingCount.text = followingCount.toString()

                    if (profilePicUrl.isNotEmpty()) {
                        binding.userProfilePic.loadImage(profilePicUrl)
                    } else {
                        binding.userProfilePic.setImageResource(R.drawable.ic_outline_account_circle_24)
                    }

                    updateFollowButtonState()

                    // Premium / Donator Badges & Live Emojis
                    val role = userObj.optString("role", "free")
                    val isSupporter = userObj.optBoolean("isSupporter", false)
                    val profileEmoji = userObj.optString("profileEmoji", "none")
                    val emojiChar = userObj.optString("profileEmojiChar", "")
                    val premiumBadgeChar = userObj.optString("premiumBadgeChar", "")

                    if (role == "premium") {
                        binding.userProfileBadge.visibility = View.VISIBLE
                        binding.userProfileBadge.text = "👑 PREMIUM"
                        binding.userProfileBadge.setBackgroundResource(R.drawable.bg_premium_badge)
                    } else if (isSupporter) {
                        binding.userProfileBadge.visibility = View.VISIBLE
                        binding.userProfileBadge.text = "⭐ DONATOR"
                        binding.userProfileBadge.setBackgroundResource(R.drawable.bg_donator_badge)
                    } else {
                        binding.userProfileBadge.visibility = View.GONE
                    }

                    if (emojiChar.isNotEmpty()) {
                        binding.userProfileEmoji.text = emojiChar
                        binding.userProfileEmoji.visibility = View.VISIBLE
                        LiveEmojiAnimator.startLiveAnimation(binding.userProfileEmoji, profileEmoji)
                    } else {
                        LiveEmojiAnimator.stopAnimation(binding.userProfileEmoji)
                        binding.userProfileEmoji.visibility = View.GONE
                    }

                    // Tapping emoji plays animator
                    val triggerAction = View.OnClickListener {
                        if (profileEmoji != "none" && profileEmoji.isNotEmpty()) {
                            LiveEmojiAnimator.playTappedAction(binding.userProfileEmoji, profileEmoji)
                        }
                    }
                    binding.userProfileEmoji.setOnClickListener(triggerAction)
                    binding.userProfileName.setOnClickListener(triggerAction)

                } else {
                    val serverMsg = try { JSONObject(response.text).optString("error") } catch(ex: Exception) { null }
                    val finalMsg = if (!serverMsg.isNullOrBlank()) serverMsg else "Unable to load profile."
                    Toast.makeText(this@UserProfileActivity, finalMsg, Toast.LENGTH_LONG).show()
                }
            } catch (e: Exception) {
                e.printStackTrace()
                val errorMsg = when (e) {
                    is java.net.ConnectException,
                    is java.net.UnknownHostException,
                    is java.net.SocketTimeoutException -> "Network error. Please check your connection."
                    else -> "Unable to load profile. Please try again later."
                }
                Toast.makeText(this@UserProfileActivity, errorMsg, Toast.LENGTH_LONG).show()
            }
        }
    }

    private fun loadUserPosts() {
        lifecycleScope.launch {
            try {
                val token = FirebaseManager.getJwtToken() ?: return@launch
                val response = withContext(Dispatchers.IO) {
                    app.get(
                        url = "${PremiumManager.WORKER_BASE_URL}/feed?username=${Uri.encode(targetUsername)}",
                        headers = mapOf("Authorization" to "Bearer $token")
                    )
                }

                if (response.isSuccessful) {
                    val jsonResponse = JSONObject(response.text)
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

                    feedAdapter.notifyDataSetChanged()
                    binding.userProfileEmptyPosts.visibility = if (postsList.isEmpty()) View.VISIBLE else View.GONE
                } else {
                    val serverMsg = try { JSONObject(response.text).optString("error") } catch(ex: Exception) { null }
                    val finalMsg = if (!serverMsg.isNullOrBlank()) serverMsg else "Unable to load feed."
                    Toast.makeText(this@UserProfileActivity, finalMsg, Toast.LENGTH_LONG).show()
                }
            } catch (e: Exception) {
                e.printStackTrace()
                val errorMsg = when (e) {
                    is java.net.ConnectException,
                    is java.net.UnknownHostException,
                    is java.net.SocketTimeoutException -> "Network error. Please check your connection."
                    else -> "Unable to load feed. Please try again later."
                }
                Toast.makeText(this@UserProfileActivity, errorMsg, Toast.LENGTH_LONG).show()
            }
        }
    }

    private fun updateFollowButtonState() {
        binding.userProfileBtnFollow.text = if (isFollowingByMe) "Following" else "Follow"
    }

    private fun toggleFollowMainUser(username: String) {
        lifecycleScope.launch {
            try {
                val token = FirebaseManager.getJwtToken() ?: return@launch
                val response = withContext(Dispatchers.IO) {
                    app.post(
                        url = "${PremiumManager.WORKER_BASE_URL}/user/follow-toggle",
                        headers = mapOf("Authorization" to "Bearer $token"),
                        json = mapOf("targetUsername" to username)
                    )
                }

                if (response.isSuccessful) {
                    val jsonRes = JSONObject(response.text)
                    val following = jsonRes.optBoolean("following", false)
                    isFollowingByMe = following
                    updateFollowButtonState()
                    loadUserProfile() // Refresh details to show updated followers count
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    private fun toggleFollowPostUser(item: InstaFeedItem, position: Int) {
        lifecycleScope.launch {
            try {
                val token = FirebaseManager.getJwtToken() ?: return@launch
                val response = withContext(Dispatchers.IO) {
                    app.post(
                        url = "${PremiumManager.WORKER_BASE_URL}/user/follow-toggle",
                        headers = mapOf("Authorization" to "Bearer $token"),
                        json = mapOf("targetUsername" to item.username)
                    )
                }

                if (response.isSuccessful) {
                    val jsonRes = JSONObject(response.text)
                    val following = jsonRes.optBoolean("following", false)
                    
                    if (item.username == targetUsername) {
                        isFollowingByMe = following
                        updateFollowButtonState()
                        loadUserProfile()
                    }

                    postsList.forEachIndexed { idx, post ->
                        if (post.username == item.username) {
                            post.isFollowingByMe = following
                            feedAdapter.notifyItemChanged(idx)
                        }
                    }
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    private fun toggleLike(item: InstaFeedItem, position: Int) {
        lifecycleScope.launch {
            try {
                val token = FirebaseManager.getJwtToken() ?: return@launch
                val response = withContext(Dispatchers.IO) {
                    app.post(
                        url = "${PremiumManager.WORKER_BASE_URL}/post/like-toggle",
                        headers = mapOf("Authorization" to "Bearer $token"),
                        json = mapOf("itemId" to item.id, "itemType" to item.itemType)
                    )
                }

                if (response.isSuccessful) {
                    val jsonRes = JSONObject(response.text)
                    val liked = jsonRes.optBoolean("liked", false)
                    item.isLiked = liked
                    if (liked) {
                        item.likes += 1
                    } else {
                        item.likes = Math.max(0, item.likes - 1)
                    }
                    feedAdapter.notifyItemChanged(position)
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    private fun playMedia(item: InstaFeedItem) {
        if (item.postType == "video") {
            try {
                val intent = Intent(this, DownloadedPlayerActivity::class.java).apply {
                    action = Intent.ACTION_VIEW
                    data = Uri.parse(item.url)
                }
                startActivity(intent)
            } catch (e: Exception) {
                Toast.makeText(this, "Could not open video player", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun showCommentsDialog(item: InstaFeedItem) {
        val bottomSheet = BottomSheetDialog(this)
        val sheetBinding = DialogCommentsBottomSheetBinding.inflate(layoutInflater)
        bottomSheet.setContentView(sheetBinding.root)

        val commentsList = mutableListOf<InstaCommentItem>()
        val adapter = CommentsAdapter(commentsList)

        sheetBinding.commentsRecycler.layoutManager = LinearLayoutManager(this)
        sheetBinding.commentsRecycler.adapter = adapter

        fun loadComments() {
            lifecycleScope.launch {
                try {
                    val token = FirebaseManager.getJwtToken() ?: return@launch
                    val response = withContext(Dispatchers.IO) {
                        app.get(
                            url = "${PremiumManager.WORKER_BASE_URL}/comment/get?itemId=${item.id}",
                            headers = mapOf("Authorization" to "Bearer $token")
                        )
                    }

                    if (response.isSuccessful) {
                        val jsonRes = JSONObject(response.text)
                        val array = jsonRes.optJSONArray("comments")
                        commentsList.clear()
                        if (array != null) {
                            for (i in 0 until array.length()) {
                                val obj = array.getJSONObject(i)
                                commentsList.add(
                                    InstaCommentItem(
                                        commentId = obj.getString("commentId"),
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
            val text = sheetBinding.commentInput.text?.toString()?.trim() ?: ""
            if (text.isEmpty()) return@setOnClickListener

            sheetBinding.commentBtnSend.isEnabled = false

            lifecycleScope.launch {
                try {
                    val token = FirebaseManager.getJwtToken() ?: return@launch
                    val response = withContext(Dispatchers.IO) {
                        app.post(
                            url = "${PremiumManager.WORKER_BASE_URL}/comment/create",
                            headers = mapOf("Authorization" to "Bearer $token"),
                            json = mapOf(
                                "itemId" to item.id,
                                "itemType" to item.itemType,
                                "commentText" to text
                            )
                        )
                    }

                    if (response.isSuccessful) {
                        sheetBinding.commentInput.text?.clear()
                        loadComments()

                        item.comments += 1
                        val feedPos = postsList.indexOf(item)
                        if (feedPos != -1) {
                            feedAdapter.notifyItemChanged(feedPos)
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

    private fun showFollowListBottomSheet(isFollowers: Boolean, username: String) {
        val bottomSheet = BottomSheetDialog(this)
        val sheetBinding = DialogFollowListBinding.inflate(layoutInflater)
        bottomSheet.setContentView(sheetBinding.root)

        sheetBinding.followListTitle.text = if (isFollowers) "Followers" else "Following"

        val followUsers = mutableListOf<FollowUserItem>()
        val adapter = FollowListAdapter(followUsers) { user, pos ->
            toggleFollowListUser(user, pos)
        }

        sheetBinding.followListRecycler.layoutManager = LinearLayoutManager(this)
        sheetBinding.followListRecycler.adapter = adapter

        sheetBinding.followListBtnClose.setOnClickListener {
            bottomSheet.dismiss()
        }

        lifecycleScope.launch {
            try {
                val token = FirebaseManager.getJwtToken() ?: return@launch
                val path = if (isFollowers) "/user/followers?username=${Uri.encode(username)}" else "/user/following?username=${Uri.encode(username)}"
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

    private fun toggleFollowListUser(user: FollowUserItem, position: Int) {
        lifecycleScope.launch {
            try {
                val token = FirebaseManager.getJwtToken() ?: return@launch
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

                    if (user.username == targetUsername) {
                        isFollowingByMe = following
                        updateFollowButtonState()
                    }
                    loadUserProfile()
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    // ─── UTILS ──────────────────────────────────────────────────────────────────

    private fun formatRelativeTime(createdAt: String): String {
        return try {
            val sdf = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", Locale.getDefault())
            sdf.timeZone = TimeZone.getTimeZone("UTC")
            val date = sdf.parse(createdAt) ?: return ""
            val diff = System.currentTimeMillis() - date.time
            val diffSec = diff / 1000
            val diffMin = diffSec / 60
            val diffHour = diffMin / 60
            val diffDay = diffHour / 24

            when {
                diffSec < 60 -> "Just now"
                diffMin < 60 -> "${diffMin}m ago"
                diffHour < 24 -> "${diffHour}h ago"
                diffDay < 7 -> "${diffDay}d ago"
                else -> {
                    val outSdf = SimpleDateFormat("MMM d, yyyy", Locale.getDefault())
                    outSdf.format(date)
                }
            }
        } catch (e: Exception) {
            ""
        }
    }

    // ─── MODEL CLASSES ──────────────────────────────────────────────────────────

    data class InstaFeedItem(
        val id: String,
        val username: String,
        val displayName: String,
        val profilePicUrl: String,
        val link: String,
        val url: String,
        val url1080p: String,
        val caption: String,
        var likes: Int,
        var comments: Int,
        val shares: Int,
        val views: Int,
        val postType: String,
        val itemType: String,
        val createdAt: String,
        val isPremium: Boolean,
        var isLiked: Boolean,
        var isFollowingByMe: Boolean
    )

    data class FollowUserItem(
        val username: String,
        val displayName: String,
        val profilePicUrl: String,
        val bio: String,
        var isFollowingByMe: Boolean
    )

    data class InstaCommentItem(
        val commentId: String,
        val commentText: String,
        val createdAt: String,
        val username: String,
        val displayName: String,
        val profilePicUrl: String
    )

    // ─── ADAPTERS ───────────────────────────────────────────────────────────────

    private inner class FeedAdapter(
        private val list: List<InstaFeedItem>,
        private val onLikeClick: (InstaFeedItem, Int) -> Unit,
        private val onCommentClick: (InstaFeedItem) -> Unit,
        private val onFollowClick: (InstaFeedItem, Int) -> Unit,
        private val onMediaClick: (InstaFeedItem) -> Unit
    ) : RecyclerView.Adapter<FeedAdapter.ViewHolder>() {

        inner class ViewHolder(val binding: ItemInstaPostBinding) : RecyclerView.ViewHolder(binding.root)

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
            val binding = ItemInstaPostBinding.inflate(LayoutInflater.from(parent.context), parent, false)
            return ViewHolder(binding)
        }

        override fun onBindViewHolder(holder: ViewHolder, position: Int) {
            val item = list[position]
            val binding = holder.binding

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

            val currentUserObj = DataStoreHelper.accounts.firstOrNull { it.keyIndex == DataStoreHelper.selectedKeyIndex }
            val currentUsername = currentUserObj?.name ?: ""
            if (item.username == currentUsername) {
                binding.postBtnFollow.visibility = View.GONE
            } else {
                binding.postBtnFollow.visibility = View.VISIBLE
                binding.postBtnFollow.text = if (item.isFollowingByMe) "Following" else "Follow"
            }

            val likeColor = ContextCompat.getColor(binding.root.context, if (item.isLiked) R.color.colorPrimary else R.color.iconColor)
            binding.postBtnLike.setImageResource(if (item.isLiked) R.drawable.ic_baseline_favorite_24 else R.drawable.ic_baseline_favorite_border_24)
            binding.postBtnLike.imageTintList = ColorStateList.valueOf(likeColor)

            binding.postBtnLike.setOnClickListener {
                onLikeClick(item, position)
            }

            binding.postBtnComment.setOnClickListener {
                onCommentClick(item)
            }

            binding.postBtnFollow.setOnClickListener {
                onFollowClick(item, position)
            }

            var lastClickTime = 0L
            binding.postMediaImage.setOnClickListener {
                val currentTime = System.currentTimeMillis()
                if (currentTime - lastClickTime < 300) {
                    if (!item.isLiked) {
                        onLikeClick(item, position)
                    }
                } else {
                    onMediaClick(item)
                }
                lastClickTime = currentTime
            }
        }

        override fun getItemCount(): Int = list.size
    }

    private inner class CommentsAdapter(
        private val list: List<InstaCommentItem>
    ) : RecyclerView.Adapter<CommentsAdapter.ViewHolder>() {

        inner class ViewHolder(val binding: ItemInstaCommentBinding) : RecyclerView.ViewHolder(binding.root)

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
            val binding = ItemInstaCommentBinding.inflate(LayoutInflater.from(parent.context), parent, false)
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
        }

        override fun getItemCount(): Int = list.size
    }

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
}
