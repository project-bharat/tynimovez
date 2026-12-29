package com.projectbharat.counterapp.ui.screens

import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import androidx.core.content.FileProvider
import com.projectbharat.counterapp.lifecycle.GrowthEntry
import com.projectbharat.counterapp.lifecycle.IndianVaccineSchedules
import java.io.File
import java.time.LocalDate
import java.time.format.DateTimeFormatter

private fun makePaint(color: Int, size: Float, bold: Boolean = false) = Paint(Paint.ANTI_ALIAS_FLAG).apply {
    this.color = color
    textSize = size
    typeface = Typeface.create("sans-serif", if (bold) Typeface.BOLD else Typeface.NORMAL)
}

private fun sharePdf(context: Context, pdf: PdfDocument, fileName: String, title: String) {
    val file = File(context.cacheDir, fileName)
    file.outputStream().use { pdf.writeTo(it) }
    pdf.close()
    val uri = FileProvider.getUriForFile(context, context.packageName + ".fileprovider", file)
    val intent = Intent(Intent.ACTION_SEND).apply {
        type = "application/pdf"
        putExtra(Intent.EXTRA_STREAM, uri)
        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
    }
    context.startActivity(Intent.createChooser(intent, title))
}

fun exportCycleSummaryPdf(
    context: Context,
    avgCycle: Int,
    periodDays: Int,
    history: List<Int>,
    recentSymptoms: Set<String>,
    english: Boolean
) {
    val pdf = PdfDocument()
    val page = pdf.startPage(PdfDocument.PageInfo.Builder(595, 842, 1).create())
    val c = page.canvas
    val obsidian = Color.rgb(16, 16, 18)
    val rose = Color.rgb(230, 68, 104)
    val cream = Color.rgb(247, 244, 239)
    val muted = Color.rgb(112, 110, 106)

    c.drawColor(Color.WHITE)
    c.drawRoundRect(RectF(24f, 24f, 571f, 92f), 14f, 14f, makePaint(obsidian, 12f, true))
    c.drawRoundRect(RectF(24f, 24f, 32f, 92f), 4f, 4f, makePaint(rose, 10f))
    c.drawText(if (english) "BILAN · CYCLE SUMMARY" else "BILAN · सायकल अहवाल", 46f, 56f, makePaint(Color.WHITE, 20f, true))
    c.drawText(LocalDate.now().format(DateTimeFormatter.ofPattern("dd MMM yyyy")), 46f, 76f, makePaint(Color.rgb(220, 218, 214), 10f))

    c.drawRoundRect(RectF(36f, 116f, 286f, 184f), 12f, 12f, makePaint(cream, 10f))
    c.drawText(if (english) "AVG CYCLE LENGTH" else "सरासरी चक्र", 52f, 138f, makePaint(muted, 9f, true))
    c.drawText("$avgCycle days", 52f, 168f, makePaint(obsidian, 20f, true))

    c.drawRoundRect(RectF(309f, 116f, 559f, 184f), 12f, 12f, makePaint(cream, 10f))
    c.drawText(if (english) "PERIOD DURATION" else "पाळीचे दिवस", 325f, 138f, makePaint(muted, 9f, true))
    c.drawText("$periodDays days", 325f, 168f, makePaint(obsidian, 20f, true))

    c.drawText(if (english) "RECENT CYCLE LENGTHS" else "मागील चक्रे", 36f, 224f, makePaint(obsidian, 11f, true))
    history.forEachIndexed { i, d ->
        c.drawText("Cycle ${i + 1}: $d days", 44f, 250f + i * 22f, makePaint(obsidian, 10.5f))
    }

    val symTop = 260f + history.size * 22f + 24f
    c.drawText(if (english) "RECENT SYMPTOMS" else "अलीकडील लक्षणे", 36f, symTop, makePaint(obsidian, 11f, true))
    c.drawText(recentSymptoms.joinToString(", ").ifBlank { "None logged" }, 44f, symTop + 24f, makePaint(muted, 10.5f))

    c.drawLine(36f, 804f, 559f, 804f, makePaint(Color.rgb(225, 221, 215), 1f))
    c.drawText("Bilan · Personal cycle diary · Not a medical diagnosis", 36f, 822f, makePaint(muted, 8.5f))
    pdf.finishPage(page)
    sharePdf(context, pdf, "bilan-cycle-report.pdf", if (english) "Share cycle PDF" else "PDF शेअर करा")
}

fun exportPediatricSummaryPdf(
    context: Context,
    babyName: String,
    dob: LocalDate,
    ageWeeks: Int,
    plan: String,
    doneCodes: Set<String>,
    growth: List<GrowthEntry>,
    english: Boolean
) {
    val pdf = PdfDocument()
    val page = pdf.startPage(PdfDocument.PageInfo.Builder(595, 842, 1).create())
    val c = page.canvas
    val obsidian = Color.rgb(16, 16, 18)
    val rose = Color.rgb(230, 68, 104)
    val green = Color.rgb(18, 128, 65)
    val cream = Color.rgb(247, 244, 239)
    val muted = Color.rgb(112, 110, 106)

    c.drawColor(Color.WHITE)
    c.drawRoundRect(RectF(24f, 24f, 571f, 92f), 14f, 14f, makePaint(obsidian, 12f, true))
    c.drawRoundRect(RectF(24f, 24f, 32f, 92f), 4f, 4f, makePaint(rose, 10f))
    val heading = babyName.ifBlank { if (english) "BABY" else "बाळ" }
    c.drawText("BILAN · $heading · $plan", 46f, 56f, makePaint(Color.WHITE, 19f, true))
    c.drawText("DOB: $dob  ·  Age: $ageWeeks weeks", 46f, 76f, makePaint(Color.rgb(220, 218, 214), 10f))

    val list = IndianVaccineSchedules.forPlan(plan)
    c.drawText(if (english) "IMMUNIZATION STATUS ($plan)" else "लसीकरण स्थिती ($plan)", 36f, 126f, makePaint(obsidian, 11f, true))
    var y = 148f
    list.forEachIndexed { idx, v ->
        if (idx % 2 == 0) c.drawRoundRect(RectF(36f, y - 14f, 559f, y + 10f), 4f, 4f, makePaint(cream, 8f))
        val done = v.code in doneCodes
        val due = IndianVaccineSchedules.dueDate(dob, v)
        c.drawText("${v.ageLabelEn} ($due)", 44f, y, makePaint(muted, 9.5f))
        c.drawText(v.nameEn.take(44), 178f, y, makePaint(obsidian, 9.5f))
        c.drawText(if (done) "DONE" else "DUE", 510f, y, makePaint(if (done) green else rose, 9f, true))
        y += 26f
    }

    y += 24f
    c.drawText(if (english) "GROWTH LOG" else "वाढ नोंदी", 36f, y, makePaint(obsidian, 11f, true))
    y += 22f
    growth.takeLast(8).forEach { g ->
        val w = String.format(java.util.Locale.US, "%.1f", g.weightKg)
        c.drawText("${g.date}   ·   $w kg" + (g.lengthCm?.let { "   ·   $it cm" } ?: ""), 44f, y, makePaint(obsidian, 10f))
        y += 20f
    }

    c.drawLine(36f, 804f, 559f, 804f, makePaint(Color.rgb(225, 221, 215), 1f))
    c.drawText("Bilan · Personal child-care log · Reference schedule only; verify with pediatrician", 36f, 822f, makePaint(muted, 8.5f))
    pdf.finishPage(page)
    sharePdf(context, pdf, "bilan-pediatric-report.pdf", if (english) "Share pediatric PDF" else "PDF शेअर करा")
}
