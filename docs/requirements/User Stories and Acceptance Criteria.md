**User Stories and Acceptance Criteria**

**US-01: Create and Publish Studies**

| Field | Details |
| :---- | :---- |
| **Story ID** | US-01 |
| **User Story** | As a researcher, I want to create and publish studies so that I can collect data from respondents. |
| **AC-01** | Given I am logged in as a researcher, when I select Create a Study, then the app opens the study creation screen. |
| **AC-02** | Given I am creating a study, when I enter its title, description, and other required details, then the app allows me to save it. |
| **AC-03** | Given my study contains all required information, when I select Publish, then it becomes visible to eligible respondents. |

**US-02: Add Different Question Types**

| Field | Details |
| :---- | :---- |
| **Story ID** | US-02 |
| **User Story** | As a researcher, I want to add different question types to quantitative studies so that I can collect different kinds of data. |
| **AC-01** | Given I am creating a quantitative study, when I select Add Question, then the app displays the available question types. |
| **AC-02** | Given I select a question type, when I create a question, then the app provides the appropriate input field for that question. |
| **AC-03** | Given I have added questions to my study, when I save it, then the questions are saved with their corresponding types and answer options. |

**US-03: Browse Available Research Studies**

| Field | Details |
| :---- | :---- |
| **Story ID** | US-03 |
| **User Story** | As a respondent, I want to browse available studies so that I can find opportunities to participate in academic research. |
| **AC-01** | Given I am logged in, when I open the Home screen, then the app displays published studies. |
| **AC-02** | Given studies are displayed, when I view one, then I can see its title, description, researcher, and respondent requirements. |

**US-04: Filter Studies by Eligibility**

| Field | Details |
| :---- | :---- |
| **Story ID** | US-04 |
| **User Story** | As a respondent, I want to filter studies based on my qualifications so that I can find studies I am eligible to participate in. |
| **AC-01** | Given the study list is displayed, when I select an eligibility filter, then the app displays studies matching the selected qualifications. |
| **AC-02** | Given a study has specific respondent requirements, when my qualifications do not meet those requirements, then the app identifies that I am not eligible to participate. |
| **AC-03** | Given I change or clear my selected filters, when a filter is updated, then the displayed studies reflect my selection. |

**US-05: Calculate Quantitative Responses Automatically**

| Field | Details |
| :---- | :---- |
| **Story ID** | US-05 |
| **User Story** | As a researcher, I want the system to automatically calculate quantitative responses so that I can analyze the collected data more efficiently. |
| **AC-01** | Given respondents have submitted answers to a study, when I open its summary, then the app displays the total number of responses received. |
| **AC-02** | Given a question contains quantitative answers, when I view its results, then the app automatically calculates the frequency and percentage of each answer. |
| **AC-03** | Given a study receives additional responses, when its results are updated, then the app recalculates the displayed statistics based on the new responses. |

**US-06: Prevent Researchers from Answering Their Own Studies**

| Field | Details |
| :---- | :---- |
| **Story ID** | US-06 |
| **User Story** | As a researcher, I want the system to prevent me from answering my own studies so that the collected data remains valid. |
| **AC-01** | Given I created a study, when I open it using my account, then the app does not allow me to submit a response. |
| **AC-02** | Given I open a study created by another researcher, when I meet its eligibility requirements, then the app allows me to participate. |
| **AC-03** | Given I attempt to access my own study as a respondent, when the app checks my account against the study owner, then the app explains that I cannot answer it. |

**US-07: Submit Anonymous Responses**

| Field | Details |
| :---- | :---- |
| **Story ID** | US-07 |
| **User Story** | As a respondent, I want to submit anonymous responses when permitted so that my identity remains protected. |
| **AC-01** | Given a study allows anonymous participation, when I open it, then the app indicates that anonymous responses are accepted. |
| **AC-02** | Given I submit an anonymous response, when the app saves my answers, then my name and other directly identifying information are not displayed to the researcher alongside my submitted answers. |
| **AC-03** | Given a study does not allow anonymous participation, when I open it, then the app informs me that my participation is not anonymous before submission. |

