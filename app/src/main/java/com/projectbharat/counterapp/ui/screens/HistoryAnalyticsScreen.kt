package com.projectbharat.counterapp.ui.screens

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.content.Context
import android.content.Intent
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.FileProvider
import com.projectbharat.counterapp.data.BabySession
import com.projectbharat.counterapp.data.CounterRepository
import com.projectbharat.counterapp.data.DayTotal
import com.projectbharat.counterapp.ui.components.GlassCircleIconButton
import com.projectbharat.counterapp.ui.components.ScreenScaffoldHeader
import com.projectbharat.counterapp.ui.components.SunoCard
import com.projectbharat.counterapp.ui.components.SunoPillButton
import com.projectbharat.counterapp.ui.components.SunoSecondaryPillButton
import com.projectbharat.counterapp.ui.components.SunoSectionHeader
import com.projectbharat.counterapp.ui.components.SunoSegmentedControl
import com.projectbharat.counterapp.ui.components.SunoStatusBadge
import com.projectbharat.counterapp.ui.theme.BilanTheme
import java.io.File
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter

private enum class HistoryRange { WEEK, MONTH }

private val historyZone: ZoneId = ZoneId.systemDefault()
private val monthFormatter: DateTimeFormatter = DateTimeFormatter.ofPattern("MMMM yyyy")

