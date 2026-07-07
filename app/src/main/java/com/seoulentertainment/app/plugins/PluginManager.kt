package com.seoulentertainment.app.plugins

import android.Manifest
import android.app.Activity
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.content.pm.PackageManager
import android.content.res.AssetManager
import android.content.res.Resources
import android.os.Build
import android.os.Environment
import android.util.Log
import android.widget.Toast
import androidx.annotation.WorkerThread
import androidx.core.app.ActivityCompat
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.fragment.app.FragmentActivity
import com.fasterxml.jackson.annotation.JsonProperty
import com.seoulentertainment.app.APIHolder
import com.seoulentertainment.app.APIHolder.removePluginMapping
import com.seoulentertainment.app.AllLanguagesName
import com.seoulentertainment.app.AutoDownloadMode
import com.seoulentertainment.app.SeoulEntertainmentApp.Companion.getKey
import com.seoulentertainment.app.SeoulEntertainmentApp.Companion.removeKey
import com.seoulentertainment.app.SeoulEntertainmentApp.Companion.setKey
import com.seoulentertainment.app.CommonActivity.showToast
import com.seoulentertainment.app.InternalAPI
import com.seoulentertainment.app.MainAPI
import com.seoulentertainment.app.MainAPI.Companion.settingsForProvider
import com.seoulentertainment.app.MainActivity.Companion.afterPluginsLoadedEvent
import com.seoulentertainment.app.MainActivity.Companion.lastError
import com.seoulentertainment.app.PROVIDER_STATUS_DOWN
import com.seoulentertainment.app.PROVIDER_STATUS_OK
import com.seoulentertainment.app.R
import com.seoulentertainment.app.TvType
import com.seoulentertainment.app.actions.VideoClickAction
import com.seoulentertainment.app.actions.VideoClickActionHolder
import com.seoulentertainment.app.amap
import com.seoulentertainment.app.mvvm.debugPrint
import com.seoulentertainment.app.mvvm.logError
import com.seoulentertainment.app.mvvm.safe
import com.seoulentertainment.app.plugins.RepositoryManager.ONLINE_PLUGINS_FOLDER
import com.seoulentertainment.app.plugins.RepositoryManager.PREBUILT_REPOSITORIES
import com.seoulentertainment.app.plugins.RepositoryManager.downloadPluginToFile
import com.seoulentertainment.app.plugins.RepositoryManager.getRepoPlugins
import com.seoulentertainment.app.plugins.RepositoryManager.sha256
import com.seoulentertainment.app.utils.AppContextUtils.getApiProviderLangSettings
import com.seoulentertainment.app.utils.AppUtils.parseJson
import com.seoulentertainment.app.utils.Coroutines.main
import com.seoulentertainment.app.utils.DataStore.getKey
import com.seoulentertainment.app.utils.DataStore.setKey
import com.seoulentertainment.app.utils.ExtractorApi
import com.seoulentertainment.app.utils.UIHelper.colorFromAttribute
import com.seoulentertainment.app.utils.UiText
import com.seoulentertainment.app.utils.downloader.DownloadFileManagement.sanitizeFilename
import com.seoulentertainment.app.utils.extractorApis
import com.seoulentertainment.app.utils.txt
import dalvik.system.PathClassLoader
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import java.io.File
import java.io.InputStreamReader

// Different keys for local and not since local can be removed at any time without app knowing, hence the local are getting rebuilt on every app start
const val PLUGINS_KEY = "PLUGINS_KEY"
const val PLUGINS_KEY_LOCAL = "PLUGINS_KEY_LOCAL"

const val EXTENSIONS_CHANNEL_ID = "seoulentertainment3.extensions"
const val EXTENSIONS_CHANNEL_NAME = "Extensions"
const val EXTENSIONS_CHANNEL_DESCRIPT = "Extension notification channel"

// Data class for internal storage
data class PluginData(
    @JsonProperty("internalName") val internalName: String,
    @JsonProperty("url") val url: String?,
    @JsonProperty("isOnline") val isOnline: Boolean,
    @JsonProperty("filePath") val filePath: String,
    @JsonProperty("version") val version: Int,
) {
    @WorkerThread
    fun toSitePlugin(): SitePlugin {
        return SitePlugin(
            this.filePath,
            PROVIDER_STATUS_OK,
            maxOf(1, version),
            1,
            internalName,
            internalName,
            emptyList(),
            File(this.filePath).name,
            null,
            null,
            null,
            null,
            File(this.filePath).length(),
            // No file hash for local plugins. Local plugins have no use for the hash, and it's expensive to compute.
            null
        )
    }
}

// This is used as a placeholder / not set version
const val PLUGIN_VERSION_NOT_SET = Int.MIN_VALUE

// This always updates
const val PLUGIN_VERSION_ALWAYS_UPDATE = -1

object PluginManager {
    // Prevent multiple writes at once
    val lock = Mutex()

    const val TAG = "PluginManager"

    val loadErrors = java.util.concurrent.ConcurrentHashMap<String, String>()

    private var hasCreatedNotChanel = false

    /**
     * Store data about the plugin for fetching later
     * */
    private suspend fun setPluginData(data: PluginData) {
        lock.withLock {
            if (data.isOnline) {
                val plugins = getPluginsOnline()
                plugins.forEach { existing ->
                    if (existing.internalName == data.internalName && existing.filePath != data.filePath) {
                        try {
                            val f = File(existing.filePath)
                            if (f.exists()) {
                                f.setWritable(true)
                                f.delete()
                            }
                        } catch (e: Exception) {
                            Log.e(TAG, "Failed to delete old duplicate plugin file: ${existing.filePath}", e)
                        }
                    }
                }
                val newPlugins = plugins.filter { it.internalName != data.internalName && it.filePath != data.filePath } + data
                setKey(PLUGINS_KEY, newPlugins)
            } else {
                val plugins = getPluginsLocal()
                plugins.forEach { existing ->
                    if (existing.internalName == data.internalName && existing.filePath != data.filePath) {
                        try {
                            val f = File(existing.filePath)
                            if (f.exists()) {
                                f.setWritable(true)
                                f.delete()
                            }
                        } catch (e: Exception) {
                            Log.e(TAG, "Failed to delete old duplicate local plugin file: ${existing.filePath}", e)
                        }
                    }
                }
                val newPlugins = plugins.filter { it.internalName != data.internalName && it.filePath != data.filePath } + data
                setKey(PLUGINS_KEY_LOCAL, newPlugins)
            }
        }
    }

