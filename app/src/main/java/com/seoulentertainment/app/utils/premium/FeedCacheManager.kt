package com.seoulentertainment.app.utils.premium

import android.content.Context
import com.seoulentertainment.app.ui.insta.InstaFragment.InstaFeedItem
import org.json.JSONArray
import org.json.JSONObject

object FeedCacheManager {
    private const val PREF_NAME = "insta_feed_cache"
    private const val KEY_FEED_JSON = "cached_feed_json"
    private const val KEY_CACHE_TIME = "cache_timestamp"
    private const val CACHE_EXPIRY_MS = 3 * 60 * 60 * 1000L // 3 hours

    fun saveFeed(context: Context, items: List<InstaFeedItem>) {
        try {
            val jsonArray = JSONArray()
            for (item in items) {
                val obj = JSONObject().apply {
                    put("id", item.id)
                    put("username", item.username)
                    put("displayName", item.displayName)
                    put("profilePicUrl", item.profilePicUrl)
                    put("link", item.link)
                    put("url", item.url)
                    put("url1080p", item.url1080p)
                    put("caption", item.caption)
                    put("likes", item.likes)
                    put("comments", item.comments)
                    put("shares", item.shares)
                    put("views", item.views)
                    put("postType", item.postType)
                    put("itemType", item.itemType)
                    put("createdAt", item.createdAt)
                    put("isPremium", item.isPremium)
                    put("isLiked", item.isLiked)
                    put("isFollowingByMe", item.isFollowingByMe)
                }
                jsonArray.put(obj)
            }
            context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
                .edit()
                .putString(KEY_FEED_JSON, jsonArray.toString())
                .putLong(KEY_CACHE_TIME, System.currentTimeMillis())
                .apply()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun getCachedFeed(context: Context): List<InstaFeedItem> {
        val list = mutableListOf<InstaFeedItem>()
        try {
            val prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
            val jsonStr = prefs.getString(KEY_FEED_JSON, null) ?: return emptyList()
            val jsonArray = JSONArray(jsonStr)
            for (i in 0 until jsonArray.length()) {
                val obj = jsonArray.getJSONObject(i)
                list.add(
                    InstaFeedItem(
                        id = obj.getString("id"),
                        username = obj.getString("username"),
                        displayName = obj.getString("displayName"),
                        profilePicUrl = obj.getString("profilePicUrl"),
                        link = obj.getString("link"),
                        url = obj.getString("url"),
                        url1080p = obj.getString("url1080p"),
                        caption = obj.getString("caption"),
                        likes = obj.getInt("likes"),
                        comments = obj.getInt("comments"),
                        shares = obj.getInt("shares"),
                        views = obj.getInt("views"),
                        postType = obj.getString("postType"),
                        itemType = obj.getString("itemType"),
                        createdAt = obj.getString("createdAt"),
                        isPremium = obj.getBoolean("isPremium"),
                        isLiked = obj.getBoolean("isLiked"),
                        isFollowingByMe = obj.getBoolean("isFollowingByMe")
                    )
                )
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return list
    }

    fun isCacheExpired(context: Context): Boolean {
        val prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
        val cacheTime = prefs.getLong(KEY_CACHE_TIME, 0L)
        return System.currentTimeMillis() - cacheTime > CACHE_EXPIRY_MS
    }

    fun clearCache(context: Context) {
        context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
            .edit()
            .remove(KEY_FEED_JSON)
            .remove(KEY_CACHE_TIME)
            .apply()
    }
}
