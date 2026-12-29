package com.projectbharat.counterapp

import android.Manifest
import android.content.Context
import android.content.Intent
import android.media.AudioManager
import android.media.ToneGenerator
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import com.projectbharat.counterapp.data.BabySession
import com.projectbharat.counterapp.data.CounterLog
import com.projectbharat.counterapp.data.CounterDatabase
import com.projectbharat.counterapp.data.CounterRepository
import com.projectbharat.counterapp.data.SeedData
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Tune
import com.projectbharat.counterapp.ui.components.AppDestination
import com.projectbharat.counterapp.ui.components.AuraBackdrop
import com.projectbharat.counterapp.ui.components.FloatingPillNavBar
import com.projectbharat.counterapp.ui.components.GlassCircleIconButton
import com.projectbharat.counterapp.ui.components.SunoFloatingMiniPlayer
import com.projectbharat.counterapp.ui.components.SunoPillButton
import com.projectbharat.counterapp.ui.screens.BabyMovementScreen
import com.projectbharat.counterapp.ui.screens.CareSection
import com.projectbharat.counterapp.ui.screens.ContractionFormatter
import com.projectbharat.counterapp.ui.screens.ContractionRecord
import com.projectbharat.counterapp.ui.screens.HistoryAnalyticsScreen
import com.projectbharat.counterapp.ui.screens.MoreSettingsScreen
import com.projectbharat.counterapp.ui.screens.PregnancyCareHubScreen
import com.projectbharat.counterapp.ui.screens.exportBilanMonthlyPdf
import com.projectbharat.counterapp.ui.screens.strengthDisplayLabel
import com.projectbharat.counterapp.ui.theme.AppThemeMode
import com.projectbharat.counterapp.ui.theme.BilanAppTheme
import com.projectbharat.counterapp.ui.theme.BilanTheme
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

class MainActivity : ComponentActivity() {
    var launchCounterKind by mutableStateOf<String?>(null)
        private set
    var launchCounterQuickStart by mutableStateOf(false)
        private set
    var launchBabyVoice by mutableStateOf(false)
        private set

    fun consumeLaunchCounterKind() {
        launchCounterKind = null
        launchCounterQuickStart = false
        launchBabyVoice = false
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        if (intent.action == ACTION_OPEN_COUNTER) {
            launchCounterKind = intent.getStringExtra(CounterQuickActions.EXTRA_COUNTER_KIND)
            launchCounterQuickStart = intent.getBooleanExtra("quick_start", false)
            launchBabyVoice = intent.getBooleanExtra("baby_voice", false)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        launchCounterKind = intent.getStringExtra(CounterQuickActions.EXTRA_COUNTER_KIND)
        launchCounterQuickStart = intent.getBooleanExtra("quick_start", false)
        launchBabyVoice = intent.getBooleanExtra("baby_voice", false)
        installSplashScreen()
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        SpeechModelDownloadScheduler.enqueueFirstInstall(this)
        DailyReminderScheduler.rescheduleAll(this)
        SeedData.initialize(this)
        val repo = CounterRepository(CounterDatabase.get(this).dao())
        setContent {
            CounterApp(repo)
        }
    }

    companion object {
        const val ACTION_OPEN_COUNTER = "com.projectbharat.counterapp.action.OPEN_COUNTER"
    }
}

class CounterViewModel(private val repo: CounterRepository) : ViewModel() {
    val categories = repo.categories.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    fun count(id: Long) = repo.today(id)
    fun logsForDay(id: Long, date: LocalDate) = repo.logsForDay(id, date)
    suspend fun updateLog(log: CounterLog) = repo.updateLog(log)
    suspend fun deleteLog(id: Long) = repo.deleteLog(id)
    fun week(id: Long, today: LocalDate) = repo.week(id, today)
    fun averageBabyTimeToTen(id: Long) = repo.averageBabyTimeToTen(id)
    fun sessions(id: Long, date: String) = repo.babySessionsForDay(id, date)
    fun monthSessions(id: Long, month: LocalDate) = repo.babySessionsForMonth(id, month)
    fun latestSession(id: Long) = repo.latestBabySession(id)
    fun detectionsForDay(categoryId: Long, date: String) = repo.babyDetectionsForDay(categoryId, date)
    suspend fun recordDetection(sessionId: Long, timestamp: Long, magnitude: Float) = repo.recordBabyDetection(sessionId, timestamp, magnitude)
    suspend fun confirmDetection(id: Long) = repo.confirmBabyDetection(id)
    suspend fun dismissDetection(id: Long) = repo.dismissBabyDetection(id)
    suspend fun startSession(id: Long) = repo.startBabySession(id)
    suspend fun addMovement(sessionId: Long) = repo.addBabyMovement(sessionId, null)
    suspend fun undoMovement(sessionId: Long) = repo.undoBabyMovement(sessionId)
    suspend fun finishSession(sessionId: Long, strength: String?, note: String?) = repo.finishBabySession(sessionId, strength, note)
    suspend fun updateBabySessionRecord(session: BabySession) = repo.updateBabySessionRecord(session)
    suspend fun resumeSession(sessionId: Long) = repo.resumeBabySession(sessionId)
    suspend fun completeSession(sessionId: Long) = repo.completeExpiredBabySession(sessionId)