    private suspend fun deletePluginData(data: PluginData?) {
        if (data == null) return
        lock.withLock {
            if (data.isOnline) {
                val plugins = getPluginsOnline().filter { it.url != data.url }
                setKey(PLUGINS_KEY, plugins)
            } else {
                val plugins = getPluginsLocal().filter { it.filePath != data.filePath }
                setKey(PLUGINS_KEY_LOCAL, plugins)
            }
        }
    }

    suspend fun deleteRepositoryData(repositoryPath: String) {
        lock.withLock {
            val plugins = getPluginsOnline().filter {
                !it.filePath.contains(repositoryPath)
            }
            val file = File(repositoryPath)
            safe {
                if (file.exists()) file.deleteRecursively()
            }
            setKey(PLUGINS_KEY, plugins)
        }
    }

    /**
     * Deletes all generated oat files which will force Android to recompile the dex extensions.
     * This might fix unrecoverable SIGSEGV exceptions when old oat files are loaded in a new app update.
     */
    fun deleteAllOatFiles(context: Context) {
        File("${context.filesDir}/${ONLINE_PLUGINS_FOLDER}").listFiles()?.forEach { repo ->
            repo.listFiles { file -> file.name == "oat" && file.isDirectory }?.forEach { file ->
                val success = file.deleteRecursively()
                Log.i(TAG, "Deleted oat directory: ${file.absolutePath} Success=$success")
            }
        }
    }


    fun getPluginsOnline(): Array<PluginData> {
        return getKey(PLUGINS_KEY) ?: emptyArray()
    }

    fun getPluginsLocal(): Array<PluginData> {
        return getKey(PLUGINS_KEY_LOCAL) ?: emptyArray()
    }

    private val SEOUL_ENTERTAINMENT_FOLDER =
        Environment.getExternalStorageDirectory().absolutePath + "/SeoulEntertainment/"

    private val LOCAL_PLUGINS_PATH = SEOUL_ENTERTAINMENT_FOLDER + "plugins"

    var currentlyLoading: String? = null

    // Maps filepath to plugin
    val plugins: MutableMap<String, BasePlugin> =
        LinkedHashMap<String, BasePlugin>()

    // Maps urls to plugin
    val urlPlugins: MutableMap<String, BasePlugin> =
        LinkedHashMap<String, BasePlugin>()

    private val classLoaders: MutableMap<PathClassLoader, BasePlugin> =
        HashMap<PathClassLoader, BasePlugin>()

    var loadedLocalPlugins = false
        private set

    var loadedOnlinePlugins = false
        private set

    private suspend fun maybeLoadPlugin(context: Context, file: File) {
        val name = file.name
        if (file.extension == "zip" || file.extension == "cs3") {
            loadPlugin(
                context,
                file,
                PluginData(name, null, false, file.absolutePath, PLUGIN_VERSION_NOT_SET)
            )
        } else {
            Log.i(TAG, "Skipping invalid plugin file: $file")
        }
    }


    // Helper class for updateAllOnlinePluginsAndLoadThem
    data class OnlinePluginData(
        val savedData: PluginData,
        val onlineData: Pair<String, SitePlugin>,
    ) {
        val isOutdated =
            onlineData.second.version > savedData.version || onlineData.second.version == PLUGIN_VERSION_ALWAYS_UPDATE
        val isDisabled = onlineData.second.status == PROVIDER_STATUS_DOWN

        fun validOnlineData(context: Context): Boolean {
            val isPrebuilt = savedData.filePath.replace('\\', '/').contains("Extensions/Prebuilt", ignoreCase = true)
            if (isPrebuilt) {
                return true
            }
            val mappedUrl = PREBUILT_PLUGIN_URLS[savedData.internalName]
                ?: PREBUILT_PLUGIN_URLS[savedData.internalName + "Provider"]
                ?: PREBUILT_PLUGIN_URLS[savedData.internalName.replace("Provider", "", ignoreCase = true)]
            if (mappedUrl != null) {
                return onlineData.second.url == mappedUrl
            }
            return getPluginPath(
                context,
                savedData.internalName,
                onlineData.first
            ).absolutePath == savedData.filePath
        }
    }

    // var allCurrentOutDatedPlugins: Set<OnlinePluginData> = emptySet()

    suspend fun loadSinglePlugin(context: Context, apiName: String): Boolean {
        return (getPluginsOnline().firstOrNull {
            // Most of the time the provider ends with Provider which isn't part of the api name
            it.internalName.replace("provider", "", ignoreCase = true) == apiName
        }
            ?: getPluginsLocal().firstOrNull {
                it.internalName.replace("provider", "", ignoreCase = true) == apiName
            })?.let { savedData ->
            // OnlinePluginData(savedData, onlineData)
            loadPlugin(
                context,
                File(savedData.filePath),
                savedData
            )
        } ?: false
    }

