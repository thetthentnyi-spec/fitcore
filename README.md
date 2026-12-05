
# FitCore - Gym Booking Management System

## 1. Project Overview

FitCore is a web-based gym booking and management system designed to support the daily operations of a fitness centre.

The application provides a centralised platform for administrators to manage gym members, trainers, fitness classes and reservations. Trainers can access their assigned classes, view registered participants for selected session dates and manage attendance.

FitCore is designed as an internal staff management system rather than a public customer booking platform.

## 2. Project Objectives

- Simplify gym administration and daily operations.
- Centralise member and trainer information.
- Improve class scheduling and reservation management.
- Prevent duplicate reservations and class overbooking.
- Support participant attendance tracking.
- Protect sensitive information through authentication and authorisation.
- Provide a user-friendly and consistent interface.
- Maintain reliable and structured database records.

## 3. System Features

### Administrator Portal

- Administrative dashboard with database-driven statistics.
- Member registration and management.
- Trainer registration and management.
- Trainer login account creation.
- Gym class creation and management.
- Trainer assignment to gym classes.
- Member reservation management for specific session dates.
- Separate booking creation timestamps and scheduled session dates.
- Duplicate reservation prevention for the same member, class and session date.
- Session-specific capacity validation and available-space calculations.
- Reservation cancellation.
- Protection against deletion of records with related dependencies.

### Trainer Portal

- Secure trainer authentication.
- Personal trainer dashboard.
- View assigned gym classes.
- Select a session date and view its registered participants.
- View session capacity, reservation totals and available spaces.
- View present, absent and pending attendance totals.
- View upcoming reservations with attendance controls locked.
- Record and update participant attendance.
- Attendance date validation.
- Restricted access to assigned classes.

### Authentication and Security

- Custom login interface.
- Role-based access control.
- Administrator and trainer roles.
- BCrypt password hashing.
- Secure logout and session invalidation.
- Cross-Site Request Forgery (CSRF) protection.
- Server-side input validation.
- Environment-based credential configuration.
- Restricted access to protected resources.

## 4. Technology Stack

| Technology | Purpose |
|------------|---------|
| Java 21 | Backend programming language |
| Spring Boot 4.0.9 | Application framework |
| Spring MVC | Web request handling |
| Spring Security | Authentication and authorisation |
| Spring Data JPA | Database access |
| Hibernate | Object-relational mapping |
| PostgreSQL | Relational database |
| Thymeleaf | Server-side HTML rendering |
| HTML5 | Web page structure |
| CSS3 | User interface styling |
| JavaScript | Client-side interactions |
| Lucide Icons | Interface icons |
| Maven | Dependency and build management |
| JUnit | Automated testing |
| Mockito | Unit testing and mocking |
| Git and GitHub | Version control |
| IntelliJ IDEA | Development environment |

## 5. Application Architecture

FitCore follows a layered architecture based on the Model-View-Controller (MVC) design pattern.

### Presentation Layer

Thymeleaf templates, HTML, CSS and JavaScript provide the user interface and display application data.

### Controller Layer

Spring MVC controllers process HTTP requests, handle form submissions, validate input and return appropriate views.

### Service Layer

Service classes encapsulate business logic where required, including attendance management and validation.

### Repository Layer

Spring Data JPA repositories provide database access and persistence operations.

### Model Layer

JPA entities represent application data and define relationships between database records.

### Security Layer

Spring Security manages authentication, authorisation, password verification and session management.

### Request Flow

```text
Browser
-> Spring Security
-> Controller
-> Service (where applicable)
-> Repository
-> PostgreSQL Database
```

The processed data is returned to the user through Thymeleaf views.

## 6. Database Design

The application uses PostgreSQL to store persistent relational data.

### Main Entities

| Entity | Description |
|--------|-------------|
| Member | Stores registered gym member information |
| Trainer | Stores trainer information and specialisation |
| GymClass | Stores fitness class schedules and capacity |
| Booking | Represents a member's reservation for a specific class session |
| Attendance | Stores participant attendance records |
| UserAccount | Stores staff authentication and role information |

