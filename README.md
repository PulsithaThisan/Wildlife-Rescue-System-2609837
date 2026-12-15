# Urban Wildlife Rescue System

A console-based Java application for coordinating wildlife rescues in urban areas. Members of the public report animals that need help, each incident is automatically given a priority, and rescue coordinators assign it to a rescue team that has the right skills and equipment for the job.

## Table of Contents

- [Features](#features)
- [Tech Stack](#tech-stack)
- [Prerequisites](#prerequisites)
- [Installation](#installation)
- [Usage](#usage)
- [How It Works](#how-it-works)
- [Data Files](#data-files)
- [Running Tests](#running-tests)
- [Project Structure](#project-structure)
- [Author](#author)

## Features

- **Three user roles**: Reporter, Rescue Coordinator and Rescue Team, each with its own menu.
- **Incident reporting**: report a single incident, or several at once. Batches are processed in parallel.
- **Automatic priority classification**: every incident gets a score and a priority level (Critical, High, Medium or Low).
- **Team matching**: suggests suitable teams based on animal type, skills, equipment and current workload.
- **Full management**: add, view, search, edit and remove coordinators, team members, equipment and teams.
- **Incident lifecycle**: incidents move from `PENDING_ASSIGNMENT` to `ASSIGNED` to `COMPLETED` (or `CANCELED`).
- **Report generation**: writes a timestamped incident summary report to the `reports/` folder.
- **CSV persistence**: all data is loaded from and saved to CSV files, so changes are kept between runs.
- **Input validation**: custom exceptions give clear error messages for invalid input.

## Tech Stack

- **Language:** Java 25
- **Build tool:** Maven
- **Testing:** JUnit 5
- **Concurrency:** `java.util.concurrent` (`ExecutorService`, `Future`, `AtomicInteger`)

## Prerequisites

- JDK 25 or later
- Apache Maven 3.9 or later

Check your versions with:

```bash
java -version
```

```bash
mvn -version
```

## Installation

Clone the repository:

```bash
git clone https://github.com/PulsithaThisan/Wildlife-Rescue-System-2609837.git
```

```bash
cd Wildlife-Rescue-System-2609837
```

Compile the project:

```bash
mvn compile
```

## Usage

Run the application from the project root, so the `data/` and `reports/` folders are found:

```bash
mvn exec:java -Dexec.mainClass=wildliferescue.Main
```

You can also run `wildliferescue.Main` directly from your IDE.

When the app starts, it loads the CSV data and shows the main menu:

```
------------------ MAIN MENU ------------------
1. Rescue Coordinator
2. Rescue Team
3. Reporter
0. Exit
```

### Rescue Coordinator

Log in with a coordinator ID (e.g. `SC-0001`). Coordinators can:

- Manage coordinators, team members, equipment and teams
- View, search and cancel incidents, and assign teams to pending incidents
- Generate an incident report
- Run concurrent processing tasks

### Rescue Team

Log in with a team ID (e.g. `TEAM-0001`). Teams can:

- View their team profile
- View their assigned incidents
- Mark an incident as completed

### Reporter

No login is needed. Reporters can:

- Report a single incident
- Report multiple incidents at once

Enter `0` at most prompts to go back or cancel.

## How It Works

### Priority Classification

Each incident is scored out of 100 using four factors:

| Factor | Values |
| --- | --- |
| Animal condition | Injured 25, Trapped 22, Displaced 15, Abandoned 12 |
| Immediate danger | Yes 35, No 0 |
| Number of animals | 1 → 5, 2–3 → 8, 4–6 → 11, 7+ → 15 |
| Area risk level | High 25, Medium 15, Low 5 |

Incidents in immediate danger always score at least 60. The score is then mapped to a priority level:

| Score | Priority |
| --- | --- |
| 80–100 | Critical |
| 60–79 | High |
| 35–59 | Medium |
| 0–34 | Low |

### Team Matching

When a coordinator assigns a pending incident, the system only suggests teams that:

1. Are available and have spare capacity
2. Can handle the animal type (Bird, Mammal or Reptile)
3. Have the required skills and equipment

Suitable teams are sorted by fewest active incidents first, then by most spare capacity.

## Data Files

All data is stored in the `data/` folder:

| File | Contents |
| --- | --- |
| `coordinators.csv` | Rescue coordinators |
| `members.csv` | Team members and their roles |
| `equipment.csv` | Equipment items and their types |
| `teams.csv` | Teams, members, animal types, skills, equipment and capacity |
| `incidents.csv` | Reported incidents, priority, status and assigned team |

If a file is missing, the app starts with an empty list for that data. Sample data is included so you can try the app straight away.

## Running Tests

Run the full JUnit test suite with:

```bash
mvn test
```

Tests cover the models, enums, CSV loading and saving, service classes (priority classifier, team matcher, managers, report generation) and concurrent processing.

## Project Structure

```
Wildlife-Rescue-System-2609837/
├── data/                       CSV data files
├── reports/                    Generated incident reports
├── pom.xml                     Maven configuration
└── src/
    ├── main/java/wildliferescue/
    │   ├── Main.java           Entry point
    │   ├── concurrency/        Parallel report processing, priority and matching tasks
    │   ├── exception/          Custom exceptions
    │   ├── io/                 Loading and saving CSV data
    │   ├── model/              Domain classes (Person, RescueTeam, RescueIncident, ...)
    │   │   └── enums/          AnimalType, PriorityLevel, IncidentStatus, ...
    │   ├── service/            Business logic (managers, PriorityClassifier, TeamMatcher)
    │   └── ui/                 Console menus for each user role
    └── test/java/wildliferescue/   JUnit 5 tests
```

## Author

**Pulsitha Thisan**: developed as programming coursework.
