# SIT Research Hub

A **Kotlin Multiplatform (KMP)** and **Compose Multiplatform** application built for students and researchers of the **University of Baguio – School of Information Technology (SIT)** to create, publish, discover, and participate in academic research studies.

---

## App Description

SIT Research Hub centralizes qualitative and quantitative student research inside the SIT community:

**Terminology:** The app uses **study** for each individual project users create or participate in. **Research** means the broader academic activity; **researcher** names a person who conducts it.

- **University Google Sign-In & Academic Profile:** Restricts access to `@s.ubaguio.edu` accounts and collects each student's academic program (`BSIT`, `BSCS`, `BSCPE`, `ACT-MM`) and year level (`1st Year`–`4th Year`).
- **Study Feed & Eligibility Enforcement:** Browse published studies, search by keyword, filter by type (`All`, `Qualitative`, `Quantitative`), show only studies you are eligible for, and sort (`Newest to Oldest`, `Title A–Z`). Ineligible studies remain visible as restricted cards, while the UI, repository, and Supabase backend prevent participation.
- **Study Creation & Management:**
  - **Qualitative studies:** Publish a study and its interview slots together; manage each slot's date, time, location or meeting link, and optional notes.
  - **Quantitative studies:** Question builder supporting Multiple Choice, Checkbox, Short Answer, Paragraph, and Rating Scale (`3–10`) questions, plus study status controls (`Published` / `Closed`).
- **Participation & Scheduling:** Submit quantitative responses (with validation, duplicate-submission prevention, and anonymous response support), reserve qualitative interview slots, and review your response and interview schedule history in **My Responses** and **Interview Schedules**.
- **Study Summary & Sharing:** View response statistics (frequency counts, percentages, mean, median, written responses), share/copy quantitative summaries across platforms, and view booked qualitative interview cards with participant details, schedule, location, notes, and booking date.
- **Offline Caching & Preferences:** Local Room database caching (`studies`, `participations`), DataStore preferences (System/Light/Dark theme and sort order), and clear loading/error states.

---

## Team Roles

| Role | Primary Focus | Repository Deliverables |
| --- | --- | --- |
| **BA / Developer** | SIT student research, requirements, user stories, acceptance criteria, wireframes, UI screens, and navigation | [`docs/requirements/`](./docs/requirements/), [`docs/design/`](./docs/design/), UI screens & navigation |
| **Dedicated Developer** | KMP setup, shared clean architecture, state management, Ktor REST integration, Room/DataStore persistence, and Supabase auth/schema | `shared/` domain & data layers, [`di/`](./shared/src/commonMain/kotlin/compose/project/sit_research_hub/di/), [`supabase/`](./supabase/), `README.md` |
| **QA** | Test plan, manual & integration test cases, bug log, automated `commonTest` unit tests, and SIT user testing | [`docs/qa/`](./docs/qa/), [`shared/src/commonTest/`](./shared/src/commonTest/) |

---

## Architecture & Project Structure

The project uses **Kotlin Multiplatform** with **Compose Multiplatform** UI shared across **Android**, **Desktop (JVM)**, and **iOS**:

```text
sit-research-hub/
├── shared/
│   └── src/
│       ├── commonMain/kotlin/compose/project/sit_research_hub/
│       │   ├── domain/        # Models, repository interfaces, and use cases
│       │   ├── data/          # Ktor APIs, DTOs, mappers, Room DAOs, DataStore
│       │   ├── di/            # Koin modules (AppModule) & expect/actual PlatformModule
│       │   ├── presentation/  # ViewModels, UI state, Compose Navigation (AppNavHost)
│       │   └── ui/            # Shared screens, reusable components, and Theme.kt
│       ├── androidMain/       # Android Room/DataStore paths & Intent-based sharing
│       ├── jvmMain/           # Desktop Room/DataStore paths & Clipboard sharing
│       ├── iosMain/           # iOS Room/DataStore paths, UIActivityViewController & entry
│       └── commonTest/        # Shared unit tests for domain use cases
├── androidApp/                # Android entry point (MainActivity) & Credential Manager Google Sign-In
├── desktopApp/                # Desktop entry point (main.kt) & PKCE browser Google Sign-In
├── iosApp/                    # Xcode project entry point for iOS
├── supabase/                  # PostgreSQL schema, RLS policies, and RPC functions
└── docs/                      # Requirements, design pack, QA package, and ethics/privacy note
```

