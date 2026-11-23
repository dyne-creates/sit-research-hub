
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
| Test Location | shared/src/commonTest |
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
| 6 | CreateInterviewSlotUseCaseTest | 6 | Passed |
| 7 | SubmitResponseUseCaseTest | 10 | Passed |
| 8 | ValidateAnswersUseCaseTest | 16 | Passed |
| | **Total** | **84** | **Passed** |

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

The Gradle test execution completed successfully. All eight test suites passed, with a total of 84 successful tests.

## 6. Test Summary

| Category | Result |
|---|---:|
| Total Test Suites | 8 |
| Total Test Cases | 84 |
| Passed | 84 |
| Failed | 0 |
| Execution Status | Successful |

## 7. Conclusion

The automated testing results show that all 84 tests passed across the eight test suites.

The tests verified important shared business logic, including research filtering, eligibility checking, study validation, results computation, interview scheduling, response submission, and answer validation.

These results support the stability of the tested shared logic. Manual testing is still needed to verify user interface behavior, navigation, and integration with external services.
