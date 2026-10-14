# Healthy Habit Tracker

**Automated Healthy Habit Tracking Application** - DevOps Project

**Student:** Diksha Hodage | **Role No:** 23102C0082 | **Class:** BE-VII Division C

## Overview

A web application for tracking and managing healthy daily habits such as exercise, nutrition, sleep, hydration, and meditation. Users can create habits, log daily progress, view dashboards with summary indicators, and receive alerts for missed habits.

## Features (MVP)

- **Data/Event Entry** - Create, update, and delete habits with categories and frequency targets
- **Searchable Dashboard** - Filter and search habits by name, category, or status
- **Summary Indicators** - Visual progress bars and completion statistics
- **Status Drill-Down** - Detailed view of individual habit progress over time
- **Alert/Exception View** - Highlights habits that are behind schedule or inactive

## Tech Stack

| Component       | Technology                  |
|-----------------|-----------------------------|
| Language        | Java 17                     |
| Framework       | Spring Boot 3.2.5           |
| Template Engine | Thymeleaf                   |
| Database        | H2 (embedded)               |
| Build Tool      | Maven                       |
| Testing         | JUnit 5, Selenium WebDriver |
| CI/CD           | Jenkins (Pipeline as Code)  |
| Containerization| Docker                      |
| Config Mgmt     | Ansible                     |
| Deployment      | Tomcat (embedded)           |

## Quick Start

### Prerequisites
- Java 17+
- Maven 3.8+

### Run Locally
```bash
mvn clean install
mvn spring-boot:run
```
Open http://localhost:8080 in your browser.

### Run Tests
```bash
# Unit tests
mvn test

# Integration/Selenium tests
mvn verify
```

### Docker
```bash
docker build -t healthy-habit-tracker:1.0.0 .
docker run -p 8080:8080 healthy-habit-tracker:1.0.0
```

## Branch Policy

| Branch        | Purpose                          |
|---------------|----------------------------------|
| `main`        | Production-ready releases        |
| `develop`     | Integration branch               |
| `feature/*`   | New feature development          |
| `bugfix/*`    | Bug fixes                        |
| `release/*`   | Release preparation              |
| `hotfix/*`    | Urgent production fixes          |

## Project Structure

```
healthy-habit-tracker/
├── pom.xml
├── Dockerfile
├── Jenkinsfile
├── ansible/
│   ├── inventory.ini
│   └── playbook.yml
├── docs/
├── src/
│   ├── main/
│   │   ├── java/com/habittracker/
│   │   │   ├── controller/
│   │   │   ├── model/
│   │   │   ├── repository/
│   │   │   └── service/
│   │   └── resources/
│   │       ├── templates/
│   │       └── static/
│   └── test/
│       └── java/com/habittracker/selenium/
└── .github/ISSUE_TEMPLATE/
```

## License

This project is developed for academic purposes as part of the DevOps course (BE-VII).
