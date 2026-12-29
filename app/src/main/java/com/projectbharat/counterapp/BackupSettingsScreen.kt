package com.projectbharat.counterapp

import android.app.Activity
import android.net.Uri
import android.text.format.DateFormat
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.IntentSenderRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CloudUpload
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.FileDownload
import androidx.compose.material.icons.filled.Restore
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.app.core.backup.PlaySubscriptionChecker
import com.app.core.backup.backupResult
import com.projectbharat.counterapp.data.CounterBackupManager
import com.projectbharat.counterapp.ui.components.ScreenScaffoldHeader
import com.projectbharat.counterapp.ui.components.SunoCard
import com.projectbharat.counterapp.ui.components.SunoGhostPillButton
import com.projectbharat.counterapp.ui.components.SunoPillButton
import com.projectbharat.counterapp.ui.components.SunoSecondaryPillButton
import com.projectbharat.counterapp.ui.components.SunoStatusBadge
import com.projectbharat.counterapp.ui.theme.BilanTheme
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.Date

@Composable
fun BackupAndSyncScreen(english: Boolean, onBack: (() -> Unit)? = null) {
    val context = LocalContext.current
    val activity = context as Activity
    val app = activity.application as CounterApplication
    val palette = BilanTheme.palette
    val scope = rememberCoroutineScope()
    val drive = app.driveSync
    val state by drive.state.collectAsStateWithLifecycle()
    val pro by app.subscription.isProUser.collectAsStateWithLifecycle()
    var busy by remember { mutableStateOf(false) }
    var message by rememberSaveable { mutableStateOf<String?>(null) }
    var restoreUri by rememberSaveable { mutableStateOf<Uri?>(null) }
    var restoreCloud by rememberSaveable { mutableStateOf(false) }
    var consentEmail by rememberSaveable { mutableStateOf<String?>(null) }
    var paywall by rememberSaveable { mutableStateOf(false) }
    fun label(en: String, mr: String) = if (english) en else mr

    fun run(success: String? = null, block: suspend () -> Unit) {
        scope.launch {
            if (busy) return@launch
            busy = true
            message = null
            try {
                backupResult { block() }.fold(
                    onSuccess = { message = success },
                    onFailure = { message = it.message ?: label("Backup operation failed.", "बॅकअप प्रक्रिया अयशस्वी झाली.") }
                )
            } finally {
                busy = false
            }
        }
    }

    LifecycleResumeEffect(app) {
        scope.launch { backupResult { app.subscription.refresh() } }
        onPauseOrDispose {}
    }

    val export = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/json")) { uri ->
        if (uri != null) run(label("Backup file saved.", "बॅकअप फाइल जतन झाली.")) { app.files.export(uri).getOrThrow() }
    }
    val import = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri -> restoreUri = uri }
    val csv = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("text/csv")) { uri ->
        if (uri != null) run(label("CSV saved.", "CSV जतन झाली.")) {
            withContext(Dispatchers.IO) { CounterBackupManager.exportCsv(context, uri) }
        }
    }
    val authorize = rememberLauncherForActivityResult(ActivityResultContracts.StartIntentSenderForResult()) { result ->
        val email = consentEmail
        consentEmail = null
        if (result.resultCode == Activity.RESULT_OK && email != null) {
            run(label("Google Drive connected.", "Google Drive जोडले.")) {
                drive.authorization.complete(result.data)
                drive.link(email)
            }
        } else message = label("Google Drive access was cancelled.", "Google Drive प्रवेश रद्द केला.")
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(bottom = 108.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        ScreenScaffoldHeader(
            title = label("Backup & sync", "बॅकअप व सिंक"),
            subtitle = label(
                "Keep your movement diary safe on device or Google Drive",
                "मोजणीच्या नोंदी फोनवर किंवा Google Drive वर सुरक्षित ठेवा"
            ),
            onBack = onBack
        )

        // Free tier card
        SunoCard(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            contentPadding = PaddingValues(20.dp)
        ) {
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(label("Device backup", "उपकरण बॅकअप"), color = palette.ink, style = MaterialTheme.typography.headlineMedium)
                SunoStatusBadge(
                    text = label("FREE", "मोफत"),
                    color = palette.success,
                    backgroundColor = palette.successWash
                )
            }
            Spacer(Modifier.height(6.dp))
            Text(
                label(
                    "Save a private copy of your records as JSON or export a spreadsheet-friendly CSV. Backup files can contain personal information.",
                    "मोजणीच्या नोंदींची JSON किंवा CSV प्रत जतन करा. बॅकअप फाइलमध्ये वैयक्तिक माहिती असू शकते."
                ),
                color = palette.inkMuted,
                style = MaterialTheme.typography.bodySmall
            )
            Spacer(Modifier.height(16.dp))
            SunoSecondaryPillButton(
                text = label("Export backup file", "बॅकअप फाइल निर्यात करा"),
                icon = Icons.Default.Download,
                enabled = !busy,
                onClick = { export.launch(app.files.defaultFileName()) },
                modifier = Modifier.fillMaxWidth(),
                height = 46.dp
            )
            Spacer(Modifier.height(8.dp))
            SunoGhostPillButton(
                text = label("Restore from file", "फाइलमधून पुनर्संचयित करा"),
                icon = Icons.Default.Restore,
                enabled = !busy,
                onClick = { import.launch(arrayOf("application/json", "text/plain", "application/octet-stream")) },
                modifier = Modifier.fillMaxWidth(),
                height = 44.dp
            )
            Spacer(Modifier.height(8.dp))
            SunoGhostPillButton(
                text = label("Export CSV", "CSV निर्यात करा"),
                icon = Icons.Default.FileDownload,
                enabled = !busy,
                onClick = { csv.launch("bilan-history.csv") },
                modifier = Modifier.fillMaxWidth(),
                height = 44.dp
            )
        }

        // Featured Suno-style Pro card with subtle pink hairline stroke
        SunoCard(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            containerColor = palette.surfaceCard,
            borderColor = palette.auraPink.copy(alpha = 0.65f),
            contentPadding = PaddingValues(20.dp)
        ) {
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(label("Google Drive", "Google Drive"), color = palette.ink, style = MaterialTheme.typography.headlineMedium)
                SunoStatusBadge(
                    text = if (pro) label("ACTIVE PRO", "सक्रिय प्रो") else label("BILAN PRO", "प्रो"),
                    color = palette.auraPink,
                    backgroundColor = palette.pinkWash
                )
            }
            Spacer(Modifier.height(6.dp))
            if (!pro) {
                Text(
                    label(
                        "Automatically back up snapshots to your Google account’s private app folder every 12 hours.",
                        "तुमच्या Google खात्यातील अॅपच्या खाजगी फोल्डरमध्ये दर १२ तासांनी बॅकअप आपोआप जतन करा."
                    ),
                    color = palette.inkMuted,
                    style = MaterialTheme.typography.bodySmall
                )
                Spacer(Modifier.height(16.dp))
                SunoPillButton(
                    text = label("Upgrade to Bilan Pro", "Bilan प्रो घ्या"),
                    icon = Icons.Default.CloudUpload,
                    onClick = { paywall = true },
                    modifier = Modifier.fillMaxWidth(),
                    height = 48.dp
                )
                Spacer(Modifier.height(8.dp))
                SunoGhostPillButton(
                    text = label("Check subscription", "सदस्यता तपासा"),
                    enabled = !busy,
                    onClick = {
                        run {
                            check(app.subscription.refresh()) {
                                label("No active Pro subscription found.", "सक्रिय प्रो सदस्यता सापडली नाही.")
                            }
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    height = 42.dp
                )
                if (state.email != null) {
                    TextButton(onClick = { run { drive.disconnect() } }, enabled = !busy) {
                        Text(label("Disconnect Google Drive", "Google Drive डिस्कनेक्ट करा"), color = palette.inkMuted)
                    }
                }
            } else {
                val email = state.email
                if (email != null) {
                    Text(email, color = palette.inkSoft, style = MaterialTheme.typography.bodyMedium)
                    Spacer(Modifier.height(10.dp))
                    Row(
                        Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(label("Auto-sync (12h)", "स्वयंचलित सिंक"), color = palette.ink, style = MaterialTheme.typography.bodyMedium)
                        Switch(
                            checked = state.automatic,
                            onCheckedChange = { enabled -> run { drive.setAutomatic(enabled) } },
                            enabled = !busy && !state.syncing,
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = palette.onPrimaryPill,
                                checkedTrackColor = palette.auraPink
                            )
                        )
                    }
                    val synced = state.lastSynced?.let {
                        val date = Date(it)
                        DateFormat.getDateFormat(context).format(date) + " " + DateFormat.getTimeFormat(context).format(date)
                    } ?: label("Never", "अद्याप नाही")
                    Text(
                        label("Last synced: $synced", "शेवटचे सिंक: $synced"),
                        color = palette.inkMuted,
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(top = 4.dp, bottom = 14.dp)
                    )
                    SunoPillButton(
                        text = label("Sync now", "आता सिंक करा"),
                        icon = Icons.Default.Sync,
                        enabled = !busy && !state.syncing,
                        onClick = { message = null; drive.triggerManualDriveSync() },
                        modifier = Modifier.fillMaxWidth(),
                        height = 46.dp
                    )
                    Spacer(Modifier.height(8.dp))
                    SunoGhostPillButton(
                        text = label("Restore from cloud", "क्लाउडमधून पुनर्संचयित करा"),
                        icon = Icons.Default.Restore,
                        enabled = !busy && !state.syncing,
                        onClick = { restoreCloud = true },
                        modifier = Modifier.fillMaxWidth(),
                        height = 44.dp
                    )
                    TextButton(onClick = { run { drive.disconnect() } }, enabled = !busy) {
                        Text(label("Disconnect", "खाते डिस्कनेक्ट करा"), color = palette.inkMuted)
                    }
                }
                if (email == null || state.message != null) {
                    Spacer(Modifier.height(6.dp))
                    SunoPillButton(
                        text = if (email == null) label("Connect Google account", "Google खाते जोडा") else label("Reconnect", "पुन्हा जोडा"),
                        enabled = !busy && !state.syncing,
                        onClick = {
                            run {
                                val selected = email ?: drive.authorization.selectAccount(activity, context.getString(R.string.default_web_client_id))
                                val grant = drive.authorization.authorize(selected)
                                if (grant.hasResolution()) {
                                    consentEmail = selected
                                    authorize.launch(IntentSenderRequest.Builder(requireNotNull(grant.pendingIntent)).build())
                                } else {
                                    drive.link(selected)
                                }
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                        height = 46.dp
                    )
                }
            }
            if (state.syncing) {
                Text(
                    label("Syncing…", "सिंक होत आहे…"),
                    color = palette.auraOrange,
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.padding(top = 8.dp)
                )
            }
            if (pro) state.message?.let {
                Text(it, color = palette.inkMuted, style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(top = 6.dp))
            }
        }

        message?.let {
            SunoCard(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                contentPadding = PaddingValues(14.dp)
            ) {
                Text(it, color = palette.ink, style = MaterialTheme.typography.bodyMedium)
            }
        }
    }

    if (restoreUri != null || restoreCloud) {
        AlertDialog(
            onDismissRequest = { restoreUri = null; restoreCloud = false },
            containerColor = palette.surface,
            title = { Text(label("Replace records?", "नोंदी बदलाव्यात?"), color = palette.ink) },
            text = {
                Text(
                    label(
                        "Restoring replaces the movement records on this device with the selected backup.",
                        "पुनर्संचयित केल्यावर या फोनवरील नोंदी निवडलेल्या बॅकअपने बदलल्या जातील."
                    ),
                    color = palette.inkSoft
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    val uri = restoreUri
                    restoreUri = null
                    restoreCloud = false
                    run(label("Backup restored.", "बॅकअप पुनर्संचयित झाला.")) {
                        if (uri != null) app.files.restore(uri).getOrThrow() else drive.restoreFromCloud().getOrThrow()
                    }
                }) { Text(label("Restore", "पुनर्संचयित करा"), color = palette.auraPink) }
            },
            dismissButton = {
                TextButton(onClick = { restoreUri = null; restoreCloud = false }) {
                    Text(label("Cancel", "रद्द करा"), color = palette.inkMuted)
                }
            }
        )
    }

    if (paywall) {
        var offer by remember { mutableStateOf<PlaySubscriptionChecker.Offer?>(null) }
        var failed by remember { mutableStateOf(false) }
        LaunchedEffect(Unit) {
            backupResult { app.subscription.offer() }.onSuccess { offer = it }.onFailure { failed = true }
        }
        LaunchedEffect(pro) { if (pro) paywall = false }
        AlertDialog(
            onDismissRequest = { paywall = false },
            containerColor = palette.surface,
            title = { Text("Bilan Pro", color = palette.ink, style = MaterialTheme.typography.headlineMedium) },
            text = {
                Text(
                    when {
                        failed -> label("The subscription is unavailable in Google Play.", "Google Play वर सदस्यता उपलब्ध नाही.")
                        offer == null -> label("Checking Google Play…", "Google Play तपासत आहे…")
                        else -> label("Get automatic private Google Drive backups every 12 hours.", "दर १२ तासांनी स्वयंचलित Google Drive बॅकअप मिळवा.")
                    },
                    color = palette.inkSoft
                )
            },
            confirmButton = {
                offer?.let { plan ->
                    SunoPillButton(
                        text = label("Subscribe · ${plan.price}", "सदस्यता · ${plan.price}"),
                        enabled = !busy,
                        onClick = { run { app.subscription.purchase(activity, plan) } },
                        height = 42.dp
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { paywall = false }) {
                    Text(label("Close", "बंद करा"), color = palette.inkMuted)
                }
            }
        )
    }
}
