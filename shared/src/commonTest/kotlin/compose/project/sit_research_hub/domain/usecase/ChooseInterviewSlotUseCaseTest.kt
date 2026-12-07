
package compose.project.sit_research_hub.domain.usecase

import compose.project.sit_research_hub.domain.model.*
import compose.project.sit_research_hub.domain.repository.InterviewRepository
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertTrue

class ChooseInterviewSlotUseCaseTest {

    private class FakeInterviewRepository : InterviewRepository {
        var bookedSlotId: String? = null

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
            return AppResult.Failure(
                ValidationException("Not used in this test")
            )
        }

        override suspend fun delete(slotId: String) =
            AppResult.Success(Unit)

        override suspend fun book(slotId: String): AppResult<Unit> {
            bookedSlotId = slotId
            return AppResult.Success(Unit)
        }
    }

    private val repository = FakeInterviewRepository()
    private val useCase = ChooseInterviewSlotUseCase(repository)
    private val eligibleProfile = StudentProfile(program = "BSIT", yearLevel = "2nd Year")

    private fun createStudy(
        ownerId: String = "researcher-001",
        eligibility: Eligibility = Eligibility()
    ) = Study(
        id = "study-001",
        ownerId = ownerId,
        ownerName = "Test Researcher",
        title = "Sample Interview Study",
        description = "Sample description",
        type = StudyType.QUALITATIVE,
        eligibility = eligibility
    )

    private fun createSlot(
        bookedBy: String? = null
    ) = InterviewSlot(
        id = "slot-001",
        studyId = "study-001",
        startsAt = "2026-12-01T10:00:00",
        location = "UB Campus",
        notes = "Bring your student ID",
        bookedBy = bookedBy,
        bookedByName = null
    )

    @Test
    fun researcherCannotBookOwnStudySlot() = runTest {
        val result = useCase(
            createStudy(ownerId = "student-001"),
            "student-001",
            eligibleProfile,
            createSlot(),
            emptyList()
        )

        val failure = assertIs<AppResult.Failure>(result)
        assertTrue(failure.error is OwnStudyException)
        assertEquals(null, repository.bookedSlotId)
    }

    @Test
    fun ineligibleStudentCannotBookSlot() = runTest {
        val result = useCase(
            createStudy(eligibility = Eligibility(programs = listOf("BSCS"))),
            "student-001",
            eligibleProfile,
            createSlot(),
            emptyList()
        )

        val failure = assertIs<AppResult.Failure>(result)
        assertTrue(failure.error is NotEligibleException)
        assertEquals(null, repository.bookedSlotId)
    }

    @Test
    fun occupiedSlotCannotBeBooked() = runTest {
        val result = useCase(
            createStudy(),
            "student-001",
            eligibleProfile,
            createSlot(bookedBy = "another-student"),
            emptyList()
        )

        val failure = assertIs<AppResult.Failure>(result)
        assertTrue(failure.error is ConflictException)
        assertEquals(null, repository.bookedSlotId)
    }

    @Test
    fun studentCannotBookMultipleSlots() = runTest {
        val existingBooking = createSlot(bookedBy = "student-001")

        val result = useCase(
            createStudy(),
            "student-001",
            eligibleProfile,
            createSlot(),
            listOf(existingBooking)
        )

        val failure = assertIs<AppResult.Failure>(result)
        assertTrue(failure.error is ConflictException)
        assertEquals(null, repository.bookedSlotId)
    }

    @Test
    fun availableSlotIsBookedSuccessfully() = runTest {
        val slot = createSlot()

        val result = useCase(
            createStudy(),
            "student-001",
            eligibleProfile,
            slot,
            emptyList()
        )

        assertIs<AppResult.Success<*>>(result)
        assertEquals("slot-001", repository.bookedSlotId)
    }

    @Test
    fun differentStudentsCanBookAvailableSlot() = runTest {
        val result = useCase(
            createStudy(),
            "student-002",
            eligibleProfile,
            createSlot(),
            emptyList()
        )

        assertIs<AppResult.Success<*>>(result)
        assertEquals("slot-001", repository.bookedSlotId)
    }
}
