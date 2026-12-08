package compose.project.sit_research_hub.presentation.research

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import compose.project.sit_research_hub.domain.model.*
import compose.project.sit_research_hub.domain.usecase.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class StudySummaryUiState(
    val loading: Boolean = true,
    val study: Study? = null,
    val responseCount: Int = 0,
    val results: List<QuestionResult> = emptyList(),
    val interviewSlots: List<InterviewSlot> = emptyList(),
    val error: String? = null
)

class StudySummaryViewModel(
    private val getStudy: GetStudyUseCase,
    private val fetchResponses: FetchStudyResponsesUseCase,
    private val getInterviewSlots: GetInterviewSlotsUseCase,
    private val computeResults: ComputeResultsUseCase,
    private val shareSummary: ShareStudySummaryUseCase
) : ViewModel() {
    private val _uiState = MutableStateFlow(StudySummaryUiState())
    val uiState: StateFlow<StudySummaryUiState> = _uiState.asStateFlow()

    fun load(studyId: String) {
        viewModelScope.launch {
            _uiState.value = StudySummaryUiState()
            when (val result = getStudy(studyId)) {
                is AppResult.Failure -> _uiState.value = StudySummaryUiState(loading = false, error = result.error.message)
                is AppResult.Success -> {
                    val study = result.data
                    if (study.type == StudyType.QUALITATIVE) {
                        when (val slots = getInterviewSlots(studyId)) {
                            is AppResult.Success -> _uiState.value = StudySummaryUiState(loading = false, study = study, interviewSlots = slots.data)
                            is AppResult.Failure -> _uiState.value = StudySummaryUiState(loading = false, study = study, error = slots.error.message)
                        }
                    } else {
                        when (val responses = fetchResponses(studyId)) {
                            is AppResult.Success -> _uiState.value = StudySummaryUiState(
                                loading = false, study = study, responseCount = responses.data.size,
                                results = computeResults(study, responses.data)
                            )
                            is AppResult.Failure -> _uiState.value = StudySummaryUiState(loading = false, study = study, error = responses.error.message)
                        }
                    }
                }
            }
        }
    }

    fun share(): String? {
        val state = _uiState.value
        val study = state.study ?: return null
        if (study.type == StudyType.QUALITATIVE) return shareSummary(study.title, "Interview schedule for ${study.title}")
        return shareSummary(study.title, summaryText(study, state.responseCount, state.results))
    }

    val shareActionLabel: String get() = shareSummary.actionLabel
}

