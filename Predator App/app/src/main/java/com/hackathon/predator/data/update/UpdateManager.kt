package com.hackathon.predator.data.update

import android.app.DownloadManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.net.Uri
import android.os.Build
import android.os.Environment
import androidx.core.content.FileProvider
import com.google.gson.Gson
import com.hackathon.predator.BuildConfig
import com.hackathon.predator.data.model.AppVersion
import com.hackathon.predator.data.model.UpdateInfo
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.BufferedReader
import java.io.File
import java.io.InputStreamReader
import java.net.HttpURLConnection
import java.net.URL

class UpdateManager(private val context: Context) {
    
    private val gson = Gson()
    private val supabaseUrl = BuildConfig.SUPABASE_URL
    private val supabaseKey = BuildConfig.SUPABASE_KEY
    
    private var downloadId: Long = -1
    private var onDownloadComplete: ((File) -> Unit)? = null
    
    private val downloadReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context, intent: Intent) {
            val id = intent.getLongExtra(DownloadManager.EXTRA_DOWNLOAD_ID, -1)
            if (id == downloadId) {
                val file = getDownloadedFile()
                if (file != null && file.exists()) {
                    onDownloadComplete?.invoke(file)
                }
            }
        }
    }
    
    init {
        context.registerReceiver(
            downloadReceiver,
            IntentFilter(DownloadManager.ACTION_DOWNLOAD_COMPLETE),
            Context.RECEIVER_NOT_EXPORTED
        )
    }
    
    /**
     * Check if an update is available
     */
    suspend fun checkForUpdates(): UpdateInfo? = withContext(Dispatchers.IO) {
        try {
            val url = URL("$supabaseUrl/rest/v1/app_versions?is_active=eq.true&is_beta=eq.false&order=version_code.desc&limit=1")
            val connection = url.openConnection() as HttpURLConnection
            
            connection.apply {
                requestMethod = "GET"
                setRequestProperty("apikey", supabaseKey)
                setRequestProperty("Content-Type", "application/json")
            }
            
            if (connection.responseCode == HttpURLConnection.HTTP_OK) {
                val reader = BufferedReader(InputStreamReader(connection.inputStream))
                val response = reader.readText()
                reader.close()
                
                val versions = gson.fromJson(response, Array<AppVersion>::class.java)
                
                if (versions.isNotEmpty()) {
                    val latestVersion = versions.first()
                    val currentVersion = BuildConfig.VERSION_CODE
                    
                    if (latestVersion.version_code > currentVersion) {
                        return@withContext UpdateInfo(
                            version = latestVersion,
                            isUpdateAvailable = true,
                            isForceUpdate = latestVersion.force_update
                        )
                    }
                }
            }
            
            null
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }
    
    /**
     * Download APK file
     */
    fun downloadUpdate(updateInfo: UpdateInfo, onComplete: (File) -> Unit) {
        onDownloadComplete = onComplete
        
        val downloadManager = context.getSystemService(Context.DOWNLOAD_SERVICE) as DownloadManager
        
        val request = DownloadManager.Request(Uri.parse(updateInfo.downloadUrl))
            .setTitle("Predator Update")
            .setDescription("Downloading version ${updateInfo.versionName}")
            .setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED)
            .setDestinationInExternalFilesDir(
                context,
                Environment.DIRECTORY_DOWNLOADS,
                "predator-update-${updateInfo.versionName}.apk"
            )
            .setAllowedOverMetered(true)
            .setAllowedOverRoaming(false)
        
        downloadId = downloadManager.enqueue(request)
    }
    
    /**
     * Get downloaded file
     */
    private fun getDownloadedFile(): File? {
        val downloadManager = context.getSystemService(Context.DOWNLOAD_SERVICE) as DownloadManager
        val query = DownloadManager.Query().setFilterById(downloadId)
        val cursor = downloadManager.query(query)
        
        if (cursor.moveToFirst()) {
            val columnIndex = cursor.getColumnIndex(DownloadManager.COLUMN_LOCAL_URI)
            if (columnIndex >= 0) {
                val uriString = cursor.getString(columnIndex)
                cursor.close()
                return uriString?.let { File(Uri.parse(it).path!!) }
            }
        }
        cursor.close()
        return null
    }
    
    /**
     * Install APK
     */
    fun installUpdate(file: File) {
        val intent = Intent(Intent.ACTION_VIEW)
        
        val uri = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                file
            )
        } else {
            Uri.fromFile(file)
        }
        
        intent.setDataAndType(uri, "application/vnd.android.package-archive")
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_GRANT_READ_URI_PERMISSION
        
        context.startActivity(intent)
    }
    
    /**
     * Track update statistics
     */
    suspend fun trackUpdateStart(versionCode: Int) = withContext(Dispatchers.IO) {
        try {
            val url = URL("$supabaseUrl/rest/v1/update_statistics")
            val connection = url.openConnection() as HttpURLConnection
            
            connection.apply {
                requestMethod = "POST"
                setRequestProperty("apikey", supabaseKey)
                setRequestProperty("Content-Type", "application/json")
                setRequestProperty("Prefer", "return=minimal")
                doOutput = true
            }
            
            val deviceInfo = mapOf(
                "version_code" to versionCode,
                "device_model" to Build.MODEL,
                "android_version" to Build.VERSION.RELEASE,
                "update_status" to "started"
            )
            
            val writer = connection.outputStream.bufferedWriter()
            writer.write(gson.toJson(deviceInfo))
            writer.flush()
            writer.close()
            
            connection.responseCode
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
    
    /**
     * Cleanup
     */
    fun cleanup() {
        try {
            context.unregisterReceiver(downloadReceiver)
        } catch (e: Exception) {
            // Already unregistered
        }
    }
}
