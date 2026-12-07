# Urban Wildlife Rescue System

A console-based Java application for coordinating urban wildlife rescues. Members of the public can report animals in need, coordinators manage teams, members and equipment, and incidents are automatically prioritised and matched to suitable rescue teams.

## Features

- **Reporter** – report a single incident or several at once (processed concurrently).
- **Rescue Coordinator** – manage coordinators, members, equipment, teams and incidents, and generate incident reports.
- **Rescue Team** – view the team profile and assigned incidents, and mark incidents as completed.
- **Priority classification** – incidents are scored and given a priority level based on animal condition, risk, number of animals and immediate danger.
- **Team matching** – incidents are matched to available teams by animal type, skills and equipment.
- **CSV persistence** – all data is loaded from and saved to the `data/` folder.

## Requirements

- Java 25
- Maven

## Running the App

```bash
mvn compile
```

```bash
mvn exec:java -Dexec.mainClass=wildliferescue.Main
```

Or run `wildliferescue.Main` directly from your IDE.

Log in using IDs from the sample data, e.g. coordinator `SC-0001` or team `TEAM-0001`.

## Running Tests

```bash
mvn test
```

## Project Structure

```
data/                 CSV data files (coordinators, members, equipment, teams, incidents)
reports/              Generated incident reports
src/main/java/wildliferescue/
  concurrency/        Concurrent report processing, priority calculation and matching
  exception/          Custom exceptions
  io/                 Loading and saving CSV data
  model/              Domain classes and enums
  service/            Business logic (managers, priority classifier, team matcher)
  ui/                 Console menus
src/test/java/        JUnit 5 tests
```
