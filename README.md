Task Tracking Application
This repository contains a Java / Spring Boot backend paired with a native, framework-free HTML/CSS/JS frontend for tracking projects, tasks, and team comments. It was built as a clean, efficient demonstration of decoupled architecture using standard REST conventions and Spring Security.

Technology Stack Backend: Java 21 + Spring Boot 3.x
Security: Spring Security (HTTP Basic Authentication + BCrypt hashing)

Persistence: Spring Data JPA / Hibernate

Database: H2 In-Memory Database (zero configuration needed)

Documentation: SpringDoc / Swagger UI

Notifications: Spring Mail

Frontend: Vanilla HTML5, Semantic CSS3, and Modern JavaScript (fetch API, no build step required)

Getting Started Prerequisites Java 17 or higher
Maven 3.x

Running the Application Clone the repository and run the application using the Maven wrapper:

Bash git clone https://github.com/orkidagjeli/TestFacilization.git cd TestFacilization mvn spring-boot:run The server launches locally on port 8081.

Access Points Web UI Portal: http://localhost:8081/login.html

API Documentation (Swagger): http://localhost:8081/swagger-ui.html

H2 Console: http://localhost:8081/h2-console

JDBC URL: jdbc:h2:mem:testdb

User: sa

Password: (Leave blank)

Authentication Flow This application implements state-free HTTP Basic Authentication.
Sign In: The frontend collects credentials and encodes them into a standard Base64 string: base64(email:password).

Session Persistence: This token is retained on the client side inside sessionStorage.

Request Lifecycle: The token is manually appended via an Authorization: Basic header to every subsequent HTTP fetch request.

Validation: Because there are no server-side sessions, the backend transparently validates credentials against the database on every individual incoming request.

Note on Role Boundaries: View-level restrictions (such as accessing the admin panel vs. a standard workspace view) are evaluated strictly on the frontend by matching the authenticated user's email against a hardcoded list of administrators. While endpoint protection is enforced globally by Spring Security, role-based backend authorization (HAS_ROLE) is planned for a future release.

Data Model Relationships Users Entity: Contains identification fields including an auto-generated id, a unique username, a unique email address, a BCrypt-hashed password string, and a createdAt timestamp.

Projects Entity: Contains a project id, the name text, a description text, a createdAt timestamp, and an owner id mapping directly back to the Users entity.

Tasks Entity: Contains a task id, a title, a detailed description, a status field limited to TODO, IN_PROGRESS, or COMPLETED, a priority field limited to LOW, MEDIUM, or HIGH, a dueDate, a createdAt timestamp, a project id mapping back to the Projects container, and an assignee id mapping back to the assigned User.

Comments Entity: Contains a comment id, the text content, a createdAt timestamp, a task id mapping to the parent Task, and a user id mapping to the authoring User.

Operational Domain Rules A single user can own multiple projects.

A single project acts as a parent container holding many tasks.

A single task belongs exclusively to one project, maps to one assigned user at a time, and holds an open-ended collection of comments.

A single comment belongs to one specific task and is tied to the profile of the user who published it.

API Reference All routes—excluding /api/auth/register and static asset pages—require a valid Basic Auth header: Authorization: Basic base64(email:password)
Authentication Endpoints POST Request to /api/auth/register

Requirements: Public access, no authentication header required.

Operation: Provisions and saves a brand new user account to the system database.

GET Request to /api/auth/me

Requirements: Requires a valid Basic Authentication header.

Operation: Evaluates the client credentials against the database, confirms a valid identity, and drops back the active user profile data payload. This endpoint doubles as a credential validation check on page load.

User Endpoints POST Request to /api/users

Operation: Creates a new user resource inside the database.

GET Request to /api/users/{id}

Operation: Locates and fetches a single specific user profile using their numerical id path variable.

GET Request to /api/users

Operation: Fetches a collection of all registered system users using Spring Data pagination parameters.

GET Request to /api/users/{userId}/tasks

Operation: Isolates and returns a complete listing of tasks currently assigned to the target user ID.

Project Endpoints POST Request to /api/projects?userId={id}

Operation: Creates a brand new project record attached to the designated owner user ID passed in the query parameter.

GET Request to /api/projects/{id}

Operation: Extracts and presents details for a single target project using its identifier.

