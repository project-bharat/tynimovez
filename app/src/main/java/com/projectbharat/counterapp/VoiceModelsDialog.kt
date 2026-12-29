package com.projectbharat.counterapp

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.work.WorkManager
import com.projectbharat.counterapp.ui.components.SunoPillButton
import com.projectbharat.counterapp.ui.components.SunoStatusBadge
import com.projectbharat.counterapp.ui.theme.BilanTheme
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext

@Composable
fun VoiceModelsDialog(english: Boolean, onDismiss: () -> Unit) {
    val context = LocalContext.current
    val palette = BilanTheme.palette
    var ready by remember { mutableStateOf(false) }
    var preparing by remember { mutableStateOf(false) }
    LaunchedEffect(context) {
        val manager = OfflineSpeechModelManager(context.applicationContext)
        val work = WorkManager.getInstance(context)
        while (true) {
            ready = manager.isInstalled(false) && manager.isInstalled(true)
            preparing = withContext(Dispatchers.IO) {
                work.getWorkInfosForUniqueWork("voice-model-prefetch").get().any { !it.state.isFinished }
            }
            if (ready) break
            delay(1000)
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = palette.surface,
        title = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                SunoStatusBadge(
                    text = when {
                        ready -> if (english) "OFFLINE READY" else "तयार"
                        preparing -> if (english) "DOWNLOADING" else "डाउनलोड सुरू"
                        else -> if (english) "SETUP REQUIRED" else "सेटअप बाकी"
                    },
                    color = when {
                        ready -> palette.success
                        preparing -> palette.auraOrange
                        else -> palette.auraPink
                    },
                    backgroundColor = when {
                        ready -> palette.successWash
                        preparing -> palette.warningWash
                        else -> palette.pinkWash
                    },
                    showDot = ready || preparing
                )
                Text(
                    if (english) "AI voice counting" else "AI आवाज मोजणी",
                    color = palette.ink,
                    style = MaterialTheme.typography.headlineMedium
                )
            }
        },
        text = {
            Column {
                Text(
                    when {
                        ready -> if (english) "English and Marathi voice models are installed locally. Everything runs offline without recording audio."
                        else "इंग्रजी व मराठी आवाज मॉडेल्स फोनवर तयार आहेत. ऑडिओ रेकॉर्ड न करता सर्व काही ऑफलाइन चालते."
                        preparing -> if (english) "Preparing offline voice models in the background…"
                        else "ऑफलाइन आवाज मॉडेल्स तयार होत आहेत…"
                        else -> if (english) "Download once to count baby movements hands-free by speaking numbers one to ten offline."
                        else "एक ते दहा अंक बोलून ऑफलाइन हालचाली मोजण्यासाठी एकदा मॉडेल्स डाउनलोड करा."
                    },
                    color = palette.inkSoft,
                    style = MaterialTheme.typography.bodyMedium
                )
                Spacer(Modifier.height(4.dp))
            }
        },
        confirmButton = {
            if (!ready) {
                SunoPillButton(
                    text = if (english) "Set up now" else "सेटअप करा",
                    enabled = !preparing,
                    onClick = {
                        SpeechModelDownloadScheduler.enqueueAll(context, wifiOnly = false)
                        preparing = true
                    },
                    height = 42.dp
                )
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(if (english) "Close" else "बंद करा", color = palette.inkMuted)
            }
        }
    )
}
