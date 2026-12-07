package compose.project.sit_research_hub.presentation.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import compose.project.sit_research_hub.domain.model.StudentProfile
import compose.project.sit_research_hub.domain.model.Study
import compose.project.sit_research_hub.domain.model.StudyType
import compose.project.sit_research_hub.domain.model.AppSettings
import compose.project.sit_research_hub.domain.usecase.CheckEligibilityUseCase
import compose.project.sit_research_hub.domain.usecase.FilterStudiesUseCase
import compose.project.sit_research_hub.domain.usecase.ObserveSettingsUseCase
import compose.project.sit_research_hub.domain.usecase.ObserveStudiesUseCase
import compose.project.sit_research_hub.domain.usecase.RefreshStudiesUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import compose.project.sit_research_hub.domain.model.AppResult

data class HomeFilters(
    val query: String = "",
    val type: StudyType? = null,
    val eligibleOnly: Boolean = false
)

class HomeViewModel(
    observeStudies: ObserveStudiesUseCase,
    observeSettings: ObserveSettingsUseCase,
    private val refreshStudies: RefreshStudiesUseCase,
    private val filterStudies: FilterStudiesUseCase,
    private val checkEligibility: CheckEligibilityUseCase
) : ViewModel() {
    private val _refreshResult = MutableStateFlow<AppResult<Unit>?>(null)
    val refreshResult: StateFlow<AppResult<Unit>?> = _refreshResult
    private val filters = MutableStateFlow(HomeFilters())
    private val profile = MutableStateFlow<StudentProfile?>(null)

    val visibleStudies: StateFlow<List<Study>> = combine(observeStudies(), observeSettings(), filters, profile) { all, appSettings, currentFilters, currentProfile ->
        filterStudies(all, currentFilters.query, currentFilters.type, currentFilters.eligibleOnly, appSettings.sortOrder, currentProfile)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val appSettings: StateFlow<AppSettings> = observeSettings().stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5_000),
        AppSettings()
    )

    fun refresh() {
        viewModelScope.launch {
            _refreshResult.value = null
            _refreshResult.value = refreshStudies()
        }
    }

    fun updateQuery(query: String) { filters.value = filters.value.copy(query = query) }
    fun updateType(type: StudyType?) { filters.value = filters.value.copy(type = type) }
    fun updateEligibleOnly(enabled: Boolean) { filters.value = filters.value.copy(eligibleOnly = enabled) }
    fun updateProfile(profile: StudentProfile) { this.profile.value = profile }

    fun isEligible(study: Study, studentProfile: StudentProfile): Boolean =
        checkEligibility(study, studentProfile) == compose.project.sit_research_hub.domain.model.EligibilityResult.Eligible
}
