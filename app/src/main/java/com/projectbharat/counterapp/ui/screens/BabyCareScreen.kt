package com.projectbharat.counterapp.ui.screens

import android.app.DatePickerDialog
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.projectbharat.counterapp.lifecycle.FeedEntry
import com.projectbharat.counterapp.lifecycle.GrowthEntry
import com.projectbharat.counterapp.lifecycle.IndianVaccineSchedules
import com.projectbharat.counterapp.lifecycle.LifecyclePrefs
import com.projectbharat.counterapp.lifecycle.WakeWindowGuide
import com.projectbharat.counterapp.ui.components.ScreenScaffoldHeader
import com.projectbharat.counterapp.ui.components.SunoAuraPillButton
import com.projectbharat.counterapp.ui.components.SunoCard
import com.projectbharat.counterapp.ui.components.SunoPillButton
import com.projectbharat.counterapp.ui.components.SunoSecondaryPillButton
import com.projectbharat.counterapp.ui.components.SunoSegmentedControl
import com.projectbharat.counterapp.ui.components.SunoStatusBadge
import com.projectbharat.counterapp.ui.theme.BilanTheme
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit

enum class BabyTab { FEED, VACCINES, GROWTH, MOM }

private data class MilestoneItem(val id: String, val age: String, val en: String, val mr: String)

private val babyMilestones = listOf(
    MilestoneItem("gaze", "0–6w", "Fixes gaze on parent’s face", "आई-वडिलांकडे लक्ष देऊन पाहणे"),
    MilestoneItem("smile", "6–8w", "First social smile", "ओळखीचे पहिले हसू"),
    MilestoneItem("head", "8–12w", "Holds head steady briefly", "डोके थोडे स्थिर ठेवणे"),
    MilestoneItem("coo", "2–4m", "Coos and responds to voice", "आवाजाला प्रतिसाद देणे"),
    MilestoneItem("roll", "4–6m", "Rolls tummy to back", "कुशीवरून पालथे वळणे"),
    MilestoneItem("sit", "6–8m", "Sits with light support", "आधाराने बसणे")
)

private val babyTimeFmt = DateTimeFormatter.ofPattern("hh:mm a")
private val babyDateFmt = DateTimeFormatter.ofPattern("dd MMM yyyy")

