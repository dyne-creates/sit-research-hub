package compose.project.sit_research_hub.di

import compose.project.sit_research_hub.data.remote.AuthApi
import compose.project.sit_research_hub.data.remote.SessionManager
import compose.project.sit_research_hub.data.remote.RestClient
import compose.project.sit_research_hub.data.remote.StudyApi
import compose.project.sit_research_hub.data.remote.SubmissionApi
import compose.project.sit_research_hub.data.remote.InterviewApi
import compose.project.sit_research_hub.data.remote.createHttpClient
import compose.project.sit_research_hub.data.repository.AuthRepositoryImpl
import compose.project.sit_research_hub.data.repository.StudyRepositoryImpl
import compose.project.sit_research_hub.data.repository.SubmissionRepositoryImpl
import compose.project.sit_research_hub.data.repository.InterviewRepositoryImpl
import compose.project.sit_research_hub.data.repository.SettingsRepositoryImpl
import compose.project.sit_research_hub.data.repository.RoomLocalDataCleaner
import compose.project.sit_research_hub.domain.repository.AuthRepository
import compose.project.sit_research_hub.domain.repository.StudyRepository
import compose.project.sit_research_hub.domain.repository.SubmissionRepository
import compose.project.sit_research_hub.domain.repository.InterviewRepository
import compose.project.sit_research_hub.domain.repository.SettingsRepository
import compose.project.sit_research_hub.domain.repository.LocalDataCleaner
import compose.project.sit_research_hub.domain.usecase.*
import compose.project.sit_research_hub.presentation.auth.AuthViewModel
import compose.project.sit_research_hub.presentation.home.HomeViewModel
import compose.project.sit_research_hub.presentation.settings.SettingsViewModel
import compose.project.sit_research_hub.presentation.account.InterviewSchedulesViewModel
import compose.project.sit_research_hub.presentation.account.MyResponsesViewModel
import compose.project.sit_research_hub.presentation.research.AddResearchViewModel
import compose.project.sit_research_hub.presentation.research.ResearchSummaryViewModel
import compose.project.sit_research_hub.presentation.research.YourResearchesViewModel
import compose.project.sit_research_hub.presentation.study.StudyDetailViewModel
import org.koin.core.context.startKoin
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.KoinAppDeclaration
import org.koin.dsl.module

fun appModule(config: AppConfig) = module {
    single { config }
    single { createHttpClient(get()) }
    single { platformPreferences() }
    single { platformTextSharer() }
    single { AuthApi(get()) }
    single { SessionManager(get(), get()) }
    single { RestClient(get(), get()) }
    single { StudyApi(get()) }
    single { SubmissionApi(get()) }
    single { InterviewApi(get()) }
    single<AuthRepository> { AuthRepositoryImpl(get(), get(), get()) }
    single { platformDatabase() }
    single { get<compose.project.sit_research_hub.data.local.AppDatabase>().studyDao() }
    single { get<compose.project.sit_research_hub.data.local.AppDatabase>().participationDao() }
    single { RoomLocalDataCleaner(get(), get()) }
    single<LocalDataCleaner> { get<RoomLocalDataCleaner>() }
    single<StudyRepository> { StudyRepositoryImpl(get(), get(), get()) }
    single<SubmissionRepository> { SubmissionRepositoryImpl(get(), get()) }
    single<InterviewRepository> { InterviewRepositoryImpl(get()) }
    single<SettingsRepository> { SettingsRepositoryImpl(get()) }
    single { CheckEligibilityUseCase() }
    single { FilterStudiesUseCase(get()) }
    single { ValidateAnswersUseCase() }
    single { SubmitResponseUseCase(get(), get(), get()) }
    single { ValidateStudyUseCase() }
    single { CreateInterviewSlotUseCase(get()) }
    single { ChooseInterviewSlotUseCase(get(), get()) }
    single { ComputeResultsUseCase() }
    single { ObserveAuthStateUseCase(get()) }
    single { RestoreSessionUseCase(get()) }
    single { SignInWithGoogleUseCase(get()) }
    single { SignUpWithGoogleUseCase(get()) }
    single { AcceptProfileConsentUseCase(get()) }
    single { SaveStudentProfileUseCase(get()) }
    single { SignOutUseCase(get(), get()) }
    single { ObserveStudiesUseCase(get()) }
    single { RefreshStudiesUseCase(get()) }
    single { GetStudyUseCase(get()) }
    single { GetEligibleStudyUseCase(get()) }
    single { SaveStudyUseCase(get(), get()) }
    single { SetStudyStatusUseCase(get()) }
    single { ObserveParticipationsUseCase(get()) }
    single { RefreshParticipationsUseCase(get()) }
    single { HasParticipatedUseCase(get()) }
    single { FetchStudyResponsesUseCase(get()) }
    single { GetInterviewSlotsUseCase(get()) }
    single { GetBookedInterviewSlotsUseCase(get()) }
    single { DeleteInterviewSlotUseCase(get()) }
    single { ObserveSettingsUseCase(get()) }
    single { UpdateSettingsUseCase(get()) }
    single { ShareResearchSummaryUseCase(get()) }
    viewModel { AuthViewModel(get(), get(), get(), get(), get(), get(), get()) }
    viewModel { HomeViewModel(get(), get(), get(), get(), get()) }
    viewModel { SettingsViewModel(get(), get()) }
    viewModel { AddResearchViewModel(get()) }
    viewModel { YourResearchesViewModel(get(), get(), get()) }
    viewModel { MyResponsesViewModel(get(), get()) }
    viewModel { InterviewSchedulesViewModel(get(), get()) }
    viewModel { ResearchSummaryViewModel(get(), get(), get(), get(), get()) }
    viewModel { StudyDetailViewModel(get(), get(), get(), get(), get(), get(), get(), get()) }
}

fun initKoin(config: AppConfig, appDeclaration: KoinAppDeclaration = {}) = startKoin {
    appDeclaration()
    modules(appModule(config))
}
