package compose.project.sit_research_hub.ui.screens

import kotlin.test.Test
import kotlin.test.assertEquals

class DateFormattingTest {
    @Test
    fun formatsDatesConsistentlyAcrossResearchCardsAndBookings() {
        assertEquals("Dec 7, 2026", formatDateOnly("2026-12-07"))
        assertEquals("Booked on Dec 7, 2026", formatBookedOnDate("2026-12-07"))
        assertEquals("Date unavailable", formatDateOnly(null))
    }
}
