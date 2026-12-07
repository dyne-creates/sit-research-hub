package compose.project.sit_research_hub.domain.usecase

import compose.project.sit_research_hub.domain.model.*
import compose.project.sit_research_hub.domain.repository.InterviewRepository
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.LocalTime

class CreateInterviewSlotUseCase(private val interviews: InterviewRepository) {
    suspend operator fun invoke(study: Study, date: String, time: String, location: String, notes: String): AppResult<InterviewSlot> {
        if (study.type != StudyType.QUALITATIVE) return AppResult.Failure(ValidationException("Interviews are only for qualitative studies."))
        val startsAt = try {
            // Convert MM-DD-YYYY into a LocalDate.
            val dateParts = date.trim().split("-")
            require(dateParts.size == 3)

            val month = dateParts[0].toInt()
            val day = dateParts[1].toInt()
            val year = dateParts[2].toInt()

            val parsedDate = LocalDate(year, month, day)

            // Convert 12-hour time into 24-hour LocalTime.
            val timeParts = time.trim().split(Regex("\\s+"))
            require(timeParts.size == 2)

            val clockParts = timeParts[0].split(":")
            require(clockParts.size == 2)

            val hour = clockParts[0].toInt()
            val minute = clockParts[1].toInt()
            val meridiem = timeParts[1].uppercase()

            require(hour in 1..12 && minute in 0..59 && meridiem in setOf("AM", "PM"))

            val hour24 = (hour % 12) + if (meridiem == "PM") 12 else 0

            LocalDateTime(
                parsedDate,
                LocalTime(hour24, minute)
            ).toString()

        } catch (_: IllegalArgumentException) {
            return AppResult.Failure(
                ValidationException("Use MM-DD-YYYY for the date and hh:mm AM/PM for the time.")
            )
        }
        if (location.isBlank()) return AppResult.Failure(ValidationException("Enter the interview location or meeting link."))
        return interviews.create(study.id, startsAt, location.trim(), notes.trim())
    }
}

class ChooseInterviewSlotUseCase(
    private val interviews: InterviewRepository,
    private val check: CheckEligibilityUseCase = CheckEligibilityUseCase()
) {
    suspend operator fun invoke(
        study: Study,
        userId: String,
        profile: StudentProfile,
        slot: InterviewSlot,
        all: List<InterviewSlot>
    ): AppResult<Unit> = when {
        study.ownerId == userId -> AppResult.Failure(OwnStudyException())
        check(study, profile) is EligibilityResult.NotEligible -> AppResult.Failure(NotEligibleException())
        !slot.isAvailable -> AppResult.Failure(ConflictException("That interview slot was just taken."))
        all.any { it.bookedBy == userId } -> AppResult.Failure(ConflictException("You already chose an interview slot."))
        else -> interviews.book(slot.id)
    }
}