GET Request to /api/projects?page=0&size=10

Operation: Pulls a paginated block array containing projects configured in the system.

PUT Request to /api/projects/{id}

Operation: Updates mutable textual data components of an existing project record.

DELETE Request to /api/projects/{id}

Operation: Completely and permanently deletes a project record from storage.

Task Endpoints POST Request to /api/projects/{projectId}/tasks?userId={id}

Operation: Generates a brand new task item embedded within a specific parent project, tracking assignment onto a specific user target.

GET Request to /api/tasks/{id}

Operation: Returns structural core metadata for a unique task entity.

GET Request to /api/projects/{projectId}/tasks

Operation: Queries and presents all individual task items tied to a chosen project container.

PUT Request to /api/tasks/{id}

Operation: Processes updates to task parameters, which handles modifying textual titles, shift deadlines, alter priority levels, or progress workflow status.

DELETE Request to /api/tasks/{id}

Operation: Drops and deletes a task item from system memory.

GET Request to /api/tasks/due-today

Operation: Scans the task dataset and narrows down instances whose execution deadlines align with the current system date.

GET Request to /api/tasks/search

Operation: Evaluates an arbitrary combination of filters via URL query strings to dynamically fetch tasks.

Task Search Parameters The task search endpoint handles processing parameters dynamically. All parameters are entirely optional:

The query parameter handles partial, case-insensitive string lookups evaluated across both task titles and description texts.

The status parameter enforces an exact match filter against the states TODO, IN_PROGRESS, or COMPLETED.

The priority parameter enforces an exact match filter against the values LOW, MEDIUM, or HIGH.

Omitted fields evaluate as structural logical matches (1=1) and pass through the database search routine without altering results.

Comment Endpoints POST Request to /api/tasks/{taskId}/comments

Operation: Accepts a text payload to create a timestamped comment record assigned to the specified task and signed-in user.

GET Request to /api/tasks/{taskId}/comments

Operation: Queries and returns the full sequential chain of comment text elements linked directly to the designated task identifier.

Implemented Features This implementation includes four features from the advanced extension backlog:
HTTP Basic Auth Integration: Lightweight, stateless verification profile requiring minimal administrative boilerplate.

Advanced Runtime Search Engine: Implemented via Spring Data Specifications. The search architecture constructs SQL WHERE clauses conditionally at runtime rather than relying on bloated repository declarations.

Task-Level Comment Streams: Adds collaboration layers, exposing a context-aware commentary window directly inside task modals.

Automated Notification Triggers: Integrated with Spring Mail. When a task is assigned, an automatic message dispatch is prepared for the assignee. (Note: Requires local configuration of SMTP transport values within application.properties to process mail delivery).

Limitations & Technical Debt Client-Side Authorization: Role validation is performed inside JavaScript layouts. Server-side security checks (PreAuthorize) are not yet active.
Database Volatility: The persistence profile uses H2 configured for create-drop execution. The relational database schema wipes entirely whenever the app restarts.

Schema Evolution: The application relies on Hibernate's implicit DDL generation features. Future iterations will include structured migration steps managed via Flyway or Liquibase.

Testing Coverage: Automated Unit/Integration tests (JUnit, MockMvc) are absent; API verification was completed manually using Postman and Swagger UI.

Project Architecture The codebase follows standard Spring Boot layered design conventions alongside static web presentation files:
Controller Layer: Houses the REST API presentation endpoints. These classes manage HTTP traffic mappings, parameter decoding, and response generation while remaining free of business rules.

Service Layer: Manages the core business domain execution rules. Orchestrates validation, cross-entity coordination, search logic mapping, and programmatic mail generation.

Repositories Layer: Provides the data persistence abstraction layer built using Spring Data JPA. These interfaces generate native SQL commands directly against H2.

Model Layer: Declares the structure of the relational tables via persistent database entities.

DTO Layer: Manages decoupled request and response data structures to safely pipe data between layers without exposing foundational internal structures.

Security Module: Configures custom authentication behaviors via the UserDetailsService implementation and hooks up endpoint security rules inside SecurityConfig.

Specifications Submodule: Houses the runtime TaskSpecification criteria tools that build dynamic conditions for database search filtering.

Resources Module: Manages execution configuration properties alongside static assets, exposing framework-free login and workspace screens.
