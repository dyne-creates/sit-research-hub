# SIT Research Hub Architecture

## Project Structure

The project uses Kotlin Multiplatform with shared application code in `shared/src/commonMain`. Android, iOS, and desktop entry points provide platform-specific setup and services. Compose Multiplatform renders the shared screens.

## Responsibilities

| Area | Responsibility | Examples |
| --- | --- | --- |
| UI | Compose screens and reusable components; renders the app theme and user actions. | `ui/screens`, `ui/components`, `ui/theme` |
| Presentation | Screen state, actions, and coordination between UI and domain through use cases. | `presentation/auth`, `presentation/home`, `presentation/account`, `presentation/research`, `presentation/study`, `presentation/settings` |
| Domain | App models, repository contracts, and business rules that can be tested without a platform. | `domain/model`, `domain/repository`, `domain/usecase` |
| Data | Implements repository contracts, calls Supabase REST/auth APIs, maps DTOs, and persists selected data locally. | `data/repository`, `data/remote`, `data/local`, `data/mapper` |
| Platform | Supplies platform HTTP clients, storage/database builders, and sign-in token providers. | `androidMain`, `iosMain`, `jvmMain`, Android and desktop app entry points |

Koin bindings in `di/AppModule.kt` assemble the shared services and repositories. The UI theme reads the saved theme setting through `SettingsViewModel` and `ResearchHubTheme` applies the shared Material color scheme and typography.

## Main Data Path

The research feed is the clearest end-to-end example:

1. `StudyRepositoryImpl` reads cached studies from Room and refreshes them through `StudyApi` and `RestClient`.
2. DTOs are mapped into domain `Study` models.
3. `HomeViewModel` combines the study flow with settings, filters, and the selected `StudentProfile`; `FilterStudiesUseCase` applies search, type, eligibility, and sorting rules.
4. `HomeScreen` observes `visibleStudies` and renders each result. Selecting a study passes its ID through `AppNavHost` to `StudyDetailScreen`.

Authentication follows `SignInScreen` → `AuthViewModel` → authentication use cases → `AuthRepository` → `AuthRepositoryImpl` and the platform Google token provider. Profile setup now passes a `StudentProfile`; its canonical program/year options and validation rules are in the domain `Programs` model.

Feature screens follow the same state/action boundary: Compose collects a screen ViewModel and sends user actions to it. The ViewModel invokes domain use cases, which depend on repository contracts. Koin binds the contracts to data implementations in `di/AppModule.kt`. `StudyDetailViewModel`, `ResearchSummaryViewModel`, `AddResearchViewModel`, `YourResearchesViewModel`, `MyResponsesViewModel`, and `InterviewSchedulesViewModel` own the corresponding feature operations.

## Architecture Review Note

The feature screens no longer resolve repositories from Compose. Data-source choices remain in `data/repository`; domain use cases see repository interfaces, and presentation ViewModels use cases. `App.kt` remains the composition root for platform-provided Google credentials and retrieves app-level ViewModels through Koin.

## Course Alignment

| Module | Project evidence |
| --- | --- |
| 1 — Kotlin basics | Typed values and immutable `val` declarations throughout `domain/model` and shared code. |
| 2 — Control flow | `when`, conditions, and loops in `domain/usecase` and repository result handling. |
| 3 — Functions and OOP | Data classes and repository interfaces in `domain/model` and `domain/repository`; concrete implementations in `data/repository`. |
| 4 — Null safety, exceptions, collections | Nullable fields, safe calls, `AppResult`, exception types, and collection transformations in `domain` and `data`. |
| 5 — KMP and mobile features | `commonMain`, `androidMain`, `iosMain`, and `jvmMain`; platform contracts use `expect`/`actual`. |
| 6 — Architecture | Domain repository contracts, data implementations, and Koin composition in `di/AppModule.kt`. |
| 7 — State management | Sealed result/auth states and observable `StateFlow` in `domain/model` and `presentation`. |
| 8 — UI and navigation | Compose Multiplatform screens, state collection, and `AppNavHost` in `ui` and `presentation/navigation`. |
| 9 — Networking and persistence | Ktor APIs and serialization under `data/remote`; Room under `data/local`; settings/session preferences through DataStore/platform storage. |

The course handout's standalone examples are reference material; this table points to the project's implementation.
