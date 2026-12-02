
# SIT Research HUB Test Cases and Results

## 1. Week 2 Manual Test Cases

| ID | Test Scenario | Expected Result |
| --- | --- | --- |
| TC-001 | Complete profile setup with program, year level, and consent. | Home screen opens. |
| TC-002 | Select Continue with missing profile data or consent. | Validation message appears. |
| TC-003 | Open research feed after profile setup. | Available research studies appear. |
| TC-004 | Search using a study title or description keyword. | Matching study cards appear. |
| TC-005 | Select Qualitative filter. | Only qualitative studies appear. |
| TC-006 | Select Quantitative filter. | Only quantitative studies appear. |
| TC-007 | Select All filter. | All available studies appear. |
| TC-008 | Enable Eligible-only using BSIT and 2nd Year. | Eligible studies appear, including the restricted study. |
| TC-009 | Enable Eligible-only using BSCS and 2nd Year. | The BSIT-restricted study does not appear. |
| TC-010 | Open a study from the feed. | Correct details for the selected study appear. |
| TC-011 | Select Back from the detail screen. | Home screen opens. |
| TC-012 | Change Light theme to Dark. | Dark theme applies. |
| TC-013 | Change Dark theme to Light. | Light theme applies. |
| TC-014 | Select Research Title A to Z sorting. | Study cards appear in alphabetical title order. |
| TC-015 | Select Newest to Oldest sorting. | Study cards appear from newest to oldest. |
| TC-016 | Select Your Researches from bottom navigation. | Your Researches screen opens. |
| TC-017 | Select Privacy Policy. | Privacy Policy content opens. |
| TC-018 | Select About Research Hub. | App information opens. |
| TC-019 | Restart app after profile setup. | Selected program and year level remain saved. |
| TC-020 | Select Submit from a research detail screen. | Research response form opens or the application displays the appropriate validation message. |
| TC-021 | Select Choose Schedule. | Available interview schedules appear. |
| TC-022 | View Your Researches label in bottom navigation. | Label remains centered below the icon. |
| TC-023 | Sign in with a university Google account without an app account. | App shows an error directing the user to Sign Up. |
| TC-024 | Sign up with a new university Google account. | Google Sign Up succeeds and Profile Setup opens. |
| TC-025 | Complete Profile Setup with program and year level. | Home screen opens. |
| TC-026 | Sign out from a signed-in account. | App returns to the authentication screen. |
| TC-027 | Sign up again using an existing university Google account. | App shows an account-already-exists error and directs the user to Sign In. |

## 2. Week 2 Test Execution Record

| Test ID | Actual Result | Status | Bug ID |
| --- | --- | --- | --- |
| TC-001 | Home screen opened after selecting a program, year level, and consent. | Pass | |
| TC-002 | Validation message appeared. Profile setup screen remained open. | Pass | |
| TC-003 | Research feed opened and displayed two sample studies. | Pass | |
| TC-004 | Search displayed study cards matching entered keywords. | Pass | |
| TC-005 | Qualitative filter displayed only qualitative study cards. | Pass | |
| TC-006 | Quantitative filter displayed only quantitative study cards. | Pass | |
| TC-007 | All filter displayed available qualitative and quantitative studies. | Pass | |
| TC-008 | Eligible-only filter displayed unrestricted studies and the BSIT-restricted study. | Pass | |
| TC-009 | Eligible-only filter hid the BSIT-restricted study for a BSCS profile. | Pass | |
| TC-010 | Placeholder data appeared instead of the selected study data. | Fail | BUG-001 |
| TC-011 | Back button returned the user to the Home screen. | Pass | |
| TC-012 | Dark colors applied after selecting Dark theme. | Pass | |
| TC-013 | Light colors applied after selecting Light theme. | Pass | |
| TC-014 | Study cards appeared in alphabetical title order. | Pass | |
| TC-015 | Study cards appeared from newest to oldest. | Pass | |
| TC-016 | Your Researches navigation had no action. | Blocked | BUG-004 |
| TC-017 | Privacy Policy row had no action. | Blocked | BUG-005 |
| TC-018 | About Research Hub row had no action. | Blocked | BUG-005 |
| TC-019 | Profile selections reset after app restart. | Fail | BUG-006 |
| TC-020 | Submit button had no action. | Blocked | BUG-002 |
| TC-021 | Choose Schedule button had no action. | Blocked | BUG-003 |
| TC-022 | Your Researches label wrapped with uneven alignment. | Fail | BUG-007 |
| TC-023 | App displayed an error directing a new user to Sign Up. | Pass | |
| TC-024 | Google Sign Up succeeded and opened Profile Setup. | Pass | |
| TC-025 | Home screen opened after program and year-level setup. | Pass | |
| TC-026 | Sign Out returned the user to the authentication screen. | Pass | |
| TC-027 | App displayed an account-already-exists error and directed the user to Sign In. | Pass | |

