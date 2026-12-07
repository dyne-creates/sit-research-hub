package compose.project.sit_research_hub.domain.model

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class ProgramsTest {
    @Test
    fun profileOptionsAndValidationShareTheCanonicalProgramRules() {
        assertEquals(listOf("BSIT", "BSCS", "BSCPE", "ACT-MM"), Programs.options)
        assertEquals(listOf("1st Year", "2nd Year", "3rd Year", "4th Year"), Programs.yearLevelOptions)
        assertEquals(listOf("1st Year", "2nd Year"), Programs.yearLevelOptionsFor("ACT-MM"))
        assertTrue(Programs.isValidProfile("BSIT", "4th Year"))
        assertTrue(Programs.isValidProfile("ACT-MM", "2nd Year"))
        assertFalse(Programs.isValidProfile("ACT-MM", "3rd Year"))
        assertFalse(Programs.isValidProfile("UNKNOWN", "1st Year"))
    }
}
