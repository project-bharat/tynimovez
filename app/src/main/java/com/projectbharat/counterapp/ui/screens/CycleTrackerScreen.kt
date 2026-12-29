package com.projectbharat.counterapp.ui.screens

import android.app.DatePickerDialog
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.projectbharat.counterapp.lifecycle.CycleCalculator
import com.projectbharat.counterapp.lifecycle.CyclePhase
import com.projectbharat.counterapp.lifecycle.LifecyclePrefs
import com.projectbharat.counterapp.ui.components.ScreenScaffoldHeader
import com.projectbharat.counterapp.ui.components.SunoCard
import com.projectbharat.counterapp.ui.components.SunoPillButton
import com.projectbharat.counterapp.ui.components.SunoSecondaryPillButton
import com.projectbharat.counterapp.ui.components.SunoSegmentedControl
import com.projectbharat.counterapp.ui.components.SunoStatusBadge
import com.projectbharat.counterapp.ui.theme.BilanTheme
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import kotlin.math.cos
import kotlin.math.sin

enum class CycleTab { WHEEL, LOG, TRENDS }

private val cycleDateFmt = DateTimeFormatter.ofPattern("dd MMM")

private val symptomChoices = listOf(
    "Cramps" to "पोटदुखी",
    "Fatigue" to "थकवा",
    "Bloating" to "पोट फुगणे",
    "Headache" to "डोकेदुखी",
    "Acne" to "पिंपल्स",
    "Calm" to "शांत",
    "Happy" to "आनंदी",
    "Energetic" to "उत्साही"
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CycleTrackerScreen(
    english: Boolean,
    activeTab: CycleTab,
    onSelectTab: (CycleTab) -> Unit,
    onSwitchToPregnancy: (LocalDate) -> Unit,
    onExportCyclePdf: (Int, Int, List<Int>, Set<String>) -> Unit
) {
    val context = LocalContext.current
    val palette = BilanTheme.palette
    val store = remember(context) { LifecyclePrefs(context) }
    val today = remember { LocalDate.now() }

    var lastPeriod by remember { mutableStateOf(store.lastPeriodStart()) }
    var cycleLength by remember { mutableIntStateOf(store.cycleLength()) }
    var periodLength by remember { mutableIntStateOf(store.periodLength()) }
    var ttcMode by remember { mutableStateOf(store.ttcMode()) }
    var history by remember { mutableStateOf(store.cycleHistory()) }

    val summary = remember(lastPeriod, cycleLength, periodLength, today) {
        CycleCalculator.summarize(lastPeriod, cycleLength, periodLength, today)
    }
    var selectedDay by remember(summary.currentDay) { mutableIntStateOf(summary.currentDay) }
    val dayKey = "cycle_log_${today}"
    var flow by remember { mutableStateOf(store.prefs.getString("${dayKey}_flow", "medium") ?: "medium") }
    var symptoms by remember {
        mutableStateOf(store.prefs.getStringSet("${dayKey}_symptoms", emptySet()).orEmpty().toSet())
    }
    var savedBanner by remember { mutableStateOf(false) }

    fun phaseMeta(phase: CyclePhase): Triple<String, String, Color> = when (phase) {
        CyclePhase.PERIOD -> Triple(if (english) "Period phase" else "मासिक पाळी", if (english) "Rest, warm fluids & iron-rich meals." else "आराम घ्या, कोमट पाणी व लोहयुक्त आहार घ्या.", palette.auraPink)
        CyclePhase.FOLLICULAR -> Triple(if (english) "Follicular phase" else "फॉलिक्युलर टप्पा", if (english) "Energy climbs—ideal for walks & gentle yoga." else "उत्साह वाढतो; चालणे व हलका योगा करा.", palette.auraGold)
        CyclePhase.FERTILE -> Triple(if (english) "Fertile window" else "अनुकूल कालावधी", if (english) "Higher conception chance. Stay hydrated." else "गर्भधारणेची जास्त शक्यता; भरपूर पाणी प्या.", palette.success)
        CyclePhase.OVULATION -> Triple(if (english) "Ovulation peak" else "ओव्हुलेशन दिवस", if (english) "Peak fertility day in this cycle." else "या चक्रातील सर्वाधिक अनुकूल दिवस.", palette.success)
        CyclePhase.LUTEAL -> Triple(if (english) "Luteal phase" else "ल्युटियल टप्पा", if (english) "Prioritize restful sleep & calm evenings." else "चांगली झोप आणि शांत दिनचर्या ठेवा.", palette.auraOrange)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(bottom = 142.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        ScreenScaffoldHeader(
            title = if (english) "Cycle" else "मासिक पाळी",
            subtitle = if (english) "Private cycle wheel, fertile window & daily log"
            else "खाजगी सायकल चक्र, अनुकूल दिवस व नोंद"
        )

        SunoSegmentedControl(
            options = listOf(
                CycleTab.WHEEL to (if (english) "Wheel" else "चक्र"),
                CycleTab.LOG to (if (english) "Log" else "नोंद"),
                CycleTab.TRENDS to (if (english) "Trends" else "अहवाल")
            ),
            selected = activeTab,
            onSelect = onSelectTab,
            modifier = Modifier.fillMaxWidth()
        )

        when (activeTab) {
            CycleTab.WHEEL -> {
                val activePhase = CycleCalculator.phaseForDay(selectedDay, cycleLength, periodLength)
                val (phaseName, phaseTip, phaseColor) = phaseMeta(activePhase)

                SunoCard(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(28.dp),
                    containerColor = palette.surfaceCard,
                    borderColor = phaseColor.copy(alpha = 0.4f),
                    contentPadding = PaddingValues(20.dp)
                ) {
                    Row(
                        Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        SunoStatusBadge(
                            text = if (english) "DAY $selectedDay / $cycleLength" else "दिवस $selectedDay / $cycleLength",
                            color = phaseColor,
                            backgroundColor = phaseColor.copy(alpha = 0.16f),
                            showDot = true
                        )
                        Surface(
                            shape = CircleShape,
                            color = if (ttcMode) palette.successWash else palette.surfaceRaised,
                            border = BorderStroke(1.dp, if (ttcMode) palette.success.copy(alpha = 0.45f) else palette.hairline),
                            modifier = Modifier.clip(CircleShape).clickable {
                                ttcMode = !ttcMode
                                store.setTtcMode(ttcMode)
                            }
                        ) {
                            Text(
                                text = if (ttcMode) (if (english) "TTC ON" else "प्लॅनिंग सुरू") else (if (english) "TTC OFF" else "प्लॅनिंग बंद"),
                                color = if (ttcMode) palette.success else palette.inkMuted,
                                style = MaterialTheme.typography.labelSmall,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                            )
                        }
                    }

                    Spacer(Modifier.height(10.dp))
                    Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                        val trackColor = palette.surfaceRaised
                        val periodCol = palette.auraPink
                        val follCol = palette.auraGold
                        val fertCol = palette.success
                        val lutCol = palette.auraOrange
                        val selDay = selectedDay
                        Canvas(Modifier.size(216.dp)) {
                            val cx = size.width / 2f
                            val cy = size.height / 2f
                            val radius = size.minDimension * 0.40f
                            drawCircle(color = trackColor, radius = radius, center = Offset(cx, cy), style = Stroke(width = 14.dp.toPx()))
                            for (day in 1..cycleLength) {
                                val angle = ((day - 1).toFloat() / cycleLength) * (Math.PI * 2.0) - (Math.PI / 2.0)
                                val dx = cx + radius * cos(angle).toFloat()
                                val dy = cy + radius * sin(angle).toFloat()
                                val p = CycleCalculator.phaseForDay(day, cycleLength, periodLength)
                                val dotColor = when (p) {
                                    CyclePhase.PERIOD -> periodCol
                                    CyclePhase.FOLLICULAR -> follCol
                                    CyclePhase.FERTILE, CyclePhase.OVULATION -> if (ttcMode) fertCol else follCol
                                    CyclePhase.LUTEAL -> lutCol
                                }
                                drawCircle(
                                    color = if (day == selDay) dotColor else dotColor.copy(alpha = 0.65f),
                                    radius = if (day == selDay) 10.dp.toPx() else 5.dp.toPx(),
                                    center = Offset(dx, dy)
                                )
                            }
                        }
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = phaseName,
                                color = palette.ink,
                                style = MaterialTheme.typography.headlineMedium,
                                textAlign = TextAlign.Center
                            )
                            Text(
                                text = if (english) "Next period in ${summary.daysUntilNextPeriod}d" else "${summary.daysUntilNextPeriod} दिवसांत पाळी",
                                color = palette.inkMuted,
                                style = MaterialTheme.typography.labelSmall,
                                modifier = Modifier.padding(top = 4.dp)
                            )
                        }
                    }

                    Text(
                        text = if (english) "Slide to inspect any cycle day" else "कोणताही दिवस पाहण्यासाठी सरकवा",
                        color = palette.inkDim,
                        style = MaterialTheme.typography.labelSmall,
                        modifier = Modifier.align(Alignment.CenterHorizontally)
                    )
                    Slider(
                        value = selectedDay.toFloat(),
                        onValueChange = { selectedDay = it.toInt().coerceIn(1, cycleLength) },
                        valueRange = 1f..cycleLength.toFloat(),
                        colors = SliderDefaults.colors(thumbColor = phaseColor, activeTrackColor = phaseColor)
                    )
                    Text(
                        text = phaseTip,
                        color = palette.inkSoft,
                        style = MaterialTheme.typography.bodySmall,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    SunoCard(Modifier.weight(1f), shape = RoundedCornerShape(20.dp), contentPadding = PaddingValues(14.dp)) {
                        Text(if (english) "NEXT PERIOD" else "पुढील पाळी", color = palette.inkMuted, style = MaterialTheme.typography.labelSmall)
                        Text(summary.nextPeriodDate.format(cycleDateFmt), color = palette.ink, style = MaterialTheme.typography.headlineMedium)
                    }
                    SunoCard(Modifier.weight(1f), shape = RoundedCornerShape(20.dp), contentPadding = PaddingValues(14.dp)) {
                        Text(if (english) "OVULATION" else "ओव्हुलेशन", color = palette.inkMuted, style = MaterialTheme.typography.labelSmall)
                        Text(
                            if (english) "Day ${summary.ovulationDay}" else "दिवस ${summary.ovulationDay}",
                            color = if (ttcMode) palette.success else palette.ink,
                            style = MaterialTheme.typography.headlineMedium
                        )
                    }
                }

                // Seamless lifecycle handoff to Pregnancy
                SunoCard(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(22.dp),
                    containerColor = palette.pinkWash.copy(alpha = if (palette.isDark) 0.7f else 0.9f),
                    borderColor = palette.auraPink.copy(alpha = 0.45f),
                    contentPadding = PaddingValues(18.dp)
                ) {
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text(
                                if (english) "Positive test?" else "चाचणी पॉझिटिव्ह आली?",
                                color = palette.ink,
                                style = MaterialTheme.typography.titleMedium
                            )
                            Text(
                                if (english) "Auto-fill your LMP and switch to Pregnancy tracking."
                                else "LMP तारीख आपोआप भरून गर्भावस्था टप्प्यावर जा.",
                                color = palette.inkSoft,
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                        Spacer(Modifier.width(10.dp))
                        SunoPillButton(
                            text = if (english) "Switch" else "जा",
                            onClick = { onSwitchToPregnancy(lastPeriod) },
                            height = 40.dp
                        )
                    }
                }
            }

            CycleTab.LOG -> {
                SunoCard(Modifier.fillMaxWidth(), shape = RoundedCornerShape(24.dp), contentPadding = PaddingValues(18.dp)) {
                    Text(if (english) "LAST PERIOD START" else "शेवटच्या पाळीची सुरुवात", color = palette.inkMuted, style = MaterialTheme.typography.labelSmall)
                    Spacer(Modifier.height(10.dp))
                    SunoSecondaryPillButton(
                        text = lastPeriod.format(DateTimeFormatter.ofPattern("dd MMM yyyy")),
                        icon = Icons.Default.CalendarToday,
                        onClick = {
                            DatePickerDialog(
                                context,
                                { _, y, m, d ->
                                    val picked = LocalDate.of(y, m + 1, d)
                                    val daysSince = java.time.temporal.ChronoUnit.DAYS.between(lastPeriod, picked).toInt()
                                    if (daysSince in 21..45) {
                                        store.addCycleLength(daysSince)
                                        history = store.cycleHistory()
                                    }
                                    lastPeriod = picked
                                    store.setLastPeriodStart(picked)
                                },
                                lastPeriod.year,
                                lastPeriod.monthValue - 1,
                                lastPeriod.dayOfMonth
                            ).apply { datePicker.maxDate = System.currentTimeMillis() }.show()
                        },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(Modifier.height(14.dp))
                    Text(
                        (if (english) "Cycle length: " else "चक्राची लांबी: ") + "$cycleLength " + (if (english) "days" else "दिवस"),
                        color = palette.ink,
                        style = MaterialTheme.typography.labelLarge
                    )
                    Slider(
                        value = cycleLength.toFloat(),
                        onValueChange = {
                            cycleLength = it.toInt()
                            store.setCycleLength(cycleLength)
                        },
                        valueRange = 21f..45f
                    )
                    Text(
                        (if (english) "Period duration: " else "पाळीचे दिवस: ") + "$periodLength " + (if (english) "days" else "दिवस"),
                        color = palette.ink,
                        style = MaterialTheme.typography.labelLarge
                    )
                    Slider(
                        value = periodLength.toFloat(),
                        onValueChange = {
                            periodLength = it.toInt()
                            store.setPeriodLength(periodLength)
                        },
                        valueRange = 2f..10f
                    )
                }

                SunoCard(Modifier.fillMaxWidth(), shape = RoundedCornerShape(24.dp), contentPadding = PaddingValues(18.dp)) {
                    Text(if (english) "FLOW INTENSITY" else "रक्तस्रावाचे प्रमाण", color = palette.inkMuted, style = MaterialTheme.typography.labelSmall)
                    Spacer(Modifier.height(10.dp))
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("light" to (if (english) "Light" else "हलकी"), "medium" to (if (english) "Medium" else "मध्यम"), "heavy" to (if (english) "Heavy" else "जास्त")).forEach { (k, label) ->
                            val selected = flow == k
                            Surface(
                                shape = CircleShape,
                                color = if (selected) palette.auraPink else palette.surfaceRaised,
                                border = BorderStroke(1.dp, if (selected) palette.auraPink else palette.hairline),
                                modifier = Modifier.weight(1f).clip(CircleShape).clickable { flow = k }
                            ) {
                                Box(Modifier.padding(vertical = 10.dp), contentAlignment = Alignment.Center) {
                                    Text(label, color = if (selected) Color.White else palette.ink, style = MaterialTheme.typography.labelMedium)
                                }
                            }
                        }
                    }
                    Spacer(Modifier.height(16.dp))
                    Text(if (english) "MOOD & SYMPTOMS" else "मनःस्थिती आणि लक्षणे", color = palette.inkMuted, style = MaterialTheme.typography.labelSmall)
                    Spacer(Modifier.height(10.dp))
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        symptomChoices.forEach { (en, mr) ->
                            val on = en in symptoms
                            Surface(
                                shape = CircleShape,
                                color = if (on) palette.primaryPill else palette.surfaceRaised,
                                border = BorderStroke(1.dp, if (on) palette.primaryPill else palette.hairline),
                                modifier = Modifier.clip(CircleShape).clickable {
                                    symptoms = if (on) symptoms - en else symptoms + en
                                }
                            ) {
                                Text(
                                    text = if (english) en else mr,
                                    color = if (on) palette.onPrimaryPill else palette.ink,
                                    style = MaterialTheme.typography.labelMedium,
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                                )
                            }
                        }
                    }
                    Spacer(Modifier.height(16.dp))
                    SunoPillButton(
                        text = if (savedBanner) (if (english) "Saved offline ✓" else "जतन झाले ✓")
                        else (if (english) "Save today’s log" else "आजची नोंद जतन करा"),
                        onClick = {
                            store.prefs.edit()
                                .putString("${dayKey}_flow", flow)
                                .putStringSet("${dayKey}_symptoms", HashSet(symptoms))
                                .apply()
                            savedBanner = true
                        },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            CycleTab.TRENDS -> {
                val avgLen = CycleCalculator.averageCycleLength(history, cycleLength)
                val variation = CycleCalculator.variationDays(history)
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    SunoCard(Modifier.weight(1f), shape = RoundedCornerShape(20.dp), contentPadding = PaddingValues(16.dp)) {
                        Text(if (english) "AVERAGE" else "सरासरी", color = palette.inkMuted, style = MaterialTheme.typography.labelSmall)
                        Text("${avgLen}d", color = palette.ink, style = MaterialTheme.typography.displaySmall)
                    }
                    SunoCard(Modifier.weight(1f), shape = RoundedCornerShape(20.dp), contentPadding = PaddingValues(16.dp)) {
                        Text(if (english) "VARIATION" else "फरक", color = palette.inkMuted, style = MaterialTheme.typography.labelSmall)
                        Text("±${variation}d", color = if (variation <= 4) palette.success else palette.warning, style = MaterialTheme.typography.displaySmall)
                    }
                }
                SunoCard(Modifier.fillMaxWidth(), shape = RoundedCornerShape(24.dp), contentPadding = PaddingValues(18.dp)) {
                    Text(if (english) "RECENT CYCLES (DAYS)" else "मागील चक्रे (दिवस)", color = palette.inkMuted, style = MaterialTheme.typography.labelSmall)
                    Spacer(Modifier.height(14.dp))
                    val maxH = (history.maxOrNull() ?: 30).coerceAtLeast(1)
                    Row(Modifier.fillMaxWidth().height(110.dp), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.Bottom) {
                        history.forEachIndexed { i, d ->
                            Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Bottom) {
                                Text("$d", color = palette.inkSoft, style = MaterialTheme.typography.labelSmall)
                                Spacer(Modifier.height(4.dp))
                                Box(
                                    Modifier
                                        .fillMaxWidth(0.72f)
                                        .height((72f * d / maxH).coerceAtLeast(10f).dp)
                                        .clip(CircleShape)
                                        .background(Brush.verticalGradient(listOf(palette.auraPink, palette.auraOrange)))
                                )
                                Spacer(Modifier.height(4.dp))
                                Text("C${i + 1}", color = palette.inkDim, style = MaterialTheme.typography.labelSmall)
                            }
                        }
                    }
                    Spacer(Modifier.height(16.dp))
                    SunoPillButton(
                        text = if (english) "Export cycle PDF" else "सायकल PDF अहवाल",
                        icon = Icons.Default.PictureAsPdf,
                        onClick = { onExportCyclePdf(avgLen, periodLength, history, symptoms) },
                        modifier = Modifier.fillMaxWidth(),
                        height = 46.dp
                    )
                }
            }
        }
    }
}
