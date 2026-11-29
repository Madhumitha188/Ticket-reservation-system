# StageFront – High-Throughput Event Ticketing & Capacity Management

A ready-to-open Java 17 / Spring Boot microservices starter project for the PS006 assignment.

## Included services

| Application | Port | Purpose |
|---|---:|---|
| Eureka Server | 8761 | Service registry |
| API Gateway | 8080 | Central routing and JWT validation |
| User Service | 8083 | Registration, login and JWT issuance |
| Event Service | 8081 | Event create, update and listing |
| Booking Service | 8082 | Inventory, booking and cancellation |

Each data-owning service uses its own local H2 database. H2 data is stored under that service's `data/` directory.

## Requirements

- JDK 17+
- Apache Maven 3.9+
- Internet connection on the first build (Maven downloads dependencies)

## Run in IntelliJ / STS

1. Extract this ZIP.
2. Open the extracted `StageFront-Event-Ticketing-System` folder as a Maven project.
3. Wait for Maven dependencies to finish downloading.
4. Run these main classes, in this order:
   - `com.stagefront.eureka.EurekaServerApplication`
   - `com.stagefront.user.UserServiceApplication`
   - `com.stagefront.event.EventServiceApplication`
   - `com.stagefront.booking.BookingServiceApplication`
   - `com.stagefront.gateway.ApiGatewayApplication`
5. Open `http://localhost:8761` to see registered services.

Alternatively, from the extracted root folder, build everything:
```bash
mvn clean package
```
Then run each service in a separate terminal:
```bash
java -jar eureka-server/target/eureka-server-1.0.0.jar
java -jar user-service/target/user-service-1.0.0.jar
java -jar event-service/target/event-service-1.0.0.jar
java -jar booking-service/target/booking-service-1.0.0.jar
java -jar api-gateway/target/api-gateway-1.0.0.jar
```

## Test the complete flow (through Gateway port 8080)

### 1. Register
`POST http://localhost:8080/users/register`
```json
{"username":"demo","password":"demo123"}
```

### 2. Login and copy the token
`POST http://localhost:8080/users/login`
```json
{"username":"demo","password":"demo123"}
```
Response contains `token`. Use it in subsequent requests:
`Authorization: Bearer YOUR_TOKEN`

### 3. Create an event
`POST http://localhost:8080/events`
```json
{"name":"StageFront Live Concert","venue":"City Arena","eventDate":"2027-01-15T19:00:00","totalSeats":100}
```

### 4. Add booking inventory for that event
For this demonstration, inventory is initialized separately in Booking Service:
`POST http://localhost:8080/bookings/inventory`
```json
{"eventId":1,"totalSeats":100}
```
Use the actual event ID returned by the Event Service.

### 5. Book tickets
`POST http://localhost:8080/bookings`
```json
{"eventId":1,"userId":"demo","quantity":2}
```

### 6. List bookings
`GET http://localhost:8080/bookings`

### 7. Cancel a booking
`DELETE http://localhost:8080/bookings/1`

### 8. List events
`GET http://localhost:8080/events`

## Direct H2 console access (optional)

- Event DB: `http://localhost:8081/h2-console`
- Booking DB: `http://localhost:8082/h2-console`
- User DB: `http://localhost:8083/h2-console`

JDBC URL: `jdbc:h2:file:./data/<database-name>` (see each service's application.properties). Username `sa`, blank password.

## Important project notes

- The Gateway allows only `/users/register` and `/users/login` without a token. All other routed API requests require a valid signed JWT.
- The demo uses one shared secret in configuration for token signing and validation. Change it and keep it identical in User Service and Gateway before real deployment.
- Booking inventory is maintained by Booking Service and initialized with `/bookings/inventory` for a created event. This keeps the demonstration self-contained; a production implementation would coordinate event publication and inventory creation automatically.
- Booking inventory updates use a database pessimistic write lock inside a transaction to prevent two concurrent requests from overselling the same inventory row. This is a teaching/demo implementation, not a production-grade flash-sale platform.
- Passwords are stored using BCrypt. For a real deployment, use HTTPS, secret management, rate limiting, refresh/revocation strategy, observability, and stronger authorization roles.
