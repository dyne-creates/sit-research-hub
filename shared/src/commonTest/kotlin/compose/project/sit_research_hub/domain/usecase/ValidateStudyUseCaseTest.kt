
package compose.project.sit_research_hub.domain.usecase

import compose.project.sit_research_hub.domain.model.*
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import kotlin.test.assertFalse

class ValidateStudyUseCaseTest {

    private val useCase = ValidateStudyUseCase()

    private fun createStudy(
        title: String = "Sample Research",
        description: String = "This is a sample research description.",
        type: StudyType = StudyType.QUANTITATIVE,
        questions: List<Question> = emptyList()
    ) = Study(
        id = "study-001",
        ownerId = "owner-001",
        ownerName = "Test Researcher",
        title = title,
        description = description,
        type = type,
        questions = questions
    )

    @Test
    fun validStudyReturnsNoErrors() {
        val question = Question(
            id = "q1",
            text = "What is your year level?",
            type = QuestionType.SHORT_ANSWER
        )

        val result = useCase(
            createStudy(questions = listOf(question)),
            true
        )

        assertTrue(result.isEmpty())
    }

    @Test
    fun titleWithLessThanThreeCharactersReturnsError() {
        val result = useCase(createStudy(title = "AB"), false)
        assertTrue(result.contains("Enter a title of at least 3 characters."))
    }

    @Test
    fun titleExceedingMaximumLengthReturnsError() {
        val longTitle = "A".repeat(Limits.TITLE_MAX + 1)
        val result = useCase(createStudy(title = longTitle), false)

        assertTrue(result.contains("The title is too long."))
    }

    @Test
    fun blankDescriptionReturnsError() {
        val result = useCase(createStudy(description = "   "), false)
        assertTrue(result.contains("Enter a description."))
    }

    @Test
    fun quantitativeStudyWithoutQuestionsCannotBePublished() {
        val result = useCase(createStudy(), true)

        assertTrue(result.contains("Add at least one question before publishing."))
    }

    @Test
    fun quantitativeStudyWithoutQuestionsCanRemainDraft() {
        val result = useCase(createStudy(), false)

        assertFalse(result.contains("Add at least one question before publishing."))
    }

    @Test
    fun blankQuestionTextReturnsError() {
        val question = Question(
            id = "q1",
            text = "",
            type = QuestionType.SHORT_ANSWER
        )

        val result = useCase(
            createStudy(questions = listOf(question)),
            true
        )

        assertTrue(result.contains("Question 1 needs text."))
    }

    @Test
    fun multipleChoiceNeedsAtLeastTwoOptions() {
        val question = Question(
            id = "q1",
            text = "What is your year level?",
            type = QuestionType.MULTIPLE_CHOICE,
            options = listOf("First Year")
        )

        val result = useCase(
            createStudy(questions = listOf(question)),
            true
        )

        assertTrue(result.contains("Question 1 needs at least two non-empty options."))
    }

    @Test
    fun multipleChoiceRejectsEmptyOptions() {
        val question = Question(
            id = "q1",
            text = "Choose an answer.",
            type = QuestionType.MULTIPLE_CHOICE,
            options = listOf("Yes", "   ")
        )

        val result = useCase(
            createStudy(questions = listOf(question)),
            true
        )

        assertTrue(result.contains("Question 1 needs at least two non-empty options."))
    }

    @Test
    fun multipleChoiceRejectsDuplicateOptions() {
        val question = Question(
            id = "q1",
            text = "Choose an answer.",
            type = QuestionType.MULTIPLE_CHOICE,
            options = listOf("Yes", " Yes ")
        )

        val result = useCase(
            createStudy(questions = listOf(question)),
            true
        )

        assertTrue(result.contains("Question 1 has duplicate options."))
    }

    @Test
    fun ratingScaleRejectsValuesOutsideAllowedRange() {
        val question = Question(
            id = "q1",
            text = "Rate your experience.",
            type = QuestionType.RATING_SCALE,
            ratingMax = 11
        )

        val result = useCase(
            createStudy(questions = listOf(question)),
            true
        )

        assertTrue(
            result.contains("Question 1: the rating scale must go up to 3 to 10.")
        )
    }

    @Test
    fun validRatingScaleReturnsNoQuestionErrors() {
        val question = Question(
            id = "q1",
            text = "Rate your experience.",
            type = QuestionType.RATING_SCALE,
            ratingMax = 5
        )

        val result = useCase(
            createStudy(questions = listOf(question)),
            true
        )

        assertTrue(result.isEmpty())
    }

    @Test
    fun qualitativeStudySkipsQuantitativeQuestionValidation() {
        val result = useCase(
            createStudy(type = StudyType.QUALITATIVE),
            true
        )

        assertTrue(result.isEmpty())
    }
}
