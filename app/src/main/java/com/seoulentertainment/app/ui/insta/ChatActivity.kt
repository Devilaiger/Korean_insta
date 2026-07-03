package com.seoulentertainment.app.ui.insta

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.seoulentertainment.app.R
import com.seoulentertainment.app.app
import com.seoulentertainment.app.MainActivity
import com.seoulentertainment.app.databinding.ActivityChatBinding
import com.seoulentertainment.app.databinding.ItemChatMessageBinding
import com.seoulentertainment.app.utils.ImageLoader.loadImage
import com.seoulentertainment.app.utils.UIHelper.getStatusBarHeight
import com.seoulentertainment.app.utils.SingleSelectionHelper.showBottomDialog
import com.seoulentertainment.app.utils.premium.FirebaseManager
import com.seoulentertainment.app.utils.premium.PremiumManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONObject

import com.seoulentertainment.app.CommonActivity.loadThemes

class ChatActivity : AppCompatActivity() {

    private lateinit var binding: ActivityChatBinding
    private lateinit var contactUsername: String
    private lateinit var contactDisplayName: String
    private lateinit var contactProfilePicUrl: String

    private val messagesList = mutableListOf<MessageItem>()
    private lateinit var chatAdapter: ChatAdapter

    private var isBlockedByMe = false
    private var hasBlockedMe = false

    private val handler = Handler(Looper.getMainLooper())
    private val pollRunnable = object : Runnable {
        override fun run() {
            loadMessages(showLoading = false)
            handler.postDelayed(this, 3000) // Poll every 3 seconds
        }
    }

    private var myUsername = ""

    private var activeReplyMessageId: String? = null
    private var activeReplyText: String? = null
    private var activeReplyUsername: String? = null
    private var highlightedMessageId: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        loadThemes(this)
        super.onCreate(savedInstanceState)
        binding = ActivityChatBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Apply status bar top padding to prevent notch overlap
        val statusBarHeight = getStatusBarHeight()
        binding.chatHeader.setPadding(
            binding.chatHeader.paddingLeft,
            statusBarHeight,
            binding.chatHeader.paddingRight,
            binding.chatHeader.paddingBottom
        )

        contactUsername = intent.getStringExtra("contactUsername") ?: ""
        contactDisplayName = intent.getStringExtra("contactDisplayName") ?: ""
        contactProfilePicUrl = intent.getStringExtra("contactProfilePicUrl") ?: ""

        myUsername = PremiumManager.getUsername() ?: ""

