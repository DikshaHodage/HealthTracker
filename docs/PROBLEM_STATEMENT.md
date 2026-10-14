# Task 2: Problem Definition and Scope

## Problem Statement

In today's fast-paced lifestyle, individuals struggle to build and maintain healthy habits consistently. Existing solutions are either too complex, lack meaningful tracking, or fail to provide actionable insights. There is a need for a simple, automated system that helps users track daily healthy habits, visualize progress, and receive alerts when habits fall behind schedule.

## Target Users

1. **Health-conscious individuals** - People actively trying to improve their lifestyle
2. **Fitness beginners** - New to exercise routines and need tracking support
3. **Wellness coaches** - Professionals who want to monitor client habits
4. **Students** - Building productive academic and health routines

## Existing Pain Points

- Manual tracking is tedious and easily forgotten
- Spreadsheet-based tracking lacks visualization and alerts
- Complex apps have a steep learning curve and unnecessary features
- No consolidated view of multiple habit categories (exercise, nutrition, sleep, etc.)
- Lack of behind-schedule alerts leads to habit abandonment

## Stakeholders

| Stakeholder       | Role                              | Interest                        |
|--------------------|-----------------------------------|---------------------------------|
| End Users          | Track and manage habits           | Easy-to-use interface           |
| Developers         | Build and maintain the application | Clean architecture, CI/CD       |
| DevOps Team        | Deploy and monitor the application | Automated pipeline, monitoring  |
| Course Evaluators  | Assess DevOps practices           | Complete lifecycle demonstration|

## Objectives

1. Enable users to create, update, and delete healthy habits with categories
2. Provide a searchable dashboard with summary indicators
3. Show progress tracking with visual progress bars
4. Alert users about habits that are behind schedule
5. Demonstrate end-to-end DevOps lifecycle (CI/CD, containerization, configuration management)

## Constraints

- MVP must be completable within the 15-task scope
- Must use Java/Spring Boot with Maven build tool
- Database: H2 (embedded, no external DB setup needed)
- Deployment target: Embedded Tomcat (Spring Boot)
- CI/CD: Jenkins
- Containerization: Docker
- Configuration Management: Ansible

## Success Criteria

- All 5 MVP features implemented and functional
- Application builds and passes tests via Jenkins pipeline
- Docker image builds and runs successfully
- Ansible playbook provisions and deploys the application
- Health check endpoint returns 200 OK

## Approved MVP Scope (15-Task)

The MVP covers:
1. Habit CRUD (Create, Read, Update, Delete)
2. Searchable dashboard with filters
3. Summary indicator cards (total, active, completed, behind schedule)
4. Habit detail drill-down with activity logs
5. Alerts/exception view for behind-schedule habits
6. REST API for programmatic access
7. Health check endpoint for monitoring