### Tech Stack
- **Language & Multiplatform:** Kotlin, Kotlin Multiplatform, Compose Multiplatform (Material 3)
- **State & Concurrency:** Kotlin Coroutines, `Flow` / `StateFlow`, Compose Navigation
- **Dependency Injection:** Koin (`AppModule` + `expect`/`actual` `PlatformModule`)
- **Networking & Serialization:** Ktor Client (`OkHttp` on Android/JVM, `Darwin` on iOS) with `ContentNegotiation` (`kotlinx.serialization.json`) and `Logging`
- **Local Persistence:** Room (KMP with SQLite bundled) for structured caching + DataStore Preferences for settings and session storage
- **Backend & Auth:** Supabase (PostgreSQL, Row-Level Security, PostgREST, RPC functions) + Google Sign-In

---

## External Services & Credential Protection

1. **Supabase:** Hosts authentication (`@s.ubaguio.edu` domain enforcement), `profiles`, `studies`, `participations`, `responses`, and `interview_slots` tables with Row-Level Security (RLS) and `security definer` RPCs (`submit_response`, `get_study_detail`, `book_interview_slot`, `publish_qualitative_study`).
2. **Google Sign-In:** Uses Google Credential Manager on Android and browser-based OAuth 2.0 PKCE on Desktop.

**Keeping secrets out of Git:**
- API URLs, keys, and OAuth client IDs are stored only in `local.properties`, which is excluded via `.gitignore`.
- Only [`local.properties.example`](./local.properties.example) (containing empty placeholders) is committed.
- Values are injected at build time into `BuildConfig` for `androidApp` and loaded at runtime from `local.properties` / environment variables in `desktopApp`.

---

## Setup Instructions (Clean Checkout)

### Prerequisites
- **JDK 11+** (recommended: JetBrains Runtime bundled with IntelliJ IDEA / Android Studio)
- **Android Studio** or **IntelliJ IDEA** (with the Kotlin Multiplatform plugin)
- **Android SDK** & an **Android Virtual Device (AVD)** or physical Android device (for Android runs)
- **Xcode on macOS** (only if building/running the iOS target)
- A **Supabase** project with Google OAuth configured

### 1. Configure Local Credentials
Copy [`local.properties.example`](./local.properties.example) to `local.properties` in the project root and fill in your values:

```properties
SUPABASE_URL=https://<your-project-ref>.supabase.co
SUPABASE_ANON_KEY=<your-supabase-anon-key>
GOOGLE_WEB_CLIENT_ID=<your-google-oauth-web-client-id>
ALLOWED_EMAIL_DOMAIN=s.ubaguio.edu
```

> Do **not** commit `local.properties`.

### 2. Initialize the Supabase Database
In your Supabase **SQL Editor**, run the SQL scripts in order:
1. [`supabase/schema.sql`](./supabase/schema.sql) — creates `profiles`, auth triggers for `@s.ubaguio.edu`, and Google sign-up/sign-in RPCs.
2. [`supabase/schema_week3.sql`](./supabase/schema_week3.sql) — creates `studies`, `participations`, `responses`, `interview_slots`, RLS policies, and study/interview RPCs.

---

## Running the Apps

Use the IDE run configurations (`androidApp`, `desktopApp`, `iosApp`) or run via Gradle from the project root:

- **Android (Build Debug APK):**
  - macOS/Linux: `./gradlew :androidApp:assembleDebug`
  - Windows: `.\gradlew.bat :androidApp:assembleDebug`
  - To install and launch on a connected device or running emulator: `./gradlew :androidApp:installDebug` (or click **Run `androidApp`** in Android Studio / IntelliJ IDEA).
- **Desktop (JVM):**
  - Standard run: `./gradlew :desktopApp:run` (Windows: `.\gradlew.bat :desktopApp:run`)
  - Hot reload: `./gradlew :desktopApp:hotRun --auto`
- **iOS (macOS only):**
  - Open [`iosApp/iosApp.xcodeproj`](./iosApp) in Xcode and run on an iOS Simulator or device.

---

## Running Tests

- **Shared JVM / Desktop unit tests:**
  - macOS/Linux: `./gradlew :shared:jvmTest`
  - Windows: `.\gradlew.bat :shared:jvmTest`
- **Android host unit tests:**
  - `./gradlew :shared:testAndroidHostTest`
- **iOS simulator tests (macOS only):**
  - `./gradlew :shared:iosSimulatorArm64Test`

---

## Documentation & Ethics

- **Requirements:** [`docs/requirements/`](./docs/requirements/)
- **Design Pack (Architecture, User Flow, Data Flow):** [`docs/design/`](./docs/design/)
- **QA Package (Test Plan, Test Cases, Bug Log, User Testing):** [`docs/qa/`](./docs/qa/)
