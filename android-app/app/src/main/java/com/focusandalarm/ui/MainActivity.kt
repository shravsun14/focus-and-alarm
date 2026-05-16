package com.focusandalarm.ui

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.focusandalarm.alarm.AlarmScheduler
import com.focusandalarm.blocking.BlockingEngine
import com.focusandalarm.blocking.BlockingStatus
import com.focusandalarm.model.FocusConfig
import com.focusandalarm.security.ConfigStore
import com.focusandalarm.sync.ConfigImportExport

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            FocusTheme {
                MainScreen(
                    onTrainQr = {
                        startActivity(Intent(this, QrTrainingActivity::class.java))
                    },
                    onExportState = {
                        ConfigImportExport(this).exportStateToExternal()
                    }
                )
            }
        }
    }
}

@Composable
private fun MainScreen(onTrainQr: () -> Unit, onExportState: () -> Unit) {
    val context = androidx.compose.ui.platform.LocalContext.current
    var config by remember { mutableStateOf<FocusConfig?>(null) }
    var blockingStatus by remember { mutableStateOf(BlockingStatus.unknown()) }
    var nextAlarm by remember { mutableStateOf("Not scheduled") }

    LaunchedEffect(Unit) {
        val store = ConfigStore(context)
        val current = store.load()
        config = current
        blockingStatus = BlockingEngine(context).evaluateStatus()
        nextAlarm = current?.let { AlarmScheduler(context).nextAlarmLabel(it) } ?: "Not scheduled"
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(FocusSpacing.lg),
        verticalArrangement = Arrangement.spacedBy(FocusSpacing.lg)
    ) {
        Text(
            text = "Focus & Alarm",
            style = MaterialTheme.typography.headlineMedium
        )

        SectionCard(title = "Status") {
            StatRow(label = "Blocking mode", value = blockingStatus.mode.label)
            StatRow(
                label = "Missing privileges",
                value = if (blockingStatus.missingPrivileges.isEmpty()) "None" else blockingStatus.missingPrivileges.joinToString()
            )
            StatRow(label = "Next alarm", value = nextAlarm)
            StatRow(label = "Last update", value = config?.lastUpdatedAt ?: "No config imported")
        }

        SectionCard(title = "QR Training") {
            Text(
                text = "Train two QR/barcodes on-device. Mac companion can trigger this flow via ADB.",
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Button(onClick = onTrainQr) {
                    Text("Train QR codes")
                }
                Button(onClick = onExportState) {
                    Text("Export state")
                }
            }
        }
    }
}