@Composable
fun BabyCareScreen(
    english: Boolean,
    activeTab: BabyTab,
    onSelectTab: (BabyTab) -> Unit,
    clock: Long,
    babyName: String = "",
    feeds: List<FeedEntry> = emptyList(),
    feedSide: String,
    feedStartMs: Long?,
    sleepStartMs: Long?,
    onSetFeedSide: (String) -> Unit,
    onToggleFeed: () -> Unit,
    onToggleSleep: () -> Unit,
    onLogBottleMl: (Int) -> Unit,
    onExportPediatricPdf: (String, LocalDate, Int, String, Set<String>, List<GrowthEntry>) -> Unit
) {
    val context = LocalContext.current
    val palette = BilanTheme.palette
    val store = remember(context) { LifecyclePrefs(context) }
    val todayKey = remember { LocalDate.now().toString() }

    var babyDob by remember { mutableStateOf(store.babyDob()) }
    val ageWeeks = remember(babyDob) { ChronoUnit.WEEKS.between(babyDob, LocalDate.now()).toInt().coerceAtLeast(0) }
    val wakeWindow = remember(ageWeeks) { WakeWindowGuide.recommendedWindowMinutes(ageWeeks) }

    var wetCount by remember { mutableIntStateOf(store.diaperCount("wet", todayKey)) }
    var dirtyCount by remember { mutableIntStateOf(store.diaperCount("dirty", todayKey)) }
    var mixedCount by remember { mutableIntStateOf(store.diaperCount("mixed", todayKey)) }
    var vaccinePlan by remember { mutableStateOf(store.vaccinePlan()) }
    var vaccinesDone by remember { mutableStateOf(store.vaccinesDone()) }
    var milestonesDone by remember { mutableStateOf(store.milestonesDone()) }
    var growth by remember {
        mutableStateOf(
            store.growthEntries().ifEmpty { listOf(GrowthEntry(babyDob.toString(), 3.1, 49.5)) }
        )
    }

    var momMood by remember { mutableStateOf(store.prefs.getString("mom_mood_$todayKey", "Calm") ?: "Calm") }
    var momEnergy by remember { mutableIntStateOf(store.prefs.getInt("mom_energy_$todayKey", 3)) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(bottom = 142.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        ScreenScaffoldHeader(
            title = babyName.ifBlank { if (english) "Baby Care" else "बाळाची काळजी" },
            subtitle = if (english) "$ageWeeks weeks old · Wake window ${wakeWindow.first}–${wakeWindow.second} min"
            else "$ageWeeks आठवडे · झोप अंतर ${wakeWindow.first}–${wakeWindow.second} मिनिटे"
        )

        SunoSegmentedControl(
            options = listOf(
                BabyTab.FEED to (if (english) "Feed" else "आहार"),
                BabyTab.VACCINES to (if (english) "Vaccines" else "लसीकरण"),
                BabyTab.GROWTH to (if (english) "Growth" else "वाढ"),
                BabyTab.MOM to (if (english) "Mom" else "आई")
            ),
            selected = activeTab,
            onSelect = onSelectTab,
            modifier = Modifier.fillMaxWidth()
        )

        when (activeTab) {
            BabyTab.FEED -> {
                val activeFeedSec = feedStartMs?.let { ((clock - it) / 1000L).coerceAtLeast(0L) } ?: 0L
                val activeSleepSec = sleepStartMs?.let { ((clock - it) / 1000L).coerceAtLeast(0L) } ?: 0L

                SunoCard(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(26.dp),
                    containerColor = palette.surfaceCard,
                    borderColor = if (feedStartMs != null) palette.auraPink.copy(alpha = 0.6f) else palette.hairlineStrong,
                    contentPadding = PaddingValues(18.dp)
                ) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text(if (english) "FEED TIMER" else "आहार टायमर", color = palette.inkMuted, style = MaterialTheme.typography.labelSmall)
                        feeds.firstOrNull()?.let {
                            Text(
                                "${it.label} · ${Instant.ofEpochMilli(it.timestampMs).atZone(ZoneId.systemDefault()).format(babyTimeFmt)}",
                                color = palette.auraGold,
                                style = MaterialTheme.typography.labelSmall
                            )
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("L" to (if (english) "Left breast" else "डावी बाजू"), "R" to (if (english) "Right breast" else "उजवी बाजू")).forEach { (side, label) ->
                            val selected = feedSide == side
                            Surface(
                                shape = CircleShape,
                                color = if (selected) palette.auraPink else palette.surfaceRaised,
                                border = BorderStroke(1.dp, if (selected) palette.auraPink else palette.hairline),
                                modifier = Modifier.weight(1f).clip(CircleShape).clickable { onSetFeedSide(side) }
                            ) {
                                Box(Modifier.padding(vertical = 10.dp), contentAlignment = Alignment.Center) {
                                    Text(label, color = if (selected) Color.White else palette.ink, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
                                }
                            }
                        }
                    }
                    Spacer(Modifier.height(14.dp))
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(ContractionFormatter.formatDuration(activeFeedSec), color = palette.ink, style = MaterialTheme.typography.displayMedium)
                        if (feedStartMs != null) {
                            SunoPillButton(
                                text = if (english) "Save feed" else "जतन करा",
                                onClick = onToggleFeed,
                                height = 46.dp
                            )
                        } else {
                            SunoAuraPillButton(
                                text = if (english) "Start feed" else "सुरू करा",
                                onClick = onToggleFeed,
                                height = 46.dp
                            )
                        }
                    }
                    Spacer(Modifier.height(12.dp))
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(60, 90, 120).forEach { ml ->
                            SunoSecondaryPillButton(
                                text = "+$ml ml",
                                onClick = { onLogBottleMl(ml) },
                                modifier = Modifier.weight(1f),
                                height = 38.dp
                            )
                        }
                    }
                }

                // Diapers & Sleep 2-column Bento
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    SunoCard(Modifier.weight(1f), shape = RoundedCornerShape(22.dp), contentPadding = PaddingValues(14.dp)) {
                        Text(if (english) "DIAPERS TODAY" else "आजचे डायपर्स", color = palette.inkMuted, style = MaterialTheme.typography.labelSmall)
                        Spacer(Modifier.height(8.dp))
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            DiaperPill(if (english) "W" else "ओ", wetCount, palette.success, palette.successWash) {
                                wetCount = store.incrementDiaper("wet", todayKey)
                            }
                            DiaperPill(if (english) "D" else "म", dirtyCount, palette.warning, palette.warningWash) {
                                dirtyCount = store.incrementDiaper("dirty", todayKey)
                            }
                            DiaperPill("+", mixedCount, palette.auraPink, palette.pinkWash) {
                                mixedCount = store.incrementDiaper("mixed", todayKey)
                            }
                        }
                    }
                    SunoCard(Modifier.weight(1f), shape = RoundedCornerShape(22.dp), contentPadding = PaddingValues(14.dp)) {
                        Text(if (english) "SLEEP TIMER" else "झोप टायमर", color = palette.inkMuted, style = MaterialTheme.typography.labelSmall)
                        Spacer(Modifier.height(4.dp))
                        Text(ContractionFormatter.formatDuration(activeSleepSec), color = palette.ink, style = MaterialTheme.typography.headlineMedium)
                        Spacer(Modifier.height(6.dp))
                        SunoPillButton(
                            text = if (sleepStartMs != null) (if (english) "Wake up" else "उठले") else (if (english) "Start nap" else "झोप सुरू"),
                            onClick = onToggleSleep,
                            modifier = Modifier.fillMaxWidth(),
                            height = 34.dp
                        )
                    }
                }

                if (feeds.isNotEmpty()) {
                    SunoCard(Modifier.fillMaxWidth(), shape = RoundedCornerShape(20.dp), contentPadding = PaddingValues(16.dp)) {
                        Text(if (english) "RECENT FEEDS" else "मागील नोंदी", color = palette.inkMuted, style = MaterialTheme.typography.labelSmall)
                        Spacer(Modifier.height(8.dp))
                        feeds.take(4).forEach { entry ->
                            Row(Modifier.fillMaxWidth().padding(vertical = 4.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text(entry.label, color = palette.ink, style = MaterialTheme.typography.bodyMedium)
                                Text(
                                    Instant.ofEpochMilli(entry.timestampMs).atZone(ZoneId.systemDefault()).format(babyTimeFmt),
                                    color = palette.inkMuted,
                                    style = MaterialTheme.typography.labelSmall
                                )
                            }
                        }
                    }
                }
            }

            BabyTab.VACCINES -> {
                val list = IndianVaccineSchedules.forPlan(vaccinePlan)
                val doneCount = list.count { it.code in vaccinesDone }
                SunoCard(Modifier.fillMaxWidth(), shape = RoundedCornerShape(24.dp), contentPadding = PaddingValues(18.dp)) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text(if (english) "Indian immunization" else "भारतीय लसीकरण", color = palette.ink, style = MaterialTheme.typography.headlineMedium)
                            Text(if (english) "Auto-dated from DOB" else "जन्मतारखेवरून आपोआप तारखा", color = palette.inkMuted, style = MaterialTheme.typography.bodySmall)
                        }
                        SunoStatusBadge("$doneCount/${list.size}", palette.success, palette.successWash)
                    }
                    Spacer(Modifier.height(10.dp))
                    SunoSecondaryPillButton(
                        text = (if (english) "DOB: " else "जन्मतारीख: ") + babyDob.format(babyDateFmt),
                        icon = Icons.Default.CalendarToday,
                        onClick = {
                            DatePickerDialog(
                                context,
                                { _, y, m, d ->
                                    val picked = LocalDate.of(y, m + 1, d)
                                    babyDob = picked
                                    store.setBabyDob(picked)
                                },
                                babyDob.year,
                                babyDob.monthValue - 1,
                                babyDob.dayOfMonth
                            ).apply { datePicker.maxDate = System.currentTimeMillis() }.show()
                        },
                        modifier = Modifier.fillMaxWidth(),
                        height = 42.dp
                    )
                    Spacer(Modifier.height(10.dp))
                    SunoSegmentedControl(
                        options = listOf("UIP" to (if (english) "Govt · UIP" else "सरकारी · UIP"), "IAP" to (if (english) "Private · IAP" else "खाजगी · IAP")),
                        selected = vaccinePlan,
                        onSelect = {
                            vaccinePlan = it
                            store.setVaccinePlan(it)
                        },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(Modifier.height(12.dp))
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        list.forEach { item ->
                            val isDone = item.code in vaccinesDone
                            val due = IndianVaccineSchedules.dueDate(babyDob, item)
                            Surface(
                                modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).clickable {
                                    vaccinesDone = if (isDone) vaccinesDone - item.code else vaccinesDone + item.code
                                    store.setVaccinesDone(vaccinesDone)
                                },
                                shape = RoundedCornerShape(16.dp),
                                color = if (isDone) palette.successWash.copy(alpha = 0.65f) else palette.surfaceRaised,
                                border = BorderStroke(1.dp, if (isDone) palette.success.copy(alpha = 0.4f) else palette.hairline)
                            ) {
                                Row(Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Column(Modifier.weight(1f)) {
                                        Text(
                                            "${if (english) item.ageLabelEn else item.ageLabelMr} · ${due.format(DateTimeFormatter.ofPattern("dd MMM yy"))}",
                                            color = if (isDone) palette.success else palette.auraGold,
                                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold)
                                        )
                                        Text(
                                            if (english) item.nameEn else item.nameMr,
                                            color = palette.ink,
                                            style = MaterialTheme.typography.bodySmall,
                                            textDecoration = if (isDone) TextDecoration.LineThrough else TextDecoration.None
                                        )
                                    }
                                    Box(
                                        Modifier.size(26.dp).clip(CircleShape)
                                            .background(if (isDone) palette.success else Color.Transparent)
                                            .border(1.5.dp, if (isDone) palette.success else palette.hairlineStrong, CircleShape),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        if (isDone) Icon(Icons.Default.Check, null, tint = Color(0xFF0A0F0C), modifier = Modifier.size(16.dp))
                                    }
                                }
                            }
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                    Text(
                        if (english) "Reference schedule only. Confirm exact dates and catch-up doses with your pediatrician."
                        else "ही फक्त संदर्भासाठी यादी आहे. अचूक तारखा आपल्या डॉक्टरांकडून तपासून घ्या.",
                        color = palette.inkDim,
                        style = MaterialTheme.typography.labelSmall
                    )
                }
            }

            BabyTab.GROWTH -> {
                val latest = growth.last()
                val maxW = (growth.maxOfOrNull { it.weightKg } ?: 5.0).coerceAtLeast(1.0)
                SunoCard(Modifier.fillMaxWidth(), shape = RoundedCornerShape(24.dp), contentPadding = PaddingValues(18.dp)) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Column {
                            Text(if (english) "LATEST WEIGHT" else "सध्याचे वजन", color = palette.inkMuted, style = MaterialTheme.typography.labelSmall)
                            Text("%.1f kg".format(latest.weightKg), color = palette.ink, style = MaterialTheme.typography.displaySmall)
                        }
                        SunoPillButton(
                            text = "+0.2 kg",
                            icon = Icons.Default.Add,
                            onClick = {
                                val next = (growth + GrowthEntry(todayKey, ((latest.weightKg + 0.2) * 10).toInt() / 10.0)).takeLast(12)
                                growth = next
                                store.setGrowthEntries(next)
                            },
                            height = 40.dp
                        )
                    }
                    Spacer(Modifier.height(14.dp))
                    Row(Modifier.fillMaxWidth().height(92.dp), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.Bottom) {
                        growth.takeLast(7).forEach { entry ->
                            Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Bottom) {
                                Text("%.1f".format(entry.weightKg), color = palette.inkSoft, style = MaterialTheme.typography.labelSmall)
                                Spacer(Modifier.height(4.dp))
                                Box(
                                    Modifier.fillMaxWidth(0.7f)
                                        .height((60f * (entry.weightKg / maxW).toFloat()).coerceAtLeast(8f).dp)
                                        .clip(CircleShape)
                                        .background(Brush.verticalGradient(listOf(palette.success, palette.auraGold)))
                                )
                            }
                        }
                    }
                    Spacer(Modifier.height(14.dp))
                    SunoPillButton(
                        text = if (english) "Export pediatric PDF" else "बाळाचा PDF अहवाल",
                        icon = Icons.Default.PictureAsPdf,
                        onClick = { onExportPediatricPdf(babyName, babyDob, ageWeeks, vaccinePlan, vaccinesDone, growth) },
                        modifier = Modifier.fillMaxWidth(),
                        height = 44.dp
                    )
                }

                SunoCard(Modifier.fillMaxWidth(), shape = RoundedCornerShape(24.dp), contentPadding = PaddingValues(18.dp)) {
                    Text(if (english) "MILESTONES (0–8 MONTHS)" else "विकासाचे टप्पे", color = palette.inkMuted, style = MaterialTheme.typography.labelSmall)
                    Spacer(Modifier.height(10.dp))
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        babyMilestones.forEach { m ->
                            val ok = m.id in milestonesDone
                            Surface(
                                modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).clickable {
                                    milestonesDone = if (ok) milestonesDone - m.id else milestonesDone + m.id
                                    store.setMilestonesDone(milestonesDone)
                                },
                                shape = RoundedCornerShape(16.dp),
                                color = if (ok) palette.successWash.copy(alpha = 0.6f) else palette.surfaceRaised,
                                border = BorderStroke(1.dp, if (ok) palette.success.copy(alpha = 0.4f) else palette.hairline)
                            ) {
                                Row(Modifier.fillMaxWidth().padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Column(Modifier.weight(1f)) {
                                        Text(m.age, color = palette.auraGold, style = MaterialTheme.typography.labelSmall)
                                        Text(if (english) m.en else m.mr, color = palette.ink, style = MaterialTheme.typography.bodySmall)
                                    }
                                    Box(
                                        Modifier.size(24.dp).clip(CircleShape)
                                            .background(if (ok) palette.success else Color.Transparent)
                                            .border(1.5.dp, if (ok) palette.success else palette.hairlineStrong, CircleShape),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        if (ok) Icon(Icons.Default.Check, null, tint = Color(0xFF0A0F0C), modifier = Modifier.size(14.dp))
                                    }
                                }
                            }
                        }
                    }
                }
            }

            BabyTab.MOM -> {
                SunoCard(Modifier.fillMaxWidth(), shape = RoundedCornerShape(24.dp), contentPadding = PaddingValues(18.dp)) {
                    Text(if (english) "HOW ARE YOU FEELING?" else "आज तुम्हाला कसे वाटत आहे?", color = palette.ink, style = MaterialTheme.typography.headlineMedium)
                    Text(
                        if (english) "Your recovery matters just as much as baby’s milestones." else "बाळाइतकीच तुमचीही काळजी महत्त्वाची आहे.",
                        color = palette.inkMuted,
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                    Spacer(Modifier.height(14.dp))
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("Calm" to "शांत", "Happy" to "आनंदी", "Tired" to "थकवा", "Low" to "ताण").forEach { (en, mr) ->
                            val selected = momMood == en
                            Surface(
                                shape = CircleShape,
                                color = if (selected) palette.primaryPill else palette.surfaceRaised,
                                border = BorderStroke(1.dp, if (selected) palette.primaryPill else palette.hairline),
                                modifier = Modifier.weight(1f).clip(CircleShape).clickable {
                                    momMood = en
                                    store.prefs.edit().putString("mom_mood_$todayKey", en).apply()
                                }
                            ) {
                                Box(Modifier.padding(vertical = 10.dp), contentAlignment = Alignment.Center) {
                                    Text(if (english) en else mr, color = if (selected) palette.onPrimaryPill else palette.ink, style = MaterialTheme.typography.labelSmall)
                                }
                            }
                        }
                    }
                    Spacer(Modifier.height(16.dp))
                    Text(
                        (if (english) "Energy today: " else "आजचा उत्साह: ") + "$momEnergy / 5",
                        color = palette.ink,
                        style = MaterialTheme.typography.labelLarge
                    )
                    Slider(
                        value = momEnergy.toFloat(),
                        onValueChange = {
                            momEnergy = it.toInt()
                            store.prefs.edit().putInt("mom_energy_$todayKey", momEnergy).apply()
                        },
                        valueRange = 1f..5f,
                        steps = 3
                    )
                }

                SunoCard(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    containerColor = palette.warningWash.copy(alpha = if (palette.isDark) 0.55f else 0.78f),
                    borderColor = palette.warning.copy(alpha = 0.35f),
                    contentPadding = PaddingValues(16.dp)
                ) {
                    Text(if (english) "POSTPARTUM SUPPORT" else "प्रसूतीनंतरची काळजी", color = palette.warning, style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold))
                    Spacer(Modifier.height(4.dp))
                    Text(
                        if (english) "If sadness, worry, or exhaustion persists longer than 2 weeks, talk with your doctor or family. Postpartum mood changes are common and treatable."
                        else "२ आठवड्यांहून अधिक काळ नैराश्य, चिंता किंवा खूप थकवा वाटल्यास डॉक्टरांशी व कुटुंबाशी नक्की बोला.",
                        color = palette.inkSoft,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        }
    }
}

@Composable
private fun androidx.compose.foundation.layout.RowScope.DiaperPill(
    label: String,
    count: Int,
    fg: Color,
    bg: Color,
    onClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .weight(1f)
            .clip(RoundedCornerShape(14.dp))
            .background(bg)
            .clickable(onClick = onClick)
            .padding(vertical = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(count.toString(), color = fg, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        Text(label, color = fg, style = MaterialTheme.typography.labelSmall)
    }
}
