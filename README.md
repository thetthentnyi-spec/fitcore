
# FitCore - Gym Booking Management System

## 1. Project Overview

FitCore is a web-based gym booking and management system designed to support the daily operations of a fitness centre.

The application provides a centralised platform for administrators to manage gym members, trainers, fitness classes and reservations. Trainers can access their assigned classes, view registered participants for selected session dates and manage attendance.

FitCore is designed as an internal staff management system rather than a public customer booking platform.

The application also provides a secured REST API for member management, allowing authorised administrators to retrieve, create, update and delete member records using HTTP requests and JSON.

The REST API and existing web interface share the same member service layer and PostgreSQL database.

## 2. Project Objectives

- Simplify gym administration and daily operations.
- Centralise member and trainer information.
- Improve class scheduling and reservation management.
- Prevent duplicate reservations and class overbooking.
- Support participant attendance tracking.
- Protect sensitive information through authentication and authorisation.
- Provide a user-friendly and consistent interface.
- Maintain reliable and structured database records.
- Provide a secured REST API for member management.
- Promote code reuse through a shared service layer.
- Demonstrate modern web development principles.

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

### Member REST API

- Retrieve all registered members.
- Retrieve an individual member by ID.
- Create new member records using JSON requests.
- Update existing member records.
- Delete members without related booking dependencies.
- Request and response Data Transfer Objects (DTOs).
- Server-side request validation.
- Duplicate email prevention.
- Appropriate HTTP status codes.
- Structured JSON validation and application error responses.
- Administrator-only API access.
- Session-based authentication and CSRF protection.
- Shared business logic between the web interface and REST API.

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
- Secured REST API endpoints.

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
| REST API | Resource-based HTTP communication |
| JSON | API request and response data format |
| Jakarta Bean Validation | Server-side input validation |
| Maven | Dependency and build management |
| JUnit | Automated testing |
| Mockito | Unit testing and mocking |
| cURL | Manual REST API testing |
| PowerShell | Command-line operations and API testing |
| Git and GitHub | Version control |
| IntelliJ IDEA | Development environment |

## 5. Application Architecture

FitCore follows a layered architecture based on the Model-View-Controller (MVC) design pattern and provides a REST API alongside its existing web interface.

### Presentation Layer

Thymeleaf templates, HTML, CSS and JavaScript provide the user interface and display application data.

### Controller Layer

Spring MVC controllers process browser requests, handle form submissions, validate input and return appropriate HTML views.

The MemberApiController processes REST API requests and returns JSON responses with appropriate HTTP status codes.

### Service Layer

Service classes encapsulate business logic where required, including member management and attendance management.

MemberController and MemberApiController share MemberService to maintain consistent member management rules and reduce duplicated business logic.

### Data Transfer Objects (DTOs)

The member REST API uses dedicated request and response DTOs:

- MemberApiRequest: receives and validates incoming member information.
- MemberApiResponse: defines the member information returned to API clients.

DTOs separate the external API data structure from the internal database entity.

### Repository Layer

Spring Data JPA repositories provide database access and persistence operations.

### Model Layer

JPA entities represent application data and define relationships between database records.

### Security Layer

Spring Security manages authentication, authorisation, password verification, CSRF protection and session management.

### General Web Request Flow

```text
Browser
-> Spring Security
-> Controller
-> Service (where applicable)
-> Repository
-> PostgreSQL Database
```

The processed data is returned to the user through Thymeleaf views.

### Member Management Architecture

```mermaid
flowchart TD
    A[Web Browser] --> C[Spring Security]
    B[REST API Client] --> C
    C --> D[MemberController]
    C --> E[MemberApiController]
    D --> F[MemberService]
    E --> F
    F --> G[MemberRepository]
    G --> H[(PostgreSQL Database)]
    D --> I[Thymeleaf HTML Views]
    E --> J[JSON Responses]
```

The web interface and REST API share MemberService and MemberRepository.

This architecture promotes separation of concerns, code reuse and consistent business rules across different application interfaces.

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

### REST API Database Integration

The member REST API uses the existing Member entity, MemberService and MemberRepository.

Both the web interface and REST API operate on the same PostgreSQL member records.

