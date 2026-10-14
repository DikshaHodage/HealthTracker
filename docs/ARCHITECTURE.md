# Task 4: Requirements, Architecture and Technology Setup

## SRS Summary

### Functional Requirements
| ID    | Requirement                         | Priority |
|-------|-------------------------------------|----------|
| FR-01 | Create, edit, delete habits         | High     |
| FR-02 | Log daily habit progress            | High     |
| FR-03 | View dashboard with summary cards   | High     |
| FR-04 | Search habits by keyword            | Medium   |
| FR-05 | Filter habits by category/status    | Medium   |
| FR-06 | View habit detail with activity log | Medium   |
| FR-07 | View alerts for behind-schedule     | Medium   |
| FR-08 | REST API for all operations         | Low      |
| FR-09 | Health check endpoint               | Low      |

### Non-Functional Requirements
- Response time < 2 seconds for dashboard
- Application should run on Java 17+
- Containerizable via Docker
- Deployable via CI/CD pipeline

---

## Use Case Diagram

```
                    +---------------------------+
                    | Healthy Habit Tracker     |
                    +---------------------------+
                    |                           |
    +--------+      |  [Create Habit]           |
    |  User  |----->|  [Edit Habit]             |
    +--------+      |  [Delete Habit]           |
         |          |  [Log Progress]           |
         |          |  [View Dashboard]         |
         +--------->|  [Search/Filter Habits]   |
         |          |  [View Habit Details]      |
         |          |  [View Alerts]             |
         |          +---------------------------+
         |
         |          +---------------------------+
         +--------->| REST API                  |
                    |  [GET /api/habits]         |
                    |  [POST /api/habits]        |
                    |  [GET /api/habits/summary] |
                    +---------------------------+
```

---

## Architecture Diagram

```
+-------------------+     +-------------------+     +------------------+
|   Browser (UI)    |     |   REST Client     |     |   Jenkins CI/CD  |
|   Thymeleaf HTML  |     |   (Postman/curl)  |     |   Pipeline       |
+--------+----------+     +--------+----------+     +--------+---------+
         |                          |                          |
         |  HTTP :8080              |  HTTP :8080              |
         v                          v                          v
+--------+---------------------------+-------------------------+---------+
|                     Spring Boot Application                            |
|                                                                        |
|  +----------------+  +------------------+  +------------------------+  |
|  | HabitController|  | HabitApiController|  | Spring Boot Actuator   |  |
|  | (Thymeleaf)    |  | (REST JSON)      |  | /actuator/health       |  |
|  +-------+--------+  +--------+---------+  +-----------+------------+  |
|          |                     |                        |               |
|          v                     v                        |               |
|  +-------+---------+-------------------+                |               |
|  |         HabitService                |                |               |
|  +-------+-----------------------------+                |               |
|          |                                              |               |
|          v                                              |               |
|  +-------+-----------------------------+                |               |
|  | HabitRepository | HabitLogRepository |               |               |
|  | (Spring Data JPA)                   |                |               |
|  +-------+-----------------------------+                |               |
|          |                                              |               |
|          v                                              |               |
|  +-------+-----------------------------+                |               |
|  |       H2 Database (In-Memory)       |                |               |
|  |       Tables: habits, habit_logs    |                |               |
|  +-------------------------------------+                |               |
+------------------------------------------------------------------------+
         |
         |  Docker Container
         v
+--------+-------------------------------------------+
|  Docker Image: healthy-habit-tracker:1.0.0         |
|  Base: eclipse-temurin:17-jre-jammy                |
|  Exposed Port: 8080                                |
+----------------------------------------------------+
```

---

## Data Model

### habits table
| Column       | Type         | Constraints        |
|--------------|--------------|-------------------|
| id           | BIGINT       | PK, AUTO_INCREMENT |
| name         | VARCHAR(255) | NOT NULL           |
| description  | VARCHAR(500) | NULLABLE           |
| category     | VARCHAR(20)  | NOT NULL (ENUM)    |
| frequency    | VARCHAR(10)  | NOT NULL (ENUM)    |
| target_count | INT          | DEFAULT 0          |
| current_count| INT          | DEFAULT 0          |
| status       | VARCHAR(15)  | DEFAULT 'ACTIVE'   |
| start_date   | DATE         | AUTO               |
| end_date     | DATE         | NULLABLE           |
| created_at   | TIMESTAMP    | AUTO               |
| updated_at   | TIMESTAMP    | AUTO               |

### habit_logs table
| Column     | Type      | Constraints         |
|------------|-----------|---------------------|
| id         | BIGINT    | PK, AUTO_INCREMENT  |
| habit_id   | BIGINT    | FK -> habits.id     |
| log_date   | DATE      | AUTO                |
| count      | INT       | DEFAULT 1           |
| notes      | VARCHAR   | NULLABLE            |
| created_at | TIMESTAMP | AUTO                |

---

## API List

| Method | Endpoint              | Description              |
|--------|-----------------------|--------------------------|
| GET    | /                     | Dashboard page           |
| GET    | /search               | Search/filter habits     |
| GET    | /habits/new           | Create habit form        |
| POST   | /habits               | Save new habit           |
| GET    | /habits/{id}          | Habit detail page        |
| GET    | /habits/{id}/edit     | Edit habit form          |
| POST   | /habits/{id}          | Update habit             |
| POST   | /habits/{id}/increment| Log progress (+1)        |
| POST   | /habits/{id}/delete   | Delete habit             |
| GET    | /alerts               | Alerts page              |
| GET    | /api/habits           | REST: List all habits    |
| GET    | /api/habits/{id}      | REST: Get one habit      |
| POST   | /api/habits           | REST: Create habit       |
| PUT    | /api/habits/{id}      | REST: Update habit       |
| DELETE | /api/habits/{id}      | REST: Delete habit       |
| POST   | /api/habits/{id}/increment | REST: Increment     |
| GET    | /api/habits/summary   | REST: Dashboard stats    |
| GET    | /actuator/health      | Health check             |

---

## Technology Stack

| Layer          | Technology              | Version  |
|----------------|-------------------------|----------|
| Language       | Java                    | 17       |
| Framework      | Spring Boot             | 3.2.5    |
| View           | Thymeleaf               | 3.1.x    |
| ORM            | Spring Data JPA/Hibernate| 6.x     |
| Database       | H2 (embedded)           | 2.2.x    |
| Build          | Maven                   | 3.9.x    |
| Unit Testing   | JUnit 5                 | 5.10.x   |
| UI Testing     | Selenium WebDriver      | 4.18.1   |
| CI/CD          | Jenkins                 | 2.4x     |
| Container      | Docker                  | 24.x     |
| Config Mgmt    | Ansible                 | 2.15+    |
| Monitoring     | Spring Boot Actuator    | 3.2.x    |
| Server         | Embedded Tomcat         | 10.x     |
