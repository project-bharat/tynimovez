package com.projectbharat.counterapp

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.MicOff
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.withResumed
import com.projectbharat.counterapp.ui.components.SunoCard
import com.projectbharat.counterapp.ui.components.SunoStatusBadge
import com.projectbharat.counterapp.ui.components.SunoWaveformMeter
import com.projectbharat.counterapp.ui.theme.BilanTheme

@Composable
fun BabyVoiceCountControl(
    autoStart: Boolean = false,
    onStartRequested: () -> Unit,
    onAutoStartConsumed: () -> Unit = {},
    activeSessionId: Long,
    english: Boolean,
    onRecognitionState: (Boolean, String, String?, Int?) -> Unit
) {
    val context = LocalContext.current
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    val state by BabyVoiceService.state.collectAsStateWithLifecycle()
    val active = state.active && state.sessionId == activeSessionId
    var requestStatus by remember(activeSessionId) { mutableStateOf("") }
    val palette = BilanTheme.palette

    fun start() {
        if (!lifecycle.currentState.isAtLeast(Lifecycle.State.STARTED)) return
        if (!NotificationManagerCompat.from(context).areNotificationsEnabled()) {
            requestStatus = if (english) "Enable notifications to use AI voice counting."
                else "AI आवाज मोजणीसाठी सूचना सुरू करा."
            return
        }
        requestStatus = BabyVoiceService.startingText(english)
        onStartRequested()
        try {
            BabyVoiceService.start(context, activeSessionId, english)
        } catch (error: Exception) {
            requestStatus = BabyVoiceService.voiceFailure(english, error)
        }
    }

    val permissionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) {
        if (ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED) {
            start()
        } else {
            requestStatus = if (english) "Allow microphone access to start." else "सुरू करण्यासाठी मायक्रोफोनची परवानगी द्या."
        }
    }

    fun requestStart() {
        val permissions = buildList {
            if (ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED) {
                add(Manifest.permission.RECORD_AUDIO)
            }
            if (Build.VERSION.SDK_INT >= 33 &&
                ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
                add(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
        if (permissions.isEmpty()) start() else permissionLauncher.launch(permissions.toTypedArray())
    }

    LaunchedEffect(autoStart, activeSessionId) {
        if (autoStart) {
            if (!active) requestStart()
            onAutoStartConsumed()
        }
    }

    LaunchedEffect(active, english, state.english) {
        if (active && state.english != english) lifecycle.withResumed { start() }
    }

    LaunchedEffect(state, requestStatus, activeSessionId, english) {
        if (state.sessionId == activeSessionId && state.status.isNotEmpty()) {
            onRecognitionState(state.listening, state.status, state.transcript, state.latestCatch ?: 0)
            if (requestStatus.isNotEmpty() && state.active) requestStatus = ""
        } else {
            onRecognitionState(false, requestStatus.ifBlank { if (english) "Voice count is off" else "आवाज मोजणी बंद" }, "", 0)
        }
    }

    val backgroundModifier = if (active) {
        Modifier.background(palette.danger, CircleShape)
    } else {
        Modifier.background(palette.auraBrush, CircleShape)
    }
    Row(
        modifier = Modifier
            .height(38.dp)
            .clip(CircleShape)
            .then(backgroundModifier)
            .clickable {
                if (active) {
                    requestStatus = ""
                    BabyVoiceService.stop(context)
                } else {
                    requestStart()
                }
            }
            .padding(horizontal = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Icon(
            imageVector = if (active) Icons.Default.MicOff else Icons.Default.Mic,
            contentDescription = null,
            tint = Color.White,
            modifier = Modifier.size(16.dp)
        )
        Text(
            text = if (active) (if (english) "Stop" else "बंद") else (if (english) "AI Voice" else "AI आवाज"),
            color = Color.White,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1
        )
    }
}

@Composable
fun BabyVoiceRecognitionPanel(listening: Boolean, english: Boolean, status: String, transcript: String, detectedCount: Int) {
    val palette = BilanTheme.palette
    val pulse = rememberInfiniteTransition(label = "babyVoicePulse")
    val scale by pulse.animateFloat(1f, 1.15f, infiniteRepeatable(tween(650), RepeatMode.Reverse), label = "babyVoiceMic")
    val loading = status.contains("Reconnecting", true) || status.contains("पुन्हा जोडत", true) || status.contains("Starting", true) ||
        status.contains("Checking", true) || status.contains("Preparing", true) || status.contains("Loading", true) ||
        status.contains("Downloading", true) || status.contains("तपास", true) || status.contains("डाउनलोड", true) ||
        status.contains("तयार होत", true)
    val shortStatus = when {
        status.contains("busy", true) -> if (english) "MIC BUSY" else "व्यस्त"
        status.equals("Microphone unavailable", true) -> if (english) "UNAVAILABLE" else "उपलब्ध नाही"
        status.contains("Listening offline", true) -> if (english) "LISTENING" else "ऐकत आहे"
        status.contains("ऑफलाइन ऐकत") -> "ऐकत आहे"
        else -> status.ifBlank { if (listening) (if (english) "LISTENING" else "ऐकत आहे") else (if (english) "OFF" else "बंद") }
    }

    SunoCard(
        modifier = Modifier.fillMaxWidth().padding(top = 10.dp),
        shape = RoundedCornerShape(20.dp),
        containerColor = if (listening) palette.surfaceCard else palette.surface,
        borderColor = if (listening) palette.auraPink.copy(alpha = 0.55f) else palette.hairline
    ) {
        Row(
            Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .graphicsLayer(
                            scaleX = if (listening) scale else 1f,
                            scaleY = if (listening) scale else 1f
                        )
                        .clip(CircleShape)
                        .background(if (listening) palette.pinkWash else palette.surfaceRaised),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        Icons.Default.Mic,
                        contentDescription = null,
                        modifier = Modifier.size(15.dp),
                        tint = if (listening) palette.auraPink else palette.inkMuted
                    )
                }
                Text(
                    if (english) "Offline voice AI" else "ऑफलाइन AI आवाज",
                    color = palette.ink,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Medium
                )
            }
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                if (loading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(13.dp),
                        color = palette.auraOrange,
                        strokeWidth = 2.dp
                    )
                }
                SunoStatusBadge(
                    text = shortStatus.take(18),
                    color = if (listening && !loading) palette.success else palette.inkMuted,
                    backgroundColor = if (listening && !loading) palette.successWash else palette.surfaceRaised,
                    showDot = listening && !loading
                )
            }
        }

        Spacer(Modifier.height(10.dp))
        SunoWaveformMeter(
            active = listening && !loading,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(10.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = buildAnnotatedString {
                    append(transcript.ifBlank { if (english) "Say a number from one to ten" else "एक ते दहा अंक बोला" })
                    Regex("""[\p{L}\p{M}\p{N}]+""").findAll(transcript).forEach { token ->
                        if (BabyMovementNumberParser.extract(token.value, english) > 0) {
                            addStyle(
                                SpanStyle(color = palette.success, fontWeight = FontWeight.Bold),
                                token.range.first,
                                token.range.last + 1
                            )
                        }
                    }
                },
                style = MaterialTheme.typography.bodyMedium,
                color = if (transcript.isBlank()) palette.inkMuted else palette.ink,
                modifier = Modifier.weight(1f)
            )
            if (detectedCount > 0) {
                Spacer(Modifier.width(10.dp))
                Surface(
                    shape = CircleShape,
                    color = palette.successWash,
                    border = BorderStroke(1.dp, palette.success.copy(alpha = 0.45f))
                ) {
                    Text(
                        "+$detectedCount",
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                        color = palette.success,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}
