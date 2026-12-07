# User flow

This document traces how a student moves through the app, screen by screen. It follows the wireframe (screens S1 to S11). One university account acts as both respondent and researcher, so every student can reach every flow below.

## Screen inventory

| ID | Wireframe screen | Composable | Stories |
| :-- | :-- | :-- | :-- |
| S1 | Sign-in | `SignInScreen` | US-09 |
| S2 | Profile setup | `ProfileSetupScreen` | US-09 AC-02 |
| S3 | Home (Research Studies) | `HomeScreen` | US-03, US-04, US-10 |
| S4 | Study detail, qualitative | `StudyDetailScreen` | US-13, US-08, US-06, US-11 |
| S5 | Study detail, quantitative | `StudyDetailScreen` | US-13, US-07, US-06, US-11 |
| S6 | Your Researches | `YourResearchesScreen` | US-01, US-10 |
| S7 | Research Summary | `ResearchSummaryScreen` | US-05, US-08 |
| S8 | Add research, qualitative | `AddResearchScreen` | US-01, US-08 |
| S9 | Add research, quantitative | `AddResearchScreen` | US-01, US-02, US-07 |
| S10 | My Account | `AccountScreen` | US-09 AC-04, US-12 |
| S11 | Settings | `SettingsScreen` | NFR-06 |
| none | My Responses | `MyResponsesScreen` | US-12 |
| none | Interview Schedules | `InterviewSchedulesScreen` | US-08 |

## 1. Screen map

Home, Your Researches and Settings sit on the bottom bar, so each one reaches the other two in one tap. The profile icon opens My Account. Sign Out returns to the sign-in screen.

```mermaid
flowchart LR
    subgraph tabs["Bottom bar, each tab reaches the others"]
        S3["S3 Home<br/>Research Studies"]
        S6["S6 Your Researches"]
        S11["S11 Settings"]
    end
    S1["S1 Sign-in"] --> S2["S2 Profile setup"]
    S1 --> S3
    S2 --> S3
    S3 --> S45["S4 or S5<br/>Study detail"]
    S3 -->|"profile icon"| S10["S10 My Account"]
    S6 -.->|"profile icon"| S10
    S6 --> S7["S7 Research Summary"]
    S6 --> S89["S8 or S9<br/>Add research"]
    S10 --> MR["My Responses"]
    S10 --> IS["Interview Schedules"]
    S10 --> ED["Edit academic information"]
    S10 -->|"Sign Out"| S1
    classDef planned stroke-dasharray: 5 5,stroke-width:2px
```

## 2. Sign-in and sign-up

There is no separate sign-up screen. The first Google sign-in creates the account, then the student fills in S2. Only `@s.ubaguio.edu` accounts get through (US-09 AC-03).

```mermaid
flowchart TD
    A(["Open app"]) --> B{"Saved session?"}
    B -->|Yes| H["S3 Home"]
    B -->|No| S1["S1 Sign-in<br/>Sign in with University account"]
    S1 --> P{"Platform"}
    P -->|Android| AND["Google account picker sheet"]
    P -->|Desktop| DESK["Browser opens Google sign-in<br/>app shows Waiting and Cancel"]
    AND --> R{"Result"}
    DESK --> R
    R -->|"Cancelled, timed out or failed"| ERR["Error message under the button"]
    ERR --> S1
    R -->|"Account chosen"| D{"Email ends with<br/>@s.ubaguio.edu?"}
    D -->|No| DEN["Access denied<br/>use your university account"]
    DEN --> S1
    D -->|Yes| F{"Profile already saved?"}
    F -->|Yes| H
    F -->|"No, first time"| S2["S2 Profile setup<br/>program, year level,<br/>agree to privacy policy"]
    S2 --> V{"Program, year level<br/>and agreement given?"}
    V -->|No| S2
    V -->|Yes| SAVE["Save profile"]
    SAVE -->|Failed| S2
    SAVE -->|Saved| H
    S2 -->|"Use a different account"| S1
```

The app holds one of four auth states at any time. The screen on display is chosen from this state alone.

```mermaid
stateDiagram-v2
    [*] --> Checking
    Checking --> SignedOut: no saved session or session rejected
    Checking --> NeedsProfile: session saved, no profile
    Checking --> SignedIn: session and profile saved
    SignedOut --> NeedsProfile: Google sign-in ok, no profile yet
    SignedOut --> SignedIn: Google sign-in ok, profile exists
    NeedsProfile --> SignedIn: profile saved
    NeedsProfile --> SignedOut: use a different account
    SignedIn --> SignedOut: Sign Out
```

## 3. Respondent flow: browse and answer

Covers US-03, US-04, US-06, US-07, US-11 and US-13. The access check happens before any question is shown, so a student who cannot answer sees the reason instead of a form.

