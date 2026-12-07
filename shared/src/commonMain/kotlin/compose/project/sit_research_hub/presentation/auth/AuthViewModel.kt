package compose.project.sit_research_hub.presentation.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import compose.project.sit_research_hub.domain.model.AppResult
import compose.project.sit_research_hub.domain.model.AuthState
import compose.project.sit_research_hub.domain.model.StudentProfile
import compose.project.sit_research_hub.domain.usecase.AcceptProfileConsentUseCase
import compose.project.sit_research_hub.domain.usecase.ObserveAuthStateUseCase
import compose.project.sit_research_hub.domain.usecase.RestoreSessionUseCase
import compose.project.sit_research_hub.domain.usecase.SaveStudentProfileUseCase
import compose.project.sit_research_hub.domain.usecase.SignInWithGoogleUseCase
import compose.project.sit_research_hub.domain.usecase.SignOutUseCase
import compose.project.sit_research_hub.domain.usecase.SignUpWithGoogleUseCase
import compose.project.sit_research_hub.domain.usecase.RequestGoogleCredentialUseCase
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed class AuthUiState {
    data object Idle : AuthUiState()
    data object Loading : AuthUiState()
    data class Error(val message: String) : AuthUiState()
}

class AuthViewModel(
    observeAuthState: ObserveAuthStateUseCase,
    private val restoreSession: RestoreSessionUseCase,
    private val signInWithGoogle: SignInWithGoogleUseCase,
    private val signUpWithGoogle: SignUpWithGoogleUseCase,
    private val acceptProfileConsent: AcceptProfileConsentUseCase,
    private val saveStudentProfile: SaveStudentProfileUseCase,
    private val signOutUseCase: SignOutUseCase
) : ViewModel() {
    val authState: StateFlow<AuthState> = observeAuthState()
    private val _uiState = MutableStateFlow<AuthUiState>(AuthUiState.Idle)
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()
    private var authJob: Job? = null

    init { viewModelScope.launch { restoreSession() } }

    fun signIn(requestCredential: RequestGoogleCredentialUseCase) {
        if (_uiState.value == AuthUiState.Loading) return
        authJob = viewModelScope.launch {
            _uiState.value = AuthUiState.Loading
            finishProviderFailureAware(signInWithGoogle(requestCredential))
        }
    }

    fun signUp(requestCredential: RequestGoogleCredentialUseCase) {
        if (_uiState.value == AuthUiState.Loading) return
        authJob = viewModelScope.launch {
            _uiState.value = AuthUiState.Loading
            finishSignUpResult(signUpWithGoogle(requestCredential))
        }
    }

    fun cancelSignIn() {
        authJob?.cancel()
        authJob = null
        _uiState.value = AuthUiState.Idle
    }

    fun saveProfile(profile: StudentProfile, consentAccepted: Boolean) {
        if (_uiState.value == AuthUiState.Loading) return
        viewModelScope.launch {
            _uiState.value = AuthUiState.Loading
            if (consentAccepted) acceptProfileConsent()
            finish(saveStudentProfile(profile))
        }
    }

    fun signOut() {
        viewModelScope.launch {
            signOutUseCase()
            _uiState.value = AuthUiState.Idle
        }
    }

    fun clearError() { _uiState.value = AuthUiState.Idle }

    private fun finish(result: AppResult<Unit>) {
        _uiState.value = when (result) {
            is AppResult.Success -> AuthUiState.Idle
            is AppResult.Failure -> AuthUiState.Error(
                result.error.message ?: "Something went wrong. Please try again."
            )
        }
    }

    private fun finishProviderFailureAware(result: AppResult<Unit>) {
        if (result is AppResult.Success) {
            _uiState.value = AuthUiState.Idle
            return
        }
        val detail = (result as AppResult.Failure).error.message.orEmpty()
        _uiState.value = if (
            detail.contains("account not found", ignoreCase = true) ||
            detail.contains("database error saving new user", ignoreCase = true) ||
            detail.contains("sign up first", ignoreCase = true)
        ) {
            AuthUiState.Error("Account not found. Sign up first.")
        } else {
            AuthUiState.Error(detail.ifBlank { "Something went wrong. Please try again." })
        }
    }

    private fun finishSignUpResult(result: AppResult<Unit>) {
        if (result is AppResult.Success) {
            _uiState.value = AuthUiState.Idle
            return
        }
        val detail = (result as AppResult.Failure).error.message.orEmpty()
        val normalized = when {
            detail.contains("account was already created", ignoreCase = true) ||
                detail.contains("you already have an account", ignoreCase = true) ||
                detail.contains("already registered", ignoreCase = true) ||
                detail.contains("user already exists", ignoreCase = true) ||
                detail.contains("duplicate key", ignoreCase = true) ->
                "You already have an account. Sign in instead."
            detail.contains("account not found", ignoreCase = true) ||
                detail.contains("sign up first", ignoreCase = true) ->
                "Account not found. Sign up first."
            detail.contains("database error saving new user", ignoreCase = true) ->
                "Sign-up could not be completed because the account service rejected the request. If you already have an account, sign in. Otherwise, please try again later."
            else -> detail.ifBlank { "Sign-up failed. Please try again." }
        }
        _uiState.value = AuthUiState.Error(normalized)
    }
}
