package compose.project.sit_research_hub.presentation.navigation

object Destination {
    const val PERSONALIZATION = "personalization"
    const val HOME = "home"
    // Keep existing route values so saved navigation state and internal links remain compatible.
    const val STUDY_DETAILS = "research_details/{researchId}"
    const val SETTINGS = "settings"
    const val MY_STUDIES = "your_researches"
    const val CREATE_STUDY = "add_research"
    const val STUDY_SUMMARY = "research_summary"
    const val MY_RESPONSES = "my_responses"
    const val ACCOUNT = "account"
    const val INTERVIEW_SCHEDULES = "interview_schedules"

    fun studyDetails(studyId: String): String {
        return "research_details/$studyId"
    }
}