### Entity Relationships

- A trainer can be assigned to multiple gym classes.
- A member can have multiple bookings.
- A gym class can have multiple bookings.
- Each booking associates a member with a gym class and a specific session date.
- Attendance is associated with a booking and its reserved session date. Existing attendance is updated rather than duplicated.
- A trainer can have one associated staff login account.

### Session-Based Reservation Design

The `GymClass` entity defines the recurring weekly class schedule, including its weekday, start time, duration and capacity.

The `Booking` entity distinguishes two dates:

| Field | Purpose |
|-------|---------|
| `bookingDate` | Date and time when the reservation was created |
| `sessionDate` | Calendar date of the reserved class session |

Reservations and available spaces are calculated for each class and session date.

A member can reserve the same recurring class on different dates without creating a duplicate reservation for a single session.

## 7. Business Rules and Validation

FitCore implements business rules to maintain data integrity and prevent invalid operations.

- Required fields must be completed.
- Member and trainer email addresses are validated.
- Duplicate member and trainer email addresses are restricted.
- Reservations require a valid session date matching the scheduled class weekday.
- New reservations cannot be made for past session dates.
- Duplicate reservations for the same member, class and session date are prevented.
- The same member may reserve the same class on different session dates.
- Reservations must respect the capacity of the selected session.
- Cancelling a reservation releases its space for that session.
- Records with relevant dependencies cannot be deleted without resolving those dependencies.
- Trainer usernames must be unique.
- Trainer account passwords must contain at least 12 characters and must not exceed 72 UTF-8 bytes.
- Password confirmation must match.
- Trainers can only manage attendance for authorised classes.
- Attendance must correspond to the exact reserved session date.
- Reservations without an assigned session date cannot be used to record attendance.
- Attendance status must be Present or Absent when recorded.
- Attendance cannot be recorded for future sessions.
- The interface locks attendance actions for upcoming sessions.
- Attendance date validation uses the Europe/Dublin time zone.
- Attendance cannot be recorded before the booking date.
- Attendance dates must correspond to the scheduled class day.

## 8. Installation and Local Setup

### Prerequisites

- Java Development Kit (JDK) 21
- PostgreSQL
- Git
- IntelliJ IDEA or another Java-compatible IDE

The Maven Wrapper is included in the repository.

### Step 1: Clone the Repository

Repository access is required because the repository is private.

```bash
git clone https://github.com/thetthentnyi-spec/fitcore.git
cd fitcore
```

### Step 2: Create the Database

Open PostgreSQL or pgAdmin and execute:

```sql
CREATE DATABASE fitcore_db;
```

### Step 3: Configure Local Database Credentials

Create a file named `application-local.properties` in the root directory of the project.

Add the following configuration:

```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/fitcore_db
spring.datasource.username=postgres
spring.datasource.password=YOUR_DATABASE_PASSWORD
```

Replace the placeholder with your own PostgreSQL password.

This file must remain excluded from Git version control and must not be uploaded to GitHub.

### Step 4: Configure the Initial Administrator Account

The application creates an initial administrator account when one does not already exist and the required password environment variable is provided.

On Windows PowerShell:

```powershell
$env:FITCORE_ADMIN_PASSWORD = [System.Net.NetworkCredential]::new("", (Read-Host "Administrator password" -AsSecureString)).Password
```

Choose a strong and unique administrator password.

The initial administrator username is:

```text
admin
```

The password is supplied through an environment variable and stored in the database using BCrypt hashing.

An existing administrator account is not overwritten when the application restarts.

### Step 5: Run the Application

On Windows:

```powershell
.\mvnw.cmd spring-boot:run
```

On Linux or macOS:

```bash
./mvnw spring-boot:run
```

Alternatively, run `FitcoreApplication.java` from IntelliJ IDEA with the required environment variables configured.

### Step 6: Access the Application

Open the following address in a web browser:

```text
http://localhost:8080
```

Sign in using an authorised administrator or trainer account.

