package com.projectbharat.counterapp.lifecycle

import android.content.Context
import java.time.LocalDate
import java.time.temporal.ChronoUnit

enum class LifeStage(val storageValue: String) {
    CYCLE("cycle"),
    PREGNANCY("pregnancy"),
    BABY_CARE("baby");

    companion object {
        fun fromStorage(value: String?): LifeStage =
            entries.firstOrNull { it.storageValue == value } ?: PREGNANCY
    }
}

enum class CyclePhase { PERIOD, FOLLICULAR, FERTILE, OVULATION, LUTEAL }

data class CycleSummary(
    val currentDay: Int,
    val cycleLength: Int,
    val periodLength: Int,
    val phase: CyclePhase,
    val daysUntilNextPeriod: Int,
    val nextPeriodDate: LocalDate,
    val ovulationDay: Int
)

object CycleCalculator {
    fun phaseForDay(day: Int, cycleLength: Int, periodLength: Int): CyclePhase {
        val safeCycle = cycleLength.coerceIn(21, 45)
        val safePeriod = periodLength.coerceIn(2, 10)
        val ovulationDay = (safeCycle - 14).coerceIn(safePeriod + 2, safeCycle - 4)
        return when {
            day <= safePeriod -> CyclePhase.PERIOD
            day == ovulationDay -> CyclePhase.OVULATION
            day in (ovulationDay - 4)..(ovulationDay + 1) -> CyclePhase.FERTILE
            day < ovulationDay - 4 -> CyclePhase.FOLLICULAR
            else -> CyclePhase.LUTEAL
        }
    }

    fun summarize(
        lastPeriodStart: LocalDate,
        cycleLength: Int,
        periodLength: Int,
        today: LocalDate
    ): CycleSummary {
        val safeCycle = cycleLength.coerceIn(21, 45)
        val safePeriod = periodLength.coerceIn(2, 10)
        val elapsed = ChronoUnit.DAYS.between(lastPeriodStart, today).coerceAtLeast(0L)
        val currentDay = ((elapsed % safeCycle) + 1L).toInt()
        val daysLeft = (safeCycle - currentDay + 1).coerceAtLeast(1)
        val ovulationDay = (safeCycle - 14).coerceIn(safePeriod + 2, safeCycle - 4)
        return CycleSummary(
            currentDay = currentDay,
            cycleLength = safeCycle,
            periodLength = safePeriod,
            phase = phaseForDay(currentDay, safeCycle, safePeriod),
            daysUntilNextPeriod = daysLeft,
            nextPeriodDate = today.plusDays(daysLeft.toLong()),
            ovulationDay = ovulationDay
        )
    }

    fun averageCycleLength(history: List<Int>, fallback: Int = 28): Int {
        val valid = history.filter { it in 21..45 }
        return if (valid.isEmpty()) fallback else kotlin.math.round(valid.average()).toInt()
    }

    fun variationDays(history: List<Int>): Int {
        val valid = history.filter { it in 21..45 }
        if (valid.size < 2) return 0
        return (valid.maxOrNull() ?: 0) - (valid.minOrNull() ?: 0)
    }
}

data class FeedEntry(
    val timestampMs: Long,
    val label: String,
    val detail: String
)

data class GrowthEntry(
    val date: String,
    val weightKg: Double,
    val lengthCm: Double? = null
)

data class VaccineItem(
    val code: String,
    val ageLabelEn: String,
    val ageLabelMr: String,
    val offsetDays: Long,
    val nameEn: String,
    val nameMr: String
)

object IndianVaccineSchedules {
    val uip: List<VaccineItem> = listOf(
        VaccineItem("UIP_BIRTH", "At birth", "जन्माच्या वेळी", 0, "BCG · OPV-0 · Hep B (Birth)", "BCG · OPV-0 · हिपॅटायटीस B"),
        VaccineItem("UIP_6W", "6 weeks", "६ आठवडे", 42, "OPV-1 · Pentavalent-1 · RVV-1 · fIPV-1 · PCV-1", "OPV-1 · पेंटा-1 · रोटा-1 · fIPV-1 · PCV-1"),
        VaccineItem("UIP_10W", "10 weeks", "१० आठवडे", 70, "OPV-2 · Pentavalent-2 · RVV-2", "OPV-2 · पेंटा-2 · रोटा-2"),
        VaccineItem("UIP_14W", "14 weeks", "१४ आठवडे", 98, "OPV-3 · Pentavalent-3 · RVV-3 · fIPV-2 · PCV-2", "OPV-3 · पेंटा-3 · रोटा-3 · fIPV-2 · PCV-2"),
        VaccineItem("UIP_9M", "9 months", "९ महिने", 270, "MR-1 · PCV Booster · JE-1 · Vit A", "MR-1 · PCV बूस्टर · JE-1 · व्हिटॅमिन A"),
        VaccineItem("UIP_16M", "16–24 mos", "१६–२४ महिने", 480, "MR-2 · DPT Booster-1 · OPV Booster", "MR-2 · DPT बूस्टर-1 · OPV बूस्टर"),
        VaccineItem("UIP_5Y", "5–6 years", "५–६ वर्षे", 1825, "DPT Booster-2", "DPT बूस्टर-2")
    )