```mermaid
flowchart TD
    H["S3 Home"] --> L["Find a study"]
    L -->|"Type in search"| LIST
    L -->|"Tap All, Qualitative or Quantitative"| LIST
    L -->|"Tap Eligible for me"| LIST
    LIST{"Any studies match?"}
    LIST -->|No| EMP["Empty state<br/>Clear filters button"]
    EMP --> H
    LIST -->|Yes| OPEN["Tap a study card"]
    OPEN --> ACC{"Can this student answer?"}
    ACC -->|"Own study"| M1["Message: you cannot answer your own research"]
    ACC -->|"Not eligible"| M2["Message: not eligible, with the reason"]
    ACC -->|"Already answered"| M3["Message: you already answered this study"]
    ACC -->|"Study closed"| M4["Message: not accepting responses"]
    ACC -->|Yes| T{"Study type"}
    T -->|Quantitative| S5["S5 Answer the questions<br/>green note when anonymous is allowed"]
    T -->|Qualitative| S4["S4 Read details and<br/>choose an interview schedule"]
    S4 -.-> EM["Enter contact email"]:::planned
    S5 --> SUB["Tap Submit"]
    S4 --> SUB
    EM -.-> SUB
    SUB --> VAL{"Required questions answered<br/>and inputs valid?"}
    VAL -->|No| FIX["Errors shown on the questions<br/>nothing is sent"]
    FIX --> SUB
    VAL -->|Yes| SEND["Send to server"]
    SEND --> RES{"Result"}
    RES -->|Accepted| OK["Confirmation: response submitted"]
    OK --> HIST["Study appears in My Responses"]
    RES -->|"No connection or server error"| NET["Error message, answers kept"]
    NET --> SUB
    RES -->|"Server rule rejected it"| RULE["Own study, duplicate or<br/>not eligible message"]
    classDef planned stroke-dasharray: 5 5,stroke-width:2px
```

Question types shown on S5 (FR-03): multiple choice, checkbox, short answer, paragraph and rating scale.

## 4. Researcher flow: create and publish

Covers US-01, US-02 and US-07. A draft stays hidden from students until it is published.

```mermaid
flowchart TD
    S6["S6 Your Researches"] --> ADD["Tap Add research"]
    ADD --> TY{"Choose type"}
    TY -->|Quantitative| S9["S9 Add research<br/>title, description, requirements,<br/>programs, year levels,<br/>Allow anonymous responses"]
    TY -->|Qualitative| S8["S8 Add research<br/>title, description, requirements,<br/>programs, year levels"]
    S8 -.-> SCH["Set date, time and room<br/>Add another schedule"]:::planned
    S9 --> Q["Add a question<br/>pick type, write text,<br/>add options, mark required"]
    Q --> MORE{"Add another question?"}
    MORE -->|Yes| Q
    MORE -->|No| ACT
    S8 --> ACT
    SCH -.-> ACT
    ACT{"Save draft or Publish?"}
    ACT -->|"Save draft"| V1{"Title and description valid?"}
    ACT -->|Publish| V2{"All fields valid,<br/>questions complete<br/>for quantitative studies?"}
    V1 -->|No| ERR["List of problems shown<br/>form is kept"]
    V2 -->|No| ERR
    ERR --> ACT
    V1 -->|Yes| SAVE["Save to server"]
    V2 -->|Yes| SAVE
    SAVE --> OK{"Saved?"}
    OK -->|No| FAIL["Error message, form is kept"]
    FAIL --> ACT
    OK -->|"Yes, draft"| DR["Draft saved<br/>hidden from students"]
    OK -->|"Yes, published"| PUB["Published<br/>eligible students see it in Home"]
    DR --> S6
    PUB --> S6
    S6 -->|"Publish on a draft"| V2
    S6 -->|"Close study"| CL["Study closed<br/>no new responses"]
    classDef planned stroke-dasharray: 5 5,stroke-width:2px
```

## 5. Researcher flow: results and interviews

Covers US-05 and US-08. Only the study owner can open S7.

```mermaid
flowchart TD
    S6["S6 Your Researches"] -->|View| S7["S7 Research Summary"]
    S7 --> TOT["Total responses<br/>wireframe shows 14 of 30"]
    S7 --> TAB{"Summary or Individual"}
    TAB -->|Summary| CH["Per question: counts, percentages,<br/>mean and median, bars"]
    TAB -.->|Individual| IND["One response at a time"]:::planned
    S7 --> SH["Share or copy the summary"]
    S7 --> AN{"Anonymous study?"}
    AN -->|Yes| NN["No respondent names shown"]
    AN -->|No| NM["Names shown beside written answers"]
    S7 --> QL{"Qualitative study?"}
    QL -->|Yes| SL["Add or remove interview slots<br/>see who booked each one"]
    classDef planned stroke-dasharray: 5 5,stroke-width:2px
```

## 6. Account and settings

```mermaid
flowchart TD
    S10["S10 My Account<br/>name, university email,<br/>program, year level"] --> MR["My Responses"]
    MR --> E{"Any participation yet?"}
    E -->|No| EM["Message: no participation history yet"]
    E -->|Yes| LS["List of studies with title and researcher"]
    S10 --> IS["Interview Schedules"]
    S10 --> ED["Edit program and year level"]
    S10 -->|"Sign Out"| S1["S1 Sign-in"]
    S11["S11 Settings"] --> TH["Theme: Dark, Light or System"]
    S11 --> SO["Sort order<br/>Newest to oldest, Title A to Z"]
    S11 --> PP["Privacy policy dialog"]
    S11 --> AB["About Research Hub dialog"]
    classDef planned stroke-dasharray: 5 5,stroke-width:2px
```

## Rules the flows enforce

| Rule | Where the student sees it | Requirement |
| :-- | :-- | :-- |
| Only university accounts can sign in | S1 error message | FR-01, US-09 AC-03 |
| One account for both roles, no second sign-in | Same session across all tabs | FR-06, US-10 |
| Students see only studies they qualify for | Eligible for me chip, not-eligible message | FR-04, US-04 |
| A researcher cannot answer their own study | Message on the study screen | FR-07, US-06 |
| Anonymous studies hide the respondent | Note on the study screen, no names in results | FR-08, US-07 |
| One response per person when the study says so | Already-answered message | FR-10, US-11 |
| Invalid or missing answers are never sent | Errors on the questions | FR-13, US-13 AC-03, NFR-07 |
