package com.seoulentertainment.app.ui.insta

import android.content.Intent
import android.content.res.ColorStateList
import android.graphics.Color
import android.net.Uri
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.seoulentertainment.app.R
import com.seoulentertainment.app.app
import com.seoulentertainment.app.databinding.ActivityStoryViewerBinding
import com.seoulentertainment.app.databinding.DialogCommentsBottomSheetBinding
import com.seoulentertainment.app.databinding.ItemInstaCommentBinding
import com.seoulentertainment.app.utils.DataStoreHelper
import com.seoulentertainment.app.utils.ImageLoader.loadImage
import com.seoulentertainment.app.utils.UIHelper.hideSystemUI
import com.seoulentertainment.app.utils.premium.FirebaseManager
import com.seoulentertainment.app.utils.premium.PremiumManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.TimeZone

import com.seoulentertainment.app.CommonActivity.loadThemes

class StoryViewerActivity : AppCompatActivity() {

    private lateinit var binding: ActivityStoryViewerBinding
    private val handler = Handler(Looper.getMainLooper())
    private var progress = 0
    private val totalDurationMs = 5000L // 5 seconds for images
    private val intervalMs = 50L // Update progress every 50ms
    private val progressIncrement = (intervalMs * 100 / totalDurationMs).toInt()

    private var storyId = ""
    private var storyUrl = ""
    private var storyType = ""
    private var storyUsername = ""
    private var isVideo = false
    private var isLiked = false
    private var likesCount = 0
    private var commentsCount = 0
    private var viewsCount = 0

    private val timerRunnable = object : Runnable {
        override fun run() {
            progress += progressIncrement
            if (progress >= 100) {
                binding.storyViewerProgress.progress = 100
                finish()
            } else {
                binding.storyViewerProgress.progress = progress
                handler.postDelayed(this, intervalMs)
            }
        }
    }

