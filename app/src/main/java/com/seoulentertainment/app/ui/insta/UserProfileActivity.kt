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
import com.seoulentertainment.app.MainActivity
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
import com.seoulentertainment.app.utils.premium.FeedCacheManager
import com.seoulentertainment.app.ui.insta.InstaFragment.InstaFeedItem
import android.widget.LinearLayout
import android.widget.EditText
import android.widget.Button
import android.widget.FrameLayout
import android.widget.ScrollView
import android.graphics.Color
import android.graphics.Typeface
import com.google.android.material.imageview.ShapeableImageView
import android.widget.ImageView
import com.seoulentertainment.app.ui.premium.ProfileEditActivity
import com.seoulentertainment.app.CommonActivity.loadThemes

class UserProfileActivity : AppCompatActivity() {

    private lateinit var binding: ActivityUserProfileBinding
    private var targetUsername: String = ""
    private var isFollowingByMe: Boolean = false
    private var isBlockedByMe: Boolean = false
    private var hasBlockedMe: Boolean = false
    private val postsList = mutableListOf<InstaFeedItem>()
    private lateinit var gridAdapter: ProfilePostGridAdapter
    private var cachedProfilePicUrl = ""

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

        loadFromCache()

        loadUserProfile()
        loadUserPosts()
    }

    private fun setupRecyclerView() {
        binding.userProfilePostsRecycler.layoutManager = androidx.recyclerview.widget.GridLayoutManager(this, 3)
        gridAdapter = ProfilePostGridAdapter(postsList) { item ->
            showPostDetailDialog(item)
        }
        binding.userProfilePostsRecycler.adapter = gridAdapter
    }

    private fun setupClickListeners() {
        binding.userProfileFollowersLayout.setOnClickListener {
            val intent = Intent(this, FollowListActivity::class.java).apply {
                putExtra("username", targetUsername)
                putExtra("isFollowers", true)
            }
            startActivity(intent)
        }
        binding.userProfileFollowingLayout.setOnClickListener {
            val intent = Intent(this, FollowListActivity::class.java).apply {
                putExtra("username", targetUsername)
                putExtra("isFollowers", false)
            }
            startActivity(intent)
        }
        binding.userProfileBtnFollow.setOnClickListener {
            toggleFollowMainUser(targetUsername)
        }
        binding.userProfileBtnMessage.setOnClickListener {
            val intent = Intent(this, ChatActivity::class.java).apply {
                putExtra("contactUsername", targetUsername)
                putExtra("contactDisplayName", binding.userProfileName.text.toString())
                putExtra("contactProfilePicUrl", cachedProfilePicUrl)
            }
            startActivity(intent)
        }
        val currentUserObj = DataStoreHelper.accounts.firstOrNull { it.keyIndex == DataStoreHelper.selectedKeyIndex }
        val currentUsername = currentUserObj?.name ?: ""
        if (targetUsername == currentUsername) {
            binding.userProfileBtnFollow.visibility = View.GONE
            binding.userProfileBtnMessage.visibility = View.GONE
        }

        binding.userProfilePic.setOnLongClickListener {
            showProfileZoomDialog()
            true
        }
    }

    private fun loadUserProfile() {
        lifecycleScope.launch {
            try {
                val token = FirebaseManager.getJwtToken() ?: return@launch
                val (isSuccessful, responseText) = withContext(Dispatchers.IO) {
                    val resp = app.get(
                        url = "${PremiumManager.WORKER_BASE_URL}/user/info?username=${Uri.encode(targetUsername)}",
                        headers = mapOf("Authorization" to "Bearer $token")
                    )
                    resp.isSuccessful to if (resp.isSuccessful) resp.text else null
                }

                if (isSuccessful && responseText != null) {
                    val userObj = JSONObject(responseText)
                    val displayName = userObj.optString("displayName", "")
                    val profilePicUrl = userObj.optString("profilePicUrl", "")
                    val bio = userObj.optString("bio", "")
                    val followersCount = userObj.optInt("followersCount", 0)
                    val followingCount = userObj.optInt("followingCount", 0)
                    isFollowingByMe = userObj.optBoolean("isFollowingByMe", false)
                    isBlockedByMe = userObj.optBoolean("isBlockedByMe", false)
                    hasBlockedMe = userObj.optBoolean("hasBlockedMe", false)

                    binding.userProfileName.text = if (displayName.isNotEmpty()) displayName else targetUsername
                    binding.userProfileUsername.text = "@$targetUsername"

                    if (bio.isNotEmpty()) {
                        binding.userProfileBio.text = bio
                        binding.userProfileBio.visibility = View.VISIBLE
                    } else {
                        binding.userProfileBio.visibility = View.GONE
                    }

                    binding.userProfileFollowersCount.text = followersCount.toString()
                    cachedProfilePicUrl = profilePicUrl

                    binding.userProfileFollowingCount.text = followingCount.toString()

                    if (profilePicUrl.isNotEmpty()) {
                        binding.userProfilePic.loadImage(profilePicUrl)
                    } else {
                        binding.userProfilePic.setImageResource(R.drawable.ic_outline_account_circle_24)
                    }

                    updateProfileButtonsState()
                    saveToCache()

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
                    val serverMsg = try { JSONObject(responseText ?: "{}").optString("error") } catch(ex: Exception) { null }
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
                val (isSuccessful, responseText) = withContext(Dispatchers.IO) {
                    val resp = app.get(
                        url = "${PremiumManager.WORKER_BASE_URL}/feed?username=${Uri.encode(targetUsername)}",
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
                    if (isBlockedByMe) {
                        binding.userProfileEmptyPosts.text = "You have blocked this user."
                        binding.userProfileEmptyPosts.visibility = View.VISIBLE
                        binding.userProfilePostsRecycler.visibility = View.GONE
                    } else if (hasBlockedMe) {
                        binding.userProfileEmptyPosts.text = "Account unavailable."
                        binding.userProfileEmptyPosts.visibility = View.VISIBLE
                        binding.userProfilePostsRecycler.visibility = View.GONE
                    } else {
                        binding.userProfileEmptyPosts.text = "No posts yet"
                        binding.userProfileEmptyPosts.visibility = if (postsList.isEmpty()) View.VISIBLE else View.GONE
                        binding.userProfilePostsRecycler.visibility = if (postsList.isEmpty()) View.GONE else View.VISIBLE
                    }
                    saveToCache()
                } else {
                    val serverMsg = try { JSONObject(responseText ?: "{}").optString("error") } catch(ex: Exception) { null }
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

    private fun updateProfileButtonsState() {
        val currentUserObj = DataStoreHelper.accounts.firstOrNull { it.keyIndex == DataStoreHelper.selectedKeyIndex }
        val currentUsername = currentUserObj?.name ?: ""

        if (targetUsername == currentUsername) {
            binding.userProfileBtnFollow.visibility = View.GONE
            binding.userProfileBtnMessage.visibility = View.GONE
            return
        }

        if (isBlockedByMe || hasBlockedMe) {
            binding.userProfileBtnFollow.visibility = View.GONE
            binding.userProfileBtnMessage.visibility = View.GONE
        } else {
            binding.userProfileBtnFollow.visibility = View.VISIBLE
            binding.userProfileBtnMessage.visibility = View.VISIBLE
            binding.userProfileBtnFollow.text = if (isFollowingByMe) "Unfollow" else "Follow"
        }
    }

    private fun toggleFollowMainUser(username: String) {
        lifecycleScope.launch {
            try {
                val token = FirebaseManager.getJwtToken() ?: return@launch
                val (isSuccessful, responseText) = withContext(Dispatchers.IO) {
                    val resp = app.post(
                        url = "${PremiumManager.WORKER_BASE_URL}/user/follow-toggle",
                        headers = mapOf("Authorization" to "Bearer $token"),
                        json = mapOf("targetUsername" to username)
                    )
                    resp.isSuccessful to if (resp.isSuccessful) resp.text else null
                }

                if (isSuccessful && responseText != null) {
                    val jsonRes = JSONObject(responseText)
                    val following = jsonRes.optBoolean("following", false)
                    isFollowingByMe = following
                    updateProfileButtonsState()
                    saveToCache()
                    loadUserProfile() // Refresh details to show updated followers count
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    private fun toggleBlockUser(username: String) {
        lifecycleScope.launch {
            try {
                val token = FirebaseManager.getJwtToken() ?: return@launch
                val (isSuccessful, responseText) = withContext(Dispatchers.IO) {
                    val resp = app.post(
                        url = "${PremiumManager.WORKER_BASE_URL}/user/block-toggle",
                        headers = mapOf("Authorization" to "Bearer $token"),
                        json = mapOf("targetUsername" to username)
                    )
                    resp.isSuccessful to resp.text
                }

                if (isSuccessful && responseText != null) {
                    val jsonRes = JSONObject(responseText)
                    val blocked = jsonRes.optBoolean("blocked", false)
                    isBlockedByMe = blocked
                    val msg = jsonRes.optString("message", "")
                    if (msg.isNotEmpty()) {
                        Toast.makeText(this@UserProfileActivity, msg, Toast.LENGTH_SHORT).show()
                    }
                    if (blocked) {
                        isFollowingByMe = false
                        postsList.clear()
                        gridAdapter.notifyDataSetChanged()
                    }
                    updateProfileButtonsState()
                    saveToCache()
                    loadUserProfile()
                    loadUserPosts()
                } else {
                    val serverMsg = try { JSONObject(responseText ?: "{}").optString("error") } catch(ex: Exception) { null }
                    val finalMsg = if (!serverMsg.isNullOrBlank()) serverMsg else "Failed to update block status."
                    Toast.makeText(this@UserProfileActivity, finalMsg, Toast.LENGTH_SHORT).show()
                }
            } catch (e: Exception) {
                e.printStackTrace()
                Toast.makeText(this@UserProfileActivity, "Error updating block status", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun toggleFollowPostUser(item: InstaFeedItem, position: Int) {
        lifecycleScope.launch {
            try {
                val token = FirebaseManager.getJwtToken() ?: return@launch
                val (isSuccessful, responseText) = withContext(Dispatchers.IO) {
                    val resp = app.post(
                        url = "${PremiumManager.WORKER_BASE_URL}/user/follow-toggle",
                        headers = mapOf("Authorization" to "Bearer $token"),
                        json = mapOf("targetUsername" to item.username)
                    )
                    resp.isSuccessful to if (resp.isSuccessful) resp.text else null
                }

                if (isSuccessful && responseText != null) {
                    val jsonRes = JSONObject(responseText)
                    val following = jsonRes.optBoolean("following", false)
                    
                    if (item.username == targetUsername) {
                        isFollowingByMe = following
                        updateProfileButtonsState()
                        loadUserProfile()
                    }

                    postsList.forEachIndexed { idx, post ->
                        if (post.username == item.username) {
                            post.isFollowingByMe = following
                            gridAdapter.notifyItemChanged(idx)
                        }
                    }
                    saveToCache()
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
                    gridAdapter.notifyItemChanged(position)
                    saveToCache()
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
        } else {
            if (item.link.isNotEmpty() && item.link.startsWith("seshare:")) {
                try {
                    val intent = Intent(this, MainActivity::class.java).apply {
                        data = Uri.parse(item.link)
                        flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
                    }
                    startActivity(intent)
                } catch (e: Exception) {
                    e.printStackTrace()
                }
            }
        }
    }

    private fun showCommentsDialog(parentPost: InstaFeedItem) {
        val bottomSheet = BottomSheetDialog(this)
        val sheetBinding = DialogCommentsBottomSheetBinding.inflate(layoutInflater)
        bottomSheet.setContentView(sheetBinding.root)
        bottomSheet.window?.setSoftInputMode(android.view.WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE)

        val commentsList = mutableListOf<InstaCommentItem>()
        val adapter = CommentsAdapter(parentPost, commentsList)

        sheetBinding.commentsRecycler.layoutManager = LinearLayoutManager(this)
        sheetBinding.commentsRecycler.adapter = adapter

        fun loadComments() {
            lifecycleScope.launch {
                try {
                    val token = FirebaseManager.getJwtToken() ?: return@launch
                    val (isSuccessful, responseText) = withContext(Dispatchers.IO) {
                        val resp = app.get(
                            url = "${PremiumManager.WORKER_BASE_URL}/comment/get?itemId=${parentPost.id}",
                            headers = mapOf("Authorization" to "Bearer $token")
                        )
                        resp.isSuccessful to if (resp.isSuccessful) resp.text else null
                    }

                    if (isSuccessful && responseText != null) {
                        val jsonRes = JSONObject(responseText)
                        val results = jsonRes.getJSONArray("comments")
                        commentsList.clear()
                        for (i in 0 until results.length()) {
                            val obj = results.getJSONObject(i)
                            commentsList.add(
                                InstaCommentItem(
                                    commentId = obj.getString("commentId"),
                                    commentText = obj.getString("commentText"),
                                    createdAt = obj.getString("createdAt"),
                                    username = obj.getString("username"),
                                    displayName = obj.optString("displayName", ""),
                                    profilePicUrl = obj.optString("profilePicUrl", "")
                                )
                            )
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
            if (text.isNotEmpty()) {
                sheetBinding.commentBtnSend.isEnabled = false
                lifecycleScope.launch {
                    try {
                        val token = FirebaseManager.getJwtToken() ?: return@launch
                        val response = withContext(Dispatchers.IO) {
                            app.post(
                                url = "${PremiumManager.WORKER_BASE_URL}/comment/create",
                                headers = mapOf("Authorization" to "Bearer $token"),
                                json = mapOf(
                                    "itemId" to parentPost.id,
                                    "itemType" to parentPost.itemType,
                                    "commentText" to text
                                )
                            )
                        }

                        if (response.isSuccessful) {
                            sheetBinding.commentInput.text?.clear()
                            loadComments()

                            parentPost.comments += 1
                            val feedPos = postsList.indexOf(parentPost)
                            if (feedPos != -1) {
                                gridAdapter.notifyItemChanged(feedPos)
                            }
                            saveToCache()
                        }
                    } catch (e: Exception) {
                        e.printStackTrace()
                    } finally {
                        sheetBinding.commentBtnSend.isEnabled = true
                    }
                }
            }
        }

        loadComments()
        bottomSheet.show()
    }

    private fun showPostDetailDialog(item: InstaFeedItem) {
        val dialog = com.google.android.material.bottomsheet.BottomSheetDialog(this)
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

        val currentUserObj = DataStoreHelper.accounts.firstOrNull { it.keyIndex == DataStoreHelper.selectedKeyIndex }
        val currentUsername = currentUserObj?.name ?: ""
        if (item.username == currentUsername) {
            binding.postBtnFollow.visibility = View.GONE
        } else {
            binding.postBtnFollow.visibility = View.VISIBLE
            binding.postBtnFollow.text = if (item.isFollowingByMe) "Following" else "Follow"
        }

        val likeColor = ContextCompat.getColor(this, if (item.isLiked) R.color.colorPrimary else R.color.iconColor)
        binding.postBtnLike.imageTintList = android.content.res.ColorStateList.valueOf(likeColor)
        binding.postBtnLike.setOnClickListener {
            toggleLike(item, postsList.indexOf(item))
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

        binding.postBtnFollow.setOnClickListener {
            toggleFollowPostUser(item, postsList.indexOf(item))
            dialog.dismiss()
        }

        binding.postMediaContainer.setOnClickListener {
            dialog.dismiss()
            playMedia(item)
        }

        if (item.username == currentUsername) {
            binding.postBtnMore.visibility = View.VISIBLE
            binding.postBtnMore.setOnClickListener { view ->
                val popup = androidx.appcompat.widget.PopupMenu(this, view)
                popup.menu.add("Delete")
                popup.setOnMenuItemClickListener { menuItem ->
                    if (menuItem.title == "Delete") {
                        deletePost(item.id, dialog)
                    }
                    true
                }
                popup.show()
            }
        } else {
            binding.postBtnMore.visibility = View.GONE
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
                    Toast.makeText(this@UserProfileActivity, "Post deleted successfully", Toast.LENGTH_SHORT).show()
                    dialogToDismiss.dismiss()
                    loadUserPosts()
                } else {
                    val serverMsg = try { JSONObject(responseText).optString("error") } catch(ex: Exception) { null }
                    val finalMsg = if (!serverMsg.isNullOrBlank()) serverMsg else "Failed to delete post"
                    Toast.makeText(this@UserProfileActivity, finalMsg, Toast.LENGTH_SHORT).show()
                }
            } catch (e: Exception) {
                e.printStackTrace()
                Toast.makeText(this@UserProfileActivity, "Error deleting post", Toast.LENGTH_SHORT).show()
            }
        }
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
                val (isSuccessful, responseText) = withContext(Dispatchers.IO) {
                    val resp = app.get(
                        url = "${PremiumManager.WORKER_BASE_URL}$path",
                        headers = mapOf("Authorization" to "Bearer $token")
                    )
                    resp.isSuccessful to if (resp.isSuccessful) resp.text else null
                }

                if (isSuccessful && responseText != null) {
                    val jsonRes = JSONObject(responseText)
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
                val (isSuccessful, responseText) = withContext(Dispatchers.IO) {
                    val resp = app.post(
                        url = "${PremiumManager.WORKER_BASE_URL}/user/follow-toggle",
                        headers = mapOf("Authorization" to "Bearer $token"),
                        json = mapOf("targetUsername" to user.username)
                    )
                    resp.isSuccessful to if (resp.isSuccessful) resp.text else null
                }

                if (isSuccessful && responseText != null) {
                    val jsonRes = JSONObject(responseText)
                    val following = jsonRes.optBoolean("following", false)
                    user.isFollowingByMe = following

                    if (user.username == targetUsername) {
                        isFollowingByMe = following
                        updateProfileButtonsState()
                    }
                    loadUserProfile()
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    private fun showShareDialog(item: InstaFeedItem) {
        val bottomSheet = BottomSheetDialog(this)
        val density = resources.displayMetrics.density
        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding((16 * density).toInt(), (16 * density).toInt(), (16 * density).toInt(), (16 * density).toInt())
            layoutParams = ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            )
        }

        val titleView = TextView(this).apply {
            text = "Share Post"
            textSize = 18f
            typeface = Typeface.DEFAULT_BOLD
            val tv = android.util.TypedValue()
            theme.resolveAttribute(R.attr.textColor, tv, true)
            setTextColor(tv.data)
            setPadding(0, 0, 0, (12 * density).toInt())
        }
        layout.addView(titleView)

        val customInput = EditText(this).apply {
            hint = "Enter username to share directly..."
            setSingleLine()
            val tv = android.util.TypedValue()
            theme.resolveAttribute(R.attr.textColor, tv, true)
            setTextColor(tv.data)
            theme.resolveAttribute(R.attr.grayTextColor, tv, true)
            setHintTextColor(tv.data)
            setPadding((12 * density).toInt(), (8 * density).toInt(), (12 * density).toInt(), (8 * density).toInt())
        }
        val inputContainer = FrameLayout(this).apply {
            setPadding(0, 0, 0, (12 * density).toInt())
        }
        inputContainer.addView(customInput)
        layout.addView(inputContainer)

        val sendCustomBtn = Button(this).apply {
            text = "Send to Username"
            background = ContextCompat.getDrawable(this@UserProfileActivity, R.drawable.bg_premium_badge)
            setTextColor(Color.WHITE)
        }
        sendCustomBtn.setOnClickListener {
            val targetUser = customInput.text.toString().trim()
            if (targetUser.isNotEmpty()) {
                sendDirectMessage(targetUser, item)
                bottomSheet.dismiss()
            } else {
                Toast.makeText(this@UserProfileActivity, "Please enter a username", Toast.LENGTH_SHORT).show()
            }
        }
        layout.addView(sendCustomBtn)

        val activeChatsLabel = TextView(this).apply {
            text = "Active Chats"
            textSize = 14f
            typeface = Typeface.DEFAULT_BOLD
            val tv = android.util.TypedValue()
            theme.resolveAttribute(R.attr.grayTextColor, tv, true)
            setTextColor(tv.data)
            setPadding(0, (16 * density).toInt(), 0, (8 * density).toInt())
        }
        layout.addView(activeChatsLabel)

        val scrollView = ScrollView(this).apply {
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                (250 * density).toInt()
            )
        }
        val conversationsContainer = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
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

                            val itemView = LinearLayout(this@UserProfileActivity).apply {
                                orientation = LinearLayout.HORIZONTAL
                                setPadding(0, (8 * density).toInt(), 0, (8 * density).toInt())
                                gravity = android.view.Gravity.CENTER_VERTICAL
                                isClickable = true
                                isFocusable = true
                                setBackgroundResource(android.R.drawable.list_selector_background)
                            }

                            val avatar = ShapeableImageView(this@UserProfileActivity).apply {
                                layoutParams = LinearLayout.LayoutParams(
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

                            val nameLayout = LinearLayout(this@UserProfileActivity).apply {
                                orientation = LinearLayout.VERTICAL
                            }
                            val nameText = TextView(this@UserProfileActivity).apply {
                                text = if (displayName.isNotEmpty()) displayName else username
                                typeface = Typeface.DEFAULT_BOLD
                                val tv = android.util.TypedValue()
                                theme.resolveAttribute(R.attr.textColor, tv, true)
                                setTextColor(tv.data)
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
                        val noChatsText = TextView(this@UserProfileActivity).apply {
                            text = "No active conversations yet"
                            gravity = android.view.Gravity.CENTER
                            val tv = android.util.TypedValue()
                            theme.resolveAttribute(R.attr.grayTextColor, tv, true)
                            setTextColor(tv.data)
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
                        json = mapOf(
                            "receiverUsername" to recipient,
                            "encryptedText" to shareMsg,
                            "iv" to "plain",
                            "keyVersion" to 1
                        ),
                        headers = mapOf("Authorization" to "Bearer $token")
                    )
                    resp.isSuccessful
                }

                if (isSuccessful) {
                    Toast.makeText(this@UserProfileActivity, "Post shared successfully to @$recipient", Toast.LENGTH_SHORT).show()
                } else {
                    Toast.makeText(this@UserProfileActivity, "Failed to share post", Toast.LENGTH_SHORT).show()
                }
            } catch (e: Exception) {
                e.printStackTrace()
                Toast.makeText(this@UserProfileActivity, "Error sharing post", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun showPostDeleteConfirmDialog(item: InstaFeedItem, position: Int) {
        androidx.appcompat.app.AlertDialog.Builder(this, R.style.AlertDialogCustom)
            .setTitle("Delete Post")
            .setMessage("Are you sure you want to delete this post?")
            .setPositiveButton("Delete") { dialog, _ ->
                dialog.dismiss()
                deletePost(item, position)
            }
            .setNegativeButton("Cancel") { dialog, _ ->
                dialog.dismiss()
            }
            .show()
    }

    private fun deletePost(item: InstaFeedItem, position: Int) {
        lifecycleScope.launch {
            try {
                val token = FirebaseManager.getJwtToken() ?: return@launch
                val response = withContext(Dispatchers.IO) {
                    app.post(
                        url = "${PremiumManager.WORKER_BASE_URL}/post/delete",
                        headers = mapOf("Authorization" to "Bearer $token"),
                        json = mapOf("postId" to item.id)
                    )
                }

                if (response.isSuccessful) {
                    Toast.makeText(this@UserProfileActivity, "Post deleted successfully", Toast.LENGTH_SHORT).show()
                    postsList.removeAt(position)
                    gridAdapter.notifyItemRemoved(position)
                    saveToCache()
                } else {
                    Toast.makeText(this@UserProfileActivity, "Failed to delete post", Toast.LENGTH_SHORT).show()
                }
            } catch (e: Exception) {
                e.printStackTrace()
                Toast.makeText(this@UserProfileActivity, "Failed to delete post", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun showCommentDeleteConfirmDialog(parentPost: InstaFeedItem, comment: InstaCommentItem, position: Int, adapter: CommentsAdapter) {
        androidx.appcompat.app.AlertDialog.Builder(this, R.style.AlertDialogCustom)
            .setTitle("Delete Comment")
            .setMessage("Are you sure you want to delete this comment?")
            .setPositiveButton("Delete") { dialog, _ ->
                dialog.dismiss()
                deleteComment(parentPost, comment, position, adapter)
            }
            .setNegativeButton("Cancel") { dialog, _ ->
                dialog.dismiss()
            }
            .show()
    }

    private fun deleteComment(parentPost: InstaFeedItem, comment: InstaCommentItem, position: Int, adapter: CommentsAdapter) {
        lifecycleScope.launch {
            try {
                val token = FirebaseManager.getJwtToken() ?: return@launch
                val response = withContext(Dispatchers.IO) {
                    app.post(
                        url = "${PremiumManager.WORKER_BASE_URL}/comment/delete",
                        headers = mapOf("Authorization" to "Bearer $token"),
                        json = mapOf("commentId" to comment.commentId)
                    )
                }

                if (response.isSuccessful) {
                    Toast.makeText(this@UserProfileActivity, "Comment deleted successfully", Toast.LENGTH_SHORT).show()
                    adapter.list.removeAt(position)
                    adapter.notifyItemRemoved(position)
                    
                    parentPost.comments = maxOf(0, parentPost.comments - 1)
                    val feedPos = postsList.indexOf(parentPost)
                    if (feedPos != -1) {
                        gridAdapter.notifyItemChanged(feedPos)
                    }
                    saveToCache()
                } else {
                    Toast.makeText(this@UserProfileActivity, "Failed to delete comment", Toast.LENGTH_SHORT).show()
                }
            } catch (e: Exception) {
                e.printStackTrace()
                Toast.makeText(this@UserProfileActivity, "Failed to delete comment", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun loadFromCache() {
        val cache = FeedCacheManager.getProfileCache(this, targetUsername) ?: return
        
        binding.userProfileName.text = if (cache.displayName.isNotEmpty()) cache.displayName else targetUsername
        binding.userProfileUsername.text = "@$targetUsername"
        
        if (cache.bio.isNotEmpty()) {
            binding.userProfileBio.text = cache.bio
            binding.userProfileBio.visibility = View.VISIBLE
        } else {
            binding.userProfileBio.visibility = View.GONE
        }
        
        binding.userProfileFollowersCount.text = cache.followersCount.toString()
        binding.userProfileFollowingCount.text = cache.followingCount.toString()
        
        cachedProfilePicUrl = cache.profilePicUrl
        if (cache.profilePicUrl.isNotEmpty()) {
            binding.userProfilePic.loadImage(cache.profilePicUrl)
        } else {
            binding.userProfilePic.setImageResource(R.drawable.ic_outline_account_circle_24)
        }
        
        isFollowingByMe = cache.isFollowingByMe
        updateProfileButtonsState()
        
        postsList.clear()
        postsList.addAll(cache.posts)
        gridAdapter.notifyDataSetChanged()
        binding.userProfileEmptyPosts.visibility = if (postsList.isEmpty()) View.VISIBLE else View.GONE
    }

    private fun saveToCache() {
        val dispName = binding.userProfileName.text.toString().removePrefix("@")
        val bioText = if (binding.userProfileBio.visibility == View.VISIBLE) binding.userProfileBio.text.toString() else ""
        val followers = binding.userProfileFollowersCount.text.toString().toIntOrNull() ?: 0
        val following = binding.userProfileFollowingCount.text.toString().toIntOrNull() ?: 0
        
        FeedCacheManager.saveProfileCache(
            context = this,
            username = targetUsername,
            displayName = dispName,
            profilePicUrl = cachedProfilePicUrl,
            bio = bioText,
            followersCount = followers,
            followingCount = following,
            isFollowingByMe = isFollowingByMe,
            posts = postsList
        )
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
            incrementView(item.id, item.itemType)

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

            val myCachedUsername = PremiumManager.getUsername()
            holder.itemView.setOnLongClickListener {
                if (item.username.equals(currentUsername, ignoreCase = true) || 
                    item.username.equals(myCachedUsername, ignoreCase = true) || 
                    item.username.equals(targetUsername, ignoreCase = true)) {
                    showPostDeleteConfirmDialog(item, position)
                    true
                } else {
                    false
                }
            }

            binding.postBtnLike.setOnClickListener {
                onLikeClick(item, position)
            }

            binding.postBtnComment.setOnClickListener {
                onCommentClick(item)
            }

            binding.postBtnFollow.setOnClickListener {
                onFollowClick(item, position)
            }

            binding.postBtnShare.setOnClickListener {
                showShareDialog(item)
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
        val parentPost: InstaFeedItem,
        val list: MutableList<InstaCommentItem>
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

            val currentAccountObj = DataStoreHelper.accounts.firstOrNull { it.keyIndex == DataStoreHelper.selectedKeyIndex }
            val currentUsername = currentAccountObj?.name ?: ""
            val myCachedUsername = PremiumManager.getUsername()

            val isCommentAuthor = item.username.equals(currentUsername, ignoreCase = true) || 
                                  item.username.equals(myCachedUsername, ignoreCase = true) ||
                                  item.username.equals(targetUsername, ignoreCase = true)

            val isPostAuthor = parentPost.username.equals(currentUsername, ignoreCase = true) || 
                               parentPost.username.equals(myCachedUsername, ignoreCase = true) ||
                               parentPost.username.equals(targetUsername, ignoreCase = true)

            holder.itemView.setOnLongClickListener {
                if (isCommentAuthor || isPostAuthor) {
                    showCommentDeleteConfirmDialog(parentPost, item, position, this)
                    true
                } else {
                    false
                }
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

    private fun incrementView(itemId: String, type: String) {
        if (itemId.isEmpty()) return
        lifecycleScope.launch {
            try {
                val token = FirebaseManager.getJwtToken() ?: return@launch
                withContext(Dispatchers.IO) {
                    app.post(
                        url = "${PremiumManager.WORKER_BASE_URL}/view/increment",
                        json = mapOf(
                            "itemId" to itemId,
                            "type" to type
                        ),
                        headers = mapOf("Authorization" to "Bearer $token")
                    )
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    private fun showProfileZoomDialog() {
        val dialog = android.app.Dialog(this, android.R.style.Theme_Translucent_NoTitleBar_Fullscreen)
        dialog.setContentView(R.layout.dialog_profile_zoom)
        
        val zoomImage = dialog.findViewById<ImageView>(R.id.zoom_image)
        val zoomRoot = dialog.findViewById<View>(R.id.zoom_root)
        val zoomContainer = dialog.findViewById<View>(R.id.zoom_container)
        val zoomEditBtn = dialog.findViewById<View>(R.id.zoom_edit_btn)
        
        val currentUserObj = DataStoreHelper.accounts.firstOrNull { it.keyIndex == DataStoreHelper.selectedKeyIndex }
        val currentUsername = currentUserObj?.name ?: ""
        if (targetUsername.equals(currentUsername, ignoreCase = true) || 
            targetUsername.equals(PremiumManager.getUsername(), ignoreCase = true)) {
            zoomEditBtn.visibility = View.VISIBLE
        } else {
            zoomEditBtn.visibility = View.GONE
        }
        
        if (cachedProfilePicUrl.isNotEmpty()) {
            zoomImage.loadImage(cachedProfilePicUrl)
        } else {
            zoomImage.setImageResource(R.drawable.ic_outline_account_circle_24)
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
                    val intent = Intent(this, ProfileEditActivity::class.java)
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
            .setInterpolator(android.view.animation.OvershootInterpolator())
            .start()
    }
}
