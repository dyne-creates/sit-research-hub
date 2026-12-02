
# SIT Research HUB Automated Testing Report

## 1. Purpose

Automated testing verifies the shared business logic of SIT Research HUB. It checks whether the application's use cases handle valid inputs, invalid inputs, and expected operations correctly.

## 2. Testing Environment

| Field | Details |
|---|---|
| Project | SIT Research HUB |
| Framework | Kotlin Multiplatform |
| Programming Language | Kotlin |
| Testing Framework | Kotlin Test |
| Additional Library | Kotlinx Coroutines Test |
| Shared Test Location | shared/src/commonTest |
| JVM-only Test Location | shared/src/jvmTest |
| Execution Environment | IntelliJ IDEA Terminal |
| Test Command | `.\gradlew.bat :shared:jvmTest` |

## 3. Automated Test Suites

The project contains eight automated test suites under:

`compose.project.sit_research_hub.domain.usecase`

| No. | Test Suite | Number of Tests | Result |
|---|---|---:|---|
| 1 | FilterStudiesUseCaseTest | 11 | Passed |
| 2 | CheckEligibilityUseCaseTest | 12 | Passed |
| 3 | ValidateStudyUseCaseTest | 13 | Passed |
| 4 | ComputeResultsUseCaseTest | 11 | Passed |
| 5 | ChooseInterviewSlotUseCaseTest | 5 | Passed |
| 6 | CreateInterviewSlotUseCaseTest | 7 | Retest Required |
| 7 | SubmitResponseUseCaseTest | 10 | Passed |
| 8 | ValidateAnswersUseCaseTest | 17 | Passed |
| | **Shared-test total** | **86** | **Retest Required** |

## 4. Test Coverage

| Test Suite | Features Tested |
|---|---|
| FilterStudiesUseCaseTest | Research filtering and study selection conditions. |
| CheckEligibilityUseCaseTest | Student eligibility based on study requirements. |
| ValidateStudyUseCaseTest | Study information validation before saving or publishing. |
| ComputeResultsUseCaseTest | Research response counts, frequencies, and percentages. |
| ChooseInterviewSlotUseCaseTest | Interview slot selection and availability checks. |
| CreateInterviewSlotUseCaseTest | Interview slot creation and validation. |
| SubmitResponseUseCaseTest | Research response submission and related conditions. |
| ValidateAnswersUseCaseTest | Required answers and question-specific answer validation. |

## 5. Test Execution

The automated tests were executed using the IntelliJ IDEA terminal.

Command:

```powershell
.\gradlew.bat :shared:jvmTest
```

Actual Result:

The test command runs 86 shared tests and four JVM-only tests, for 90 tests in total.

The last full test run reported three failures in `CreateInterviewSlotUseCaseTest`. The failed tests used the old `YYYY-MM-DD` and 24-hour time format. The current interview-slot feature expects `MM-DD-YYYY` and `hh:mm AM/PM`. The test inputs were corrected. Run the command again and record the final result before marking this suite as Passed.

## 6. Test Summary

| Category | Result |
|---|---:|
| Shared Test Suites | 8 |
| Shared Test Cases | 86 |
| JVM-only Test Cases | 4 |
| Total Test Cases | 90 |
| Execution Status | Retest Required |

## 7. Conclusion

The project contains 86 shared automated tests across eight test suites. The JVM test command also runs four desktop-only tests.

The tests verify research filtering, eligibility checking, study validation, result calculations, interview scheduling, response submission, and answer validation.

Run the test command again after the interview-slot input correction. Manual testing is still needed for user interface behavior, navigation, and external-service integration.
