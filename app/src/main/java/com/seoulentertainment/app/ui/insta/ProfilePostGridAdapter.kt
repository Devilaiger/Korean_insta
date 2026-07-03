package com.seoulentertainment.app.ui.insta

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.seoulentertainment.app.R
import com.seoulentertainment.app.ui.insta.InstaFragment.InstaFeedItem
import com.seoulentertainment.app.utils.ImageLoader.loadImage

class ProfilePostGridAdapter(
    private val list: List<InstaFeedItem>,
    private val onItemClick: (InstaFeedItem) -> Unit
) : RecyclerView.Adapter<ProfilePostGridAdapter.ViewHolder>() {

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val image: ImageView = view.findViewById(R.id.grid_post_image)
        val playIcon: ImageView = view.findViewById(R.id.grid_post_play_icon)
        val premiumBadge: ImageView = view.findViewById(R.id.grid_post_premium_badge)
        val viewsText: TextView = view.findViewById(R.id.grid_post_views)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_profile_post_grid, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = list[position]
        
        if (item.url.isNotEmpty()) {
            holder.image.loadImage(item.url)
        } else {
            holder.image.setImageResource(R.drawable.default_cover)
        }

        holder.playIcon.visibility = if (item.postType == "video") View.VISIBLE else View.GONE
        holder.premiumBadge.visibility = if (item.isPremium) View.VISIBLE else View.GONE
        holder.viewsText.text = item.views.toString()

        holder.itemView.setOnClickListener {
            onItemClick(item)
        }
    }

    override fun getItemCount(): Int = list.size
}
