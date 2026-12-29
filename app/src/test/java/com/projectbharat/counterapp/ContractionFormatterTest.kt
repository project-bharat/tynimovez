package com.projectbharat.counterapp

import com.projectbharat.counterapp.ui.screens.ContractionFormatter
import com.projectbharat.counterapp.ui.screens.ContractionRecord
import org.junit.Assert.assertEquals
import org.junit.Test

class ContractionFormatterTest {
    @Test
    fun formatsDurationAndIntervalsCleanly() {
        assertEquals("00:00", ContractionFormatter.formatDuration(0))
        assertEquals("01:05", ContractionFormatter.formatDuration(65))
        assertEquals("—", ContractionFormatter.formatIntervalMinutes(100_000L, null))
        assertEquals("5m 10s", ContractionFormatter.formatIntervalMinutes(310_000L, 0L))
    }

    @Test
    fun roundTripsSerializedContractions() {
        val original = listOf(
            ContractionRecord(startedAtMs = 600_000L, endedAtMs = 650_000L),
            ContractionRecord(startedAtMs = 300_000L, endedAtMs = 345_000L)
        )
        val parsed = ContractionFormatter.parse(ContractionFormatter.serialize(original))
        assertEquals(original, parsed)
    }
}
