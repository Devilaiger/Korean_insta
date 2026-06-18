package com.seoulentertainment.app.services

import android.Manifest
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.content.pm.ServiceInfo.FOREGROUND_SERVICE_TYPE_DATA_SYNC
import android.os.Build.VERSION.SDK_INT
import android.os.IBinder
import android.util.Log
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.app.PendingIntentCompat
import com.seoulentertainment.app.SeoulEntertainmentApp.Companion.removeKey
import com.seoulentertainment.app.MainActivity
import com.seoulentertainment.app.MainActivity.Companion.lastError
import com.seoulentertainment.app.MainActivity.Companion.setLastError
import com.seoulentertainment.app.R
import com.seoulentertainment.app.mvvm.debugAssert
import com.seoulentertainment.app.mvvm.debugWarning
import com.seoulentertainment.app.mvvm.logError
import com.seoulentertainment.app.mvvm.safe
import com.seoulentertainment.app.CommonActivity.showToast
import com.seoulentertainment.app.utils.Coroutines.main
import android.widget.Toast
import com.seoulentertainment.app.plugins.PluginManager
import com.seoulentertainment.app.utils.AppContextUtils.createNotificationChannel
import com.seoulentertainment.app.utils.Coroutines.ioSafe
import com.seoulentertainment.app.utils.UIHelper.colorFromAttribute
import com.seoulentertainment.app.utils.downloader.DownloadQueueManager
import com.seoulentertainment.app.utils.downloader.VideoDownloadManager
import com.seoulentertainment.app.utils.downloader.VideoDownloadManager.KEY_RESUME_IN_QUEUE
import com.seoulentertainment.app.utils.downloader.VideoDownloadManager.KEY_RESUME_PACKAGES
import com.seoulentertainment.app.utils.downloader.VideoDownloadManager.downloadEvent
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.takeWhile
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.flow.updateAndGet
import kotlinx.coroutines.withTimeoutOrNull
import kotlin.system.measureTimeMillis
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Duration.Companion.seconds

class DownloadQueueService : Service() {
    companion object {
        const val TAG = "DownloadQueueService"
        const val DOWNLOAD_QUEUE_CHANNEL_ID = "seoulentertainment3.download.queue"
        const val DOWNLOAD_QUEUE_CHANNEL_NAME = "Download queue service"
        const val DOWNLOAD_QUEUE_CHANNEL_DESCRIPTION = "App download queue notification."
        const val DOWNLOAD_QUEUE_NOTIFICATION_ID = 917194232 // Random unique
        @Volatile
        var isRunning = false

        fun getIntent(
            context: Context,
        ): Intent {
            return Intent(context, DownloadQueueService::class.java)
        }

        private val _downloadInstances: MutableStateFlow<List<VideoDownloadManager.EpisodeDownloadInstance>> =
            MutableStateFlow(emptyList())

        /** Flow of all active downloads, not queued. May temporarily contain completed or failed EpisodeDownloadInstances.
         * Completed or failed instances are automatically removed by the download queue service.
         *
         */
        val downloadInstances: StateFlow<List<VideoDownloadManager.EpisodeDownloadInstance>> =
            _downloadInstances

        private val totalDownloadFlow =
            downloadInstances.combine(DownloadQueueManager.queue) { instances, queue ->
                instances to queue
            }
                .combine(VideoDownloadManager.currentDownloads) { (instances, queue), currentDownloads ->
                    Triple(instances, queue, currentDownloads)
                }
    }


    private val baseNotification by lazy {
        val intent = Intent(this, MainActivity::class.java)
        val pendingIntent =
            PendingIntentCompat.getActivity(this, 0, intent, 0, false)

        val activeDownloads = resources.getQuantityString(R.plurals.downloads_active, 0).format(0)
        val activeQueue = resources.getQuantityString(R.plurals.downloads_queued, 0).format(0)

        NotificationCompat.Builder(this, DOWNLOAD_QUEUE_CHANNEL_ID)
            .setOngoing(true) // Make it persistent
            .setAutoCancel(false)
            .setColorized(false)
            .setOnlyAlertOnce(true)
            .setSilent(true)
            .setShowWhen(false)
            // If low priority then the notification might not show :(
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setColor(this.colorFromAttribute(R.attr.colorPrimary))
            .setContentText(activeDownloads)
            .setSubText(activeQueue)
            .setContentIntent(pendingIntent)
            .setSmallIcon(R.drawable.download_icon_load)
    }


