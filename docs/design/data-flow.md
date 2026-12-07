# SIT Research Hub Data Flow

## Browse and Filter Research

`StudyApi` requests published studies from Supabase through `RestClient`. `StudyRepositoryImpl` safely handles the API result, maps DTOs to entities, and stores them in Room. `StudyDao.observeAll()` emits cached rows as a `Flow`; the repository maps them to domain models. `HomeViewModel` combines this flow with filter state, profile, and saved settings, then calls `FilterStudiesUseCase`. `HomeScreen` collects the resulting `StateFlow` and displays matching studies. When the refresh request fails, the local Room flow remains available to the screen.

## Submit a Response

`StudyDetailScreen` sends the study ID and user/profile context to `StudyDetailViewModel`. The ViewModel calls study, eligibility, and participation use cases to load the study and its access state. On submission, `SubmitResponseUseCase` checks ownership, eligibility, answer validity, and duplicate-submission rules before calling the `SubmissionRepository` contract. `SubmissionRepositoryImpl` sends the request to the API and updates the local participation cache. `MyResponsesViewModel` observes that cache and exposes it to the participation-history screen.

## Publish Research and Interview Slots

`AddResearchScreen` builds a domain `Study` and schedule list, then asks `AddResearchViewModel` to validate and save them. The ViewModel calls `SaveStudyUseCase`, which validates and asks the `StudyRepository` contract to save or publish the study. Qualitative publication includes its interview schedules. `StudyDetailViewModel` loads slots, creates or deletes them through use cases, and calls `ChooseInterviewSlotUseCase` to check ownership, eligibility, availability, and duplicate booking before the repository books a slot. `ResearchSummaryViewModel` loads the study, interview bookings, or questionnaire results and exposes state for its screen.

## Authentication and Profile

Platform sign-in obtains a Google ID token and passes it to `AuthViewModel`. `AuthRepositoryImpl` exchanges the token with the auth service and persists the session in platform preferences. For a new profile, `ProfileSetupScreen` uses program/year options from the domain `Programs` model and submits a `StudentProfile` through `AuthViewModel`. After persistence, the signed-in state supplies that profile to navigation and the home filter flow.

## Local Persistence and Settings

Room stores cached studies and participation history. DataStore or platform preferences store session/profile data and user settings, depending on the platform implementation. `SettingsRepository` exposes a flow consumed by `SettingsViewModel`; theme and sorting preferences feed the Compose theme and home filtering.

## Layer Boundary Note

Feature screens collect state from presentation ViewModels and send user actions to those ViewModels. ViewModels depend on use cases; use cases depend on domain repository contracts; data implementations hide Supabase, Room, and preferences details. Koin assembles these bindings in the composition root. See [architecture.md](architecture.md) for the project structure and course-module mapping.

