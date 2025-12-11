# Flight Reservation (Console App)

Small Java console application that simulates a simple flight reservation system.

It was built to practice / showcase:

- Object-oriented design (Flight, Reservation, FlightService)
- In-memory data management using lists
- Basic console-based user interface
- Unit testing with JUnit 5

## Tech Stack

- Java 17
- Maven
- JUnit 5

## Features

- Search available flights by **destination** and **date**
- Book seats on a selected flight
- View all reservations for a given customer
- In-memory storage for flights and reservations (no database)

## How it works

### Domain

- `Flight`
  - `flightNumber` (String)
  - `destination` (String)
  - `departureTime` (LocalDateTime)
  - `availableSeats` (int)

- `Reservation`
  - `customerName` (String)
  - `flight` (Flight)
  - `seatsBooked` (int)

### Service

`FlightService` handles:

- `List<Flight> searchFlights(String destination, LocalDateTime date)`
  - Matches flights by destination (case-insensitive) and **calendar date**.
  - Filters out flights with zero available seats.

- `Reservation bookFlight(String customerName, Flight flight, int seats)`
  - Validates input and available seats.
  - Updates `availableSeats` on the flight.
  - Does **not** allow overbooking (throws `IllegalArgumentException` instead of going below zero).

- `List<Reservation> findReservationsForCustomer(String customerName)`
  - Returns all reservations for a given customer (case-insensitive).

Flights are stored in-memory using `List<Flight>`. For demo purposes, a few flights are pre-loaded in the default constructor.

### Console UI

`FlightReservationApp` provides a small menu:

1. Search flights  
2. Book a flight  
3. View my reservations  
4. Exit  

User interaction is via `Scanner` on the console.

## Running the app

Requirements:

- JDK 17+
- Maven

Build and run tests:

```bash
mvn clean test
```

Run the console application:

```bash
mvn exec:java
```

(or run `FlightReservationApp.main()` from your IDE.)

## Tests

The tests in `FlightServiceTest` cover:

- Searching flights by destination and date
- Searching when no flights match
- Booking seats decreases available seats correctly
- Booking more seats than available is rejected
- Looking up reservations by customer

## Real-life considerations

For a real production system, this would evolve into:

- A REST API (Spring Boot) exposing endpoints for searching and booking flights
- Persistent storage (e.g., PostgreSQL) instead of in-memory lists
- Validation and error handling mapped to HTTP status codes
- Authentication/authorization around booking and viewing reservations
- Frontend (React / Angular) or a mobile app calling the backend API

This console version keeps the core logic focused and easy to reason about, while still reflecting typical service-layer patterns used in real systems.
