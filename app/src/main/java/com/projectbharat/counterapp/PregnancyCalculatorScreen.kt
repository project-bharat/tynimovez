package com.projectbharat.counterapp

import android.app.DatePickerDialog
import android.content.Context
import android.content.Intent
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.LifecycleResumeEffect
import com.projectbharat.counterapp.ui.components.ScreenScaffoldHeader
import com.projectbharat.counterapp.ui.components.SunoCard
import com.projectbharat.counterapp.ui.components.SunoGhostPillButton
import com.projectbharat.counterapp.ui.components.SunoPillButton
import com.projectbharat.counterapp.ui.components.SunoSecondaryPillButton
import com.projectbharat.counterapp.ui.components.SunoStatusBadge
import com.projectbharat.counterapp.ui.theme.BilanTheme
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import java.util.Locale

private enum class PregnancyLanguage(val label: String, val tag: String) {
    ENGLISH("English", "en-IN"), HINDI("हिन्दी", "hi-IN"), MARATHI("मराठी", "mr-IN");

    fun text(en: String, hi: String, mr: String): String = when (this) {
        ENGLISH -> en
        HINDI -> hi
        MARATHI -> mr
    }
}

private fun DatingMethod.label(language: PregnancyLanguage): String = with(language) {
    when (this@label) {
        DatingMethod.LMP -> text("Last menstrual period", "अंतिम मासिक धर्म", "शेवटची मासिक पाळी")
        DatingMethod.CONCEPTION -> text("Conception date", "गर्भधारण की तारीख", "गर्भधारणेची तारीख")
        DatingMethod.IVF_DAY_3 -> text("IVF transfer · Day 3", "IVF ट्रांसफर · दिन 3", "IVF ट्रान्सफर · दिवस 3")
        DatingMethod.IVF_DAY_5 -> text("IVF transfer · Day 5", "IVF ट्रांसफर · दिन 5", "IVF ट्रान्सफर · दिवस 5")
        DatingMethod.DUE_DATE -> text("Confirmed due date", "पुष्ट प्रसव की तारीख", "निश्चित प्रसूती तारीख")
    }
}