Changes made through the API are reflected in the existing member management interface when the page is refreshed.

No separate database is required for the REST API.

## 7. Business Rules and Validation

FitCore implements business rules to maintain data integrity and prevent invalid operations.

- Required fields must be completed.
- Member and trainer email addresses are validated.
- Member phone numbers are validated.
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

### REST API Validation

- Required member fields must be provided.
- Email addresses must have a valid format.
- Phone numbers must satisfy the configured validation rules.
- Duplicate member email addresses are rejected.
- Member IDs must be valid numbers.
- Requested member records must exist.
- PUT requests update existing members rather than creating new records.
- Members with existing booking dependencies cannot be deleted.
- Only authorised administrators can access member API resources.
- Requests that modify data require a valid CSRF token.

Member management business rules are shared between the web interface and REST API through MemberService.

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

### Step 7: Access the REST API

After authenticating as an administrator, the member REST API is available at:

```text
http://localhost:8080/api/members
```

API clients must provide a valid authenticated session cookie.

POST, PUT and DELETE requests must also include a valid CSRF token.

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

### REST API Security

The member REST API is protected by Spring Security.

- Only authenticated administrators can access member API endpoints.
- Unauthenticated requests are redirected to the login page.
- Trainers are denied access to member API resources.
- Existing session-based authentication is reused.
- POST, PUT and DELETE requests require a valid CSRF token.
- Incoming JSON data is validated before processing.
- Response DTOs control the information returned to API clients.

Manual testing confirmed that unauthenticated requests are redirected, trainer access is denied and requests without the required CSRF token are rejected.

Security controls were not disabled to perform REST API testing.

## 11. Error Handling and Logging

The application includes custom error handling to provide understandable feedback when unexpected situations occur.

Error handling features include:

- Custom 400 Bad Request page.
- Custom 403 Forbidden page.
- Custom 404 Not Found page.
- Custom 500 Internal Server Error page.
- Centralised exception handling.
- Validation error messages.
- Success and error notifications.
- Server-side application logging.

A controlled internal server error was used during development to verify the error handling and logging implementation. The temporary testing controller was removed afterwards.

### REST API Error Handling

The REST API provides structured JSON responses for validation and application errors.

Tested error scenarios include:

- Missing required fields.
- Invalid email addresses.
- Invalid phone numbers.
- Duplicate member email addresses.
- Invalid member ID formats.
- Non-existent member records.

API validation errors include descriptive messages to help clients identify and correct invalid input.

The existing web interface continues to use custom HTML error pages.

Security-related requests may be redirected to the login page or return the existing HTML access-denied page.

### Example Validation Error Response

```json
{
    "status": 400,
    "error": "Validation failed",
    "fields": {
        "email": "Please enter a valid email address"
    }
}
```

### Example Member Not Found Response

```json
{
    "error": "Member not found: 6"
}
```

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

Latest successful automated test run: 10 December 2026.

All 15 automated tests passed following the REST API implementation.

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

## 12.1. REST API Documentation and Testing

FitCore provides a REST API for managing gym member records.

The API supports Create, Read, Update and Delete (CRUD) operations using standard HTTP methods.

### Base URL

```text
http://localhost:8080/api/members
```

### API Endpoints

| HTTP Method | Endpoint | Description | Success Status |
|-------------|----------|-------------|----------------|
| GET | /api/members | Retrieve all members | 200 OK |
| GET | /api/members/{id} | Retrieve a member by ID | 200 OK |
| POST | /api/members | Create a new member | 201 Created |
| PUT | /api/members/{id} | Update an existing member | 200 OK |
| DELETE | /api/members/{id} | Delete an existing member | 204 No Content |

### Example JSON Request

```json
{
    "firstName": "API",
    "lastName": "Test",
    "email": "apitest@example.com",
    "phone": "0851234567"
}
```

### Example JSON Response

```json
{
    "id": 6,
    "firstName": "API",
    "lastName": "Test",
    "email": "apitest@example.com",
    "phone": "0851234567"
}
```

The member ID is generated by the database and may differ between requests.

### HTTP Status Codes