    /**
     * Needs to be run before other plugin loading because plugin loading can not be overwritten
     * 1. Gets all online data about the downloaded plugins
     * 2. If disabled do nothing
     * 3. If outdated download and load the plugin
     * 4. Else load the plugin normally
     *
     * DO NOT USE THIS IN A PLUGIN! It may case an infinite recursive loop lagging or crashing everyone's devices.
     * If you use it from a plugin, do not expect a stable jvmName, SO DO NOT USE IT!
     */
    @Suppress("FunctionName")
    @InternalAPI
    @Throws
    suspend fun ___DO_NOT_CALL_FROM_A_PLUGIN_updateAllOnlinePluginsAndLoadThem(activity: Activity) {
        assertNonRecursiveCallstack()

        // Load all plugins as fast as possible!
        ___DO_NOT_CALL_FROM_A_PLUGIN_loadAllOnlinePlugins(activity)
        afterPluginsLoadedEvent.invoke(false)

        val urls = RepositoryManager.getRepositories() + PREBUILT_REPOSITORIES

        val onlinePlugins = urls.toList().amap {
            getRepoPlugins(it.url)?.toList() ?: emptyList()
        }.flatten().distinctBy { it.second.url }

        // Iterates over all offline plugins, compares to remote repo and returns the plugins which are outdated
        val savedPlugins = activity.getKey<Array<PluginData>>(PLUGINS_KEY) ?: emptyArray()
        val excludedPlugins = setOf(
            "castletv", "castletvprovider", "casteltv", "casteltvprovider",
            "movieboxproviderin", "movieboxprovider", "movieboxin", "moviebox",
            "torrastream", "torrastreamprovider",
            "mplayer", "mplayerprovider",
            "sometv", "sometvprovider",
            "dramafiles", "dramafilesprovider",
            "pmsm", "pmsmprovider", "psms", "psmsprovider"
        )
        val outdatedPlugins = savedPlugins.filter {
            val nameLower = it.internalName.lowercase()
            val nameWithoutProviderLower = nameLower.replace("provider", "")
            !excludedPlugins.contains(nameLower) && 
            !excludedPlugins.contains(nameWithoutProviderLower)
        }.map { savedData ->
            onlinePlugins
                .filter { onlineData -> savedData.internalName == onlineData.second.internalName }
                .map { onlineData ->
                    OnlinePluginData(savedData, onlineData)
                }.filter {
                    it.validOnlineData(activity)
                }
        }.flatten().distinctBy { it.onlineData.second.url }

        debugPrint {
            "Outdated plugins: ${outdatedPlugins.filter { it.isOutdated }}"
        }

        val updatedPlugins = mutableListOf<String>()

        outdatedPlugins.amap { pluginData ->
            if (pluginData.isDisabled) {
                //updatedPlugins.add(activity.getString(R.string.single_plugin_disabled, pluginData.onlineData.second.name))
                unloadPlugin(pluginData.savedData.filePath)
            } else if (pluginData.isOutdated) {
                downloadPlugin(
                    activity,
                    pluginData.onlineData.second.url,
                    pluginData.onlineData.second.fileHash,
                    pluginData.savedData.internalName,
                    File(pluginData.savedData.filePath),
                    true
                ).let { success ->
                    if (success)
                        updatedPlugins.add(pluginData.onlineData.second.name)
                }
            }
        }

        main {
            val uitext = txt(R.string.plugins_updated, updatedPlugins.size)
            createNotification(activity, uitext, updatedPlugins)
            /*val navBadge = (activity as MainActivity).binding?.navRailView?.getOrCreateBadge(R.id.navigation_settings)
            navBadge?.isVisible = true
            navBadge?.number = 5*/
        }

        // ioSafe {
        loadedOnlinePlugins = true
        afterPluginsLoadedEvent.invoke(false)
        // }

        Log.i(TAG, "Plugin update done!")
    }

    /**
     * Automatically download plugins not yet existing on local
     * 1. Gets all online data from online plugins repo
     * 2. Fetch all not downloaded plugins
     * 3. Download them and reload plugins
     *
     * DO NOT USE THIS IN A PLUGIN! It may case an infinite recursive loop lagging or crashing everyone's devices.
     * If you use it from a plugin, do not expect a stable jvmName, SO DO NOT USE IT!
     */
    @Suppress("FunctionName")
    @InternalAPI
    @Throws
    suspend fun ___DO_NOT_CALL_FROM_A_PLUGIN_downloadNotExistingPluginsAndLoad(
        activity: Activity,
        mode: AutoDownloadMode
    ) {
        assertNonRecursiveCallstack()

        val newDownloadPlugins = mutableListOf<String>()
        val urls = RepositoryManager.getRepositories() + PREBUILT_REPOSITORIES
        val onlinePlugins = urls.toList().amap {
            getRepoPlugins(it.url)?.toList() ?: emptyList()
        }.flatten().distinctBy { it.second.url }

        val providerLang = activity.getApiProviderLangSettings()
        //Log.i(TAG, "providerLang => ${providerLang.toJson()}")

        // Iterate online repos and returns not downloaded plugins
        val notDownloadedPlugins = onlinePlugins.mapNotNull { onlineData ->
            val sitePlugin = onlineData.second
            val tvtypes = sitePlugin.tvTypes ?: listOf()



            //Don't include empty urls
            if (sitePlugin.url.isBlank()) {
                return@mapNotNull null
            }
            if (sitePlugin.repositoryUrl.isNullOrBlank()) {
                return@mapNotNull null
            }

            //Omit already existing plugins
            if (getPluginPath(activity, sitePlugin.internalName, onlineData.first).exists()) {
                Log.i(TAG, "Skip > ${sitePlugin.internalName}")
                return@mapNotNull null
            }

            //Omit non-NSFW if mode is set to NSFW only
            if (mode == AutoDownloadMode.NsfwOnly) {
                if (!tvtypes.contains(TvType.NSFW.name)) {
                    return@mapNotNull null
                }
            }
            //Omit NSFW, if disabled
            if (!settingsForProvider.enableAdult) {
                if (tvtypes.contains(TvType.NSFW.name)) {
                    return@mapNotNull null
                }
            }

            //Omit lang not selected on language setting
            if (mode == AutoDownloadMode.FilterByLang) {
                val lang = sitePlugin.language ?: return@mapNotNull null
                //If set to 'universal', don't skip any language
                if (!providerLang.contains(AllLanguagesName) && !providerLang.contains(lang)) {
                    return@mapNotNull null
                }
                //Log.i(TAG, "sitePlugin lang => $lang")
            }

            val savedData = PluginData(
                url = sitePlugin.url,
                internalName = sitePlugin.internalName,
                isOnline = true,
                filePath = "",
                version = sitePlugin.version
            )
            OnlinePluginData(savedData, onlineData)
        }
        //Log.i(TAG, "notDownloadedPlugins => ${notDownloadedPlugins.toJson()}")

        notDownloadedPlugins.amap { pluginData ->
            downloadPlugin(
                activity,
                pluginData.onlineData.second.url,
                pluginData.onlineData.second.fileHash,
                pluginData.savedData.internalName,
                pluginData.onlineData.first,
                !pluginData.isDisabled
            ).let { success ->
                if (success)
                    newDownloadPlugins.add(pluginData.onlineData.second.name)
            }
        }

        main {
            val uitext = txt(R.string.plugins_downloaded, newDownloadPlugins.size)
            createNotification(activity, uitext, newDownloadPlugins)
        }

        // ioSafe {
        afterPluginsLoadedEvent.invoke(false)
        // }

        Log.i(TAG, "Plugin download done!")
    }

    @Throws
    private fun assertNonRecursiveCallstack() {
        if (Thread.currentThread().stackTrace.any { it.methodName == "loadPlugin" }) {
            throw Error("You tried to call a function that will recursively call loadPlugin, this will cause crashes or memory leaks. Do not do this, there is better ways to implement the feature than reloading plugins. Are you sure you read the compile error or docs?")
        }
    }