    class Factory(private val repo: CounterRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T = CounterViewModel(repo) as T
    }
}

@Composable
fun CounterApp(repo: CounterRepository) {
    val vm: CounterViewModel = viewModel(factory = CounterViewModel.Factory(repo))
    val categories by vm.categories.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val activity = context as? MainActivity
    val app = context.applicationContext as? CounterApplication
    val prefs = remember(context) { context.getSharedPreferences("app_preferences", Context.MODE_PRIVATE) }

    var english by remember { mutableStateOf(prefs.getBoolean("english_language", false)) }
    var themeMode by remember { mutableStateOf(AppThemeMode.fromStorage(prefs.getString("theme_mode", null))) }
    LaunchedEffect(english) { prefs.edit().putBoolean("english_language", english).apply() }
    LaunchedEffect(themeMode) { prefs.edit().putString("theme_mode", themeMode.storageValue).apply() }

    var destination by remember { mutableStateOf(AppDestination.TRACK) }
    var selectedId by remember { mutableLongStateOf(1L) }
    var historyMonth by remember { mutableStateOf(LocalDate.now().withDayOfMonth(1)) }
    var historyDate by remember { mutableStateOf(LocalDate.now()) }
    var voiceModelsDialog by remember { mutableStateOf(false) }
    var finishDialog by remember { mutableStateOf(false) }
    var finalStrength by remember { mutableStateOf("MEDIUM") }
    var finalNote by remember { mutableStateOf("") }
    var clock by remember { mutableLongStateOf(System.currentTimeMillis()) }
    var voiceReady by remember { mutableStateOf(false) }
    val carePrefs = remember(context) { context.getSharedPreferences("pregnancy_care_hub", Context.MODE_PRIVATE) }
    var careSection by remember { mutableStateOf(CareSection.LABOR) }
    var contractionStartMs by remember {
        mutableStateOf(carePrefs.getLong("active_contraction_start", 0L).takeIf { it > 0L })
    }
    var contractions by remember {
        mutableStateOf(ContractionFormatter.parse(carePrefs.getString("contraction_history", null)))
    }
    fun toggleContraction() {
        val started = contractionStartMs
        if (started != null) {
            val ended = System.currentTimeMillis().coerceAtLeast(started + 1000L)
            val updated = listOf(ContractionRecord(started, ended)) + contractions
            contractions = updated
            contractionStartMs = null
            carePrefs.edit()
                .remove("active_contraction_start")
                .putString("contraction_history", ContractionFormatter.serialize(updated))
                .apply()
        } else {
            val now = System.currentTimeMillis()
            contractionStartMs = now
            carePrefs.edit().putLong("active_contraction_start", now).apply()
        }
    }
    val isPro by (app?.subscription?.isProUser ?: flowOf(false)).collectAsStateWithLifecycle(false)
    val scope = rememberCoroutineScope()

    LaunchedEffect(destination, voiceModelsDialog) {
        val manager = OfflineSpeechModelManager(context.applicationContext)
        voiceReady = withContext(Dispatchers.IO) { manager.isInstalled(false) && manager.isInstalled(true) }
    }

    // Proper back-stack navigation across every screen (fixes exiting app on sub-screens)
    BackHandler(enabled = destination != AppDestination.TRACK) {
        destination = when (destination) {
            AppDestination.REMINDERS, AppDestination.BACKUP -> AppDestination.MORE
            else -> AppDestination.TRACK
        }
    }

    val shortcutKind = activity?.launchCounterKind
    val shortcutQuickStart = activity?.launchCounterQuickStart == true
    val shortcutBabyVoice = activity?.launchBabyVoice == true
    var autoStartBabyVoice by remember { mutableStateOf(false) }
    LaunchedEffect(shortcutBabyVoice) { if (shortcutBabyVoice) autoStartBabyVoice = true }

    var showPermissionIntro by remember {
        mutableStateOf(!context.getSharedPreferences("app_setup", Context.MODE_PRIVATE).getBoolean("permission_intro_seen", false))
    }
    val firstRunPermissionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) {
        context.getSharedPreferences("app_setup", Context.MODE_PRIVATE).edit().putBoolean("permission_intro_seen", true).apply()
        showPermissionIntro = false
    }
    val firstRunPermissions = if (Build.VERSION.SDK_INT >= 33) arrayOf(Manifest.permission.POST_NOTIFICATIONS) else emptyArray()

