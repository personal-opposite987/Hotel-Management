# Week 10 - Complete Hotel Management Application (JavaFX)

This project is built to satisfy the Week 10 manual requirements:
- Standalone JavaFX desktop application
- Modular and structured code
- Menu/tab-based interface
- Add and view room details
- Book and checkout rooms
- In-memory + file-based storage (CSV in `data/`)

## Project Structure

- `com.hotel.model` -> Room/Customer domain classes
- `com.hotel.service` -> Business logic + persistence
- `com.hotel.ui` -> JavaFX tab-based UI

## Features Implemented

1. Room Management
   - Add new room with number, type, and price
   - View all rooms
   - Show only available rooms

2. Customer and Booking Management
   - Book room for a customer
   - Prevent booking already occupied room
   - Checkout customer and release room
   - View all booked customers

3. Validation and UX
   - Numeric and empty-field validation
   - Confirmation/error status messages
   - Dialog to show currently available rooms
   - Input fields clear after successful operations

4. Data Handling
   - Data saved in `data/rooms.csv` and `data/customers.csv`
   - Data loaded automatically on startup

## Prerequisites

- Java 17+
- Maven 3.8+

## Run Instructions

From project folder:

```bash
mvn clean javafx:run
```

## Notes

- No database is used.
- Data persistence is file based, aligned with manual guidelines.
