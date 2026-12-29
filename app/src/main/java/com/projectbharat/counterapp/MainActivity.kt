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
import android.app.DatePickerDialog
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.ChildCare
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.MedicalServices
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.RadioButtonChecked
import androidx.compose.material.icons.filled.ShowChart
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.WaterDrop
import com.projectbharat.counterapp.lifecycle.FeedEntry
import com.projectbharat.counterapp.lifecycle.LifeStage
import com.projectbharat.counterapp.lifecycle.LifecyclePrefs
import com.projectbharat.counterapp.ui.components.AppDestination
import com.projectbharat.counterapp.ui.components.AuraBackdrop
import com.projectbharat.counterapp.ui.components.GlassCircleIconButton
import com.projectbharat.counterapp.ui.components.NavTabSpec
import com.projectbharat.counterapp.ui.components.StageFloatingPillNavBar
import com.projectbharat.counterapp.ui.components.SunoFloatingMiniPlayer
import com.projectbharat.counterapp.ui.components.SunoPillButton
import com.projectbharat.counterapp.ui.screens.BabyCareScreen
import com.projectbharat.counterapp.ui.screens.BabyMovementScreen
import com.projectbharat.counterapp.ui.screens.BabyTab
import com.projectbharat.counterapp.ui.screens.CareSection
import com.projectbharat.counterapp.ui.screens.ContractionFormatter
import com.projectbharat.counterapp.ui.screens.ContractionRecord
import com.projectbharat.counterapp.ui.screens.CycleTab
import com.projectbharat.counterapp.ui.screens.CycleTrackerScreen
import com.projectbharat.counterapp.ui.screens.HistoryAnalyticsScreen
import com.projectbharat.counterapp.ui.screens.MoreSettingsScreen
import com.projectbharat.counterapp.ui.screens.PregnancyCareHubScreen
import com.projectbharat.counterapp.ui.screens.exportBilanMonthlyPdf
import com.projectbharat.counterapp.ui.screens.exportCycleSummaryPdf
import com.projectbharat.counterapp.ui.screens.exportPediatricSummaryPdf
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
    val lifecycleStore = remember(context) { LifecyclePrefs(context) }
    var lifeStage by remember { mutableStateOf(lifecycleStore.stage()) }
    var cycleTab by remember { mutableStateOf(CycleTab.WHEEL) }
    var babyTab by remember { mutableStateOf(BabyTab.FEED) }
    var babyName by remember { mutableStateOf(lifecycleStore.babyName()) }
    var feeds by remember { mutableStateOf(lifecycleStore.feedEntries()) }
    var feedSide by remember { mutableStateOf(lifecycleStore.prefs.getString("feed_side", "L") ?: "L") }
    var feedStartMs by remember {
        mutableStateOf(lifecycleStore.prefs.getLong("active_feed_start", 0L).takeIf { it > 0L })
    }
    var sleepStartMs by remember {
        mutableStateOf(lifecycleStore.prefs.getLong("active_sleep_start", 0L).takeIf { it > 0L })
    }
    var showBabyDobDialog by remember { mutableStateOf(false) }

    fun setFeedSide(side: String) {
        feedSide = side
        lifecycleStore.prefs.edit().putString("feed_side", side).apply()
    }

    fun toggleFeed() {
        val started = feedStartMs
        val now = System.currentTimeMillis()
        if (started != null) {
            val mins = ((now - started) / 60000L).coerceAtLeast(1L)
            val sideLabel = if (feedSide == "L") {
                if (english) "Left" else "डावी"
            } else {
                if (english) "Right" else "उजवी"
            }
            val updated = listOf(FeedEntry(now, "$sideLabel · ${mins}m", "Breastfeed")) + feeds
            feeds = updated
            feedStartMs = null
            lifecycleStore.prefs.edit().remove("active_feed_start").apply()
            lifecycleStore.setFeedEntries(updated)
        } else {
            feedStartMs = now
            lifecycleStore.prefs.edit().putLong("active_feed_start", now).apply()
        }
    }

    fun logBottleMl(ml: Int) {
        val now = System.currentTimeMillis()
        val label = if (english) "Bottle · $ml ml" else "बाटली · $ml ml"
        val updated = listOf(FeedEntry(now, label, "Bottle")) + feeds
        feeds = updated
        lifecycleStore.setFeedEntries(updated)
    }

    fun toggleSleep() {
        val started = sleepStartMs
        if (started != null) {
            val mins = ((System.currentTimeMillis() - started) / 60000L).coerceAtLeast(1L)
            sleepStartMs = null
            lifecycleStore.prefs.edit()
                .remove("active_sleep_start")
                .putLong("last_sleep_min", mins)
                .apply()
        } else {
            val now = System.currentTimeMillis()
            sleepStartMs = now
            lifecycleStore.prefs.edit().putLong("active_sleep_start", now).apply()
        }
    }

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

    // Proper back-stack navigation across every stage and screen
    val canNavigateBack = destination != AppDestination.TRACK ||
        (lifeStage == LifeStage.CYCLE && cycleTab != CycleTab.WHEEL) ||
        (lifeStage == LifeStage.BABY_CARE && babyTab != BabyTab.FEED)
    BackHandler(enabled = canNavigateBack) {
        when {
            destination == AppDestination.REMINDERS || destination == AppDestination.BACKUP -> destination = AppDestination.MORE
            destination == AppDestination.MORE -> destination = AppDestination.TRACK
            lifeStage == LifeStage.CYCLE && cycleTab != CycleTab.WHEEL -> cycleTab = CycleTab.WHEEL
            lifeStage == LifeStage.BABY_CARE && babyTab != BabyTab.FEED -> babyTab = BabyTab.FEED
            else -> destination = AppDestination.TRACK
        }
    }

    LaunchedEffect(showBabyDobDialog) {
        if (showBabyDobDialog) {
            val today = LocalDate.now()
            DatePickerDialog(
                context,
                { _, y, m, d ->
                    val picked = LocalDate.of(y, m + 1, d)
                    lifecycleStore.setBabyDob(picked)
                    lifecycleStore.setStage(LifeStage.BABY_CARE)
                    lifeStage = LifeStage.BABY_CARE
                    babyTab = BabyTab.FEED
                    destination = AppDestination.TRACK
                    showBabyDobDialog = false
                },
                today.year,
                today.monthValue - 1,
                today.dayOfMonth
            ).apply {
                datePicker.maxDate = System.currentTimeMillis()
                setOnCancelListener { showBabyDobDialog = false }
                setOnDismissListener { showBabyDobDialog = false }
            }.show()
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
                lifeStage = LifeStage.PREGNANCY
                lifecycleStore.setStage(LifeStage.PREGNANCY)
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

    // Live 1-second timer tick for movement sessions, contractions, feeding & sleep
    LaunchedEffect(activeSession?.id, contractionStartMs, feedStartMs, sleepStartMs) {
        while (activeSession != null || contractionStartMs != null || feedStartMs != null || sleepStartMs != null) {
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
                active = activeSession != null || voiceState.active || contractionStartMs != null || feedStartMs != null || sleepStartMs != null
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
                        targetState = destination to lifeStage,
                        animationSpec = tween(200),
                        label = "stageDestinationFade"
                    ) { (target, stage) ->
                        when {
                            target == AppDestination.MORE -> MoreSettingsScreen(
                                english = english,
                                themeMode = themeMode,
                                lifeStage = lifeStage,
                                babyName = babyName,
                                voiceReady = voiceReady,
                                isPro = isPro,
                                onLanguageChange = { english = it },
                                onThemeChange = { themeMode = it },
                                onLifeStageChange = { next ->
                                    lifeStage = next
                                    lifecycleStore.setStage(next)
                                },
                                onBabyNameChange = { next ->
                                    babyName = next
                                    lifecycleStore.setBabyName(next)
                                },
                                onOpenReminders = { destination = AppDestination.REMINDERS },
                                onOpenBackup = { destination = AppDestination.BACKUP },
                                onOpenVoiceSetup = { voiceModelsDialog = true }
                            )

                            target == AppDestination.REMINDERS -> ReminderSettingsScreen(
                                english = english,
                                onBack = { destination = AppDestination.MORE }
                            )

                            target == AppDestination.BACKUP -> BackupAndSyncScreen(
                                english = english,
                                onBack = { destination = AppDestination.MORE }
                            )

                            stage == LifeStage.CYCLE -> CycleTrackerScreen(
                                english = english,
                                activeTab = cycleTab,
                                onSelectTab = { cycleTab = it },
                                onSwitchToPregnancy = { lmp ->
                                    context.getSharedPreferences("pregnancy_dates", Context.MODE_PRIVATE)
                                        .edit()
                                        .putString("method", "LMP")
                                        .putString("date_LMP", lmp.toString())
                                        .putString("cycle", lifecycleStore.cycleLength().toString())
                                        .apply()
                                    lifecycleStore.setStage(LifeStage.PREGNANCY)
                                    lifeStage = LifeStage.PREGNANCY
                                    destination = AppDestination.TIMELINE
                                },
                                onExportCyclePdf = { avg, period, hist, syms ->
                                    exportCycleSummaryPdf(context, avg, period, hist, syms, english)
                                }
                            )

                            stage == LifeStage.BABY_CARE -> BabyCareScreen(
                                english = english,
                                activeTab = babyTab,
                                onSelectTab = { babyTab = it },
                                clock = clock,
                                babyName = babyName,
                                feeds = feeds,
                                feedSide = feedSide,
                                feedStartMs = feedStartMs,
                                sleepStartMs = sleepStartMs,
                                onSetFeedSide = { setFeedSide(it) },
                                onToggleFeed = { toggleFeed() },
                                onToggleSleep = { toggleSleep() },
                                onLogBottleMl = { ml -> logBottleMl(ml) },
                                onExportPediatricPdf = { name, dob, ageW, plan, done, growth ->
                                    exportPediatricSummaryPdf(context, name, dob, ageW, plan, done, growth, english)
                                }
                            )

                            target == AppDestination.TIMELINE -> PregnancyCalculatorScreen(english = english)

                            target == AppDestination.CARE -> PregnancyCareHubScreen(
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

                            target == AppDestination.HISTORY -> if (selected != null) {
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

                            else -> if (selected != null) {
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
                                    onBabyArrived = { showBabyDobDialog = true },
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
                        }
                    }
                }
            }

            // Multi-stage Suno floating mini-player + stage-tailored pill bottom navigation bar
            val viewingCare = lifeStage == LifeStage.PREGNANCY && destination == AppDestination.CARE
            val viewingTrack = lifeStage == LifeStage.PREGNANCY && destination == AppDestination.TRACK
            val viewingBabyFeed = lifeStage == LifeStage.BABY_CARE &&
                destination != AppDestination.MORE &&
                destination != AppDestination.REMINDERS &&
                destination != AppDestination.BACKUP &&
                babyTab == BabyTab.FEED

            val showContractionMini = contractionStartMs != null && !viewingCare
            val showFeedMini = !showContractionMini && feedStartMs != null && !viewingBabyFeed
            val showSleepMini = !showContractionMini && !showFeedMini && sleepStartMs != null && !viewingBabyFeed
            val showSessionMini = !showContractionMini && !showFeedMini && !showSleepMini && activeSession != null && !viewingTrack

            Column(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .navigationBarsPadding(),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                AnimatedVisibility(
                    visible = showContractionMini || showFeedMini || showSleepMini || showSessionMini,
                    enter = fadeIn(tween(180)) + slideInVertically { it / 2 },
                    exit = fadeOut(tween(160)) + slideOutVertically { it / 2 }
                ) {
                    when {
                        showContractionMini -> {
                            val cSec = contractionStartMs?.let { ((clock - it) / 1000L).coerceAtLeast(0L) } ?: 0L
                            SunoFloatingMiniPlayer(
                                title = if (english) "Contraction active" else "कळ सुरू आहे",
                                subtitle = ContractionFormatter.formatDuration(cSec) + " · " + (if (english) "Tap to open timer" else "टायमर उघडा"),
                                actionLabel = if (english) "Stop" else "थांबवा",
                                isStopAction = true,
                                isVoiceActive = false,
                                onOpen = {
                                    lifeStage = LifeStage.PREGNANCY
                                    careSection = CareSection.LABOR
                                    destination = AppDestination.CARE
                                },
                                onAction = { toggleContraction() }
                            )
                        }
                        showFeedMini -> {
                            val fSec = feedStartMs?.let { ((clock - it) / 1000L).coerceAtLeast(0L) } ?: 0L
                            val sideTitle = if (feedSide == "L") {
                                if (english) "Left feed active" else "डावी बाजू सुरू"
                            } else {
                                if (english) "Right feed active" else "उजवी बाजू सुरू"
                            }
                            SunoFloatingMiniPlayer(
                                title = sideTitle,
                                subtitle = ContractionFormatter.formatDuration(fSec) + " · " + (if (english) "Tap to open baby feed" else "आहार टायमर उघडा"),
                                actionLabel = if (english) "Save" else "जतन",
                                isStopAction = true,
                                isVoiceActive = false,
                                onOpen = {
                                    lifeStage = LifeStage.BABY_CARE
                                    babyTab = BabyTab.FEED
                                    destination = AppDestination.TRACK
                                },
                                onAction = { toggleFeed() }
                            )
                        }
                        showSleepMini -> {
                            val sSec = sleepStartMs?.let { ((clock - it) / 1000L).coerceAtLeast(0L) } ?: 0L
                            SunoFloatingMiniPlayer(
                                title = if (english) "Baby sleeping" else "बाळ झोपले आहे",
                                subtitle = ContractionFormatter.formatDuration(sSec) + " · " + (if (english) "Tap to open sleep timer" else "झोप टायमर उघडा"),
                                actionLabel = if (english) "Wake" else "उठले",
                                isStopAction = true,
                                isVoiceActive = false,
                                onOpen = {
                                    lifeStage = LifeStage.BABY_CARE
                                    babyTab = BabyTab.FEED
                                    destination = AppDestination.TRACK
                                },
                                onAction = { toggleSleep() }
                            )
                        }
                        activeSession != null -> {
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
                                onOpen = {
                                    lifeStage = LifeStage.PREGNANCY
                                    destination = AppDestination.TRACK
                                },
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
                }

                val isStudioOverlay = destination == AppDestination.MORE ||
                    destination == AppDestination.REMINDERS ||
                    destination == AppDestination.BACKUP

                val navTabs = when (lifeStage) {
                    LifeStage.CYCLE -> listOf(
                        NavTabSpec("wheel", if (english) "Wheel" else "चक्र", Icons.Default.RadioButtonChecked),
                        NavTabSpec("log", if (english) "Log" else "नोंद", Icons.Default.EditNote),
                        NavTabSpec("trends", if (english) "Trends" else "अहवाल", Icons.Default.ShowChart),
                        NavTabSpec("studio", if (english) "Studio" else "सेटिंग्ज", Icons.Default.Tune)
                    )
                    LifeStage.PREGNANCY -> listOf(
                        NavTabSpec("track", if (english) "Track" else "मोजणी", Icons.Default.RadioButtonChecked),
                        NavTabSpec("timeline", if (english) "Timeline" else "कालरेषा", Icons.Default.CalendarMonth),
                        NavTabSpec("care", if (english) "Care" else "काळजी", Icons.Default.FavoriteBorder),
                        NavTabSpec("history", if (english) "History" else "इतिहास", Icons.Default.BarChart)
                    )
                    LifeStage.BABY_CARE -> listOf(
                        NavTabSpec("feed", if (english) "Feed" else "आहार", Icons.Default.ChildCare),
                        NavTabSpec("vaccines", if (english) "Vaccines" else "लसी", Icons.Default.MedicalServices),
                        NavTabSpec("growth", if (english) "Growth" else "वाढ", Icons.Default.ShowChart),
                        NavTabSpec("mom", if (english) "Mom" else "आई", Icons.Default.FavoriteBorder)
                    )
                }

                val selectedNavKey = when {
                    isStudioOverlay && lifeStage == LifeStage.CYCLE -> "studio"
                    isStudioOverlay -> ""
                    lifeStage == LifeStage.CYCLE -> when (cycleTab) {
                        CycleTab.WHEEL -> "wheel"
                        CycleTab.LOG -> "log"
                        CycleTab.TRENDS -> "trends"
                    }
                    lifeStage == LifeStage.BABY_CARE -> when (babyTab) {
                        BabyTab.FEED -> "feed"
                        BabyTab.VACCINES -> "vaccines"
                        BabyTab.GROWTH -> "growth"
                        BabyTab.MOM -> "mom"
                    }
                    else -> when (destination) {
                        AppDestination.TIMELINE -> "timeline"
                        AppDestination.CARE -> "care"
                        AppDestination.HISTORY -> "history"
                        else -> "track"
                    }
                }

                val centerIcon = when (lifeStage) {
                    LifeStage.CYCLE -> Icons.Default.Add
                    LifeStage.BABY_CARE -> Icons.Default.WaterDrop
                    LifeStage.PREGNANCY -> if (activeSession != null) Icons.Default.Add else Icons.Default.Mic
                }
                val centerDesc = when (lifeStage) {
                    LifeStage.CYCLE -> if (english) "Log today" else "आजची नोंद"
                    LifeStage.BABY_CARE -> if (feedStartMs != null) (if (english) "Save feed" else "आहार जतन") else (if (english) "Start feed" else "आहार सुरू")
                    LifeStage.PREGNANCY -> if (english) "Quick count or AI voice" else "जलद मोजणी किंवा आवाज"
                }

                StageFloatingPillNavBar(
                    tabs = navTabs,
                    selectedKey = selectedNavKey,
                    centerIcon = centerIcon,
                    centerContentDescription = centerDesc,
                    onSelect = { key ->
                        when (lifeStage) {
                            LifeStage.CYCLE -> when (key) {
                                "wheel" -> { cycleTab = CycleTab.WHEEL; destination = AppDestination.TRACK }
                                "log" -> { cycleTab = CycleTab.LOG; destination = AppDestination.TRACK }
                                "trends" -> { cycleTab = CycleTab.TRENDS; destination = AppDestination.TRACK }
                                "studio" -> destination = AppDestination.MORE
                            }
                            LifeStage.BABY_CARE -> {
                                destination = AppDestination.TRACK
                                babyTab = when (key) {
                                    "vaccines" -> BabyTab.VACCINES
                                    "growth" -> BabyTab.GROWTH
                                    "mom" -> BabyTab.MOM
                                    else -> BabyTab.FEED
                                }
                            }
                            LifeStage.PREGNANCY -> {
                                val next = when (key) {
                                    "timeline" -> AppDestination.TIMELINE
                                    "care" -> AppDestination.CARE
                                    "history" -> AppDestination.HISTORY
                                    else -> AppDestination.TRACK
                                }
                                if (next == AppDestination.HISTORY) {
                                    historyMonth = LocalDate.now().withDayOfMonth(1)
                                }
                                destination = next
                            }
                        }
                    },
                    onCenterAction = {
                        when (lifeStage) {
                            LifeStage.CYCLE -> {
                                cycleTab = CycleTab.LOG
                                destination = AppDestination.TRACK
                            }
                            LifeStage.BABY_CARE -> {
                                toggleFeed()
                                babyTab = BabyTab.FEED
                                destination = AppDestination.TRACK
                            }
                            LifeStage.PREGNANCY -> when {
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