    val iap: List<VaccineItem> = listOf(
        VaccineItem("IAP_BIRTH", "At birth", "जन्माच्या वेळी", 0, "BCG · OPV-0 · Hep B-1 (Birth)", "BCG · OPV-0 · हिपॅटायटीस B-1"),
        VaccineItem("IAP_6W", "6 weeks", "६ आठवडे", 42, "6-in-1 / DTwP · IPV · Hib · PCV-1 · Rota-1", "६-इन-१ · IPV · PCV-1 · रोटा-1"),
        VaccineItem("IAP_10W", "10 weeks", "१० आठवडे", 70, "6-in-1 / DTwP-2 · IPV-2 · Hib-2 · PCV-2 · Rota-2", "दुसरा डोस: ६-इन-१ · PCV-2 · रोटा-2"),
        VaccineItem("IAP_14W", "14 weeks", "१४ आठवडे", 98, "6-in-1 / DTwP-3 · IPV-3 · Hib-3 · PCV-3 · Rota-3", "तिसरा डोस: ६-इन-१ · PCV-3 · रोटा-3"),
        VaccineItem("IAP_6M", "6 months", "६ महिने", 180, "Influenza-1 (Flu) · Typhoid (TCV)", "फ्लू लस-१ · टायफॉइड (TCV)"),
        VaccineItem("IAP_9M", "9 months", "९ महिने", 270, "MMR-1 · Meningococcal (optional)", "MMR-1 · मेनिंगोकोकल (पर्यायी)"),
        VaccineItem("IAP_12M", "12 months", "१२ महिने", 365, "Hepatitis A-1", "हिपॅटायटीस A-1"),
        VaccineItem("IAP_15M", "15 months", "१५ महिने", 455, "MMR-2 · Varicella-1 · PCV Booster", "MMR-2 · कांजिण्या-1 · PCV बूस्टर"),
        VaccineItem("IAP_18M", "16–18 mos", "१६–१८ महिने", 540, "DTaP/DTwP · IPV · Hib Boosters", "DPT · IPV · Hib बूस्टर"),
        VaccineItem("IAP_4Y", "4–6 years", "४–६ वर्षे", 1460, "DTaP/DTwP · IPV · MMR-3 · Varicella-2", "DPT · IPV · MMR-3 · कांजिण्या-2")
    )

    fun dueDate(dob: LocalDate, item: VaccineItem): LocalDate = dob.plusDays(item.offsetDays)

    fun forPlan(plan: String): List<VaccineItem> = if (plan == "UIP") uip else iap
}

object WakeWindowGuide {
    fun recommendedWindowMinutes(ageWeeks: Int): Pair<Int, Int> = when {
        ageWeeks <= 4 -> 35 to 60
        ageWeeks <= 8 -> 45 to 75
        ageWeeks <= 16 -> 60 to 105
        ageWeeks <= 26 -> 90 to 150
        ageWeeks <= 40 -> 120 to 180
        else -> 150 to 240
    }
}

object LifecycleSerialization {
    private fun escape(value: String): String =
        value.replace("\\", "\\\\").replace("|", "\\|").replace("\n", "\\n")

    private fun splitEscaped(line: String): List<String> {
        val parts = mutableListOf<String>()
        val current = StringBuilder()
        var i = 0
        while (i < line.length) {
            val ch = line[i]
            if (ch == '\\' && i + 1 < line.length) {
                when (val next = line[i + 1]) {
                    'n' -> current.append('\n')
                    '|', '\\' -> current.append(next)
                    else -> current.append(next)
                }
                i += 2
            } else if (ch == '|') {
                parts.add(current.toString())
                current.clear()
                i += 1
            } else {
                current.append(ch)
                i += 1
            }
        }
        parts.add(current.toString())
        return parts
    }

    fun encodeFeeds(items: List<FeedEntry>): String =
        items.take(30).joinToString("\n") {
            "${it.timestampMs}|${escape(it.label)}|${escape(it.detail)}"
        }

    fun decodeFeeds(raw: String?): List<FeedEntry> {
        if (raw.isNullOrBlank()) return emptyList()
        return raw.lineSequence().mapNotNull { line ->
            if (line.isBlank()) return@mapNotNull null
            val parts = splitEscaped(line)
            if (parts.size < 2) return@mapNotNull null
            val ts = parts[0].toLongOrNull() ?: return@mapNotNull null
            FeedEntry(ts, parts[1], parts.getOrElse(2) { "" })
        }.toList()
    }

    fun encodeGrowth(items: List<GrowthEntry>): String =
        items.takeLast(24).joinToString("\n") {
            "${escape(it.date)}|${it.weightKg}|${it.lengthCm?.toString().orEmpty()}"
        }

