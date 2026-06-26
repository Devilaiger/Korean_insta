package com.seoulentertainment.app.ui.insta

import android.os.Bundle
import android.text.format.DateFormat
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.lifecycle.lifecycleScope
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.database.*
import com.seoulentertainment.app.R
import com.seoulentertainment.app.databinding.FragmentWatchRoomBinding
import com.seoulentertainment.app.databinding.WtrChatItemBinding
import com.seoulentertainment.app.ui.BaseFragment
import com.seoulentertainment.app.utils.premium.FirebaseManager
import kotlinx.coroutines.tasks.await
import java.util.Calendar
import java.util.Locale
import kotlin.math.abs

class WatchRoomFragment : BaseFragment<FragmentWatchRoomBinding>(
    BaseFragment.BindingCreator.Inflate(FragmentWatchRoomBinding::inflate)
) {

    private var exoPlayer: ExoPlayer? = null
    private lateinit var roomId: String
    private var isCreator: Boolean = false
    private var currentUserId: String = ""
    private var currentUsername: String = ""

    private lateinit var databaseRef: DatabaseReference
    private var roomStateListener: ValueEventListener? = null
    private var chatListener: ChildEventListener? = null

    private val chatMessages = mutableListOf<ChatMessage>()
    private lateinit var chatAdapter: ChatAdapter

    private var isApplyingSync = false

    override fun fixLayout(view: View) = Unit

    override fun onBindingCreated(binding: FragmentWatchRoomBinding) {
        roomId = arguments?.getString("roomId") ?: ""
        isCreator = arguments?.getBoolean("isCreator") ?: false

        currentUserId = FirebaseManager.currentUser?.uid ?: "guest"
        currentUsername = FirebaseManager.currentUser?.displayName ?: "Guest User"
        if (currentUsername.isEmpty()) {
            currentUsername = "User_" + currentUserId.takeLast(4)
        }

        binding.wtrRoomCodeText.text = "Code: $roomId"

        setupChatRecyclerView(binding)
        initializePlayer(binding)
        setupFirebaseReferences(binding)

        if (!isCreator) {
            binding.wtrParticipantOverlay.visibility = View.VISIBLE
        }

        binding.wtrBtnSend.setOnClickListener {
            sendMessage(binding)
        }
    }

    private fun setupChatRecyclerView(binding: FragmentWatchRoomBinding) {
        chatAdapter = ChatAdapter(chatMessages)
        binding.wtrChatRecycler.layoutManager = LinearLayoutManager(context).apply {
            stackFromEnd = true
        }
        binding.wtrChatRecycler.adapter = chatAdapter
    }

    private fun initializePlayer(binding: FragmentWatchRoomBinding) {
        exoPlayer = ExoPlayer.Builder(requireContext()).build()
        binding.wtrPlayerView.player = exoPlayer

        if (isCreator) {
            exoPlayer?.addListener(object : Player.Listener {
                override fun onPlayWhenReadyChanged(playWhenReady: Boolean, reason: Int) {
                    pushPlayerStateToFirebase()
                }

                override fun onPositionDiscontinuity(
                    oldPosition: Player.PositionInfo,
                    newPosition: Player.PositionInfo,
                    reason: Int
                ) {
                    if (reason == Player.DISCONTINUITY_REASON_SEEK) {
                        pushPlayerStateToFirebase()
                    }
                }
            })
        }
    }

    private fun setupFirebaseReferences(binding: FragmentWatchRoomBinding) {
        databaseRef = FirebaseDatabase.getInstance().reference.child("watch_rooms").child(roomId)

        roomStateListener = databaseRef.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                if (!snapshot.exists()) return

                val mediaTitle = snapshot.child("mediaTitle").getValue(String::class.java) ?: "Watch Together"
                binding.wtrRoomTitle.text = mediaTitle

                val mediaUrl = snapshot.child("mediaUrl").getValue(String::class.java) ?: ""
                if (mediaUrl.isNotEmpty() && exoPlayer?.currentMediaItem == null) {
                    val mediaItem = MediaItem.fromUri(mediaUrl)
                    exoPlayer?.setMediaItem(mediaItem)
                    exoPlayer?.prepare()
                }

                if (!isCreator) {
                    val playerState = snapshot.child("playerState")
                    if (playerState.exists()) {
                        syncParticipantPlayer(playerState)
                    }
                }
            }

            override fun onCancelled(error: DatabaseError) {
                Toast.makeText(context, "Database error: ${error.message}", Toast.LENGTH_SHORT).show()
            }
        })

        chatListener = databaseRef.child("chat").addChildEventListener(object : ChildEventListener {
            override fun onChildAdded(snapshot: DataSnapshot, previousChildName: String?) {
                val message = snapshot.getValue(ChatMessage::class.java)
                if (message != null) {
                    chatMessages.add(message)
                    chatAdapter.notifyItemInserted(chatMessages.size - 1)
                    binding.wtrChatRecycler.scrollToPosition(chatMessages.size - 1)
                }
            }

            override fun onChildChanged(snapshot: DataSnapshot, previousChildName: String?) {}
            override fun onChildRemoved(snapshot: DataSnapshot) {}
            override fun onChildMoved(snapshot: DataSnapshot, previousChildName: String?) {}
            override fun onCancelled(error: DatabaseError) {}
        })
    }

    private fun pushPlayerStateToFirebase() {
        if (isApplyingSync) return
        val player = exoPlayer ?: return

        val state = mapOf(
            "isPlaying" to player.playWhenReady,
            "positionMs" to player.currentPosition,
            "updatedAt" to System.currentTimeMillis()
        )
        databaseRef.child("playerState").setValue(state)
    }

    private fun syncParticipantPlayer(playerStateSnapshot: DataSnapshot) {
        val player = exoPlayer ?: return
        val isPlaying = playerStateSnapshot.child("isPlaying").getValue(Boolean::class.java) ?: false
        val positionMs = playerStateSnapshot.child("positionMs").getValue(Long::class.java) ?: 0L
        val updatedAt = playerStateSnapshot.child("updatedAt").getValue(Long::class.java) ?: System.currentTimeMillis()

        isApplyingSync = true

        val targetPos = if (isPlaying) {
            val delay = System.currentTimeMillis() - updatedAt
            positionMs + delay
        } else {
            positionMs
        }

        if (abs(player.currentPosition - targetPos) > 2000) {
            player.seekTo(targetPos)
        }

        if (player.playWhenReady != isPlaying) {
            player.playWhenReady = isPlaying
        }

        isApplyingSync = false
    }

    private fun sendMessage(binding: FragmentWatchRoomBinding) {
        val text = binding.wtrInputMessage.text?.toString()?.trim() ?: ""
        if (text.isEmpty()) return

        val message = mapOf(
            "senderUid" to currentUserId,
            "senderUsername" to currentUsername,
            "message" to text,
            "timestamp" to System.currentTimeMillis()
        )

        databaseRef.child("chat").push().setValue(message)
        binding.wtrInputMessage.text?.clear()
    }

    override fun onDestroyView() {
        roomStateListener?.let { databaseRef.removeEventListener(it) }
        chatListener?.let { databaseRef.child("chat").removeEventListener(it) }
        exoPlayer?.release()
        exoPlayer = null
        super.onDestroyView()
    }

    // Chat Models
    data class ChatMessage(
        val senderUid: String = "",
        val senderUsername: String = "",
        val message: String = "",
        val timestamp: Long = 0L
    )

    // Chat ViewHolder and Adapter
    class ChatViewHolder(val binding: WtrChatItemBinding) : RecyclerView.ViewHolder(binding.root)

    inner class ChatAdapter(private val list: List<ChatMessage>) : RecyclerView.Adapter<ChatViewHolder>() {

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ChatViewHolder {
            val binding = WtrChatItemBinding.inflate(LayoutInflater.from(parent.context), parent, false)
            return ChatViewHolder(binding)
        }

        override fun onBindViewHolder(holder: ChatViewHolder, position: Int) {
            val item = list[position]
            holder.binding.chatItemSender.text = item.senderUsername
            holder.binding.chatItemMessage.text = item.message
            
            val cal = Calendar.getInstance(Locale.ENGLISH).apply {
                timeInMillis = item.timestamp
            }
            holder.binding.chatItemTime.text = DateFormat.format("hh:mm a", cal).toString()
        }

        override fun getItemCount(): Int = list.size
    }
}
