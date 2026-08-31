# Fluid Productivity App

## Overview

**Fluid** is a productivity application designed to help users find their daily flow, emphasizing daily-only execution, log-based habit tracking, and strategic schedule alignment.

The system is built as a modern full-stack application with a **Jetpack Compose Android frontend** and a **Multi-module Spring Boot backend** backed by a **MySQL** database. It transforms the chaotic "todo list" into a prioritized, time-blocked "flow" using the Eisenhower Matrix and daily timeline synchronization.

---

## Tech Stack

| Layer           | Technology                                  |
| --------------- | ------------------------------------------- |
| Mobile Frontend | Android (Kotlin), Jetpack Compose, Material 3 |
| Backend Shell   | Spring Boot 2.7 (Java 17)                   |
| Service Layer   | Spring Data JPA, Hibernate                  |
| Database        | MySQL 8.0                                   |
| Communication   | Retrofit 2, RESTful APIs                    |
| Architecture    | Multi-module Maven (Data, Business, Controller) |

---

## Prerequisites

- [JDK 17+](https://www.oracle.com/java/technologies/downloads/)
- [Android Studio](https://developer.android.com/studio) (Koala or newer)
- [MySQL Server](https://www.mysql.com/downloads/)
- [Maven 3.8+](https://maven.apache.org/)

---

## Getting Started

### 1. Configure Backend Environment

Navigate to `server/fluid-controller/src/main/resources/application.yml` and update your database credentials:

```yaml
spring:
  datasource:
    username: your_username
    password: your_password
```

### 3. Build and Run the Backend

Navigate to the server root and build the multi-module project:

```bash
cd server
mvn clean install
```

Run the application:

```bash
cd fluid-controller
mvn spring-boot:run
```

### 4. Run the Android App

1. Open the `FluidProject/FluidApp` folder in Android Studio.
2. Sync the project with Gradle files.
3. Update `RetrofitClient.kt` with your local machine's IP address if running on a physical device.
4. Run the `:app` module on an emulator or physical device.

---

## Project Structure

```
├── server/                          # Backend Source
│   ├── pom.xml                      # Root Maven configuration
│   ├── fluid-data/                  # Persistence Layer (Entities, Repositories)
│   ├── fluid-business/              # Domain Layer (Models, Service Interfaces)
│   ├── fluid-controller/            # API Layer (Controllers, Service Impls)
│   └── fluid-controller/src/main/resources/data.sql             # Initial seed data      
├── FluidApp/                     # Android Source
│   ├── app/src/main/java/           # Jetpack Compose UI & Logic
│   └── data/                        # API clients & Data Models
└── README.md                        # Project documentation
```

---

## Project Scope

Fluid manages the intersection of tasks, habits, and time:

* Prioritizing today's work over the infinite backlog.
* Tracking habit consistency via historical completion logs.
* Visualizing fixed commitments alongside flexible tasks.
* Measuring the ratio of "Needs" (obligations) vs. "Wants" (growth).
* Categorizing work into four quadrants.

---

## Functional Requirements

### Daily Execution
* Automatically filters for tasks due today or with no date.
* Displays only the commitments for the current day of the week.
* Algorithmic task selection based on available time and priority.

### Habit Management
* Define habits with a weekly frequency target.
* Real-time tracking with optimistic UI updates.
* Activity Heatmap visualizing completion density over the last 28 days.

### Analytics & Insights
* Life Balance Chart (Needs vs. Wants).
* Quadrant distribution scoring.
* Q2 Focus ratio tracking.

---

## Database Requirements

### Core Tables

#### Task Domain
* `task_items`: Stores individual tasks with properties for Eisenhower categorization (`priorityQuadrant`), life balance (`taskType`: NEED/WANT), and duration.

#### Habit Domain
* `habits`: Stores habit definitions, targets (frequency per week), and aggregate completion stats.
* `habit_logs`: Tracking table for every individual habit completion, enabling historical analysis and heatmap generation.

#### Schedule Domain
* `schedules`: Stores fixed time-of-day commitments mapped to specific days of the week.

---

## Application Architecture

```
       Android App (Jetpack Compose)
                │
                │ Retrofit (REST)
                ▼
        fluid-controller (Controller / Implementation)
                │
        fluid-business (Service Interfaces / DTOs)
                │
        fluid-data (JPA Entities / Repositories)
                │
                ▼
          MySQL Database
```

---

## Security & Persistence

* Uses `hibernate.ddl-auto: create` during development to maintain schema integrity across refactors.
* Separation of concerns ensures that the Android client only interacts with defined DTOs, never direct database entities.
* Every habit completion is logged with a timestamp for historical analysis.

---

## Future Integration

* Fully Offline
* Local LLM Integration
* Calendar Sync
* Desktop Platform

