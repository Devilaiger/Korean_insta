package com.seoulentertainment.app.ui.premium

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.seoulentertainment.app.databinding.ActivityUnlockHistoryBinding
import com.seoulentertainment.app.databinding.ItemUnlockHistoryBinding
import com.seoulentertainment.app.utils.ImageLoader.loadImage
import com.seoulentertainment.app.utils.premium.PremiumManager
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.TimeZone

class UnlockHistoryActivity : AppCompatActivity() {

    private lateinit var binding: ActivityUnlockHistoryBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityUnlockHistoryBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.backBtn.setOnClickListener {
            finish()
        }

        binding.historyRecyclerView.layoutManager = LinearLayoutManager(this)

        loadHistory()
    }

    private fun loadHistory() {
        binding.progressBar.visibility = View.VISIBLE
        binding.emptyStateLayout.visibility = View.GONE

        lifecycleScope.launch {
            try {
                val historyList = PremiumManager.fetchUnlockHistory()
                binding.progressBar.visibility = View.GONE
                
                if (historyList.isEmpty()) {
                    binding.emptyStateTitle.text = "No unlocked titles yet"
                    binding.emptyStateDesc.text = "Your credit history will appear here."
                    binding.emptyStateLayout.visibility = View.VISIBLE
                } else {
                    binding.historyRecyclerView.adapter = HistoryAdapter(historyList)
                }
            } catch (e: Exception) {
                e.printStackTrace()
                binding.progressBar.visibility = View.GONE
                binding.emptyStateTitle.text = "Failed to load history"
                binding.emptyStateDesc.text = e.message ?: "An unknown error occurred"
                binding.emptyStateLayout.visibility = View.VISIBLE
                Toast.makeText(this@UnlockHistoryActivity, "Failed to load history: ${e.message}", Toast.LENGTH_LONG).show()
            }
        }
    }

    private class HistoryViewHolder(val binding: ItemUnlockHistoryBinding) : RecyclerView.ViewHolder(binding.root)

    private inner class HistoryAdapter(private val list: List<PremiumManager.UnlockHistoryItem>) : RecyclerView.Adapter<HistoryViewHolder>() {

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): HistoryViewHolder {
            val layoutInflater = LayoutInflater.from(parent.context)
            val itemBinding = ItemUnlockHistoryBinding.inflate(layoutInflater, parent, false)
            return HistoryViewHolder(itemBinding)
        }

        override fun onBindViewHolder(holder: HistoryViewHolder, position: Int) {
            val item = list[position]
            holder.binding.showTitle.text = item.titleName
            
            // Details: TvType + credit consumption info
            val typeText = if (item.tvType.equals("movie", ignoreCase = true)) "Movie" else "TV Series"
            holder.binding.showDetails.text = "$typeText • 1 Credit"

            // Load poster image
            if (!item.poster_url.isNullOrEmpty()) {
                holder.binding.showPoster.loadImage(item.poster_url)
            } else {
                holder.binding.showPoster.setImageDrawable(null) // Fallback or clear
            }

            // Format unlock date/time
            holder.binding.unlockDate.text = "Unlocked on: ${formatUnlockDate(item.unlockedAt)}"
        }

        override fun getItemCount(): Int = list.size

        private fun formatUnlockDate(isoString: String?): String {
            if (isoString.isNullOrEmpty()) return "Unknown Date"
            return try {
                val sdfInput = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", Locale.US).apply {
                    timeZone = TimeZone.getTimeZone("UTC")
                }
                val date = sdfInput.parse(isoString) ?: SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", Locale.US).apply {
                    timeZone = TimeZone.getTimeZone("UTC")
                }.parse(isoString) ?: return isoString

                val sdfOutput = SimpleDateFormat("MMM dd, yyyy • hh:mm a", Locale.getDefault())
                sdfOutput.format(date)
            } catch (e: Exception) {
                isoString
            }
        }
    }
}