## 9. Environment Variables

| Variable | Purpose | Default |
|----------|---------|---------|
| SPRING_PROFILES_ACTIVE | Selects the application profile | local |
| DB_URL | PostgreSQL connection URL | Local fitcore_db database |
| DB_USERNAME | Database username | postgres |
| DB_PASSWORD | Database password | No hardcoded password |
| FITCORE_ADMIN_PASSWORD | Initial administrator password | None |
| PORT | Application server port | 8080 |
| DDL_AUTO | Hibernate schema management | update locally, validate in production |
| SHOW_SQL | SQL logging in the base configuration | false |

Production database credentials must be provided through environment variables.

## 10. Security Implementation

FitCore uses Spring Security to protect application resources and enforce role-based access.

### Password Protection

Passwords are hashed using BCrypt before being stored in the database. Plaintext passwords are not stored in user account records.

### Role-Based Authorisation

The application separates administrative and trainer functionality.

Administrators can manage members, trainers, classes and reservations.

Trainers can access trainer-specific resources and manage attendance for their assigned classes. Server-side ownership checks prevent trainers from managing another trainer's class, including through direct requests.

Undefined routes are denied by default by the security configuration.

### Session Management

The production configuration includes:

- HTTP-only session cookies.
- Secure session cookies.
- SameSite=Lax cookie policy.
- A 30-minute session timeout.
- Session invalidation during logout.

### Credential Management

Database credentials and the initial administrator password are supplied externally rather than hardcoded into the application source code.

### Error Protection

Sensitive exception messages, stack traces and binding errors are excluded from standard client-facing error responses.

## 11. Error Handling and Logging

The application includes custom error handling to provide understandable feedback when unexpected situations occur.

Error handling features include:

- Custom 403 Forbidden page.
- Custom 404 Not Found page.
- Custom 500 Internal Server Error page.
- Centralised exception handling.
- Validation error messages.
- Success and error notifications.
- Server-side application logging.

A controlled internal server error was used during development to verify the error handling and logging implementation. The temporary testing controller was removed afterwards.

## 12. Automated Testing

Automated tests were implemented using JUnit and Mockito.

### Test Classes

| Test Class | Tests |
|------------|------:|
| FitcoreApplicationTests | 1 |
| MemberValidationTest | 6 |
| AttendanceServiceTest | 8 |
| Total | 15 |

### Test Coverage Areas

- Spring application context loading.
- Member input validation.
- Valid attendance recording.
- Future attendance date restrictions.
- Class schedule validation.
- Attendance before reservation date prevention.
- Reserved session date validation.
- Trainer authorisation.
- Updating existing attendance records.

### Recorded Test Results

| Result | Count |
|--------|------:|
| Tests executed | 15 |
| Passed | 15 |
| Failures | 0 |
| Errors | 0 |
| Skipped | 0 |

Build result: BUILD SUCCESS

Latest successful automated test run: 5 December 2026.

### Running the Tests

On Windows:

```powershell
.\mvnw.cmd test
```

On Linux or macOS:

```bash
./mvnw test
```

A configured PostgreSQL database may be required for the application context test.

## 13. Building the Application

FitCore can be packaged as an executable Spring Boot JAR.

On Windows:

```powershell
.\mvnw.cmd clean package
```

On Linux or macOS:

```bash
./mvnw clean package
```

The generated application is located at:

```text
target/fitcore-0.0.1-SNAPSHOT.jar
```

To run the packaged application locally:

```powershell
java -jar target/fitcore-0.0.1-SNAPSHOT.jar
```

The external local configuration file should be available in the working directory when using the local profile.

## 14. Production Configuration

FitCore includes a separate production configuration file:

```text
src/main/resources/application-prod.properties
```

The production profile supports:

- Environment-based database credentials.
- Configurable application port.
- Secure session cookies.
- Restricted error information.
- Production logging.
- Disabled development restart and live reload.
- Database schema validation by default.

### Example Production Startup

On Windows PowerShell:

