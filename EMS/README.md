# Event Management System

A full-featured REST API backend for managing events, registrations, and venues. Built with **Spring Boot 3**, **Spring Security + JWT**, and **JPA/Hibernate**.

---

## Tech Stack

- Java 17
- Spring Boot 3.2
- Spring Security + JWT (stateless auth)
- Spring Data JPA + Hibernate
- H2 In-Memory Database (swap for MySQL/PostgreSQL in prod)
- Lombok
- Maven

---

## Quick Start

### Prerequisites
- Java 17+
- Maven 3.8+

### Run the App

```bash
mvn spring-boot:run
```

The API starts on **http://localhost:8080**

H2 Console: **http://localhost:8080/h2-console**
- JDBC URL: `jdbc:h2:mem:emsdb`
- Username: `sa` | Password: *(empty)*

---

## Sample Users (auto-seeded)

| Role      | Email                  | Password  |
|-----------|------------------------|-----------|
| ADMIN     | admin@ems.com          | admin123  |
| ORGANIZER | organizer@ems.com      | org123    |
| USER      | john@ems.com           | user123   |

---

## API Endpoints

### Auth
| Method | Endpoint               | Access  | Description        |
|--------|------------------------|---------|--------------------|
| POST   | /api/auth/register     | Public  | Register new user  |
| POST   | /api/auth/login        | Public  | Login & get JWT    |

### Events
| Method | Endpoint                        | Access              | Description                  |
|--------|---------------------------------|---------------------|------------------------------|
| GET    | /api/events                     | Public              | List all events               |
| GET    | /api/events/available           | Public              | Events with open seats        |
| GET    | /api/events/{id}                | Public              | Get event by ID               |
| GET    | /api/events/search?keyword=     | Public              | Search events by title        |
| GET    | /api/events/category/{category} | Public              | Filter by category            |
| POST   | /api/events                     | ORGANIZER / ADMIN   | Create event                  |
| PUT    | /api/events/{id}                | ORGANIZER / ADMIN   | Update event                  |
| DELETE | /api/events/{id}                | ORGANIZER / ADMIN   | Cancel event                  |
| GET    | /api/events/my-events           | ORGANIZER / ADMIN   | Organizer's own events        |
| GET    | /api/events/between?from=&to=   | Public              | Events in date range          |

### Registrations
| Method | Endpoint                          | Access              | Description                    |
|--------|-----------------------------------|---------------------|--------------------------------|
| POST   | /api/registrations/event/{id}     | Authenticated       | Register for an event          |
| DELETE | /api/registrations/{id}           | Authenticated       | Cancel own registration        |
| GET    | /api/registrations/my             | Authenticated       | My registrations               |
| GET    | /api/registrations/event/{id}     | ORGANIZER / ADMIN   | All registrations for event    |
| GET    | /api/registrations/confirm/{code} | Public              | Look up by confirmation code   |

### Venues
| Method | Endpoint                    | Access  | Description               |
|--------|-----------------------------|---------|---------------------------|
| GET    | /api/venues                 | Public  | List all venues           |
| GET    | /api/venues/{id}            | Public  | Get venue by ID           |
| GET    | /api/venues/city/{city}     | Public  | Filter by city            |
| GET    | /api/venues/capacity/{min}  | Public  | Filter by min capacity    |
| POST   | /api/venues                 | ADMIN   | Create venue              |
| PUT    | /api/venues/{id}            | ADMIN   | Update venue              |
| DELETE | /api/venues/{id}            | ADMIN   | Delete venue              |

---

## Authentication

All protected routes require:
```
Authorization: Bearer <your_jwt_token>
```

---

## Example Requests

### Register
```http
POST /api/auth/register
Content-Type: application/json

{
  "name": "Jane Smith",
  "email": "jane@example.com",
  "password": "pass1234",
  "role": "ORGANIZER"
}
```

### Create Event
```http
POST /api/events
Authorization: Bearer <token>
Content-Type: application/json

{
  "title": "Tech Meetup 2025",
  "description": "Networking event for developers",
  "startDateTime": "2025-06-15T10:00:00",
  "endDateTime": "2025-06-15T18:00:00",
  "location": "Innovation Hub, Bangalore",
  "capacity": 100,
  "ticketPrice": 299.0,
  "category": "NETWORKING"
}
```

### Register for Event
```http
POST /api/registrations/event/1
Authorization: Bearer <token>
```

---

## Event Categories
`CONFERENCE`, `WORKSHOP`, `SEMINAR`, `CONCERT`, `SPORTS`, `NETWORKING`, `OTHER`

## Event Statuses
`UPCOMING`, `ONGOING`, `COMPLETED`, `CANCELLED`

---

## Project Structure

```
src/main/java/com/eventmanagement/
├── config/           # Security config, DataInitializer
├── controller/       # REST controllers
├── dto/              # Request/Response DTOs
├── exception/        # Custom exceptions + GlobalExceptionHandler
├── model/            # JPA entities (User, Event, Registration, Venue)
├── repository/       # Spring Data JPA repositories
├── security/         # JWT utilities + filter
├── service/          # Business logic
└── EventManagementApplication.java
```

---

## Switch to MySQL (Production)

Update `application.properties`:
```properties
spring.datasource.url=jdbc:mysql://localhost:3306/emsdb
spring.datasource.username=root
spring.datasource.password=yourpassword
spring.datasource.driver-class-name=com.mysql.cj.jdbc.Driver
spring.jpa.database-platform=org.hibernate.dialect.MySQLDialect
spring.jpa.hibernate.ddl-auto=update
```

Add MySQL dependency to `pom.xml`:
```xml
<dependency>
    <groupId>com.mysql</groupId>
    <artifactId>mysql-connector-j</artifactId>
    <scope>runtime</scope>
</dependency>
```