    val haptic = LocalHapticFeedback.current
    val clickTone = remember { runCatching { ToneGenerator(AudioManager.STREAM_SYSTEM, 35) }.getOrNull() }
    DisposableEffect(clickTone) { onDispose { clickTone?.release() } }

    LaunchedEffect(categories) {
        CounterQuickActions.publishShortcuts(context, categories)
        CounterHomeWidget.refresh(context)
        if (categories.isNotEmpty() && categories.none { it.id == selectedId }) {
            selectedId = categories.first().id
        }
    }

    LaunchedEffect(categories, shortcutKind, shortcutQuickStart, shortcutBabyVoice) {
        if (shortcutKind == "BABY") {
            categories.firstOrNull { it.kind == "BABY" }?.let { baby ->
                selectedId = baby.id
                destination = AppDestination.TRACK
                if (shortcutQuickStart) scope.launch { vm.startSession(baby.id) }
                if (shortcutBabyVoice) autoStartBabyVoice = true
            }
        }
        if (shortcutKind != null) activity?.consumeLaunchCounterKind()
    }

    val selected = categories.firstOrNull { it.id == selectedId } ?: categories.firstOrNull()
    val countFlow = remember(selected?.id) { selected?.let { vm.count(it.id) } ?: flowOf(0) }
    val weekEnd = Instant.ofEpochMilli(clock).atZone(ZoneId.systemDefault()).toLocalDate()
    val weekFlow = remember(selected?.id, weekEnd) { selected?.let { vm.week(it.id, weekEnd) } ?: flowOf(emptyList()) }
    val averageFlow = remember(selected?.id) { selected?.let { vm.averageBabyTimeToTen(it.id) } ?: flowOf(null) }
    val sessionFlow = remember(selected?.id, historyDate) { selected?.let { vm.sessions(it.id, historyDate.toString()) } ?: flowOf(emptyList()) }
    val historyLogsFlow = remember(selected?.id, historyDate) { selected?.let { vm.logsForDay(it.id, historyDate) } ?: flowOf(emptyList()) }
    val latestFlow = remember(selected?.id) { selected?.let { vm.latestSession(it.id) } ?: flowOf(null) }
    val monthFlow = remember(selected?.id, historyMonth) { selected?.let { vm.monthSessions(it.id, historyMonth) } ?: flowOf(emptyList()) }
    val detectionFlow = remember(selected?.id, historyDate) { selected?.let { vm.detectionsForDay(it.id, historyDate.toString()) } ?: flowOf(emptyList()) }

    val count by countFlow.collectAsStateWithLifecycle(0)
    LaunchedEffect(count, selected?.id) { CounterHomeWidget.refresh(context) }
    val days by weekFlow.collectAsStateWithLifecycle(emptyList())
    val average by averageFlow.collectAsStateWithLifecycle(null)
    val sessions by sessionFlow.collectAsStateWithLifecycle(emptyList())
    val historyLogs by historyLogsFlow.collectAsStateWithLifecycle(emptyList())
    val latestSession by latestFlow.collectAsStateWithLifecycle(null)
    val monthSessions by monthFlow.collectAsStateWithLifecycle(emptyList())
    val detections by detectionFlow.collectAsStateWithLifecycle(emptyList())
    val voiceState by BabyVoiceService.state.collectAsStateWithLifecycle()