**US-08: Schedule Qualitative Research Interviews**

| Field | Details |
| :---- | :---- |
| **Story ID** | US-08 |
| **User Story** | As a researcher, I want to create and manage interview schedules so that I can arrange interviews for qualitative data collection. |
| **AC-01** | Given I am managing a study, when I select Schedule Interview, then the app opens an interview scheduling screen. |
| **AC-02** | Given I am creating an interview schedule, when I enter the interview date, time, and other necessary details, then the app allows me to save the schedule. |
| **AC-03** | Given an interview schedule has been created, when the schedule is saved, then respondents of that study can view the interview details and choose an available schedule. |

**US-09: Sign In with a University Account**

| Field | Details |
| :---- | :---- |
| **Story ID** | US-09 |
| **User Story** | As a user, I want to sign in with my university Google account so that I can access the app securely without creating a separate password. |
| **AC-01** | Given that I open the app, when I select Sign in with my University account, then the app starts the Google sign-in process. |
| **AC-02** | Given I sign in for the first time, when sign-in succeeds, then the app asks me to select my academic program and year level and to agree to the privacy policy and data collection terms before I continue to the home page. |
| **AC-03** | Given I attempt to sign in with an account that is not a university account, when the sign-in fails, then the app denies access and displays a clear error message. |
| **AC-04** | Given I am signed in, when I select Sign Out on the My Account screen, then the app ends my session and returns me to the sign-in screen. |

**US-10: Use One Account for Both Roles**

| Field | Details |
| :---- | :---- |
| **Story ID** | US-10 |
| **User Story** | As a user, I want to act as both a researcher and a respondent using one account so that I can create studies and participate in others without switching accounts. |
| **AC-01** | Given I am signed in, when I open the Home screen, then I can browse and answer studies as a respondent. |
| **AC-02** | Given I am signed in, when I open My Studies, then I can create and manage my own studies as a researcher. |
| **AC-03** | Given I use both functions, when I move between screens, then the app does not require me to sign in again. |

**US-11: Prevent Duplicate Submissions**

| Field | Details |
| :---- | :---- |
| **Story ID** | US-11 |
| **User Story** | As a researcher, I want the system to prevent duplicate submissions when a study allows only one response per respondent so that each respondent is counted once. |
| **AC-01** | Given a study allows only one response per respondent, when a respondent who has not yet responded submits answers, then the app accepts and counts the response once. |
| **AC-02** | Given a study allows only one response per respondent, when a respondent who has already responded opens the study, then the app does not allow another submission. |
| **AC-03** | Given a respondent attempts to submit a duplicate response, when the app detects the earlier submission, then the app displays a message explaining that the study has already been answered. |

**US-12: View Participation History**

| Field | Details |
| :---- | :---- |
| **Story ID** | US-12 |
| **User Story** | As a respondent, I want to view my previous study participation so that I can keep track of the studies I have answered. |
| **AC-01** | Given I am logged in, when I open My Responses on the My Account screen, then the app displays the studies I have participated in. |
| **AC-02** | Given I have not participated in any study, when I open My Responses, then the app displays a message explaining that there is no participation history yet. |
| **AC-03** | Given my participation history is displayed, when I select a study, then I can see its title and researcher. |

**US-13: Answer and Submit Study Responses**

| Field | Details |
| :---- | :---- |
| **Story ID** | US-13 |
| **User Story** | As a respondent, I want to answer a study's questions and submit my responses so that I can contribute to the research. |
| **AC-01** | Given I am eligible for a published study, when I open it and choose to participate, then the app displays its questions with the appropriate input field for each question type. |
| **AC-02** | Given I have answered all required questions, when I select Submit, then the app saves my responses and confirms the submission. |
| **AC-03** | Given I have left a required question unanswered or entered invalid input, when I select Submit, then the app displays a clear error message and does not submit my responses. |

