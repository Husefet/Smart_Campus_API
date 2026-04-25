# Smart Campus Sensor & Room Management API

RESTful API coursework project built with Java, Maven, and JAX-RS (Jersey).  
The system manages rooms, sensors assigned to rooms, and per-sensor reading history in memory.

## Project Overview

This API provides:
- Room management (`/api/v1/rooms`)
- Sensor management and filtering (`/api/v1/sensors`)
- Sensor reading sub-resource operations (`/api/v1/sensors/{sensorId}/readings`)
- Centralized JSON error handling via custom exceptions + mappers
- Request/response logging using JAX-RS filters

All data is stored in Java collections (`ConcurrentHashMap`, `ArrayList`, `List`, `Map`).  
No database and no Spring Boot are used.

## Technology Stack

- Java 17
- Maven
- JAX-RS (Jersey)
- Grizzly HTTP server (embedded)
- Jackson JSON support

## How To Build and Run

1. Open terminal in project root:
   ```bash
   cd smart-campus-api
   ```
2. Build project:
   ```bash
   mvn clean package
   ```
3. Start API:
   ```bash
   mvn exec:java
   ```
4. Base URL:
   ```text
   http://localhost:8080/api/v1
   ```

## API Design (High Level)

- Base path is configured as `@ApplicationPath("/api/v1")`.
- Discovery endpoint is available on:
  - `GET /api/v1`
  - `GET /api/v1/discovery`
- `RoomResource` manages room operations.
- `SensorResource` manages sensor operations and filtering.
- `SensorReadingResource` is used as a sub-resource for nested readings.
- `SmartCampusRepository` is the central in-memory store (thread-safe maps).

## Endpoint Documentation

### Discovery
- `GET /api/v1`
- `GET /api/v1/discovery`

### Rooms
- `GET /api/v1/rooms`
- `POST /api/v1/rooms`
- `GET /api/v1/rooms/{roomId}`
- `DELETE /api/v1/rooms/{roomId}`

### Sensors
- `GET /api/v1/sensors`
- `GET /api/v1/sensors?type=CO2`
- `POST /api/v1/sensors`

### Sensor Readings (Sub-resource)
- `GET /api/v1/sensors/{sensorId}/readings`
- `POST /api/v1/sensors/{sensorId}/readings`

## Sample cURL Commands (Successful Flows)

```bash
# 1) Discovery
curl -X GET http://localhost:8080/api/v1

# 2) List rooms
curl -X GET http://localhost:8080/api/v1/rooms

# 3) Create room
curl -X POST http://localhost:8080/api/v1/rooms \
  -H "Content-Type: application/json" \
  -d '{
    "id": "LIB-301",
    "name": "Library Quiet Study",
    "capacity": 40
  }'

# 4) Create sensor
curl -X POST http://localhost:8080/api/v1/sensors \
  -H "Content-Type: application/json" \
  -d '{
    "id": "TEMP-001",
    "type": "Temperature",
    "status": "ACTIVE",
    "currentValue": 22.5,
    "roomId": "LIB-301"
  }'

# 5) Filter sensors by type
curl -X GET "http://localhost:8080/api/v1/sensors?type=temperature"

# 6) Add reading
curl -X POST http://localhost:8080/api/v1/sensors/TEMP-001/readings \
  -H "Content-Type: application/json" \
  -d '{
    "id": "READ-001",
    "timestamp": 1715200000000,
    "value": 25.7
  }'

# 7) Get reading history
curl -X GET http://localhost:8080/api/v1/sensors/TEMP-001/readings
```

## Error Response Format

All errors are returned in JSON:

```json
{
  "error": "Message here",
  "status": 409,
  "path": "rooms/LIB-301"
}
```

## Error Scenarios (Examples)

- `409 Conflict` when deleting a room that still has assigned sensors (`RoomNotEmptyException`)
- `422 Unprocessable Entity` when creating a sensor with non-existing `roomId` (`LinkedResourceNotFoundException`)
- `403 Forbidden` when posting a reading to a sensor in `MAINTENANCE` (`SensorUnavailableException`)
- `404 Not Found` for missing room/sensor resources (`ResourceNotFoundException`)
- `500 Internal Server Error` for unexpected errors (`GlobalExceptionMapper`)

## Video Demonstration Link

- Publish your max-10-minute demo video and paste the final public URL here before submission.

## Coursework Theory Questions and Answers