    val activeSession = latestSession?.takeIf { it.endedAt == null && clock < it.startedAt + CounterRepository.TWO_HOURS_MS }
    val resumableSession = latestSession?.takeIf { it.endedAt != null && clock < it.startedAt + CounterRepository.TWO_HOURS_MS }
    val lockedSession = latestSession?.takeIf { clock < it.startedAt + CounterRepository.TWO_HOURS_MS }

    // Live 1-second session & contraction timer tick
    LaunchedEffect(activeSession?.id, contractionStartMs) {
        while (activeSession != null || contractionStartMs != null) {
            clock = System.currentTimeMillis()
            delay(1000L)
        }
        clock = System.currentTimeMillis()
    }

    LaunchedEffect(latestSession?.id, clock) {
        latestSession?.let {
            if (it.endedAt == null && clock >= it.startedAt + CounterRepository.TWO_HOURS_MS) {
                vm.completeSession(it.id)
            }
        }
    }

    LaunchedEffect(activeSession?.id, activeSession?.movementCount, english, showPermissionIntro) {
        if (activeSession != null && selected != null) {
            BabySessionNotification.show(context, activeSession.id, selected.id, activeSession.movementCount, english)
        } else {
            QuickActionsNotification.showIfIdle(context)
        }
    }
    LaunchedEffect(activeSession?.id) { if (activeSession == null) autoStartBabyVoice = false }
    val remainingMs = activeSession?.let { (it.startedAt + CounterRepository.TWO_HOURS_MS - clock).coerceAtLeast(0L) } ?: 0L

    BilanAppTheme(mode = themeMode) {
        val palette = BilanTheme.palette
        SideEffect {
            val barStyle = if (palette.isDark) {
                SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
            } else {
                SystemBarStyle.light(android.graphics.Color.TRANSPARENT, android.graphics.Color.TRANSPARENT)
            }
            activity?.enableEdgeToEdge(statusBarStyle = barStyle, navigationBarStyle = barStyle)
        }

        if (showPermissionIntro) {
            AlertDialog(
                onDismissRequest = {
                    context.getSharedPreferences("app_setup", Context.MODE_PRIVATE).edit().putBoolean("permission_intro_seen", true).apply()
                    showPermissionIntro = false
                },
                containerColor = palette.surface,
                title = {
                    Text(
                        if (english) "Welcome to Bilan" else "Bilan मध्ये स्वागत आहे",
                        color = palette.ink,
                        style = MaterialTheme.typography.headlineMedium
                    )
                },
                text = {
                    Text(
                        if (english) "Allow notifications to keep live session controls and daily reminders visible. Microphone permission is requested only if you turn on offline AI voice counting."
                        else "सत्र नियंत्रण आणि दैनिक स्मरणपत्रांसाठी सूचनांना परवानगी द्या. ऑफलाइन AI आवाज मोजणी सुरू केल्यावरच मायक्रोफोनची परवानगी मागितली जाईल.",
                        color = palette.inkSoft,
                        style = MaterialTheme.typography.bodyMedium
                    )
                },
                confirmButton = {
                    SunoPillButton(
                        text = if (english) "Continue" else "पुढे",
                        onClick = {
                            if (firstRunPermissions.isNotEmpty()) {
                                firstRunPermissionLauncher.launch(firstRunPermissions)
                            } else {
                                context.getSharedPreferences("app_setup", Context.MODE_PRIVATE).edit().putBoolean("permission_intro_seen", true).apply()
                                showPermissionIntro = false
                            }
                        },
                        height = 42.dp
                    )
                },
                dismissButton = {
                    TextButton(onClick = {
                        context.getSharedPreferences("app_setup", Context.MODE_PRIVATE).edit().putBoolean("permission_intro_seen", true).apply()
                        showPermissionIntro = false
                    }) { Text(if (english) "Not now" else "आत्ता नको", color = palette.inkMuted) }
                }
            )
        }

        if (voiceModelsDialog) {
            VoiceModelsDialog(english = english, onDismiss = { voiceModelsDialog = false })
        }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(palette.canvas)
        ) {
            // Signature Suno ambient radial aura backdrop
            AuraBackdrop(
                intensity = if (destination == AppDestination.TRACK) 1f else 0.45f,
                active = activeSession != null || voiceState.active
            )

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .padding(horizontal = 18.dp)
            ) {
                // Sleek minimal top bar
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp, bottom = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Image(
                        painter = painterResource(
                            id = if (palette.isDark) R.drawable.bilan_header_logo_dark else R.drawable.bilan_header_logo_light
                        ),
                        contentDescription = "Bilan Pregnancy Tracker",
                        colorFilter = ColorFilter.tint(palette.ink),
                        modifier = Modifier.width(86.dp).height(28.dp),
                        contentScale = ContentScale.Fit
                    )
                    Spacer(Modifier.weight(1f))
                    Surface(
                        shape = CircleShape,
                        color = palette.surface.copy(alpha = 0.85f),
                        border = BorderStroke(1.dp, palette.hairline),
                        modifier = Modifier
                            .clip(CircleShape)
                            .clickable { english = !english }
                    ) {
                        Text(
                            text = if (english) "मराठी" else "EN",
                            color = palette.ink,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                        )
                    }
                    Spacer(Modifier.width(8.dp))
                    GlassCircleIconButton(
                        icon = Icons.Default.Tune,
                        contentDescription = if (english) "Studio & settings" else "सेटिंग्ज",
                        onClick = { destination = AppDestination.MORE },
                        size = 36.dp
                    )
                }

