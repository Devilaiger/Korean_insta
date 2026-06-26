package com.seoulentertainment.app.ui.insta

import android.os.Bundle
import androidx.fragment.app.FragmentActivity
import com.google.firebase.database.*
import com.seoulentertainment.app.utils.AppContextUtils.loadResult
import java.lang.ref.WeakReference

object WatchTogetherManager {
    var activeRoomId: String? = null
    var isCreator: Boolean = false
    var passcode: String? = null
    var isPlayerActive: Boolean = false

    private var activityRef: WeakReference<FragmentActivity>? = null
    private var navigationListener: ValueEventListener? = null

    fun setActivity(activity: FragmentActivity) {
        activityRef = WeakReference(activity)
    }

    fun clearActivity() {
        activityRef = null
    }

    fun getActivity(): FragmentActivity? {
        return activityRef?.get()
    }

    fun startRoomSession(roomId: String, codePasscode: String, creator: Boolean) {
        this.activeRoomId = roomId
        this.passcode = codePasscode
        this.isCreator = creator

        val database = FirebaseDatabase.getInstance().reference.child("watch_rooms").child(roomId)

        if (!creator) {
            // Participant listens to navigation changes
            navigationListener = database.child("navigation").addValueEventListener(object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    if (!snapshot.exists()) return
                    val url = snapshot.child("url").value as? String ?: return
                    val apiName = snapshot.child("apiName").value as? String ?: return
                    val name = snapshot.child("name").value as? String ?: return
                    
                    val act = getActivity() ?: return
                    act.runOnUiThread {
                        act.loadResult(url, apiName, name)
                    }
                }

                override fun onCancelled(error: DatabaseError) {}
            })
        }
    }

    fun leaveRoom() {
        val roomId = activeRoomId
        if (roomId != null) {
            val database = FirebaseDatabase.getInstance().reference.child("watch_rooms").child(roomId)
            if (navigationListener != null) {
                database.child("navigation").removeEventListener(navigationListener!!)
                navigationListener = null
            }
        }
        activeRoomId = null
        passcode = null
        isCreator = false
        isPlayerActive = false
    }

    fun updateNavigation(url: String, apiName: String, name: String) {
        val roomId = activeRoomId ?: return
        if (!isCreator) return

        val database = FirebaseDatabase.getInstance().reference.child("watch_rooms").child(roomId)
        val navData = mapOf(
            "url" to url,
            "apiName" to apiName,
            "name" to name,
            "updatedAt" to System.currentTimeMillis()
        )
        database.child("navigation").setValue(navData)
    }
}
