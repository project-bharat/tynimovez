package com.projectbharat.counterapp

import android.Manifest
import android.app.TimePickerDialog
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import android.text.format.DateFormat
import androidx.activity.compose.rememberLauncherForActivityResult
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.NotificationsOff
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.LifecycleResumeEffect
import com.projectbharat.counterapp.ui.components.GlassCircleIconButton
import com.projectbharat.counterapp.ui.components.ScreenScaffoldHeader
import com.projectbharat.counterapp.ui.components.SunoCard
import com.projectbharat.counterapp.ui.components.SunoGhostPillButton
import com.projectbharat.counterapp.ui.components.SunoPillButton
import com.projectbharat.counterapp.ui.theme.BilanTheme
import java.util.Calendar

@Composable
internal fun ReminderSettingsScreen(english: Boolean, onBack: (() -> Unit)? = null) {
    val context = LocalContext.current
    val palette = BilanTheme.palette
    var reminders by remember { mutableStateOf(DailyReminderScheduler.load(context)) }
    var notificationsEnabled by remember { mutableStateOf(DailyReminderScheduler.notificationsEnabled(context)) }
    val requestNotifications = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) {
        notificationsEnabled = DailyReminderScheduler.notificationsEnabled(context)
    }
    LifecycleResumeEffect(context) {
        notificationsEnabled = DailyReminderScheduler.notificationsEnabled(context)
        onPauseOrDispose { }
    }

    fun save(updated: List<DailyReminder>) {
        reminders = updated
        DailyReminderScheduler.saveAndSchedule(context, updated)
    }

    fun pickTime(hour: Int, minute: Int, onSet: (Int, Int) -> Unit) {
        TimePickerDialog(
            context,
            { _, h, m -> onSet(h, m) },
            hour,
            minute,
            DateFormat.is24HourFormat(context)
        ).show()
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        contentPadding = PaddingValues(bottom = 108.dp)
    ) {
        item {
            ScreenScaffoldHeader(
                title = if (english) "Reminders" else "स्मरणपत्रे",
                subtitle = if (english) "Pick a suggested time or add your own daily nudge."
                else "सुचवलेली वेळ निवडा किंवा स्वतःचे दैनिक स्मरणपत्र जोडा.",
                onBack = onBack
            )
        }
        if (!notificationsEnabled) item {
            SunoCard(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                containerColor = palette.warningWash.copy(alpha = if (palette.isDark) 0.6f else 0.85f),
                borderColor = palette.warning.copy(alpha = 0.4f),
                contentPadding = PaddingValues(16.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(Icons.Default.NotificationsOff, contentDescription = null, tint = palette.warning)
                    Text(
                        if (english) "Notifications are turned off." else "सूचना बंद आहेत.",
                        color = palette.ink,
                        style = MaterialTheme.typography.titleSmall
                    )
                }
                Text(
                    if (english) "Enable notifications to receive gentle daily movement reminders."
                    else "स्मरणपत्रे मिळवण्यासाठी सूचना सुरू करा.",
                    color = palette.inkSoft,
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.padding(top = 6.dp)
                )
                Spacer(Modifier.height(12.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    SunoPillButton(
                        text = if (english) "Enable" else "सुरू करा",
                        onClick = {
                            if (Build.VERSION.SDK_INT >= 33 &&
                                context.checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != android.content.pm.PackageManager.PERMISSION_GRANTED
                            ) {
                                requestNotifications.launch(Manifest.permission.POST_NOTIFICATIONS)
                            } else {
                                val intent = if (Build.VERSION.SDK_INT >= 26) {
                                    Intent(Settings.ACTION_CHANNEL_NOTIFICATION_SETTINGS)
                                        .putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
                                        .putExtra(Settings.EXTRA_CHANNEL_ID, DailyReminderScheduler.CHANNEL)
                                } else Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.parse("package:${context.packageName}"))
                                context.startActivity(intent)
                            }
                        },
                        height = 40.dp
                    )
                    if (Build.VERSION.SDK_INT >= 33) {
                        SunoGhostPillButton(
                            text = if (english) "Settings" else "सेटिंग्ज",
                            onClick = {
                                context.startActivity(
                                    Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS)
                                        .putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
                                )
                            },
                            height = 40.dp
                        )
                    }
                }
            }
        }
        items(reminders, key = { it.id }) { reminder ->
            val formattedTime = Calendar.getInstance().apply {
                set(Calendar.HOUR_OF_DAY, reminder.hour)
                set(Calendar.MINUTE, reminder.minute)
            }.time.let { DateFormat.getTimeFormat(context).format(it) }

            SunoCard(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(Modifier.weight(1f)) {
                        Text(
                            if (english) reminder.titleEn else reminder.titleMr,
                            color = palette.ink,
                            style = MaterialTheme.typography.titleSmall
                        )
                        TextButton(
                            onClick = {
                                pickTime(reminder.hour, reminder.minute) { hour, minute ->
                                    save(reminders.map { if (it.id == reminder.id) it.copy(hour = hour, minute = minute) else it })
                                }
                            },
                            contentPadding = PaddingValues(0.dp)
                        ) {
                            Text(
                                formattedTime,
                                color = if (reminder.enabled) palette.auraPink else palette.inkMuted,
                                style = MaterialTheme.typography.headlineMedium
                            )
                        }
                    }
                    if (reminder.id >= 100) {
                        GlassCircleIconButton(
                            icon = Icons.Default.Delete,
                            contentDescription = if (english) "Remove reminder" else "स्मरणपत्र काढा",
                            onClick = { save(reminders.filterNot { it.id == reminder.id }) },
                            size = 36.dp
                        )
                    }
                    Switch(
                        checked = reminder.enabled,
                        onCheckedChange = { enabled ->
                            save(reminders.map { if (it.id == reminder.id) it.copy(enabled = enabled) else it })
                        },
                        modifier = Modifier.padding(start = 10.dp),
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = palette.onPrimaryPill,
                            checkedTrackColor = palette.auraPink,
                            uncheckedThumbColor = palette.inkMuted,
                            uncheckedTrackColor = palette.surfaceRaised
                        )
                    )
                }
            }
        }
        item {
            Spacer(Modifier.height(4.dp))
            SunoPillButton(
                text = if (english) "Add custom reminder" else "नवीन स्मरणपत्र जोडा",
                icon = Icons.Default.Add,
                onClick = {
                    pickTime(9, 0) { hour, minute ->
                        val id = (reminders.maxOfOrNull { it.id } ?: 0).coerceAtLeast(99) + 1
                        save(reminders + DailyReminder(id, "माझे स्मरणपत्र", "Custom reminder", hour, minute, true))
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                height = 48.dp
            )
            Text(
                if (english) "Android may deliver reminders slightly after the selected time to conserve battery. If movements slow down or change, call your maternity-care team promptly."
                else "बॅटरी वाचवण्यासाठी Android वर स्मरणपत्र थोडे उशिरा येऊ शकते. बाळाच्या हालचाली कमी झाल्या किंवा बदलल्या तर त्वरित प्रसूती-सेवा केंद्राशी संपर्क साधा.",
                color = palette.inkDim,
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.padding(top = 12.dp, start = 4.dp, end = 4.dp)
            )
        }
    }
}
