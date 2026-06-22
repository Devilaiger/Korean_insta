package com.seoulentertainment.app.ui.download

import android.app.Activity
import android.app.Dialog
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION
import android.os.Build
import android.text.format.Formatter.formatShortFileSize
import android.view.View
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.StringRes
import androidx.core.view.isGone
import androidx.core.view.isVisible
import androidx.core.widget.doOnTextChanged
import androidx.fragment.app.activityViewModels
import com.seoulentertainment.app.CommonActivity.showToast
import com.seoulentertainment.app.R
import com.seoulentertainment.app.databinding.FragmentDownloadsBinding
import com.seoulentertainment.app.databinding.StreamInputBinding
import com.seoulentertainment.app.isEpisodeBased
import com.seoulentertainment.app.mvvm.Resource
import com.seoulentertainment.app.mvvm.safe
import com.seoulentertainment.app.mvvm.observe
import com.seoulentertainment.app.mvvm.observeNullable
import com.seoulentertainment.app.ui.BaseFragment
import com.seoulentertainment.app.ui.download.DownloadButtonSetup.handleDownloadClick
import com.seoulentertainment.app.ui.download.queue.DownloadQueueViewModel
import com.seoulentertainment.app.ui.player.BasicLink
import com.seoulentertainment.app.ui.player.GeneratorPlayer
import com.seoulentertainment.app.ui.player.LinkGenerator
import com.seoulentertainment.app.ui.player.OfflinePlaybackHelper.playUri
import com.seoulentertainment.app.ui.download.queue.DownloadQueueAdapter
import com.seoulentertainment.app.ui.download.queue.DragAndDropTouchHelper
import com.seoulentertainment.app.ui.result.FOCUS_SELF
import com.seoulentertainment.app.ui.result.setLinearListLayout
import com.seoulentertainment.app.ui.settings.Globals.EMULATOR
import com.seoulentertainment.app.ui.settings.Globals.TV
import com.seoulentertainment.app.ui.settings.Globals.isLandscape
import com.seoulentertainment.app.ui.settings.Globals.isLayout
import com.seoulentertainment.app.utils.AppContextUtils.loadResult
import com.seoulentertainment.app.utils.BackPressedCallbackHelper.attachBackPressedCallback
import com.seoulentertainment.app.utils.BackPressedCallbackHelper.detachBackPressedCallback
import com.seoulentertainment.app.utils.DOWNLOAD_EPISODE_CACHE
import com.seoulentertainment.app.utils.DataStore.getFolderName
import com.seoulentertainment.app.utils.UIHelper.dismissSafe
import com.seoulentertainment.app.utils.UIHelper.fixSystemBarsPadding
import com.seoulentertainment.app.utils.UIHelper.hideKeyboard
import com.seoulentertainment.app.utils.UIHelper.navigate
import com.seoulentertainment.app.utils.UIHelper.setAppBarNoScrollFlagsOnTV
import java.net.URI

const val DOWNLOAD_NAVIGATE_TO = "downloadpage"

