package com.muzrc.caturmy.updater

import android.Manifest
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.content.pm.ServiceInfo
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.os.IBinder
import android.os.PowerManager
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import com.muzrc.caturmy.BuildConfig
import com.muzrc.caturmy.MainActivity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import org.json.JSONObject
import java.io.File
import java.io.FileOutputStream
import java.net.HttpURLConnection
import java.net.URL

data class UpdateUiState(
    val isChecking: Boolean = false,
    val isDownloading: Boolean = false,
    val progress: Int = 0,
    val statusMessage: String = "Tekan butang untuk semak kemas kini.",
    val latestVersion: String? = null,
    val releaseNotes: String? = null,
    val downloadedApkPath: String? = null,
    val hasUpdate: Boolean = false,
    val showUpdateDialog: Boolean = false,
    val remoteVersionCode: Int = 0
)

object UpdateManager {
    const val EXTRA_OPEN_UPDATE_DIALOG = "com.muzrc.caturmy.EXTRA_OPEN_UPDATE_DIALOG"
    private const val PREFS_NAME = "caturmy_update_prefs"
    private const val KEY_LAST_NOTIFIED_CODE = "last_notified_version_code"
    private const val ALERT_CHANNEL_ID = "caturmy_update_alert_channel"
    private const val NOTIF_ID_AVAILABLE = 7003
    private const val VERSION_JSON_URL =
        "https://raw.githubusercontent.com/MuzRC/CaturMY/main/version.json"

    private val _state = MutableStateFlow(UpdateUiState())
    val state: StateFlow<UpdateUiState> = _state.asStateFlow()

    private val silentScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private var silentCheckJob: Job? = null

    fun updateState(transform: (UpdateUiState) -> UpdateUiState) {
        _state.value = transform(_state.value)
    }

    fun dismissUpdateDialog() {
        updateState { it.copy(showUpdateDialog = false) }
    }

    fun openUpdateDialogIfAvailable() {
        val cur = _state.value
        if (cur.hasUpdate || cur.isDownloading || cur.downloadedApkPath != null) {
            updateState { it.copy(showUpdateDialog = true) }
        }
    }

    /**
     * Semakan senyap di latar belakang semasa aplikasi dibuka.
     * Jika telefon offline atau gagal sambung, aplikasi kekal senyap tanpa ralat.
     */
    fun checkForUpdateSilently(context: Context, forceDialog: Boolean = false) {
        val appCtx = context.applicationContext
        if (silentCheckJob?.isActive == true) return
        val cur = _state.value
        if (cur.isDownloading) return

        silentCheckJob = silentScope.launch {
            try {
                val conn = (URL(VERSION_JSON_URL).openConnection() as HttpURLConnection).apply {
                    connectTimeout = 6000
                    readTimeout = 6000
                    requestMethod = "GET"
                }
                val jsonText = try {
                    if (conn.responseCode !in 200..299) return@launch
                    conn.inputStream.bufferedReader().use { it.readText() }
                } finally {
                    conn.disconnect()
                }

                val obj = JSONObject(jsonText)
                val remoteCode = obj.optInt("versionCode", 0)
                val remoteName = obj.optString("versionName", obj.optString("latestVersion", ""))
                val apkUrl = obj.optString("apkUrl", obj.optString("downloadUrl", ""))
                val notes = obj.optString("releaseNotes", "").trim()

                if (remoteCode > BuildConfig.VERSION_CODE && apkUrl.isNotBlank()) {
                    val versionLabel = remoteName.ifBlank { remoteCode.toString() }
                    updateState {
                        it.copy(
                            hasUpdate = true,
                            latestVersion = versionLabel,
                            remoteVersionCode = remoteCode,
                            releaseNotes = notes.ifBlank { null },
                            statusMessage = "Kemaskini baharu CaturMY v$versionLabel tersedia!",
                            showUpdateDialog = true
                        )
                    }

                    val prefs = appCtx.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                    val lastNotified = prefs.getInt(KEY_LAST_NOTIFIED_CODE, 0)
                    if (remoteCode > lastNotified || forceDialog) {
                        showUpdateAvailableNotification(appCtx, versionLabel, notes)
                        prefs.edit().putInt(KEY_LAST_NOTIFIED_CODE, remoteCode).apply()
                    }
                }
            } catch (_: Exception) {
                // Offline-first: kekal senyap jika tiada internet
            }
        }
    }

