package com.projectbharat.counterapp.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ChildCare
import androidx.compose.material.icons.filled.DirectionsWalk
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.MedicalServices
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.Undo
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material.icons.filled.WorkOutline
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.airbnb.lottie.compose.LottieAnimation
import com.airbnb.lottie.compose.LottieCompositionSpec
import com.airbnb.lottie.compose.animateLottieCompositionAsState
import com.airbnb.lottie.compose.rememberLottieComposition
import com.projectbharat.counterapp.BabyMotionSensorEngine
import com.projectbharat.counterapp.BabyVoiceCountControl
import com.projectbharat.counterapp.BabyVoiceRecognitionPanel
import com.projectbharat.counterapp.BabyVoiceService
import com.projectbharat.counterapp.R
import com.projectbharat.counterapp.data.BabyDetection
import com.projectbharat.counterapp.data.BabySession
import com.projectbharat.counterapp.data.CounterLog
import com.projectbharat.counterapp.data.CounterRepository
import com.projectbharat.counterapp.data.DayTotal
import com.projectbharat.counterapp.ui.components.GlassCircleIconButton
import com.projectbharat.counterapp.ui.components.SunoAuraPillButton
import com.projectbharat.counterapp.ui.components.SunoCard
import com.projectbharat.counterapp.ui.components.SunoCoverCard
import com.projectbharat.counterapp.ui.components.SunoGhostPillButton
import com.projectbharat.counterapp.ui.components.SunoPillButton
import com.projectbharat.counterapp.ui.components.SunoPromptActionBar
import com.projectbharat.counterapp.ui.components.SunoSecondaryPillButton
import com.projectbharat.counterapp.ui.components.SunoSectionHeader
import com.projectbharat.counterapp.ui.components.SunoStatusBadge
import com.projectbharat.counterapp.ui.theme.BilanTheme
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter

private val trackZone: ZoneId = ZoneId.systemDefault()
private val trackDateFormatter: DateTimeFormatter = DateTimeFormatter.ofPattern("dd MMM yyyy")
private val trackTimeFormatter: DateTimeFormatter = DateTimeFormatter.ofPattern("hh:mm a")

internal fun formatSessionTime(timestamp: Long): String =
    Instant.ofEpochMilli(timestamp).atZone(trackZone).format(trackTimeFormatter)

internal fun periodDisplayLabel(period: String, english: Boolean): String = when (period) {
    "MORNING" -> if (english) "Morning" else "सकाळ"
    "AFTERNOON" -> if (english) "Afternoon" else "दुपार"
    "EVENING" -> if (english) "Evening" else "संध्याकाळ"
    else -> if (english) "Night" else "रात्र"
}

internal fun strengthDisplayLabel(value: String, english: Boolean): String = when (value) {
    "LIGHT" -> if (english) "Light" else "हलकी"
    "MEDIUM" -> if (english) "Medium" else "मध्यम"
    "STRONG" -> if (english) "Strong" else "जोरात"
    else -> value
}