class DownloadFragment : BaseFragment<FragmentDownloadsBinding>(
    BaseFragment.BindingCreator.Inflate(FragmentDownloadsBinding::inflate)
) {

    private val downloadViewModel: DownloadViewModel by activityViewModels()
    private val downloadQueueViewModel: DownloadQueueViewModel by activityViewModels()

    private var downloadingAdapter: DownloadQueueAdapter? = null
    private var drawerQueueAdapter: DownloadQueueAdapter? = null

    override fun onDestroyView() {
        activity?.detachBackPressedCallback("Downloads")
        activity?.detachBackPressedCallback("DownloadsQueueDrawer")
        super.onDestroyView()
    }

    override fun fixLayout(view: View) {
        fixSystemBarsPadding(
            view,
            padBottom = isLandscape(),
            padLeft = isLayout(TV or EMULATOR)
        )
    }

    override fun onBindingCreated(binding: FragmentDownloadsBinding) {
        hideKeyboard()
        binding.downloadAppbar.setAppBarNoScrollFlagsOnTV()
        binding.downloadDeleteAppbar.setAppBarNoScrollFlagsOnTV()

        // Hamburger Menu click listener
        binding.downloadMenuHamburger.setOnClickListener {
            toggleDropdown()
        }

        // Dropdown clicks
        binding.dropdownOverlay.setOnClickListener {
            hideDropdown()
        }

        binding.menuDownloadQueue.setOnClickListener {
            hideDropdown()
            openQueueDrawer()
        }

        binding.menuNetworkStream.setOnClickListener {
            hideDropdown()
            showStreamInputDialog(it.context)
        }

        // Drawer clicks
        binding.queueDrawerBackBtn.setOnClickListener {
            closeQueueDrawer()
        }

        binding.queueDrawerOverlay.setOnClickListener {
            closeQueueDrawer()
        }

        observe(downloadViewModel.headerCards) { cards ->
            when (cards) {
                is Resource.Success -> {
                    (binding.downloadList.adapter as? DownloadAdapter)?.submitList(cards.value)
                    binding.textNoDownloads.isVisible = cards.value.isEmpty()
                    binding.downloadLoading.isVisible = false
                    binding.downloadList.isVisible = true
                }

                is Resource.Loading -> {
                    binding.downloadList.isVisible = false
                    binding.downloadLoading.isVisible = true
                }

                is Resource.Failure -> {
                    binding.downloadList.isVisible = true
                    binding.downloadLoading.isVisible = false
                }
            }
        }

        observe(downloadViewModel.availableBytes) {
            updateStorageInfoCombined()
        }
        observe(downloadViewModel.usedBytes) {
            updateStorageInfoCombined()
        }
        observe(downloadViewModel.downloadBytes) {
            updateStorageInfoCombined()
        }

        observe(downloadQueueViewModel.childCards) { cards ->
            val size = cards.queue.size
            val baseText = "Download Queue"
            binding.queueDrawerTitle.text = if (size > 0) {
                "$baseText ($size)"
            } else {
                baseText
            }

            // Bind to active downloading list
            val hasActive = cards.currentDownloads.isNotEmpty()
            binding.downloadingSectionLayout.isVisible = hasActive
            if (hasActive) {
                downloadingAdapter?.submitFilteredQueue(cards.currentDownloads, cards.queue, showActive = true, showQueue = false)
            }

            // Bind to queue drawer list
            val hasQueue = cards.queue.isNotEmpty()
            binding.queueDrawerList.isVisible = hasQueue
            binding.textNoQueue.isVisible = !hasQueue
            drawerQueueAdapter?.submitFilteredQueue(cards.currentDownloads, cards.queue, showActive = false, showQueue = true)
        }

        observe(downloadViewModel.selectedBytes) {
            updateDeleteButton(downloadViewModel.selectedItemIds.value?.count() ?: 0, it)
        }

        binding.apply {
            btnDelete.setOnClickListener { view ->
                downloadViewModel.handleMultiDelete(view.context ?: return@setOnClickListener)
            }

            btnCancel.setOnClickListener {
                downloadViewModel.cancelSelection()
            }

            btnToggleAll.setOnClickListener {
                val allSelected = downloadViewModel.isAllHeadersSelected()
                if (allSelected) {
                    downloadViewModel.clearSelectedItems()
                } else {
                    downloadViewModel.selectAllHeaders()
                }
            }
        }

        observeNullable(downloadViewModel.selectedItemIds) { selection ->
            val isMultiDeleteState = selection != null
            val adapter = binding.downloadList.adapter as? DownloadAdapter
            adapter?.setIsMultiDeleteState(isMultiDeleteState)
            binding.downloadDeleteAppbar.isVisible = isMultiDeleteState
            binding.downloadAppbar.isGone = isMultiDeleteState

            if (selection == null) {
                activity?.detachBackPressedCallback("Downloads")
                return@observeNullable
            }
            activity?.attachBackPressedCallback("Downloads") {
                downloadViewModel.cancelSelection()
            }
            updateDeleteButton(selection.count(), downloadViewModel.selectedBytes.value ?: 0L)

            binding.btnDelete.isVisible = selection.isNotEmpty()
            binding.selectItemsText.isVisible = selection.isEmpty()

            val allSelected = downloadViewModel.isAllHeadersSelected()
            if (allSelected) {
                binding.btnToggleAll.setText(R.string.deselect_all)
            } else binding.btnToggleAll.setText(R.string.select_all)
        }

        val adapter = DownloadAdapter(
            { click -> handleItemClick(click) },
            { click ->
                if (click.action == DOWNLOAD_ACTION_DELETE_FILE) {
                    context?.let { ctx ->
                        downloadViewModel.handleSingleDelete(ctx, click.data.id)
                    }
                } else handleDownloadClick(click)
            },
            { itemId, isChecked ->
                if (isChecked) {
                    downloadViewModel.addSelected(itemId)
                } else downloadViewModel.removeSelected(itemId)
            }
        )

        binding.downloadList.apply {
            setHasFixedSize(true)
            setItemViewCacheSize(20)
            this.adapter = adapter
            setLinearListLayout(
                isHorizontal = false,
                nextRight = FOCUS_SELF,
            )
        }

        // Active Downloading List
        val downloadingAdapter = DownloadQueueAdapter(this)
        this.downloadingAdapter = downloadingAdapter
        binding.downloadingList.apply {
            setHasFixedSize(true)
            this.adapter = downloadingAdapter
            setLinearListLayout(
                isHorizontal = false,
                nextRight = FOCUS_SELF,
            )
        }

        // Drawer Queue List
        val drawerQueueAdapter = DownloadQueueAdapter(this)
        this.drawerQueueAdapter = drawerQueueAdapter
        binding.queueDrawerList.apply {
            setHasFixedSize(true)
            this.adapter = drawerQueueAdapter
            setLinearListLayout(
                isHorizontal = false,
                nextRight = FOCUS_SELF,
            )
            val helper = DragAndDropTouchHelper(drawerQueueAdapter)
            helper.attachToRecyclerView(this)
        }

        binding.apply {
            openLocalVideoButton.apply {
                isGone = isLayout(TV)
                setOnClickListener { openLocalVideo() }
            }
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            binding.downloadNestedScrollView.setOnScrollChangeListener { _, _, scrollY, _, oldScrollY ->
                handleScroll(scrollY - oldScrollY)
            }
        }

        context?.let { downloadViewModel.updateHeaderList(it) }
    }

    private fun toggleDropdown() {
        val dropdown = binding?.dropdownOverlay ?: return
        if (dropdown.isVisible) {
            hideDropdown()
        } else {
            showDropdown()
        }
    }

    private fun showDropdown() {
        val dropdown = binding?.dropdownOverlay ?: return
        val card = binding?.dropdownCard ?: return

        dropdown.visibility = View.VISIBLE
        card.alpha = 0f
        card.translationY = -20f
        card.animate()
            .alpha(1f)
            .translationY(0f)
            .setDuration(200)
            .start()
    }

    private fun hideDropdown() {
        val dropdown = binding?.dropdownOverlay ?: return
        val card = binding?.dropdownCard ?: return

        card.animate()
            .alpha(0f)
            .translationY(-20f)
            .setDuration(150)
            .withEndAction {
                dropdown.visibility = View.GONE
            }
            .start()
    }

    private fun openQueueDrawer() {
        val drawer = binding?.queueDrawerContent ?: return
        val overlay = binding?.queueDrawerOverlay ?: return

        hideKeyboard()
        overlay.visibility = View.VISIBLE
        binding?.openLocalVideoButton?.isGone = true

        val screenWidth = resources.displayMetrics.widthPixels
        val drawerWidth = (screenWidth * 0.8f).toInt()
        drawer.layoutParams.width = drawerWidth
        drawer.requestLayout()

        drawer.translationX = drawerWidth.toFloat()
        drawer.animate()
            .translationX(0f)
            .setDuration(300)
            .start()

        activity?.attachBackPressedCallback("DownloadsQueueDrawer") {
            closeQueueDrawer()
        }
    }

    private fun closeQueueDrawer() {
        val drawer = binding?.queueDrawerContent ?: return
        val overlay = binding?.queueDrawerOverlay ?: return

        val screenWidth = resources.displayMetrics.widthPixels
        val drawerWidth = (screenWidth * 0.8f).toInt()

        drawer.animate()
            .translationX(drawerWidth.toFloat())
            .setDuration(250)
            .withEndAction {
                overlay.visibility = View.GONE
                binding?.openLocalVideoButton?.isGone = isLayout(TV)
                activity?.detachBackPressedCallback("DownloadsQueueDrawer")
            }
            .start()
    }

    private fun updateStorageInfoCombined() {
        val binding = binding ?: return
        val context = binding.root.context
        val used = downloadViewModel.usedBytes.value ?: 0L
        val app = downloadViewModel.downloadBytes.value ?: 0L
        val free = downloadViewModel.availableBytes.value ?: 0L

        val usedStr = formatShortFileSize(context, used)
        val appStr = formatShortFileSize(context, app)
        val freeStr = formatShortFileSize(context, free)

        binding.downloadStorageInfo.text = "Used $usedStr  •  App $appStr  •  Free $freeStr"
    }

    private fun handleItemClick(click: DownloadHeaderClickEvent) {
        when (click.action) {
            DOWNLOAD_ACTION_GO_TO_CHILD -> {
                if (click.data.type.isEpisodeBased()) {
                    val folder =
                        getFolderName(DOWNLOAD_EPISODE_CACHE, click.data.id.toString())
                    activity?.navigate(
                        R.id.action_navigation_downloads_to_navigation_download_child,
                        DownloadChildFragment.newInstance(click.data.name, folder)
                    )
                }
            }

            DOWNLOAD_ACTION_LOAD_RESULT -> {
                activity?.loadResult(click.data.url, click.data.apiName, click.data.name)
            }
        }
    }

    private fun updateDeleteButton(count: Int, selectedBytes: Long) {
        val formattedSize = formatShortFileSize(context, selectedBytes)
        binding?.btnDelete?.text =
            getString(R.string.delete_format).format(count, formattedSize)
    }

    private fun openLocalVideo() {
        val intent = Intent()
            .setAction(Intent.ACTION_GET_CONTENT)
            .setType("video/*")
            .addCategory(Intent.CATEGORY_OPENABLE)
            .addFlags(FLAG_GRANT_READ_URI_PERMISSION) // Request temporary access
        safe {
            videoResultLauncher.launch(
                Intent.createChooser(
                    intent,
                    getString(R.string.open_local_video)
                )
            )
        }
    }

    private fun showStreamInputDialog(context: Context) {
        val dialog = Dialog(context, R.style.AlertDialogCustom)
        val binding = StreamInputBinding.inflate(dialog.layoutInflater)
        dialog.setContentView(binding.root)
        dialog.show()

        var preventAutoSwitching = false
        binding.hlsSwitch.setOnClickListener { preventAutoSwitching = true }

        binding.streamReferer.doOnTextChanged { text, _, _, _ ->
            if (!preventAutoSwitching) activateSwitchOnHls(text?.toString(), binding)
        }

        (activity?.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager)?.primaryClip?.getItemAt(
            0
        )?.text?.toString()?.let { copy ->
            val fixedText = copy.trim()
            binding.streamUrl.setText(fixedText)
            activateSwitchOnHls(fixedText, binding)
        }

        binding.applyBtt.setOnClickListener {
            val url = binding.streamUrl.text?.toString()
            if (url.isNullOrEmpty()) {
                showToast(R.string.error_invalid_url, Toast.LENGTH_SHORT)
            } else {
                val referer = binding.streamReferer.text?.toString()
                activity?.navigate(
                    R.id.global_to_navigation_player,
                    GeneratorPlayer.newInstance(
                        LinkGenerator(
                            listOf(BasicLink(url)),
                            extract = true,
                            refererUrl = referer,
                            id = url.hashCode()
                        ), 0
                    )
                )
                dialog.dismissSafe(activity)
            }
        }

        binding.cancelBtt.setOnClickListener {
            dialog.dismissSafe(activity)
        }
    }

    private fun activateSwitchOnHls(text: String?, binding: StreamInputBinding) {
        binding.hlsSwitch.isChecked = safe {
            URI(text).path?.substringAfterLast(".")?.contains("m3u")
        } == true
    }

    private fun handleScroll(dy: Int) {
        // No stream button to shrink/extend anymore
    }

    // Open local video from files using content provider x safeFile
    private val videoResultLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode != Activity.RESULT_OK) return@registerForActivityResult
        val selectedVideoUri = result.data?.data ?: return@registerForActivityResult
        playUri(activity ?: return@registerForActivityResult, selectedVideoUri)
    }
}
