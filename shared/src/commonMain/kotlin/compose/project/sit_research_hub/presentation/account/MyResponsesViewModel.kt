package compose.project.sit_research_hub.presentation.account

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import compose.project.sit_research_hub.domain.model.AppResult
import compose.project.sit_research_hub.domain.model.Participation
import compose.project.sit_research_hub.domain.usecase.ObserveParticipationsUseCase
import compose.project.sit_research_hub.domain.usecase.RefreshParticipationsUseCase
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn

class MyResponsesViewModel(
    observeParticipations: ObserveParticipationsUseCase,
    private val refreshParticipations: RefreshParticipationsUseCase
) : ViewModel() {
    val participations: StateFlow<List<Participation>> = observeParticipations().stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5_000),
        emptyList()
    )

    suspend fun refresh(): AppResult<Unit> = refreshParticipations()
}

