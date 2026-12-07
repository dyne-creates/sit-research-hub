package compose.project.sit_research_hub.presentation.account

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import compose.project.sit_research_hub.domain.model.AppResult
import compose.project.sit_research_hub.domain.model.InterviewSlot
import compose.project.sit_research_hub.domain.model.Study
import compose.project.sit_research_hub.domain.usecase.GetBookedInterviewSlotsUseCase
import compose.project.sit_research_hub.domain.usecase.GetStudyUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class InterviewSchedulesUiState(
    val slots: List<InterviewSlot> = emptyList(),
    val studiesById: Map<String, Study> = emptyMap(),
    val loadedStudyIds: Set<String> = emptySet(),
    val message: String = "Loading schedules…"
)

class InterviewSchedulesViewModel(
    private val getBookedSlots: GetBookedInterviewSlotsUseCase,
    private val getStudy: GetStudyUseCase
) : ViewModel() {
    private val _uiState = MutableStateFlow(InterviewSchedulesUiState())
    val uiState: StateFlow<InterviewSchedulesUiState> = _uiState.asStateFlow()
    fun load(userId: String) {
        viewModelScope.launch {
            _uiState.value = InterviewSchedulesUiState()
            when (val result = getBookedSlots(userId)) {
                is AppResult.Failure -> _uiState.value = InterviewSchedulesUiState(
                    message = result.error.message ?: "Could not load interview schedules."
                )
                is AppResult.Success -> {
                    val loaded = mutableMapOf<String, Study>()
                    val attempted = result.data.mapTo(mutableSetOf()) { it.studyId }
                    attempted.forEach { id ->
                        val study = getStudy(id)
                        if (study is AppResult.Success) loaded[id] = study.data
                    }
                    _uiState.value = InterviewSchedulesUiState(
                        slots = result.data,
                        studiesById = loaded,
                        loadedStudyIds = attempted,
                        message = if (result.data.isEmpty()) "No interview schedules yet."
                        else if (result.data.size == 1) "1 booked interview"
                        else "${result.data.size} booked interviews"
                    )
                }
            }
        }
    }
}