## 3. Manual Testing Summary

| Status | Number of Tests |
| --- | ---: |
| Pass | 19 |
| Fail | 3 |
| Blocked | 5 |
| Not Tested | 0 |
| Total | 27 |

Failed and blocked cases require developer review and retesting after the corresponding fixes.

## 4. Status Definitions

| Status | Meaning |
| --- | --- |
| Pass | Actual result matches the expected result. |
| Fail | Actual result differs from the expected result. |
| Blocked | Testing cannot continue because of a missing feature, crash, setup issue, or dependency. |
| Not Tested | Test has not started. |

## 5. Automated Test Record

Automated tests verify shared Kotlin business logic and use cases.

The project contains eight shared test suites. They contain 86 `commonTest` cases. The JVM task also runs four JVM-only cases, for 90 tests in total.

| No. | Automated Test Suite | Result |
| --- | --- | --- |
| AT-001 | FilterStudiesUseCaseTest | Pass |
| AT-002 | CheckEligibilityUseCaseTest | Pass |
| AT-003 | ValidateStudyUseCaseTest | Pass |
| AT-004 | ComputeResultsUseCaseTest | Pass |
| AT-005 | ChooseInterviewSlotUseCaseTest | Pass |
| AT-006 | CreateInterviewSlotUseCaseTest | Retest Required |
| AT-007 | SubmitResponseUseCaseTest | Pass |
| AT-008 | ValidateAnswersUseCaseTest | Pass |

### Automated Test Execution

Command used:

```powershell
.\gradlew.bat :shared:jvmTest
```

Actual Result:

The last full JVM run completed 90 tests and reported three failures in `CreateInterviewSlotUseCaseTest`. The affected tests used an old interview date and time format. Their inputs were updated to match the current feature rule: `MM-DD-YYYY` and `hh:mm AM/PM`.

Run the command again after the correction, then replace `Retest Required` with `Pass` when the output reports zero failures.

The automated tests cover:

- Research study filtering and sorting.
- Student eligibility checking.
- Research study validation.
- Research result calculations.
- Interview slot selection.
- Interview slot creation.
- Research response submission.
- Research answer validation.

Automated testing covers shared business logic. Separate manual testing is still required for mobile screens, navigation, and backend integration.

## 6. Retesting Record

Failed and blocked test cases must be retested after developers report their fixes.

| Test ID | Original Bug ID | Retest Result | Retest Status |
| --- | --- | --- | --- |
| TC-010 | BUG-001 | Pending retest | Not Tested |
| TC-016 | BUG-004 | Pending retest | Not Tested |
| TC-017 | BUG-005 | Pending retest | Not Tested |
| TC-018 | BUG-005 | Pending retest | Not Tested |
| TC-019 | BUG-006 | Pending retest | Not Tested |
| TC-020 | BUG-002 | Pending retest | Not Tested |
| TC-021 | BUG-003 | Pending retest | Not Tested |
| TC-022 | BUG-007 | Pending retest | Not Tested |

