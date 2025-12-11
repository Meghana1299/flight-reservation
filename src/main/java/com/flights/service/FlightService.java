package com.flights.service;

import com.flights.model.Flight;
import com.flights.model.Reservation;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

public class FlightService {

    private final List<Flight> flights;
    private final List<Reservation> reservations;

    public FlightService() {
        this.flights = new ArrayList<>();
        this.reservations = new ArrayList<>();
        seedFlights();
    }

    public FlightService(List<Flight> initialFlights) {
        this.flights = new ArrayList<>(initialFlights);
        this.reservations = new ArrayList<>();
    }

    private void seedFlights() {
        LocalDateTime now = LocalDateTime.now().plusDays(1);
        flights.add(new Flight("FR101", "New York", now.withHour(9).withMinute(0), 10));
        flights.add(new Flight("FR102", "New York", now.withHour(14).withMinute(30), 5));
        flights.add(new Flight("FR201", "Chicago", now.withHour(11).withMinute(15), 8));
        flights.add(new Flight("FR301", "San Francisco", now.plusDays(1).withHour(16).withMinute(45), 12));
    }

    public List<Flight> getAllFlights() {
        return Collections.unmodifiableList(flights);
    }

    public List<Flight> searchFlights(String destination, LocalDateTime dateTime) {
        if (destination == null || dateTime == null) {
            return List.of();
        }

        LocalDate targetDate = dateTime.toLocalDate();

        return flights.stream()
                .filter(f -> f.getDestination().equalsIgnoreCase(destination))
                .filter(f -> f.getDepartureTime().toLocalDate().equals(targetDate))
                .filter(f -> f.getAvailableSeats() > 0)
                .collect(Collectors.toList());
    }

    public Reservation bookFlight(String customerName, Flight flight, int seats) {
        if (customerName == null || customerName.isBlank()) {
            throw new IllegalArgumentException("Customer name is required");
        }
        if (flight == null) {
            throw new IllegalArgumentException("Flight is required");
        }
        if (seats <= 0) {
            throw new IllegalArgumentException("Number of seats must be greater than zero");
        }

        Flight managedFlight = flights.stream()
                .filter(f -> f.equals(flight))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Flight not found in service"));

        int available = managedFlight.getAvailableSeats();
        if (available < seats) {
            throw new IllegalArgumentException("Not enough seats available. Requested: " + seats +
                    ", available: " + available);
        }

        managedFlight.setAvailableSeats(available - seats);
        Reservation reservation = new Reservation(customerName, managedFlight, seats);
        reservations.add(reservation);
        return reservation;
    }

    public List<Reservation> findReservationsForCustomer(String customerName) {
        if (customerName == null || customerName.isBlank()) {
            return List.of();
        }
        String normalized = customerName.trim().toLowerCase();
        return reservations.stream()
                .filter(r -> r.getCustomerName().trim().toLowerCase().equals(normalized))
                .collect(Collectors.toList());
    }
}