| Status Code | Meaning |
|-------------|---------|
| 200 OK | Request completed successfully |
| 201 Created | Member created successfully |
| 204 No Content | Member deleted successfully |
| 302 Found | Unauthenticated request redirected to login |
| 400 Bad Request | Invalid input or request |
| 403 Forbidden | Access forbidden or missing CSRF token |
| 404 Not Found | Requested member not found |

### API Testing Method

The repository includes a `member-api.http` file containing example API requests.

Manual API testing was performed using cURL through Windows PowerShell because the installed IntelliJ IDEA edition did not provide licensed HTTP Client execution.

The testing process reused the application's existing authentication and CSRF protection.

The administrator was authenticated using the login endpoint, the session cookie was retained and a valid CSRF token was retrieved for requests that modify data.

No security controls were disabled to perform API testing.

### Reproducing API Tests Using PowerShell

Start the application and open a separate PowerShell terminal.

#### Step 1: Retrieve the Login Page and CSRF Token

```powershell
$cookieFile = Join-Path $env:TEMP "fitcore-api-cookies.txt"

$loginPage = curl.exe -s -c $cookieFile http://localhost:8080/login

$csrfToken = [regex]::Match(($loginPage -join "`n"), 'name="_csrf"\s+value="([^"]+)"').Groups[1].Value
```

#### Step 2: Authenticate as an Administrator

```powershell
$credential = Get-Credential -Message "Enter your FitCore admin credentials"

curl.exe -s -o NUL -w "HTTP %{http_code} | Redirect: %{redirect_url}" -b $cookieFile -c $cookieFile --data-urlencode "username=$($credential.UserName)" --data-urlencode "password=$($credential.GetNetworkCredential().Password)" --data-urlencode "_csrf=$csrfToken" http://localhost:8080/login
```

A successful administrator login redirects to the administrative dashboard.

#### Step 3: Retrieve a New CSRF Token

```powershell
$memberPage = curl.exe -s -b $cookieFile -c $cookieFile http://localhost:8080/members/new

$csrfToken = [regex]::Match(($memberPage -join "`n"), 'name="_csrf"\s+value="([^"]+)"').Groups[1].Value
```

#### Step 4: Retrieve All Members

```powershell
curl.exe -s -w "`nHTTP %{http_code}`n" -b $cookieFile http://localhost:8080/api/members
```

Expected result: HTTP 200.

#### Step 5: Create a Test Member

```powershell
$body = @{
    firstName = "API"
    lastName = "Test"
    email = "apitest@example.com"
    phone = "0851234567"
} | ConvertTo-Json

$body | curl.exe -s -w "`nHTTP %{http_code}`n" -b $cookieFile -H "Content-Type: application/json" -H "X-CSRF-TOKEN: $csrfToken" --data-binary "@-" http://localhost:8080/api/members
```

Expected result: HTTP 201.

Record the generated member ID from the JSON response.

Use a unique test email address if the example email already exists.

#### Step 6: Retrieve the Test Member

Replace the example ID with the ID returned by the POST request.

```powershell
$testMemberId = 6

curl.exe -s -w "`nHTTP %{http_code}`n" -b $cookieFile "http://localhost:8080/api/members/$testMemberId"
```

Expected result: HTTP 200.

#### Step 7: Update the Test Member

```powershell
$body = @{
    firstName = "API"
    lastName = "Updated"
    email = "apitest@example.com"
    phone = "0857654321"
} | ConvertTo-Json

$body | curl.exe -s -w "`nHTTP %{http_code}`n" -X PUT -b $cookieFile -H "Content-Type: application/json" -H "X-CSRF-TOKEN: $csrfToken" --data-binary "@-" "http://localhost:8080/api/members/$testMemberId"
```

Expected result: HTTP 200.

The updated member information should be returned as JSON.

#### Step 8: Delete the Test Member

```powershell
curl.exe -s -w "`nHTTP %{http_code}`n" -X DELETE -b $cookieFile -H "X-CSRF-TOKEN: $csrfToken" "http://localhost:8080/api/members/$testMemberId"
```

Expected result: HTTP 204.

Only delete the temporary member created during testing.

#### Step 9: Verify Member Deletion

```powershell
curl.exe -s -w "`nHTTP %{http_code}`n" -b $cookieFile "http://localhost:8080/api/members/$testMemberId"
```

Expected result: HTTP 404.

#### Step 10: End the Test Session

```powershell
curl.exe -s -o NUL -b $cookieFile -X POST -H "X-CSRF-TOKEN: $csrfToken" http://localhost:8080/logout

Remove-Item $cookieFile -ErrorAction SilentlyContinue
Remove-Variable credential, csrfToken -ErrorAction SilentlyContinue
```

Session cookies, CSRF tokens and administrator credentials must not be committed to GitHub.

### Successful API Tests

| Test | Expected Result | Actual Result |
|------|-----------------|---------------|
| Retrieve all members | 200 | 200 - Pass |
| Retrieve member by ID | 200 | 200 - Pass |
| Create member | 201 | 201 - Pass |
| Update member | 200 | 200 - Pass |
| Delete member | 204 | 204 - Pass |

### Invalid Request Tests

| Test | Expected Result | Actual Result |
|------|-----------------|---------------|
| Retrieve deleted member | 404 | 404 - Pass |
| Invalid member ID format | 400 | 400 - Pass |
| Invalid email address | 400 | 400 - Pass |
| Missing required fields | 400 | 400 - Pass |
| Invalid phone number | 400 | 400 - Pass |
| Duplicate email address | 400 | 400 - Pass |

### Security Tests

| Test | Expected Result | Actual Result |
|------|-----------------|---------------|
| Unauthenticated API access | Redirect to login | 302 - Pass |
| POST without CSRF token | 403 | 403 - Pass |
| Trainer accessing member API | Access denied | 403 page displayed - Pass |

### Web Interface Regression Testing

Following the REST API implementation and introduction of MemberService, the existing member management interface was tested again.

The following operations were verified:

- Member list retrieval.
- Member registration.
- Member information updates.
- Member deletion.
- Administrative dashboard statistics.

The existing web interface continued to function successfully after the REST API implementation.

### Testing Summary

| Testing Category | Result |
|------------------|--------|
| Successful REST API endpoint tests | 5 passed |
| Invalid request tests | 6 passed |
| API security scenarios | 3 passed |
| Automated application tests | 15 passed |
| Member web interface regression testing | Passed |
| Maven application build | BUILD SUCCESS |

Latest manual REST API testing date: 10 December 2026.

REST API endpoint testing was performed manually rather than through an automated API integration test suite.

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

### Latest Build Verification

The application was successfully rebuilt following the REST API implementation on 10 December 2026.

| Build Result | Value |
|--------------|-------|
| Automated tests executed | 15 |
| Failures | 0 |
| Errors | 0 |
| Skipped | 0 |
| Maven build result | BUILD SUCCESS |
| Executable JAR | Generated successfully |

The Spring Boot Maven plugin successfully repackaged the application into an executable JAR containing its required dependencies.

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

The local credential configuration file was confirmed to be excluded from the earlier packaged JAR.

Following the session-based reservation update, the executable JAR was rebuilt successfully.

Local startup, login, reservation retrieval and attendance display were verified.

Following the REST API implementation, the application was tested locally and a new executable JAR was successfully generated on 10 December 2026.

All 15 automated tests passed during the latest build.

The latest executable JAR has not yet been independently reverified at runtime under the production profile.

A public HTTPS deployment has not been completed or verified.

## 15. Project Structure

```text
fitcore/
|-- .mvn/
|-- src/
|   |-- main/
|   |   |-- java/com/fitcore/
|   |   |   |-- attendance/
|   |   |   |   |-- Attendance.java
|   |   |   |   |-- AttendanceRepository.java
|   |   |   |   |-- AttendanceService.java
|   |   |   |   `-- AttendanceStatus.java
|   |   |   |-- booking/
|   |   |   |   |-- Booking.java
|   |   |   |   |-- BookingController.java
|   |   |   |   `-- BookingRepository.java
|   |   |   |-- exception/
|   |   |   |-- gymclass/
|   |   |   |   |-- GymClass.java
|   |   |   |   `-- GymClassRepository.java
|   |   |   |-- member/
|   |   |   |   |-- Member.java
|   |   |   |   |-- MemberController.java
|   |   |   |   |-- MemberRepository.java
|   |   |   |   |-- MemberService.java
|   |   |   |   |-- MemberApiController.java
|   |   |   |   |-- MemberApiRequest.java
|   |   |   |   `-- MemberApiResponse.java
|   |   |   |-- trainer/
|   |   |   |-- user/
|   |   |   |-- ClassController.java
|   |   |   |-- HomeController.java
|   |   |   |-- FitcoreApplication.java
|   |   |   `-- SecurityConfig.java
|   |   `-- resources/
|   |       |-- static/
|   |       |   `-- css/
|   |       |-- templates/
|   |       |   `-- error/
|   |       |-- application.properties
|   |       `-- application-prod.properties
|   `-- test/
|       `-- java/com/fitcore/
|           |-- FitcoreApplicationTests.java
|           |-- MemberValidationTest.java
|           `-- AttendanceServiceTest.java
|-- .gitignore
|-- member-api.http
|-- mvnw
|-- mvnw.cmd
|-- pom.xml
`-- README.md
```

The external `application-local.properties` file and generated `target` directory are excluded from version control.

## 16. Version Control

Git and GitHub are used to maintain the application source code and track development changes.

The repository records the initial implementation, production configuration and subsequent documentation and improvements.

Major development stages include:

- Initial gym booking management system implementation.
- Production deployment configuration.
- Environment-based credential management.
- Project documentation and setup instructions.
- Session-based reservation management.
- Session-specific capacity calculations.
- Trainer attendance management.
- Automated testing.
- Member REST API implementation.
- Shared member service layer.
- REST API validation and security testing.
- Updated application documentation and architecture diagram.

The session-based reservation and attendance update was committed as `c93510c` and pushed to the remote `main` branch on 5 December 2026.

Sensitive local configuration files and generated build artifacts are excluded using `.gitignore`.

### GitHub Repository

GitHub username:

```text
thetthentnyi-spec
```

Repository:

https://github.com/thetthentnyi-spec/fitcore

Commit history:

https://github.com/thetthentnyi-spec/fitcore/commits/main/

Repository access is required to view the private source code and commit history.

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
- Concurrent member creation and duplicate email requests have not been independently stress-tested.
- Automated tests cover selected functionality rather than every possible application scenario.
- The REST API currently supports member management only.
- REST API endpoint testing is currently performed manually.
- REST API authentication uses the existing staff login session rather than a separate token-based authentication system.
- The latest packaged application has not been independently reverified under the production profile.
- Security-related API responses may use login redirects or HTML error pages rather than JSON responses.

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
- Automated REST API integration tests.
- REST API endpoints for trainers, classes and reservations.
- API documentation using OpenAPI and Swagger.
- Consistent JSON responses for API-specific security errors.
- Improved concurrency handling and database-level integrity constraints.
- Pagination and filtering for large member datasets.

## 19. Academic Information

- Institution: Dublin Business School
- Programme: Bachelor of Computing
- Module: Advanced Web Development
- Project: FitCore Gym Booking Management System
- Academic Year: 2026/2027
- Student: Nyi Thet Thent
- Student ID: 20059812

## 20. Conclusion

FitCore demonstrates the development of a secure, database-driven web application using Java, Spring Boot, Thymeleaf and PostgreSQL.

The system combines relational database management, session-based reservations, session-specific attendance, server-side validation, role-based security, business logic, automated testing and deployment configuration to support the operational requirements of a fitness centre.

The application also provides a secured REST API for member management using HTTP methods, JSON, Data Transfer Objects and appropriate HTTP status codes.

The web interface and REST API share a common service layer, demonstrating separation of concerns, code reuse and consistent business logic.

All five REST API endpoints were successfully tested, together with six invalid request scenarios and three security scenarios.

The existing automated test suite completed successfully with 15 tests, zero failures, zero errors and zero skipped tests.

The application was successfully packaged as an executable Spring Boot JAR on 10 December 2026.

The project demonstrates the practical application of modern web development principles within a structured and maintainable software solution.