        setupUI()
        loadContactInfo()
        loadMessages(showLoading = true)
    }

    private fun setupUI() {
        binding.chatUsername.text = if (contactDisplayName.isNotEmpty()) contactDisplayName else contactUsername
        if (contactProfilePicUrl.isNotEmpty()) {
            binding.chatAvatar.loadImage(contactProfilePicUrl)
        } else {
            binding.chatAvatar.setImageResource(R.drawable.ic_outline_account_circle_24)
        }

        binding.chatBtnBack.setOnClickListener {
            finish()
        }

        val openProfileClick = View.OnClickListener {
            if (contactUsername.isNotEmpty()) {
                val intent = Intent(this, UserProfileActivity::class.java).apply {
                    putExtra("username", contactUsername)
                }
                startActivity(intent)
            }
        }
        binding.chatUsername.setOnClickListener(openProfileClick)
        binding.chatAvatar.setOnClickListener(openProfileClick)

        binding.chatReplyPreviewClose.setOnClickListener {
            cancelActiveReply()
        }

        chatAdapter = ChatAdapter(messagesList, myUsername, contactProfilePicUrl)
        binding.chatMessagesRecycler.layoutManager = LinearLayoutManager(this).apply {
            stackFromEnd = true
        }
        binding.chatMessagesRecycler.adapter = chatAdapter

        binding.chatBtnSend.setOnClickListener {
            sendMessage()
        }

        binding.chatBtnMore.setOnClickListener { view ->
            val popup = androidx.appcompat.widget.PopupMenu(this, view)
            popup.menu.add(if (isBlockedByMe) "Unblock" else "Block")
            popup.setOnMenuItemClickListener { menuItem ->
                if (menuItem.title == "Block" || menuItem.title == "Unblock") {
                    toggleBlockUser(contactUsername)
                }
                true
            }
            popup.show()
        }
    }

    override fun onResume() {
        super.onResume()
        handler.post(pollRunnable)
    }

    override fun onPause() {
        super.onPause()
        handler.removeCallbacks(pollRunnable)
    }

    private fun cancelActiveReply() {
        activeReplyMessageId = null
        activeReplyText = null
        activeReplyUsername = null
        binding.chatReplyPreviewBar.visibility = View.GONE
    }

    private fun jumpToMessage(replyToId: String) {
        val pos = messagesList.indexOfFirst { it.messageId == replyToId }
        if (pos != -1) {
            binding.chatMessagesRecycler.scrollToPosition(pos)
            highlightedMessageId = replyToId
            chatAdapter.notifyDataSetChanged()

            val targetId = replyToId
            val resetRunnable = Runnable {
                if (highlightedMessageId == targetId) {
                    highlightedMessageId = null
                    chatAdapter.notifyDataSetChanged()
                }
            }
            handler.postDelayed(resetRunnable, 1500)
        } else {
            Toast.makeText(this, "Original message not found", Toast.LENGTH_SHORT).show()
        }
    }

    private fun setActiveReply(item: MessageItem) {
        activeReplyMessageId = item.messageId
        activeReplyText = if (item.encryptedText.startsWith("[SharedPost]")) "Shared post" else item.encryptedText
        activeReplyUsername = item.senderUsername

        binding.chatReplyPreviewTitle.text = "Replying to @${item.senderUsername}"
        binding.chatReplyPreviewSubtitle.text = activeReplyText
        binding.chatReplyPreviewBar.visibility = View.VISIBLE

        binding.chatInputText.requestFocus()
    }

    private fun loadMessages(showLoading: Boolean) {
        lifecycleScope.launch {
            try {
                val token = FirebaseManager.getJwtToken() ?: return@launch
                val (isSuccessful, responseText) = withContext(Dispatchers.IO) {
                    val resp = app.get(
                        url = "${PremiumManager.WORKER_BASE_URL}/message/get?contactUsername=$contactUsername",
                        headers = mapOf("Authorization" to "Bearer $token")
                    )
                    resp.isSuccessful to if (resp.isSuccessful) resp.text else null
                }

                if (isSuccessful && responseText != null) {
                    val jsonObj = JSONObject(responseText)
                    val array = jsonObj.optJSONArray("messages")
                    val newMessages = mutableListOf<MessageItem>()
                    if (array != null) {
                        for (i in 0 until array.length()) {
                            val obj = array.getJSONObject(i)
                            newMessages.add(
                                MessageItem(
                                    messageId = obj.getString("messageId"),
                                    senderUsername = obj.getString("senderUsername"),
                                    receiverUsername = obj.getString("receiverUsername"),
                                    encryptedText = obj.getString("encryptedText"),
                                    iv = obj.getString("iv"),
                                    createdAt = obj.getString("createdAt"),
                                    replyToMessageId = obj.optString("replyToMessageId").takeIf { it.isNotEmpty() && it != "null" },
                                    replyToText = obj.optString("replyToText").takeIf { it.isNotEmpty() && it != "null" },
                                    replyToUsername = obj.optString("replyToUsername").takeIf { it.isNotEmpty() && it != "null" }
                                )
                            )
                        }
                    }

                    if (newMessages != messagesList) {
                        messagesList.clear()
                        messagesList.addAll(newMessages)
                        chatAdapter.notifyDataSetChanged()
                        if (messagesList.isNotEmpty()) {
                            binding.chatMessagesRecycler.smoothScrollToPosition(messagesList.size - 1)
                        }
                    }

                    if (isBlockedByMe || hasBlockedMe) {
                        binding.chatInputText.isEnabled = false
                        binding.chatInputText.hint = "Messaging unavailable"
                        binding.chatBtnSend.isEnabled = false
                    } else {
                        val mySentCount = messagesList.count { it.senderUsername == myUsername }
                        val contactSentCount = messagesList.count { it.senderUsername == contactUsername }
                        val isOfficialSender = myUsername.equals("korean_insta_officials", ignoreCase = true) || myUsername.equals("korean_insta_official", ignoreCase = true)
                        if (mySentCount > 0 && contactSentCount == 0 && !isOfficialSender) {
                            binding.chatInputText.isEnabled = false
                            binding.chatInputText.hint = "Waiting for response..."
                            binding.chatBtnSend.isEnabled = false
                        } else {
                            binding.chatInputText.isEnabled = true
                            binding.chatInputText.hint = "Type a message..."
                            binding.chatBtnSend.isEnabled = true
                        }
                    }
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    private fun sendMessage() {
        val text = binding.chatInputText.text.toString().trim()
        if (text.isEmpty()) return

        val sendReplyId = activeReplyMessageId
        val sendReplyText = activeReplyText
        val sendReplyUser = activeReplyUsername

        binding.chatInputText.setText("")
        cancelActiveReply()

        lifecycleScope.launch {
            try {
                val token = FirebaseManager.getJwtToken() ?: return@launch
                val jsonPayload = mutableMapOf<String, Any>(
                    "receiverUsername" to contactUsername,
                    "encryptedText" to text,
                    "iv" to "plain",
                    "keyVersion" to 1
                )
                if (sendReplyId != null) jsonPayload["replyToMessageId"] = sendReplyId
                if (sendReplyText != null) jsonPayload["replyToText"] = sendReplyText
                if (sendReplyUser != null) jsonPayload["replyToUsername"] = sendReplyUser

                val (isSuccessful, responseText) = withContext(Dispatchers.IO) {
                    val resp = app.post(
                        url = "${PremiumManager.WORKER_BASE_URL}/message/send",
                        json = jsonPayload,
                        headers = mapOf("Authorization" to "Bearer $token")
                    )
                    resp.isSuccessful to resp.text
                }

                if (isSuccessful) {
                    loadMessages(showLoading = false)
                } else {
                    val errorObj = JSONObject(responseText ?: "{}")
                    val errorMsg = errorObj.optString("error", "Failed to send message")
                    Toast.makeText(this@ChatActivity, errorMsg, Toast.LENGTH_SHORT).show()
                }
            } catch (e: Exception) {
                e.printStackTrace()
                Toast.makeText(this@ChatActivity, "Failed to send message", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun editMessage(messageId: String, currentText: String) {
        val dialogView = layoutInflater.inflate(R.layout.dialog_edit_message, null)
        val dialog = androidx.appcompat.app.AlertDialog.Builder(this, R.style.AlertDialogSquare)
            .setView(dialogView)
            .create()

        val editText = dialogView.findViewById<android.widget.EditText>(R.id.dialog_edit_text)
        val btnCancel = dialogView.findViewById<com.google.android.material.button.MaterialButton>(R.id.dialog_btn_cancel)
        val btnSave = dialogView.findViewById<com.google.android.material.button.MaterialButton>(R.id.dialog_btn_save)

        editText.setText(currentText)
        editText.requestFocus()

        btnCancel.setOnClickListener {
            dialog.dismiss()
        }

        btnSave.setOnClickListener {
            val newText = editText.text.toString().trim()
            if (newText.isNotEmpty() && newText != currentText) {
                lifecycleScope.launch {
                    try {
                        val token = FirebaseManager.getJwtToken() ?: return@launch
                        val isSuccessful = withContext(Dispatchers.IO) {
                            val resp = app.post(
                                url = "${PremiumManager.WORKER_BASE_URL}/message/edit",
                                json = mapOf(
                                    "messageId" to messageId,
                                    "newText" to newText
                                ),
                                headers = mapOf("Authorization" to "Bearer $token")
                            )
                            resp.isSuccessful
                        }

                        if (isSuccessful) {
                            loadMessages(showLoading = false)
                        } else {
                            Toast.makeText(this@ChatActivity, "Failed to edit message", Toast.LENGTH_SHORT).show()
                        }
                    } catch (e: Exception) {
                        e.printStackTrace()
                        Toast.makeText(this@ChatActivity, "Error editing message", Toast.LENGTH_SHORT).show()
                    }
                }
            }
            dialog.dismiss()
        }

        dialog.show()
    }

    private fun deleteMessage(messageId: String) {
        androidx.appcompat.app.AlertDialog.Builder(this, R.style.AlertDialogSquare)
            .setTitle("Delete Message")
            .setMessage("Are you sure you want to delete this message?")
            .setPositiveButton("Delete") { dialog, _ ->
                lifecycleScope.launch {
                    try {
                        val token = FirebaseManager.getJwtToken() ?: return@launch
                        val isSuccessful = withContext(Dispatchers.IO) {
                            val resp = app.post(
                                url = "${PremiumManager.WORKER_BASE_URL}/message/delete",
                                json = mapOf("messageId" to messageId),
                                headers = mapOf("Authorization" to "Bearer $token")
                            )
                            resp.isSuccessful
                        }

                        if (isSuccessful) {
                            loadMessages(showLoading = false)
                        } else {
                            Toast.makeText(this@ChatActivity, "Failed to delete message", Toast.LENGTH_SHORT).show()
                        }
                    } catch (e: Exception) {
                        e.printStackTrace()
                        Toast.makeText(this@ChatActivity, "Error deleting message", Toast.LENGTH_SHORT).show()
                    }
                }
                dialog.dismiss()
            }
            .setNegativeButton("Cancel") { dialog, _ -> dialog.dismiss() }
            .show()
    }

    data class MessageItem(
        val messageId: String,
        val senderUsername: String,
        val receiverUsername: String,
        val encryptedText: String,
        val iv: String,
        val createdAt: String,
        val replyToMessageId: String? = null,
        val replyToText: String? = null,
        val replyToUsername: String? = null
    )

    private inner class ChatAdapter(
        private val list: List<MessageItem>,
        private val currentUsername: String,
        private val contactAvatarUrl: String
    ) : RecyclerView.Adapter<ChatAdapter.ViewHolder>() {

        inner class ViewHolder(val binding: ItemChatMessageBinding) : RecyclerView.ViewHolder(binding.root)

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
            val binding = ItemChatMessageBinding.inflate(LayoutInflater.from(parent.context), parent, false)
            return ViewHolder(binding)
        }

        override fun onBindViewHolder(holder: ViewHolder, position: Int) {
            val item = list[position]
            val b = holder.binding

            val isOutgoing = item.senderUsername.equals(currentUsername, ignoreCase = true)

            // 1. Configure Bubble Layout Visibilities
            if (isOutgoing) {
                b.chatMsgOutgoingLayout.visibility = View.VISIBLE
                b.chatMsgIncomingLayout.visibility = View.GONE
                
                // Reply quote logic
                if (item.replyToMessageId != null) {
                    b.chatMsgOutgoingReplyLayout.visibility = View.VISIBLE
                    b.chatMsgOutgoingReplyUser.text = "Replying to @${item.replyToUsername}"
                    b.chatMsgOutgoingReplyText.text = item.replyToText
                    b.chatMsgOutgoingReplyLayout.setOnClickListener {
                        jumpToMessage(item.replyToMessageId)
                    }
                } else {
                    b.chatMsgOutgoingReplyLayout.visibility = View.GONE
                }

                // Highlight/Flash background logic
                if (item.messageId == highlightedMessageId) {
                    b.chatMsgOutgoingLayout.setBackgroundResource(R.drawable.comment_field_bg)
                    b.chatMsgOutgoingLayout.backgroundTintList = android.content.res.ColorStateList.valueOf(
                        android.graphics.Color.parseColor("#4DE50914") // Translucent brand red highlight
                    )
                } else {
                    b.chatMsgOutgoingLayout.setBackgroundResource(R.drawable.comment_field_bg)
                    val typedValue = android.util.TypedValue()
                    holder.itemView.context.theme.resolveAttribute(R.attr.colorPrimary, typedValue, true)
                    b.chatMsgOutgoingLayout.backgroundTintList = android.content.res.ColorStateList.valueOf(typedValue.data)
                }

                // Shared post vs text message
                if (item.encryptedText.startsWith("[SharedPost]")) {
                    b.chatMsgOutgoingText.visibility = View.GONE
                    b.chatMsgOutgoingPostCard.visibility = View.VISIBLE
                    try {
                        val query = item.encryptedText.substringAfter("[SharedPost] ")
                        val params = query.split("&").associate {
                            val parts = it.split("=", limit = 2)
                            parts[0] to android.net.Uri.decode(parts.getOrNull(1) ?: "")
                        }
                        val postId = params["id"] ?: ""
                        val username = params["username"] ?: ""
                        val caption = params["caption"] ?: ""
                        val imageUrl = params["url"] ?: ""

                        b.chatMsgOutgoingPostUsername.text = "Shared post from @$username"
                        b.chatMsgOutgoingPostCaption.text = caption
                        if (imageUrl.isNotEmpty()) {
                            b.chatMsgOutgoingPostImage.loadImage(imageUrl)
                        } else {
                            b.chatMsgOutgoingPostImage.setImageResource(R.drawable.default_cover)
                        }

                        b.chatMsgOutgoingPostCard.setOnClickListener {
                            com.seoulentertainment.app.utils.premium.FeedCacheManager.pendingFocusPostId = postId
                            val ctx = b.chatMsgOutgoingPostCard.context
                            val intent = android.content.Intent(ctx, MainActivity::class.java).apply {
                                flags = android.content.Intent.FLAG_ACTIVITY_CLEAR_TOP or android.content.Intent.FLAG_ACTIVITY_SINGLE_TOP
                            }
                            ctx.startActivity(intent)
                            MainActivity.navigateToTab(R.id.navigation_insta)
                        }
                    } catch (e: Exception) {
                        e.printStackTrace()
                        b.chatMsgOutgoingPostUsername.text = "Shared post"
                        b.chatMsgOutgoingPostCaption.text = ""
                        b.chatMsgOutgoingPostImage.setImageResource(R.drawable.default_cover)
                    }
                } else {
                    b.chatMsgOutgoingText.visibility = View.VISIBLE
                    b.chatMsgOutgoingPostCard.visibility = View.GONE
                    b.chatMsgOutgoingText.text = item.encryptedText
                }

                b.chatMsgOutgoingTime.text = item.createdAt.take(16).replace("T", " ")

                // Long press message actions
                b.chatMsgOutgoingLayout.setOnLongClickListener {
                    showPopupMenu(b.chatMsgOutgoingLayout, item, isOutgoing = true)
                    true
                }

            } else {
                b.chatMsgIncomingLayout.visibility = View.VISIBLE
                b.chatMsgOutgoingLayout.visibility = View.GONE

                // Reply quote logic
                if (item.replyToMessageId != null) {
                    b.chatMsgIncomingReplyLayout.visibility = View.VISIBLE
                    b.chatMsgIncomingReplyUser.text = "Replying to @${item.replyToUsername}"
                    b.chatMsgIncomingReplyText.text = item.replyToText
                    b.chatMsgIncomingReplyLayout.setOnClickListener {
                        jumpToMessage(item.replyToMessageId)
                    }
                } else {
                    b.chatMsgIncomingReplyLayout.visibility = View.GONE
                }

                // Highlight/Flash background logic
                if (item.messageId == highlightedMessageId) {
                    b.chatMsgIncomingBubble.setBackgroundResource(R.drawable.comment_field_bg)
                    b.chatMsgIncomingBubble.backgroundTintList = android.content.res.ColorStateList.valueOf(
                        android.graphics.Color.parseColor("#4DE50914") // Translucent brand red highlight
                    )
                } else {
                    b.chatMsgIncomingBubble.setBackgroundResource(R.drawable.comment_field_bg)
                    b.chatMsgIncomingBubble.backgroundTintList = null // Reset to default background
                }

                // Shared post vs text message
                if (item.encryptedText.startsWith("[SharedPost]")) {
                    b.chatMsgIncomingText.visibility = View.GONE
                    b.chatMsgIncomingPostCard.visibility = View.VISIBLE
                    try {
                        val query = item.encryptedText.substringAfter("[SharedPost] ")
                        val params = query.split("&").associate {
                            val parts = it.split("=", limit = 2)
                            parts[0] to android.net.Uri.decode(parts.getOrNull(1) ?: "")
                        }
                        val postId = params["id"] ?: ""
                        val username = params["username"] ?: ""
                        val caption = params["caption"] ?: ""
                        val imageUrl = params["url"] ?: ""

                        b.chatMsgIncomingPostUsername.text = "Shared post from @$username"
                        b.chatMsgIncomingPostCaption.text = caption
                        if (imageUrl.isNotEmpty()) {
                            b.chatMsgIncomingPostImage.loadImage(imageUrl)
                        } else {
                            b.chatMsgIncomingPostImage.setImageResource(R.drawable.default_cover)
                        }

                        b.chatMsgIncomingPostCard.setOnClickListener {
                            com.seoulentertainment.app.utils.premium.FeedCacheManager.pendingFocusPostId = postId
                            val ctx = b.chatMsgIncomingPostCard.context
                            val intent = android.content.Intent(ctx, MainActivity::class.java).apply {
                                flags = android.content.Intent.FLAG_ACTIVITY_CLEAR_TOP or android.content.Intent.FLAG_ACTIVITY_SINGLE_TOP
                            }
                            ctx.startActivity(intent)
                            MainActivity.navigateToTab(R.id.navigation_insta)
                        }
                    } catch (e: Exception) {
                        e.printStackTrace()
                        b.chatMsgIncomingPostUsername.text = "Shared post"
                        b.chatMsgIncomingPostCaption.text = ""
                        b.chatMsgIncomingPostImage.setImageResource(R.drawable.default_cover)
                    }
                } else {
                    b.chatMsgIncomingText.visibility = View.VISIBLE
                    b.chatMsgIncomingPostCard.visibility = View.GONE
                    b.chatMsgIncomingText.text = item.encryptedText
                }

                b.chatMsgIncomingTime.text = item.createdAt.take(16).replace("T", " ")

                if (contactAvatarUrl.isNotEmpty()) {
                    b.chatMsgIncomingAvatar.loadImage(contactAvatarUrl)
                } else {
                    b.chatMsgIncomingAvatar.setImageResource(R.drawable.ic_outline_account_circle_24)
                }

                // Long press message actions
                b.chatMsgIncomingLayout.setOnLongClickListener {
                    showPopupMenu(b.chatMsgIncomingLayout, item, isOutgoing = false)
                    true
                }
            }
        }

        private fun showPopupMenu(anchorView: View, item: MessageItem, isOutgoing: Boolean) {
            val popup = androidx.appcompat.widget.PopupMenu(anchorView.context, anchorView)
            popup.menu.add(0, 1, 0, "Reply")
            if (isOutgoing) {
                if (!item.encryptedText.startsWith("[SharedPost]")) {
                    popup.menu.add(0, 2, 1, "Edit")
                }
                popup.menu.add(0, 3, 2, "Delete")
            }
            popup.setOnMenuItemClickListener { menuItem ->
                when (menuItem.itemId) {
                    1 -> setActiveReply(item)
                    2 -> editMessage(item.messageId, item.encryptedText)
                    3 -> deleteMessage(item.messageId)
                }
                true
            }
            popup.show()
        }

        override fun getItemCount(): Int = list.size
    }

    private fun loadContactInfo() {
        lifecycleScope.launch {
            try {
                val token = FirebaseManager.getJwtToken() ?: return@launch
                val (isSuccessful, responseText) = withContext(Dispatchers.IO) {
                    val resp = app.get(
                        url = "${PremiumManager.WORKER_BASE_URL}/user/info?username=${android.net.Uri.encode(contactUsername)}",
                        headers = mapOf("Authorization" to "Bearer $token")
                    )
                    resp.isSuccessful to resp.text
                }

                if (isSuccessful && responseText != null) {
                    val userObj = JSONObject(responseText)
                    isBlockedByMe = userObj.optBoolean("isBlockedByMe", false)
                    hasBlockedMe = userObj.optBoolean("hasBlockedMe", false)
                    
                    if (isBlockedByMe || hasBlockedMe) {
                        binding.chatInputText.isEnabled = false
                        binding.chatInputText.hint = "Messaging unavailable"
                        binding.chatBtnSend.isEnabled = false
                    }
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
                        Toast.makeText(this@ChatActivity, msg, Toast.LENGTH_SHORT).show()
                    }
                    loadContactInfo()
                    loadMessages(showLoading = false)
                } else {
                    val serverMsg = try { JSONObject(responseText ?: "{}").optString("error") } catch(ex: Exception) { null }
                    val finalMsg = if (!serverMsg.isNullOrBlank()) serverMsg else "Failed to update block status."
                    Toast.makeText(this@ChatActivity, finalMsg, Toast.LENGTH_SHORT).show()
                }
            } catch (e: Exception) {
                e.printStackTrace()
                Toast.makeText(this@ChatActivity, "Error updating block status", Toast.LENGTH_SHORT).show()
            }
        }
    }
}
