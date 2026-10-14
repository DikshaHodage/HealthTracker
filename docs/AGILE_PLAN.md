# Task 3: Agile Planning and DevOps Workflow

## User Stories and Acceptance Criteria

### US-01: Create a Habit
**As a** user, **I want to** create a new healthy habit **so that** I can start tracking it.
- **AC1:** Form with name, description, category, frequency, and target count
- **AC2:** Habit is saved and appears on the dashboard
- **AC3:** Validation prevents empty name or missing category

### US-02: View Dashboard
**As a** user, **I want to** see all my habits on a dashboard **so that** I get an overview of my progress.
- **AC1:** Dashboard shows all habits in a table with progress bars
- **AC2:** Summary cards display total, active, completed, and behind-schedule counts
- **AC3:** Page loads within 2 seconds

### US-03: Search and Filter Habits
**As a** user, **I want to** search and filter habits **so that** I can quickly find specific habits.
- **AC1:** Text search matches habit name and description
- **AC2:** Category filter shows only habits of selected category
- **AC3:** Clear button resets all filters

### US-04: Log Progress
**As a** user, **I want to** log my daily habit progress **so that** I can track completion.
- **AC1:** "+1" button increments the current count
- **AC2:** Progress bar updates immediately
- **AC3:** Habit status changes to COMPLETED when target is reached

### US-05: View Habit Details
**As a** user, **I want to** view detailed information about a habit **so that** I can see my progress history.
- **AC1:** Detail page shows all habit fields and a large progress bar
- **AC2:** Activity log table shows all progress entries with dates
- **AC3:** Edit and Back buttons are available

### US-06: View Alerts
**As a** user, **I want to** see which habits are behind schedule **so that** I can take corrective action.
- **AC1:** Alerts page lists all active habits where current < target
- **AC2:** Each alert shows the gap (remaining count)
- **AC3:** Quick "Log Progress" button available for each alert

### US-07: Edit/Delete Habit
**As a** user, **I want to** edit or delete habits **so that** I can manage my habit list.
- **AC1:** Edit form pre-fills current values
- **AC2:** Delete asks for confirmation before removing
- **AC3:** Redirects to dashboard after action

### US-08: REST API Access
**As a** developer, **I want to** access habits via REST API **so that** I can integrate with other tools.
- **AC1:** GET /api/habits returns all habits as JSON
- **AC2:** POST /api/habits creates a new habit
- **AC3:** GET /api/habits/summary returns dashboard statistics

---

## Product Backlog (Prioritized)

| Priority | Story | Story Points | Sprint |
|----------|-------|-------------|--------|
| 1        | US-01 Create Habit | 3 | Sprint 1 |
| 2        | US-02 View Dashboard | 5 | Sprint 1 |
| 3        | US-04 Log Progress | 3 | Sprint 1 |
| 4        | US-03 Search & Filter | 3 | Sprint 2 |
| 5        | US-05 Habit Details | 3 | Sprint 2 |
| 6        | US-06 Alerts View | 3 | Sprint 2 |
| 7        | US-07 Edit/Delete | 2 | Sprint 2 |
| 8        | US-08 REST API | 3 | Sprint 3 |

---

## Sprint Plan

### Sprint 1 (Tasks 1-6): Foundation & Core Feature
- Project setup, Git repository, architecture design
- Implement habit creation and dashboard
- Progress logging functionality
- Feature branching and first PR

### Sprint 2 (Tasks 7-9): MVP Completion & CI/CD
- Search, filter, detail view, alerts
- Jenkins CI pipeline setup
- Jenkinsfile with deploy stages

### Sprint 3 (Tasks 10-15): Testing, Docker & Deployment
- Selenium test suite
- CI integration of tests
- Docker containerization
- Jenkins-Docker CD pipeline
- Ansible configuration management
- Automated provisioning and validation

---

## Definition of Done

A feature is "Done" when:
- [ ] Code is written and compiles without errors
- [ ] Unit tests pass (>80% coverage for new code)
- [ ] Code is reviewed via pull request
- [ ] Feature branch is merged to develop
- [ ] Application runs locally without errors
- [ ] Feature is accessible through the UI
- [ ] Jenkins build passes for the commit

---

## DevOps Lifecycle Workflow

```
[PLAN] --> [CODE] --> [BUILD] --> [TEST] --> [RELEASE] --> [DEPLOY] --> [OPERATE] --> [MONITOR]
   |         |          |          |           |             |            |             |
   |     Git/GitHub   Maven     JUnit       Docker       Jenkins      Ansible      Actuator
   |     Branching    Compile   Selenium    Image        Pipeline     Playbook     Health
   |     PR Review    Package   Reports     Registry     Jenkinsfile  Provision    Check
   |                                                                               |
   +<-----------------------------FEEDBACK LOOP-----------------------------------+
```

### Stage Details:
1. **Plan**: User stories, backlog, sprint planning (Jira/Kanban)
2. **Code**: Feature branches, Git commits, pull requests
3. **Build**: Maven clean compile package
4. **Test**: JUnit unit tests + Selenium integration tests
5. **Release**: Docker image build and tag
6. **Deploy**: Jenkins pipeline deploys container
7. **Operate**: Ansible provisions server, manages configuration
8. **Monitor**: Spring Boot Actuator health endpoint
