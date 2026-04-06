package com.hotel.service;

import com.hotel.model.Customer;
import com.hotel.model.Room;
import com.hotel.model.RoomType;
import com.hotel.model.TransactionRecord;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Comparator;
import java.util.Optional;
import java.util.stream.Stream;

public class HotelService {
    private static final Path ROOMS_FILE = Path.of("data", "rooms.csv");
    private static final Path CUSTOMERS_FILE = Path.of("data", "customers.csv");
    private static final Path TRANSACTIONS_FILE = Path.of("data", "transactions.csv");

    private final ObservableList<Room> rooms = FXCollections.observableArrayList();
    private final ObservableList<Customer> customers = FXCollections.observableArrayList();
    private final ObservableList<TransactionRecord> completedTransactions = FXCollections.observableArrayList();
    private double totalRevenue = 0.0;

    public HotelService() {
        load();
    }

    public ObservableList<Room> getRooms() {
        return rooms;
    }

    public ObservableList<Customer> getCustomers() {
        return customers;
    }

    public ObservableList<Room> getAvailableRooms() {
        return rooms.filtered(Room::isAvailable);
    }

    public ObservableList<TransactionRecord> getCompletedTransactions() {
        return completedTransactions;
    }

    public double getTotalRevenue() {
        return totalRevenue;
    }

    public int getTotalRooms() {
        return rooms.size();
    }

    public int getOccupiedRoomsCount() {
        return (int) rooms.stream().filter(room -> !room.isAvailable()).count();
    }

    public double getOccupancyRate() {
        if (rooms.isEmpty()) {
            return 0.0;
        }
        return (getOccupiedRoomsCount() * 100.0) / rooms.size();
    }

    public String addRoom(int roomNumber, RoomType roomType, double pricePerDay) {
        if (pricePerDay <= 0) {
            return "Price must be greater than zero.";
        }
        if (findRoom(roomNumber).isPresent()) {
            return "Room number already exists.";
        }
        rooms.add(new Room(roomNumber, roomType, pricePerDay, true));
        sortRooms();
        save();
        return "Room added successfully.";
    }

    public String bookRoom(int customerId, String name, String contact, int roomNumber, int plannedStayDays) {
        if (name == null || name.isBlank()) {
            return "Customer name is required.";
        }
        if (contact == null || contact.isBlank()) {
            return "Contact number is required.";
        }
        if (plannedStayDays <= 0) {
            return "Stay days must be greater than zero.";
        }
        if (customers.stream().anyMatch(c -> c.getCustomerId() == customerId)) {
            return "Customer ID already exists.";
        }

        Optional<Room> roomOptional = findRoom(roomNumber);
        if (roomOptional.isEmpty()) {
            return "Room not found.";
        }
        Room room = roomOptional.get();
        if (!room.isAvailable()) {
            return "Room is already occupied.";
        }

        room.setAvailable(false);
        customers.add(new Customer(customerId, name.trim(), contact.trim(), roomNumber, plannedStayDays));
        sortCustomers();
        save();
        return "Room booked successfully.";
    }

    public String checkoutCustomer(int customerId) {
        Optional<Customer> customerOptional = customers.stream()
                .filter(c -> c.getCustomerId() == customerId)
                .findFirst();
        if (customerOptional.isEmpty()) {
            return "Customer ID not found.";
        }

        Customer customer = customerOptional.get();
        Optional<Room> roomOptional = findRoom(customer.getRoomNumberAllocated());
        roomOptional.ifPresent(room -> room.setAvailable(true));

        double checkoutAmount = 0.0;
        if (roomOptional.isPresent()) {
            checkoutAmount = roomOptional.get().getPricePerDay() * customer.getPlannedStayDays();
        }
        totalRevenue += checkoutAmount;
        completedTransactions.add(new TransactionRecord(
                customer.getCustomerId(),
                customer.getName(),
                customer.getRoomNumberAllocated(),
                customer.getPlannedStayDays(),
                checkoutAmount,
                LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"))
        ));
        customers.remove(customer);
        sortTransactions();
        save();
        return String.format("Checkout completed. Bill: Rs. %.2f", checkoutAmount);
    }

    private Optional<Room> findRoom(int roomNumber) {
        return rooms.stream().filter(r -> r.getRoomNumber() == roomNumber).findFirst();
    }

    private void load() {
        try {
            Files.createDirectories(Path.of("data"));
            loadRooms();
            loadCustomers();
            loadTransactions();
        } catch (IOException ignored) {
            seedDefaultRooms();
        }
    }

    private void loadRooms() throws IOException {
        rooms.clear();
        if (!Files.exists(ROOMS_FILE)) {
            seedDefaultRooms();
            return;
        }

        try (Stream<String> lines = Files.lines(ROOMS_FILE)) {
            lines.filter(line -> !line.isBlank())
                    .forEach(line -> {
                        String[] p = line.split(",");
                        if (p.length == 4) {
                            rooms.add(new Room(
                                    Integer.parseInt(p[0]),
                                    RoomType.valueOf(p[1]),
                                    Double.parseDouble(p[2]),
                                    Boolean.parseBoolean(p[3])
                            ));
                        }
                    });
        }
        sortRooms();
    }

