package compose.project.sit_research_hub.domain.usecase

import compose.project.sit_research_hub.domain.model.Question
import compose.project.sit_research_hub.domain.model.SortOrder
import compose.project.sit_research_hub.domain.model.StudentProfile
import compose.project.sit_research_hub.domain.model.Study
import compose.project.sit_research_hub.domain.model.StudyType
import kotlin.test.Test
import kotlin.test.assertEquals

class FilterStudiesUseCaseTest {

    private val filterStudies = FilterStudiesUseCase()

    private val studies = listOf(
        study(id = "new", title = "Zebra Study", createdAt = 20),
        study(id = "old", title = "Alpha Study", createdAt = 10),
        study(
            id = "restricted",
            title = "Programming Survey",
            createdAt = 15,
            type = StudyType.QUANTITATIVE,
            allowedPrograms = setOf("BS Information Technology"),
            allowedYearLevels = setOf("2nd Year", "3rd Year")
        )
    )

    // TEST 1: Sorting
    @Test
    fun sortOrderChangesStudyOrdering() {
        assertEquals(
            expected = listOf("new", "restricted", "old"),
            actual = filterStudies(
                studies, "", null, false,
                SortOrder.NEWEST_FIRST, null
            ).map { it.id }
        )

        assertEquals(
            expected = listOf("old", "restricted", "new"),
            actual = filterStudies(
                studies, "", null, false,
                SortOrder.TITLE_A_TO_Z, null
            ).map { it.id }
        )
    }

    // TEST 2: Combined search and type filtering
    @Test
    fun searchAndTypeFiltersCanBeCombined() {
        val result = filterStudies(
            studies = studies,
            query = "programming",
            type = StudyType.QUANTITATIVE,
            eligibleOnly = false,
            sortOrder = SortOrder.NEWEST_FIRST,
            profile = null
        )

        assertEquals(
            expected = listOf("restricted"),
            actual = result.map { it.id }
        )
    }

    // TEST 3: Program and year-level eligibility
    @Test
    fun eligibilityMatchesProgramAliasesAndYearLevel() {
        val eligible = filterStudies(
            studies = studies,
            query = "",
            type = null,
            eligibleOnly = true,
            sortOrder = SortOrder.NEWEST_FIRST,
            profile = StudentProfile(
                program = "BSIT",
                yearLevel = "2nd Year"
            )
        )

        val ineligible = filterStudies(
            studies = studies,
            query = "",
            type = null,
            eligibleOnly = true,
            sortOrder = SortOrder.NEWEST_FIRST,
            profile = StudentProfile(
                program = "BSCS",
                yearLevel = "2nd Year"
            )
        )

        assertEquals(
            expected = listOf("new", "restricted", "old"),
            actual = eligible.map { it.id }
        )

        assertEquals(
            expected = listOf("new", "old"),
            actual = ineligible.map { it.id }
        )
    }

    // TEST 4: Case-insensitive search and extra spaces
    @Test
    fun searchIgnoresLetterCaseAndExtraSpaces() {
        val result = filterStudies(
            studies = studies,
            query = "  pRoGrAmMiNg  ",
            type = null,
            eligibleOnly = false,
            sortOrder = SortOrder.NEWEST_FIRST,
            profile = null
        )

        assertEquals(
            expected = listOf("restricted"),
            actual = result.map { it.id }
        )
    }

    // TEST 5: Search by description
    @Test
    fun searchFindsTextInStudyDescription() {
        val result = filterStudies(
            studies = studies,
            query = "Alpha Study description",
            type = null,
            eligibleOnly = false,
            sortOrder = SortOrder.NEWEST_FIRST,
            profile = null
        )

        assertEquals(
            expected = listOf("old"),
            actual = result.map { it.id }
        )
    }

    // TEST 6: Search by researcher name
    @Test
    fun searchFindsResearcherName() {
        val result = filterStudies(
            studies = studies,
            query = "Research Team",
            type = null,
            eligibleOnly = false,
            sortOrder = SortOrder.NEWEST_FIRST,
            profile = null
        )

        assertEquals(
            expected = listOf("new", "restricted", "old"),
            actual = result.map { it.id }
        )
    }

    // TEST 7: Qualitative study filtering
    @Test
    fun qualitativeFilterReturnsOnlyQualitativeStudies() {
        val result = filterStudies(
            studies = studies,
            query = "",
            type = StudyType.QUALITATIVE,
            eligibleOnly = false,
            sortOrder = SortOrder.NEWEST_FIRST,
            profile = null
        )

        assertEquals(
            expected = listOf("new", "old"),
            actual = result.map { it.id }
        )
    }

    // TEST 8: Eligibility filtering without a profile
    @Test
    fun eligibleOnlyReturnsNoStudiesWhenProfileIsMissing() {
        val result = filterStudies(
            studies = studies,
            query = "",
            type = null,
            eligibleOnly = true,
            sortOrder = SortOrder.NEWEST_FIRST,
            profile = null
        )

        assertEquals(
            expected = emptyList(),
            actual = result
        )
    }

    // TEST 9: Wrong year-level eligibility
    @Test
    fun eligibleOnlyExcludesStudiesForAnotherYearLevel() {
        val result = filterStudies(
            studies = studies,
            query = "",
            type = null,
            eligibleOnly = true,
            sortOrder = SortOrder.NEWEST_FIRST,
            profile = StudentProfile(
                program = "BSIT",
                yearLevel = "1st Year"
            )
        )

        assertEquals(
            expected = listOf("new", "old"),
            actual = result.map { it.id }
        )
    }

    // TEST 10: Search with no matching results
    @Test
    fun searchReturnsEmptyWhenNoStudyMatches() {
        val result = filterStudies(
            studies = studies,
            query = "medical research",
            type = null,
            eligibleOnly = false,
            sortOrder = SortOrder.NEWEST_FIRST,
            profile = null
        )

        assertEquals(
            expected = emptyList(),
            actual = result
        )
    }

    // TEST 11: Empty search
    @Test
    fun emptySearchReturnsAllStudies() {
        val result = filterStudies(
            studies = studies,
            query = "",
            type = null,
            eligibleOnly = false,
            sortOrder = SortOrder.NEWEST_FIRST,
            profile = null
        )

        assertEquals(
            expected = listOf("new", "restricted", "old"),
            actual = result.map { it.id }
        )
    }

    // Sample study generator
    private fun study(
        id: String,
        title: String,
        createdAt: Long,
        type: StudyType = StudyType.QUALITATIVE,
        allowedPrograms: Set<String> = emptySet(),
        allowedYearLevels: Set<String> = emptySet()
    ) = Study(
        id = id,
        title = title,
        type = type,
        description = "$title description",
        researcherName = "Research Team",
        requirements = emptyList(),
        questions = emptyList<Question>(),
        createdAt = createdAt,
        allowedPrograms = allowedPrograms,
        allowedYearLevels = allowedYearLevels
    )
}