    private fun showUpdateAvailableNotification(
        context: Context,
        versionName: String,
        releaseNotes: String
    ) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
            if (!granted) return
        }

        val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                ALERT_CHANNEL_ID,
                "Notifikasi Versi Baharu CaturMY",
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = "Makluman apabila versi terkini CaturMY tersedia untuk dimuat turun."
            }
            nm.createNotificationChannel(channel)
        }

        val piFlags = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        } else {
            PendingIntent.FLAG_UPDATE_CURRENT
        }

        val openAppIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP
            putExtra(EXTRA_OPEN_UPDATE_DIALOG, true)
        }
        val openPendingIntent = PendingIntent.getActivity(context, 201, openAppIntent, piFlags)

        val downloadIntent = Intent(context, ApkUpdateService::class.java).apply {
            action = ApkUpdateService.ACTION_CHECK_AND_DOWNLOAD
        }
        val downloadPendingIntent = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            PendingIntent.getForegroundService(context, 202, downloadIntent, piFlags)
        } else {
            PendingIntent.getService(context, 202, downloadIntent, piFlags)
        }

        val summary = releaseNotes
            .lineSequence()
            .firstOrNull { it.isNotBlank() }
            ?.trim()
            ?: "Versi baharu CaturMY v$versionName sedia dimuat turun."

        val notif = NotificationCompat.Builder(context, ALERT_CHANNEL_ID)
            .setSmallIcon(android.R.drawable.stat_sys_download_done)
            .setContentTitle("Kemaskini CaturMY v$versionName Tersedia!")
            .setContentText(summary)
            .setStyle(
                NotificationCompat.BigTextStyle().bigText(
                    if (releaseNotes.isNotBlank()) releaseNotes else summary
                )
            )
            .setAutoCancel(true)
            .setContentIntent(openPendingIntent)
            .addAction(
                android.R.drawable.stat_sys_download,
                "Muat Turun",
                downloadPendingIntent
            )
            .build()

        nm.notify(NOTIF_ID_AVAILABLE, notif)
    }

    fun startCheckAndDownload(context: Context) {
        val intent = Intent(context, ApkUpdateService::class.java).apply {
            action = ApkUpdateService.ACTION_CHECK_AND_DOWNLOAD
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            context.startForegroundService(intent)
        } else {
            context.startService(intent)
        }
    }

    fun launchInstaller(context: Context, apkFile: File) {
        if (!apkFile.exists()) return
        val uri: Uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            apkFile
        )
        val installIntent = Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(uri, "application/vnd.android.package-archive")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(installIntent)
    }
}

class ApkUpdateService : Service() {