    private fun updateNotification(context: Context, downloads: Int, queued: Int) {
        if (context.checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS)
            != PackageManager.PERMISSION_GRANTED
        ) return

        val activeDownloads =
            resources.getQuantityString(R.plurals.downloads_active, downloads).format(downloads)
        val activeQueue =
            resources.getQuantityString(R.plurals.downloads_queued, queued).format(queued)

        val newNotification = baseNotification
            .setContentText(activeDownloads)
            .setSubText(activeQueue)
            .build()

        safe {
            NotificationManagerCompat.from(context)
                .notify(DOWNLOAD_QUEUE_NOTIFICATION_ID, newNotification)
        }
    }

    // We always need to listen to events, even before the download is launched.
    // Stopping link loading is an event which can trigger before downloading.
    val downloadEventListener = { event: Pair<Int, VideoDownloadManager.DownloadActionType> ->
        when (event.second) {
            VideoDownloadManager.DownloadActionType.Stop -> {
                removeKey(KEY_RESUME_PACKAGES, event.first.toString())
                removeKey(KEY_RESUME_IN_QUEUE, event.first.toString())
                DownloadQueueManager.cancelDownload(event.first)
            }

            else -> {}
        }
    }

    @OptIn(ExperimentalCoroutinesApi::class, FlowPreview::class)
    override fun onCreate() {
        val context: Context = this // To make code more readable
        Log.e(TAG, "DownloadQueueService.onCreate() called! PID: ${android.os.Process.myPid()}")
        try {
            isRunning = true

            Log.e(TAG, "Creating notification channel...")
            this.createNotificationChannel(
                DOWNLOAD_QUEUE_CHANNEL_ID,
                DOWNLOAD_QUEUE_CHANNEL_NAME,
                DOWNLOAD_QUEUE_CHANNEL_DESCRIPTION
            )
            Log.e(TAG, "Building notification...")
            val notification = baseNotification.build()
            Log.e(TAG, "Calling startForeground...")
            if (SDK_INT >= 29) {
                startForeground(
                    DOWNLOAD_QUEUE_NOTIFICATION_ID,
                    notification,
                    FOREGROUND_SERVICE_TYPE_DATA_SYNC
                )
            } else {
                startForeground(DOWNLOAD_QUEUE_NOTIFICATION_ID, notification)
            }
            Log.e(TAG, "startForeground completed successfully.")

            downloadEvent += downloadEventListener

            Log.e(TAG, "Starting totalDownloadFlow collection loop...")
        } catch (t: Throwable) {
            Log.e(TAG, "CRITICAL ERROR in DownloadQueueService.onCreate()", t)
        }

        val queueJob = ioSafe {
            // Ensure this is up to date to prevent race conditions with MainActivity launches
            setLastError(context)
            // Early return, to prevent waiting for plugins in safe mode
            Log.e(TAG, "queueJob coroutine started. lastError: $lastError")
            if (lastError != null) return@ioSafe

            // Try to ensure all plugins are loaded before starting the downloader.
            // To prevent infinite stalls we use a timeout of 15 seconds, it is judged as long enough
            val timeout = 15.seconds
            val timeTaken = withTimeoutOrNull(timeout) {
                measureTimeMillis {
                    while (!(PluginManager.loadedOnlinePlugins && PluginManager.loadedLocalPlugins)) {
                        delay(100.milliseconds)
                    }
                }
            }

            debugWarning({ timeTaken == null || timeTaken > 3_000 }, {
                "Abnormally long downloader startup time of: ${timeTaken ?: timeout.inWholeMilliseconds}ms"
            })
            debugAssert({ timeTaken == null }, { "Downloader startup should not time out" })

            if (timeTaken == null) {
                Log.e(TAG, "Downloader startup timed out waiting for plugins to load.")
                main {
                    showToast(
                        R.string.download_plugins_timeout_toast,
                        Toast.LENGTH_LONG
                    )
                }
            } else {
                Log.e(TAG, "Plugins loaded successfully in ${timeTaken}ms")
            }

            totalDownloadFlow
                .debounce { (instances, queue) ->
                    // Filter away incorrect transient queue states.
                    // For example when we pop the queue and add a download instance there exists a transient state where
                    // there is no queue and no download instances (leading to an early exit)
                    if (instances.isEmpty() && queue.isEmpty()) {
                        500.milliseconds
                    } else {
                        0.milliseconds
                    }
                }
                .takeWhile { (instances, queue) ->
                    // Stop if destroyed
                    val continueLoop = isRunning
                            // Run as long as there is a queue to process
                            && (instances.isNotEmpty() || queue.isNotEmpty())
                            // Run as long as there are no app crashes
                            && lastError == null
                    Log.e(TAG, "takeWhile evaluation: continueLoop=$continueLoop (isRunning=$isRunning, instances=${instances.size}, queue=${queue.size}, lastError=$lastError)")
                    continueLoop
                }
                .collect { (_, queue, currentDownloads) ->
                    Log.e(TAG, "Flow collected. Queue size: ${queue.size}, currentDownloads size: ${currentDownloads.size}")
                    // Remove completed or failed
                    val newInstances = _downloadInstances.updateAndGet { currentInstances ->
                        currentInstances.filterNot { it.isCompleted || it.isFailed || it.isCancelled }
                    }

                    val maxDownloads = VideoDownloadManager.maxConcurrentDownloads(context)
                    val currentInstanceCount = newInstances.count {
                        val id = it.downloadQueueWrapper.id
                        VideoDownloadManager.downloadStatus[id] != VideoDownloadManager.DownloadType.IsPaused
                    }
                    Log.e(TAG, "maxDownloads: $maxDownloads, currentInstanceCount: $currentInstanceCount")

                    val newDownloads = minOf(
                        // Cannot exceed the max downloads
                        maxOf(0, maxDownloads - currentInstanceCount),
                        // Cannot start more downloads than the queue size
                        queue.size
                    )
                    Log.e(TAG, "newDownloads to start: $newDownloads")

                    // Cant start multiple downloads at once. If this is rerun it may start too many downloads.
                    if (newDownloads > 0) {
                        _downloadInstances.update { instances ->
                            Log.e(TAG, "Popping queue...")
                            val downloadInstance = DownloadQueueManager.popQueue(context)
                            if (downloadInstance != null) {
                                Log.e(TAG, "Starting download for ${downloadInstance.downloadQueueWrapper.name} (ID: ${downloadInstance.downloadQueueWrapper.id})...")
                                downloadInstance.startDownload()
                                instances + downloadInstance
                            } else {
                                Log.e(TAG, "popQueue returned null!")
                                instances
                            }
                        }
                    }

                    // The downloads actually displayed to the user with a notification
                    val runningDownloadsCount = currentDownloads.count { id ->
                        VideoDownloadManager.downloadStatus[id] != VideoDownloadManager.DownloadType.IsPaused
                    }
                    val runningNewInstancesCount = newInstances.count {
                        val id = it.downloadQueueWrapper.id
                        !currentDownloads.contains(id) && VideoDownloadManager.downloadStatus[id] != VideoDownloadManager.DownloadType.IsPaused
                    }
                    val currentVisualDownloads = runningDownloadsCount + runningNewInstancesCount
                    // Just the queue
                    val currentVisualQueue = queue.size

                    updateNotification(context, currentVisualDownloads, currentVisualQueue)
                }
        }

        // Stop self regardless of job outcome
        queueJob.invokeOnCompletion { throwable ->
            Log.e(TAG, "queueJob finished. Throwable: $throwable")
            if (throwable != null) {
                logError(throwable)
            }
            safe {
                stopSelf()
            }
        }
    }

    override fun onDestroy() {
        Log.e(TAG, "DownloadQueueService.onDestroy() called!")
        downloadEvent -= downloadEventListener
        isRunning = false
        super.onDestroy()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        return START_STICKY // We want the service restarted if its killed
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onTimeout(reason: Int) {
        stopSelf()
        Log.e(TAG, "Service stopped due to timeout: $reason")
    }

}
