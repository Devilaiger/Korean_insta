package com.seoulentertainment.app.ui.insta

import android.content.Intent
import android.os.Bundle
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
import com.seoulentertainment.app.databinding.ActivityInstaSearchBinding
import com.seoulentertainment.app.databinding.ItemInstaUserBinding
import com.seoulentertainment.app.utils.ImageLoader.loadImage
import com.seoulentertainment.app.utils.premium.FirebaseManager
import com.seoulentertainment.app.utils.premium.PremiumManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONObject

import com.seoulentertainment.app.utils.UIHelper.getStatusBarHeight

class InstaSearchActivity : AppCompatActivity() {

    private lateinit var binding: ActivityInstaSearchBinding
    private val searchedUsers = mutableListOf<InstaUserItem>()
    private lateinit var userAdapter: UserAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityInstaSearchBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val headerBar = binding.searchHeaderBar
        val statusBarHeight = getStatusBarHeight()
        headerBar.setPadding(
            headerBar.paddingLeft,
            statusBarHeight,
            headerBar.paddingRight,
            headerBar.paddingBottom
        )

        binding.searchBtnBack.setOnClickListener {
            finish()
        }

        binding.instaSearchResultsRecycler.layoutManager = LinearLayoutManager(this)
        userAdapter = UserAdapter(searchedUsers,
            onFollowToggle = { user, pos -> toggleFollowUser(user, pos) },
            onUserClick = { user ->
                val intent = Intent(this, UserProfileActivity::class.java).apply {
                    putExtra("username", user.username)
                }
                startActivity(intent)
            }
        )
        binding.instaSearchResultsRecycler.adapter = userAdapter

        binding.instaSearchInput.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == android.view.inputmethod.EditorInfo.IME_ACTION_SEARCH ||
                actionId == android.view.inputmethod.EditorInfo.IME_ACTION_DONE ||
                actionId == android.view.inputmethod.EditorInfo.IME_NULL
            ) {
                val query = binding.instaSearchInput.text?.toString()?.trim() ?: ""
                if (query.isNotEmpty()) {
                    performSearch(query)
                } else {
                    Toast.makeText(this, "Please enter a search query", Toast.LENGTH_SHORT).show()
                }
                true
            } else {
                false
            }
        }
    }

    private fun performSearch(query: String) {
        lifecycleScope.launch {
            try {
                val token = FirebaseManager.getJwtToken()
                if (token == null) return@launch

                val (isSuccessful, responseText) = withContext(Dispatchers.IO) {
                    val resp = app.get(
                        url = "${PremiumManager.WORKER_BASE_URL}/user/search?query=${android.net.Uri.encode(query)}",
                        headers = mapOf("Authorization" to "Bearer $token")
                    )
                    resp.isSuccessful to if (resp.isSuccessful) resp.text else null
                }

                if (isSuccessful && responseText != null) {
                    val jsonResponse = JSONObject(responseText)
                    val usersArray = jsonResponse.optJSONArray("users")
                    searchedUsers.clear()

                    if (usersArray != null) {
                        for (i in 0 until usersArray.length()) {
                            val obj = usersArray.getJSONObject(i)
                            searchedUsers.add(
                                InstaUserItem(
                                    username = obj.getString("username"),
                                    displayName = obj.optString("displayName", ""),
                                    profilePicUrl = obj.optString("profilePicUrl", ""),
                                    bio = obj.optString("bio", ""),
                                    isFollowingByMe = obj.optBoolean("isFollowingByMe", false)
                                )
                            )
                        }
                    }
                    userAdapter.notifyDataSetChanged()
                } else {
                    Toast.makeText(this@InstaSearchActivity, "Search failed", Toast.LENGTH_SHORT).show()
                }
            } catch (e: Exception) {
                e.printStackTrace()
                Toast.makeText(this@InstaSearchActivity, "Search error: ${e.message ?: "Network error"}", Toast.LENGTH_SHORT).show()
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
                    userAdapter.notifyItemChanged(position)
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    data class InstaUserItem(
        val username: String,
        val displayName: String,
        val profilePicUrl: String,
        val bio: String,
        var isFollowingByMe: Boolean
    )

    private inner class UserAdapter(
        private val list: List<InstaUserItem>,
        private val onFollowToggle: (InstaUserItem, Int) -> Unit,
        private val onUserClick: (InstaUserItem) -> Unit
    ) : RecyclerView.Adapter<UserAdapter.ViewHolder>() {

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

            binding.root.setOnClickListener {
                onUserClick(item)
            }
        }

        override fun getItemCount(): Int = list.size
    }
}