    private val videoProgressRunnable = object : Runnable {
        override fun run() {
            if (binding.storyViewerVideo.isPlaying) {
                val pos = binding.storyViewerVideo.currentPosition
                val dur = binding.storyViewerVideo.duration
                if (dur > 0) {
                    val p = (pos * 100 / dur)
                    binding.storyViewerProgress.progress = p
                }
                handler.postDelayed(this, 50)
            } else {
                handler.postDelayed(this, 50)
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        loadThemes(this)
        super.onCreate(savedInstanceState)
        binding = ActivityStoryViewerBinding.inflate(layoutInflater)
        setContentView(binding.root)
        hideSystemUI()

        val username = intent.getStringExtra("username") ?: ""
        storyUsername = username
        val displayName = intent.getStringExtra("displayName") ?: ""
        val profilePicUrl = intent.getStringExtra("profilePicUrl") ?: ""
        storyId = intent.getStringExtra("storyId") ?: ""
        storyUrl = intent.getStringExtra("storyUrl") ?: ""
        val storyCaption = intent.getStringExtra("storyCaption") ?: ""
        storyType = intent.getStringExtra("storyType") ?: ""
        likesCount = intent.getIntExtra("likesCount", 0)
        commentsCount = intent.getIntExtra("commentsCount", 0)
        viewsCount = intent.getIntExtra("viewsCount", 0)
        val myUsername = intent.getStringExtra("myUsername") ?: ""
        isLiked = intent.getBooleanExtra("isLiked", false)

        isVideo = storyType == "video" || 
                storyUrl.contains(".mp4", ignoreCase = true) || 
                storyUrl.contains(".mkv", ignoreCase = true) || 
                storyUrl.contains(".webm", ignoreCase = true) || 
                storyUrl.contains(".ts", ignoreCase = true) || 
                storyUrl.contains(".mov", ignoreCase = true) || 
                storyUrl.contains(".avi", ignoreCase = true) || 
                storyUrl.contains("goodstream.one", ignoreCase = true) || 
                storyUrl.contains("vidaraa.cc", ignoreCase = true) ||
                storyUrl.contains("/video/", ignoreCase = true)

        // Setup Username, Avatar, and Close button
        binding.storyViewerUsername.text = if (displayName.isNotEmpty()) displayName else username
        if (profilePicUrl.isNotEmpty()) {
            binding.storyViewerAvatar.loadImage(profilePicUrl)
        }
        
        binding.storyViewerBtnClose.setOnClickListener {
            finish()
        }

        // Caption setup
        if (storyCaption.isNotEmpty()) {
            binding.storyViewerCaption.text = storyCaption
            binding.storyViewerCaption.visibility = View.VISIBLE
        } else {
            binding.storyViewerCaption.visibility = View.GONE
        }

        // Delete button setup (Visible if story owner)
        val isStoryOwner = username.equals(myUsername, ignoreCase = true) ||
                           username.equals(PremiumManager.getUsername(), ignoreCase = true)
        if (isStoryOwner && storyId.isNotEmpty()) {
            binding.storyViewerBtnDelete.visibility = View.VISIBLE
            binding.storyViewerBtnDelete.setOnClickListener {
                showStoryDeleteConfirmDialog()
            }
        } else {
            binding.storyViewerBtnDelete.visibility = View.GONE
        }

        // Likes & Comments setup
        updateLikeUI()
        binding.storyViewerTxtComments.text = commentsCount.toString()
        binding.storyViewerTxtViews.text = viewsCount.toString()
        incrementStoryView()

        binding.storyViewerBtnLike.setOnClickListener {
            toggleStoryLike()
        }

        binding.storyViewerBtnComment.setOnClickListener {
            showCommentsDialog()
        }

        // Media Loading setup
        if (isVideo && storyUrl.isNotEmpty()) {
            binding.storyViewerImage.visibility = View.GONE
            binding.storyViewerVideo.visibility = View.VISIBLE

            binding.storyViewerVideo.setVideoPath(storyUrl)
            binding.storyViewerVideo.setOnPreparedListener { mp ->
                binding.storyViewerLoading.visibility = View.GONE
                mp.isLooping = false
                binding.storyViewerVideo.start()
                handler.post(videoProgressRunnable)
            }
            binding.storyViewerVideo.setOnCompletionListener {
                finish()
            }
            binding.storyViewerVideo.setOnErrorListener { _, _, _ ->
                binding.storyViewerLoading.visibility = View.GONE
                Toast.makeText(this, "Failed to load video story", Toast.LENGTH_SHORT).show()
                finish()
                true
            }
        } else {
            binding.storyViewerImage.visibility = View.VISIBLE
            binding.storyViewerVideo.visibility = View.GONE

            if (storyUrl.isNotEmpty()) {
                binding.storyViewerImage.loadImage(storyUrl, builder = {
                    listener(
                        onSuccess = { _, _ ->
                            binding.storyViewerLoading.visibility = View.GONE
                            handler.post(timerRunnable)
                        },
                        onError = { _, _ ->
                            binding.storyViewerLoading.visibility = View.GONE
                            Toast.makeText(this@StoryViewerActivity, "Failed to load story", Toast.LENGTH_SHORT).show()
                            finish()
                        }
                    )
                })
            } else {
                binding.storyViewerLoading.visibility = View.GONE
                handler.post(timerRunnable)
            }
        }
    }

    private fun updateLikeUI() {
        binding.storyViewerTxtLikes.text = likesCount.toString()
        if (isLiked) {
            binding.storyViewerIcLike.setImageResource(R.drawable.ic_baseline_favorite_24)
            binding.storyViewerIcLike.imageTintList = ColorStateList.valueOf(Color.parseColor("#FF5252"))
        } else {
            binding.storyViewerIcLike.setImageResource(R.drawable.ic_baseline_favorite_border_24)
            binding.storyViewerIcLike.imageTintList = ColorStateList.valueOf(Color.WHITE)
        }
    }

    private fun toggleStoryLike() {
        lifecycleScope.launch {
            try {
                val token = FirebaseManager.getJwtToken() ?: return@launch
                val (isSuccessful, responseText) = withContext(Dispatchers.IO) {
                    val resp = app.post(
                        url = "${PremiumManager.WORKER_BASE_URL}/like/toggle",
                        headers = mapOf("Authorization" to "Bearer $token"),
                        json = mapOf("itemId" to storyId, "itemType" to "story")
                    )
                    resp.isSuccessful to if (resp.isSuccessful) resp.text else null
                }

                if (isSuccessful && responseText != null) {
                    val jsonRes = JSONObject(responseText)
                    isLiked = jsonRes.optBoolean("liked", false)
                    if (isLiked) {
                        likesCount += 1
                    } else {
                        likesCount = maxOf(0, likesCount - 1)
                    }
                    updateLikeUI()
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    private fun showStoryDeleteConfirmDialog() {
        // Pause playback
        if (isVideo) {
            binding.storyViewerVideo.pause()
        } else {
            handler.removeCallbacks(timerRunnable)
        }

        AlertDialog.Builder(this, com.seoulentertainment.app.R.style.AlertDialogCustom)
            .setTitle("Delete Story")
            .setMessage("Are you sure you want to delete this story?")
            .setPositiveButton("Delete") { _, _ ->
                deleteStory()
            }
            .setNegativeButton("Cancel") { dialog, _ ->
                dialog.dismiss()
                // Resume playback
                if (isVideo) {
                    binding.storyViewerVideo.start()
                } else {
                    handler.postDelayed(timerRunnable, intervalMs)
                }
            }
            .setOnCancelListener {
                // Resume playback
                if (isVideo) {
                    binding.storyViewerVideo.start()
                } else {
                    handler.postDelayed(timerRunnable, intervalMs)
                }
            }
            .show()
    }

    private fun deleteStory() {
        lifecycleScope.launch {
            try {
                val token = FirebaseManager.getJwtToken() ?: return@launch
                val response = withContext(Dispatchers.IO) {
                    app.post(
                        url = "${PremiumManager.WORKER_BASE_URL}/story/delete",
                        headers = mapOf("Authorization" to "Bearer $token"),
                        json = mapOf("storyId" to storyId)
                    )
                }

                if (response.isSuccessful) {
                    Toast.makeText(this@StoryViewerActivity, "Story deleted successfully", Toast.LENGTH_SHORT).show()
                    finish()
                } else {
                    Toast.makeText(this@StoryViewerActivity, "Failed to delete story", Toast.LENGTH_SHORT).show()
                    // Resume playback
                    if (isVideo) {
                        binding.storyViewerVideo.start()
                    } else {
                        handler.postDelayed(timerRunnable, intervalMs)
                    }
                }
            } catch (e: Exception) {
                e.printStackTrace()
                // Resume playback
                if (isVideo) {
                    binding.storyViewerVideo.start()
                } else {
                    handler.postDelayed(timerRunnable, intervalMs)
                }
            }
        }
    }

    private fun showCommentsDialog() {
        // Pause playback
        if (isVideo) {
            binding.storyViewerVideo.pause()
        } else {
            handler.removeCallbacks(timerRunnable)
        }

        val bottomSheet = BottomSheetDialog(this)
        val sheetBinding = DialogCommentsBottomSheetBinding.inflate(layoutInflater)
        bottomSheet.setContentView(sheetBinding.root)
        bottomSheet.window?.setSoftInputMode(android.view.WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE)

        val commentsList = mutableListOf<InstaCommentItem>()
        val adapter = StoryCommentsAdapter(commentsList)

        sheetBinding.commentsRecycler.layoutManager = LinearLayoutManager(this)
        sheetBinding.commentsRecycler.adapter = adapter

        fun loadComments() {
            lifecycleScope.launch {
                try {
                    val token = FirebaseManager.getJwtToken() ?: return@launch
                    val (isSuccessful, responseText) = withContext(Dispatchers.IO) {
                        val resp = app.get(
                            url = "${PremiumManager.WORKER_BASE_URL}/comment/get?itemId=$storyId",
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
                                    "itemId" to storyId,
                                    "itemType" to "story",
                                    "commentText" to text
                                )
                            )
                        }

                        if (response.isSuccessful) {
                            sheetBinding.commentInput.text?.clear()
                            loadComments()

                            commentsCount += 1
                            binding.storyViewerTxtComments.text = commentsCount.toString()
                        }
                    } catch (e: Exception) {
                        e.printStackTrace()
                    } finally {
                        sheetBinding.commentBtnSend.isEnabled = true
                    }
                }
            }
        }

        bottomSheet.setOnDismissListener {
            // Resume playback
            if (isVideo) {
                binding.storyViewerVideo.start()
            } else {
                handler.postDelayed(timerRunnable, intervalMs)
            }
        }

        loadComments()
        bottomSheet.show()
    }

    private fun showCommentDeleteConfirmDialog(comment: InstaCommentItem, position: Int, adapter: StoryCommentsAdapter) {
        AlertDialog.Builder(this, com.seoulentertainment.app.R.style.AlertDialogCustom)
            .setTitle("Delete Comment")
            .setMessage("Are you sure you want to delete this comment?")
            .setPositiveButton("Delete") { _, _ ->
                deleteComment(comment, position, adapter)
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun deleteComment(comment: InstaCommentItem, position: Int, adapter: StoryCommentsAdapter) {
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
                    Toast.makeText(this@StoryViewerActivity, "Comment deleted successfully", Toast.LENGTH_SHORT).show()
                    adapter.list.removeAt(position)
                    adapter.notifyItemRemoved(position)

                    commentsCount = maxOf(0, commentsCount - 1)
                    binding.storyViewerTxtComments.text = commentsCount.toString()
                } else {
                    Toast.makeText(this@StoryViewerActivity, "Failed to delete comment", Toast.LENGTH_SHORT).show()
                }
            } catch (e: Exception) {
                e.printStackTrace()
                Toast.makeText(this@StoryViewerActivity, "Failed to delete comment", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun formatRelativeTime(dateString: String): String {
        try {
            val format = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", Locale.US).apply {
                timeZone = TimeZone.getTimeZone("UTC")
            }
            val date = format.parse(dateString) ?: return "Just now"
            val diff = System.currentTimeMillis() - date.time
            val seconds = diff / 1000
            val minutes = seconds / 60
            val hours = minutes / 60
            val days = hours / 24

            return when {
                seconds < 60 -> "Just now"
                minutes < 60 -> "${minutes}m"
                hours < 24 -> "${hours}h"
                else -> "${days}d"
            }
        } catch (e: Exception) {
            return "Just now"
        }
    }

    data class InstaCommentItem(
        val commentId: String,
        val commentText: String,
        val createdAt: String,
        val username: String,
        val displayName: String,
        val profilePicUrl: String
    )

    private inner class StoryCommentsAdapter(
        val list: MutableList<InstaCommentItem>
    ) : RecyclerView.Adapter<StoryCommentsAdapter.ViewHolder>() {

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
                                  item.username.equals(myCachedUsername, ignoreCase = true)

            val isStoryAuthor = storyUsername.equals(currentUsername, ignoreCase = true) || 
                                storyUsername.equals(myCachedUsername, ignoreCase = true)

            holder.itemView.setOnLongClickListener {
                if (isCommentAuthor || isStoryAuthor) {
                    showCommentDeleteConfirmDialog(item, position, this)
                    true
                } else {
                    false
                }
            }
        }

        override fun getItemCount(): Int = list.size
    }

    private fun incrementStoryView() {
        if (storyId.isEmpty()) return
        lifecycleScope.launch {
            try {
                val token = FirebaseManager.getJwtToken() ?: return@launch
                val (isSuccessful, respText) = withContext(Dispatchers.IO) {
                    val resp = app.post(
                        url = "${PremiumManager.WORKER_BASE_URL}/view/increment",
                        json = mapOf(
                            "itemId" to storyId,
                            "type" to "story"
                        ),
                        headers = mapOf("Authorization" to "Bearer $token")
                    )
                    resp.isSuccessful to if (resp.isSuccessful) resp.text else null
                }
                if (isSuccessful && respText != null) {
                    val jsonObj = JSONObject(respText)
                    if (!jsonObj.has("message")) {
                        viewsCount += 1
                        binding.storyViewerTxtViews.text = viewsCount.toString()
                    }
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    override fun onDestroy() {
        handler.removeCallbacksAndMessages(null)
        binding.storyViewerVideo.stopPlayback()
        super.onDestroy()
    }
}
