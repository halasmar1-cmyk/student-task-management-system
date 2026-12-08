# Sprint 1 Plan

**Team:** Code Titans  
**Project:** Student Task Management System  
**Sprint name:** Authentication

## Sprint Information

- **Sprint Number:** 1
- **Duration:** 2 weeks (14 calendar days)
- **Start Date:** 11 December 2026
- **End Date:** 24 December 2026
- **Team Capacity:** 32 focused hours planned across four members (8 hours each). This assumes 5 working hours per member per week × 2 weeks × 4 members × 0.8 focus factor. Availability is subject to team confirmation.
- **Selected scope:** 3 user stories, 9 story points, 12 sub-tasks.

## Sprint Goal

Enable students to register, securely log in and log out of the Android application, using the existing project foundation and SQL Server database through the backend API. Demonstrate a working authentication flow as a foundation for subsequent task management features.

## Selected User Stories

### US01 — User Registration (#6)

**Points:** 5 | **Assigned to:** Ali Abu Hatab (lead), with team support | **Priority:** Must-Have

**Description:** As a new student, I want to create an account so that I can access the student task management system.

**Tasks:**
- [ ] #16 Design Registration Screen — Haythem Alasmar
- [ ] #17 Implement Registration Logic — Ali Abu Hatab
- [ ] #18 Develop Registration API — Mohammad Alfar
- [ ] #19 Test Registration Functionality — Momen Mousa

**Acceptance Criteria:**
- [ ] Given valid registration details, when the student submits the form, then an account is created.
- [ ] Given an empty required field, when the student submits the form, then a validation error is displayed.
- [ ] Given an existing email address, when the student attempts to register with it, then an error is displayed.

### US02 — User Login (#7)

**Points:** 3 | **Assigned to:** Ali Abu Hatab (lead), with team support | **Priority:** Must-Have

**Description:** As a registered student, I want to login securely so that I can access my personal tasks.

**Tasks:**
- [ ] #20 Design Login Screen — Haythem Alasmar
- [ ] #21 Implement Login Logic — Ali Abu Hatab
- [ ] #22 Develop Login API — Mohammad Alfar
- [ ] #23 Test Login and Logout Functionality — Momen Mousa

**Acceptance Criteria:**
- [ ] Given valid credentials, when the student logs in, then access to the account is granted.
- [ ] Given incorrect credentials, when the student attempts to log in, then an error is displayed.
- [ ] Given an empty required field, when the student submits the login form, then a validation error is displayed.

### US03 — User Logout (#8)

**Points:** 1 | **Assigned to:** Ali Abu Hatab (lead), with team support | **Priority:** Must-Have

**Description:** As a logged-in student, I want to logout of my account so that I can prevent unauthorized access to my personal tasks.

**Tasks:**
- [ ] #24 Implement Screen Navigation — Haythem Alasmar
- [ ] #25 Implement Logout and Session Management — Ali Abu Hatab
- [ ] #26 Database Integration and Password Security — Mohammad Alfar
- [ ] #27 Integration Testing and Bug Reporting — Momen Mousa

**Acceptance Criteria:**
- [ ] Given a logged-in student, when logout is selected, then the login screen is displayed.
- [ ] Given a logged-out student, when the back button is pressed, then protected task screens cannot be accessed.
- [ ] Given a logged-out student, when the application is reopened, then login is required.

## Task Assignments and Estimated Work

| Team member | Responsibility | Issues | Planned hours |
|---|---|---|---:|
| Haythem Alasmar | Android UI and navigation | #16, #20, #24 | 8 |
| Ali Abu Hatab | Authentication logic and sessions | #17, #21, #25 | 8 |
| Mohammad Alfar | Backend API, database and password security | #18, #22, #26 | 8 |
| Momen Mousa | Testing, integration and bug reporting | #19, #23, #27 | 8 |
| **Total** | | **12 tasks** | **32** |

## Definition of Done

A story is considered done when:
- [ ] All associated tasks are completed and acceptance criteria are met.
- [ ] Code follows agreed Java and backend coding standards.
- [ ] Passwords are securely hashed on the backend and sensitive credentials are not logged.
- [ ] Unit and integration tests pass; target unit test coverage is at least 70% for sprint code.
- [ ] Code is reviewed by at least one team member and the pull request is approved.
- [ ] Changes are merged into the main branch.
- [ ] The Product Owner manually verifies the completed functionality.
- [ ] No critical bugs remain and relevant documentation is updated.

