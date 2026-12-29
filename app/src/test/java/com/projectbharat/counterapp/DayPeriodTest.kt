package com.projectbharat.counterapp

import com.projectbharat.counterapp.data.CounterRepository
import org.junit.Assert.assertEquals
import org.junit.Test

class DayPeriodTest {
    @Test
    fun mapsHoursToConsistentDayPeriods() {
        assertEquals("NIGHT", CounterRepository.dayPeriodForHour(0))
        assertEquals("NIGHT", CounterRepository.dayPeriodForHour(4))
        assertEquals("MORNING", CounterRepository.dayPeriodForHour(5))
        assertEquals("MORNING", CounterRepository.dayPeriodForHour(11))
        assertEquals("AFTERNOON", CounterRepository.dayPeriodForHour(12))
        assertEquals("AFTERNOON", CounterRepository.dayPeriodForHour(16))
        assertEquals("EVENING", CounterRepository.dayPeriodForHour(17))
        assertEquals("EVENING", CounterRepository.dayPeriodForHour(20))
        assertEquals("NIGHT", CounterRepository.dayPeriodForHour(21))
        assertEquals("NIGHT", CounterRepository.dayPeriodForHour(23))
    }
}
