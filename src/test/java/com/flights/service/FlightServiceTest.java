package com.flights.service;

import com.flights.model.Flight;
import com.flights.model.Reservation;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class FlightServiceTest {

    @Test
    void searchFlights_returnsMatchingFlightsByDestinationAndDate() {
        LocalDateTime dateTime = LocalDateTime.of(2025, 1, 10, 10, 0);
        Flight f1 = new Flight("AB123", "Paris", dateTime, 10);
        Flight f2 = new Flight("AB124", "Paris", dateTime.plusHours(2), 5);
        Flight f3 = new Flight("CD200", "London", dateTime, 8);

        FlightService service = new FlightService(List.of(f1, f2, f3));

        List<Flight> result = service.searchFlights("Paris", dateTime);

        assertEquals(2, result.size());
        assertTrue(result.contains(f1));
        assertTrue(result.contains(f2));
    }

    @Test
    void searchFlights_returnsEmptyListWhenNoFlightsMatch() {
        LocalDateTime dateTime = LocalDateTime.of(2025, 1, 10, 10, 0);
        Flight f1 = new Flight("AB123", "Paris", dateTime, 10);

        FlightService service = new FlightService(List.of(f1));

        List<Flight> result = service.searchFlights("London", dateTime);

        assertTrue(result.isEmpty());
    }

    @Test
    void bookFlight_reducesAvailableSeats() {
        LocalDateTime dateTime = LocalDateTime.of(2025, 1, 10, 10, 0);
        Flight f1 = new Flight("AB123", "Paris", dateTime, 10);

        FlightService service = new FlightService(List.of(f1));

        Reservation reservation = service.bookFlight("Alice", f1, 3);

        assertNotNull(reservation);
        assertEquals(7, reservation.getFlight().getAvailableSeats());
        assertEquals(3, reservation.getSeatsBooked());
    }

    @Test
    void bookFlight_throwsExceptionWhenNotEnoughSeats() {
        LocalDateTime dateTime = LocalDateTime.of(2025, 1, 10, 10, 0);
        Flight f1 = new Flight("AB123", "Paris", dateTime, 2);

        FlightService service = new FlightService(List.of(f1));

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () ->
                service.bookFlight("Bob", f1, 5)
        );

        assertTrue(ex.getMessage().contains("Not enough seats"));
        List<Flight> flights = service.getAllFlights();
        assertEquals(2, flights.get(0).getAvailableSeats());
    }

    @Test
    void findReservationsForCustomer_returnsOnlyMatchingCustomer() {
        LocalDateTime dateTime = LocalDateTime.of(2025, 1, 10, 10, 0);
        Flight f1 = new Flight("AB123", "Paris", dateTime, 10);

        FlightService service = new FlightService(List.of(f1));
        service.bookFlight("Alice", f1, 2);
        service.bookFlight("Bob", f1, 1);

        List<Reservation> aliceReservations = service.findReservationsForCustomer("Alice");
        assertEquals(1, aliceReservations.size());
        assertEquals("Alice", aliceReservations.get(0).getCustomerName());
    }
}