                Box(Modifier.weight(1f)) {
                    Crossfade(
                        targetState = destination,
                        animationSpec = tween(200),
                        label = "destinationFade"
                    ) { target ->
                        when (target) {
                            AppDestination.TRACK -> if (selected != null) {
                                BabyMovementScreen(
                                    autoStartVoice = autoStartBabyVoice,
                                    onAutoStartVoiceConsumed = { autoStartBabyVoice = false },
                                    english = english,
                                    clock = clock,
                                    latestSession = latestSession,
                                    activeSession = activeSession,
                                    resumableSession = resumableSession,
                                    lockedSession = lockedSession,
                                    remainingMs = remainingMs,
                                    weekDays = days,
                                    weekEnd = weekEnd,
                                    sessions = sessions,
                                    detections = detections,
                                    recentLogs = historyLogs,
                                    onViewHistory = {
                                        historyMonth = LocalDate.now().withDayOfMonth(1)
                                        destination = AppDestination.HISTORY
                                    },
                                    onOpenCareSection = { section ->
                                        careSection = section
                                        destination = AppDestination.CARE
                                    },
                                    historyDate = historyDate,
                                    onPreviousDay = { historyDate = historyDate.minusDays(1) },
                                    onNextDay = { if (historyDate.isBefore(LocalDate.now())) historyDate = historyDate.plusDays(1) },
                                    onStart = { scope.launch { vm.startSession(selected.id) } },
                                    onStartWithVoice = {
                                        scope.launch {
                                            vm.startSession(selected.id)
                                            autoStartBabyVoice = true
                                        }
                                    },
                                    onResume = { sessionId -> scope.launch { vm.resumeSession(sessionId) } },
                                    onTap = { sessionId ->
                                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                        clickTone?.startTone(ToneGenerator.TONE_PROP_BEEP, 55)
                                        scope.launch { vm.addMovement(sessionId) }
                                    },
                                    onUndo = { sessionId -> scope.launch { vm.undoMovement(sessionId) } },
                                    onFinish = {
                                        finalStrength = activeSession?.strength ?: "MEDIUM"
                                        finalNote = activeSession?.note.orEmpty()
                                        finishDialog = true
                                    },
                                    onAutoMovement = { sessionId, timestamp, magnitude ->
                                        scope.launch { vm.recordDetection(sessionId, timestamp, magnitude) }
                                    },
                                    onConfirmDetections = { ids -> scope.launch { ids.forEach { vm.confirmDetection(it) } } },
                                    onDismissDetections = { ids -> scope.launch { ids.forEach { vm.dismissDetection(it) } } }
                                )
                            }

                            AppDestination.TIMELINE -> PregnancyCalculatorScreen(english = english)

                            AppDestination.CARE -> PregnancyCareHubScreen(
                                english = english,
                                initialSection = careSection,
                                clock = clock,
                                contractionStartMs = contractionStartMs,
                                contractions = contractions,
                                onToggleContraction = { toggleContraction() },
                                onClearContractions = {
                                    contractions = emptyList()
                                    carePrefs.edit().remove("contraction_history").apply()
                                },
                                onDeleteContraction = { startMs ->
                                    val updated = contractions.filterNot { it.startedAtMs == startMs }
                                    contractions = updated
                                    carePrefs.edit().putString("contraction_history", ContractionFormatter.serialize(updated)).apply()
                                }
                            )

                            AppDestination.HISTORY -> if (selected != null) {
                                HistoryAnalyticsScreen(
                                    english = english,
                                    month = historyMonth,
                                    weekEnd = weekEnd,
                                    weekDays = days,
                                    averageTimeToTenMs = average,
                                    sessions = monthSessions,
                                    onPreviousMonth = { historyMonth = historyMonth.minusMonths(1) },
                                    onNextMonth = {
                                        if (historyMonth.isBefore(LocalDate.now().withDayOfMonth(1))) {
                                            historyMonth = historyMonth.plusMonths(1)
                                        }
                                    },
                                    onExportPdf = {
                                        exportBilanMonthlyPdf(
                                            context = context,
                                            titleMr = selected.titleMr,
                                            titleEn = selected.titleEn,
                                            month = historyMonth,
                                            sessions = monthSessions,
                                            english = english
                                        )
                                    },
                                    onEditSession = { session -> scope.launch { vm.updateBabySessionRecord(session) } }
                                )
                            }

                            AppDestination.MORE -> MoreSettingsScreen(
                                english = english,
                                themeMode = themeMode,
                                voiceReady = voiceReady,
                                isPro = isPro,
                                onLanguageChange = { english = it },
                                onThemeChange = { themeMode = it },
                                onOpenReminders = { destination = AppDestination.REMINDERS },
                                onOpenBackup = { destination = AppDestination.BACKUP },
                                onOpenVoiceSetup = { voiceModelsDialog = true }
                            )

                            AppDestination.REMINDERS -> ReminderSettingsScreen(
                                english = english,
                                onBack = { destination = AppDestination.MORE }
                            )

                            AppDestination.BACKUP -> BackupAndSyncScreen(
                                english = english,
                                onBack = { destination = AppDestination.MORE }
                            )
                        }
                    }
                }
            }

            // Suno-style floating mini-player + floating pill bottom navigation bar
            val showContractionMini = contractionStartMs != null && destination != AppDestination.CARE
            val showSessionMini = !showContractionMini && activeSession != null && destination != AppDestination.TRACK
            Column(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .navigationBarsPadding(),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                AnimatedVisibility(
                    visible = showContractionMini || showSessionMini,
                    enter = fadeIn(tween(180)) + slideInVertically { it / 2 },
                    exit = fadeOut(tween(160)) + slideOutVertically { it / 2 }
                ) {
                    if (showContractionMini) {
                        val cSec = contractionStartMs?.let { ((clock - it) / 1000L).coerceAtLeast(0L) } ?: 0L
                        SunoFloatingMiniPlayer(
                            title = if (english) "Contraction active" else "कळ सुरू आहे",
                            subtitle = ContractionFormatter.formatDuration(cSec) + " · " + (if (english) "Tap to open timer" else "टायमर उघडा"),
                            actionLabel = if (english) "Stop" else "थांबवा",
                            isStopAction = true,
                            isVoiceActive = false,
                            onOpen = {
                                careSection = CareSection.LABOR
                                destination = AppDestination.CARE
                            },
                            onAction = { toggleContraction() }
                        )
                    } else if (activeSession != null) {
                        val elapsedSec = ((clock - activeSession.startedAt) / 1000L).coerceAtLeast(0L)
                        SunoFloatingMiniPlayer(
                            title = if (voiceState.active) {
                                if (english) "AI voice listening" else "AI आवाज ऐकत आहे"
                            } else {
                                if (english) "Movement session" else "हालचाल सत्र सुरू"
                            },
                            subtitle = "${activeSession.movementCount} " +
                                (if (english) "moves · " else "हालचाली · ") +
                                ContractionFormatter.formatDuration(elapsedSec),
                            actionLabel = if (voiceState.active) (if (english) "Stop" else "बंद") else "+1",
                            isStopAction = voiceState.active,
                            isVoiceActive = voiceState.active,
                            onOpen = { destination = AppDestination.TRACK },
                            onAction = {
                                if (voiceState.active) {
                                    BabyVoiceService.stop(context)
                                } else {
                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                    clickTone?.startTone(ToneGenerator.TONE_PROP_BEEP, 55)
                                    scope.launch { vm.addMovement(activeSession.id) }
                                }
                            }
                        )
                    }
                }

                FloatingPillNavBar(
                    current = destination,
                    english = english,
                    sessionActive = activeSession != null,
                    voiceActive = voiceState.active,
                    onSelect = { next ->
                        if (next == AppDestination.HISTORY) {
                            historyMonth = LocalDate.now().withDayOfMonth(1)
                        }
                        destination = next
                    },
                    onCenterAction = {
                        when {
                            voiceState.active -> BabyVoiceService.stop(context)
                            activeSession != null -> {
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                clickTone?.startTone(ToneGenerator.TONE_PROP_BEEP, 55)
                                scope.launch { vm.addMovement(activeSession.id) }
                                destination = AppDestination.TRACK
                            }
                            resumableSession != null -> {
                                scope.launch { vm.resumeSession(resumableSession.id) }
                                destination = AppDestination.TRACK
                            }
                            selected != null -> {
                                scope.launch {
                                    vm.startSession(selected.id)
                                    autoStartBabyVoice = true
                                }
                                destination = AppDestination.TRACK
                            }
                        }
                    }
                )
            }
        }

        if (finishDialog && activeSession != null) {
            AlertDialog(
                onDismissRequest = { finishDialog = false },
                containerColor = palette.surface,
                title = {
                    Text(
                        if (english) "Finish session" else "सत्र पूर्ण करा",
                        color = palette.ink,
                        style = MaterialTheme.typography.headlineMedium
                    )
                },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text(
                            if (english) "How strong did the ${activeSession.movementCount} movements feel?"
                            else "या सत्रातील ${activeSession.movementCount} हालचालींची ताकद कशी जाणवली?",
                            color = palette.inkSoft,
                            style = MaterialTheme.typography.bodyMedium
                        )
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf("LIGHT", "MEDIUM", "STRONG").forEach { value ->
                                val isSelected = finalStrength == value
                                Surface(
                                    shape = CircleShape,
                                    color = if (isSelected) palette.primaryPill else palette.surfaceRaised,
                                    border = BorderStroke(1.dp, if (isSelected) palette.primaryPill else palette.hairline),
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(CircleShape)
                                        .clickable { finalStrength = value }
                                ) {
                                    Box(Modifier.padding(vertical = 10.dp), contentAlignment = Alignment.Center) {
                                        Text(
                                            strengthDisplayLabel(value, english),
                                            color = if (isSelected) palette.onPrimaryPill else palette.inkMuted,
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                    }
                                }
                            }
                        }
                        OutlinedTextField(
                            value = finalNote,
                            onValueChange = { finalNote = it.take(240) },
                            label = { Text(if (english) "Note (optional)" else "टीप (पर्यायी)") },
                            placeholder = { Text(if (english) "e.g., After lunch, resting on left side" else "उदा. जेवणानंतर, डाव्या कुशीवर") },
                            maxLines = 3,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                },
                confirmButton = {
                    SunoPillButton(
                        text = if (english) "Save session" else "जतन करा",
                        onClick = {
                            scope.launch {
                                vm.finishSession(activeSession.id, finalStrength, finalNote)
                            }
                            finishDialog = false
                        },
                        height = 42.dp
                    )
                },
                dismissButton = {
                    TextButton(onClick = { finishDialog = false }) {
                        Text(if (english) "Cancel" else "रद्द", color = palette.inkMuted)
                    }
                }
            )
        }
    }
}
