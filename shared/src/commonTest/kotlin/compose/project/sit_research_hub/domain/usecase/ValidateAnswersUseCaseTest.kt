
package compose.project.sit_research_hub.domain.usecase

import compose.project.sit_research_hub.domain.model.*
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class ValidateAnswersUseCaseTest {

    private val useCase = ValidateAnswersUseCase()

    private fun createQuestion(
        id: String,
        type: QuestionType,
        isRequired: Boolean = true,
        options: List<String> = emptyList(),
        ratingMax: Int = 5
    ) = Question(
        id = id,
        text = "Sample question",
        type = type,
        isRequired = isRequired,
        options = options,
        ratingMax = ratingMax
    )

    private fun createStudy(vararg questions: Question) = Study(
        id = "study-001",
        ownerId = "owner-001",
        ownerName = "Test Researcher",
        title = "Sample Study",
        description = "Sample description",
        type = StudyType.QUANTITATIVE,
        questions = questions.toList()
    )

    @Test
    fun requiredQuestionWithNoAnswerReturnsError() {
        val study = createStudy(
            createQuestion("q1", QuestionType.SHORT_ANSWER)
        )

        val result = useCase(study, emptyMap())

        assertEquals(
            "This question is required.",
            result["q1"]
        )
    }

    @Test
    fun optionalQuestionWithNoAnswerHasNoError() {
        val study = createStudy(
            createQuestion(
                "q1",
                QuestionType.SHORT_ANSWER,
                isRequired = false
            )
        )

        val result = useCase(study, emptyMap())

        assertTrue(result.isEmpty())
    }

    @Test
    fun blankRequiredAnswerReturnsError() {
        val study = createStudy(
            createQuestion("q1", QuestionType.SHORT_ANSWER)
        )

        val result = useCase(
            study,
            mapOf("q1" to listOf("   "))
        )

        assertEquals(
            "This question is required.",
            result["q1"]
        )
    }

    @Test
    fun validMultipleChoiceAnswerPasses() {
        val study = createStudy(
            createQuestion(
                "q1",
                QuestionType.MULTIPLE_CHOICE,
                options = listOf("Java", "Kotlin", "Python")
            )
        )

        val result = useCase(
            study,
            mapOf("q1" to listOf("Kotlin"))
        )

        assertTrue(result.isEmpty())
    }

    @Test
    fun invalidMultipleChoiceAnswerReturnsError() {
        val study = createStudy(
            createQuestion(
                "q1",
                QuestionType.MULTIPLE_CHOICE,
                options = listOf("Java", "Kotlin")
            )
        )

        val result = useCase(
            study,
            mapOf("q1" to listOf("Python"))
        )

        assertEquals(
            "Choose one of the options.",
            result["q1"]
        )
    }

    @Test
    fun multipleChoiceWithMoreThanOneAnswerReturnsError() {
        val study = createStudy(
            createQuestion(
                "q1",
                QuestionType.MULTIPLE_CHOICE,
                options = listOf("Java", "Kotlin")
            )
        )

        val result = useCase(
            study,
            mapOf("q1" to listOf("Java", "Kotlin"))
        )

        assertEquals(
            "Choose one of the options.",
            result["q1"]
        )
    }

    @Test
    fun validCheckboxAnswersPass() {
        val study = createStudy(
            createQuestion(
                "q1",
                QuestionType.CHECKBOX,
                options = listOf("Java", "Kotlin", "Python")
            )
        )

        val result = useCase(
            study,
            mapOf("q1" to listOf("Java", "Python"))
        )

        assertTrue(result.isEmpty())
    }

    @Test
    fun invalidCheckboxAnswerReturnsError() {
        val study = createStudy(
            createQuestion(
                "q1",
                QuestionType.CHECKBOX,
                options = listOf("Java", "Kotlin")
            )
        )

        val result = useCase(
            study,
            mapOf("q1" to listOf("Java", "Python"))
        )

        assertEquals(
            "Choose from the listed options.",
            result["q1"]
        )
    }

    @Test
    fun shortAnswerWithinLimitPasses() {
        val study = createStudy(
            createQuestion("q1", QuestionType.SHORT_ANSWER)
        )

        val result = useCase(
            study,
            mapOf("q1" to listOf("A".repeat(Limits.SHORT_MAX)))
        )

        assertTrue(result.isEmpty())
    }

    @Test
    fun shortAnswerExceedingLimitReturnsError() {
        val study = createStudy(
            createQuestion("q1", QuestionType.SHORT_ANSWER)
        )

        val result = useCase(
            study,
            mapOf("q1" to listOf("A".repeat(Limits.SHORT_MAX + 1)))
        )

        assertEquals(
            "Keep it under ${Limits.SHORT_MAX} characters.",
            result["q1"]
        )
    }

    @Test
    fun paragraphWithinLimitPasses() {
        val study = createStudy(
            createQuestion("q1", QuestionType.PARAGRAPH)
        )

        val result = useCase(
            study,
            mapOf("q1" to listOf("A".repeat(Limits.PARAGRAPH_MAX)))
        )

        assertTrue(result.isEmpty())
    }

    @Test
    fun paragraphExceedingLimitReturnsError() {
        val study = createStudy(
            createQuestion("q1", QuestionType.PARAGRAPH)
        )

        val result = useCase(
            study,
            mapOf("q1" to listOf("A".repeat(Limits.PARAGRAPH_MAX + 1)))
        )

        assertEquals(
            "Keep it under ${Limits.PARAGRAPH_MAX} characters.",
            result["q1"]
        )
    }

    @Test
    fun validRatingPasses() {
        val study = createStudy(
            createQuestion(
                "q1",
                QuestionType.RATING_SCALE,
                ratingMax = 5
            )
        )

        val result = useCase(
            study,
            mapOf("q1" to listOf("5"))
        )

        assertTrue(result.isEmpty())
    }

    @Test
    fun ratingBelowMinimumReturnsError() {
        val study = createStudy(
            createQuestion("q1", QuestionType.RATING_SCALE)
        )

        val result = useCase(
            study,
            mapOf("q1" to listOf("0"))
        )

        assertEquals(
            "Pick a rating from 1 to 5.",
            result["q1"]
        )
    }

    @Test
    fun ratingAboveMaximumReturnsError() {
        val study = createStudy(
            createQuestion("q1", QuestionType.RATING_SCALE)
        )

        val result = useCase(
            study,
            mapOf("q1" to listOf("6"))
        )

        assertEquals(
            "Pick a rating from 1 to 5.",
            result["q1"]
        )
    }

    @Test
    fun nonNumericRatingReturnsError() {
        val study = createStudy(
            createQuestion("q1", QuestionType.RATING_SCALE)
        )

        val result = useCase(
            study,
            mapOf("q1" to listOf("Good"))
        )

        assertEquals(
            "Pick a rating from 1 to 5.",
            result["q1"]
        )
    }

    @Test
    fun answersWithExtraSpacesAreTrimmed() {
        val study = createStudy(
            createQuestion(
                "q1",
                QuestionType.MULTIPLE_CHOICE,
                options = listOf("Kotlin", "Java")
            )
        )

        val result = useCase(
            study,
            mapOf("q1" to listOf("  Kotlin  "))
        )

        assertTrue(result.isEmpty())
    }
}
