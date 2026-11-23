
# SIT Research HUB Test Plan

## 1. Introduction

SIT Research HUB is a mobile application designed to help University of Baguio School of Information Technology students create, publish, and participate in academic research studies.

The application allows users to create research forms, add questions, collect responses, and view research results. Users can also browse published studies and check whether they meet the eligibility requirements.

This test plan defines the scope, procedures, methods, and schedule for testing SIT Research HUB throughout its four-week development period.

## 2. Objectives

The QA team aims to:

- Verify that application features work according to project requirements.
- Identify errors and unexpected behavior during development.
- Check whether research forms save and publish correctly.
- Verify the handling of research questions and submitted answers.
- Ensure anonymous responses protect respondent identities.
- Verify the accuracy of response counts and computed results.
- Check application usability and navigation.
- Conduct user testing with SIT students and collect feedback.
- Verify reported fixes through retesting.
- Evaluate the application's overall quality before submission.

## 3. Scope of Testing

| Feature | Testing Coverage |
| --- | --- |
| Account Management | Google sign-in, profile setup for program and year level, and logout. One account supports both researcher and respondent activities. |
| Research Management | Create, edit, save, publish, and view research studies. |
| Question Builder | Create multiple-choice, checkbox, short-answer, paragraph, and rating-scale questions. |
| Research Feed | Search, filter, sort, and view published studies. |
| Eligibility Filtering | Display studies based on respondent program and year level requirements. |
| Response Submission | Answer research questions, validate answers, and submit responses. |
| Research Ownership | Prevent users from answering their own research studies. |
| Anonymous Responses | Protect respondent identities in anonymous studies. |
| Duplicate Prevention | Prevent repeated submissions when the study restricts respondents to one response. |
| Research Results | Check response counts, frequencies, percentages, and computed results. |
| Interview Scheduling | Create interview schedules, view available slots, and select an available schedule. |
| Participation History | View previous research participation. |
| Settings | Check dark theme, light theme, and sorting preferences. |
| Usability and Navigation | Check screen navigation, layout, readability, and ease of use. |
| Security | Check account access, research records, response privacy, and data protection. |
| Error Handling | Check how the application handles invalid input, failed requests, and other errors. |

## 4. Testing Methods

| Testing Method | Description |
| --- | --- |
| Functional Testing | Verify whether application features work according to requirements. |
| Manual Testing | Perform application actions manually and compare actual results with expected results. |
| Validation Testing | Check how the application handles missing, incorrect, or invalid input. |
| Integration Testing | Check communication between application components and Supabase services, including authentication, API requests, and database access. |
| Automated Testing | Run Kotlin test scripts to verify shared business logic and use cases. |
| User Acceptance Testing | Ask SIT students to use the application and provide feedback about its features and usability. |
| Regression Testing | Retest previously working features after developers make changes. |

## 5. Testing Environment

| Component | Environment |
| --- | --- |
| IDE | IntelliJ IDEA |
| Framework | Kotlin Multiplatform |
| UI Framework | Compose Multiplatform |
| Primary Platform | Android |
| Testing Device | Android emulator or physical Android device |
| Backend Service | Supabase authentication, API, and database services |
| Local Storage | Room and DataStore |
| Test Data | Sample accounts, research studies, questions, and responses |
| Internet Connection | Stable connection and simulated connection failure |
| Automated Testing | Kotlin Test and Kotlin Coroutines Test |

## 6. Testing Schedule

| Week | Testing Activities | Expected Output |
| --- | --- | --- |
| Week 1 | Prepare the test plan, test cases, bug log, and testing procedures. | Initial QA documents |
| Week 2 | Test account management, research creation, question builder, and navigation. | Initial test results and bug reports |
| Week 3 | Test response submission, eligibility, anonymity, interview scheduling, statistics, and backend integration. | Updated test results and automated test records |
| Week 4 | Conduct user testing, retest reported fixes, and evaluate application quality. | User-testing report and final quality summary |

## 7. QA Responsibilities

The QA member is responsible for:

- Preparing and maintaining the test plan.
- Creating test cases based on project requirements.
- Performing manual and automated testing.
- Recording actual test results.
- Identifying and reporting application defects.
- Coordinating with developers regarding reported issues.
- Retesting resolved defects.
- Organizing user testing with SIT student participants.
- Obtaining participant consent before user testing.
- Protecting participant information in accordance with the Data Privacy Act of 2012 (RA 10173).
- Preparing the final quality summary.

## 8. Test Completion Criteria

Testing is considered complete when:

- All planned test cases have recorded results.
- Automated shared-logic tests pass.
- Reported defects have documented statuses.
- Fixed defects have undergone retesting.
- User-testing feedback has been documented.
- Remaining issues and limitations are disclosed in the final quality summary.
