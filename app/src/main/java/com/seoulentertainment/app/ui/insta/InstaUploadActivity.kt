package com.seoulentertainment.app.ui.insta

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.MediaStore
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.webkit.MimeTypeMap
import android.widget.ImageView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.seoulentertainment.app.R
import com.seoulentertainment.app.databinding.ActivityInstaUploadBinding
import com.seoulentertainment.app.databinding.ItemGalleryMediaBinding
import com.seoulentertainment.app.utils.ImageLoader.loadImage
import com.seoulentertainment.app.utils.UIHelper.getStatusBarHeight
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

class InstaUploadActivity : AppCompatActivity() {

    private lateinit var binding: ActivityInstaUploadBinding
    private var localMediaList = mutableListOf<LocalMediaItem>()
    private lateinit var galleryAdapter: GalleryAdapter
    private var selectedItem: LocalMediaItem? = null
    private var targetType = "post"

    private val requestPermissionsLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { results ->
        val hasAccess = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            results[android.Manifest.permission.READ_MEDIA_IMAGES] == true && results[android.Manifest.permission.READ_MEDIA_VIDEO] == true ||
            results[android.Manifest.permission.READ_MEDIA_VISUAL_USER_SELECTED] == true
        } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            results[android.Manifest.permission.READ_MEDIA_IMAGES] == true && results[android.Manifest.permission.READ_MEDIA_VIDEO] == true
        } else {
            results[android.Manifest.permission.READ_EXTERNAL_STORAGE] == true
        }

        if (hasAccess) {
            loadLocalMedia()
        } else {
            Toast.makeText(this, "Permissions are required to display gallery media.", Toast.LENGTH_LONG).show()
            finish()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityInstaUploadBinding.inflate(layoutInflater)
        setContentView(binding.root)

        targetType = intent.getStringExtra("target_type") ?: "post"

        // Status bar padding
        val topBar = binding.uploadTopBar
        val statusBarHeight = getStatusBarHeight()
        topBar.setPadding(
            topBar.paddingLeft,
            statusBarHeight,
            topBar.paddingRight,
            topBar.paddingBottom
        )

        binding.uploadBtnBack.setOnClickListener {
            finish()
        }

        binding.uploadBtnNext.setOnClickListener {
            proceedToEditor()
        }

        // Setup tabs colors and title updates
        val textColorVal = getThemeColor(R.attr.textColor)
        val grayTextColorVal = getThemeColor(R.attr.grayTextColor)

        binding.tabPost.setOnClickListener {
            targetType = "post"
            binding.tabPost.setTextColor(textColorVal)
            binding.tabReel.setTextColor(grayTextColorVal)
            binding.uploadTitle.text = "New Post"
        }

        binding.tabReel.setOnClickListener {
            targetType = "reel"
            binding.tabReel.setTextColor(textColorVal)
            binding.tabPost.setTextColor(grayTextColorVal)
            binding.uploadTitle.text = "New Reel"
        }

        if (targetType == "story") {
            binding.uploadTabsContainer.visibility = View.GONE
            binding.uploadTitle.text = "New Story"
        }

        // Setup Gallery Recycler
        galleryAdapter = GalleryAdapter()
        binding.uploadGalleryRecycler.layoutManager = GridLayoutManager(this, 4)
        binding.uploadGalleryRecycler.adapter = galleryAdapter

        checkAndRequestPermissions()
    }

    private fun getThemeColor(attrId: Int): Int {
        val typedValue = android.util.TypedValue()
        theme.resolveAttribute(attrId, typedValue, true)
        return typedValue.data
    }

    private fun checkAndRequestPermissions() {
        val permissions = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            arrayOf(
                android.Manifest.permission.READ_MEDIA_IMAGES,
                android.Manifest.permission.READ_MEDIA_VIDEO,
                android.Manifest.permission.READ_MEDIA_VISUAL_USER_SELECTED
            )
        } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            arrayOf(
                android.Manifest.permission.READ_MEDIA_IMAGES,
                android.Manifest.permission.READ_MEDIA_VIDEO
            )
        } else {
            arrayOf(android.Manifest.permission.READ_EXTERNAL_STORAGE)
        }

        val hasAccess = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            ContextCompat.checkSelfPermission(this, android.Manifest.permission.READ_MEDIA_IMAGES) == android.content.pm.PackageManager.PERMISSION_GRANTED &&
            ContextCompat.checkSelfPermission(this, android.Manifest.permission.READ_MEDIA_VIDEO) == android.content.pm.PackageManager.PERMISSION_GRANTED ||
            ContextCompat.checkSelfPermission(this, android.Manifest.permission.READ_MEDIA_VISUAL_USER_SELECTED) == android.content.pm.PackageManager.PERMISSION_GRANTED
        } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(this, android.Manifest.permission.READ_MEDIA_IMAGES) == android.content.pm.PackageManager.PERMISSION_GRANTED &&
            ContextCompat.checkSelfPermission(this, android.Manifest.permission.READ_MEDIA_VIDEO) == android.content.pm.PackageManager.PERMISSION_GRANTED
        } else {
            ContextCompat.checkSelfPermission(this, android.Manifest.permission.READ_EXTERNAL_STORAGE) == android.content.pm.PackageManager.PERMISSION_GRANTED
        }

        if (hasAccess) {
            loadLocalMedia()
        } else {
            AlertDialog.Builder(this, R.style.AlertDialogCustom)
                .setTitle("Media Permission Required")
                .setMessage("This app needs access to your photos and videos to allow selecting media for your posts, stories, and reels.")
                .setPositiveButton("Grant Access") { _, _ ->
                    requestPermissionsLauncher.launch(permissions)
                }
                .setNegativeButton("Cancel") { dialog, _ ->
                    dialog.dismiss()
                    Toast.makeText(this, "Permission denied. Cannot pick media.", Toast.LENGTH_SHORT).show()
                    finish()
                }
                .setCancelable(false)
                .show()
        }
    }

    private fun loadLocalMedia() {
        lifecycleScope.launch(Dispatchers.IO) {
            val items = queryLocalMedia()
            withContext(Dispatchers.Main) {
                localMediaList.clear()
                localMediaList.addAll(items)
                galleryAdapter.notifyDataSetChanged()

                if (localMediaList.isNotEmpty()) {
                    selectMediaItem(localMediaList[0])
                }
            }
        }
    }

    private fun queryLocalMedia(): List<LocalMediaItem> {
        val items = mutableListOf<LocalMediaItem>()
        
        // 1. Query Images
        val imageProjection = arrayOf(
            MediaStore.Images.Media._ID,
            MediaStore.Images.Media.DISPLAY_NAME,
            MediaStore.Images.Media.SIZE,
            MediaStore.Images.Media.DATE_ADDED
        )
        val imageUri = MediaStore.Images.Media.EXTERNAL_CONTENT_URI
        try {
            contentResolver.query(imageUri, imageProjection, null, null, "${MediaStore.Images.Media.DATE_ADDED} DESC")?.use { cursor ->
                val idCol = cursor.getColumnIndexOrThrow(MediaStore.Images.Media._ID)
                val nameCol = cursor.getColumnIndexOrThrow(MediaStore.Images.Media.DISPLAY_NAME)
                val sizeCol = cursor.getColumnIndexOrThrow(MediaStore.Images.Media.SIZE)
                val dateCol = cursor.getColumnIndexOrThrow(MediaStore.Images.Media.DATE_ADDED)
                while (cursor.moveToNext()) {
                    val id = cursor.getLong(idCol)
                    val name = cursor.getString(nameCol)
                    val size = cursor.getLong(sizeCol)
                    val date = cursor.getLong(dateCol)
                    val uri = android.content.ContentUris.withAppendedId(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, id)
                    items.add(LocalMediaItem(uri, isVideo = false, name = name, size = size, dateAdded = date))
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }

        // 2. Query Videos (if not story)
        if (targetType != "story") {
            val videoProjection = arrayOf(
                MediaStore.Video.Media._ID,
                MediaStore.Video.Media.DISPLAY_NAME,
                MediaStore.Video.Media.SIZE,
                MediaStore.Video.Media.DATE_ADDED
            )
            val videoUri = MediaStore.Video.Media.EXTERNAL_CONTENT_URI
            try {
                contentResolver.query(videoUri, videoProjection, null, null, "${MediaStore.Video.Media.DATE_ADDED} DESC")?.use { cursor ->
                    val idCol = cursor.getColumnIndexOrThrow(MediaStore.Video.Media._ID)
                    val nameCol = cursor.getColumnIndexOrThrow(MediaStore.Video.Media.DISPLAY_NAME)
                    val sizeCol = cursor.getColumnIndexOrThrow(MediaStore.Video.Media.SIZE)
                    val dateCol = cursor.getColumnIndexOrThrow(MediaStore.Video.Media.DATE_ADDED)
                    while (cursor.moveToNext()) {
                        val id = cursor.getLong(idCol)
                        val name = cursor.getString(nameCol)
                        val size = cursor.getLong(sizeCol)
                        val date = cursor.getLong(dateCol)
                        val uri = android.content.ContentUris.withAppendedId(MediaStore.Video.Media.EXTERNAL_CONTENT_URI, id)
                        items.add(LocalMediaItem(uri, isVideo = true, name = name, size = size, dateAdded = date))
                    }
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }

        return items.sortedByDescending { it.dateAdded }
    }

    private fun selectMediaItem(item: LocalMediaItem) {
        selectedItem = item
        galleryAdapter.notifyDataSetChanged()

        if (item.isVideo) {
            binding.uploadPreviewImage.visibility = View.GONE
            binding.uploadPreviewVideo.visibility = View.VISIBLE
            binding.uploadPreviewVideo.setVideoURI(item.uri)
            binding.uploadPreviewVideo.setOnPreparedListener { mp ->
                mp.isLooping = true
                binding.uploadPreviewVideo.start()
            }
        } else {
            binding.uploadPreviewVideo.stopPlayback()
            binding.uploadPreviewVideo.visibility = View.GONE
            binding.uploadPreviewImage.visibility = View.VISIBLE
            binding.uploadPreviewImage.loadImage(item.uri)
        }
    }

    private fun copyUriToCache(uri: Uri): String? {
        return try {
            val extension = MimeTypeMap.getSingleton().getExtensionFromMimeType(contentResolver.getType(uri)) ?: "bin"
            val tempFile = File(cacheDir, "upload_temp_${System.currentTimeMillis()}.$extension")
            contentResolver.openInputStream(uri)?.use { input ->
                tempFile.outputStream().use { output ->
                    input.copyTo(output)
                }
            }
            tempFile.absolutePath
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    private fun proceedToEditor() {
        val item = selectedItem
        if (item == null) {
            Toast.makeText(this, "Please select an image or video first", Toast.LENGTH_SHORT).show()
            return
        }

        lifecycleScope.launch {
            binding.uploadBtnNext.isEnabled = false
            binding.uploadBtnNext.text = "Loading..."
            val cachedPath = withContext(Dispatchers.IO) {
                copyUriToCache(item.uri)
            }
            binding.uploadBtnNext.isEnabled = true
            binding.uploadBtnNext.text = "Next"

            if (cachedPath == null) {
                Toast.makeText(this@InstaUploadActivity, "Failed to load selected file", Toast.LENGTH_SHORT).show()
                return@launch
            }

            val intent = Intent(this@InstaUploadActivity, MediaEditorActivity::class.java).apply {
                putExtra("target_type", targetType)
                putExtra("source_type", "gallery")
                putExtra("media_path", cachedPath)
            }
            startActivity(intent)
        }
    }

    override fun onPause() {
        super.onPause()
        binding.uploadPreviewVideo.pause()
    }

    override fun onResume() {
        super.onResume()
        if (selectedItem?.isVideo == true) {
            binding.uploadPreviewVideo.start()
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        binding.uploadPreviewVideo.stopPlayback()
    }

    private inner class GalleryAdapter : RecyclerView.Adapter<GalleryAdapter.ViewHolder>() {
        inner class ViewHolder(val binding: ItemGalleryMediaBinding) : RecyclerView.ViewHolder(binding.root)

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
            val b = ItemGalleryMediaBinding.inflate(layoutInflater, parent, false)
            return ViewHolder(b)
        }

        override fun onBindViewHolder(holder: ViewHolder, position: Int) {
            val item = localMediaList[position]
            val b = holder.binding

            b.galleryItemImage.loadImage(item.uri)
            b.galleryItemVideoIcon.visibility = if (item.isVideo) View.VISIBLE else View.GONE
            b.galleryItemOverlay.visibility = if (selectedItem?.uri == item.uri) View.VISIBLE else View.GONE

            b.root.setOnClickListener {
                selectMediaItem(item)
            }
        }

        override fun getItemCount(): Int = localMediaList.size
    }

    data class LocalMediaItem(
        val uri: Uri,
        val isVideo: Boolean,
        val name: String,
        val size: Long,
        val dateAdded: Long
    )
}
