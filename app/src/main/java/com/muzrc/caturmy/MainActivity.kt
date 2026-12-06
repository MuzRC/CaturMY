package com.muzrc.caturmy

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.muzrc.caturmy.ui.CaturMyApp
import com.muzrc.caturmy.ui.theme.CardSurface
import com.muzrc.caturmy.ui.theme.CaturMyTheme
import com.muzrc.caturmy.ui.theme.MutedText
import com.muzrc.caturmy.ui.theme.PureBlack
import com.muzrc.caturmy.ui.theme.PureWhite
import com.muzrc.caturmy.updater.UpdateManager
import com.muzrc.caturmy.updater.UpdateUiState
import java.io.File

class MainActivity : ComponentActivity() {

    private val requestNotifPermission = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) {
        // Sama ada dibenarkan atau tidak, terus jalankan semakan kemaskini senyap
        UpdateManager.checkForUpdateSilently(applicationContext)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val openedFromNotif = intent?.getBooleanExtra(UpdateManager.EXTRA_OPEN_UPDATE_DIALOG, false) == true
        if (openedFromNotif) {
            UpdateManager.openUpdateDialogIfAvailable()
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        ) {
            requestNotifPermission.launch(Manifest.permission.POST_NOTIFICATIONS)
        } else {
            UpdateManager.checkForUpdateSilently(applicationContext, forceDialog = openedFromNotif)
        }

        setContent {
            CaturMyTheme {
                CaturMyApp()
                val updateState by UpdateManager.state.collectAsState()
                if (updateState.showUpdateDialog &&
                    (updateState.hasUpdate || updateState.isDownloading || updateState.downloadedApkPath != null)
                ) {
                    CaturMyAutoUpdateDialog(updateState = updateState)
                }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        if (intent.getBooleanExtra(UpdateManager.EXTRA_OPEN_UPDATE_DIALOG, false)) {
            UpdateManager.openUpdateDialogIfAvailable()
            UpdateManager.checkForUpdateSilently(applicationContext, forceDialog = true)
        }
    }
}

@Composable
private fun CaturMyAutoUpdateDialog(updateState: UpdateUiState) {
    val context = LocalContext.current
    val versionLabel = updateState.latestVersion ?: "Terkini"
    val goldAccent = Color(0xFFFFD54F)
    val greenAccent = Color(0xFF43A047)

    AlertDialog(
        onDismissRequest = { UpdateManager.dismissUpdateDialog() },
        containerColor = CardSurface,
        title = {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = "Kemaskini CaturMY v$versionLabel",
                    color = goldAccent,
                    fontWeight = FontWeight.Black,
                    fontSize = 18.sp
                )
                Text(
                    text = "Versi semasa anda: v${BuildConfig.VERSION_NAME}",
                    color = MutedText,
                    fontSize = 11.sp
                )
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "Apa yang baharu:",
                    color = PureWhite,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp
                )
                Text(
                    text = updateState.releaseNotes?.takeIf { it.isNotBlank() }
                        ?: "- Pembaharuan tahap baharu & penambahbaikan kestabilan permainan.",
                    color = Color(0xFFDDDDDD),
                    fontSize = 12.sp,
                    lineHeight = 18.sp
                )

                if (updateState.isDownloading || updateState.downloadedApkPath != null) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = updateState.statusMessage,
                        color = goldAccent,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    if (updateState.isDownloading) {
                        LinearProgressIndicator(
                            progress = { (updateState.progress / 100f).coerceIn(0f, 1f) },
                            modifier = Modifier.fillMaxWidth(),
                            color = goldAccent,
                            trackColor = Color(0xFF2B2F3A)
                        )
                    }
                }
            }
        },
        confirmButton = {
            val apkPath = updateState.downloadedApkPath
            when {
                apkPath != null -> {
                    Button(
                        onClick = { UpdateManager.launchInstaller(context, File(apkPath)) },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = greenAccent,
                            contentColor = PureWhite
                        )
                    ) {
                        Text("Pasang Sekarang", fontWeight = FontWeight.Bold)
                    }
                }
                updateState.isDownloading -> {
                    Button(
                        onClick = {},
                        enabled = false,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = goldAccent,
                            contentColor = PureBlack
                        )
                    ) {
                        Text("Memuat Turun ${updateState.progress}%", fontWeight = FontWeight.Bold)
                    }
                }
                else -> {
                    Button(
                        onClick = { UpdateManager.startCheckAndDownload(context) },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = goldAccent,
                            contentColor = PureBlack
                        )
                    ) {
                        Text("Muat Turun Sekarang", fontWeight = FontWeight.Bold)
                    }
                }
            }
        },
        dismissButton = {
            TextButton(onClick = { UpdateManager.dismissUpdateDialog() }) {
                Text(
                    text = if (updateState.isDownloading) "Sembunyi" else "Nanti Dulu",
                    color = PureWhite
                )
            }
        }
    )
}
