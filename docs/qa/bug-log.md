
# SIT Research Hub Bug Log

## Purpose

The bug log records errors and unexpected behavior found during application testing. The QA member uses this tracker to report defects to developers and monitor their fixes.

## Week 2 Bug Tracking Record

| Bug ID | Test ID | Bug Title | Severity | Status | Assigned To |
|---|---|---|---|---|---|
| BUG-001 | TC-010 | Research detail screen does not show selected study data | High | Closed | Dedicated Developer |
| BUG-002 | TC-020 | Submit button has no action | High | Closed | Dedicated Developer |
| BUG-003 | TC-021 | Choose Schedule button has no action | Medium | Closed | Dedicated Developer |
| BUG-004 | TC-016 | Your Researches navigation has no action | Medium | Closed | Dedicated Developer |
| BUG-005 | TC-017, TC-018 | Privacy Policy and About Research Hub rows have no action | Medium | Closed | Dedicated Developer |
| BUG-006 | TC-019 | Profile setup selections do not persist after app restart | Medium | Closed | Dedicated Developer |
| BUG-007 | TC-022 | Your Researches navigation label is not centered | Low | Closed | BA Developer |

## Bug Report Format

| Field | Details |
|---|---|
| Bug ID | Unique defect identifier. |
| Bug Title | Short description of the defect. |
| Date Reported | Date QA found the defect. |
| Related Test Case | Test case connected to the defect. |
| Feature | Affected app feature. |
| Steps to Reproduce | Actions needed to repeat the defect. |
| Expected Result | Intended app behavior. |
| Actual Result | Behavior observed during testing. |
| Severity | Critical, High, Medium, or Low. |
| Status | Open, In Progress, Fixed, Retest, Closed, or Reopened. |
| Assigned Developer | Group member handling the fix. |
| Fix Description | Description of the completed fix. |
| Retest Result | Pass or Fail after QA retesting. |

## Bug Details

### BUG-001: Research Detail Data

| Field | Details |
|---|---|
| Date Reported | November 13, 2026 |
| Related Test Case | TC-010 |
| Feature | Research Feed and Study Details |
| Steps to Reproduce | 1. Open Home. 2. Select any study card. |
| Expected Result | The detail screen displays data from the selected study. |
| Actual Result | The detail screen used hardcoded study ID 1 and placeholder labels. |
| Severity | High |
| Status | Closed |
| Assigned Developer | Dedicated Developer |
| Fix Description | The developer fixed the research detail screen. The selected study data now displays correctly. |
| Retest Result | Pass |

### BUG-002: Submit Button

| Field | Details |
|---|---|
| Date Reported | November 13, 2026 |
| Related Test Case | TC-020 |
| Feature | Research Detail |
| Steps to Reproduce | 1. Open a study. 2. Select Submit. |
| Expected Result | The submission process starts, or the app displays validation or confirmation. |
| Actual Result | The Submit button produced no action. |
| Severity | High |
| Status | Closed |
| Assigned Developer | Dedicated Developer |
| Fix Description | The developer fixed the Submit button. The submission process now works correctly. |
| Retest Result | Pass |

### BUG-003: Choose Schedule Button

| Field | Details |
|---|---|
| Date Reported | November 13, 2026 |
| Related Test Case | TC-021 |
| Feature | Interview Schedule |
| Steps to Reproduce | 1. Open a study detail screen. 2. Select Choose Schedule. |
| Expected Result | Available interview schedules appear. |
| Actual Result | The Choose Schedule button produced no action. |
| Severity | Medium |
| Status | Closed |
| Assigned Developer | Dedicated Developer |
| Fix Description | The developer fixed the Choose Schedule button. Available interview schedules now appear. |
| Retest Result | Pass |

### BUG-004: Your Researches Navigation

| Field | Details |
|---|---|
| Date Reported | November 13, 2026 |
| Related Test Case | TC-016 |
| Feature | Bottom Navigation |
| Steps to Reproduce | 1. Open Home. 2. Select Your Researches. |
| Expected Result | The Your Researches screen opens. |
| Actual Result | Selecting Your Researches produced no screen change. |
| Severity | Medium |
| Status | Closed |
| Assigned Developer | Dedicated Developer |
| Fix Description | The developer fixed the Your Researches navigation. The screen now opens correctly. |
| Retest Result | Pass |

### BUG-005: Information Rows

| Field | Details |
|---|---|
| Date Reported | November 13, 2026 |
| Related Test Cases | TC-017 and TC-018 |
| Feature | Settings |
| Steps to Reproduce | 1. Open Settings. 2. Select Privacy Policy or About Research Hub. |
| Expected Result | The selected information page opens. |
| Actual Result | Both rows produced no screen change. |
| Severity | Medium |
| Status | Closed |
| Assigned Developer | Dedicated Developer |
| Fix Description | The developer fixed both information rows. The Privacy Policy and About Research Hub pages now open correctly. |
| Retest Result | Pass |

### BUG-006: Profile Setup Persistence

| Field | Details |
|---|---|
| Date Reported | November 13, 2026 |
| Related Test Case | TC-019 |
| Feature | Profile Setup |
| Steps to Reproduce | 1. Complete profile setup. 2. Close the app. 3. Open the app again. |
| Expected Result | Program and year-level selections remain saved. |
| Actual Result | Program and year-level selections reset after app restart. |
| Severity | Medium |
| Status | Closed |
| Assigned Developer | Dedicated Developer |
| Fix Description | The developer fixed profile data persistence. Program and year-level selections now remain saved after restarting the app. |
| Retest Result | Pass |

### BUG-007: Your Researches Label Alignment

| Field | Details |
|---|---|
| Date Reported | November 13, 2026 |
| Related Test Case | TC-022 |
| Feature | Bottom Navigation |
| Steps to Reproduce | 1. Open Home. 2. View the Your Researches navigation label. |
| Expected Result | The label stays centered below its icon. |
| Actual Result | The label wrapped into two lines with uneven alignment. |
| Severity | Low |
| Status | Closed |
| Assigned Developer | BA Developer |
| Fix Description | The BA Developer fixed the navigation label alignment. The label now displays correctly below its icon. |
| Retest Result | Pass |

## Bug Tracking Summary

| Category | Total |
|---|---:|
| Total Bugs Reported | 7 |
| Fixed and Verified | 7 |
| Closed Bugs | 7 |
| Open Bugs | 0 |
| Failed Retests | 0 |

All seven reported bugs were fixed by the development team and verified by QA. All retests passed, and no open bugs remain.

## Severity Classification

| Severity | Description |
|---|---|
| Critical | App crash, serious data loss, or privacy breach. |
| High | A main application feature fails. |
| Medium | A feature works incorrectly or lacks an expected action. |
| Low | A minor visual or usability issue. |

## Bug Status

| Status | Meaning |
|---|---|
| Open | QA reported the defect. |
| In Progress | Developer is working on the fix. |
| Fixed | Developer completed the fix. |
| Retest | QA needs to verify the fix. |
| Closed | QA verified the fix successfully. |
| Reopened | The defect remains after retesting. |