    private fun getAppVersionCode(context: Context): Long {
        return try {
            val packageInfo = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                context.packageManager.getPackageInfo(context.packageName, PackageManager.PackageInfoFlags.of(0))
            } else {
                @Suppress("DEPRECATION")
                context.packageManager.getPackageInfo(context.packageName, 0)
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                packageInfo.longVersionCode
            } else {
                @Suppress("DEPRECATION")
                packageInfo.versionCode.toLong()
            }
        } catch (e: Exception) {
            -1L
        }
    }

    private fun getManifestFromZip(file: File): BasePlugin.Manifest? {
        try {
            java.util.zip.ZipFile(file).use { zip ->
                val entry = zip.getEntry("manifest.json") ?: return null
                zip.getInputStream(entry).use { stream ->
                    java.io.InputStreamReader(stream).use { reader ->
                        return parseJson<BasePlugin.Manifest>(reader.readText())
                    }
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "Failed to parse manifest from zip: ${file.name}", e)
            return null
        }
    }

    private fun getPluginPackageProblem(file: File): String? {
        return try {
            java.util.zip.ZipFile(file).use { zip ->
                when {
                    zip.getEntry("manifest.json") == null -> "missing manifest.json"
                    zip.getEntry("classes.dex") == null -> "missing classes.dex"
                    else -> null
                }
            }
        } catch (e: Exception) {
            "invalid zip: ${e.message ?: e::class.java.simpleName}"
        }
    }

    private fun getAssetPluginPackageProblem(context: Context, assetPath: String): String? {
        return try {
            context.assets.open(assetPath).use { inputStream ->
                java.util.zip.ZipInputStream(inputStream).use { zip ->
                    var hasManifest = false
                    var hasDex = false
                    var entry = zip.nextEntry
                    while (entry != null) {
                        when (entry.name) {
                            "manifest.json" -> hasManifest = true
                            "classes.dex" -> hasDex = true
                        }
                        entry = zip.nextEntry
                    }
                    when {
                        !hasManifest -> "missing manifest.json"
                        !hasDex -> "missing classes.dex"
                        else -> null
                    }
                }
            }
        } catch (e: Exception) {
            "invalid zip: ${e.message ?: e::class.java.simpleName}"
        }
    }

    private fun getManifestFromAsset(context: Context, assetPath: String): BasePlugin.Manifest? {
        try {
            context.assets.open(assetPath).use { inputStream ->
                java.util.zip.ZipInputStream(inputStream).use { zip ->
                    var entry = zip.nextEntry
                    while (entry != null) {
                        if (entry.name == "manifest.json") {
                            val reader = java.io.InputStreamReader(zip)
                            return parseJson<BasePlugin.Manifest>(reader.readText())
                        }
                        entry = zip.nextEntry
                    }
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "Failed to parse manifest from asset: $assetPath", e)
        }
        return null
    }

    fun copyPrebuiltPlugins(context: Context) {
        if (com.seoulentertainment.app.SeoulEntertainmentApp.context == null) {
            Log.w(TAG, "copyPrebuiltPlugins: SeoulEntertainmentApp.context was null! Initializing with passed context.")
            com.seoulentertainment.app.SeoulEntertainmentApp.context = context.applicationContext
        } else {
            Log.d(TAG, "copyPrebuiltPlugins: SeoulEntertainmentApp.context is not null: ${com.seoulentertainment.app.SeoulEntertainmentApp.context}")
        }
        try {
            val prefs = context.getSharedPreferences("prebuilt_plugins_pref", Context.MODE_PRIVATE)
            val lastVersion = prefs.getLong("last_version", -1)
            val currentVersion = getAppVersionCode(context)
            
            val prebuiltDir = File(context.filesDir, "Extensions/Prebuilt")
            if (!prebuiltDir.exists()) {
                prebuiltDir.mkdirs()
            }

            val assetManager = context.assets
            val files = assetManager.list("plugins") ?: emptyArray()
            
            if (files.isEmpty()) {
                Log.d(TAG, "No prebuilt plugins found in assets/plugins")
                return
            }

            val copiedFiles = mutableListOf<File>()
            val currentPlugins = (context.getKey<Array<PluginData>>(PLUGINS_KEY) ?: emptyArray()).toMutableList()
            
            for (fileName in files) {
                if (fileName.endsWith(".cs3") || fileName.endsWith(".zip")) {
                    try {
                        val outFile = File(prebuiltDir, fileName)
                        getAssetPluginPackageProblem(context, "plugins/$fileName")?.let { problem ->
                            Log.e(TAG, "Skipping invalid prebuilt plugin asset $fileName: $problem")
                            continue
                        }

                        if (outFile.exists()) {
                            outFile.setWritable(true)
                        }
                        
                        val assetManifest = getManifestFromAsset(context, "plugins/$fileName")
                        val assetVersion = assetManifest?.version ?: PLUGIN_VERSION_NOT_SET
                        
                        val existingPlugin = currentPlugins.firstOrNull { it.filePath == outFile.absolutePath }
                        val currentOnDiskVersion = existingPlugin?.version ?: PLUGIN_VERSION_NOT_SET
                        
                        var needCopy = !outFile.exists() || (assetVersion > currentOnDiskVersion)

                        if (!needCopy && com.seoulentertainment.app.BuildConfig.DEBUG) {
                            val assetSize = try {
                                assetManager.open("plugins/$fileName").use { input ->
                                    var length = 0L
                                    val buffer = ByteArray(4096)
                                    var read: Int
                                    while (input.read(buffer).also { read = it } != -1) {
                                        length += read
                                    }
                                    length
                                }
                            } catch (e: Exception) {
                                -1L
                            }
                            if (assetSize != -1L && assetSize != outFile.length()) {
                                needCopy = true
                            }
                        }
                        
                        if (needCopy) {
                            assetManager.open("plugins/$fileName").use { inputStream ->
                                outFile.outputStream().use { outputStream ->
                                    inputStream.copyTo(outputStream)
                                }
                            }
                            Log.d(TAG, "Copied prebuilt plugin: $fileName")
                        }
                        copiedFiles.add(outFile)
                    } catch (e: Exception) {
                        Log.e(TAG, "Failed to copy/check prebuilt plugin $fileName", e)
                    }
                }
            }
            prefs.edit().putLong("last_version", currentVersion).apply()

            if (copiedFiles.isEmpty()) return

            var changed = false
            var firstPluginName: String? = null

            for (file in copiedFiles) {
                val manifest = getManifestFromZip(file) ?: continue
                val internalName = manifest.name ?: file.nameWithoutExtension
                if (firstPluginName == null) {
                    firstPluginName = internalName
                }

                // Remove duplicate configurations of the same plugin (different paths/repositories)
                val iterator = currentPlugins.iterator()
                while (iterator.hasNext()) {
                    val existing = iterator.next()
                    if (existing.internalName == internalName && existing.filePath != file.absolutePath) {
                        try {
                            val f = File(existing.filePath)
                            if (f.exists()) {
                                f.setWritable(true)
                                f.delete()
                            }
                        } catch (e: Exception) {
                            Log.e(TAG, "Failed to delete duplicate plugin file: ${existing.filePath}", e)
                        }
                        iterator.remove()
                        changed = true
                        Log.d(TAG, "Removed duplicate online/cached config for prebuilt plugin: $internalName")
                    }
                }

                val pluginIndex = currentPlugins.indexOfFirst { it.filePath == file.absolutePath }
                val newVersion = manifest.version ?: PLUGIN_VERSION_NOT_SET
                
                val correctUrl = PREBUILT_PLUGIN_URLS[internalName] ?: PREBUILT_PLUGIN_URLS[file.nameWithoutExtension]
                if (pluginIndex == -1) {
                    val data = PluginData(
                        internalName = internalName,
                        url = correctUrl,
                        isOnline = true,
                        filePath = file.absolutePath,
                        version = newVersion
                    )
                    currentPlugins.add(data)
                    changed = true
                    Log.d(TAG, "Registered prebuilt plugin: $internalName with url: $correctUrl")
                } else {
                    val existing = currentPlugins[pluginIndex]
                    if (existing.version != newVersion || existing.url != correctUrl) {
                        currentPlugins[pluginIndex] = existing.copy(version = newVersion, url = correctUrl)
                        changed = true
                        Log.d(TAG, "Updated prebuilt plugin $internalName to version $newVersion, url: $correctUrl")
                    }
                }
            }

            if (changed) {
                context.setKey(PLUGINS_KEY, currentPlugins.toTypedArray())
            }

            if (context.getKey("HAS_DONE_SETUP", false) != true) {
                context.setKey("HAS_DONE_SETUP", true)
                Log.d(TAG, "Bypassed setup screen (HAS_DONE_SETUP = true)")
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error in copyPrebuiltPlugins", e)
        }
    }

    /**
     * Use updateAllOnlinePluginsAndLoadThem
     *
     * DO NOT USE THIS IN A PLUGIN! It may case an infinite recursive loop lagging or crashing everyone's devices.
     * If you use it from a plugin, do not expect a stable jvmName, SO DO NOT USE IT!
     */
    @Suppress("FunctionName")
    @InternalAPI
    @Throws
    suspend fun ___DO_NOT_CALL_FROM_A_PLUGIN_loadAllOnlinePlugins(context: Context) {
        assertNonRecursiveCallstack()

        copyPrebuiltPlugins(context)

        // Clear previous load errors
        loadErrors.clear()

        // Load all plugins as fast as possible!
        val onlinePlugins = context.getKey<Array<PluginData>>(PLUGINS_KEY) ?: emptyArray()
        onlinePlugins.toList().amap { pluginData ->
            var success = try {
                loadPlugin(
                    context,
                    File(pluginData.filePath),
                    pluginData
                )
            } catch (t: Throwable) {
                Log.e(TAG, "Exception loading plugin ${pluginData.internalName}", t)
                loadErrors[pluginData.internalName] = t.message ?: t.toString()
                false
            }

            // Fallback mechanism: If the loaded plugin failed, and it is not already loading the prebuilt one,
            // try to load the prebuilt version from Extensions/Prebuilt if it exists!
            if (!success) {
                val prebuiltFile = File(File(context.filesDir, "Extensions/Prebuilt"), File(pluginData.filePath).name)
                if (prebuiltFile.exists() && prebuiltFile.absolutePath != pluginData.filePath) {
                    Log.w(TAG, "Plugin ${pluginData.internalName} failed to load from ${pluginData.filePath}. Falling back to prebuilt version: ${prebuiltFile.absolutePath}")
                    try {
                        val prebuiltSuccess = loadPlugin(
                            context,
                            prebuiltFile,
                            pluginData.copy(filePath = prebuiltFile.absolutePath)
                        )
                        if (prebuiltSuccess) {
                            success = true
                            // Clear the load error since fallback succeeded
                            loadErrors.remove(pluginData.internalName)
                            Log.i(TAG, "Successfully loaded prebuilt fallback for ${pluginData.internalName}")
                        }
                    } catch (t: Throwable) {
                        Log.e(TAG, "Exception loading prebuilt fallback for ${pluginData.internalName}", t)
                        loadErrors[pluginData.internalName] = "Fallback failed: " + (t.message ?: t.toString())
                    }
                }
            }

            if (!success && !loadErrors.containsKey(pluginData.internalName)) {
                loadErrors[pluginData.internalName] = "Failed to load manifest or initialize plugin class"
            }
        }

        if (loadErrors.isNotEmpty()) {
            main {
                val failedNames = loadErrors.keys.joinToString(", ")
                val msg = "Failed to load extensions: $failedNames"
                showToast(msg, Toast.LENGTH_LONG)
                
                val notificationDetails = loadErrors.map { (name, err) -> "$name: $err" }
                val titleText = txt("Extension Load Failures")
                createNotification(context, titleText, notificationDetails)
            }
        }

        // Set default homepage if not set, or if it is currently invalid / None
        val currentHome = com.seoulentertainment.app.utils.DataStoreHelper.currentHomePage
        val availableProviders = APIHolder.apis.withLock { APIHolder.apis.filter { it.hasMainPage } }
        if (availableProviders.isNotEmpty()) {
            val isCurrentValid = availableProviders.any { it.name == currentHome }
            if (currentHome.isNullOrBlank() || currentHome == "None" || !isCurrentValid) {
                val defaultHome = availableProviders.firstOrNull { it.name == "AllMovieLand" } ?: availableProviders.first()
                com.seoulentertainment.app.utils.DataStoreHelper.currentHomePage = defaultHome.name
                Log.d(TAG, "Set default homepage to: ${defaultHome.name}")
            }
        }
        loadedOnlinePlugins = true
        afterPluginsLoadedEvent.invoke(false)
    }

    /**
     * Reloads all local plugins and forces a page update, used for hot reloading with deployWithAdb
     *
     * DO NOT USE THIS IN A PLUGIN! It may case an infinite recursive loop lagging or crashing everyone's devices.
     * If you use it from a plugin, do not expect a stable jvmName, SO DO NOT USE IT!
     */
    @Suppress("FunctionName")
    @InternalAPI
    @Throws
    suspend fun ___DO_NOT_CALL_FROM_A_PLUGIN_hotReloadAllLocalPlugins(activity: FragmentActivity?) {
        assertNonRecursiveCallstack()

        Log.d(TAG, "Reloading all local plugins!")
        if (activity == null) return
        getPluginsLocal().forEach {
            unloadPlugin(it.filePath)
        }
        ___DO_NOT_CALL_FROM_A_PLUGIN_loadAllLocalPlugins(activity, true)
    }

    /**
     * @param forceReload see afterPluginsLoadedEvent, basically a way to load all local plugins
     * and reload all pages even if they are previously valid
     *
     * DO NOT USE THIS IN A PLUGIN! It may case an infinite recursive loop lagging or crashing everyone's devices.
     * If you use it from a plugin, do not expect a stable jvmName, SO DO NOT USE IT!
     */
    @Suppress("FunctionName")
    @InternalAPI
    @Throws
    suspend fun ___DO_NOT_CALL_FROM_A_PLUGIN_loadAllLocalPlugins(context: Context, forceReload: Boolean) {
        assertNonRecursiveCallstack()

        val dir = File(LOCAL_PLUGINS_PATH)

        if (!dir.exists()) {
            val res = dir.mkdirs()
            if (!res) {
                Log.w(TAG, "Failed to create local directories")
                loadedLocalPlugins = true
                afterPluginsLoadedEvent.invoke(forceReload)
                return
            }
        }

        val sortedPlugins = dir.listFiles()
        // Always sort plugins alphabetically for reproducible results

        Log.d(TAG, "Files in '${LOCAL_PLUGINS_PATH}' folder: ${sortedPlugins?.size}")

        // Use app-specific external files directory and copy the file there.
        // We have to do this because on Android 14+, it otherwise gives SecurityException
        // due to dex files and setReadOnly seems to have no effect unless it it here.
        val pluginDirectory = File(context.getExternalFilesDir(null), "plugins")
        if (!pluginDirectory.exists()) {
            pluginDirectory.mkdirs() // Ensure the plugins directory exists
        }

        // Make sure all local plugins are fully refreshed.
        removeKey(PLUGINS_KEY_LOCAL)

        sortedPlugins?.sortedBy { it.name }?.amap { file ->
            try {
                val destinationFile = File(pluginDirectory, file.name)

                // Only copy the file if the destination file doesn't exist or if it
                // has been modified (check file length and modification time).
                if (!destinationFile.exists() ||
                    destinationFile.length() != file.length() ||
                    destinationFile.lastModified() != file.lastModified()
                ) {

                    // Copy the file to the app-specific plugin directory
                    file.copyTo(destinationFile, overwrite = true)

                    // After copying, set the destination file's modification time
                    // to match the source file. We do this for performance so that we
                    // can check the modification time and not make redundant writes.
                    destinationFile.setLastModified(file.lastModified())
                }

                // Load the plugin after it has been copied
                maybeLoadPlugin(context, destinationFile)
            } catch (t: Throwable) {
                Log.e(TAG, "Failed to copy the file")
                logError(t)
            }
        }

        loadedLocalPlugins = true
        afterPluginsLoadedEvent.invoke(forceReload)
    }

    /** @return true if safe mode is enabled in any possible way. */
    fun isSafeMode(): Boolean {
        return checkSafeModeFile() || lastError != null
    }

    /**
     * This can be used to override any extension loading to fix crashes!
     * @return true if safe mode file is present
     **/
    fun checkSafeModeFile(): Boolean {
        return safe {
            val folder = File(SEOUL_ENTERTAINMENT_FOLDER)
            if (!folder.exists()) return@safe false
            val files = folder.listFiles { _, name ->
                name.equals("safe", ignoreCase = true)
            }
            files?.any()
        } ?: false
    }

    /**
     * @return True if successful, false if not
     * */
    private suspend fun loadPlugin(context: Context, file: File, data: PluginData): Boolean {
        val fileName = file.nameWithoutExtension
        val filePath = file.absolutePath
        currentlyLoading = fileName
        Log.i(TAG, "Loading plugin: $data")

        return try {
            // In case of Android 14+ then
            try {
                // Set the file as read-only and log if it fails
                if (!file.setReadOnly()) {
                    Log.e(TAG, "Failed to set read-only on plugin file: ${file.name}")
                }
            } catch (t: Throwable) {
                Log.e(TAG, "Failed to set dex as read-only")
                logError(t)
            }

            val loader = PluginClassLoader(filePath, context.classLoader)
            var manifest: BasePlugin.Manifest
            loader.getResourceAsStream("manifest.json").use { stream ->
                if (stream == null) {
                    Log.e(TAG, "Failed to load plugin  $fileName: No manifest found")
                    return false
                }
                InputStreamReader(stream).use { reader ->
                    manifest = parseJson<BasePlugin.Manifest>(reader.readText())
                }
            }

            val name: String = manifest.name ?: "NO NAME".also {
                Log.d(TAG, "No manifest name for ${data.internalName}")
            }
            val version: Int = manifest.version ?: PLUGIN_VERSION_NOT_SET.also {
                Log.d(TAG, "No manifest version for ${data.internalName}")
            }

            @Suppress("UNCHECKED_CAST")
            val pluginClass: Class<*> =
                loader.loadClass(manifest.pluginClassName) as Class<out BasePlugin?>
            val pluginInstance: BasePlugin =
                pluginClass.getDeclaredConstructor().newInstance() as BasePlugin

            // Sets with the proper version
            setPluginData(data.copy(version = version))

            if (plugins.containsKey(filePath)) {
                Log.i(TAG, "Plugin with name $name already exists")
                return true
            }

            pluginInstance.filename = file.absolutePath
            if (manifest.requiresResources) {
                Log.d(TAG, "Loading resources for ${data.internalName}")
                // based on https://stackoverflow.com/questions/7483568/dynamic-resource-loading-from-other-apk
                val assets = AssetManager::class.java.getDeclaredConstructor().newInstance()
                val addAssetPath =
                    AssetManager::class.java.getMethod("addAssetPath", String::class.java)
                addAssetPath.invoke(assets, file.absolutePath)

                @Suppress("DEPRECATION")
                (pluginInstance as? Plugin)?.resources = Resources(
                    assets,
                    context.resources.displayMetrics,
                    context.resources.configuration
                )
            }
            synchronized(plugins) {
                plugins[filePath] = pluginInstance
            }
            synchronized(classLoaders) {
                classLoaders[loader] = pluginInstance
            }
            synchronized(urlPlugins) {
                urlPlugins[data.url ?: filePath] = pluginInstance
            }
            if (pluginInstance is Plugin) {
                // Wrap context to block ad popups (AlertDialog.show) and redirect intents
                // from third-party plugins at the window-manager level. PluginWindowManager
                // overrides addView with a no-op so no dialog surface is ever created.
                val wrappedContext = PluginContextWrapper(context)
                pluginInstance.load(wrappedContext)
            } else {
                pluginInstance.load()
            }
            Log.i(TAG, "Loaded plugin ${data.internalName} successfully")
            currentlyLoading = null
            true
        } catch (e: Throwable) {
            Log.e(TAG, "Failed to load $file: ${Log.getStackTraceString(e)}")
            loadErrors[data.internalName] = e.message ?: e.toString()
            showToast(
                // context.getActivity(), // we are not always on the main thread
                context.getString(R.string.plugin_load_fail).format(fileName),
                Toast.LENGTH_LONG
            )
            currentlyLoading = null
            false
        }
    }

    fun unloadPlugin(absolutePath: String) {
        Log.i(TAG, "Unloading plugin: $absolutePath")
        val plugin = plugins[absolutePath]
        if (plugin == null) {
            Log.w(TAG, "Couldn't find plugin $absolutePath")
            return
        }

        try {
            plugin.beforeUnload()
        } catch (e: Throwable) {
            Log.e(TAG, "Failed to run beforeUnload $absolutePath: ${Log.getStackTraceString(e)}")
        }

        // remove all registered apis
        APIHolder.apis.filter { api -> api.sourcePlugin == plugin.filename }.forEach {
            removePluginMapping(it)
        }

        APIHolder.allProviders.withLock {
            APIHolder.allProviders.removeAll { provider -> provider.sourcePlugin == plugin.filename }
        }

        extractorApis.withLock {
            extractorApis.removeAll { provider -> provider.sourcePlugin == plugin.filename }
        }

        VideoClickActionHolder.allVideoClickActions.withLock {
            VideoClickActionHolder.allVideoClickActions.removeAll { action -> action.sourcePlugin == plugin.filename }
        }

        synchronized(classLoaders) {
            classLoaders.values.removeIf { v -> v == plugin }
        }

        synchronized(plugins) {
            plugins.remove(absolutePath)
        }

        synchronized(urlPlugins) {
            urlPlugins.values.removeIf { v -> v == plugin }
        }
    }

    /**
     * Spits out a unique and safe filename based on name.
     * Used for repo folders (using repo url) and plugin file names (using internalName)
     * */
    fun getPluginSanitizedFileName(name: String): String {
        return sanitizeFilename(
            name,
            true
        ) + "." + name.hashCode()
    }

    /**
     * This should not be changed as it is used to also detect if a plugin is installed!
     **/
    fun getPluginPath(
        context: Context,
        internalName: String,
        repositoryUrl: String
    ): File {
        val folderName = getPluginSanitizedFileName(repositoryUrl) // Guaranteed unique
        val fileName = getPluginSanitizedFileName(internalName)
        return File("${context.filesDir}/${ONLINE_PLUGINS_FOLDER}/${folderName}/$fileName.cs3")
    }

    suspend fun downloadPlugin(
        activity: Activity,
        pluginUrl: String,
        pluginHash: String?,
        internalName: String,
        repositoryUrl: String,
        loadPlugin: Boolean
    ): Boolean {
        val file = getPluginPath(activity, internalName, repositoryUrl)
        return downloadPlugin(activity, pluginUrl, pluginHash, internalName, file, loadPlugin)
    }

    suspend fun downloadPlugin(
        activity: Activity,
        pluginUrl: String,
        pluginHash: String?,
        internalName: String,
        file: File,
        loadPlugin: Boolean,
    ): Boolean {
        var backupFile: File? = null
        try {
            Log.d(TAG, "Downloading plugin: $pluginUrl to ${file.absolutePath}")
            
            // 1. Create a backup of the existing plugin if it exists
            if (file.exists()) {
                try {
                    backupFile = File.createTempFile(file.nameWithoutExtension, ".bak", activity.cacheDir)
                    file.inputStream().use { input ->
                        backupFile.outputStream().use { output ->
                            input.copyTo(output)
                        }
                    }
                } catch (e: Exception) {
                    Log.e(TAG, "Failed to create backup of old plugin: $internalName", e)
                }
            }

            // 2. Download to a temp file and replace the original file
            val newFile = downloadPluginToFile(activity, pluginUrl, file, pluginHash)
            if (newFile == null) {
                // Restore backup if download failed
                if (backupFile != null && backupFile.exists()) {
                    try {
                        if (file.exists()) file.delete()
                        backupFile.inputStream().use { input ->
                            file.outputStream().use { output ->
                                input.copyTo(output)
                            }
                        }
                    } catch (e: Exception) {
                        Log.e(TAG, "Failed to restore backup after download failed for $internalName", e)
                    }
                }
                return false
            }

            getPluginPackageProblem(newFile)?.let { problem ->
                Log.e(TAG, "Downloaded plugin $internalName is invalid: $problem")
                if (backupFile != null && backupFile.exists()) {
                    try {
                        unloadPlugin(file.absolutePath)
                        if (file.exists()) file.delete()
                        backupFile.inputStream().use { input ->
                            file.outputStream().use { output ->
                                input.copyTo(output)
                            }
                        }
                    } catch (e: Exception) {
                        Log.e(TAG, "Failed to restore backup after invalid download for $internalName", e)
                    }
                } else {
                    newFile.delete()
                }
                return false
            }

            val data = PluginData(
                internalName,
                pluginUrl,
                true,
                newFile.absolutePath,
                PLUGIN_VERSION_NOT_SET
            )

            if (loadPlugin) {
                // Unload the old one
                unloadPlugin(file.absolutePath)
                
                // Try loading the new one
                val loadSuccess = try {
                    loadPlugin(activity, newFile, data)
                } catch (e: Exception) {
                    Log.e(TAG, "Exception while loading newly downloaded plugin $internalName", e)
                    false
                }

                if (!loadSuccess) {
                    Log.e(TAG, "Failed to load newly updated plugin $internalName. Restoring backup.")
                    // Unload the failed new plugin
                    unloadPlugin(file.absolutePath)
                    
                    // Restore backup if it exists
                    if (backupFile != null && backupFile.exists()) {
                        try {
                            if (file.exists()) file.delete()
                            backupFile.inputStream().use { input ->
                                file.outputStream().use { output ->
                                    input.copyTo(output)
                                }
                            }
                            // Reload the old plugin
                            val oldData = (activity.getKey<Array<PluginData>>(PLUGINS_KEY) ?: emptyArray())
                                .firstOrNull { it.filePath == file.absolutePath } ?: data
                            loadPlugin(activity, file, oldData)
                        } catch (e: Exception) {
                            Log.e(TAG, "Failed to restore and load backup for $internalName", e)
                        }
                    }
                    return false
                }
                return true
            } else {
                setPluginData(data)
                return true
            }
        } catch (e: Exception) {
            logError(e)
            // General recovery: restore backup if we failed somewhere in between
            if (backupFile != null && backupFile.exists()) {
                try {
                    unloadPlugin(file.absolutePath)
                    if (file.exists()) file.delete()
                    backupFile.inputStream().use { input ->
                        file.outputStream().use { output ->
                            input.copyTo(output)
                        }
                    }
                    val oldData = (activity.getKey<Array<PluginData>>(PLUGINS_KEY) ?: emptyArray())
                        .firstOrNull { it.filePath == file.absolutePath } ?: PluginData(
                            internalName,
                            pluginUrl,
                            true,
                            file.absolutePath,
                            PLUGIN_VERSION_NOT_SET
                        )
                    loadPlugin(activity, file, oldData)
                } catch (ex: Exception) {
                    Log.e(TAG, "Failed to restore backup during exception handler for $internalName", ex)
                }
            }
            return false
        } finally {
            backupFile?.delete()
        }
    }

    suspend fun deletePlugin(file: File): Boolean {
        val list =
            (getPluginsLocal() + getPluginsOnline()).filter { it.filePath == file.absolutePath }

        return try {
            if (File(file.absolutePath).delete()) {
                unloadPlugin(file.absolutePath)
                list.forEach { deletePluginData(it) }
                return true
            }
            false
        } catch (e: Exception) {
            false
        }
    }

    /**
     * DO NOT USE THIS IN A PLUGIN! It may case an infinite recursive loop lagging or crashing everyone's devices.
     * If you use it from a plugin, do not expect a stable jvmName, SO DO NOT USE IT!
     */
    @Suppress("FunctionName")
    @InternalAPI
    @Throws
    suspend fun ___DO_NOT_CALL_FROM_A_PLUGIN_manuallyReloadAndUpdatePlugins(activity: Activity) {
        assertNonRecursiveCallstack()

        showToast(activity.getString(R.string.starting_plugin_update_manually), Toast.LENGTH_LONG)

        ___DO_NOT_CALL_FROM_A_PLUGIN_loadAllOnlinePlugins(activity)
        afterPluginsLoadedEvent.invoke(false)

        val urls = RepositoryManager.getRepositories() + PREBUILT_REPOSITORIES
        val onlinePlugins = urls.toList().amap {
            getRepoPlugins(it.url)?.toList() ?: emptyList()
        }.flatten().distinctBy { it.second.url }

        val allPlugins = getPluginsOnline().flatMap { savedData ->
            if (savedData.internalName == "SomeTV" || savedData.internalName == "SomeTVProvider") {
                emptyList()
            } else {
                onlinePlugins
                    .filter { it.second.internalName == savedData.internalName }
                    .mapNotNull { onlineData ->
                        OnlinePluginData(savedData, onlineData).takeIf { it.validOnlineData(activity) }
                    }
            }
        }.distinctBy { it.onlineData.second.url }

        val updatedPlugins = mutableListOf<String>()

        allPlugins.amap { pluginData ->
            if (pluginData.isDisabled) {
                Log.e(
                    "PluginManager",
                    "Unloading disabled plugin: ${pluginData.onlineData.second.name}"
                )
                unloadPlugin(pluginData.savedData.filePath)
            } else {
                val existingFile = File(pluginData.savedData.filePath)

                if (downloadPlugin(
                        activity,
                        pluginData.onlineData.second.url,
                        pluginData.onlineData.second.fileHash,
                        pluginData.savedData.internalName,
                        existingFile,
                        true
                    )
                ) {
                    updatedPlugins.add(pluginData.onlineData.second.name)
                }
            }
        }.also {
            main {
                val message = if (updatedPlugins.isNotEmpty()) {
                    activity.getString(R.string.plugins_updated_manually, updatedPlugins.size)
                } else {
                    activity.getString(R.string.no_plugins_updated_manually)
                }
                showToast(message, Toast.LENGTH_LONG)

                val notificationText = UiText.StringResource(
                    R.string.plugins_updated_manually,
                    listOf(updatedPlugins.size)
                )
                createNotification(activity, notificationText, updatedPlugins)

            }
        }

        loadedOnlinePlugins = true
        afterPluginsLoadedEvent.invoke(false)

        Log.i("PluginManager", "Plugin update done!")
    }

    private fun Context.createNotificationChannel() {
        hasCreatedNotChanel = true
        // Create the NotificationChannel, but only on API 26+ because
        // the NotificationChannel class is new and not in the support library
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val name = EXTENSIONS_CHANNEL_NAME //getString(R.string.channel_name)
            val descriptionText =
                EXTENSIONS_CHANNEL_DESCRIPT//getString(R.string.channel_description)
            val importance = NotificationManager.IMPORTANCE_LOW
            val channel = NotificationChannel(EXTENSIONS_CHANNEL_ID, name, importance).apply {
                description = descriptionText
            }
            // Register the channel with the system
            val notificationManager: NotificationManager =
                this.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            notificationManager.createNotificationChannel(channel)
        }
    }

    private fun createNotification(
        context: Context,
        uitext: UiText,
        extensions: List<String>
    ): Notification? {
        try {

            if (extensions.isEmpty()) return null

            val content = extensions.joinToString(", ")
//        main { // DON'T WANT TO SLOW IT DOWN
            val builder = NotificationCompat.Builder(context, EXTENSIONS_CHANNEL_ID)
                .setAutoCancel(false)
                .setColorized(true)
                .setOnlyAlertOnce(true)
                .setSilent(true)
                .setPriority(NotificationCompat.PRIORITY_LOW)
                .setColor(context.colorFromAttribute(R.attr.colorPrimary))
                .setContentTitle(uitext.asString(context))
                //.setContentTitle(context.getString(title, extensionNames.size))
                .setSmallIcon(R.drawable.ic_baseline_extension_24)
                .setStyle(
                    NotificationCompat.BigTextStyle()
                        .bigText(content)
                )
                .setContentText(content)

            if (!hasCreatedNotChanel) {
                context.createNotificationChannel()
            }

            val notification = builder.build()
            // notificationId is a unique int for each notification that you must define
            if (ActivityCompat.checkSelfPermission(
                    context,
                    Manifest.permission.POST_NOTIFICATIONS
                ) == PackageManager.PERMISSION_GRANTED
            ) {
                NotificationManagerCompat.from(context)
                    .notify((System.currentTimeMillis() / 1000).toInt(), notification)
            }
            return notification
        } catch (e: Exception) {
            logError(e)
            return null
        }
    }
}

class PluginClassLoader(dexPath: String, parent: ClassLoader) : PathClassLoader(dexPath, parent)

