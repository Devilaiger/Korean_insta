package com.seoulentertainment.app.ui.insta

import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.util.TypedValue
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.PopupWindow
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.seoulentertainment.app.R
import com.seoulentertainment.app.app
import com.seoulentertainment.app.databinding.ActivityChatInboxBinding
import com.seoulentertainment.app.databinding.ItemChatConversationBinding
import com.seoulentertainment.app.utils.ImageLoader.loadImage
import com.seoulentertainment.app.utils.UIHelper.getStatusBarHeight
import com.seoulentertainment.app.utils.premium.FirebaseManager
import com.seoulentertainment.app.utils.premium.PremiumManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONObject

import com.seoulentertainment.app.CommonActivity.loadThemes

class ChatInboxActivity : AppCompatActivity() {

    private lateinit var binding: ActivityChatInboxBinding
    private val conversations = mutableListOf<ConversationItem>()
    private lateinit var inboxAdapter: InboxAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        loadThemes(this)
        super.onCreate(savedInstanceState)
        binding = ActivityChatInboxBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Apply status bar top padding to prevent notch overlap
        val statusBarHeight = getStatusBarHeight()
        binding.chatInboxHeader.setPadding(
            binding.chatInboxHeader.paddingLeft,
            statusBarHeight,
            binding.chatInboxHeader.paddingRight,
            binding.chatInboxHeader.paddingBottom
        )

        inboxAdapter = InboxAdapter(conversations,
            onClick = { item ->
                val intent = Intent(this, ChatActivity::class.java).apply {
                    putExtra("contactUsername", item.username)
                    putExtra("contactDisplayName", item.displayName)
                    putExtra("contactProfilePicUrl", item.profilePicUrl)
                }
                startActivity(intent)
            },
            onLongClick = { view, item ->
                showItemContextMenu(view, item)
            }
        )

        binding.chatInboxRecycler.layoutManager = LinearLayoutManager(this)
        binding.chatInboxRecycler.adapter = inboxAdapter

        binding.chatInboxBtnBack.setOnClickListener {
            finish()
        }

        binding.chatInboxBtnMenu.setOnClickListener { view ->
            showGlobalMenu(view)
        }

        binding.chatInboxFabNew.setOnClickListener {
            showNewChatDialog()
        }

