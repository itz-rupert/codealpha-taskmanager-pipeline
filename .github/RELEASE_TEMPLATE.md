## About Task Manager

Task Manager is a Spring Boot REST API for managing tasks and their milestones. It provides a foundation for tracking work, monitoring progress, and organising task completion.

## Features

- Create, retrieve, update, and delete tasks.
- Create and manage milestones associated with tasks.
- Track task progress based on milestone completion.
- Validate incoming requests and return structured error responses.
- Monitor application health through Spring Boot Actuator.
- Explore and test API endpoints through Swagger UI.

## Technology Stack

- Java 21
- Spring Boot 4.2.0
- Gradle 9.9.2
- Spring Data JPA
- H2 Database (default configuration)
- PostgreSQL (alternative database configuration)
- GitHub Actions for automated builds, tests, and releases

## Build and Delivery

The application is built using Gradle. Automated GitHub Actions workflows validate release versions, build the application, run automated tests, and publish versioned GitHub Releases.

The executable Spring Boot JAR is included as a release asset.

## Requirements

- Java 21 or later.
- A database configuration appropriate to the selected application profile.

The default configuration uses H2. PostgreSQL can be configured using the PostgreSQL profile and the `DB_PASSWORD` environment variable.

## Release Changes

The changes included in this version are listed below.
