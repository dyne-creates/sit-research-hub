package compose.project.sit_research_hub.domain.usecase

import compose.project.sit_research_hub.domain.model.*
import kotlin.test.Test
import kotlin.test.assertEquals

class CheckEligibilityUseCaseTest {

    private val checkEligibility = CheckEligibilityUseCase()

    private val profile = StudentProfile(
        program = "BSIT",
        yearLevel = "2nd Year"
    )

    private val study = Study(
        id = "study-001",
        ownerId = "researcher-001",
        ownerName = "Researcher",
        title = "Programming Survey",
        description = "A study about programming",
        type = StudyType.QUANTITATIVE,
        eligibility = Eligibility(
            programs = listOf("BSIT"),
            yearLevels = listOf(2)
        )
    )

    // TEST 1: Correct program and year level
    @Test
    fun studentWithCorrectProgramAndYearIsEligible() {
        val result = checkEligibility(study, profile)

        assertEquals(EligibilityResult.Eligible, result)
    }

    // TEST 2: Incorrect program
    @Test
    fun studentWithWrongProgramIsNotEligible() {
        val result = checkEligibility(
            study,
            StudentProfile("BSCS", "2nd Year")
        )

        assertEquals(
            EligibilityResult.NotEligible("Open only to: BSIT."),
            result
        )
    }

    // TEST 3: Incorrect year level
    @Test
    fun studentWithWrongYearLevelIsNotEligible() {
        val result = checkEligibility(
            study,
            StudentProfile("BSIT", "1st Year")
        )

        assertEquals(
            EligibilityResult.NotEligible(
                "Open only to year level 2."
            ),
            result
        )
    }

    // TEST 4: No program restrictions
    @Test
    fun studyWithoutProgramRestrictionsAllowsAnyProgram() {
        val unrestrictedStudy = study.copy(
            eligibility = Eligibility(yearLevels = listOf(2))
        )

        val result = checkEligibility(unrestrictedStudy, profile)

        assertEquals(EligibilityResult.Eligible, result)
    }

    // TEST 5: No year-level restrictions
    @Test
    fun studyWithoutYearRestrictionsAllowsAnyYearLevel() {
        val unrestrictedStudy = study.copy(
            eligibility = Eligibility(programs = listOf("BSIT"))
        )

        val result = checkEligibility(unrestrictedStudy, profile)

        assertEquals(EligibilityResult.Eligible, result)
    }

    // TEST 6: Program alias matching
    @Test
    fun programAliasMatchesFullProgramName() {
        val aliasStudy = study.copy(
            eligibility = Eligibility(
                programs = listOf("BS Information Technology"),
                yearLevels = listOf(2)
            )
        )

        val result = checkEligibility(aliasStudy, profile)

        assertEquals(EligibilityResult.Eligible, result)
    }

    // TEST 7: Research owner cannot answer own study
    @Test
    fun researcherCannotAnswerOwnStudy() {
        val result = checkEligibility.access(
            study = study,
            userId = "researcher-001",
            profile = profile,
            alreadyAnswered = false
        )

        assertEquals(StudyAccess.OwnStudy, result)
    }

    // TEST 8: Draft study cannot be answered
    @Test
    fun draftStudyIsNotOpenForResponses() {
        val draftStudy = study.copy(
            status = StudyStatus.DRAFT
        )

        val result = checkEligibility.access(
            study = draftStudy,
            userId = "student-001",
            profile = profile,
            alreadyAnswered = false
        )

        assertEquals(StudyAccess.NotOpen, result)
    }

    // TEST 9: Closed study cannot be answered
    @Test
    fun closedStudyIsNotOpenForResponses() {
        val closedStudy = study.copy(
            status = StudyStatus.CLOSED
        )

        val result = checkEligibility.access(
            study = closedStudy,
            userId = "student-001",
            profile = profile,
            alreadyAnswered = false
        )

        assertEquals(StudyAccess.NotOpen, result)
    }

    // TEST 10: Duplicate response is prevented
    @Test
    fun studentWhoAlreadyAnsweredCannotAnswerAgain() {
        val result = checkEligibility.access(
            study = study,
            userId = "student-001",
            profile = profile,
            alreadyAnswered = true
        )

        assertEquals(StudyAccess.AlreadyAnswered, result)
    }

    // TEST 11: Eligible student can answer study
    @Test
    fun eligibleStudentCanAnswerStudy() {
        val result = checkEligibility.access(
            study = study,
            userId = "student-001",
            profile = profile,
            alreadyAnswered = false
        )

        assertEquals(StudyAccess.CanAnswer, result)
    }

    // TEST 12: Multiple responses are allowed
    @Test
    fun studentCanAnswerAgainWhenMultipleResponsesAreAllowed() {
        val multipleResponseStudy = study.copy(
            oneResponsePerRespondent = false
        )

        val result = checkEligibility.access(
            study = multipleResponseStudy,
            userId = "student-001",
            profile = profile,
            alreadyAnswered = true
        )

        assertEquals(StudyAccess.CanAnswer, result)
    }
}