### Part 1 - Question 1
**JAX-RS Resource lifecycle and impact on in-memory data**

JAX-RS resource classes are request-scoped by default in most implementations, so a new instance may be created per request. If data is stored in normal instance fields, it can be lost between requests. For in-memory persistence, data should be held in static repositories, singleton services, or application-scoped components. Because multiple requests can run concurrently, race conditions are possible unless thread-safe structures (such as `ConcurrentHashMap`) or synchronized access patterns are used.

### Part 1 - Question 2
**Why HATEOAS is advanced and useful**

HATEOAS means responses include navigational links, not only raw data. This lets clients discover valid next actions dynamically, reducing hard-coded endpoint knowledge and dependency on static documentation. It improves API discoverability and long-term evolvability.

### Part 2 - Question 1
**Returning room IDs only vs full objects**

Returning only IDs reduces payload size and bandwidth usage but often requires additional client requests to fetch details. Returning full objects increases payload size yet lowers follow-up calls and simplifies client logic. In larger systems, summary/detail models, filtering, and pagination usually give the best balance.

### Part 2 - Question 2
**Is DELETE idempotent?**

Yes, DELETE is idempotent in REST semantics. The first request removes the resource; repeated DELETE calls should not further change server state. A repeat call can validly return `404 Not Found` or `204 No Content` depending on API policy, while still being idempotent.

### Part 3 - Question 1
**Why use `@Consumes(MediaType.APPLICATION_JSON)`**

`@Consumes` defines accepted request body media types. If an endpoint expects JSON and a client sends `text/plain` or XML, JAX-RS may fail content negotiation or body conversion and return `415 Unsupported Media Type`. This makes the contract explicit and prevents ambiguous parsing behavior.

### Part 3 - Question 2
**Why query param filtering is better than path filtering**

Paths usually identify resources/hierarchy, while query parameters represent filtering, searching, sorting, and pagination over collections. Therefore `/sensors?type=CO2` is semantically cleaner and more extensible than `/sensors/type/CO2`.

### Part 4 - Question 1
**Sub-resource locator benefits**

Sub-resource locators separate nested concerns into dedicated classes. `SensorResource` handles sensors; `SensorReadingResource` handles reading history. This improves single responsibility, readability, testability, and maintainability as APIs grow.

### Part 5 - Question 1
**Why 422 is more accurate than 404 in linked ID validation**

`404` means target endpoint/resource is missing. In this case, the endpoint exists and payload format is valid, but business validation fails because the linked `roomId` does not exist. `422 Unprocessable Entity` better communicates that semantic rule violation.

### Part 5 - Question 2
**Why exposing Java stack traces is risky**

Stack traces can reveal internal package structure, class names, framework details, file paths, and execution flow. Attackers can leverage this metadata to identify vulnerable components and craft targeted exploits. APIs should return sanitized error responses instead.

### Part 5 - Question 3
**Why use JAX-RS filters for logging**

Logging is a cross-cutting concern. Filters provide centralized, consistent request/response logging for all endpoints with minimal duplication. Writing logger statements inside every method increases repetition, inconsistency risk, and maintenance burden.

## Project Structure

```text
smart-campus-api/
 ├── pom.xml
 ├── README.md
 └── src/main/java/com/example/smartcampus/
      ├── SmartCampusApplication.java
      ├── Main.java
      ├── model/
      │    ├── Room.java
      │    ├── Sensor.java
      │    └── SensorReading.java
      ├── repository/
      │    └── SmartCampusRepository.java
      ├── resource/
      │    ├── DiscoveryResource.java
      │    ├── RoomResource.java
      │    ├── SensorResource.java
      │    └── SensorReadingResource.java
      ├── exception/
      │    ├── RoomNotEmptyException.java
      │    ├── LinkedResourceNotFoundException.java
      │    ├── SensorUnavailableException.java
      │    ├── ResourceNotFoundException.java
      │    └── ErrorResponse.java
      ├── mapper/
      │    ├── BadRequestExceptionMapper.java
      │    ├── RoomNotEmptyExceptionMapper.java
      │    ├── LinkedResourceNotFoundExceptionMapper.java
      │    ├── SensorUnavailableExceptionMapper.java
      │    ├── ResourceNotFoundExceptionMapper.java
      │    └── GlobalExceptionMapper.java
      └── filter/
           └── ApiLoggingFilter.java
```