@Composable
fun HistoryAnalyticsScreen(
    english: Boolean,
    month: LocalDate,
    weekEnd: LocalDate,
    weekDays: List<DayTotal>,
    averageTimeToTenMs: Double?,
    sessions: List<BabySession>,
    onPreviousMonth: () -> Unit,
    onNextMonth: () -> Unit,
    onExportPdf: () -> Unit,
    onEditSession: (BabySession) -> Unit
) {
    val context = LocalContext.current
    val palette = BilanTheme.palette
    var range by remember { mutableStateOf(HistoryRange.MONTH) }
    val fullWeek = remember(weekDays, weekEnd) {
        val map = weekDays.associateBy { it.date }
        (6 downTo 0).map { offset ->
            val date = weekEnd.minusDays(offset.toLong()).toString()
            DayTotal(date, map[date]?.total ?: 0)
        }
    }
    val totalsByDay = remember(sessions) {
        sessions.groupBy { it.date }.mapValues { entry -> entry.value.sumOf { it.movementCount } }
    }
    val daysInMonth = month.lengthOfMonth()
    val monthValues = remember(month, totalsByDay) {
        (1..daysInMonth).map { day -> totalsByDay[month.withDayOfMonth(day).toString()] ?: 0 }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        contentPadding = PaddingValues(bottom = 108.dp)
    ) {
        item {
            ScreenScaffoldHeader(
                title = if (english) "History" else "इतिहास",
                subtitle = if (english) "Patterns, averages, and doctor-ready reports"
                else "दैनिक ओघ, सरासरी आणि PDF अहवाल"
            )
            SunoSegmentedControl(
                options = listOf(
                    HistoryRange.WEEK to (if (english) "7 days" else "७ दिवस"),
                    HistoryRange.MONTH to (if (english) "Month" else "महिना")
                ),
                selected = range,
                onSelect = { range = it },
                modifier = Modifier.fillMaxWidth()
            )
        }

        if (range == HistoryRange.WEEK) {
            val totalWeek = fullWeek.sumOf { it.total }
            item {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    HistoryStatCard(
                        label = if (english) "7-DAY TOTAL" else "७ दिवसांची एकूण",
                        value = totalWeek.toString(),
                        modifier = Modifier.weight(1f)
                    )
                    HistoryStatCard(
                        label = if (english) "DAILY AVG" else "दैनिक सरासरी",
                        value = "%.1f".format(totalWeek / 7.0),
                        modifier = Modifier.weight(1f)
                    )
                }
                Spacer(Modifier.height(10.dp))
                SunoCard(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    contentPadding = PaddingValues(18.dp)
                ) {
                    Text(
                        if (english) "WEEKLY MOVEMENT PATTERN" else "साप्ताहिक हालचालींचा आलेख",
                        color = palette.inkMuted,
                        style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.0.sp)
                    )
                    Spacer(Modifier.height(14.dp))
                    SunoSevenDayBars(
                        days = fullWeek,
                        modifier = Modifier.fillMaxWidth().height(120.dp)
                    )
                    Spacer(Modifier.height(12.dp))
                    Text(
                        text = (if (english) "Avg time to 10 movements: " else "१० हालचालींसाठी सरासरी वेळ: ") +
                            (averageTimeToTenMs?.let { "%.1f min".format(it / 60000.0) } ?: "—"),
                        color = palette.inkSoft,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
                Spacer(Modifier.height(12.dp))
                SunoPillButton(
                    text = if (english) "Share 7-day summary" else "साप्ताहिक सारांश शेअर करा",
                    icon = Icons.Default.Share,
                    onClick = {
                        val lines = buildString {
                            append(if (english) "Bilan · Last 7 days\n" else "Bilan · मागील ७ दिवस\n")
                            fullWeek.forEach { d ->
                                append("${d.date}: ${d.total}\n")
                            }
                            append(if (english) "Total: $totalWeek" else "एकूण: $totalWeek")
                        }
                        val send = Intent(Intent.ACTION_SEND).apply {
                            type = "text/plain"
                            putExtra(Intent.EXTRA_TEXT, lines)
                        }
                        context.startActivity(Intent.createChooser(send, if (english) "Share summary" else "सारांश शेअर करा"))
                    },
                    modifier = Modifier.fillMaxWidth(),
                    height = 48.dp
                )
            }
        } else {
            item {
                Row(
                    Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    GlassCircleIconButton(
                        icon = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                        contentDescription = if (english) "Previous month" else "मागील महिना",
                        onClick = onPreviousMonth,
                        size = 38.dp
                    )
                    Text(
                        month.format(monthFormatter),
                        color = palette.ink,
                        style = MaterialTheme.typography.titleMedium
                    )
                    GlassCircleIconButton(
                        icon = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                        contentDescription = if (english) "Next month" else "पुढील महिना",
                        enabled = month.isBefore(LocalDate.now().withDayOfMonth(1)),
                        onClick = onNextMonth,
                        size = 38.dp
                    )
                }
            }

            item {
                val milestoneTimes = sessions.mapNotNull { it.timeToTenMs }
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        HistoryStatCard(
                            label = if (english) "SESSIONS" else "सत्रे",
                            value = sessions.size.toString(),
                            modifier = Modifier.weight(1f)
                        )
                        HistoryStatCard(
                            label = if (english) "MOVEMENTS" else "हालचाली",
                            value = sessions.sumOf { it.movementCount }.toString(),
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        HistoryStatCard(
                            label = if (english) "AVG / SESSION" else "सरासरी / सत्र",
                            value = if (sessions.isEmpty()) "—" else "%.1f".format(sessions.map { it.movementCount }.average()),
                            modifier = Modifier.weight(1f)
                        )
                        HistoryStatCard(
                            label = if (english) "AVG TO 10" else "१० साठी सरासरी",
                            value = if (milestoneTimes.isEmpty()) "—" else "%.1fm".format(milestoneTimes.average() / 60000.0),
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            item {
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
                        Text(
                            if (english) "DAILY PATTERN" else "दैनिक हालचालींचा आलेख",
                            color = palette.inkMuted,
                            style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.0.sp)
                        )
                        Text(
                            "1–$daysInMonth",
                            color = palette.inkDim,
                            style = MaterialTheme.typography.labelSmall
                        )
                    }
                    Spacer(Modifier.height(14.dp))
                    SunoMonthlyBars(
                        values = monthValues,
                        modifier = Modifier.fillMaxWidth().height(140.dp)
                    )
                    Spacer(Modifier.height(14.dp))
                    SunoPillButton(
                        text = if (english) "Export PDF report" else "PDF अहवाल शेअर करा",
                        icon = Icons.Default.PictureAsPdf,
                        enabled = sessions.isNotEmpty(),
                        onClick = onExportPdf,
                        modifier = Modifier.fillMaxWidth(),
                        height = 46.dp
                    )
                }
            }

            item {
                SunoSectionHeader(
                    title = if (english) "Session records" else "स्वतंत्र सत्रांची नोंद",
                    modifier = Modifier.padding(top = 6.dp)
                )
            }

            if (sessions.isEmpty()) {
                item {
                    SunoCard(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(18.dp),
                        contentPadding = PaddingValues(20.dp)
                    ) {
                        Text(
                            if (english) "No sessions recorded in this month yet."
                            else "या महिन्यात अद्याप सत्रे नोंदलेली नाहीत.",
                            color = palette.inkMuted,
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }
            } else {
                items(sessions, key = { it.id }) { session ->
                    SessionHistoryRow(
                        session = session,
                        english = english,
                        onEditSession = onEditSession
                    )
                }
            }
        }
    }
}

@Composable
private fun SessionHistoryRow(
    session: BabySession,
    english: Boolean,
    onEditSession: (BabySession) -> Unit
) {
    val context = LocalContext.current
    val palette = BilanTheme.palette
    var editOpen by remember(session.id) { mutableStateOf(false) }

    SunoCard(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp)
    ) {
        Row(
            Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(Modifier.weight(1f)) {
                Text(
                    text = "${session.date} · ${periodDisplayLabel(session.dayPeriod, english)}",
                    color = palette.ink,
                    style = MaterialTheme.typography.titleSmall
                )
                Text(
                    text = formatSessionTime(session.startedAt),
                    color = palette.inkMuted,
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.padding(top = 2.dp)
                )
                Row(
                    modifier = Modifier.padding(top = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    session.strength?.let {
                        SunoStatusBadge(
                            text = strengthDisplayLabel(it, english),
                            color = palette.inkSoft,
                            backgroundColor = palette.surfaceRaised
                        )
                    }
                    session.timeToTenMs?.let {
                        SunoStatusBadge(
                            text = (if (english) "10 in " else "१० · ") + "%.1fm".format(it / 60000.0),
                            color = palette.success,
                            backgroundColor = palette.successWash
                        )
                    }
                }
                session.note?.takeIf { it.isNotBlank() }?.let { note ->
                    Text(
                        text = note,
                        color = palette.inkMuted,
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(top = 6.dp)
                    )
                }
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = session.movementCount.toString(),
                    color = palette.ink,
                    style = MaterialTheme.typography.headlineMedium
                )
                Spacer(Modifier.height(4.dp))
                GlassCircleIconButton(
                    icon = Icons.Default.Edit,
                    contentDescription = if (english) "Edit session" else "सत्र संपादित करा",
                    onClick = { editOpen = true },
                    size = 32.dp
                )
            }
        }
    }

    if (editOpen) {
        var editCount by remember(session.id) { mutableStateOf(session.movementCount.toString()) }
        var editDate by remember(session.id) { mutableStateOf(session.date) }
        var editTime by remember(session.id) {
            mutableStateOf(
                Instant.ofEpochMilli(session.startedAt).atZone(historyZone)
                    .toLocalTime().format(DateTimeFormatter.ofPattern("HH:mm"))
            )
        }
        var editStrength by remember(session.id) { mutableStateOf(session.strength ?: "MEDIUM") }
        var editNote by remember(session.id) { mutableStateOf(session.note.orEmpty()) }

        AlertDialog(
            onDismissRequest = { editOpen = false },
            containerColor = palette.surface,
            title = { Text(if (english) "Edit session" else "सत्र संपादित करा", color = palette.ink) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = editCount,
                        onValueChange = { editCount = it.filter(Char::isDigit).take(4) },
                        label = { Text(if (english) "Movement count" else "हालचालींची संख्या") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        SunoSecondaryPillButton(
                            text = editDate,
                            onClick = {
                                val parts = editDate.split("-")
                                if (parts.size == 3) {
                                    DatePickerDialog(
                                        context,
                                        { _, year, m, day ->
                                            editDate = "%04d-%02d-%02d".format(year, m + 1, day)
                                        },
                                        parts[0].toInt(),
                                        parts[1].toInt() - 1,
                                        parts[2].toInt()
                                    ).show()
                                }
                            },
                            modifier = Modifier.weight(1f),
                            height = 40.dp
                        )
                        SunoSecondaryPillButton(
                            text = editTime,
                            onClick = {
                                val parts = editTime.split(":")
                                TimePickerDialog(
                                    context,
                                    { _, hour, minute -> editTime = "%02d:%02d".format(hour, minute) },
                                    parts.getOrNull(0)?.toIntOrNull() ?: 12,
                                    parts.getOrNull(1)?.toIntOrNull() ?: 0,
                                    true
                                ).show()
                            },
                            modifier = Modifier.weight(1f),
                            height = 40.dp
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("LIGHT", "MEDIUM", "STRONG").forEach { value ->
                            val selected = editStrength == value
                            Surface(
                                shape = CircleShape,
                                color = if (selected) palette.primaryPill else palette.surfaceRaised,
                                border = BorderStroke(1.dp, if (selected) palette.primaryPill else palette.hairline),
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(CircleShape)
                                    .clickable { editStrength = value }
                            ) {
                                Box(Modifier.padding(vertical = 8.dp), contentAlignment = Alignment.Center) {
                                    Text(
                                        strengthDisplayLabel(value, english),
                                        color = if (selected) palette.onPrimaryPill else palette.inkMuted,
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            }
                        }
                    }
                    OutlinedTextField(
                        value = editNote,
                        onValueChange = { editNote = it.take(240) },
                        label = { Text(if (english) "Note (optional)" else "टीप (पर्यायी)") },
                        maxLines = 3,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    val count = editCount.toIntOrNull()?.coerceIn(0, 9999)
                    runCatching {
                        val date = LocalDate.parse(editDate)
                        val time = LocalTime.parse(editTime)
                        if (count != null) {
                            val start = date.atTime(time).atZone(historyZone).toInstant().toEpochMilli()
                            val end = start + CounterRepository.TWO_HOURS_MS
                            val period = CounterRepository.dayPeriodForHour(time.hour)
                            onEditSession(
                                session.copy(
                                    date = editDate,
                                    startedAt = start,
                                    endedAt = end,
                                    movementCount = count,
                                    dayPeriod = period,
                                    strength = editStrength,
                                    note = editNote.trim().ifBlank { null },
                                    timeToTenMs = if (count >= 10) session.timeToTenMs else null
                                )
                            )
                            editOpen = false
                        }
                    }
                }) { Text(if (english) "Save" else "जतन करा", color = palette.ink) }
            },
            dismissButton = {
                TextButton(onClick = { editOpen = false }) {
                    Text(if (english) "Cancel" else "रद्द", color = palette.inkMuted)
                }
            }
        )
    }
}

@Composable
private fun HistoryStatCard(label: String, value: String, modifier: Modifier = Modifier) {
    val palette = BilanTheme.palette
    SunoCard(
        modifier = modifier,
        shape = RoundedCornerShape(20.dp),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp)
    ) {
        Text(
            label,
            color = palette.inkMuted,
            style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 0.8.sp)
        )
        Spacer(Modifier.height(4.dp))
        Text(
            value,
            color = palette.ink,
            style = MaterialTheme.typography.displaySmall
        )
    }
}

@Composable
private fun SunoMonthlyBars(values: List<Int>, modifier: Modifier = Modifier) {
    val palette = BilanTheme.palette
    Canvas(modifier) {
        val max = (values.maxOrNull() ?: 0).coerceAtLeast(1).toFloat()
        val gap = size.width / (values.size * 1.45f)
        val barWidth = (gap * 0.65f).coerceAtLeast(3f)
        values.forEachIndexed { index, value ->
            val height = (size.height * 0.90f * value / max).coerceAtLeast(if (value > 0) 6f else 2f)
            val brush = if (value > 0) {
                Brush.verticalGradient(listOf(palette.auraPink, palette.auraOrange))
            } else {
                Brush.verticalGradient(listOf(palette.surfaceRaised, palette.surfaceRaised))
            }
            drawRoundRect(
                brush = brush,
                topLeft = Offset(index * (size.width / values.size) + 1f, size.height - height),
                size = Size(barWidth, height),
                cornerRadius = CornerRadius(barWidth / 2f, barWidth / 2f)
            )
        }
        drawLine(
            color = palette.hairline,
            start = Offset(0f, size.height),
            end = Offset(size.width, size.height),
            strokeWidth = 1.5f
        )
    }
}

fun exportBilanMonthlyPdf(
    context: Context,
    titleMr: String,
    titleEn: String,
    month: LocalDate,
    sessions: List<BabySession>,
    english: Boolean
) {
    val pdf = PdfDocument()
    val width = 595
    val height = 842
    val obsidian = android.graphics.Color.rgb(16, 16, 18)
    val rose = android.graphics.Color.rgb(230, 68, 104)
    val orange = android.graphics.Color.rgb(230, 97, 33)
    val surfaceLight = android.graphics.Color.rgb(247, 244, 239)
    val ink = android.graphics.Color.rgb(24, 24, 28)
    val muted = android.graphics.Color.rgb(112, 110, 106)
    val monthLabel = month.format(monthFormatter)
    val sorted = sessions.sortedBy { it.startedAt }
    val total = sessions.sumOf { it.movementCount }
    val average = if (sessions.isEmpty()) 0.0 else sessions.map { it.movementCount }.average()
    val daily = (1..month.lengthOfMonth()).map { day ->
        sessions.filter { it.date == month.withDayOfMonth(day).toString() }.sumOf { it.movementCount }
    }
    val maxDaily = (daily.maxOrNull() ?: 0).coerceAtLeast(1)

    fun paint(color: Int, size: Float, bold: Boolean = false) = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        this.color = color
        textSize = size
        typeface = Typeface.create("sans-serif", if (bold) Typeface.BOLD else Typeface.NORMAL)
    }

    val titlePaint = paint(android.graphics.Color.WHITE, 21f, true)
    val bodyPaint = paint(ink, 9.5f)
    val smallPaint = paint(muted, 8.5f)
    val headPaint = paint(android.graphics.Color.WHITE, 9f, true)
    val numberPaint = paint(obsidian, 17f, true)
    val labelPaint = paint(muted, 8.5f, true)
    val footerPaint = paint(muted, 8f)
    val xs = floatArrayOf(36f, 160f, 250f, 355f, 465f)
    var pageNumber = 0
    var currentPage: PdfDocument.Page? = null
    var cv: android.graphics.Canvas? = null
    var y = 0f

    fun tableHeader(canvas: android.graphics.Canvas, top: Float): Float {
        canvas.drawRoundRect(android.graphics.RectF(36f, top, 559f, top + 28f), 7f, 7f, paint(obsidian, 9f, true))
        val labels = if (english) listOf("DATE & TIME", "PERIOD", "10 MOVES IN", "FIRST HOUR", "TOTAL")
        else listOf("दिनांक व वेळ", "कालावधी", "१० हालचाली", "पहिला तास", "एकूण")
        labels.forEachIndexed { i, label -> canvas.drawText(label, xs[i] + 7f, top + 18f, headPaint) }
        return top + 28f
    }

    fun startPage(first: Boolean) {
        pageNumber++
        currentPage = pdf.startPage(PdfDocument.PageInfo.Builder(width, height, pageNumber).create())
        cv = currentPage!!.canvas
        val canvas = cv!!
        canvas.drawColor(android.graphics.Color.WHITE)
        canvas.drawRoundRect(android.graphics.RectF(24f, 22f, 571f, 88f), 14f, 14f, paint(obsidian, 12f, true))
        canvas.drawRoundRect(android.graphics.RectF(24f, 22f, 31f, 88f), 4f, 4f, paint(rose, 10f))
        canvas.drawText(if (english) "BILAN · MOVEMENT REPORT" else "BILAN · हालचाल अहवाल", 45f, 52f, titlePaint)
        val headerSub = if (first) (if (english) "Monthly summary" else "मासिक सारांश") else (if (english) "Continued" else "पुढे")
        val rightSubPaint = paint(android.graphics.Color.rgb(235, 232, 226), 9f).apply { textAlign = Paint.Align.RIGHT }
        canvas.drawText((if (english) titleEn else titleMr) + " · " + monthLabel, 550f, 52f, rightSubPaint)
        canvas.drawText(headerSub, 550f, 72f, rightSubPaint)
        var tableTop = 120f
        if (first) {
            val metrics = listOf(
                Triple(if (english) "SESSIONS" else "सत्रे", sessions.size.toString(), rose),
                Triple(if (english) "MOVEMENTS" else "हालचाली", total.toString(), obsidian),
                Triple(if (english) "AVG / SESSION" else "सरासरी", "%.1f".format(average), orange)
            )
            metrics.forEachIndexed { i, metric ->
                val left = 36f + i * 177f
                canvas.drawRoundRect(android.graphics.RectF(left, 100f, left + 164f, 165f), 11f, 11f, paint(surfaceLight, 10f))
                canvas.drawRoundRect(android.graphics.RectF(left, 100f, left + 5f, 165f), 3f, 3f, paint(metric.third, 10f))
                canvas.drawText(metric.first, left + 15f, 121f, labelPaint)
                canvas.drawText(metric.second, left + 15f, 150f, numberPaint)
            }
            canvas.drawText(if (english) "DAILY MOVEMENT PATTERN" else "दैनिक हालचालींचा आलेख", 36f, 190f, paint(obsidian, 10f, true))
            canvas.drawRoundRect(android.graphics.RectF(36f, 202f, 559f, 356f), 8f, 8f, paint(surfaceLight, 9f))
            val slot = 505f / daily.size.coerceAtLeast(1)
            daily.forEachIndexed { i, value ->
                val barHeight = if (value == 0) 1.5f else (value.toFloat() / maxDaily * 118f).coerceAtLeast(3f)
                val left = 45f + i * slot + slot * 0.2f
                canvas.drawRoundRect(
                    android.graphics.RectF(left, 338f - barHeight, left + slot * 0.58f, 338f),
                    3f,
                    3f,
                    paint(if (value > 0) rose else android.graphics.Color.rgb(218, 214, 208), 8f)
                )
            }
            canvas.drawText("1", 45f, 348f, smallPaint)
            canvas.drawText(month.lengthOfMonth().toString(), 538f, 348f, smallPaint)
            tableTop = 390f
        } else {
            canvas.drawText(if (english) "Session records" else "सत्र नोंदी", 36f, 115f, paint(obsidian, 11f, true))
        }
        canvas.drawText(if (english) "SESSION DETAILS" else "सत्रांचा तपशील", 36f, tableTop - 12f, paint(obsidian, 10f, true))
        y = tableHeader(canvas, tableTop)
    }

    fun finishPage() {
        val canvas = cv ?: return
        canvas.drawLine(36f, 805f, 559f, 805f, paint(android.graphics.Color.rgb(225, 221, 215), 1f))
        canvas.drawText(
            if (english) "Bilan Pregnancy Tracker · Personal movement log · Not a medical assessment"
            else "Bilan गर्भावस्था ट्रॅकर · वैयक्तिक नोंद · वैद्यकीय मूल्यांकन नाही",
            36f,
            823f,
            footerPaint
        )
        canvas.drawText(pageNumber.toString(), 544f, 823f, paint(obsidian, 9f, true))
        pdf.finishPage(currentPage!!)
        currentPage = null
        cv = null
    }

    startPage(true)
    sorted.forEachIndexed { index, session ->
        if (y > 775f) {
            finishPage()
            startPage(false)
        }
        val canvas = cv!!
        if (index % 2 == 0) {
            canvas.drawRoundRect(android.graphics.RectF(36f, y, 559f, y + 25f), 4f, 4f, paint(surfaceLight, 8f))
        }
        val dateLabel = runCatching { LocalDate.parse(session.date).format(DateTimeFormatter.ofPattern("dd MMM")) }.getOrDefault(session.date)
        val dateTimeLabel = "$dateLabel ${formatSessionTime(session.startedAt)}"
        val tenLabel = session.timeToTenMs?.let { "%.1f min".format(it / 60000.0) } ?: "—"
        val values = listOf(
            dateTimeLabel,
            periodDisplayLabel(session.dayPeriod, english),
            tenLabel,
            session.firstHourCount.toString(),
            session.movementCount.toString()
        )
        values.forEachIndexed { col, value ->
            if (col == 4) {
                canvas.drawRoundRect(
                    android.graphics.RectF(xs[col] + 5f, y + 4f, xs[col] + 57f, y + 21f),
                    8f,
                    8f,
                    paint(android.graphics.Color.rgb(252, 232, 238), 8f)
                )
                canvas.drawText(value, xs[col] + 22f, y + 17f, paint(obsidian, 10f, true))
            } else {
                canvas.drawText(value.take(if (col == 0) 18 else 12), xs[col] + 7f, y + 16f, bodyPaint)
            }
        }
        y += 27f
    }
    finishPage()
    val file = File(context.cacheDir, "bilan-movement-${month.year}-${month.monthValue}.pdf")
    file.outputStream().use { pdf.writeTo(it) }
    pdf.close()
    val uri = FileProvider.getUriForFile(context, context.packageName + ".fileprovider", file)
    val share = Intent(Intent.ACTION_SEND).apply {
        type = "application/pdf"
        putExtra(Intent.EXTRA_STREAM, uri)
        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
    }
    context.startActivity(Intent.createChooser(share, if (english) "Share PDF" else "PDF शेअर करा"))
}