@Composable
fun BabyMovementScreen(
    autoStartVoice: Boolean,
    onAutoStartVoiceConsumed: () -> Unit,
    english: Boolean,
    clock: Long,
    latestSession: BabySession?,
    activeSession: BabySession?,
    resumableSession: BabySession?,
    lockedSession: BabySession?,
    remainingMs: Long,
    weekDays: List<DayTotal>,
    weekEnd: LocalDate,
    sessions: List<BabySession>,
    detections: List<BabyDetection>,
    recentLogs: List<CounterLog>,
    onViewHistory: () -> Unit,
    onOpenCareSection: (CareSection) -> Unit = {},
    onBabyArrived: () -> Unit = {},
    historyDate: LocalDate,
    onPreviousDay: () -> Unit,
    onNextDay: () -> Unit,
    onStart: () -> Unit,
    onStartWithVoice: () -> Unit,
    onResume: (Long) -> Unit,
    onTap: (Long) -> Unit,
    onUndo: (Long) -> Unit,
    onFinish: () -> Unit,
    onAutoMovement: (Long, Long, Float) -> Unit,
    onConfirmDetections: (List<Long>) -> Unit,
    onDismissDetections: (List<Long>) -> Unit
) {
    val context = LocalContext.current
    val palette = BilanTheme.palette
    var guidanceExpanded by remember { mutableStateOf(false) }
    val sessionLimit = CounterRepository.TWO_HOURS_MS
    val elapsed = activeSession?.let { (clock - it.startedAt).coerceAtLeast(0L) } ?: 0L
    val progress = (elapsed.toFloat() / sessionLimit).coerceIn(0f, 1f)
    val tapScale = remember { Animatable(1f) }
    val countScale = remember { Animatable(1f) }
    val tapScope = rememberCoroutineScope()
    val inputGeneration by BabyVoiceService.voiceStarts.collectAsStateWithLifecycle()
    var motionRequested by remember(activeSession?.id, inputGeneration) { mutableStateOf(false) }
    val voiceState by BabyVoiceService.state.collectAsStateWithLifecycle()
    val voiceActive = voiceState.active
    val autoDetect = motionRequested && !voiceActive
    var autoStatus by remember(activeSession?.id) { mutableStateOf("") }
    var voiceListening by remember(activeSession?.id) { mutableStateOf(false) }
    var voicePanelVisible by remember(activeSession?.id) { mutableStateOf(false) }
    var voiceStatus by remember(activeSession?.id) { mutableStateOf("") }
    var voiceTranscript by remember(activeSession?.id) { mutableStateOf("") }
    var voiceDetectedCount by remember(activeSession?.id) { mutableIntStateOf(0) }
    val pending = detections.count { it.status == "PENDING" }
    val added = detections.count { it.status == "CONFIRMED" }

    LaunchedEffect(activeSession?.movementCount) {
        if (activeSession != null && activeSession.movementCount > 0) {
            countScale.snapTo(1.12f)
            countScale.animateTo(1f, tween(220))
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(bottom = 142.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        if (activeSession != null) {
            // Active session status & mode controls
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(Modifier.weight(1f)) {
                    SunoStatusBadge(
                        text = if (english) "LIVE SESSION" else "सत्र सुरू",
                        color = palette.success,
                        backgroundColor = palette.successWash,
                        showDot = true
                    )
                    Text(
                        text = periodDisplayLabel(activeSession.dayPeriod, english) + " · " + formatSessionTime(activeSession.startedAt),
                        color = palette.inkMuted,
                        style = MaterialTheme.typography.labelSmall,
                        modifier = Modifier.padding(top = 4.dp),
                        maxLines = 1
                    )
                }

                // Motion toggle pill
                Surface(
                    onClick = {
                        motionRequested = !motionRequested
                        if (motionRequested && voiceActive) BabyVoiceService.stop(context)
                    },
                    modifier = Modifier.height(38.dp),
                    shape = CircleShape,
                    color = if (autoDetect) palette.successWash else palette.surface,
                    border = BorderStroke(
                        1.dp,
                        if (autoDetect) palette.success.copy(alpha = 0.6f) else palette.hairlineStrong
                    )
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Icon(
                            Icons.Default.DirectionsWalk,
                            contentDescription = null,
                            tint = if (autoDetect) palette.success else palette.ink,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = if (autoDetect) (if (english) "Motion on" else "सुरू") else (if (english) "Motion" else "हालचाल"),
                            color = if (autoDetect) palette.success else palette.ink,
                            style = MaterialTheme.typography.labelMedium,
                            maxLines = 1
                        )
                    }
                }

                BabyVoiceCountControl(
                    autoStart = autoStartVoice,
                    onStartRequested = { motionRequested = false },
                    onAutoStartConsumed = onAutoStartVoiceConsumed,
                    activeSessionId = activeSession.id,
                    english = english,
                    onRecognitionState = { active, status, transcript, detectedCount ->
                        voiceListening = active
                        voiceStatus = status
                        voicePanelVisible = active ||
                            (status != "Voice count is off" && status != "आवाज मोजणी बंद")
                        if (transcript != null) voiceTranscript = transcript
                        if (detectedCount != null) voiceDetectedCount = detectedCount
                        if (!active) {
                            voiceTranscript = ""
                            voiceDetectedCount = 0
                        }
                    }
                )
            }

            if (voicePanelVisible) {
                BabyVoiceRecognitionPanel(
                    listening = voiceListening,
                    english = english,
                    status = voiceStatus,
                    transcript = voiceTranscript,
                    detectedCount = voiceDetectedCount
                )
            }

            BabyMotionSensorEngine(
                activeSessionId = activeSession.id,
                enabled = autoDetect,
                onDetected = { timestamp, magnitude ->
                    if (motionRequested && !BabyVoiceService.state.value.active) {
                        onAutoMovement(activeSession.id, timestamp, magnitude)
                    }
                },
                onStatus = { autoStatus = it }
            )

            Spacer(Modifier.height(18.dp))

            // Editorial Hero Counter
            Text(
                text = if (english) "MOVEMENTS" else "एकूण हालचाली",
                color = palette.inkMuted,
                style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.6.sp)
            )
            Text(
                text = activeSession.movementCount.toString(),
                color = palette.ink,
                style = MaterialTheme.typography.displayLarge,
                modifier = Modifier.graphicsLayer(scaleX = countScale.value, scaleY = countScale.value)
            )

            Spacer(Modifier.height(14.dp))

            // Suno-style Atmospheric Interactive Movement Orb
            val kickComposition by rememberLottieComposition(
                LottieCompositionSpec.RawRes(
                    if (palette.isDark) R.raw.bilan_womb_dark_kick else R.raw.bilan_womb_light_kick
                )
            )
            val idleComposition by rememberLottieComposition(
                LottieCompositionSpec.RawRes(
                    if (palette.isDark) R.raw.bilan_womb_dark_idle else R.raw.bilan_womb_light_idle
                )
            )
            var kickAnimation by remember(activeSession.id) { mutableStateOf(false) }
            val kickProgress by animateLottieCompositionAsState(
                kickComposition,
                isPlaying = kickAnimation,
                restartOnPlay = true
            )
            LaunchedEffect(kickAnimation) {
                if (kickAnimation) {
                    delay(1400)
                    kickAnimation = false
                }
            }

            val auraBrush = palette.auraWarmBrush
            val trackRingColor = palette.surfaceRaised
            Box(Modifier.size(240.dp), contentAlignment = Alignment.Center) {
                Canvas(Modifier.fillMaxSize()) {
                    val strokeWidth = 10.dp.toPx()
                    drawCircle(color = trackRingColor, style = Stroke(width = strokeWidth))
                    drawArc(
                        brush = auraBrush,
                        startAngle = -90f,
                        sweepAngle = 360f * progress.coerceAtLeast(0.015f),
                        useCenter = false,
                        style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                    )
                }
                Box(
                    modifier = Modifier
                        .size(204.dp)
                        .graphicsLayer(scaleX = tapScale.value, scaleY = tapScale.value)
                        .clip(CircleShape)
                        .background(
                            if (activeSession.movementCount >= 10) {
                                Brush.radialGradient(
                                    listOf(palette.successWash, palette.surfaceCard)
                                )
                            } else {
                                Brush.radialGradient(
                                    listOf(palette.surfaceRaised, palette.surface)
                                )
                            }
                        )
                        .border(
                            width = 1.dp,
                            color = if (activeSession.movementCount >= 10) {
                                palette.success.copy(alpha = 0.55f)
                            } else {
                                palette.hairlineStrong
                            },
                            shape = CircleShape
                        )
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            role = Role.Button
                        ) {
                            tapScope.launch {
                                tapScale.animateTo(0.92f, tween(80))
                                tapScale.animateTo(1f, tween(180))
                            }
                            kickAnimation = true
                            onTap(activeSession.id)
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        if (kickAnimation && kickComposition != null) {
                            LottieAnimation(
                                composition = kickComposition,
                                progress = { kickProgress },
                                modifier = Modifier.size(162.dp)
                            )
                        } else if (idleComposition != null) {
                            LottieAnimation(
                                composition = idleComposition,
                                progress = { 0.35f },
                                modifier = Modifier.size(162.dp)
                            )
                        } else {
                            Icon(
                                Icons.Default.Add,
                                contentDescription = if (english) "Tap to count movement" else "हालचाल नोंदवण्यासाठी दाबा",
                                tint = palette.ink,
                                modifier = Modifier.size(56.dp)
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(8.dp))
            Text(
                text = if (english) "Tap the orb each time you feel a kick or roll"
                else "लाथ किंवा हालचाल जाणवताच गोलावर टॅप करा",
                color = palette.inkMuted,
                style = MaterialTheme.typography.bodySmall,
                textAlign = TextAlign.Center
            )

            Spacer(Modifier.height(16.dp))

            // Primary action pills (Undo + Finish — fixes previously unwired onFinish!)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                SunoSecondaryPillButton(
                    text = if (english) "Undo" else "मागे",
                    icon = Icons.Default.Undo,
                    enabled = activeSession.movementCount > 0,
                    onClick = { if (activeSession.movementCount > 0) onUndo(activeSession.id) },
                    modifier = Modifier.weight(1f),
                    height = 46.dp
                )
                SunoPillButton(
                    text = if (english) "Finish session" else "सत्र पूर्ण करा",
                    icon = Icons.Default.Check,
                    onClick = onFinish,
                    modifier = Modifier.weight(1f),
                    height = 46.dp
                )
            }

            Spacer(Modifier.height(16.dp))

            // Live ticking session timer card
            SunoCard(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                contentPadding = PaddingValues(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Bottom
                ) {
                    Column {
                        Text(
                            if (english) "ELAPSED" else "गेलेला वेळ",
                            color = palette.inkDim,
                            style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 0.9.sp)
                        )
                        val elapsedH = elapsed / 3600000
                        val elapsedM = (elapsed / 60000) % 60
                        val elapsedS = (elapsed / 1000) % 60
                        Text(
                            text = if (elapsedH > 0) "%d:%02d:%02d".format(elapsedH, elapsedM, elapsedS)
                            else "%02d:%02d".format(elapsedM, elapsedS),
                            color = palette.ink,
                            style = MaterialTheme.typography.titleLarge
                        )
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            if (english) "REMAINING" else "उर्वरित",
                            color = palette.inkDim,
                            style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 0.9.sp)
                        )
                        Text(
                            text = "%02d:%02d:%02d".format(
                                remainingMs / 3600000,
                                (remainingMs / 60000) % 60,
                                (remainingMs / 1000) % 60
                            ),
                            color = palette.auraGold,
                            style = MaterialTheme.typography.titleLarge
                        )
                    }
                }
                Spacer(Modifier.height(10.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(CircleShape)
                        .background(palette.surfaceRaised)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(progress.coerceAtLeast(0.01f))
                            .height(6.dp)
                            .clip(CircleShape)
                            .background(palette.auraBrush)
                    )
                }
            }

            if (activeSession.timeToTenMs != null) {
                Spacer(Modifier.height(12.dp))
                SunoCard(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    containerColor = palette.successWash,
                    borderColor = palette.success.copy(alpha = 0.4f),
                    contentPadding = PaddingValues(16.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(
                            Icons.Default.CheckCircle,
                            contentDescription = null,
                            tint = palette.success,
                            modifier = Modifier.size(28.dp)
                        )
                        Column(Modifier.weight(1f)) {
                            Text(
                                if (english) "10 MOVEMENTS REACHED" else "१० हालचाली पूर्ण",
                                color = palette.success,
                                style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 0.8.sp, fontWeight = FontWeight.SemiBold)
                            )
                            Text(
                                text = if (english) "%.1f min to reach 10".format(activeSession.timeToTenMs / 60000.0)
                                else "%.1f मिनिटांत १० हालचाली".format(activeSession.timeToTenMs / 60000.0),
                                color = palette.ink,
                                style = MaterialTheme.typography.titleMedium
                            )
                        }
                    }
                }
            }
        } else {
            // Suno Listening-Room Idle Hero Card
            SunoCard(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(28.dp),
                containerColor = palette.surface.copy(alpha = if (palette.isDark) 0.78f else 0.96f),
                borderColor = palette.hairlineStrong.copy(alpha = 0.65f),
                contentPadding = PaddingValues(24.dp)
            ) {
                SunoStatusBadge(
                    text = if (english) "2-HOUR SESSION" else "२ तासांचे सत्र",
                    color = palette.auraPink,
                    backgroundColor = palette.pinkWash
                )
                Spacer(Modifier.height(14.dp))
                Text(
                    text = if (english) "Count every calm kick." else "प्रत्येक हालचालीची शांत नोंद.",
                    color = palette.ink,
                    style = MaterialTheme.typography.displaySmall
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    text = if (english) "Tap by hand or count hands-free offline with AI voice recognition in English and Marathi."
                    else "हाताने टॅप करा किंवा इंग्रजी व मराठीत ऑफलाइन AI आवाजाने हालचाली मोजा.",
                    color = palette.inkMuted,
                    style = MaterialTheme.typography.bodyMedium
                )
                Spacer(Modifier.height(22.dp))

                if (resumableSession != null) {
                    SunoPillButton(
                        text = if (english) "Resume session (${resumableSession.movementCount})" else "सत्र सुरू ठेवा (${resumableSession.movementCount})",
                        icon = Icons.Default.PlayArrow,
                        onClick = { onResume(resumableSession.id) },
                        modifier = Modifier.fillMaxWidth(),
                        height = 52.dp
                    )
                } else if (lockedSession == null) {
                    SunoPillButton(
                        text = if (english) "Start movement session" else "हालचाल सत्र सुरू करा",
                        icon = Icons.Default.PlayArrow,
                        onClick = onStart,
                        modifier = Modifier.fillMaxWidth(),
                        height = 52.dp
                    )
                    Spacer(Modifier.height(10.dp))
                    SunoAuraPillButton(
                        text = if (english) "Start with AI voice" else "AI आवाजाने सुरू करा",
                        icon = Icons.Default.Mic,
                        onClick = onStartWithVoice,
                        modifier = Modifier.fillMaxWidth(),
                        height = 48.dp
                    )
                }
            }

            Spacer(Modifier.height(14.dp))
            // Signature Suno glowing prompt/voice bar
            SunoPromptActionBar(
                placeholder = if (english) "Start counting or speak 1–10…" else "मोजणी सुरू करा किंवा १–१० बोला…",
                ctaText = if (english) "Voice" else "आवाज",
                onBarClick = { if (resumableSession != null) onResume(resumableSession.id) else onStart() },
                onVoiceClick = onStartWithVoice
            )

            Spacer(Modifier.height(18.dp))
            SunoSectionHeader(title = if (english) "Care room" else "काळजी कक्ष")
            Spacer(Modifier.height(10.dp))
            LazyRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    SunoCoverCard(
                        badge = if (english) "5-1-1 GUIDE" else "५-१-१",
                        title = if (english) "Contraction timer" else "कळा टायमर",
                        subtitle = if (english) "Duration & spacing" else "वेळ आणि अंतर",
                        icon = Icons.Default.Timer,
                        gradientColors = listOf(Color(0xFF9E1F47), Color(0xFFD95519)),
                        onClick = { onOpenCareSection(CareSection.LABOR) }
                    )
                }
                item {
                    SunoCoverCard(
                        badge = if (english) "MCP CARD" else "MCP कार्ड",
                        title = if (english) "Scans & vaccines" else "स्कॅन व लसी",
                        subtitle = if (english) "NT, TIFFA & Td doses" else "NT, TIFFA, Td",
                        icon = Icons.Default.MedicalServices,
                        gradientColors = listOf(Color(0xFF4A1E6B), Color(0xFFBE185D)),
                        onClick = { onOpenCareSection(CareSection.SCANS) }
                    )
                }
                item {
                    SunoCoverCard(
                        badge = if (english) "DAILY" else "दररोज",
                        title = if (english) "Meds & hydration" else "गोळ्या व पाणी",
                        subtitle = if (english) "IFA, Calcium & water" else "लोह, कॅल्शियम व पाणी",
                        icon = Icons.Default.WaterDrop,
                        gradientColors = listOf(Color(0xFF14533D), Color(0xFF0E7490)),
                        onClick = { onOpenCareSection(CareSection.DAILY) }
                    )
                }
                item {
                    SunoCoverCard(
                        badge = if (english) "CHECKLIST" else "यादी",
                        title = if (english) "Hospital bag" else "रुग्णालय बॅग",
                        subtitle = if (english) "Mother, baby & docs" else "आई, बाळ व कागदपत्रे",
                        icon = Icons.Default.WorkOutline,
                        gradientColors = listOf(Color(0xFF7C3AED), Color(0xFFC2410C)),
                        onClick = { onOpenCareSection(CareSection.BAG) }
                    )
                }
            }

            Spacer(Modifier.height(12.dp))
            SunoCard(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                containerColor = palette.successWash.copy(alpha = if (palette.isDark) 0.72f else 0.92f),
                borderColor = palette.success.copy(alpha = 0.42f),
                contentPadding = PaddingValues(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(palette.success.copy(alpha = 0.18f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.ChildCare,
                            contentDescription = null,
                            tint = palette.success,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    Column(Modifier.weight(1f)) {
                        Text(
                            text = if (english) "Baby is here?" else "बाळाचा जन्म झाला?",
                            color = palette.ink,
                            style = MaterialTheme.typography.titleMedium
                        )
                        Text(
                            text = if (english) "Switch to feeds, diapers & UIP/IAP vaccines."
                            else "आहार, झोप व लसीकरण टप्प्यावर जा.",
                            color = palette.inkSoft,
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                    SunoPillButton(
                        text = if (english) "Switch" else "जा",
                        onClick = onBabyArrived,
                        height = 38.dp
                    )
                }
            }

            latestSession?.timeToTenMs?.let { latestTen ->
                Spacer(Modifier.height(12.dp))
                SunoCard(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(22.dp),
                    containerColor = palette.successWash,
                    borderColor = palette.success.copy(alpha = 0.35f),
                    contentPadding = PaddingValues(18.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(Modifier.weight(1f)) {
                            Text(
                                if (english) "LATEST MILESTONE" else "शेवटचा टप्पा",
                                color = palette.success,
                                style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 0.9.sp, fontWeight = FontWeight.SemiBold)
                            )
                            Text(
                                if (english) "10 movements completed" else "१० हालचाली पूर्ण झाल्या",
                                color = palette.ink,
                                style = MaterialTheme.typography.titleMedium,
                                modifier = Modifier.padding(top = 4.dp)
                            )
                        }
                        Text(
                            text = "%.1f".format(latestTen / 60000.0) + (if (english) "m" else " मि"),
                            color = palette.success,
                            style = MaterialTheme.typography.displaySmall
                        )
                    }
                }
            }

            // Compact 7-day rhythm preview card
            if (weekDays.isNotEmpty()) {
                Spacer(Modifier.height(12.dp))
                val fullWeek = remember(weekDays, weekEnd) {
                    val map = weekDays.associateBy { it.date }
                    (6 downTo 0).map { offset ->
                        val d = weekEnd.minusDays(offset.toLong()).toString()
                        DayTotal(d, map[d]?.total ?: 0)
                    }
                }
                val total7 = fullWeek.sumOf { it.total }
                SunoCard(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(22.dp),
                    onClick = onViewHistory,
                    contentPadding = PaddingValues(18.dp)
                ) {
                    Row(
                        Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                if (english) "7-DAY RHYTHM" else "७ दिवसांचा ओघ",
                                color = palette.inkMuted,
                                style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.0.sp)
                            )
                            Text(
                                text = "$total7 " + (if (english) "movements" else "हालचाली"),
                                color = palette.ink,
                                style = MaterialTheme.typography.headlineMedium,
                                modifier = Modifier.padding(top = 2.dp)
                            )
                        }
                        SunoGhostPillButton(
                            text = if (english) "Analytics" else "विश्लेषण",
                            icon = Icons.Default.History,
                            onClick = onViewHistory,
                            height = 36.dp
                        )
                    }
                    Spacer(Modifier.height(14.dp))
                    SunoSevenDayBars(days = fullWeek, modifier = Modifier.fillMaxWidth().height(84.dp))
                }
            }
        }

        // Motion detection review card (fully theme-aware!)
        if (detections.isNotEmpty() || autoDetect) {
            Spacer(Modifier.height(12.dp))
            SunoCard(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                containerColor = palette.surfaceCard,
                borderColor = if (autoDetect) palette.auraOrange.copy(alpha = 0.5f) else palette.hairline,
                contentPadding = PaddingValues(16.dp)
            ) {
                Row(
                    Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        if (english) "Motion assist" else "हालचाल सहाय्य",
                        color = palette.ink,
                        style = MaterialTheme.typography.titleSmall
                    )
                    if (autoDetect) {
                        val ready = autoStatus.contains("Ready", true) || autoStatus.contains("तयार", true)
                        if (ready) {
                            SunoStatusBadge(
                                text = if (english) "READY" else "तयार",
                                color = palette.success,
                                backgroundColor = palette.successWash,
                                showDot = true
                            )
                        } else {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                CircularProgressIndicator(
                                    Modifier.size(13.dp),
                                    color = palette.auraOrange,
                                    strokeWidth = 2.dp
                                )
                                Text(
                                    if (english) "CALIBRATING…" else "कॅलिब्रेट…",
                                    color = palette.auraOrange,
                                    style = MaterialTheme.typography.labelSmall
                                )
                            }
                        }
                    } else {
                        SunoStatusBadge(
                            text = if (english) "OFF" else "बंद",
                            color = palette.inkMuted,
                            backgroundColor = palette.surfaceRaised
                        )
                    }
                }
                Text(
                    if (english) "Sensor spikes are suggestions only. Add only movements you felt."
                    else "सेन्सर नोंदी फक्त सूचना आहेत. जाणवलेल्या हालचालीच जोडा.",
                    color = palette.inkMuted,
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.padding(top = 6.dp)
                )
                Row(
                    Modifier.fillMaxWidth().padding(vertical = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    MiniMetricTile(
                        label = if (english) "Pending" else "ओळखले",
                        value = pending.toString(),
                        modifier = Modifier.weight(1f)
                    )
                    MiniMetricTile(
                        label = if (english) "Confirmed" else "जोडले",
                        value = added.toString(),
                        modifier = Modifier.weight(1f)
                    )
                }
                if (pending > 0) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        SunoPillButton(
                            text = if (english) "Add all" else "सर्व जोडा",
                            onClick = { onConfirmDetections(detections.filter { it.status == "PENDING" }.map { it.id }) },
                            modifier = Modifier.weight(1f),
                            height = 40.dp
                        )
                        SunoSecondaryPillButton(
                            text = if (english) "Dismiss" else "वगळा",
                            onClick = { onDismissDetections(detections.filter { it.status == "PENDING" }.map { it.id }) },
                            modifier = Modifier.weight(1f),
                            height = 40.dp
                        )
                    }
                }
            }
        }

        // Daily session history section
        Spacer(Modifier.height(22.dp))
        SunoSectionHeader(
            title = if (english) "Sessions" else "सत्र नोंदी",
            trailing = {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    GlassCircleIconButton(
                        icon = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                        contentDescription = if (english) "Previous day" else "मागील दिवस",
                        onClick = onPreviousDay,
                        size = 32.dp
                    )
                    Text(
                        text = historyDate.format(trackDateFormatter),
                        color = palette.inkSoft,
                        style = MaterialTheme.typography.labelMedium
                    )
                    GlassCircleIconButton(
                        icon = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                        contentDescription = if (english) "Next day" else "पुढील दिवस",
                        enabled = historyDate.isBefore(LocalDate.now()),
                        onClick = onNextDay,
                        size = 32.dp
                    )
                }
            }
        )
        Spacer(Modifier.height(10.dp))

        if (sessions.isEmpty()) {
            SunoCard(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                contentPadding = PaddingValues(18.dp)
            ) {
                Text(
                    if (english) "No sessions recorded for this day." else "या दिवशी कोणतेही सत्र नोंदलेले नाही.",
                    color = palette.inkMuted,
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        } else {
            Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                sessions.forEach { session ->
                    SunoCard(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(18.dp),
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp)
                    ) {
                        Row(
                            Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(Modifier.weight(1f)) {
                                Text(
                                    text = periodDisplayLabel(session.dayPeriod, english) + " · " + formatSessionTime(session.startedAt),
                                    color = palette.ink,
                                    style = MaterialTheme.typography.titleSmall
                                )
                                Row(
                                    modifier = Modifier.padding(top = 5.dp),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    session.timeToTenMs?.let {
                                        SunoStatusBadge(
                                            text = (if (english) "10 in " else "१० · ") + "%.1f m".format(it / 60000.0),
                                            color = palette.success,
                                            backgroundColor = palette.successWash
                                        )
                                    }
                                    session.strength?.let {
                                        SunoStatusBadge(
                                            text = strengthDisplayLabel(it, english),
                                            color = palette.inkSoft,
                                            backgroundColor = palette.surfaceRaised
                                        )
                                    }
                                }
                            }
                            Text(
                                text = session.movementCount.toString(),
                                color = palette.ink,
                                style = MaterialTheme.typography.headlineMedium
                            )
                        }
                    }
                }
            }
        }

        if (recentLogs.isNotEmpty()) {
            Spacer(Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    if (english) "RECENT" else "अलीकडील",
                    color = palette.inkDim,
                    style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 0.9.sp)
                )
                recentLogs.take(2).forEach { item ->
                    Text(
                        formatSessionTime(item.timestamp) + " · +" + item.count,
                        color = palette.inkMuted,
                        style = MaterialTheme.typography.labelSmall,
                        maxLines = 1
                    )
                }
            }
        }

        // Collapsible Movement Guidance Card
        Spacer(Modifier.height(20.dp))
        SunoCard(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            containerColor = palette.warningWash.copy(alpha = if (palette.isDark) 0.55f else 0.72f),
            borderColor = palette.warning.copy(alpha = 0.32f),
            onClick = { guidanceExpanded = !guidanceExpanded },
            contentPadding = PaddingValues(16.dp)
        ) {
            Row(
                Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    if (english) "MOVEMENT GUIDANCE" else "हालचालींबाबत सूचना",
                    color = palette.warning,
                    style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 0.9.sp, fontWeight = FontWeight.SemiBold)
                )
                Icon(
                    if (guidanceExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                    contentDescription = null,
                    tint = palette.warning,
                    modifier = Modifier.size(18.dp)
                )
            }
            Spacer(Modifier.height(6.dp))
            Text(
                text = if (english) "If movements become less frequent or feel different from your baby's usual pattern, contact your maternity-care professional promptly. Do not wait for the timer."
                else "हालचाली नेहमीपेक्षा कमी किंवा वेगळ्या वाटल्यास वेळ संपण्याची वाट न पाहता त्वरित डॉक्टरांशी संपर्क साधा.",
                color = palette.ink,
                style = MaterialTheme.typography.bodySmall
            )
            AnimatedVisibility(visible = guidanceExpanded) {
                Column(Modifier.padding(top = 8.dp)) {
                    Text(
                        text = if (english) "Choose a quiet time when you usually notice movement. Sit comfortably and count kicks, flutters, rolls, or swishes. Follow the method recommended by your maternity-care team. This app is a personal diary, not a medical device."
                        else "बाळाची हालचाल सहसा जाणवते अशी शांत वेळ निवडा. आरामात बसा आणि लाथा, फडफड, वळणे किंवा सरकणे मोजा. डॉक्टरांनी सांगितलेली मोजणी पद्धत पाळा. हे अॅप वैयक्तिक नोंदवही आहे, वैद्यकीय उपकरण नाही.",
                        color = palette.inkSoft,
                        style = MaterialTheme.typography.bodySmall
                    )
                    TextButton(
                        onClick = {
                            val intent = Intent(
                                Intent.ACTION_VIEW,
                                Uri.parse("https://my.clevelandclinic.org/health/articles/23497-kick-counts")
                            )
                            runCatching { context.startActivity(intent) }
                        },
                        contentPadding = PaddingValues(0.dp)
                    ) {
                        Text(
                            if (english) "Learn more · Cleveland Clinic" else "अधिक माहिती · Cleveland Clinic",
                            color = palette.warning,
                            style = MaterialTheme.typography.labelMedium
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun MiniMetricTile(label: String, value: String, modifier: Modifier = Modifier) {
    val palette = BilanTheme.palette
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(palette.surface)
            .border(1.dp, palette.hairline, RoundedCornerShape(14.dp))
            .padding(vertical = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(value, color = palette.ink, style = MaterialTheme.typography.headlineMedium)
        Text(label, color = palette.inkMuted, style = MaterialTheme.typography.labelSmall)
    }
}

@Composable
fun SunoSevenDayBars(days: List<DayTotal>, modifier: Modifier = Modifier) {
    val palette = BilanTheme.palette
    val maxValue = (days.maxOfOrNull { it.total } ?: 0).coerceAtLeast(1)
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.Bottom
    ) {
        days.forEach { day ->
            val ratio = (day.total.toFloat() / maxValue).coerceIn(0f, 1f)
            val isPeak = day.total > 0 && day.total == maxValue
            Column(
                modifier = Modifier.weight(1f),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Bottom
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(0.65f)
                        .height((56f * ratio).coerceAtLeast(if (day.total > 0) 8f else 4f).dp)
                        .clip(CircleShape)
                        .background(
                            brush = if (isPeak) palette.auraBrush else Brush.linearGradient(
                                listOf(
                                    if (day.total > 0) palette.inkSoft.copy(alpha = 0.65f) else palette.surfaceRaised,
                                    if (day.total > 0) palette.inkSoft.copy(alpha = 0.45f) else palette.surfaceRaised
                                )
                            )
                        )
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = day.date.takeLast(2),
                    color = if (isPeak) palette.ink else palette.inkDim,
                    style = MaterialTheme.typography.labelSmall
                )
            }
        }
    }
}
