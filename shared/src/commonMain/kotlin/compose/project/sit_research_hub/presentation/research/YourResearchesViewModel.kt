package compose.project.sit_research_hub.presentation.research

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import compose.project.sit_research_hub.domain.model.AppResult
import compose.project.sit_research_hub.domain.model.Study
import compose.project.sit_research_hub.domain.model.StudyStatus
import compose.project.sit_research_hub.domain.usecase.ObserveStudiesUseCase
import compose.project.sit_research_hub.domain.usecase.RefreshStudiesUseCase
import compose.project.sit_research_hub.domain.usecase.SetStudyStatusUseCase
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn

class YourResearchesViewModel(
    observeStudies: ObserveStudiesUseCase,
    private val refreshStudies: RefreshStudiesUseCase,
    private val setStudyStatus: SetStudyStatusUseCase
) : ViewModel() {
    val studies: StateFlow<List<Study>> = observeStudies().stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5_000),
        emptyList()
    )

    suspend fun refresh(): AppResult<Unit> = refreshStudies()

    suspend fun updateStatus(studyId: String, status: StudyStatus): AppResult<Unit> =
        setStudyStatus(studyId, status)
}

