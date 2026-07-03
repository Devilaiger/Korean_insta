package com.seoulentertainment.app.utils.premium

import android.content.Context
import com.seoulentertainment.app.ui.insta.InstaFragment.InstaFeedItem
import java.io.DataInputStream
import java.io.DataOutputStream
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream

object FeedCacheManager {
    var pendingFocusPostId: String? = null

    private const val CACHE_FILE_NAME = "feed_cache.se"
    private const val CACHE_EXPIRY_MS = 1 * 60 * 60 * 1000L // 1 hour

    data class ProfileCacheData(
        val displayName: String,
        val profilePicUrl: String,
        val bio: String,
        val followersCount: Int,
        val followingCount: Int,
        val isFollowingByMe: Boolean,
        val posts: List<InstaFeedItem>
    )

    fun saveFeed(context: Context, items: List<InstaFeedItem>) {
        try {
            val cacheFile = File(context.cacheDir, CACHE_FILE_NAME)
            val fos = FileOutputStream(cacheFile)
            val dos = DataOutputStream(fos)

            // Write cache timestamp
            dos.writeLong(System.currentTimeMillis())
            // Write items count
            dos.writeInt(items.size)

            for (item in items) {
                writeFeedItem(dos, item)
            }

            dos.flush()
            dos.close()
            fos.close()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun getCachedFeed(context: Context): List<InstaFeedItem> {
        val list = mutableListOf<InstaFeedItem>()
        try {
            val cacheFile = File(context.cacheDir, CACHE_FILE_NAME)
            if (!cacheFile.exists()) return emptyList()

            val fis = FileInputStream(cacheFile)
            val dis = DataInputStream(fis)

            // Read cache timestamp
            val cacheTime = dis.readLong()
            val size = dis.readInt()

            for (i in 0 until size) {
                list.add(readFeedItem(dis))
            }

            dis.close()
            fis.close()
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return list
    }

    fun isCacheExpired(context: Context): Boolean {
        try {
            val cacheFile = File(context.cacheDir, CACHE_FILE_NAME)
            if (!cacheFile.exists()) return true

            val fis = FileInputStream(cacheFile)
            val dis = DataInputStream(fis)
            val cacheTime = dis.readLong()
            dis.close()
            fis.close()

            return System.currentTimeMillis() - cacheTime > CACHE_EXPIRY_MS
        } catch (e: Exception) {
            e.printStackTrace()
            return true
        }
    }

    fun clearCache(context: Context) {
        try {
            val cacheFile = File(context.cacheDir, CACHE_FILE_NAME)
            if (cacheFile.exists()) {
                cacheFile.delete()
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    // Visited profile caching
    fun saveProfileCache(
        context: Context,
        username: String,
        displayName: String,
        profilePicUrl: String,
        bio: String,
        followersCount: Int,
        followingCount: Int,
        isFollowingByMe: Boolean,
        posts: List<InstaFeedItem>
    ) {
        try {
            val cacheFile = File(context.cacheDir, "profile_cache_${username}.se")
            val fos = FileOutputStream(cacheFile)
            val dos = DataOutputStream(fos)

            dos.writeUTF(displayName)
            dos.writeUTF(profilePicUrl)
            dos.writeUTF(bio)
            dos.writeInt(followersCount)
            dos.writeInt(followingCount)
            dos.writeBoolean(isFollowingByMe)

            dos.writeInt(posts.size)
            for (post in posts) {
                writeFeedItem(dos, post)
            }

            dos.flush()
            dos.close()
            fos.close()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun getProfileCache(context: Context, username: String): ProfileCacheData? {
        try {
            val cacheFile = File(context.cacheDir, "profile_cache_${username}.se")
            if (!cacheFile.exists()) return null

            val fis = FileInputStream(cacheFile)
            val dis = DataInputStream(fis)

            val displayName = dis.readUTF()
            val profilePicUrl = dis.readUTF()
            val bio = dis.readUTF()
            val followersCount = dis.readInt()
            val followingCount = dis.readInt()
            val isFollowingByMe = dis.readBoolean()

            val postsSize = dis.readInt()
            val posts = mutableListOf<InstaFeedItem>()
            for (i in 0 until postsSize) {
                posts.add(readFeedItem(dis))
            }

            dis.close()
            fis.close()

            return ProfileCacheData(
                displayName = displayName,
                profilePicUrl = profilePicUrl,
                bio = bio,
                followersCount = followersCount,
                followingCount = followingCount,
                isFollowingByMe = isFollowingByMe,
                posts = posts
            )
        } catch (e: Exception) {
            e.printStackTrace()
            return null
        }
    }

    private fun writeFeedItem(dos: DataOutputStream, item: InstaFeedItem) {
        dos.writeUTF(item.id)
        dos.writeUTF(item.username)
        dos.writeUTF(item.displayName)
        dos.writeUTF(item.profilePicUrl)
        dos.writeUTF(item.link)
        dos.writeUTF(item.url)
        dos.writeUTF(item.url1080p)
        dos.writeUTF(item.caption)
        dos.writeInt(item.likes)
        dos.writeInt(item.comments)
        dos.writeInt(item.shares)
        dos.writeInt(item.views)
        dos.writeUTF(item.postType)
        dos.writeUTF(item.itemType)
        dos.writeUTF(item.createdAt)
        dos.writeBoolean(item.isPremium)
        dos.writeBoolean(item.isLiked)
        dos.writeBoolean(item.isFollowingByMe)
    }

    private fun readFeedItem(dis: DataInputStream): InstaFeedItem {
        return InstaFeedItem(
            id = dis.readUTF(),
            username = dis.readUTF(),
            displayName = dis.readUTF(),
            profilePicUrl = dis.readUTF(),
            link = dis.readUTF(),
            url = dis.readUTF(),
            url1080p = dis.readUTF(),
            caption = dis.readUTF(),
            likes = dis.readInt(),
            comments = dis.readInt(),
            shares = dis.readInt(),
            views = dis.readInt(),
            postType = dis.readUTF(),
            itemType = dis.readUTF(),
            createdAt = dis.readUTF(),
            isPremium = dis.readBoolean(),
            isLiked = dis.readBoolean(),
            isFollowingByMe = dis.readBoolean()
        )
    }
}