## Sprint Schedule

| Date | Planned activities |
|---|---|
| 11 Dec | Sprint kickoff; verify Android project setup, database connection and API contract. Start registration. |
| 12–14 Dec | Develop registration UI, logic and API; prepare registration tests. |
| 15–17 Dec | Integrate and test registration; start login UI, logic and API. |
| 18–20 Dec | Integrate login; implement logout, navigation and session management. |
| 21–22 Dec | Complete database/security integration; test all authentication flows. |
| 23 Dec | Fix bugs, review pull requests, update documentation and prepare demo. |
| 24 Dec | Final verification, sprint review and retrospective. |

## Daily Standup Schedule

**Proposed time:** 3:00 PM Palestine time, Monday, Wednesday and Friday during the sprint.  
**Duration:** 15 minutes maximum.  
**Location:** Team online group/call (platform to be confirmed).

Each member answers: What did I complete? What will I work on next? Are there any blockers?

## Sprint Review Plan

**Proposed date/time:** 24 December 2026, 3:00–4:00 PM.  
**Attendees:** Team and instructor (Product Owner), subject to availability.

1. Review sprint goal (5 min).
2. Demonstrate registration, login and logout (30 min).
3. Review incomplete work (5 min).
4. Obtain feedback (15 min).
5. Discuss Sprint 2 priorities (5 min).

## Sprint Retrospective Plan

**Proposed date/time:** 24 December 2026, 4:00–4:45 PM, after the review.  
**Attendees:** Team only.

Discuss what went well, what did not go well, improvements and action items for Sprint 2.

## Risks and Mitigation

| Risk | Mitigation |
|---|---|
| Team member unavailable or connectivity interrupted | Share knowledge, document progress and coordinate backup support. |
| Technical complexity exceeds estimates | Raise blockers early and agree on scope adjustments with the Product Owner. |
| Android/API/database integration issues | Agree on API contracts and integrate early. |
| Competing coursework and limited time | Monitor workload and redistribute tasks when necessary. |
| Authentication security defects | Review password handling and test invalid credentials and session termination. |

## Communication Plan

- **Daily:** Check team messaging, update GitHub issues and move project board cards according to actual progress.
- **Monday/Wednesday/Friday:** 15-minute standup (proposed).
- **As needed:** GitHub issue discussions, pair programming and pull request reviews.
- **Sprint ceremonies:** Kickoff at the start; review and retrospective at the end.

## Success Metrics

- [ ] Sprint goal achieved.
- [ ] All 3 selected stories (9 story points) and 12 tasks completed.
- [ ] All acceptance criteria met and working authentication demonstrated.
- [ ] No major bugs; code reviews and tests passed.
- [ ] Target test coverage of at least 70% achieved for sprint code.
- [ ] Team identifies improvements and is ready for Sprint 2.

## Notes

- The Android application uses Java and the backend API connects to SQL Server.
- The existing project setup is a foundation to verify, not a newly selected story.
- US04–US10 remain in the product backlog; task management functionality is outside Sprint 1 scope.
- The selected stories are linked to the **Sprint 1 - Authentication** milestone and placed in To Do on the project board. The checkboxes represent planned work, not completed implementation.
- The meeting times, revised two-week capacity assumption and additional quality targets are proposed for team confirmation. Individual sub-task hour estimates are not reproduced because they have not been verified; the agreed aggregate estimate is 32 hours.
- Repository: https://github.com/halasmar1-cmyk/student-task-management-system
- Project board: https://github.com/users/halasmar1-cmyk/projects/2/views/1

**Prepared by:** Haythem Alasmar (team lead)  
**Date:** 8 December 2026  
**Team review:** Pending confirmation by all members.

**Team Commitment (for confirmation):** We commit to working together, communicating openly, supporting each other and delivering our best work during this sprint.

| Member | Signature / confirmation date |
|---|---|
| Haythem Alasmar | Pending |
| Ali Abu Hatab | Pending |
| Mohammad Alfar | Pending |
| Momen Mousa | Pending |