```powershell
$env:SPRING_PROFILES_ACTIVE="prod"
$env:DB_URL="jdbc:postgresql://localhost:5432/fitcore_db"
$env:DB_USERNAME="postgres"
$env:DB_PASSWORD = [System.Net.NetworkCredential]::new("", (Read-Host "Database password" -AsSecureString)).Password

java -jar target/fitcore-0.0.1-SNAPSHOT.jar
```

The example uses a local PostgreSQL database for demonstration purposes.

For an actual production deployment, use the appropriate database server, a restricted database user and an HTTPS-enabled hosting environment.

The production profile uses schema validation by default. The required database schema must therefore exist before production startup.

### Deployment Verification

An earlier executable JAR was successfully built and tested locally using the production profile.

The following operations were verified:

- Application startup.
- PostgreSQL database connectivity.
- Administrator login.
- Dashboard loading.
- Member record retrieval.
- Return to the login page after logout.

The local credential configuration file was confirmed to be excluded from the packaged JAR.

Following the session-based reservation update, the executable JAR was rebuilt successfully on 5 December 2026.

Local startup, login, reservation retrieval and attendance display were verified.

The latest build has not been independently reverified under the production profile.

A public HTTPS deployment has not been completed or verified.

## 15. Project Structure

```text
fitcore/
|-- .mvn/
|-- src/
|   |-- main/
|   |   |-- java/com/fitcore/
|   |   |   |-- attendance/
|   |   |   |-- booking/
|   |   |   |-- exception/
|   |   |   |-- gymclass/
|   |   |   |-- member/
|   |   |   |-- trainer/
|   |   |   |-- user/
|   |   |   |-- FitcoreApplication.java
|   |   |   `-- SecurityConfig.java
|   |   `-- resources/
|   |       |-- static/
|   |       |-- templates/
|   |       |-- application.properties
|   |       `-- application-prod.properties
|   `-- test/
|       `-- java/com/fitcore/
|-- .gitignore
|-- mvnw
|-- mvnw.cmd
|-- pom.xml
`-- README.md
```

The external `application-local.properties` file and generated `target` directory are excluded from version control.

## 16. Version Control

Git and GitHub are used to maintain the application source code and track development changes.

The repository records the initial implementation, production configuration and subsequent documentation and improvements.

The session-based reservation and attendance update was committed as `c93510c` and pushed to the remote `main` branch on 5 December 2026.

Sensitive local configuration files and generated build artifacts are excluded using `.gitignore`.

Repository:

https://github.com/thetthentnyi-spec/fitcore

## 17. Current Limitations

- The application is designed for internal staff use.
- Members do not have individual self-service login accounts.
- Online membership payments are not included.
- Automated email and SMS notifications are not implemented.
- Public HTTPS deployment has not been verified.
- Automated database schema migrations are not currently documented.
- Existing reservations created before session dates were introduced require appropriate session-date assignment.
- Class sessions follow recurring weekly schedules rather than a separate session entity.
- Concurrent reservation requests have not been independently stress-tested.
- Automated tests cover selected functionality rather than every possible application scenario.

## 18. Future Enhancements

Potential future improvements include:

- Member self-service booking portal.
- Online membership and payment management.
- Automated booking reminders.
- Class waiting lists.
- Attendance analytics and reporting.
- Password reset and account recovery.
- Database migration management.
- Continuous integration and automated deployment.
- Expanded integration and security testing.

## 19. Academic Information

- Institution: Dublin Business School
- Programme: Bachelor of Computing
- Module: Advanced Web Development
- Project: FitCore Gym Booking Management System
- Academic Year: 2026/2027
- Student: Nyi Thet Thent
- Student ID: 20059812

## 20. Conclusion

FitCore demonstrates the development of a database-driven web application using Java, Spring Boot, Thymeleaf and PostgreSQL.

The system combines relational database management, session-based reservations, session-specific attendance, server-side validation, role-based security, business logic, automated testing and deployment configuration to support the operational requirements of a fitness centre.

The project demonstrates the practical application of modern web development principles within a structured and maintainable software solution.
