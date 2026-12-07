
package compose.project.sit_research_hub.domain.usecase

import compose.project.sit_research_hub.domain.model.*
import compose.project.sit_research_hub.domain.repository.SubmissionRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertTrue

class SubmitResponseUseCaseTest {

    private class FakeSubmissionRepository : SubmissionRepository {

        var participated = false
        var submitCalls = 0
        var submittedStudy: Study? = null
        var submittedAnswers: List<Answer>? = null

        var submitResult: AppResult<Unit> = AppResult.Success(Unit)

        override fun observeParticipations(): Flow<List<Participation>> =
            flowOf(emptyList())

        override suspend fun refreshParticipations(): AppResult<Unit> =
            AppResult.Success(Unit)

        override suspend fun hasParticipated(studyId: String): Boolean =
            participated

        override suspend fun submit(
            study: Study,
            answers: List<Answer>
        ): AppResult<Unit> {
            submitCalls++
            submittedStudy = study
            submittedAnswers = answers
            return submitResult
        }

        override suspend fun fetchResponses(
            studyId: String
        ): AppResult<List<StudyResponse>> =
            AppResult.Success(emptyList())
    }

    private val repository = FakeSubmissionRepository()
    private val validate = ValidateAnswersUseCase()
    private val check = CheckEligibilityUseCase()

    private val useCase = SubmitResponseUseCase(
        validate,
        check,
        repository
    )

    private val profile = StudentProfile(
        program = "BSIT",
        yearLevel = "2nd Year"
    )

    private fun createStudy(
        ownerId: String = "owner-001",
        status: StudyStatus = StudyStatus.PUBLISHED,
        eligibility: Eligibility = Eligibility(),
        oneResponsePerRespondent: Boolean = true
    ) = Study(
        id = "study-001",
        ownerId = ownerId,
        ownerName = "Test Researcher",
        title = "Sample Research Study",
        description = "Sample description",
        type = StudyType.QUANTITATIVE,
        eligibility = eligibility,
        status = status,
        oneResponsePerRespondent = oneResponsePerRespondent,
        questions = listOf(
            Question(
                id = "q1",
                text = "What is your favorite programming language?",
                type = QuestionType.SHORT_ANSWER
            )
        )
    )

    private val validAnswers = mapOf(
        "q1" to listOf("Kotlin")
    )

    @Test
    fun validResponseIsSubmittedSuccessfully() = runTest {
        val study = createStudy()

        val result = useCase(
            study,
            "student-001",
            profile,
            validAnswers
        )

        assertIs<AppResult.Success<Unit>>(result)
        assertEquals(1, repository.submitCalls)
        assertEquals(study, repository.submittedStudy)
    }

    @Test
    fun researcherCannotAnswerOwnStudy() = runTest {
        val study = createStudy(ownerId = "student-001")

        val result = useCase(
            study,
            "student-001",
            profile,
            validAnswers
        )

        val failure = assertIs<AppResult.Failure>(result)

        assertTrue(failure.error is OwnStudyException)
        assertEquals(0, repository.submitCalls)
    }

    @Test
    fun ineligibleStudentCannotSubmitResponse() = runTest {
        val study = createStudy(
            eligibility = Eligibility(
                programs = listOf("BSCS")
            )
        )

        val result = useCase(
            study,
            "student-001",
            profile,
            validAnswers
        )

        val failure = assertIs<AppResult.Failure>(result)

        assertTrue(failure.error is NotEligibleException)
        assertEquals(0, repository.submitCalls)
    }

    @Test
    fun studentCannotSubmitDuplicateResponse() = runTest {
        repository.participated = true

        val result = useCase(
            createStudy(),
            "student-001",
            profile,
            validAnswers
        )

        val failure = assertIs<AppResult.Failure>(result)

        assertTrue(failure.error is DuplicateSubmissionException)
        assertEquals(0, repository.submitCalls)
    }

    @Test
    fun unpublishedStudyDoesNotAcceptResponses() = runTest {
        val study = createStudy(
            status = StudyStatus.DRAFT
        )

        val result = useCase(
            study,
            "student-001",
            profile,
            validAnswers
        )

        val failure = assertIs<AppResult.Failure>(result)

        assertTrue(failure.error is ConflictException)
        assertEquals(
            "This study is not accepting responses.",
            failure.error.message
        )
        assertEquals(0, repository.submitCalls)
    }

    @Test
    fun invalidAnswersPreventSubmission() = runTest {
        val study = createStudy()

        val result = useCase(
            study,
            "student-001",
            profile,
            emptyMap()
        )

        val failure = assertIs<AppResult.Failure>(result)

        assertTrue(failure.error is ValidationException)
        assertEquals(
            "Please answer the highlighted questions.",
            failure.error.message
        )
        assertEquals(0, repository.submitCalls)
    }

    @Test
    fun submittedAnswersAreTrimmed() = runTest {
        val study = createStudy()

        val result = useCase(
            study,
            "student-001",
            profile,
            mapOf("q1" to listOf("  Kotlin  "))
        )

        assertIs<AppResult.Success<Unit>>(result)

        assertEquals(
            listOf(Answer("q1", listOf("Kotlin"))),
            repository.submittedAnswers
        )
    }

    @Test
    fun optionalBlankAnswersAreExcludedFromSubmission() = runTest {
        val study = createStudy().copy(
            questions = listOf(
                Question(
                    id = "q1",
                    text = "Favorite language",
                    type = QuestionType.SHORT_ANSWER,
                    isRequired = true
                ),
                Question(
                    id = "q2",
                    text = "Additional comments",
                    type = QuestionType.PARAGRAPH,
                    isRequired = false
                )
            )
        )

        val result = useCase(
            study,
            "student-001",
            profile,
            mapOf(
                "q1" to listOf("Kotlin"),
                "q2" to listOf("   ")
            )
        )

        assertIs<AppResult.Success<Unit>>(result)

        assertEquals(
            listOf(Answer("q1", listOf("Kotlin"))),
            repository.submittedAnswers
        )
    }

    @Test
    fun repositoryFailureIsReturned() = runTest {
        repository.submitResult = AppResult.Failure(
            NetworkException("Connection failed")
        )

        val result = useCase(
            createStudy(),
            "student-001",
            profile,
            validAnswers
        )

        val failure = assertIs<AppResult.Failure>(result)

        assertTrue(failure.error is NetworkException)
        assertEquals(1, repository.submitCalls)
    }

    @Test
    fun multipleResponsesAreAllowedWhenRestrictionIsDisabled() = runTest {
        repository.participated = true

        val study = createStudy(
            oneResponsePerRespondent = false
        )

        val result = useCase(
            study,
            "student-001",
            profile,
            validAnswers
        )

        assertIs<AppResult.Success<Unit>>(result)
        assertEquals(1, repository.submitCalls)
    }
}
