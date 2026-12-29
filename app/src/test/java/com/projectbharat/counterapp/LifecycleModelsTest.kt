package com.projectbharat.counterapp

import com.projectbharat.counterapp.lifecycle.CycleCalculator
import com.projectbharat.counterapp.lifecycle.CyclePhase
import com.projectbharat.counterapp.lifecycle.FeedEntry
import com.projectbharat.counterapp.lifecycle.GrowthEntry
import com.projectbharat.counterapp.lifecycle.IndianVaccineSchedules
import com.projectbharat.counterapp.lifecycle.LifecycleSerialization
import com.projectbharat.counterapp.lifecycle.WakeWindowGuide
import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.LocalDate

class LifecycleModelsTest {
    @Test
    fun calculatesCyclePhasesAndCountdownAccurately() {
        val lmp = LocalDate.of(2026, 12, 1)
        val summaryPeriod = CycleCalculator.summarize(lmp, 28, 5, LocalDate.of(2026, 12, 3))
        assertEquals(3, summaryPeriod.currentDay)
        assertEquals(CyclePhase.PERIOD, summaryPeriod.phase)

        val summaryOv = CycleCalculator.summarize(lmp, 28, 5, LocalDate.of(2026, 12, 14))
        assertEquals(14, summaryOv.currentDay)
        assertEquals(CyclePhase.OVULATION, summaryOv.phase)

        val summaryLuteal = CycleCalculator.summarize(lmp, 28, 5, LocalDate.of(2026, 12, 22))
        assertEquals(22, summaryLuteal.currentDay)
        assertEquals(CyclePhase.LUTEAL, summaryLuteal.phase)
    }

    @Test
    fun calculatesAverageAndVariation() {
        assertEquals(28, CycleCalculator.averageCycleLength(listOf(27, 28, 29, 28)))
        assertEquals(2, CycleCalculator.variationDays(listOf(27, 28, 29, 28)))
    }

    @Test
    fun computesVaccineDueDatesFromDob() {
        val dob = LocalDate.of(2026, 10, 1)
        val sixWeek = IndianVaccineSchedules.uip.first { it.code == "UIP_6W" }
        assertEquals(LocalDate.of(2026, 11, 12), IndianVaccineSchedules.dueDate(dob, sixWeek))
        assertEquals(7, IndianVaccineSchedules.uip.size)
        assertEquals(10, IndianVaccineSchedules.iap.size)
    }

    @Test
    fun returnsAgeAppropriateWakeWindows() {
        assertEquals(35 to 60, WakeWindowGuide.recommendedWindowMinutes(3))
        assertEquals(60 to 105, WakeWindowGuide.recommendedWindowMinutes(10))
        assertEquals(120 to 180, WakeWindowGuide.recommendedWindowMinutes(32))
    }

    @Test
    fun roundTripsFeedAndGrowthSerialization() {
        val feeds = listOf(
            FeedEntry(123456L, "Left · 12m", "Breastfeed"),
            FeedEntry(234567L, "Bottle | 90ml", "Note\\test")
        )
        assertEquals(feeds, LifecycleSerialization.decodeFeeds(LifecycleSerialization.encodeFeeds(feeds)))

        val growth = listOf(GrowthEntry("2026-12-01", 4.2, 54.0), GrowthEntry("2026-12-29", 4.9, null))
        assertEquals(growth, LifecycleSerialization.decodeGrowth(LifecycleSerialization.encodeGrowth(growth)))
    }
}
