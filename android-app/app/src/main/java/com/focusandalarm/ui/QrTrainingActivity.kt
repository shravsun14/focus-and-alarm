package com.focusandalarm.ui

import android.Manifest
import android.content.pm.PackageManager
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.focusandalarm.model.FocusConfig
import com.focusandalarm.qr.QrScannerView
import com.focusandalarm.security.ConfigStore
import com.focusandalarm.security.QrTokenHasher
import com.focusandalarm.sync.ConfigImportExport
import java.time.Instant

class QrTrainingActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            FocusTheme {
                QrTrainingScreen(onDone = { finish() })
            }
        }
    }
}

@Composable
private fun QrTrainingScreen(onDone: () -> Unit) {
    val context = LocalContext.current
    val scannedTokens = remember { mutableStateOf<List<String>>(emptyList()) }
    val hasPermission = remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) ==
                PackageManager.PERMISSION_GRANTED
        )
    }
    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasPermission.value = granted
    }

    LaunchedEffect(Unit) {
        if (!hasPermission.value) {
            permissionLauncher.launch(Manifest.permission.CAMERA)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(FocusSpacing.lg),
        verticalArrangement = Arrangement.spacedBy(FocusSpacing.lg)
    ) {
        Text(
            text = "Train QR codes",
            style = MaterialTheme.typography.headlineSmall
        )
        Text(
            text = "Scan two unique QR/barcodes. They will be required to dismiss alarms.",
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        if (hasPermission.value) {
            QrScannerView(
                modifier = Modifier.weight(1f),
                resetKey = scannedTokens.value.size,
                onCodeScanned = { code ->
                    val hashed = QrTokenHasher.hash(code)
                    if (!scannedTokens.value.contains(hashed)) {
                        scannedTokens.value = scannedTokens.value + hashed
                    }
                }
            )
        } else {
            Text(
                text = "Camera permission is required to scan codes.",
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        Text(
            text = "Scanned: ${scannedTokens.value.size} / 2",
            style = MaterialTheme.typography.titleMedium
        )

        val canSave = scannedTokens.value.size >= 2
        Button(onClick = {
            if (canSave) {
                val store = ConfigStore(context)
                val current = store.load() ?: FocusConfig(
                    blockedPackages = emptyList(),
                    schedules = emptyList(),
                    alarm = com.focusandalarm.model.AlarmConfig(),
                    unlockWindow = null,
                    qrTokens = emptyList(),
                    smartLight = null,
                    lastUpdatedAt = Instant.now().toString(),
                    version = 1
                )
                val updated = current.copy(
                    qrTokens = scannedTokens.value.take(2),
                    lastUpdatedAt = Instant.now().toString()
                )
                store.save(updated)
                ConfigImportExport(context).exportStateToExternal()
                onDone()
            }
        }, enabled = canSave) {
            Text("Save trained codes")
        }
    }
}
