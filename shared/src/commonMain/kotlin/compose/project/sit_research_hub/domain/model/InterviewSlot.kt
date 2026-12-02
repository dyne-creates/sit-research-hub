package compose.project.sit_research_hub.domain.model

data class NewInterviewSchedule(
    val startsAt: String,
    val location: String,
    val notes: String = ""
)
