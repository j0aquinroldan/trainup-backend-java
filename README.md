# Trainup REST API

![CI/CD](https://github.com/j0aquinroldan/trainup-backend-java/workflows/CI/badge.svg)
![Java](https://img.shields.io/badge/Java-17-orange)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.5-brightgreen)


> REST API for fitness routine tracking and progress monitoring with JWT authentication.

##  About
Trainup lets users follow workout routines, track their completions and monitor their training history.
This project is a complete reimplementation in Java + PostgreSQL  of a concept that was originally conceived and developed in Kotlin + MongoDB for my university.
I decided to migrate it to:

- Align myself with a more in-demand stack 
- Learn more about relational databases
- Implement testing and CI/CD pipelines
	
##  Features

-  **Authentication & Authorization**
  	- JWT-based authentication
 	- Role-based access control (USER, ADMIN)
  
-  **Routine Management**
  	- Create and manage workout routines
  	- Add exercises to routines with sets/reps
  	- Follow/unfollow routines
  
-  **Progress Tracking**
  	- Track routine completions
  	- Mark exercises as completed
  	- View workout history
  
-  **Quality Assurance**
  	- ~100% unit test coverage on services
  	- CI/CD pipeline with GitHub Actions

## Archiving routines and exercises

- `DELETE /api/routines/{id}` and `DELETE /api/exercises/{id}` require `ADMIN` and archive the resource (`204`) by setting nullable `deleted_at` to the current UTC instant.
- Archived resources disappear from the catalog and return `404` on direct lookup, editing, or a repeated delete. Archived routines cannot receive new follows or changes to their exercises.
- Existing follows remain available through `GET /api/users/routines`, including routine exercises and progress. Archiving preserves all tracking and routine-exercise relationships.
- Archiving an exercise returns `409 RESOURCE_IN_USE` while any active routine uses it. Remove those relationships or archive all those routines first. References from archived routines do not block archiving the exercise.
- Archived exercises cannot be added to routines. Names remain reserved by the existing unique constraints.
- Hibernate's configured `ddl-auto=update` adds nullable `deleted_at` columns to `routines` and `exercises`; existing rows remain active (`NULL`).

## Tech Stack

**Backend:**
- Java 17
- Spring Boot 3.5.9
- Spring Security + JWT
- Spring Data JPA
- PostgreSQL 15

**Testing:**
- JUnit 5
- Mockito
- MockMVC
- TestContainers
- ~100% service coverage

**DevOps:**
- Docker & Docker Compose
- GitHub Actions
- Maven

## Prerequisites
- Java 17+
- Docker & Docker Compose
- Maven 3.8+

## Quick start
- **Clone repository** -  `git clone https://github.com/j0aquinroldan/trainup-backend-java.git`
- **Configure environment:** - `cp .env.example .env`
- **run DB** - `docker compose up`
- **run application** - `mvn spring-boot:run`
- **run tests** - `.\mvnw test`

After copying `.env.example` to `.env`, configure `CORS_ALLOWED_ORIGIN` with the frontend origin allowed to access the API (for example, `http://localhost:5173`).
For GitHub Actions, add `CORS_ALLOWED_ORIGIN` as a repository variable under **Settings > Secrets and variables > Actions > Variables**.

### Optional seed data

Set `APP_SEED_ENABLED=true` in `.env` to create the initial admin, exercise catalog, routines, and demo account at startup. Configure `SEED_ADMIN_EMAIL` and `SEED_ADMIN_PASSWORD` before enabling it; an existing admin email and exercises or routines with matching names are not recreated. The demo account is reused and only missing configured routine follows are added.

The demo account and all seed catalog/routine definitions are in `src/main/resources/seed/seed-data.json`. Replace `demoUser.password` (`CHANGE_ME_DEMO_PASSWORD`) before using the demo login outside a local environment. The seeded demo user follows all configured routines and has the "Fuerza inicial" workout completed.

## API Endpoints
### Base URL

`http://localhost:8080/api`

### Documentation
***Postman Collection***

Full API documentation and testing available via Postman: 
[Download Collection](./postman/trainup-v2.postman_collection.json)
Import into Postman and set `baseUrl` variable to `http://localhost:8080`

***Swagger documentation***

http://localhost:8080/swagger-ui.html


### 1. Authentication (`auth-controller`)

-   **POST** `/auth/register` Registers a new user account in the system.
    
-   **POST** `/auth/login` Authenticates user credentials and provides access.
    
-   **POST** `/auth/logout` Logs out the current user and invalidates the session.
    



### 2. User Management (`user-controller`)

-   **GET** `/users/me` Retrieves the profile information of the currently authenticated user.
    
-   **PATCH** `/users/me` Updates specific details of the current user's profile.
    
-   **GET** `/users/{id}` Retrieves details for a specific user by their unique ID.
    



### 3. Routines (`routine-controller`)

-   **GET** `/routines` Lists all available workout routines.
    
-   **POST** `/routines` Creates a new routine definition.
    
-   **GET** `/routines/{id}` Retrieves full details of a specific routine, including its exercises.
    
-   **PATCH** `/routines/{id}` Updates general information of an existing routine.
    
-   **DELETE** `/routines/{id}` Permanently deletes a routine from the system.
    
-   **POST** `/routines/{id}/exercises` Adds an existing exercise to a specific routine with sets, reps, and order.
    
-   **PATCH** `/routines/{id}/exercises/{exerciseID}` Updates the configuration (reps, sets, order) of an exercise within a routine.
    
-   **DELETE** `/routines/{id}/exercises/{exerciseID}` Removes an exercise from the specified routine.
    



### 4. Exercises (`exercise-controller`)

-   **GET** `/exercises` Lists all exercises available in the master database.
    
-   **POST** `/exercises` Creates a new exercise entry in the catalog.
    
-   **GET** `/exercises/{id}` Retrieves information for a specific exercise (name, muscle group, etc.).
    
-   **PATCH** `/exercises/{id}` Updates the details of an existing exercise.
    
-   **DELETE** `/exercises/{id}` Deletes an exercise from the catalog.
    



### 5. Routine Tracking (`routine-tracking-controller`)

-   **GET** `/users/{userId}/routines` Returns the routines being followed by a specific user. Can be filtered by status: `PENDING`, `IN_PROGRESS`, or `COMPLETED`.
    
-   **POST** `/users/{userId}/routines/{routineId}` Assigns a routine to a user's personal tracking list (Follow).
    
-   **DELETE** `/users/{userId}/routines/{trackingId}` Removes a routine from a user's tracking list (Unfollow).
    



### 6. Exercise Tracking (`exercise-tracking-controller`)

-   **PATCH** `/exercise-trackings/{id}/complete` Marks a specific exercise within an active routine tracking as finished.
    
-   **PATCH** `/exercise-trackings/{id}/uncomplete` Resets a completed exercise back to an incomplete state.

## Database Schema
![Database Schema](docs/db_schema.png)
## Project structure
```
src
├───main
│   ├───java
│   │   └───com
│   │       └───joaquin_roldan
│   │           └───trainup_v2
│   │               ├───config
│   │               ├───controller
│   │               ├───dtos
│   │               │   ├───exercise
│   │               │   ├───routine
│   │               │   ├───routineExercise
│   │               │   ├───routineTracking
│   │               │   └───user
│   │               ├───exceptions
│   │               ├───filters
│   │               ├───model
│   │               ├───repository
│   │               └───service
│   │                   └───impl
│   └───resources
│       ├───static
│       └───templates
└───test
    └───java
        └───com
            └───joaquin_roldan
                └───trainup_v2
                    ├───base
                    ├───e2e
                    ├───integration
                    │   ├───controller
                    │   └───repository
                    ├───slice
                    │   └───controller
                    └───unit
                        └───service
```
## Testing
**Current:** 
- **Unit tests** — full service layer coverage with JUnit 5 and Mockito, including happy path and error cases
- **Slice tests** — controller layer tested in isolation with `@WebMvcTest` and MockMvc, covering input validations, JWT authentication and HTTP status codes
- **Integration tests** — repository layer tested against a real PostgreSQL instance via Testcontainers, and full-stack endpoint tests with RestAssured
- **E2E tests** — multi-step flows tested against a real server (register → authenticate → access protected resources)
