
package compose.project.sit_research_hub.domain.usecase

import compose.project.sit_research_hub.domain.model.*
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

class ComputeResultsUseCaseTest {

    private val useCase = ComputeResultsUseCase()

    private fun createStudy(
        questions: List<Question>
    ) = Study(
        id = "study-001",
        ownerId = "owner-001",
        ownerName = "Test Researcher",
        title = "Sample Research",
        description = "Sample description",
        type = StudyType.QUANTITATIVE,
        questions = questions
    )

    private fun createResponse(
        questionId: String,
        values: List<String>,
        respondent: String? = "Student"
    ) = StudyResponse(
        id = "response-001",
        respondentName = respondent,
        answers = listOf(Answer(questionId, values)),
        createdAt = "2026-11-24"
    )

    @Test
    fun multipleChoiceCountsResponsesCorrectly() {
        val question = Question(
            id = "q1",
            text = "Choose your program.",
            type = QuestionType.MULTIPLE_CHOICE,
            options = listOf("BSIT", "BSCS")
        )

        val responses = listOf(
            createResponse("q1", listOf("BSIT")),
            createResponse("q1", listOf("BSIT")),
            createResponse("q1", listOf("BSCS"))
        )

        val result = useCase(createStudy(listOf(question)), responses).first()

        assertEquals(3, result.answered)
        assertEquals(2, result.counts[0].count)
        assertEquals(1, result.counts[1].count)
    }

    @Test
    fun multipleChoiceCalculatesPercentages() {
        val question = Question(
            id = "q1",
            text = "Choose your program.",
            type = QuestionType.MULTIPLE_CHOICE,
            options = listOf("BSIT", "BSCS")
        )

        val responses = listOf(
            createResponse("q1", listOf("BSIT")),
            createResponse("q1", listOf("BSIT")),
            createResponse("q1", listOf("BSCS")),
            createResponse("q1", listOf("BSCS"))
        )

        val result = useCase(createStudy(listOf(question)), responses).first()

        assertEquals(50.0, result.counts[0].percent)
        assertEquals(50.0, result.counts[1].percent)
    }

    @Test
    fun checkboxCountsMultipleSelections() {
        val question = Question(
            id = "q1",
            text = "Select your interests.",
            type = QuestionType.CHECKBOX,
            options = listOf("Coding", "Gaming", "Design")
        )

        val responses = listOf(
            createResponse("q1", listOf("Coding", "Gaming")),
            createResponse("q1", listOf("Coding", "Design"))
        )

        val result = useCase(createStudy(listOf(question)), responses).first()

        assertEquals(2, result.answered)
        assertEquals(2, result.counts[0].count)
        assertEquals(1, result.counts[1].count)
        assertEquals(1, result.counts[2].count)
    }

    @Test
    fun ratingScaleCalculatesMeanAndMedian() {
        val question = Question(
            id = "q1",
            text = "Rate the application.",
            type = QuestionType.RATING_SCALE,
            ratingMax = 5
        )

        val responses = listOf(
            createResponse("q1", listOf("2")),
            createResponse("q1", listOf("3")),
            createResponse("q1", listOf("4"))
        )

        val result = useCase(createStudy(listOf(question)), responses).first()

        assertEquals(3.0, result.mean)
        assertEquals(3.0, result.median)
        assertEquals(3, result.answered)
    }

    @Test
    fun ratingScaleCalculatesMedianForEvenNumberOfResponses() {
        val question = Question(
            id = "q1",
            text = "Rate the application.",
            type = QuestionType.RATING_SCALE,
            ratingMax = 5
        )

        val responses = listOf(
            createResponse("q1", listOf("2")),
            createResponse("q1", listOf("4"))
        )

        val result = useCase(createStudy(listOf(question)), responses).first()

        assertEquals(3.0, result.median)
    }

    @Test
    fun invalidRatingValuesAreExcluded() {
        val question = Question(
            id = "q1",
            text = "Rate the application.",
            type = QuestionType.RATING_SCALE,
            ratingMax = 5
        )

        val responses = listOf(
            createResponse("q1", listOf("3")),
            createResponse("q1", listOf("10")),
            createResponse("q1", listOf("invalid"))
        )

        val result = useCase(createStudy(listOf(question)), responses).first()

        assertEquals(1, result.answered)
        assertEquals(3.0, result.mean)
    }

    @Test
    fun writtenAnswersAreCollected() {
        val question = Question(
            id = "q1",
            text = "What do you think?",
            type = QuestionType.SHORT_ANSWER
        )

        val responses = listOf(
            createResponse("q1", listOf("Good application"), "Student 1"),
            createResponse("q1", listOf("Easy to use"), "Student 2")
        )

        val result = useCase(createStudy(listOf(question)), responses).first()

        assertEquals(2, result.answered)
        assertEquals("Good application", result.textAnswers[0].text)
        assertEquals("Student 1", result.textAnswers[0].respondent)
    }

    @Test
    fun anonymousWrittenAnswersHaveNoRespondentName() {
        val question = Question(
            id = "q1",
            text = "Share your feedback.",
            type = QuestionType.PARAGRAPH
        )

        val responses = listOf(
            createResponse("q1", listOf("Helpful"), null)
        )

        val result = useCase(createStudy(listOf(question)), responses).first()

        assertNull(result.textAnswers[0].respondent)
    }

    @Test
    fun emptyResponsesReturnZeroAnswered() {
        val question = Question(
            id = "q1",
            text = "Choose an option.",
            type = QuestionType.MULTIPLE_CHOICE,
            options = listOf("Yes", "No")
        )

        val result = useCase(createStudy(listOf(question)), emptyList()).first()

        assertEquals(0, result.answered)
        assertEquals(0, result.counts[0].count)
        assertEquals(0.0, result.counts[0].percent)
    }

    @Test
    fun unmatchedQuestionResponsesAreIgnored() {
        val question = Question(
            id = "q1",
            text = "Your answer?",
            type = QuestionType.SHORT_ANSWER
        )

        val responses = listOf(
            createResponse("q2", listOf("Unrelated answer"))
        )

        val result = useCase(createStudy(listOf(question)), responses).first()

        assertEquals(0, result.answered)
        assertTrue(result.textAnswers.isEmpty())
    }

    @Test
    fun studyWithoutQuestionsReturnsEmptyResults() {
        val result = useCase(createStudy(emptyList()), emptyList())

        assertTrue(result.isEmpty())
    }
}
