package com.projectbharat.counterapp.ui.screens

import android.content.Context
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
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.projectbharat.counterapp.ui.components.GlassCircleIconButton
import com.projectbharat.counterapp.ui.components.ScreenScaffoldHeader
import com.projectbharat.counterapp.ui.components.SunoAuraPillButton
import com.projectbharat.counterapp.ui.components.SunoCard
import com.projectbharat.counterapp.ui.components.SunoPillButton
import com.projectbharat.counterapp.ui.components.SunoSegmentedControl
import com.projectbharat.counterapp.ui.components.SunoStatusBadge
import com.projectbharat.counterapp.ui.theme.BilanTheme
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter

enum class CareSection { LABOR, SCANS, DAILY, BAG }

data class ContractionRecord(
    val startedAtMs: Long,
    val endedAtMs: Long
) {
    val durationSec: Long get() = ((endedAtMs - startedAtMs) / 1000L).coerceAtLeast(1L)
}

object ContractionFormatter {
    fun formatDuration(seconds: Long): String {
        val safe = seconds.coerceAtLeast(0L)
        val m = safe / 60L
        val s = safe % 60L
        return "%02d:%02d".format(m, s)
    }

    fun formatIntervalMinutes(currentStartMs: Long, previousStartMs: Long?): String {
        if (previousStartMs == null || currentStartMs <= previousStartMs) return "—"
        val diffSec = (currentStartMs - previousStartMs) / 1000L
        return if (diffSec < 60L) "${diffSec}s" else "${diffSec / 60L}m ${(diffSec % 60L)}s"
    }

    fun serialize(items: List<ContractionRecord>): String =
        items.take(40).joinToString(";") { "${it.startedAtMs},${it.endedAtMs}" }

    fun parse(raw: String?): List<ContractionRecord> {
        if (raw.isNullOrBlank()) return emptyList()
        return raw.split(";").mapNotNull { entry ->
            val parts = entry.split(",")
            if (parts.size != 2) return@mapNotNull null
            val start = parts[0].toLongOrNull() ?: return@mapNotNull null
            val end = parts[1].toLongOrNull() ?: return@mapNotNull null
            if (end > start) ContractionRecord(start, end) else null
        }
    }
}

private data class CareChecklistItem(val id: String, val meta: String, val en: String, val mr: String)

private val indianScansAndAnc = listOf(
    CareChecklistItem("dating", "6–10w", "Dating & viability scan", "डेटिंग आणि हृदयगती स्कॅन"),
    CareChecklistItem("nt", "11–14w", "NT scan + Double Marker", "NT स्कॅन + डबल मार्कर"),
    CareChecklistItem("td1", "14–16w", "Td-1 vaccine (MCP card)", "Td-1 लस (MCP कार्ड)"),
    CareChecklistItem("tiffa", "18–22w", "Anomaly / TIFFA scan", "अनॉमली / TIFFA स्कॅन"),
    CareChecklistItem("echo", "18–24w", "Fetal echo (if advised)", "फीटल इको (डॉक्टरांच्या सल्ल्याने)"),
    CareChecklistItem("td2", "24–28w", "Td-2 booster + sugar (GDM) test", "Td-2 बूस्टर + शुगर तपासणी"),
    CareChecklistItem("growth", "28–36w", "Growth scan & Doppler", "ग्रोथ स्कॅन व डॉप्लर")
)

private val dailySupplements = listOf(
    CareChecklistItem("folic", "Daily", "Folic acid / prenatal", "फॉलिक अॅसिड गोळी"),
    CareChecklistItem("ifa", "Daily", "Iron (IFA) tablet", "लोह (IFA) गोळी"),
    CareChecklistItem("calcium", "Daily", "Calcium + Vitamin D", "कॅल्शियम + व्हिटॅमिन D")
)

private val hospitalBagMother = listOf(
    CareChecklistItem("mcp", "Mother", "MCP card & scan folder", "MCP कार्ड आणि सर्व रिपोर्ट्स"),
    CareChecklistItem("gowns", "Mother", "Comfortable nursing gowns (3)", "आरामदायी गाऊन (३)"),
    CareChecklistItem("pads", "Mother", "Maternity pads & toiletries", "मॅटर्निटी पॅड्स व साहित्य")
)

private val hospitalBagBaby = listOf(
    CareChecklistItem("wraps", "Baby", "Soft cotton wraps & jablas (4)", "सुती कपडे व झबले (४)"),
    CareChecklistItem("diapers", "Baby", "Newborn diapers & wipes", "नवजात डायपर्स व वाइप्स"),
    CareChecklistItem("warm", "Baby", "Cap, mittens & blanket", "टोपी, हातमोजे व ब्लँकेट")
)

