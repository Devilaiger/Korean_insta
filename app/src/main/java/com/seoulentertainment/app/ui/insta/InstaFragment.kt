package com.seoulentertainment.app.ui.insta

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.seoulentertainment.app.R
import com.seoulentertainment.app.app
import com.seoulentertainment.app.MainActivity
import com.seoulentertainment.app.databinding.*
import com.seoulentertainment.app.ui.BaseFragment
import com.seoulentertainment.app.ui.player.DownloadedPlayerActivity
import com.seoulentertainment.app.utils.DataStoreHelper
import com.seoulentertainment.app.utils.ImageLoader.loadImage
import com.seoulentertainment.app.utils.premium.FirebaseManager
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
import android.widget.LinearLayout
import android.widget.EditText
import android.widget.Button
import android.widget.FrameLayout
import android.widget.ScrollView
import android.widget.TextView
import android.graphics.Color
import android.graphics.Typeface
import com.google.android.material.imageview.ShapeableImageView

class InstaFragment : BaseFragment<FragmentInstaBinding>(
    BaseFragment.BindingCreator.Inflate(FragmentInstaBinding::inflate)
) {

    private var feedItems = mutableListOf<InstaFeedItem>()
    private lateinit var feedAdapter: FeedAdapter

    private var storiesList = mutableListOf<StoryGroup>()
    private lateinit var storiesAdapter: StoriesAdapter

    private var myUsername = ""
    private var myDisplayName = ""
    private var myProfilePicUrl = ""

    private val uploadLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            loadFeed()
            loadStories()
        }
    }

    override fun fixLayout(view: View) {
        val topBar = view.findViewById<View>(R.id.insta_top_bar)
        if (topBar != null) {
            val statusBarHeight = view.context.getStatusBarHeight()
            topBar.setPadding(
                topBar.paddingLeft,
                statusBarHeight,
                topBar.paddingRight,
                topBar.paddingBottom
            )
        }
    }

    override fun onBindingCreated(binding: FragmentInstaBinding) {
        setupRecyclerViews()

        binding.instaBtnUpload.setOnClickListener {
            val intent = Intent(requireContext(), InstaUploadActivity::class.java)
            uploadLauncher.launch(intent)
        }

        binding.instaBtnSearchPage.setOnClickListener {
            val intent = Intent(requireContext(), InstaSearchActivity::class.java)
            startActivity(intent)
        }

        binding.instaBtnChat.setOnClickListener {
            val intent = Intent(requireContext(), ChatInboxActivity::class.java)
            startActivity(intent)
        }

        binding.instaSwipeRefresh.setOnRefreshListener {
            loadStories()
            loadFeed()
        }
    }

    override fun onResume() {
        super.onResume()
        loadMyProfile()
        loadStories()
        loadFeed()
        scrollToPendingFocus()
    }

    private fun scrollToPendingFocus() {
        val focusId = com.seoulentertainment.app.utils.premium.FeedCacheManager.pendingFocusPostId ?: return
        val pos = feedItems.indexOfFirst { it.id == focusId }
        if (pos != -1) {
            binding?.instaFeedRecycler?.post {
                (binding?.instaFeedRecycler?.layoutManager as? LinearLayoutManager)?.scrollToPositionWithOffset(pos, 0)
            }
            binding?.instaFeedRecycler?.postDelayed({
                if (com.seoulentertainment.app.utils.premium.FeedCacheManager.pendingFocusPostId == focusId) {
                    com.seoulentertainment.app.utils.premium.FeedCacheManager.pendingFocusPostId = null
                }
            }, 1000)
        }
    }

    private fun setupRecyclerViews() {
        val context = requireContext()
        feedAdapter = FeedAdapter(feedItems,
            onLikeClick = { item, pos -> toggleLike(item, pos) },
            onCommentClick = { item -> showCommentsDialog(item) },
            onFollowClick = { item, pos -> toggleFollow(item, pos) },
            onMediaClick = { item -> playMedia(item) }
        )

        storiesAdapter = StoriesAdapter { group ->
            handleStoryClick(group)
        }

        binding?.instaFeedRecycler?.layoutManager = LinearLayoutManager(context)
        binding?.instaFeedRecycler?.adapter = feedAdapter

        binding?.instaStoriesRecycler?.layoutManager = LinearLayoutManager(context, LinearLayoutManager.HORIZONTAL, false)
        binding?.instaStoriesRecycler?.adapter = storiesAdapter
        updateStoriesAdapter()
    }

    private fun handleStoryClick(group: StoryGroup) {
        if (group.stories.isEmpty()) {
            val intent = Intent(requireContext(), InstaUploadActivity::class.java).apply {
                putExtra("target_type", "story")
            }
            startActivity(intent)
        } else {
            val firstStory = group.stories.first()
            val intent = Intent(requireContext(), StoryViewerActivity::class.java).apply {
                putExtra("username", group.username)
                putExtra("displayName", group.displayName)
                putExtra("profilePicUrl", group.profilePicUrl)
                putExtra("storyId", firstStory.storyId)
                putExtra("storyUrl", firstStory.storyUrl)
                putExtra("storyCaption", firstStory.storyCaption)
                putExtra("storyType", firstStory.storyType)
                putExtra("likesCount", firstStory.storyLikes)
                putExtra("commentsCount", firstStory.storyComments)
                putExtra("viewsCount", firstStory.storyViews)
                putExtra("myUsername", myUsername)
                putExtra("isLiked", firstStory.isLiked)
            }
            startActivity(intent)
        }
    }

    private fun loadMyProfile() {
        // Use cached data immediately so the avatar shows without waiting for network
        val cachedUrl = com.seoulentertainment.app.utils.premium.PremiumManager.getProfilePicUrl()
        val cachedUsername = com.seoulentertainment.app.utils.premium.PremiumManager.getUsername()
        val cachedDisplayName = com.seoulentertainment.app.utils.premium.PremiumManager.getDisplayName()
        if (cachedUrl.isNotEmpty() && myProfilePicUrl.isEmpty()) {
            myProfilePicUrl = cachedUrl
        }
        if (cachedUsername.isNotEmpty() && myUsername.isEmpty()) {
            myUsername = cachedUsername
        }
        if (cachedDisplayName.isNotEmpty() && myDisplayName.isEmpty()) {
            myDisplayName = cachedDisplayName
        }
        // Refresh the adapter with cached data right away
        updateStoriesAdapter()

        lifecycleScope.launch {
            try {
                val token = FirebaseManager.getJwtToken() ?: return@launch
                val (isSuccessful, responseText) = withContext(Dispatchers.IO) {
                    val resp = app.get(
                        url = "${PremiumManager.WORKER_BASE_URL}/user/dashboard",
                        headers = mapOf("Authorization" to "Bearer $token")
                    )
                    resp.isSuccessful to if (resp.isSuccessful) resp.text else null
                }

                if (isSuccessful && responseText != null) {
                    val userObj = JSONObject(responseText)
                    myUsername = userObj.optString("username", "")
                    myDisplayName = userObj.optString("displayName", "")
                    myProfilePicUrl = userObj.optString("profilePicUrl", "")


                    updateStoriesAdapter()
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    private fun loadStories() {
        updateStoriesAdapter()
        lifecycleScope.launch {
            try {
                val token = FirebaseManager.getJwtToken() ?: return@launch
                val (isSuccessful, responseText) = withContext(Dispatchers.IO) {
                    val resp = app.get(
                        url = "${PremiumManager.WORKER_BASE_URL}/story/active",
                        headers = mapOf("Authorization" to "Bearer $token")
                    )
                    resp.isSuccessful to if (resp.isSuccessful) resp.text else null
                }

                if (isSuccessful && responseText != null) {
                    val jsonResponse = JSONObject(responseText)
                    val storiesArray = jsonResponse.optJSONArray("stories")
                    val rawStories = mutableListOf<RawStoryItem>()

                    if (storiesArray != null) {
                        for (i in 0 until storiesArray.length()) {
                            val obj = storiesArray.getJSONObject(i)
                            rawStories.add(
                                RawStoryItem(
                                    storyId = obj.getString("storyId"),
                                    username = obj.getString("username"),
                                    displayName = obj.optString("displayName", ""),
                                    profilePicUrl = obj.optString("profilePicUrl", ""),
                                    storyUrl = obj.optString("storyUrl", ""),
                                    storyCaption = obj.optString("storyCaption", ""),
                                    storyType = obj.optString("storyType", "image"),
                                    isPremium = obj.optBoolean("isPremium", false),
                                    storyLikes = obj.optInt("storyLikes", 0),
                                    storyComments = obj.optInt("storyComments", 0),
                                    storyViews = obj.optInt("storyViews", 0),
                                    isLiked = obj.optBoolean("liked", false)
                                )
                            )
                        }
                    }

                    val grouped = rawStories.groupBy { it.username }
                    val newStoryGroups = grouped.map { (username, items) ->
                        val firstItem = items.first()
                        StoryGroup(
                            username = username,
                            displayName = firstItem.displayName,
                            profilePicUrl = firstItem.profilePicUrl,
                            stories = items.map {
                                StoryItem(
                                    storyId = it.storyId,
                                    storyUrl = it.storyUrl,
                                    storyCaption = it.storyCaption,
                                    storyType = it.storyType,
                                    isPremium = it.isPremium,
                                    storyLikes = it.storyLikes,
                                    storyComments = it.storyComments,
                                    storyViews = it.storyViews,
                                    isLiked = it.isLiked
                                )
                            }
                        )
                    }.toMutableList()

                    storiesList.clear()
                    storiesList.addAll(newStoryGroups)
                    updateStoriesAdapter()
                }
            } catch (e: Exception) {
                e.printStackTrace()
            } finally {
                updateStoriesAdapter()
            }
        }
    }

    private fun updateStoriesAdapter() {
        val myStoriesGroup = storiesList.find { it.username == myUsername }
        val displayedStories = mutableListOf<StoryGroup>()

        displayedStories.add(
            StoryGroup(
                username = myUsername.ifEmpty { "You" },
                displayName = "Your Story",
                profilePicUrl = myProfilePicUrl,
                stories = myStoriesGroup?.stories ?: emptyList()
            )
        )

        displayedStories.addAll(storiesList.filter { it.username != myUsername })

        storiesAdapter.setData(displayedStories)
    }

    private fun loadFeed() {
        val ctx = context ?: return
        
        // 1. Instantly load cache
        if (feedItems.isEmpty()) {
            val cached = FeedCacheManager.getCachedFeed(ctx)
            if (cached.isNotEmpty()) {
                feedItems.clear()
                feedItems.addAll(cached)
                feedAdapter.notifyDataSetChanged()
                updateEmptyViewVisibility()
                scrollToPendingFocus()
            }
        }

        lifecycleScope.launch {
            try {
                // Flush cache if expired
                if (FeedCacheManager.isCacheExpired(ctx)) {
                    FeedCacheManager.clearCache(ctx)
                }

                val token = FirebaseManager.getJwtToken()
                if (token == null) {
                    binding?.instaEmptyView?.visibility = View.VISIBLE
                    return@launch
                }

                val (isSuccessful, responseText) = withContext(Dispatchers.IO) {
                    val resp = app.get(
                        url = "${PremiumManager.WORKER_BASE_URL}/feed",
                        headers = mapOf("Authorization" to "Bearer $token")
                    )
                    resp.isSuccessful to if (resp.isSuccessful) resp.text else null
                }

                if (isSuccessful && responseText != null) {
                    val jsonResponse = JSONObject(responseText)
                    val feedArray = jsonResponse.optJSONArray("feed")
                    val newItems = mutableListOf<InstaFeedItem>()

                    if (feedArray != null) {
                        for (i in 0 until feedArray.length()) {
                            val obj = feedArray.getJSONObject(i)
                            newItems.add(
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

                    // Overwrite cache with fresh global feed to prune deleted posts
                    FeedCacheManager.saveFeed(ctx, newItems)
                    val finalCached = newItems

                    // Display merged feed
                    feedItems.clear()
                    feedItems.addAll(finalCached)

                    feedAdapter.notifyDataSetChanged()
                    updateEmptyViewVisibility()
                    scrollToPendingFocus()
                } else {
                    val serverMsg = try { JSONObject(responseText ?: "{}").optString("error") } catch(ex: Exception) { null }
                    val finalMsg = if (!serverMsg.isNullOrBlank()) serverMsg else "Unable to load feed right now."
                    context?.let { safeContext ->
                        Toast.makeText(safeContext, finalMsg, Toast.LENGTH_LONG).show()
                    }
                }
            } catch (e: Exception) {
                e.printStackTrace()
                val cached = FeedCacheManager.getCachedFeed(ctx)
                if (cached.isNotEmpty()) {
                    feedItems.clear()
                    feedItems.addAll(cached)
                    feedAdapter.notifyDataSetChanged()
                    updateEmptyViewVisibility()
                } else {
                    val errorMsg = when (e) {
                        is java.net.ConnectException,
                        is java.net.UnknownHostException,
                        is java.net.SocketTimeoutException -> "Network error. Please check your internet connection and try again."
                        else -> "Unable to load feed right now. Please try again later."
                    }
                    context?.let { safeContext ->
                        Toast.makeText(safeContext, errorMsg, Toast.LENGTH_LONG).show()
                    }
                }
            } finally {
                binding?.instaSwipeRefresh?.isRefreshing = false
            }
        }
    }

    private fun updateEmptyViewVisibility() {
        binding?.instaEmptyView?.visibility = if (feedItems.isEmpty()) View.VISIBLE else View.GONE
    }

    private fun toggleLike(item: InstaFeedItem, position: Int) {
        lifecycleScope.launch {
            try {
                val token = FirebaseManager.getJwtToken() ?: return@launch
                val (isSuccessful, responseText) = withContext(Dispatchers.IO) {
                    val resp = app.post(
                        url = "${PremiumManager.WORKER_BASE_URL}/like/toggle",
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
                        item.likes = maxOf(0, item.likes - 1)
                    }
                    feedAdapter.notifyItemChanged(position)
                    context?.let { FeedCacheManager.saveFeed(it, feedItems) }
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    private fun toggleFollow(item: InstaFeedItem, position: Int) {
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
                    
                    // Update all posts from this user
                    feedItems.forEachIndexed { idx, post ->
                        if (post.username == item.username) {
                            post.isFollowingByMe = following
                            feedAdapter.notifyItemChanged(idx)
                        }
                    }
                    context?.let { FeedCacheManager.saveFeed(it, feedItems) }
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    private fun toggleFollowUser(user: InstaUserItem, position: Int) {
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
                    // Update feed if that user appears in feed items
                    val feedIdx = feedItems.indexOfFirst { it.username == user.username }
                    if (feedIdx >= 0) {
                        feedItems[feedIdx].isFollowingByMe = following
                        feedAdapter.notifyItemChanged(feedIdx)
                    }
                    context?.let { FeedCacheManager.saveFeed(it, feedItems) }
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    private fun playMedia(item: InstaFeedItem) {
        if (item.postType == "video") {
            try {
                val finalUrl = if (item.url.contains("?")) {
                    "${item.url}&aspect_ratio=${item.itemType}"
                } else {
                    "${item.url}?aspect_ratio=${item.itemType}"
                }
                val intent = Intent(context, DownloadedPlayerActivity::class.java).apply {
                    action = Intent.ACTION_VIEW
                    data = Uri.parse(finalUrl)
                }
                context?.startActivity(intent)
            } catch (e: Exception) {
                Toast.makeText(context, "Could not open video player", Toast.LENGTH_SHORT).show()
            }
        } else {
            if (item.link.isNotEmpty() && item.link.startsWith("seshare:")) {
                try {
                    val intent = Intent(context, MainActivity::class.java).apply {
                        data = Uri.parse(item.link)
                        flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
                    }
                    context?.startActivity(intent)
                } catch (e: Exception) {
                    e.printStackTrace()
                }
            }
        }
    }

    private fun showCommentsDialog(parentPost: InstaFeedItem) {
        val bottomSheet = BottomSheetDialog(requireContext())
        val sheetBinding = DialogCommentsBottomSheetBinding.inflate(layoutInflater)
        bottomSheet.setContentView(sheetBinding.root)
        bottomSheet.window?.setSoftInputMode(android.view.WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE)

        val commentsList = mutableListOf<InstaCommentItem>()
        val adapter = CommentsAdapter(parentPost, commentsList)

        sheetBinding.commentsRecycler.layoutManager = LinearLayoutManager(context)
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
                            
                            // Update comments count on post item
                            parentPost.comments += 1
                            val feedPos = feedItems.indexOf(parentPost)
                            if (feedPos != -1) {
                                feedAdapter.notifyItemChanged(feedPos)
                                context?.let { FeedCacheManager.saveFeed(it, feedItems) }
                            }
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

    data class InstaUserItem(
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

    // ─── RECYCLERVIEW ADAPTERS ──────────────────────────────────────────────────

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

            // Profile picture
            if (item.profilePicUrl.isNotEmpty()) {
                binding.postProfilePic.loadImage(item.profilePicUrl)
            } else {
                binding.postProfilePic.setImageResource(R.drawable.ic_outline_account_circle_24)
            }

            // Post Media
            if (item.url.isNotEmpty()) {
                binding.postMediaImage.loadImage(item.url)
            } else {
                binding.postMediaImage.setImageResource(R.drawable.default_cover)
            }

            // Play overlay & premium badge
            binding.postPlayOverlay.visibility = if (item.postType == "video") View.VISIBLE else View.GONE
            binding.postPremiumBadge.visibility = if (item.isPremium) View.VISIBLE else View.GONE

            // Follow button visibility and text
            val currentAccountObj = DataStoreHelper.accounts.firstOrNull { it.keyIndex == DataStoreHelper.selectedKeyIndex }
            val currentUsername = currentAccountObj?.name ?: ""
            val myCachedUsername = PremiumManager.getUsername()
            if (item.username.equals(currentUsername, ignoreCase = true) || 
                item.username.equals(myCachedUsername, ignoreCase = true) || 
                item.username.equals(myUsername, ignoreCase = true)) {
                binding.postBtnFollow.visibility = View.GONE
            } else {
                binding.postBtnFollow.visibility = View.VISIBLE
                binding.postBtnFollow.text = if (item.isFollowingByMe) "Following" else "Follow"
            }

            // Like status
            val likeColor = ContextCompat.getColor(binding.root.context, if (item.isLiked) R.color.colorPrimary else R.color.iconColor)
            binding.postBtnLike.setImageResource(if (item.isLiked) R.drawable.ic_baseline_favorite_24 else R.drawable.ic_baseline_favorite_border_24)
            binding.postBtnLike.imageTintList = android.content.res.ColorStateList.valueOf(likeColor)

            // Setup options menu (postBtnMore)
            if (item.username.equals(currentUsername, ignoreCase = true) || 
                item.username.equals(myCachedUsername, ignoreCase = true) || 
                item.username.equals(myUsername, ignoreCase = true)) {
                binding.postBtnMore.visibility = View.VISIBLE
                binding.postBtnMore.setOnClickListener { view ->
                    val popup = androidx.appcompat.widget.PopupMenu(binding.root.context, view)
                    popup.menu.add("Delete")
                    popup.setOnMenuItemClickListener { menuItem ->
                        if (menuItem.title == "Delete") {
                            showPostDeleteConfirmDialog(item, position)
                        }
                        true
                    }
                    popup.show()
                }
            } else {
                binding.postBtnMore.visibility = View.GONE
            }

            // Click listeners
            val openProfileClick = View.OnClickListener {
                val intent = Intent(binding.root.context, UserProfileActivity::class.java).apply {
                    putExtra("username", item.username)
                }
                binding.root.context.startActivity(intent)
            }
            binding.postDisplayName.setOnClickListener(openProfileClick)
            binding.postUsername.setOnClickListener(openProfileClick)
            binding.postProfilePic.setOnClickListener(openProfileClick)

            holder.itemView.setOnLongClickListener {
                if (item.username.equals(currentUsername, ignoreCase = true) || 
                    item.username.equals(myCachedUsername, ignoreCase = true) || 
                    item.username.equals(myUsername, ignoreCase = true)) {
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

            // Double tap to like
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

    private inner class StoriesAdapter(
        private var list: List<StoryGroup> = emptyList(),
        private val onStoryClick: (StoryGroup) -> Unit
    ) : RecyclerView.Adapter<StoriesAdapter.ViewHolder>() {

        inner class ViewHolder(val binding: ItemInstaStoryBinding) : RecyclerView.ViewHolder(binding.root)

        fun setData(newList: List<StoryGroup>) {
            list = newList
            notifyDataSetChanged()
        }

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
            val binding = ItemInstaStoryBinding.inflate(LayoutInflater.from(parent.context), parent, false)
            return ViewHolder(binding)
        }

        override fun onBindViewHolder(holder: ViewHolder, position: Int) {
            val item = list[position]
            val binding = holder.binding

            binding.storyUsername.text = item.displayName

            if (item.profilePicUrl.isNotEmpty()) {
                binding.storyAvatar.loadImage(item.profilePicUrl)
            } else {
                binding.storyAvatar.setImageResource(R.drawable.ic_outline_account_circle_24)
            }

            if (item.stories.isNotEmpty()) {
                binding.storyRingCard.setCardBackgroundColor(ContextCompat.getColor(holder.itemView.context, R.color.colorPrimary))
            } else {
                val typedValue = android.util.TypedValue()
                val context = holder.itemView.context
                context.theme.resolveAttribute(R.attr.primaryBlackBackground, typedValue, true)
                binding.storyRingCard.setCardBackgroundColor(typedValue.data)
            }

            binding.root.setOnClickListener {
                onStoryClick(item)
            }
        }

        override fun getItemCount(): Int = list.size
    }

    data class StoryGroup(
        val username: String,
        val displayName: String,
        val profilePicUrl: String,
        val stories: List<StoryItem>
    )

    data class StoryItem(
        val storyId: String,
        val storyUrl: String,
        val storyCaption: String,
        val storyType: String,
        val isPremium: Boolean,
        val storyLikes: Int,
        val storyComments: Int,
        val storyViews: Int,
        val isLiked: Boolean
    )

    data class RawStoryItem(
        val storyId: String,
        val username: String,
        val displayName: String,
        val profilePicUrl: String,
        val storyUrl: String,
        val storyCaption: String,
        val storyType: String,
        val isPremium: Boolean,
        val storyLikes: Int,
        val storyComments: Int,
        val storyViews: Int,
        val isLiked: Boolean
    )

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

            binding.commentDisplayName.text = if (item.displayName.isNotEmpty()) item.displayName else item.username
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
                                  item.username.equals(myUsername, ignoreCase = true)

            val isPostAuthor = parentPost.username.equals(currentUsername, ignoreCase = true) || 
                               parentPost.username.equals(myCachedUsername, ignoreCase = true) ||
                               parentPost.username.equals(myUsername, ignoreCase = true)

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

    private fun showShareDialog(item: InstaFeedItem) {
        val bottomSheet = BottomSheetDialog(requireContext())
        val density = resources.displayMetrics.density
        val layout = LinearLayout(requireContext()).apply {
            orientation = LinearLayout.VERTICAL
            setPadding((16 * density).toInt(), (16 * density).toInt(), (16 * density).toInt(), (16 * density).toInt())
            layoutParams = ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            )
        }

        val titleView = TextView(requireContext()).apply {
            text = "Share Post"
            textSize = 18f
            typeface = Typeface.DEFAULT_BOLD
            val tv = android.util.TypedValue()
            requireContext().theme.resolveAttribute(R.attr.textColor, tv, true)
            setTextColor(tv.data)
            setPadding(0, 0, 0, (12 * density).toInt())
        }
        layout.addView(titleView)

        val customInput = EditText(requireContext()).apply {
            hint = "Enter username to share directly..."
            setSingleLine()
            val tv = android.util.TypedValue()
            requireContext().theme.resolveAttribute(R.attr.textColor, tv, true)
            setTextColor(tv.data)
            requireContext().theme.resolveAttribute(R.attr.grayTextColor, tv, true)
            setHintTextColor(tv.data)
            setPadding((12 * density).toInt(), (8 * density).toInt(), (12 * density).toInt(), (8 * density).toInt())
        }
        val inputContainer = FrameLayout(requireContext()).apply {
            setPadding(0, 0, 0, (12 * density).toInt())
        }
        inputContainer.addView(customInput)
        layout.addView(inputContainer)

        val sendCustomBtn = Button(requireContext()).apply {
            text = "Send to Username"
            background = ContextCompat.getDrawable(requireContext(), R.drawable.bg_premium_badge)
            setTextColor(Color.WHITE)
        }
        sendCustomBtn.setOnClickListener {
            val targetUser = customInput.text.toString().trim()
            if (targetUser.isNotEmpty()) {
                sendDirectMessage(targetUser, item)
                bottomSheet.dismiss()
            } else {
                Toast.makeText(context, "Please enter a username", Toast.LENGTH_SHORT).show()
            }
        }
        layout.addView(sendCustomBtn)

        val activeChatsLabel = TextView(requireContext()).apply {
            text = "Active Chats"
            textSize = 14f
            typeface = Typeface.DEFAULT_BOLD
            val tv = android.util.TypedValue()
            requireContext().theme.resolveAttribute(R.attr.grayTextColor, tv, true)
            setTextColor(tv.data)
            setPadding(0, (16 * density).toInt(), 0, (8 * density).toInt())
        }
        layout.addView(activeChatsLabel)

        val scrollView = ScrollView(requireContext()).apply {
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                (250 * density).toInt()
            )
        }
        val conversationsContainer = LinearLayout(requireContext()).apply {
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

                            val itemView = LinearLayout(requireContext()).apply {
                                orientation = LinearLayout.HORIZONTAL
                                setPadding(0, (8 * density).toInt(), 0, (8 * density).toInt())
                                gravity = android.view.Gravity.CENTER_VERTICAL
                                isClickable = true
                                isFocusable = true
                                setBackgroundResource(android.R.drawable.list_selector_background)
                            }

                            val avatar = ShapeableImageView(requireContext()).apply {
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

                            val nameLayout = LinearLayout(requireContext()).apply {
                                orientation = LinearLayout.VERTICAL
                            }
                            val nameText = TextView(requireContext()).apply {
                                text = if (displayName.isNotEmpty()) displayName else username
                                typeface = Typeface.DEFAULT_BOLD
                                val tv = android.util.TypedValue()
                                requireContext().theme.resolveAttribute(R.attr.textColor, tv, true)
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
                        val noChatsText = TextView(requireContext()).apply {
                            text = "No active conversations yet"
                            gravity = android.view.Gravity.CENTER
                            val tv = android.util.TypedValue()
                            requireContext().theme.resolveAttribute(R.attr.grayTextColor, tv, true)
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
                    Toast.makeText(context, "Post shared successfully to @$recipient", Toast.LENGTH_SHORT).show()
                } else {
                    Toast.makeText(context, "Failed to share post", Toast.LENGTH_SHORT).show()
                }
            } catch (e: Exception) {
                e.printStackTrace()
                Toast.makeText(context, "Error sharing post", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun showPostDeleteConfirmDialog(item: InstaFeedItem, position: Int) {
        androidx.appcompat.app.AlertDialog.Builder(requireContext(), R.style.AlertDialogCustom)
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
                    Toast.makeText(context, "Post deleted successfully", Toast.LENGTH_SHORT).show()
                    feedItems.removeAt(position)
                    feedAdapter.notifyItemRemoved(position)
                    context?.let { FeedCacheManager.saveFeed(it, feedItems) }
                } else {
                    Toast.makeText(context, "Failed to delete post", Toast.LENGTH_SHORT).show()
                }
            } catch (e: Exception) {
                e.printStackTrace()
                Toast.makeText(context, "Failed to delete post", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun showCommentDeleteConfirmDialog(parentPost: InstaFeedItem, comment: InstaCommentItem, position: Int, adapter: CommentsAdapter) {
        androidx.appcompat.app.AlertDialog.Builder(requireContext(), R.style.AlertDialogCustom)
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
                    Toast.makeText(context, "Comment deleted successfully", Toast.LENGTH_SHORT).show()
                    adapter.list.removeAt(position)
                    adapter.notifyItemRemoved(position)
                    
                    parentPost.comments = maxOf(0, parentPost.comments - 1)
                    val feedPos = feedItems.indexOf(parentPost)
                    if (feedPos != -1) {
                        feedAdapter.notifyItemChanged(feedPos)
                        context?.let { FeedCacheManager.saveFeed(it, feedItems) }
                    }
                } else {
                    Toast.makeText(context, "Failed to delete comment", Toast.LENGTH_SHORT).show()
                }
            } catch (e: Exception) {
                e.printStackTrace()
                Toast.makeText(context, "Failed to delete comment", Toast.LENGTH_SHORT).show()
            }
        }
    }

    // Relative Time Formatter helper
    private fun formatRelativeTime(dateStr: String): String {
        if (dateStr.isEmpty()) return "just now"
        try {
            val format = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.US).apply {
                timeZone = TimeZone.getTimeZone("UTC")
            }
            val date = format.parse(dateStr) ?: return "just now"
            val diff = System.currentTimeMillis() - date.time
            val seconds = diff / 1000
            val minutes = seconds / 60
            val hours = minutes / 60
            val days = hours / 24

            return when {
                days > 0 -> "${days}d"
                hours > 0 -> "${hours}h"
                minutes > 0 -> "${minutes}m"
                else -> "now"
            }
        } catch (e: Exception) {
            return "just now"
        }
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
}
