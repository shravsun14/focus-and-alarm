package com.focusandalarm.ui

import android.Manifest
import android.content.Intent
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
import com.focusandalarm.alarm.AlarmForegroundService
import com.focusandalarm.dismissal.DismissalValidator
import com.focusandalarm.qr.QrScannerView
import com.focusandalarm.security.AdbHandshakeStore
import com.focusandalarm.security.QrTokenHasher
import com.focusandalarm.security.ConfigStore

class AlarmActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            FocusTheme {
                AlarmDismissScreen(onDismissed = {
                    val stopIntent = Intent(this, AlarmForegroundService::class.java).apply {
                        action = AlarmForegroundService.ACTION_STOP_ALARM
                    }
                    startService(stopIntent)
                    finish()
                })
            }
        }
    }
}

@Composable
private fun AlarmDismissScreen(onDismissed: () -> Unit) {
    val context = LocalContext.current
    val scanned = remember { mutableStateOf<List<String>>(emptyList()) }
    val config = remember { ConfigStore(context).load() }
    val expectedTokens = config?.qrTokens ?: emptyList()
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

    val validator = remember { DismissalValidator(AdbHandshakeStore(context)) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(FocusSpacing.lg),
        verticalArrangement = Arrangement.spacedBy(FocusSpacing.lg)
    ) {
        Text(
            text = "Alarm active",
            style = MaterialTheme.typography.headlineMedium
        )
        Text(
            text = "Connect to the Mac companion and scan both trained QR codes to dismiss.",
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        if (hasPermission.value) {
            QrScannerView(
                modifier = Modifier.weight(1f),
                resetKey = scanned.value.size,
                onCodeScanned = { code ->
                    val hashed = QrTokenHasher.hash(code)
                    if (!scanned.value.contains(hashed)) {
                        scanned.value = scanned.value + hashed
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
            text = "Scanned: ${scanned.value.size} / 2",
            style = MaterialTheme.typography.titleMedium
        )

        val canDismiss = validator.canDismiss(
            expectedTokens = expectedTokens,
            scannedTokens = scanned.value
        )
        Button(onClick = onDismissed, enabled = canDismiss) {
            Text("Dismiss alarm")
        }
    }
}
