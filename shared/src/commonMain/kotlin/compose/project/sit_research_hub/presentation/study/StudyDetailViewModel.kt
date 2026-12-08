package compose.project.sit_research_hub.presentation.study

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import compose.project.sit_research_hub.domain.model.*
import compose.project.sit_research_hub.domain.usecase.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class StudyDetailUiState(
    val loading: Boolean = true,
    val study: Study? = null,
    val accessStatus: StudyAccess? = null,
    val slots: List<InterviewSlot> = emptyList(),
    val loadError: String? = null,
    val sending: Boolean = false
)

class StudyDetailViewModel(
    private val getEligibleStudy: GetEligibleStudyUseCase,
    private val hasParticipated: HasParticipatedUseCase,
    private val checkEligibility: CheckEligibilityUseCase,
    private val getInterviewSlots: GetInterviewSlotsUseCase,
    private val createInterviewSlot: CreateInterviewSlotUseCase,
    private val deleteInterviewSlot: DeleteInterviewSlotUseCase,
    private val chooseInterviewSlot: ChooseInterviewSlotUseCase,
    private val submitResponse: SubmitResponseUseCase
) : ViewModel() {
    private val _uiState = MutableStateFlow(StudyDetailUiState())
    val uiState: StateFlow<StudyDetailUiState> = _uiState.asStateFlow()

    fun load(studyId: String, userId: String, profile: StudentProfile, onNotify: (String) -> Unit) {
        viewModelScope.launch {
            _uiState.value = StudyDetailUiState()
            when (val result = getEligibleStudy(studyId, userId, profile)) {
                is AppResult.Failure -> _uiState.value = StudyDetailUiState(loading = false, loadError = result.error.message)
                is AppResult.Success -> {
                    val study = result.data
                    val access = checkEligibility.access(study, userId, profile, hasParticipated(studyId))
                    val canLoadSlots = study.ownerId == userId || access !is StudyAccess.NotEligible
                    val slots = if (study.type == StudyType.QUALITATIVE && canLoadSlots) {
                        when (val loaded = getInterviewSlots(studyId)) {
                            is AppResult.Success -> loaded.data
                            is AppResult.Failure -> { onNotify(loaded.error.message ?: "Unable to load interview slots."); emptyList() }
                        }
                    } else emptyList()
                    _uiState.value = StudyDetailUiState(loading = false, study = study, accessStatus = access, slots = slots)
                }
            }
        }
    }

    suspend fun createSlot(study: Study, date: String, time: String, location: String, notes: String): AppResult<InterviewSlot> {
        val result = createInterviewSlot(study, date, time, location, notes)
        if (result is AppResult.Success) _uiState.value = _uiState.value.copy(slots = _uiState.value.slots + result.data)
        return result
    }

    suspend fun deleteSlot(slotId: String): AppResult<Unit> {
        val result = deleteInterviewSlot(slotId)
        if (result is AppResult.Success) _uiState.value = _uiState.value.copy(slots = _uiState.value.slots.filterNot { it.id == slotId })
        return result
    }

    suspend fun chooseSlot(study: Study, userId: String, profile: StudentProfile, slot: InterviewSlot): AppResult<Unit> {
        val result = chooseInterviewSlot(study, userId, profile, slot, _uiState.value.slots)
        if (result is AppResult.Success) refreshSlots(study.id)
        return result
    }

    suspend fun submit(study: Study, userId: String, profile: StudentProfile, answers: Map<String, List<String>>): AppResult<Unit> {
        _uiState.value = _uiState.value.copy(sending = true)
        return try {
            val result = submitResponse(study, userId, profile, answers)
            val alreadySubmitted = result is AppResult.Success ||
                    (result is AppResult.Failure && result.error is DuplicateSubmissionException)
            if (study.oneResponsePerRespondent && alreadySubmitted) {
                _uiState.value = _uiState.value.copy(accessStatus = StudyAccess.AlreadyAnswered)
            }
            result
        }
        finally { _uiState.value = _uiState.value.copy(sending = false) }
    }

    private suspend fun refreshSlots(studyId: String) {
        val result = getInterviewSlots(studyId)
        if (result is AppResult.Success) _uiState.value = _uiState.value.copy(slots = result.data)
    }
}

