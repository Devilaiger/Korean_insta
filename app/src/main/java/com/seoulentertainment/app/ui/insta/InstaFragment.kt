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
            val statusBarHeight = context?.getStatusBarHeight() ?: 0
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

        binding.instaSwipeRefresh.setOnRefreshListener {
            loadStories()
            loadFeed()
        }

        loadMyProfile()
        loadStories()
        loadFeed()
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
    }

    private fun handleStoryClick(group: StoryGroup) {
        if (group.stories.isEmpty()) {
            val intent = Intent(requireContext(), InstaUploadActivity::class.java)
            startActivity(intent)
        } else {
            val firstStory = group.stories.first()
            val intent = Intent(requireContext(), StoryViewerActivity::class.java).apply {
                putExtra("username", group.username)
                putExtra("displayName", group.displayName)
                putExtra("profilePicUrl", group.profilePicUrl)
                putExtra("storyUrl", firstStory.storyUrl)
                putExtra("storyType", firstStory.storyType)
            }
            startActivity(intent)
        }
    }

    private fun loadMyProfile() {
        lifecycleScope.launch {
            try {
                val token = FirebaseManager.getJwtToken() ?: return@launch
                val response = withContext(Dispatchers.IO) {
                    app.get(
                        url = "${PremiumManager.WORKER_BASE_URL}/user/dashboard",
                        headers = mapOf("Authorization" to "Bearer $token")
                    )
                }

                if (response.isSuccessful) {
                    val userObj = JSONObject(response.text)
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
                val response = withContext(Dispatchers.IO) {
                    app.get(
                        url = "${PremiumManager.WORKER_BASE_URL}/story/active",
                        headers = mapOf("Authorization" to "Bearer $token")
                    )
                }

                if (response.isSuccessful) {
                    val jsonResponse = JSONObject(response.text)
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
                                    isPremium = obj.optBoolean("isPremium", false)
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
                                    isPremium = it.isPremium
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

                val response = withContext(Dispatchers.IO) {
                    app.get(
                        url = "${PremiumManager.WORKER_BASE_URL}/feed",
                        headers = mapOf("Authorization" to "Bearer $token")
                    )
                }

                if (response.isSuccessful) {
                    val jsonResponse = JSONObject(response.text)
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

                    // Progressive cache merge
                    val cached = FeedCacheManager.getCachedFeed(ctx).toMutableList()
                    for (newItem in newItems) {
                        val idx = cached.indexOfFirst { it.id == newItem.id }
                        if (idx != -1) {
                            cached[idx] = newItem
                        } else {
                            cached.add(0, newItem)
                        }
                    }
                    val finalCached = cached.take(150)
                    FeedCacheManager.saveFeed(ctx, finalCached)

                    // Display merged feed
                    feedItems.clear()
                    feedItems.addAll(finalCached)

                    binding?.instaFeedRecycler?.adapter = feedAdapter
                    feedAdapter.notifyDataSetChanged()
                    updateEmptyViewVisibility()
                } else {
                    val serverMsg = try { JSONObject(response.text).optString("error") } catch(ex: Exception) { null }
                    val finalMsg = if (!serverMsg.isNullOrBlank()) serverMsg else "Unable to load feed right now."
                    Toast.makeText(context, finalMsg, Toast.LENGTH_LONG).show()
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
                    Toast.makeText(context, errorMsg, Toast.LENGTH_LONG).show()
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
                val response = withContext(Dispatchers.IO) {
                    app.post(
                        url = "${PremiumManager.WORKER_BASE_URL}/like/toggle",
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
                        item.likes = maxOf(0, item.likes - 1)
                    }
                    feedAdapter.notifyItemChanged(position)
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
                    
                    // Update all posts from this user
                    feedItems.forEachIndexed { idx, post ->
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

    private fun toggleFollowUser(user: InstaUserItem, position: Int) {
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
                    // Update feed if that user appears in feed items
                    val feedIdx = feedItems.indexOfFirst { it.username == user.username }
                    if (feedIdx >= 0) {
                        feedItems[feedIdx].isFollowingByMe = following
                        feedAdapter.notifyItemChanged(feedIdx)
                    }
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
        }
    }

    private fun showCommentsDialog(item: InstaFeedItem) {
        val bottomSheet = BottomSheetDialog(requireContext())
        val sheetBinding = DialogCommentsBottomSheetBinding.inflate(layoutInflater)
        bottomSheet.setContentView(sheetBinding.root)

        val commentsList = mutableListOf<InstaCommentItem>()
        val adapter = CommentsAdapter(commentsList)

        sheetBinding.commentsRecycler.layoutManager = LinearLayoutManager(context)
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
                        
                        // Update comments count on post item
                        item.comments += 1
                        val feedPos = feedItems.indexOf(item)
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

            binding.postBtnLike.setOnClickListener {
                onLikeClick(item, position)
            }

            binding.postBtnComment.setOnClickListener {
                onCommentClick(item)
            }

            binding.postBtnFollow.setOnClickListener {
                onFollowClick(item, position)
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
        val isPremium: Boolean
    )

    data class RawStoryItem(
        val storyId: String,
        val username: String,
        val displayName: String,
        val profilePicUrl: String,
        val storyUrl: String,
        val storyCaption: String,
        val storyType: String,
        val isPremium: Boolean
    )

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

            binding.commentDisplayName.text = if (item.displayName.isNotEmpty()) item.displayName else item.username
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
}
