
package compose.project.sit_research_hub.domain.usecase

import compose.project.sit_research_hub.domain.model.*
import compose.project.sit_research_hub.domain.repository.InterviewRepository
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertTrue

class CreateInterviewSlotUseCaseTest {

    private class FakeInterviewRepository : InterviewRepository {

        var createdStudyId: String? = null
        var createdStartsAt: String? = null
        var createdLocation: String? = null
        var createdNotes: String? = null
        var createResult: AppResult<InterviewSlot>? = null

        override suspend fun slots(studyId: String) =
            AppResult.Success(emptyList<InterviewSlot>())

        override suspend fun bookedSlots(userId: String) =
            AppResult.Success(emptyList<InterviewSlot>())

        override suspend fun create(
            studyId: String,
            startsAt: String,
            location: String,
            notes: String
        ): AppResult<InterviewSlot> {
            createdStudyId = studyId
            createdStartsAt = startsAt
            createdLocation = location
            createdNotes = notes

            return createResult ?: AppResult.Success(
                InterviewSlot(
                    id = "slot-001",
                    studyId = studyId,
                    startsAt = startsAt,
                    location = location,
                    notes = notes,
                    bookedBy = null,
                    bookedByName = null
                )
            )
        }

        override suspend fun delete(slotId: String) =
            AppResult.Success(Unit)

        override suspend fun book(slotId: String) =
            AppResult.Success(Unit)
    }

    private val repository = FakeInterviewRepository()
    private val useCase = CreateInterviewSlotUseCase(repository)

    private fun createStudy(
        type: StudyType = StudyType.QUALITATIVE
    ) = Study(
        id = "study-001",
        ownerId = "researcher-001",
        ownerName = "Test Researcher",
        title = "Sample Interview Study",
        description = "Sample description",
        type = type
    )

    @Test
    fun quantitativeStudyCannotCreateInterviewSlot() = runTest {
        val result = useCase(
            createStudy(StudyType.QUANTITATIVE),
            "2026-12-01",
            "10:00",
            "UB Campus",
            "Sample notes"
        )

        val failure = assertIs<AppResult.Failure>(result)
        assertTrue(failure.error is ValidationException)
        assertEquals(null, repository.createdStudyId)
    }

    @Test
    fun invalidDateReturnsFailure() = runTest {
        val result = useCase(
            createStudy(),
            "invalid-date",
            "10:00",
            "UB Campus",
            ""
        )

        val failure = assertIs<AppResult.Failure>(result)
        assertTrue(failure.error is ValidationException)
        assertEquals(null, repository.createdStudyId)
    }

    @Test
    fun invalidTimeReturnsFailure() = runTest {
        val result = useCase(
            createStudy(),
            "12-01-2026",
            "25:00",
            "UB Campus",
            ""
        )

        val failure = assertIs<AppResult.Failure>(result)
        assertTrue(failure.error is ValidationException)
        assertEquals(null, repository.createdStudyId)
    }

    @Test
    fun blankLocationReturnsFailure() = runTest {
        val result = useCase(
            createStudy(),
            "12-01-2026",
            "10:00 AM",
            "   ",
            ""
        )

        val failure = assertIs<AppResult.Failure>(result)
        assertTrue(failure.error is ValidationException)
        assertEquals(null, repository.createdStudyId)
    }

    @Test
    fun validInterviewSlotIsCreatedSuccessfully() = runTest {
        val result = useCase(
            createStudy(),
            "12-01-2026",
            "10:30 AM",
            "UB Campus",
            "Bring your student ID"
        )

        assertIs<AppResult.Success<*>>(result)
        assertEquals("study-001", repository.createdStudyId)
        assertEquals("2026-12-01T10:30", repository.createdStartsAt)
        assertEquals("UB Campus", repository.createdLocation)
        assertEquals("Bring your student ID", repository.createdNotes)
    }

    @Test
    fun locationAndNotesAreTrimmed() = runTest {
        useCase(
            createStudy(),
            "12-01-2026",
            "10:30 AM",
            "  UB Campus  ",
            "  Bring your student ID  "
        )

        assertEquals("UB Campus", repository.createdLocation)
        assertEquals("Bring your student ID", repository.createdNotes)
    }

    @Test
    fun repositoryFailureIsReturned() = runTest {
        val expectedError = ValidationException("Unable to create interview slot.")

        repository.createResult = AppResult.Failure(expectedError)

        val result = useCase(
            createStudy(),
            "12-01-2026",
            "10:30 AM",
            "UB Campus",
            ""
        )

        val failure = assertIs<AppResult.Failure>(result)
        assertEquals(expectedError, failure.error)
    }
}
