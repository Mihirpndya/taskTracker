# Task Tracker API

A RESTful Spring Boot API for a lightweight task management tool. Users belong to projects and can be assigned tasks within those projects.

## Table of Contents

- [Features](#features)
- [Prerequisites](#prerequisites)
- [Project Setup](#project-setup)
- [Running the Application](#running-the-application)
- [API Documentation](#api-documentation)
- [Database Access](#database-access)
- [Configuration](#configuration)
- [Testing](#testing)
- [Project Structure](#project-structure)
- [Sample API Requests](#sample-api-requests)

## Features

- **Project Management**: Create, read, update, and delete projects
- **User Management**: Manage users with unique email addresses and roles
- **Task Management**: Create and manage tasks with status (TODO, IN_PROGRESS, DONE) and priority (LOW, MEDIUM, HIGH)
- **Relationships**: 
  - One-to-Many: Project → Tasks
  - Many-to-One: User → Tasks (as assignees)
- **Pagination & Sorting**: All list endpoints support pagination
- **Validation**: Bean validation for all request DTOs
- **Error Handling**: Global exception handler with structured error responses
- **OpenAPI 3.0**: Complete API specification
- **H2 Database**: In-memory database for easy testing
- **Swagger UI**: Auto-generated Swagger documentation

## Prerequisites

- Java 17 or later
- Maven 3.6.0 or later
- Git (for cloning the repository)

## Project Setup

### 1. Clone the Repository

```bash
git clone <repository-url>
cd taskTracker
```

### 2. Install Dependencies

The project uses Maven for dependency management. Dependencies are configured in `pom.xml`.

Key dependencies:
- Spring Boot 4.0.6
- Spring Data JPA
- Spring Validation
- H2 Database
- Lombok
- springdoc-openapi (for OpenAPI/Swagger support)

## Running the Application

### 1. Build the Project

```bash
mvn clean package
```

Or build without running tests:

```bash
mvn clean package -DskipTests
```

### 2. Run the Application

```bash
mvn spring-boot:run
```

Or using the Maven wrapper:

```bash
./mvnw spring-boot:run
```

Or run the packaged JAR:

```bash
java -jar target/taskTracker-0.0.1-SNAPSHOT.jar
```

The application will start on `http://localhost:8080`

### 3. Verify Application is Running

```bash
curl -X GET http://localhost:8080/api/info
```

Expected response:
```json
{
  "name": "Task Tracker API",
  "version": "1.0.0"
}
```

## API Documentation

### Swagger UI

Once the application is running, access the interactive API documentation at:

```
http://localhost:8080/swagger-ui.html
```

### OpenAPI Specification

The OpenAPI 3.0 specification is available at:

```
http://localhost:8080/v3/api-docs
```

The YAML specification file is also included in the project root: `openapi.yaml`

## Database Access

### H2 Console

Access the H2 database console at:

```
http://localhost:8080/h2-console
```

**Connection Details:**
- JDBC URL: `jdbc:h2:mem:taskDB`
- Username: `sa`
- Password: (leave blank)

### Database Configuration

Configuration is in `application.properties`:

```properties
spring.datasource.url=jdbc:h2:mem:taskDB
spring.datasource.driverClassName=org.h2.Driver
spring.jpa.hibernate.ddl-auto=create-drop
```

Tables are automatically created on application startup and dropped on shutdown (development mode).

## Configuration

### Application Properties

Edit `src/main/resources/application.properties` to configure:

```properties
# Application Metadata
app.name=Task Tracker API
app.version=1.0.0

# Task Configuration
task.default-priority=MEDIUM

# Pagination Configuration
pagination.default-page-size=10
```

### External Configuration at Runtime

You can override properties at runtime:

```bash
java -jar target/taskTracker-0.0.1-SNAPSHOT.jar \
  --app.name="My Task Tracker" \
  --task.default-priority=HIGH \
  --pagination.default-page-size=20
```

## Testing

### Run All Tests

```bash
mvn test
```

### Unit Tests

Location: `src/test/java/com/mihir/taskTracker/service/`

- `ProjectServiceTest.java` - Tests for ProjectService
- `UserServiceTest.java` - Tests for UserService
- `TaskServiceTest.java` - Tests for TaskService

Run unit tests only:

```bash
mvn test -Dtest=*ServiceTest
```

### Integration Tests

Location: `src/test/java/com/mihir/taskTracker/`

- `TaskTrackerApplicationIntegrationTest.java` - End-to-end integration tests with MockMvc

Features tested:
- Project CRUD operations
- User CRUD operations
- Task creation and assignment
- Task status updates and filtering
- Pagination
- Validation error handling
- Email uniqueness validation
- Resource not found scenarios

Run integration tests:

```bash
mvn test -Dtest=*IntegrationTest
```

### Test Coverage

- Unit tests cover all service layer operations with mocked repositories
- Integration tests verify end-to-end API functionality
- Validation and error handling are thoroughly tested

## Project Structure

```
taskTracker/
├── src/
│   ├── main/
│   │   ├── java/com/mihir/taskTracker/
│   │   │   ├── entity/
│   │   │   │   ├── Project.java
│   │   │   │   ├── User.java
│   │   │   │   ├── Task.java
│   │   │   │   ├── TaskStatus.java (enum)
│   │   │   │   └── TaskPriority.java (enum)
│   │   │   ├── dto/
│   │   │   │   ├── ProjectDTO.java
│   │   │   │   ├── ProjectResponseDTO.java
│   │   │   │   ├── UserDTO.java
│   │   │   │   ├── UserResponseDTO.java
│   │   │   │   ├── TaskDTO.java
│   │   │   │   ├── TaskResponseDTO.java
│   │   │   │   ├── InfoDTO.java
│   │   │   │   └── ErrorResponseDTO.java
│   │   │   ├── repository/
│   │   │   │   ├── ProjectRepository.java
│   │   │   │   ├── UserRepository.java
│   │   │   │   └── TaskRepository.java
│   │   │   ├── service/
│   │   │   │   ├── ProjectService.java
│   │   │   │   ├── UserService.java
│   │   │   │   ├── TaskService.java
│   │   │   │   ├── ResourceNotFoundException.java
│   │   │   │   └── EmailAlreadyExistsException.java
│   │   │   ├── controller/
│   │   │   │   ├── ProjectController.java
│   │   │   │   ├── UserController.java
│   │   │   │   ├── TaskController.java
│   │   │   │   └── InfoController.java
│   │   │   ├── exception/
│   │   │   │   └── GlobalExceptionHandler.java
│   │   │   └── TaskTrackerApplication.java
│   │   └── resources/
│   │       └── application.properties
│   └── test/
│       └── java/com/mihir/taskTracker/
│           ├── service/
│           │   ├── ProjectServiceTest.java
│           │   ├── UserServiceTest.java
│           │   └── TaskServiceTest.java
│           └── TaskTrackerApplicationIntegrationTest.java
├── pom.xml
├── openapi.yaml
└── README.md
```

## Sample API Requests

### Base URL

```
http://localhost:8080
```

### Projects Endpoints

#### Create a Project

```bash
curl -X POST http://localhost:8080/api/projects \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Mobile App Development",
    "description": "Development of the new mobile application"
  }'
```

#### Get All Projects (Paginated)

```bash
curl -X GET "http://localhost:8080/api/projects?page=0&size=10"
```

#### Get Project by ID

```bash
curl -X GET http://localhost:8080/api/projects/1
```

#### Update Project

```bash
curl -X PUT http://localhost:8080/api/projects/1 \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Mobile App Development - Updated",
    "description": "Updated description"
  }'
```

#### Delete Project

```bash
curl -X DELETE http://localhost:8080/api/projects/1
```

### Users Endpoints

#### Create a User

```bash
curl -X POST http://localhost:8080/api/users \
  -H "Content-Type: application/json" \
  -d '{
    "name": "John Doe",
    "email": "john.doe@example.com",
    "role": "DEVELOPER"
  }'
```

#### Get All Users (Paginated)

```bash
curl -X GET "http://localhost:8080/api/users?page=0&size=10"
```

#### Get User by ID

```bash
curl -X GET http://localhost:8080/api/users/1
```

#### Update User

```bash
curl -X PUT http://localhost:8080/api/users/1 \
  -H "Content-Type: application/json" \
  -d '{
    "name": "John Doe Updated",
    "email": "john.doe.updated@example.com",
    "role": "DEVELOPER"
  }'
```

#### Delete User

```bash
curl -X DELETE http://localhost:8080/api/users/1
```

### Tasks Endpoints

#### Create a Task

```bash
curl -X POST http://localhost:8080/api/tasks \
  -H "Content-Type: application/json" \
  -d '{
    "title": "Implement login feature",
    "status": "TODO",
    "priority": "HIGH",
    "projectId": 1,
    "assigneeId": 1,
    "dueDate": "2024-12-31"
  }'
```

#### Get All Tasks (Paginated)

```bash
curl -X GET "http://localhost:8080/api/tasks?page=0&size=10"
```

#### Get All Tasks with Filters

```bash
# Filter by project
curl -X GET "http://localhost:8080/api/tasks?projectId=1&page=0&size=10"

# Filter by status
curl -X GET "http://localhost:8080/api/tasks?status=TODO&page=0&size=10"

# Filter by both
curl -X GET "http://localhost:8080/api/tasks?projectId=1&status=IN_PROGRESS&page=0&size=10"
```

#### Get Task by ID

```bash
curl -X GET http://localhost:8080/api/tasks/1
```

#### Update Task (Change Status)

```bash
curl -X PUT http://localhost:8080/api/tasks/1 \
  -H "Content-Type: application/json" \
  -d '{
    "title": "Implement login feature",
    "status": "IN_PROGRESS",
    "priority": "HIGH",
    "projectId": 1,
    "assigneeId": 1,
    "dueDate": "2024-12-31"
  }'
```

#### Get Tasks by Project

```bash
curl -X GET "http://localhost:8080/api/projects/1/tasks?page=0&size=10"
```

#### Delete Task

```bash
curl -X DELETE http://localhost:8080/api/tasks/1
```

### Info Endpoint

#### Get Application Info

```bash
curl -X GET http://localhost:8080/api/info
```

Expected response:
```json
{
  "name": "Task Tracker API",
  "version": "1.0.0"
}
```

## Error Response Examples

### Validation Error (400 Bad Request)

```bash
curl -X POST http://localhost:8080/api/projects \
  -H "Content-Type: application/json" \
  -d '{"name": "", "description": "Test"}'
```

Response:
```json
{
  "status": 400,
  "message": "Project name is required",
  "error": "Validation Error",
  "timestamp": "2024-01-15T10:30:00",
  "path": "/api/projects"
}
```

### Resource Not Found (404)

```bash
curl -X GET http://localhost:8080/api/projects/999
```

Response:
```json
{
  "status": 404,
  "message": "Project not found with id: 999",
  "error": "Resource Not Found",
  "timestamp": "2024-01-15T10:30:00",
  "path": "/api/projects/999"
}
```

### Email Already Exists (409 Conflict)

```bash
curl -X POST http://localhost:8080/api/users \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Duplicate User",
    "email": "existing@example.com",
    "role": "QA"
  }'
```

Response:
```json
{
  "status": 409,
  "message": "Email already exists: existing@example.com",
  "error": "Email Already Exists",
  "timestamp": "2024-01-15T10:30:00",
  "path": "/api/users"
}
```

## Additional Notes

### Default Priority

When creating a task without specifying a priority, it defaults to the value configured in `application.properties`:

```properties
task.default-priority=MEDIUM
```

### Pagination

All list endpoints support pagination with the following parameters:

- `page`: Zero-indexed page number (default: 0)
- `size`: Number of items per page (default: 10, configurable via `pagination.default-page-size`)

Response format:
```json
{
  "content": ["..."],
  "totalElements": 100,
  "totalPages": 10,
  "size": 10,
  "number": 0
}
```

### Relationships & Constraints

- **Project → Tasks**: One-to-Many relationship. Deleting a project cascades deletion to all its tasks.
- **User → Tasks**: Many-to-One relationship. A task can be assigned to zero or one user.
- **Email Uniqueness**: User email addresses must be unique across the system.

## Troubleshooting

### Port Already in Use

If port 8080 is already in use:

```bash
mvn spring-boot:run -Dspring-boot.run.arguments="--server.port=8081"
```

### Database Issues

If you encounter database-related issues:

1. The H2 database is in-memory, so all data is lost when the application stops
2. Check the H2 console at `http://localhost:8080/h2-console` to verify tables are created
3. Check application logs for SQL errors

### Test Failures

Ensure all tests pass:

```bash
mvn clean test
```

If tests fail:
- Verify Java version is 21 or later: `java -version`
- Ensure Maven dependencies are downloaded: `mvn dependency:resolve`
- Check that ports are available for integration tests

## License

This project is provided as-is for educational purposes.

## Running with Docker (Bonus)

### Build Docker Image

```bash
# First, build the JAR file
mvn clean package

# Build the Docker image
docker build -t task-tracker-api:latest .
```

### Run with Docker

```bash
docker run -d -p 8080:8080 --name task-tracker-api task-tracker-api:latest
```

### Run with Docker Compose

```bash
# Start the application
docker-compose up -d

# View logs
docker-compose logs -f task-tracker-api

# Stop the application
docker-compose down
```

### Docker Environment Variables

The following environment variables can be set in `docker-compose.yml` or via `docker run`:

```
APP_NAME=Task Tracker API
APP_VERSION=1.0.0
TASK_DEFAULT_PRIORITY=MEDIUM
PAGINATION_DEFAULT_PAGE_SIZE=10
JAVA_OPTS=-Xmx512m -Xms256m
```

### Verify Docker Container

```bash
# Check container status
docker ps

# Access the API
curl -X GET http://localhost:8080/api/info

# View logs
docker logs task-tracker-api

# Execute command in container
docker exec task-tracker-api curl http://localhost:8080/api/info
```

## Support

For issues, questions, or contributions, please refer to the project documentation or contact the development team.