        binding.chatInboxSwipeRefresh.setOnRefreshListener {
            loadInbox()
        }
    }

    override fun onResume() {
        super.onResume()
        loadInbox()
    }

    private fun loadInbox() {
        binding.chatInboxSwipeRefresh.isRefreshing = true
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
                    conversations.clear()
                    if (array != null) {
                        for (i in 0 until array.length()) {
                            val obj = array.getJSONObject(i)
                            conversations.add(
                                ConversationItem(
                                    username = obj.getString("username"),
                                    displayName = obj.optString("displayName", ""),
                                    profilePicUrl = obj.optString("profilePicUrl", ""),
                                    lastMessage = obj.optString("lastMessage", ""),
                                    lastMessageTime = obj.optString("lastMessageTime", ""),
                                    unreadCount = obj.optInt("unreadCount", 0)
                                )
                            )
                        }
                    }
                    inboxAdapter.notifyDataSetChanged()
                } else {
                    Toast.makeText(this@ChatInboxActivity, "Failed to load messages", Toast.LENGTH_SHORT).show()
                }
            } catch (e: Exception) {
                e.printStackTrace()
            } finally {
                binding.chatInboxSwipeRefresh.isRefreshing = false
            }
        }
    }

    private fun showNewChatDialog() {
        val context = this
        val dialog = AlertDialog.Builder(context).create()

        // Root Container matching popup/app theme
        val root = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            val p = (24 * resources.displayMetrics.density).toInt()
            setPadding(p, p, p, p)
            val drawable = GradientDrawable().apply {
                setColor(Color.parseColor("#E6121212")) // Dark semi-transparent background
                cornerRadius = 16 * resources.displayMetrics.density
                setStroke((1 * resources.displayMetrics.density).toInt(), Color.parseColor("#33FFFFFF")) // Subtle border
            }
            background = drawable
        }

        // Title
        val titleView = TextView(context).apply {
            text = "New Conversation"
            setTextColor(Color.WHITE)
            textSize = 18f
            setTypeface(null, android.graphics.Typeface.BOLD)
            val margin = (16 * resources.displayMetrics.density).toInt()
            setPadding(0, 0, 0, margin)
        }
        root.addView(titleView)

        // Input field wrapper/styled container
        val input = EditText(context).apply {
            hint = "Enter recipient username"
            setHintTextColor(Color.parseColor("#9BA0A4")) // Grey text
            setTextColor(Color.WHITE)
            textSize = 14f
            setSingleLine()
            background = GradientDrawable().apply {
                setColor(Color.parseColor("#1C1C1F")) // Dark input background
                cornerRadius = 8 * resources.displayMetrics.density
                setStroke((1 * resources.displayMetrics.density).toInt(), Color.parseColor("#26FFFFFF"))
            }
            val pX = (12 * resources.displayMetrics.density).toInt()
            val pY = (10 * resources.displayMetrics.density).toInt()
            setPadding(pX, pY, pX, pY)
        }
        root.addView(input)

        // Spacer
        val spacer = View(context).apply {
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                (20 * resources.displayMetrics.density).toInt()
            )
        }
        root.addView(spacer)

        // Buttons Layout
        val buttonsLayout = LinearLayout(context).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = android.view.Gravity.END
        }

        // Helper to create themed text buttons
        fun createThemedButton(textStr: String, textColorVal: Int, onClick: (TextView) -> Unit): TextView {
            return TextView(context).apply {
                text = textStr
                setTextColor(textColorVal)
                textSize = 14f
                setTypeface(null, android.graphics.Typeface.BOLD)
                setPadding(
                    (16 * resources.displayMetrics.density).toInt(),
                    (8 * resources.displayMetrics.density).toInt(),
                    (16 * resources.displayMetrics.density).toInt(),
                    (8 * resources.displayMetrics.density).toInt()
                )
                val typedValue = TypedValue()
                context.theme.resolveAttribute(android.R.attr.selectableItemBackground, typedValue, true)
                setBackgroundResource(typedValue.resourceId)
                isClickable = true
                isFocusable = true
                setOnClickListener {
                    onClick(this)
                }
            }
        }

        val btnCancel = createThemedButton("CANCEL", Color.parseColor("#9BA0A4")) { _ ->
            dialog.dismiss()
        }

        val btnChat = createThemedButton("CHAT", Color.parseColor("#E50914")) { btn ->
            val username = input.text.toString().trim()
            if (username.isEmpty()) {
                Toast.makeText(context, "Username cannot be empty", Toast.LENGTH_SHORT).show()
            } else {
                // Disable buttons and input during validation to prevent double-clicks
                btn.isEnabled = false
                input.isEnabled = false

                lifecycleScope.launch {
                    try {
                        val token = FirebaseManager.getJwtToken()
                        if (token == null) {
                            Toast.makeText(context, "Authentication error. Please try again.", Toast.LENGTH_SHORT).show()
                            btn.isEnabled = true
                            input.isEnabled = true
                        } else {
                            val (isSuccessful, responseCode, responseText) = withContext(Dispatchers.IO) {
                                val resp = app.get(
                                    url = "${PremiumManager.WORKER_BASE_URL}/user/info?username=${android.net.Uri.encode(username)}",
                                    headers = mapOf("Authorization" to "Bearer $token")
                                )
                                Triple(resp.isSuccessful, resp.code, resp.text)
                            }

                            if (isSuccessful && responseText != null) {
                                // User exists! Parse the correct username (casing) and profile pic from response
                                val json = JSONObject(responseText)
                                val actualUsername = json.optString("username", username)
                                val displayName = json.optString("displayName", actualUsername)
                                val profilePicUrl = json.optString("profilePicUrl", "")

                                val intent = Intent(context, ChatActivity::class.java).apply {
                                    putExtra("contactUsername", actualUsername)
                                    putExtra("contactDisplayName", displayName)
                                    putExtra("contactProfilePicUrl", profilePicUrl)
                                }
                                startActivity(intent)
                                dialog.dismiss()
                            } else {
                                val errorMsg = if (responseCode == 404) "User not found" else "Failed to verify username"
                                Toast.makeText(context, errorMsg, Toast.LENGTH_SHORT).show()
                                btn.isEnabled = true
                                input.isEnabled = true
                            }
                        }
                    } catch (e: Exception) {
                        e.printStackTrace()
                        Toast.makeText(context, "Network error occurred", Toast.LENGTH_SHORT).show()
                        btn.isEnabled = true
                        input.isEnabled = true
                    }
                }
            }
        }

        buttonsLayout.addView(btnCancel)
        // Add spacer between buttons
        buttonsLayout.addView(View(context).apply {
            layoutParams = LinearLayout.LayoutParams(
                (8 * resources.displayMetrics.density).toInt(),
                ViewGroup.LayoutParams.MATCH_PARENT
            )
        })
        buttonsLayout.addView(btnChat)
        root.addView(buttonsLayout)

        dialog.setView(root)
        dialog.show()

        // Remove standard grey background and margins of AlertDialog
        dialog.window?.setBackgroundDrawable(android.graphics.drawable.ColorDrawable(Color.TRANSPARENT))
    }

    private fun showGlobalMenu(anchor: View) {
        val context = this
        val popupWindow = PopupWindow(context)
        
        val container = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            val p = (8 * resources.displayMetrics.density).toInt()
            setPadding(p, p, p, p)
            val drawable = GradientDrawable().apply {
                setColor(Color.parseColor("#E6121212")) // Semi-transparent dark background
                cornerRadius = 12 * resources.displayMetrics.density
                setStroke((1 * resources.displayMetrics.density).toInt(), Color.parseColor("#33FFFFFF")) // Subtle border
            }
            background = drawable
        }

        fun addMenuItem(text: String, onClick: () -> Unit) {
            val textView = TextView(context).apply {
                this.text = text
                setTextColor(Color.WHITE)
                textSize = 14f
                setPadding(
                    (16 * resources.displayMetrics.density).toInt(),
                    (12 * resources.displayMetrics.density).toInt(),
                    (16 * resources.displayMetrics.density).toInt(),
                    (12 * resources.displayMetrics.density).toInt()
                )
                val typedValue = TypedValue()
                context.theme.resolveAttribute(android.R.attr.selectableItemBackground, typedValue, true)
                setBackgroundResource(typedValue.resourceId)
                setOnClickListener {
                    onClick()
                    popupWindow.dismiss()
                }
            }
            container.addView(textView)
        }

        addMenuItem("Delete Conversation") {
            showChatSelectionDialog(deleteSentMessages = false)
        }
        addMenuItem("Delete with message") {
            showChatSelectionDialog(deleteSentMessages = true)
        }

        popupWindow.contentView = container
        popupWindow.width = (220 * resources.displayMetrics.density).toInt()
        popupWindow.height = ViewGroup.LayoutParams.WRAP_CONTENT
        popupWindow.isFocusable = true
        popupWindow.isOutsideTouchable = true
        
        popupWindow.showAsDropDown(anchor, 0, (4 * resources.displayMetrics.density).toInt())
    }

    private fun showChatSelectionDialog(deleteSentMessages: Boolean) {
        if (conversations.isEmpty()) {
            Toast.makeText(this, "No conversations available", Toast.LENGTH_SHORT).show()
            return
        }
        val usernames = conversations.map { it.username }.toTypedArray()
        val displayNames = conversations.map { "${it.displayName} (@${it.username})" }.toTypedArray()
        
        AlertDialog.Builder(this)
            .setTitle(if (deleteSentMessages) "Delete with message" else "Delete Conversation")
            .setItems(displayNames) { _, which ->
                val targetUser = usernames[which]
                confirmDeleteConversation(targetUser, deleteSentMessages)
            }
            .show()
    }

    private fun showItemContextMenu(anchor: View, item: ConversationItem) {
        val context = this
        val popupWindow = PopupWindow(context)
        
        val container = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            val p = (8 * resources.displayMetrics.density).toInt()
            setPadding(p, p, p, p)
            val drawable = GradientDrawable().apply {
                setColor(Color.parseColor("#E6121212")) // Semi-transparent dark
                cornerRadius = 12 * resources.displayMetrics.density
                setStroke((1 * resources.displayMetrics.density).toInt(), Color.parseColor("#33FFFFFF"))
            }
            background = drawable
        }

        fun addMenuItem(text: String, onClick: () -> Unit) {
            val textView = TextView(context).apply {
                this.text = text
                setTextColor(Color.WHITE)
                textSize = 14f
                setPadding(
                    (16 * resources.displayMetrics.density).toInt(),
                    (12 * resources.displayMetrics.density).toInt(),
                    (16 * resources.displayMetrics.density).toInt(),
                    (12 * resources.displayMetrics.density).toInt()
                )
                val typedValue = TypedValue()
                context.theme.resolveAttribute(android.R.attr.selectableItemBackground, typedValue, true)
                setBackgroundResource(typedValue.resourceId)
                setOnClickListener {
                    onClick()
                    popupWindow.dismiss()
                }
            }
            container.addView(textView)
        }

        addMenuItem("Delete Conversation") {
            confirmDeleteConversation(item.username, deleteSentMessages = false)
        }
        addMenuItem("Delete with message") {
            confirmDeleteConversation(item.username, deleteSentMessages = true)
        }

        popupWindow.contentView = container
        popupWindow.width = (220 * resources.displayMetrics.density).toInt()
        popupWindow.height = ViewGroup.LayoutParams.WRAP_CONTENT
        popupWindow.isFocusable = true
        popupWindow.isOutsideTouchable = true
        
        popupWindow.showAsDropDown(anchor, (anchor.width - popupWindow.width) / 2, 0)
    }

    private fun confirmDeleteConversation(contactUsername: String, deleteSentMessages: Boolean) {
        val title = if (deleteSentMessages) "Delete with message" else "Delete Conversation"
        val message = if (deleteSentMessages) {
            "Are you sure you want to delete the entire conversation with @$contactUsername? All messages sent by you and the contact will be permanently deleted for both sides."
        } else {
            "Are you sure you want to delete the conversation with @$contactUsername from your inbox?"
        }
        
        AlertDialog.Builder(this)
            .setTitle(title)
            .setMessage(message)
            .setPositiveButton("Delete") { dialog, _ ->
                executeDeleteConversation(contactUsername, deleteSentMessages)
                dialog.dismiss()
            }
            .setNegativeButton("Cancel") { dialog, _ ->
                dialog.dismiss()
            }
            .show()
    }

    private fun executeDeleteConversation(contactUsername: String, deleteSentMessages: Boolean) {
        binding.chatInboxSwipeRefresh.isRefreshing = true
        lifecycleScope.launch {
            try {
                val token = FirebaseManager.getJwtToken() ?: return@launch
                val (isSuccessful, responseText) = withContext(Dispatchers.IO) {
                    val resp = app.post(
                        url = "${PremiumManager.WORKER_BASE_URL}/message/delete-conversation",
                        headers = mapOf("Authorization" to "Bearer $token"),
                        json = mapOf("contactUsername" to contactUsername, "deleteSentMessages" to deleteSentMessages)
                    )
                    resp.isSuccessful to if (resp.isSuccessful) resp.text else null
                }

                if (isSuccessful) {
                    Toast.makeText(this@ChatInboxActivity, "Conversation deleted", Toast.LENGTH_SHORT).show()
                    loadInbox()
                } else {
                    val serverMsg = try { JSONObject(responseText ?: "{}").optString("error") } catch(ex: Exception) { null }
                    val finalMsg = if (!serverMsg.isNullOrBlank()) serverMsg else "Failed to delete conversation"
                    Toast.makeText(this@ChatInboxActivity, finalMsg, Toast.LENGTH_SHORT).show()
                }
            } catch (e: Exception) {
                e.printStackTrace()
                Toast.makeText(this@ChatInboxActivity, "Error deleting conversation", Toast.LENGTH_SHORT).show()
            } finally {
                binding.chatInboxSwipeRefresh.isRefreshing = false
            }
        }
    }

    data class ConversationItem(
        val username: String,
        val displayName: String,
        val profilePicUrl: String,
        val lastMessage: String,
        val lastMessageTime: String,
        val unreadCount: Int
    )

    private inner class InboxAdapter(
        private val list: List<ConversationItem>,
        private val onClick: (ConversationItem) -> Unit,
        private val onLongClick: (View, ConversationItem) -> Unit
    ) : RecyclerView.Adapter<InboxAdapter.ViewHolder>() {

        inner class ViewHolder(val binding: ItemChatConversationBinding) : RecyclerView.ViewHolder(binding.root)

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
            val binding = ItemChatConversationBinding.inflate(LayoutInflater.from(parent.context), parent, false)
            return ViewHolder(binding)
        }

        override fun onBindViewHolder(holder: ViewHolder, position: Int) {
            val item = list[position]
            val b = holder.binding

            b.chatConvName.text = if (item.displayName.isNotEmpty()) item.displayName else item.username
            val msgText = item.lastMessage
            if (msgText.startsWith("[SharedPost]")) {
                b.chatConvLastMessage.visibility = View.GONE
                b.chatConvPostCard.visibility = View.VISIBLE
                try {
                    val query = msgText.substringAfter("[SharedPost] ")
                    val params = query.split("&").associate {
                        val parts = it.split("=", limit = 2)
                        parts[0] to android.net.Uri.decode(parts.getOrNull(1) ?: "")
                    }
                    val username = params["username"] ?: ""
                    val caption = params["caption"] ?: ""
                    val imageUrl = params["url"] ?: ""
                    
                    b.chatConvPostUsername.text = "Shared post from @$username"
                    b.chatConvPostCaption.text = caption
                    if (imageUrl.isNotEmpty()) {
                        b.chatConvPostImage.loadImage(imageUrl)
                    } else {
                        b.chatConvPostImage.setImageResource(R.drawable.default_cover)
                    }
                } catch (e: Exception) {
                    e.printStackTrace()
                    b.chatConvPostUsername.text = "Shared post"
                    b.chatConvPostCaption.text = ""
                    b.chatConvPostImage.setImageResource(R.drawable.default_cover)
                }
            } else {
                b.chatConvLastMessage.visibility = View.VISIBLE
                b.chatConvPostCard.visibility = View.GONE
                b.chatConvLastMessage.text = msgText
            }

            if (item.profilePicUrl.isNotEmpty()) {
                b.chatConvAvatar.loadImage(item.profilePicUrl)
            } else {
                b.chatConvAvatar.setImageResource(R.drawable.ic_outline_account_circle_24)
            }

            b.chatConvTime.text = item.lastMessageTime.take(16).replace("T", " ")

            if (item.unreadCount > 0) {
                b.chatConvUnreadBadge.visibility = View.VISIBLE
                b.chatConvUnreadBadge.text = item.unreadCount.toString()
            } else {
                b.chatConvUnreadBadge.visibility = View.GONE
            }

            b.root.setOnClickListener {
                onClick(item)
            }

            b.root.setOnLongClickListener {
                onLongClick(b.root, item)
                true
            }
        }

        override fun getItemCount(): Int = list.size
    }
}
