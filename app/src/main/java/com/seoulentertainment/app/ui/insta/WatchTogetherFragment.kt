package com.seoulentertainment.app.ui.insta

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.core.view.isGone
import androidx.core.view.isVisible
import androidx.lifecycle.lifecycleScope
import com.google.firebase.database.FirebaseDatabase
import com.seoulentertainment.app.R
import com.seoulentertainment.app.app
import com.seoulentertainment.app.databinding.FragmentWatchTogetherBinding
import com.seoulentertainment.app.ui.BaseFragment
import com.seoulentertainment.app.utils.AppUtils.parseJson
import com.seoulentertainment.app.utils.UIHelper.navigate
import com.seoulentertainment.app.utils.premium.FirebaseManager
import com.seoulentertainment.app.utils.premium.PremiumManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext

class WatchTogetherFragment : BaseFragment<FragmentWatchTogetherBinding>(
    BaseFragment.BindingCreator.Inflate(FragmentWatchTogetherBinding::inflate)
) {

    override fun fixLayout(view: View) = Unit

    override fun onBindingCreated(binding: FragmentWatchTogetherBinding) {
        // Restore UI state if already in a session
        val activeRoomId = WatchTogetherManager.activeRoomId
        val activePasscode = WatchTogetherManager.passcode
        if (activeRoomId != null && activePasscode != null && WatchTogetherManager.isCreator) {
            showRoomCreatedUI(binding, activeRoomId, activePasscode)
        }

        binding.wtBtnCreateRoom.setOnClickListener {
            createRoomOnWorker(binding)
        }

        binding.wtBtnJoinRoom.setOnClickListener {
            val roomCode = binding.wtInputRoomCode.text?.toString()?.trim()?.uppercase() ?: ""
            val passcodeEntered = binding.wtInputPasscode.text?.toString()?.trim() ?: ""

            if (roomCode.length != 6) {
                Toast.makeText(context, "Room ID must be exactly 6 characters", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            if (passcodeEntered.isEmpty()) {
                Toast.makeText(context, "Please enter the room passcode", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            joinRoomViaFirebase(binding, roomCode, passcodeEntered)
        }

        binding.wtBtnCopyInfo.setOnClickListener {
            val roomId = binding.wtTxtRoomId.text.toString()
            val passcode = binding.wtTxtPasscode.text.toString()
            val shareText = "Hey! Join my Watch Together room on the app!\nRoom ID: $roomId\nPasscode: $passcode"
            
            val clipboard = context?.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
            val clip = ClipData.newPlainText("Watch Together Info", shareText)
            clipboard?.setPrimaryClip(clip)
            Toast.makeText(context, "Share info copied to clipboard", Toast.LENGTH_SHORT).show()
        }

        binding.wtBtnBrowse.setOnClickListener {
            activity?.navigate(R.id.global_to_navigation_home)
        }
    }

    private fun createRoomOnWorker(binding: FragmentWatchTogetherBinding) {
        lifecycleScope.launch {
            try {
                val token = FirebaseManager.getJwtToken()
                if (token == null) {
                    Toast.makeText(context, "You must be logged in to create a room", Toast.LENGTH_SHORT).show()
                    return@launch
                }

                binding.wtBtnCreateRoom.isEnabled = false
                binding.wtBtnCreateRoom.text = "Creating room..."

                val response = withContext(Dispatchers.IO) {
                    app.post(
                        url = "${PremiumManager.WORKER_BASE_URL}/watch-together/room/create",
                        headers = mapOf("Authorization" to "Bearer $token"),
                        json = mapOf(
                            "roomName" to "Watch Room",
                            "mediaUrl" to "",
                            "mediaTitle" to ""
                        )
                    )
                }

                if (response.isSuccessful) {
                    val result = parseJson<RoomCreateResponse>(response.text)
                    if (result.success && result.roomId != null) {
                        val generatedPasscode = (1000..9999).random().toString()
                        
                        // Set up initial state in Firebase RTDB
                        val rtdb = FirebaseDatabase.getInstance().reference
                        val initialRoomState = mapOf(
                            "creatorUid" to result.creatorUid,
                            "passcode" to generatedPasscode,
                            "status" to "active",
                            "navigation" to mapOf(
                                "url" to "",
                                "apiName" to "",
                                "name" to "",
                                "updatedAt" to System.currentTimeMillis()
                            ),
                            "playerState" to mapOf(
                                "isPlaying" to false,
                                "positionMs" to 0L,
                                "updatedAt" to System.currentTimeMillis()
                            )
                        )
                        rtdb.child("watch_rooms").child(result.roomId).setValue(initialRoomState).await()

                        // Register room locally
                        WatchTogetherManager.startRoomSession(result.roomId, generatedPasscode, creator = true)

                        // Show credentials on UI
                        showRoomCreatedUI(binding, result.roomId, generatedPasscode)
                    } else {
                        Toast.makeText(context, "Failed to create room: Invalid server response", Toast.LENGTH_SHORT).show()
                    }
                } else {
                    Toast.makeText(context, "Failed to create room: ${response.code}", Toast.LENGTH_SHORT).show()
                }

            } catch (e: Exception) {
                e.printStackTrace()
                Toast.makeText(context, "Error: ${e.message}", Toast.LENGTH_SHORT).show()
            } finally {
                binding.wtBtnCreateRoom.isEnabled = true
                binding.wtBtnCreateRoom.text = "Create Room"
            }
        }
    }

    private fun showRoomCreatedUI(binding: FragmentWatchTogetherBinding, roomId: String, passcode: String) {
        binding.wtLayoutCreateInitial.visibility = View.GONE
        binding.wtLayoutRoomCreated.visibility = View.VISIBLE
        binding.wtTxtRoomId.text = roomId
        binding.wtTxtPasscode.text = passcode
    }

    private fun joinRoomViaFirebase(binding: FragmentWatchTogetherBinding, roomCode: String, passcodeEntered: String) {
        lifecycleScope.launch {
            try {
                binding.wtBtnJoinRoom.isEnabled = false
                binding.wtBtnJoinRoom.text = "Joining room..."

                val rtdb = FirebaseDatabase.getInstance().reference
                val snapshot = withContext(Dispatchers.IO) {
                    rtdb.child("watch_rooms").child(roomCode).get().await()
                }

                if (snapshot.exists() && snapshot.child("status").value == "active") {
                    val dbPasscode = snapshot.child("passcode").value as? String
                    if (dbPasscode == passcodeEntered) {
                        WatchTogetherManager.startRoomSession(roomCode, passcodeEntered, creator = false)
                        Toast.makeText(context, "Joined Room $roomCode! Waiting for host to select drama...", Toast.LENGTH_LONG).show()
                        activity?.navigate(R.id.global_to_navigation_home)
                    } else {
                        Toast.makeText(context, "Incorrect passcode entered", Toast.LENGTH_SHORT).show()
                    }
                } else {
                    Toast.makeText(context, "Room not found or is inactive", Toast.LENGTH_SHORT).show()
                }
            } catch (e: Exception) {
                e.printStackTrace()
                Toast.makeText(context, "Error joining room: ${e.message}", Toast.LENGTH_SHORT).show()
            } finally {
                binding.wtBtnJoinRoom.isEnabled = true
                binding.wtBtnJoinRoom.text = "Join Room"
            }
        }
    }

    data class RoomCreateResponse(
        val success: Boolean,
        val roomId: String?,
        val creatorUid: String?
    )
}