    private void loadCustomers() throws IOException {
        customers.clear();
        if (!Files.exists(CUSTOMERS_FILE)) {
            return;
        }

        try (Stream<String> lines = Files.lines(CUSTOMERS_FILE)) {
            lines.filter(line -> !line.isBlank())
                    .forEach(line -> {
                        String[] p = line.split(",", -1);
                        if (p.length >= 4) {
                            customers.add(new Customer(
                                    Integer.parseInt(p[0]),
                                    p[1],
                                    p[2],
                                    Integer.parseInt(p[3]),
                                    p.length > 4 ? Integer.parseInt(p[4]) : 1
                            ));
                        }
                    });
        }
        sortCustomers();
    }

    private void loadTransactions() throws IOException {
        completedTransactions.clear();
        totalRevenue = 0.0;
        if (!Files.exists(TRANSACTIONS_FILE)) {
            return;
        }

        try (Stream<String> lines = Files.lines(TRANSACTIONS_FILE)) {
            lines.filter(line -> !line.isBlank())
                    .forEach(line -> {
                        String[] p = line.split(",", -1);
                        if (p.length == 6) {
                            double amount = Double.parseDouble(p[4]);
                            completedTransactions.add(new TransactionRecord(
                                    Integer.parseInt(p[0]),
                                    p[1],
                                    Integer.parseInt(p[2]),
                                    Integer.parseInt(p[3]),
                                    amount,
                                    p[5]
                            ));
                            totalRevenue += amount;
                        }
                    });
        }
        sortTransactions();
    }

    private void seedDefaultRooms() {
        if (!rooms.isEmpty()) {
            return;
        }
        rooms.addAll(
                new Room(101, RoomType.SINGLE, 1500, true),
                new Room(102, RoomType.DOUBLE, 2200, true),
                new Room(201, RoomType.DELUXE, 3500, true)
        );
        sortRooms();
        save();
    }

    public void save() {
        try {
            Files.createDirectories(Path.of("data"));
            StringBuilder roomBuilder = new StringBuilder();
            for (Room room : rooms) {
                roomBuilder.append(room.getRoomNumber()).append(",")
                        .append(room.getRoomType()).append(",")
                        .append(room.getPricePerDay()).append(",")
                        .append(room.isAvailable()).append(System.lineSeparator());
            }
            Files.writeString(ROOMS_FILE, roomBuilder.toString());

            StringBuilder customerBuilder = new StringBuilder();
            for (Customer customer : customers) {
                customerBuilder.append(customer.getCustomerId()).append(",")
                        .append(customer.getName()).append(",")
                        .append(customer.getContactNumber()).append(",")
                        .append(customer.getRoomNumberAllocated()).append(",")
                        .append(customer.getPlannedStayDays()).append(System.lineSeparator());
            }
            Files.writeString(CUSTOMERS_FILE, customerBuilder.toString());

            StringBuilder transactionBuilder = new StringBuilder();
            for (TransactionRecord record : completedTransactions) {
                transactionBuilder.append(record.getCustomerId()).append(",")
                        .append(record.getCustomerName()).append(",")
                        .append(record.getRoomNumber()).append(",")
                        .append(record.getDaysStayed()).append(",")
                        .append(record.getAmount()).append(",")
                        .append(record.getCheckoutTime()).append(System.lineSeparator());
            }
            Files.writeString(TRANSACTIONS_FILE, transactionBuilder.toString());
        } catch (IOException ignored) {
            // Keep application running even when persistence fails.
        }
    }

    public String exportTransactionsReport() {
        Path exportFile = Path.of("data", "transactions-report.csv");
        try {
            Files.createDirectories(Path.of("data"));
            StringBuilder report = new StringBuilder();
            report.append("CustomerId,CustomerName,RoomNumber,DaysStayed,Amount,CheckoutTime")
                    .append(System.lineSeparator());
            for (TransactionRecord record : completedTransactions) {
                report.append(record.getCustomerId()).append(",")
                        .append(record.getCustomerName()).append(",")
                        .append(record.getRoomNumber()).append(",")
                        .append(record.getDaysStayed()).append(",")
                        .append(record.getAmount()).append(",")
                        .append(record.getCheckoutTime()).append(System.lineSeparator());
            }
            Files.writeString(exportFile, report.toString());
            return "Report exported: " + exportFile.toString();
        } catch (IOException ex) {
            return "Export failed: " + ex.getMessage();
        }
    }

    private void sortRooms() {
        FXCollections.sort(rooms, Comparator.comparingInt(Room::getRoomNumber));
    }

    private void sortCustomers() {
        FXCollections.sort(customers, Comparator.comparingInt(Customer::getCustomerId));
    }

    private void sortTransactions() {
        FXCollections.sort(completedTransactions, Comparator.comparing(TransactionRecord::getCheckoutTime).reversed());
    }
}