    fun decodeGrowth(raw: String?): List<GrowthEntry> {
        if (raw.isNullOrBlank()) return emptyList()
        return raw.lineSequence().mapNotNull { line ->
            if (line.isBlank()) return@mapNotNull null
            val parts = splitEscaped(line)
            if (parts.size < 2) return@mapNotNull null
            val weight = parts[1].toDoubleOrNull() ?: return@mapNotNull null
            val length = parts.getOrNull(2)?.takeIf { it.isNotBlank() }?.toDoubleOrNull()
            GrowthEntry(date = parts[0], weightKg = weight, lengthCm = length)
        }.toList()
    }

    fun encodeIntList(items: List<Int>): String = items.joinToString(",")

    fun decodeIntList(raw: String?, fallback: List<Int>): List<Int> {
        if (raw.isNullOrBlank()) return fallback
        return raw.split(",").mapNotNull { it.trim().toIntOrNull() }.ifEmpty { fallback }
    }
}

class LifecyclePrefs(context: Context) {
    val prefs = context.getSharedPreferences("bilan_lifecycle", Context.MODE_PRIVATE)

    fun stage(): LifeStage = LifeStage.fromStorage(prefs.getString("life_stage", LifeStage.PREGNANCY.storageValue))
    fun setStage(stage: LifeStage) { prefs.edit().putString("life_stage", stage.storageValue).apply() }

    fun lastPeriodStart(): LocalDate =
        prefs.getString("cycle_last_period", null)?.let { runCatching { LocalDate.parse(it) }.getOrNull() }
            ?: LocalDate.now().minusDays(10)
    fun setLastPeriodStart(date: LocalDate) { prefs.edit().putString("cycle_last_period", date.toString()).apply() }

    fun cycleLength(): Int = prefs.getInt("cycle_length", 28).coerceIn(21, 45)
    fun setCycleLength(days: Int) { prefs.edit().putInt("cycle_length", days.coerceIn(21, 45)).apply() }

    fun periodLength(): Int = prefs.getInt("period_length", 5).coerceIn(2, 10)
    fun setPeriodLength(days: Int) { prefs.edit().putInt("period_length", days.coerceIn(2, 10)).apply() }

    fun ttcMode(): Boolean = prefs.getBoolean("cycle_ttc_mode", true)
    fun setTtcMode(enabled: Boolean) { prefs.edit().putBoolean("cycle_ttc_mode", enabled).apply() }

    fun cycleHistory(): List<Int> =
        LifecycleSerialization.decodeIntList(prefs.getString("cycle_history", null), listOf(28, 29, 27, 28, 28, 29))
    fun addCycleLength(days: Int) {
        val next = (cycleHistory() + days.coerceIn(21, 45)).takeLast(8)
        prefs.edit().putString("cycle_history", LifecycleSerialization.encodeIntList(next)).apply()
    }

    fun babyDob(): LocalDate =
        prefs.getString("baby_dob", null)?.let { runCatching { LocalDate.parse(it) }.getOrNull() }
            ?: LocalDate.now().minusWeeks(6)
    fun setBabyDob(date: LocalDate) { prefs.edit().putString("baby_dob", date.toString()).apply() }

    fun babyName(): String = prefs.getString("baby_name", "").orEmpty()
    fun setBabyName(name: String) { prefs.edit().putString("baby_name", name.trim().take(32)).apply() }

    fun vaccinePlan(): String = prefs.getString("vaccine_plan", "IAP") ?: "IAP"
    fun setVaccinePlan(plan: String) { prefs.edit().putString("vaccine_plan", plan).apply() }

    fun vaccinesDone(): Set<String> = prefs.getStringSet("vaccines_done", emptySet()).orEmpty().toSet()
    fun setVaccinesDone(items: Set<String>) { prefs.edit().putStringSet("vaccines_done", HashSet(items)).apply() }

    fun milestonesDone(): Set<String> = prefs.getStringSet("milestones_done", emptySet()).orEmpty().toSet()
    fun setMilestonesDone(items: Set<String>) { prefs.edit().putStringSet("milestones_done", HashSet(items)).apply() }

    fun feedEntries(): List<FeedEntry> = LifecycleSerialization.decodeFeeds(prefs.getString("feed_entries", null))
    fun setFeedEntries(items: List<FeedEntry>) {
        prefs.edit().putString("feed_entries", LifecycleSerialization.encodeFeeds(items)).apply()
    }

    fun growthEntries(): List<GrowthEntry> = LifecycleSerialization.decodeGrowth(prefs.getString("growth_entries", null))
    fun setGrowthEntries(items: List<GrowthEntry>) {
        prefs.edit().putString("growth_entries", LifecycleSerialization.encodeGrowth(items)).apply()
    }

    fun diaperCount(kind: String, dateKey: String): Int = prefs.getInt("diaper_${kind}_$dateKey", 0)
    fun incrementDiaper(kind: String, dateKey: String): Int {
        val next = diaperCount(kind, dateKey) + 1
        prefs.edit().putInt("diaper_${kind}_$dateKey", next).apply()
        return next
    }
}
