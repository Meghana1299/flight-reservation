package com.flights;

import com.flights.model.Flight;
import com.flights.model.Reservation;
import com.flights.service.FlightService;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Scanner;

public class FlightReservationApp {

    private final FlightService flightService;
    private final Scanner scanner;

    public FlightReservationApp() {
        this.flightService = new FlightService();
        this.scanner = new Scanner(System.in);
    }

    public static void main(String[] args) {
        FlightReservationApp app = new FlightReservationApp();
        app.run();
    }

    private void run() {
        System.out.println("=== Flight Reservation Console App ===");

        boolean running = true;
        while (running) {
            printMenu();
            String choice = scanner.nextLine().trim();

            switch (choice) {
                case "1":
                    handleSearchFlights();
                    break;
                case "2":
                    handleBookFlight();
                    break;
                case "3":
                    handleViewReservations();
                    break;
                case "4":
                    running = false;
                    System.out.println("Exiting application. Goodbye!");
                    break;
                default:
                    System.out.println("Invalid option. Please try again.");
            }
        }
    }

    private void printMenu() {
        System.out.println();
        System.out.println("1. Search flights");
        System.out.println("2. Book a flight");
        System.out.println("3. View my reservations");
        System.out.println("4. Exit");
        System.out.print("Select an option: ");
    }

    private void handleSearchFlights() {
        System.out.print("Enter destination (e.g., New York): ");
        String destination = scanner.nextLine().trim();

        LocalDate date = readDate();
        if (date == null) {
            return;
        }

        LocalDateTime dateTime = date.atStartOfDay();
        List<Flight> flights = flightService.searchFlights(destination, dateTime);

        if (flights.isEmpty()) {
            System.out.println("No flights found for " + destination + " on " + date + ".");
        } else {
            System.out.println("Available flights:");
            for (int i = 0; i < flights.size(); i++) {
                System.out.println((i + 1) + ". " + flights.get(i));
            }
        }
    }

    private void handleBookFlight() {
        System.out.print("Enter your name: ");
        String customerName = scanner.nextLine().trim();

        List<Flight> flights = flightService.getAllFlights();
        if (flights.isEmpty()) {
            System.out.println("No flights available at the moment.");
            return;
        }

        System.out.println("Available flights:");
        for (int i = 0; i < flights.size(); i++) {
            System.out.println((i + 1) + ". " + flights.get(i));
        }

        System.out.print("Select flight number from the list: ");
        String indexInput = scanner.nextLine().trim();
        int index;
        try {
            index = Integer.parseInt(indexInput) - 1;
        } catch (NumberFormatException e) {
            System.out.println("Invalid input. Please enter a number.");
            return;
        }

        if (index < 0 || index >= flights.size()) {
            System.out.println("Invalid flight selection.");
            return;
        }

        Flight selectedFlight = flights.get(index);

        System.out.print("How many seats would you like to book? ");
        String seatsInput = scanner.nextLine().trim();
        int seats;
        try {
            seats = Integer.parseInt(seatsInput);
        } catch (NumberFormatException e) {
            System.out.println("Invalid number of seats.");
            return;
        }

        try {
            Reservation reservation = flightService.bookFlight(customerName, selectedFlight, seats);
            System.out.println("Reservation successful: " + reservation);
        } catch (IllegalArgumentException ex) {
            System.out.println("Could not complete booking: " + ex.getMessage());
        }
    }

    private void handleViewReservations() {
        System.out.print("Enter your name: ");
        String customerName = scanner.nextLine().trim();

        List<Reservation> reservations = flightService.findReservationsForCustomer(customerName);
        if (reservations.isEmpty()) {
            System.out.println("No reservations found for " + customerName + ".");
        } else {
            System.out.println("Your reservations:");
            reservations.forEach(System.out::println);
        }
    }

    private LocalDate readDate() {
        System.out.print("Enter date (yyyy-MM-dd): ");
        String dateInput = scanner.nextLine().trim();
        try {
            return LocalDate.parse(dateInput);
        } catch (DateTimeParseException e) {
            System.out.println("Invalid date format. Please use yyyy-MM-dd.");
            return null;
        }
    }
}
