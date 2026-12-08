package compose.project.sit_research_hub.presentation.research

import androidx.lifecycle.ViewModel
import compose.project.sit_research_hub.domain.model.AppResult
import compose.project.sit_research_hub.domain.model.NewInterviewSchedule
import compose.project.sit_research_hub.domain.model.Study
import compose.project.sit_research_hub.domain.usecase.SaveStudyUseCase

class CreateStudyViewModel(private val saveStudy: SaveStudyUseCase) : ViewModel() {
    fun validate(study: Study, forPublish: Boolean): List<String> = saveStudy.validate(study, forPublish)

    suspend fun save(study: Study, schedules: List<NewInterviewSchedule>): AppResult<Study> =
        saveStudy(study, schedules)
}

