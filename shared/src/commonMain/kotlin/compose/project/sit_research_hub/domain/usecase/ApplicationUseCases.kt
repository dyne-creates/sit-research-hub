package compose.project.sit_research_hub.domain.usecase

import compose.project.sit_research_hub.domain.model.*
import compose.project.sit_research_hub.domain.repository.*
import compose.project.sit_research_hub.domain.repository.GoogleCredentialResult
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow

class ObserveAuthStateUseCase(private val auth: AuthRepository) {
    operator fun invoke(): StateFlow<AuthState> = auth.authState
}

class RestoreSessionUseCase(private val auth: AuthRepository) {
    suspend operator fun invoke() = auth.restoreSession()
}

class RequestGoogleCredentialUseCase(private val provider: GoogleIdTokenProvider) {
    suspend operator fun invoke(): AppResult<GoogleCredentialResult> = provider.getCredential()
}

class SignInWithGoogleUseCase(private val auth: AuthRepository) {
    suspend operator fun invoke(requestCredential: RequestGoogleCredentialUseCase): AppResult<Unit> {
        auth.prepareGoogleSignIn()
        return when (val credential = requestCredential()) {
            is AppResult.Success -> auth.signInWithGoogle(credential.data)
            is AppResult.Failure -> credential
        }
    }
}

class SignUpWithGoogleUseCase(private val auth: AuthRepository) {
    suspend operator fun invoke(requestCredential: RequestGoogleCredentialUseCase): AppResult<Unit> =
        when (val signup = auth.beginGoogleSignUp()) {
            is AppResult.Failure -> signup
            is AppResult.Success -> when (val credential = requestCredential()) {
                is AppResult.Failure -> {
                    auth.cancelGoogleSignUp(signup.data)
                    credential
                }
                is AppResult.Success -> auth.signUpWithGoogle(credential.data, signup.data).also { result ->
                    if (result is AppResult.Failure) auth.cancelGoogleSignUp(signup.data)
                }
            }
        }
}

class AcceptProfileConsentUseCase(private val auth: AuthRepository) {
    suspend operator fun invoke() = auth.setProfileConsentAccepted()
}

class SaveStudentProfileUseCase(private val auth: AuthRepository) {
    suspend operator fun invoke(profile: StudentProfile): AppResult<Unit> = auth.saveProfile(profile)
}

class SignOutUseCase(
    private val auth: AuthRepository,
    private val localDataCleaner: LocalDataCleaner
) {
    suspend operator fun invoke() {
        localDataCleaner.clear()
        auth.signOut()
    }
}

class ObserveStudiesUseCase(private val studies: StudyRepository) {
    operator fun invoke(): Flow<List<Study>> = studies.observeStudies()
}

class RefreshStudiesUseCase(private val studies: StudyRepository) {
    suspend operator fun invoke(): AppResult<Unit> = studies.refresh()
}

class GetStudyUseCase(private val studies: StudyRepository) {
    suspend operator fun invoke(studyId: String): AppResult<Study> = studies.getStudy(studyId)
}

class GetEligibleStudyUseCase(private val studies: StudyRepository) {
    suspend operator fun invoke(studyId: String, userId: String, profile: StudentProfile): AppResult<Study> =
        studies.getEligibleStudy(studyId, userId, profile)
}

class SaveStudyUseCase(
    private val studies: StudyRepository,
    private val validateStudy: ValidateStudyUseCase
) {
    fun validate(study: Study, forPublish: Boolean): List<String> = validateStudy(study, forPublish)

    suspend operator fun invoke(
        study: Study,
        schedules: List<NewInterviewSchedule> = emptyList()
    ): AppResult<Study> {
        val errors = validateStudy(study, forPublish = true)
        if (errors.isNotEmpty()) return AppResult.Failure(ValidationException(errors.joinToString("\n")))
        return if (study.type == StudyType.QUALITATIVE) {
            studies.publishQualitativeStudy(study, schedules)
        } else {
            studies.saveStudy(study)
        }
    }
}

class SetStudyStatusUseCase(private val studies: StudyRepository) {
    suspend operator fun invoke(studyId: String, status: StudyStatus): AppResult<Unit> =
        studies.setStatus(studyId, status)
}

class ObserveParticipationsUseCase(private val submissions: SubmissionRepository) {
    operator fun invoke(): Flow<List<Participation>> = submissions.observeParticipations()
}

class RefreshParticipationsUseCase(private val submissions: SubmissionRepository) {
    suspend operator fun invoke(): AppResult<Unit> = submissions.refreshParticipations()
}

class HasParticipatedUseCase(private val submissions: SubmissionRepository) {
    suspend operator fun invoke(studyId: String): Boolean = submissions.hasParticipated(studyId)
}

class FetchStudyResponsesUseCase(private val submissions: SubmissionRepository) {
    suspend operator fun invoke(studyId: String): AppResult<List<StudyResponse>> =
        submissions.fetchResponses(studyId)
}

class GetInterviewSlotsUseCase(private val interviews: InterviewRepository) {
    suspend operator fun invoke(studyId: String): AppResult<List<InterviewSlot>> = interviews.slots(studyId)
}

class GetBookedInterviewSlotsUseCase(private val interviews: InterviewRepository) {
    suspend operator fun invoke(userId: String): AppResult<List<InterviewSlot>> = interviews.bookedSlots(userId)
}

class DeleteInterviewSlotUseCase(private val interviews: InterviewRepository) {
    suspend operator fun invoke(slotId: String): AppResult<Unit> = interviews.delete(slotId)
}

class ObserveSettingsUseCase(private val settings: SettingsRepository) {
    operator fun invoke(): Flow<AppSettings> = settings.settings
}

class UpdateSettingsUseCase(private val settings: SettingsRepository) {
    suspend operator fun invoke(value: AppSettings) = settings.update(value)
}

class ShareResearchSummaryUseCase(private val textSharer: TextSharer) {
    val actionLabel: String get() = textSharer.actionLabel
    operator fun invoke(title: String, text: String): String = textSharer.share(title, text)
}