private val hospitalBagDocs = listOf(
    CareChecklistItem("id", "Docs", "ID proofs & insurance card", "ओळखपत्र व विमा कागदपत्रे"),
    CareChecklistItem("hosp", "Docs", "Hospital registration papers", "रुग्णालय नोंदणी कागदपत्रे")
)

private val careTimeFmt = DateTimeFormatter.ofPattern("hh:mm a")

@Composable
fun PregnancyCareHubScreen(
    english: Boolean,
    initialSection: CareSection,
    clock: Long,
    contractionStartMs: Long?,
    contractions: List<ContractionRecord>,
    onToggleContraction: () -> Unit,
    onClearContractions: () -> Unit,
    onDeleteContraction: (Long) -> Unit
) {
    val context = LocalContext.current
    val palette = BilanTheme.palette
    val prefs = remember(context) { context.getSharedPreferences("pregnancy_care_hub", Context.MODE_PRIVATE) }
    val todayKey = remember { LocalDate.now().toString() }

    var section by remember(initialSection) { mutableStateOf(initialSection) }
    var checkedScans by remember { mutableStateOf(prefs.getStringSet("scans_done", emptySet()).orEmpty().toSet()) }
    var checkedBag by remember { mutableStateOf(prefs.getStringSet("bag_done", emptySet()).orEmpty().toSet()) }
    var checkedMeds by remember {
        mutableStateOf(prefs.getStringSet("meds_$todayKey", emptySet()).orEmpty().toSet())
    }
    var waterCount by remember { mutableIntStateOf(prefs.getInt("water_$todayKey", 0)) }
    var bagGroup by remember { mutableStateOf("mother") }

    fun saveSet(key: String, value: Set<String>) {
        prefs.edit().putStringSet(key, value).apply()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(bottom = 128.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        ScreenScaffoldHeader(
            title = if (english) "Care Hub" else "काळजी केंद्र",
            subtitle = if (english) "Contractions, Indian MCP scans, daily care & bag"
            else "कळा टायमर, स्कॅन, दैनिक गोळ्या व रुग्णालय बॅग"
        )

        SunoSegmentedControl(
            options = listOf(
                CareSection.LABOR to (if (english) "Labor" else "कळा"),
                CareSection.SCANS to (if (english) "Scans" else "स्कॅन"),
                CareSection.DAILY to (if (english) "Daily" else "दैनिक"),
                CareSection.BAG to (if (english) "Bag" else "बॅग")
            ),
            selected = section,
            onSelect = { section = it },
            modifier = Modifier.fillMaxWidth()
        )

        when (section) {
            CareSection.LABOR -> {
                val activeSec = contractionStartMs?.let { ((clock - it) / 1000L).coerceAtLeast(0L) } ?: 0L
                SunoCard(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(28.dp),
                    containerColor = palette.surfaceCard,
                    borderColor = if (contractionStartMs != null) palette.auraPink.copy(alpha = 0.6f) else palette.hairlineStrong,
                    contentPadding = PaddingValues(24.dp)
                ) {
                    Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                        SunoStatusBadge(
                            text = if (contractionStartMs != null) (if (english) "CONTRACTION ACTIVE" else "कळ सुरू आहे")
                            else (if (english) "READY" else "तयार"),
                            color = if (contractionStartMs != null) palette.auraPink else palette.inkMuted,
                            backgroundColor = if (contractionStartMs != null) palette.pinkWash else palette.surfaceRaised,
                            showDot = contractionStartMs != null
                        )
                        Spacer(Modifier.height(10.dp))
                        Text(
                            text = ContractionFormatter.formatDuration(activeSec),
                            color = palette.ink,
                            style = MaterialTheme.typography.displayLarge
                        )
                        Spacer(Modifier.height(16.dp))
                        if (contractionStartMs != null) {
                            SunoPillButton(
                                text = if (english) "Stop contraction" else "कळ थांबली",
                                onClick = onToggleContraction,
                                containerColor = palette.danger,
                                contentColor = Color.White,
                                modifier = Modifier.fillMaxWidth(),
                                height = 52.dp
                            )
                        } else {
                            SunoAuraPillButton(
                                text = if (english) "Start contraction" else "कळ सुरू झाली",
                                onClick = onToggleContraction,
                                modifier = Modifier.fillMaxWidth(),
                                height = 52.dp
                            )
                        }
                    }
                }

                SunoCard(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    containerColor = palette.warningWash.copy(alpha = if (palette.isDark) 0.55f else 0.78f),
                    borderColor = palette.warning.copy(alpha = 0.35f),
                    contentPadding = PaddingValues(16.dp)
                ) {
                    Text(
                        if (english) "5-1-1 HOSPITAL GUIDE" else "५-१-१ रुग्णालय सूचना",
                        color = palette.warning,
                        style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 0.9.sp, fontWeight = FontWeight.SemiBold)
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        if (english) "Contact your maternity-care team if contractions are about 5 minutes apart, lasting ~1 minute each, for 1 hour—or anytime bleeding occurs or water breaks."
                        else "दर ५ मिनिटांनी सुमारे १ मिनिट टिकणाऱ्या कळा १ तास येत राहिल्यास किंवा पाणी/रक्तस्राव झाल्यास त्वरित डॉक्टरांना संपर्क साधा.",
                        color = palette.inkSoft,
                        style = MaterialTheme.typography.bodySmall
                    )
                }

                if (contractions.isNotEmpty()) {
                    Row(
                        Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            if (english) "RECENT LOG (${contractions.size})" else "मागील नोंदी (${contractions.size})",
                            color = palette.inkMuted,
                            style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.0.sp)
                        )
                        TextButton(onClick = onClearContractions) {
                            Text(if (english) "Clear all" else "सर्व हटवा", color = palette.danger, style = MaterialTheme.typography.labelSmall)
                        }
                    }
                    contractions.forEachIndexed { idx, record ->
                        val prevStart = contractions.getOrNull(idx + 1)?.startedAtMs
                        val startLabel = Instant.ofEpochMilli(record.startedAtMs).atZone(ZoneId.systemDefault()).format(careTimeFmt)
                        SunoCard(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(18.dp),
                            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp)
                        ) {
                            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                                Column(Modifier.weight(1f)) {
                                    Text(startLabel, color = palette.ink, style = MaterialTheme.typography.titleSmall)
                                    Text(
                                        (if (english) "Spacing: " else "अंतर: ") + ContractionFormatter.formatIntervalMinutes(record.startedAtMs, prevStart),
                                        color = palette.auraGold,
                                        style = MaterialTheme.typography.labelSmall
                                    )
                                }
                                Text(
                                    ContractionFormatter.formatDuration(record.durationSec),
                                    color = palette.ink,
                                    style = MaterialTheme.typography.titleMedium
                                )
                                Spacer(Modifier.width(10.dp))
                                GlassCircleIconButton(
                                    icon = Icons.Default.Delete,
                                    contentDescription = if (english) "Delete" else "हटवा",
                                    onClick = { onDeleteContraction(record.startedAtMs) },
                                    size = 32.dp
                                )
                            }
                        }
                    }
                }
            }

            CareSection.SCANS -> {
                val doneCount = indianScansAndAnc.count { it.id in checkedScans }
                SunoCard(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    contentPadding = PaddingValues(18.dp)
                ) {
                    Row(
                        Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                if (english) "MCP Scans & Vaccines" else "MCP स्कॅन व लसी",
                                color = palette.ink,
                                style = MaterialTheme.typography.headlineMedium
                            )
                            Text(
                                if (english) "Standard Indian antenatal timeline" else "भारतीय गर्भकाळ तपासणी वेळापत्रक",
                                color = palette.inkMuted,
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                        SunoStatusBadge(
                            text = "$doneCount/${indianScansAndAnc.size}",
                            color = palette.success,
                            backgroundColor = palette.successWash
                        )
                    }
                    Spacer(Modifier.height(14.dp))
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        indianScansAndAnc.forEach { item ->
                            val isDone = item.id in checkedScans
                            CareToggleRow(
                                meta = item.meta,
                                title = if (english) item.en else item.mr,
                                checked = isDone,
                                onToggle = {
                                    checkedScans = if (isDone) checkedScans - item.id else checkedScans + item.id
                                    saveSet("scans_done", checkedScans)
                                }
                            )
                        }
                    }
                }
            }

            CareSection.DAILY -> {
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
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Box(
                                Modifier.size(40.dp).clip(CircleShape).background(palette.pinkWash),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Default.WaterDrop, null, tint = palette.auraPink, modifier = Modifier.size(20.dp))
                            }
                            Column {
                                Text(if (english) "Hydration" else "पाणी", color = palette.ink, style = MaterialTheme.typography.titleMedium)
                                Text(if (english) "Resets daily automatically" else "दररोज आपोआप रीसेट होते", color = palette.inkMuted, style = MaterialTheme.typography.labelSmall)
                            }
                        }
                        Text("$waterCount / 8", color = palette.ink, style = MaterialTheme.typography.headlineMedium)
                    }
                    Spacer(Modifier.height(12.dp))
                    Box(
                        Modifier.fillMaxWidth().height(8.dp).clip(CircleShape).background(palette.surfaceRaised)
                    ) {
                        Box(
                            Modifier
                                .fillMaxWidth((waterCount / 8f).coerceIn(0.02f, 1f))
                                .height(8.dp)
                                .clip(CircleShape)
                                .background(palette.auraBrush)
                        )
                    }
                    Spacer(Modifier.height(14.dp))
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        GlassCircleIconButton(
                            icon = Icons.Default.Remove,
                            contentDescription = if (english) "Remove glass" else "कमी करा",
                            enabled = waterCount > 0,
                            onClick = {
                                waterCount = (waterCount - 1).coerceAtLeast(0)
                                prefs.edit().putInt("water_$todayKey", waterCount).apply()
                            },
                            size = 44.dp
                        )
                        SunoPillButton(
                            text = if (english) "+1 glass of water" else "+१ ग्लास पाणी",
                            icon = Icons.Default.Add,
                            onClick = {
                                waterCount = (waterCount + 1).coerceAtMost(12)
                                prefs.edit().putInt("water_$todayKey", waterCount).apply()
                            },
                            modifier = Modifier.weight(1f),
                            height = 44.dp
                        )
                    }
                }

                SunoCard(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    contentPadding = PaddingValues(18.dp)
                ) {
                    Text(
                        if (english) "TODAY’S SUPPLEMENTS" else "आजच्या गोळ्या",
                        color = palette.inkMuted,
                        style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.0.sp)
                    )
                    Spacer(Modifier.height(12.dp))
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        dailySupplements.forEach { item ->
                            val isDone = item.id in checkedMeds
                            CareToggleRow(
                                meta = item.meta,
                                title = if (english) item.en else item.mr,
                                checked = isDone,
                                onToggle = {
                                    checkedMeds = if (isDone) checkedMeds - item.id else checkedMeds + item.id
                                    saveSet("meds_$todayKey", checkedMeds)
                                }
                            )
                        }
                    }
                }
            }

            CareSection.BAG -> {
                val activeList = when (bagGroup) {
                    "baby" -> hospitalBagBaby
                    "docs" -> hospitalBagDocs
                    else -> hospitalBagMother
                }
                val allBag = hospitalBagMother + hospitalBagBaby + hospitalBagDocs
                val totalDone = allBag.count { it.id in checkedBag }
                SunoCard(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    contentPadding = PaddingValues(18.dp)
                ) {
                    Row(
                        Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(if (english) "Hospital bag" else "रुग्णालय बॅग", color = palette.ink, style = MaterialTheme.typography.headlineMedium)
                        SunoStatusBadge(
                            text = "$totalDone/${allBag.size}",
                            color = palette.success,
                            backgroundColor = palette.successWash
                        )
                    }
                    Spacer(Modifier.height(12.dp))
                    SunoSegmentedControl(
                        options = listOf(
                            "mother" to (if (english) "Mother" else "आई"),
                            "baby" to (if (english) "Baby" else "बाळ"),
                            "docs" to (if (english) "Docs" else "कागदपत्रे")
                        ),
                        selected = bagGroup,
                        onSelect = { bagGroup = it },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(Modifier.height(12.dp))
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        activeList.forEach { item ->
                            val isDone = item.id in checkedBag
                            CareToggleRow(
                                meta = item.meta,
                                title = if (english) item.en else item.mr,
                                checked = isDone,
                                onToggle = {
                                    checkedBag = if (isDone) checkedBag - item.id else checkedBag + item.id
                                    saveSet("bag_done", checkedBag)
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CareToggleRow(
    meta: String,
    title: String,
    checked: Boolean,
    onToggle: () -> Unit
) {
    val palette = BilanTheme.palette
    Surface(
        modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).clickable(onClick = onToggle),
        shape = RoundedCornerShape(16.dp),
        color = if (checked) palette.successWash.copy(alpha = 0.65f) else palette.surfaceRaised,
        border = BorderStroke(1.dp, if (checked) palette.success.copy(alpha = 0.4f) else palette.hairline)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(Modifier.weight(1f)) {
                Text(
                    text = meta,
                    color = if (checked) palette.success else palette.auraGold,
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold)
                )
                Text(
                    text = title,
                    color = if (checked) palette.inkSoft else palette.ink,
                    style = MaterialTheme.typography.bodyMedium,
                    textDecoration = if (checked) TextDecoration.LineThrough else TextDecoration.None
                )
            }
            Box(
                modifier = Modifier
                    .size(26.dp)
                    .clip(CircleShape)
                    .background(if (checked) palette.success else Color.Transparent)
                    .border(1.5.dp, if (checked) palette.success else palette.hairlineStrong, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                if (checked) {
                    Icon(Icons.Default.Check, null, tint = Color(0xFF0A0F0C), modifier = Modifier.size(16.dp))
                }
            }
        }
    }
}