    companion object {
        const val ACTION_CHECK_AND_DOWNLOAD = "com.muzrc.caturmy.ACTION_CHECK_AND_DOWNLOAD"
        private const val CHANNEL_ID = "caturmy_update_channel"
        private const val NOTIF_ID = 7001
        private const val VERSION_JSON_URL =
            "https://raw.githubusercontent.com/MuzRC/CaturMY/main/version.json"
    }

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private var activeJob: Job? = null
    private var wakeLock: PowerManager.WakeLock? = null

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        createNotificationChannel()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent?.action == ACTION_CHECK_AND_DOWNLOAD) {
            startForegroundCompat(buildNotification("Menyemak kemas kini CaturMY...", 0, true))
            if (activeJob?.isActive != true) {
                activeJob = scope.launch {
                    runUpdateFlow()
                }
            }
        }
        return START_NOT_STICKY
    }

    private fun startForegroundCompat(notification: Notification) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            startForeground(NOTIF_ID, notification, ServiceInfo.FOREGROUND_SERVICE_TYPE_DATA_SYNC)
        } else {
            startForeground(NOTIF_ID, notification)
        }
    }

    private fun acquireWakeLock() {
        try {
            val pm = getSystemService(Context.POWER_SERVICE) as PowerManager
            wakeLock = pm.newWakeLock(PowerManager.PARTIAL_WAKE_LOCK, "CaturMY:ApkUpdateWakeLock").apply {
                acquire(15 * 60 * 1000L) // Maksimum 15 minit
            }
        } catch (_: Exception) {
        }
    }

    private fun releaseWakeLock() {
        try {
            if (wakeLock?.isHeld == true) wakeLock?.release()
        } catch (_: Exception) {
        }
        wakeLock = null
    }

    private fun runUpdateFlow() {
        acquireWakeLock()
        try {
            UpdateManager.updateState {
                it.copy(
                    isChecking = true,
                    isDownloading = false,
                    progress = 0,
                    statusMessage = "Menyemak versi terkini di GitHub..."
                )
            }

            val jsonText = fetchText(VERSION_JSON_URL)
            val obj = JSONObject(jsonText)
            val remoteCode = obj.optInt("versionCode", 0)
            val remoteName = obj.optString("versionName", obj.optString("latestVersion", ""))
            val apkUrl = obj.optString("apkUrl", obj.optString("downloadUrl", ""))
            val notes = obj.optString("releaseNotes", "")

            if (remoteCode <= BuildConfig.VERSION_CODE || apkUrl.isBlank()) {
                UpdateManager.updateState {
                    it.copy(
                        isChecking = false,
                        isDownloading = false,
                        hasUpdate = false,
                        showUpdateDialog = false,
                        latestVersion = remoteName.ifBlank { BuildConfig.VERSION_NAME },
                        releaseNotes = notes.ifBlank { null },
                        statusMessage = "Aplikasi sudah versi terkini (v${BuildConfig.VERSION_NAME})."
                    )
                }
                stopSelfSafely()
                return
            }

            UpdateManager.updateState {
                it.copy(
                    isChecking = false,
                    isDownloading = true,
                    hasUpdate = true,
                    remoteVersionCode = remoteCode,
                    latestVersion = remoteName,
                    releaseNotes = notes,
                    progress = 0,
                    statusMessage = "Memuat turun CaturMY v$remoteName di latar belakang..."
                )
            }

            val downloadDir = getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS) ?: cacheDir
            if (!downloadDir.exists()) downloadDir.mkdirs()
            val outFile = File(downloadDir, "CaturMY-v$remoteName.apk")
            if (outFile.exists()) outFile.delete()

            downloadFile(apkUrl, outFile) { percent ->
                UpdateManager.updateState {
                    it.copy(
                        progress = percent,
                        statusMessage = "Memuat turun v$remoteName ($percent%)..."
                    )
                }
                notifyUpdate(buildNotification("Memuat turun CaturMY v$remoteName ($percent%)", percent, false))
            }

            UpdateManager.updateState {
                it.copy(
                    isDownloading = false,
                    progress = 100,
                    downloadedApkPath = outFile.absolutePath,
                    statusMessage = "Muat turun selesai! Membuka pemasang APK..."
                )
            }

            // Papar notifikasi selesai (boleh tekan jika skrin sedang mati)
            showInstallReadyNotification(outFile, remoteName)

            // Terus buka pemasang APK selepas selesai muat turun
            try {
                UpdateManager.launchInstaller(applicationContext, outFile)
            } catch (_: Exception) {
            }

        } catch (e: Exception) {
            UpdateManager.updateState {
                it.copy(
                    isChecking = false,
                    isDownloading = false,
                    statusMessage = "Gagal kemas kini: ${e.localizedMessage ?: "Tiada sambungan internet"}"
                )
            }
        } finally {
            releaseWakeLock()
            stopSelfSafely()
        }
    }

    private fun fetchText(urlStr: String): String {
        val conn = (URL(urlStr).openConnection() as HttpURLConnection).apply {
            connectTimeout = 15000
            readTimeout = 15000
            requestMethod = "GET"
        }
        try {
            if (conn.responseCode !in 200..299) {
                throw IllegalStateException("HTTP ${conn.responseCode}")
            }
            return conn.inputStream.bufferedReader().use { it.readText() }
        } finally {
            conn.disconnect()
        }
    }

    private fun downloadFile(urlStr: String, target: File, onProgress: (Int) -> Unit) {
        var currentUrl = urlStr
        var redirects = 0
        var conn: HttpURLConnection
        while (true) {
            conn = (URL(currentUrl).openConnection() as HttpURLConnection).apply {
                connectTimeout = 20000
                readTimeout = 30000
                instanceFollowRedirects = true
            }
            val code = conn.responseCode
            if (code in 300..399 && redirects < 5) {
                val loc = conn.getHeaderField("Location") ?: break
                conn.disconnect()
                currentUrl = loc
                redirects++
            } else {
                break
            }
        }

        try {
            if (conn.responseCode !in 200..299) {
                throw IllegalStateException("Gagal muat turun (HTTP ${conn.responseCode})")
            }
            val totalBytes = conn.contentLengthLong
            var downloaded = 0L
            var lastPercent = -1

            conn.inputStream.use { input ->
                FileOutputStream(target).use { output ->
                    val buffer = ByteArray(16 * 1024)
                    while (true) {
                        val read = input.read(buffer)
                        if (read == -1) break
                        output.write(buffer, 0, read)
                        downloaded += read
                        if (totalBytes > 0) {
                            val pct = ((downloaded * 100) / totalBytes).toInt().coerceIn(0, 100)
                            if (pct != lastPercent) {
                                lastPercent = pct
                                onProgress(pct)
                            }
                        }
                    }
                    output.flush()
                }
            }
        } finally {
            conn.disconnect()
        }
    }

    private fun buildNotification(text: String, progress: Int, indeterminate: Boolean): Notification {
        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.stat_sys_download)
            .setContentTitle("Kemas Kini CaturMY")
            .setContentText(text)
            .setOnlyAlertOnce(true)
            .setOngoing(true)
            .setProgress(100, progress, indeterminate)
            .build()
    }

    private fun showInstallReadyNotification(apkFile: File, versionName: String) {
        val uri = FileProvider.getUriForFile(this, "${packageName}.fileprovider", apkFile)
        val installIntent = Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(uri, "application/vnd.android.package-archive")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        val piFlags = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        } else {
            PendingIntent.FLAG_UPDATE_CURRENT
        }
        val pendingIntent = PendingIntent.getActivity(this, 100, installIntent, piFlags)

        val notif = NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.stat_sys_download_done)
            .setContentTitle("CaturMY v$versionName Sedia Dipasang")
            .setContentText("Tekan di sini untuk pasang kemas kini.")
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .build()

        val nm = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        nm.notify(NOTIF_ID + 1, notif)
    }

    private fun notifyUpdate(notification: Notification) {
        val nm = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        nm.notify(NOTIF_ID, notification)
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Kemas Kini CaturMY",
                NotificationManager.IMPORTANCE_LOW
            )
            val nm = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            nm.createNotificationChannel(channel)
        }
    }

    private fun stopSelfSafely() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            stopForeground(STOP_FOREGROUND_REMOVE)
        } else {
            @Suppress("DEPRECATION")
            stopForeground(true)
        }
        stopSelf()
    }

    override fun onDestroy() {
        releaseWakeLock()
        scope.cancel()
        super.onDestroy()
    }
}