@Composable
internal fun PregnancyCalculatorScreen(english: Boolean) {
    val context = LocalContext.current
    val palette = BilanTheme.palette
    val prefs = remember(context) { context.getSharedPreferences("pregnancy_dates", Context.MODE_PRIVATE) }
    val language = if (english) PregnancyLanguage.ENGLISH else PregnancyLanguage.MARATHI
    var method by remember {
        mutableStateOf(DatingMethod.entries.firstOrNull { it.name == prefs.getString("method", null) } ?: DatingMethod.LMP)
    }
    var inputDate by remember(method) {
        mutableStateOf(prefs.getString("date_${method.name}", null)?.let(LocalDate::parse))
    }
    var cycle by remember { mutableStateOf(prefs.getString("cycle", "28").orEmpty()) }
    var today by remember { mutableStateOf(LocalDate.now()) }
    var showMethods by remember { mutableStateOf(false) }
    var editing by rememberSaveable { mutableStateOf(false) }
    LifecycleResumeEffect(Unit) {
        today = LocalDate.now()
        onPauseOrDispose { }
    }

    val format = DateTimeFormatter.ofLocalizedDate(FormatStyle.MEDIUM).withLocale(Locale.forLanguageTag(language.tag))
    val cycleLength = if (method == DatingMethod.LMP) cycle.toIntOrNull()?.takeIf { it in 15..60 } else 28
    val timeline = inputDate?.let { date -> cycleLength?.let { PregnancyDates(method.dueDate(date, it), today) } }
    val valid = timeline?.takeIf { it.daysElapsed >= 0 }

    with(language) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(bottom = 142.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            ScreenScaffoldHeader(
                title = text("Timeline", "कालरेखा", "कालरेषा"),
                subtitle = text(
                    "Weeks, trimesters, and due-date countdown",
                    "सप्ताह, तिमाही और प्रसव तारीख",
                    "आठवडे, तिमाही आणि प्रसूतीची तारीख"
                )
            )

            if (valid != null) {
                PregnancySummary(valid, language, format) { milestone ->
                    val share = Intent(Intent.ACTION_SEND).setType("text/plain")
                        .putExtra(Intent.EXTRA_TEXT, milestone)
                    context.startActivity(Intent.createChooser(share, null))
                }
            }

            SunoCard(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                contentPadding = PaddingValues(20.dp)
            ) {
                if (valid != null) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text(
                                text("Pregnancy dates", "गर्भावस्था की तारीखें", "गर्भावस्थेच्या तारखा"),
                                color = palette.ink,
                                style = MaterialTheme.typography.titleMedium
                            )
                            Text(
                                method.label(language),
                                color = palette.inkMuted,
                                style = MaterialTheme.typography.bodySmall,
                                modifier = Modifier.padding(top = 2.dp)
                            )
                        }
                        TextButton(onClick = { editing = !editing }) {
                            Text(
                                if (editing) text("Done", "हो गया", "पूर्ण") else text("Edit", "बदलें", "बदला"),
                                color = palette.auraPink
                            )
                        }
                    }
                }
                if (editing || valid == null) {
                    if (valid == null) {
                        Text(
                            text("Set up your pregnancy dates", "गर्भावस्था की तारीखें सेट करें", "गर्भावस्थेच्या तारखा निवडा"),
                            color = palette.ink,
                            style = MaterialTheme.typography.titleMedium
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text("All calculations stay privately on your phone.", "सारी गणना आपके फोन पर सुरक्षित रहती है।", "सर्व गणना फक्त तुमच्या फोनवर सुरक्षित राहते."),
                            color = palette.inkMuted,
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                    Spacer(Modifier.height(14.dp))
                    Box {
                        SunoSecondaryPillButton(
                            text = method.label(language),
                            icon = Icons.Default.ExpandMore,
                            onClick = { showMethods = true },
                            modifier = Modifier.fillMaxWidth(),
                            height = 46.dp
                        )
                        DropdownMenu(expanded = showMethods, onDismissRequest = { showMethods = false }) {
                            DatingMethod.entries.forEach { option ->
                                DropdownMenuItem(
                                    text = { Text(option.label(language)) },
                                    onClick = {
                                        method = option
                                        prefs.edit().putString("method", option.name).apply()
                                        showMethods = false
                                    }
                                )
                            }
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                    SunoPillButton(
                        text = inputDate?.format(format) ?: text("Choose date", "तारीख चुनें", "तारीख निवडा"),
                        icon = Icons.Default.CalendarToday,
                        onClick = {
                            val initial = inputDate ?: today
                            DatePickerDialog(context, { _, year, month, day ->
                                val date = LocalDate.of(year, month + 1, day)
                                inputDate = date
                                prefs.edit().putString("date_${method.name}", date.toString()).apply()
                            }, initial.year, initial.monthValue - 1, initial.dayOfMonth).apply {
                                if (method != DatingMethod.DUE_DATE) datePicker.maxDate = System.currentTimeMillis()
                            }.show()
                        },
                        modifier = Modifier.fillMaxWidth(),
                        height = 48.dp
                    )
                    if (method == DatingMethod.LMP) {
                        Spacer(Modifier.height(12.dp))
                        OutlinedTextField(
                            value = cycle,
                            onValueChange = { value ->
                                if (value.length <= 2 && value.all { it in '0'..'9' }) {
                                    cycle = value
                                    prefs.edit().putString("cycle", value).apply()
                                }
                            },
                            label = { Text(text("Cycle length (days)", "मासिक चक्र (दिन)", "पाळीचे चक्र (दिवस)")) },
                            isError = cycleLength == null,
                            supportingText = {
                                if (cycleLength == null) Text(text("Enter 15–60 days.", "15–60 दिन दर्ज करें।", "१५–६० दिवस प्रविष्ट करा."))
                            },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
                if (timeline != null && valid == null) {
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text(
                            "Check the date. The estimated pregnancy start is in the future.",
                            "तारीख जाँचें। गर्भावस्था की अनुमानित शुरुआत भविष्य में है।",
                            "तारीख तपासा. गर्भावस्थेची अंदाजित सुरुवात भविष्यात आहे."
                        ),
                        color = palette.danger,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        }
    }
}

@Composable
private fun PregnancySummary(
    timeline: PregnancyDates,
    language: PregnancyLanguage,
    format: DateTimeFormatter,
    onShare: (String) -> Unit
) = with(language) {
    val palette = BilanTheme.palette
    val weeks = timeline.weeks
    val days = timeline.extraDays
    val gestation = text("$weeks weeks, $days days", "$weeks सप्ताह, $days दिन", "$weeks आठवडे, $days दिवस")
    val completed = timeline.completedMonths
    val running = timeline.runningMonth
    val month = text(
        "Month $running running · $completed completed",
        "महीना $running चल रहा है · $completed पूरे",
        "महिना $running चालू · $completed पूर्ण"
    )
    val stage = text("TRIMESTER ${timeline.trimester}", "तिमाही ${timeline.trimester}", "तिमाही ${timeline.trimester}")

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(28.dp))
            .background(
                Brush.linearGradient(
                    if (palette.isDark) listOf(Color(0xFF281922), Color(0xFF1A161D), Color(0xFF241B16))
                    else listOf(Color(0xFFFFF1F4), Color(0xFFFCF6EE))
                )
            )
            .border(1.dp, palette.auraPink.copy(alpha = 0.35f), RoundedCornerShape(28.dp))
            .padding(22.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            SunoStatusBadge(
                text = stage,
                color = palette.auraPink,
                backgroundColor = palette.pinkWash
            )
            Text(
                gestation,
                color = palette.ink,
                style = MaterialTheme.typography.displaySmall
            )
            Text(
                month,
                color = palette.inkSoft,
                style = MaterialTheme.typography.bodyMedium
            )
            Spacer(Modifier.height(4.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                val segments = listOf(0L to 98L, 98L to 98L, 196L to 84L)
                segments.forEachIndexed { idx, (start, length) ->
                    val fill = ((timeline.daysElapsed - start) / length.toFloat()).coerceIn(0f, 1f)
                    Column(Modifier.weight(length.toFloat()), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Box(
                            Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .clip(CircleShape)
                                .background(palette.ink.copy(alpha = 0.14f))
                        ) {
                            if (fill > 0f) {
                                Box(
                                    Modifier
                                        .fillMaxWidth(fill)
                                        .height(6.dp)
                                        .clip(CircleShape)
                                        .background(palette.auraBrush)
                                )
                            }
                        }
                        Text(
                            "T${idx + 1}",
                            color = if (fill > 0f) palette.inkSoft else palette.inkDim,
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp)
                        )
                    }
                }
            }
        }
    }

    val remaining = timeline.daysToDueDate
    val until37 = timeline.daysToWeek37
    SunoCard(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        contentPadding = PaddingValues(20.dp)
    ) {
        Text(
            text("ESTIMATED DUE DATE", "अनुमानित प्रसव तारीख", "अंदाजित प्रसूती तारीख"),
            style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.0.sp),
            color = palette.inkMuted
        )
        Text(
            timeline.dueDate.format(format),
            style = MaterialTheme.typography.headlineMedium,
            color = palette.ink,
            modifier = Modifier.padding(top = 4.dp)
        )
        Spacer(Modifier.height(14.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            TimelineMetric(
                value = kotlin.math.abs(remaining),
                label = if (remaining < 0) text("Days past due", "प्रसव तारीख के बाद", "प्रसूती तारखेनंतर")
                else text("Days until due", "प्रसव तक दिन", "प्रसूतीपर्यंत दिवस"),
                modifier = Modifier.weight(1f)
            )
            if (until37 > 0) {
                TimelineMetric(
                    value = until37,
                    label = text("Days to 37 weeks", "37 सप्ताह तक दिन", "३७ आठवड्यांपर्यंत"),
                    modifier = Modifier.weight(1f)
                )
            }
        }
        Spacer(Modifier.height(14.dp))
        SunoGhostPillButton(
            text = text("Share milestone", "पड़ाव साझा करें", "टप्पा शेअर करा"),
            icon = Icons.Default.Share,
            onClick = { onShare("Bilan · $gestation\n$month\n$stage") },
            modifier = Modifier.fillMaxWidth(),
            height = 42.dp
        )
    }

    Text(
        text(
            "Calendar months are approximate. Use the due date confirmed by your maternity care team.",
            "कैलेंडर महीने अनुमानित हैं। अपनी मातृत्व देखभाल टीम की पुष्टि की हुई तारीख मानें।",
            "कॅलेंडरमधील महिने अंदाजे आहेत. प्रसूती-सेवा पथकाने निश्चित केलेली तारीख वापरा."
        ),
        style = MaterialTheme.typography.bodySmall,
        color = palette.inkDim,
        modifier = Modifier.padding(horizontal = 4.dp)
    )
}

@Composable
private fun TimelineMetric(value: Long, label: String, modifier: Modifier) {
    val palette = BilanTheme.palette
    Column(
        modifier
            .clip(RoundedCornerShape(16.dp))
            .background(palette.surfaceRaised)
            .border(1.dp, palette.hairline, RoundedCornerShape(16.dp))
            .padding(14.dp)
    ) {
        Text(
            value.toString(),
            style = MaterialTheme.typography.displaySmall,
            fontWeight = FontWeight.Light,
            color = palette.ink
        )
        Text(
            label,
            style = MaterialTheme.typography.labelSmall,
            color = palette.inkMuted
        )
    }
}
