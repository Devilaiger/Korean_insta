package com.seoulentertainment.app.ui.insta

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.seoulentertainment.app.R
import com.seoulentertainment.app.app
import com.seoulentertainment.app.databinding.ActivityFollowListBinding
import com.seoulentertainment.app.databinding.ItemInstaUserBinding
import com.seoulentertainment.app.utils.DataStoreHelper
import com.seoulentertainment.app.utils.ImageLoader.loadImage
import com.seoulentertainment.app.utils.UIHelper.getStatusBarHeight
import com.seoulentertainment.app.utils.premium.FirebaseManager
import com.seoulentertainment.app.utils.premium.PremiumManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONObject

import com.seoulentertainment.app.CommonActivity.loadThemes

class FollowListActivity : AppCompatActivity() {

    private lateinit var binding: ActivityFollowListBinding
    private var username: String = ""
    private var isFollowers: Boolean = true
    private val userList = mutableListOf<FollowUserItem>()
    private lateinit var adapter: FollowListAdapter

    data class FollowUserItem(
        val username: String,
        val displayName: String,
        val profilePicUrl: String,
        val bio: String,
        var isFollowingByMe: Boolean
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        loadThemes(this)
        super.onCreate(savedInstanceState)
        binding = ActivityFollowListBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Apply screen padding (status bar inset top padding)
        val appBar = binding.followListAppbar
        val statusBarHeight = getStatusBarHeight()
        appBar.setPadding(
            appBar.paddingLeft,
            statusBarHeight,
            appBar.paddingRight,
            appBar.paddingBottom
        )

        username = intent.getStringExtra("username") ?: ""
        isFollowers = intent.getBooleanExtra("isFollowers", true)

        if (username.isEmpty()) {
            Toast.makeText(this, "User not specified", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        binding.followListToolbar.title = if (isFollowers) "Followers" else "Following"
        binding.followListToolbar.setNavigationOnClickListener {
            finish()
        }

        setupRecyclerView()
        loadFollowList()
    }

    private fun setupRecyclerView() {
        adapter = FollowListAdapter()
        binding.followListRecycler.layoutManager = LinearLayoutManager(this)
        binding.followListRecycler.adapter = adapter
    }

    private fun loadFollowList() {
        lifecycleScope.launch {
            try {
                val token = FirebaseManager.getJwtToken() ?: return@launch
                val path = if (isFollowers) {
                    "/user/followers?username=${android.net.Uri.encode(username)}"
                } else {
                    "/user/following?username=${android.net.Uri.encode(username)}"
                }
                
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
                    userList.clear()
                    if (array != null) {
                        for (i in 0 until array.length()) {
                            val obj = array.getJSONObject(i)
                            userList.add(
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
                    binding.followListEmpty.visibility = if (userList.isEmpty()) View.VISIBLE else View.GONE
                    binding.followListEmpty.text = if (isFollowers) "No followers yet" else "Not following anyone yet"
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    private fun toggleFollow(user: FollowUserItem, position: Int) {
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
                    adapter.notifyItemChanged(position)
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    private inner class FollowListAdapter : RecyclerView.Adapter<FollowListAdapter.ViewHolder>() {

        inner class ViewHolder(val binding: ItemInstaUserBinding) : RecyclerView.ViewHolder(binding.root)

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
            val b = ItemInstaUserBinding.inflate(LayoutInflater.from(parent.context), parent, false)
            return ViewHolder(b)
        }

        override fun onBindViewHolder(holder: ViewHolder, position: Int) {
            val user = userList[position]
            val b = holder.binding

            b.userDisplayName.text = if (user.displayName.isNotEmpty()) user.displayName else user.username
            b.userUsername.text = "@${user.username}"
            if (user.bio.isNotEmpty()) {
                b.userBio.text = user.bio
                b.userBio.visibility = View.VISIBLE
            } else {
                b.userBio.visibility = View.GONE
            }

            if (user.profilePicUrl.isNotEmpty()) {
                b.userProfilePic.loadImage(user.profilePicUrl)
            } else {
                b.userProfilePic.setImageResource(R.drawable.ic_outline_account_circle_24)
            }

            val currentUserObj = DataStoreHelper.accounts.firstOrNull { it.keyIndex == DataStoreHelper.selectedKeyIndex }
            val currentUsername = currentUserObj?.name ?: ""

            if (user.username == currentUsername) {
                b.userBtnFollow.visibility = View.GONE
            } else {
                b.userBtnFollow.visibility = View.VISIBLE
                b.userBtnFollow.text = if (user.isFollowingByMe) "Following" else "Follow"
                val bgTint = if (user.isFollowingByMe) R.color.iconColor else R.color.colorPrimary
                b.userBtnFollow.backgroundTintList = ContextCompat.getColorStateList(this@FollowListActivity, bgTint)
            }

            b.userBtnFollow.setOnClickListener {
                toggleFollow(user, position)
            }

            holder.itemView.setOnClickListener {
                val intent = Intent(this@FollowListActivity, UserProfileActivity::class.java).apply {
                    putExtra("username", user.username)
                }
                startActivity(intent)
            }
        }

        override fun getItemCount(): Int = userList.size
    }
}
