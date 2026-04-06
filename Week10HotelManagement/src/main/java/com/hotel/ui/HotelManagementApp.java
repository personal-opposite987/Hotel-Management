package com.hotel.ui;

import com.hotel.model.Customer;
import com.hotel.model.Room;
import com.hotel.model.RoomType;
import com.hotel.model.TransactionRecord;
import com.hotel.service.HotelService;
import javafx.application.Application;
import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.geometry.Pos;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Region;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class HotelManagementApp extends Application {
    private final HotelService hotelService = new HotelService();

    @Override
    public void start(Stage stage) {
        TabPane tabPane = new TabPane();
        tabPane.getTabs().addAll(
                createRoomTab(),
                createBookingTab(),
                createAnalyticsTab()
        );
        tabPane.setStyle("-fx-background-color: #0b1220;");

        Scene scene = new Scene(tabPane, 980, 600);
        scene.getRoot().setStyle("-fx-font-family: 'Segoe UI'; -fx-base: #0f172a;");
        stage.setTitle("Week 10 - Hotel Management Application");
        stage.setScene(scene);
        stage.show();
    }

    private Tab createRoomTab() {
        TableView<Room> roomTable = createRoomTable();
        roomTable.setItems(hotelService.getRooms());

        TextField roomNumberField = new TextField();
        roomNumberField.setPromptText("Room Number");

        ComboBox<RoomType> roomTypeBox = new ComboBox<>();
        roomTypeBox.getItems().addAll(RoomType.values());
        roomTypeBox.setPromptText("Room Type");

        TextField priceField = new TextField();
        priceField.setPromptText("Price Per Day");

        Label statusLabel = new Label("Add room details and click Add Room.");
        statusLabel.setStyle("-fx-text-fill: #cbd5e1;");

        Button addRoomButton = new Button("Add Room");
        Button showAllButton = new Button("Show All Rooms");
        Button showAvailableButton = new Button("Show Available Rooms");

        addRoomButton.setOnAction(event -> {
            try {
                int roomNumber = Integer.parseInt(roomNumberField.getText().trim());
                RoomType type = roomTypeBox.getValue();
                double price = Double.parseDouble(priceField.getText().trim());

                if (type == null) {
                    statusLabel.setText("Please select room type.");
                    return;
                }

                String result = hotelService.addRoom(roomNumber, type, price);
                statusLabel.setText(result);
                if (result.toLowerCase().contains("success")) {
                    roomNumberField.clear();
                    priceField.clear();
                    roomTypeBox.getSelectionModel().clearSelection();
                    roomTable.setItems(hotelService.getRooms());
                }
            } catch (NumberFormatException ex) {
                statusLabel.setText("Enter valid numeric values for room number and price.");
            }
        });

        showAllButton.setOnAction(event -> roomTable.setItems(hotelService.getRooms()));
        showAvailableButton.setOnAction(event -> roomTable.setItems(hotelService.getAvailableRooms()));

        styleButton(addRoomButton);
        styleButton(showAllButton);
        styleButton(showAvailableButton);

        HBox buttonRow = new HBox(10, addRoomButton, showAllButton, showAvailableButton);

        GridPane form = new GridPane();
        form.setHgap(10);
        form.setVgap(10);
        form.add(new Label("Room Number"), 0, 0);
        form.add(roomNumberField, 1, 0);
        form.add(new Label("Room Type"), 0, 1);
        form.add(roomTypeBox, 1, 1);
        form.add(new Label("Price Per Day"), 0, 2);
        form.add(priceField, 1, 2);

        styleCard(form);
        VBox root = new VBox(12, form, buttonRow, statusLabel, roomTable);
        root.setPadding(new Insets(12));
        root.setStyle("-fx-background-color: linear-gradient(to bottom right, #0f172a, #111827);");
        VBox.setVgrow(roomTable, Priority.ALWAYS);

        Tab tab = new Tab("Room Management", root);
        tab.setClosable(false);
        return tab;
    }

    private Tab createBookingTab() {
        TableView<Customer> customerTable = createCustomerTable();
        customerTable.setItems(hotelService.getCustomers());

        TextField customerIdField = new TextField();
        customerIdField.setPromptText("Customer ID");

        TextField nameField = new TextField();
        nameField.setPromptText("Customer Name");

        TextField contactField = new TextField();
        contactField.setPromptText("Contact Number");

        TextField roomNumberField = new TextField();
        roomNumberField.setPromptText("Room Number");

        TextField stayDaysField = new TextField();
        stayDaysField.setPromptText("Days of Stay");

        TextField checkoutIdField = new TextField();
        checkoutIdField.setPromptText("Customer ID for checkout");

        Label statusLabel = new Label("Book room or checkout customer.");
        statusLabel.setStyle("-fx-text-fill: #cbd5e1;");

        Button bookButton = new Button("Book Room");
        Button checkoutButton = new Button("Checkout");
        Button refreshButton = new Button("Refresh Lists");
        Button viewAvailableRoomsButton = new Button("View Available Rooms");

        styleButton(bookButton);
        styleButton(checkoutButton);
        styleButton(refreshButton);
        styleButton(viewAvailableRoomsButton);

        bookButton.setOnAction(event -> {
            try {
                int customerId = Integer.parseInt(customerIdField.getText().trim());
                int roomNumber = Integer.parseInt(roomNumberField.getText().trim());
                int stayDays = Integer.parseInt(stayDaysField.getText().trim());
                String result = hotelService.bookRoom(
                        customerId,
                        nameField.getText(),
                        contactField.getText(),
                        roomNumber,
                        stayDays
                );
                statusLabel.setText(result);
                if (result.toLowerCase().contains("success")) {
                    customerIdField.clear();
                    nameField.clear();
                    contactField.clear();
                    roomNumberField.clear();
                    stayDaysField.clear();
                    customerTable.refresh();
                }
            } catch (NumberFormatException ex) {
                statusLabel.setText("Customer ID, Room Number, and Days must be numeric.");
            }
        });

        checkoutButton.setOnAction(event -> {
            try {
                int customerId = Integer.parseInt(checkoutIdField.getText().trim());
                String result = hotelService.checkoutCustomer(customerId);
                statusLabel.setText(result);
                if (result.toLowerCase().contains("completed")) {
                    checkoutIdField.clear();
                    customerTable.refresh();
                }
            } catch (NumberFormatException ex) {
                statusLabel.setText("Enter a valid numeric Customer ID for checkout.");
            }
        });

        refreshButton.setOnAction(event -> customerTable.setItems(hotelService.getCustomers()));
        viewAvailableRoomsButton.setOnAction(event -> showAvailableRoomsDialog());

        GridPane bookingForm = new GridPane();
        bookingForm.setHgap(10);
        bookingForm.setVgap(10);
        bookingForm.add(new Label("Customer ID"), 0, 0);
        bookingForm.add(customerIdField, 1, 0);
        bookingForm.add(new Label("Name"), 0, 1);
        bookingForm.add(nameField, 1, 1);
        bookingForm.add(new Label("Contact"), 0, 2);
        bookingForm.add(contactField, 1, 2);
        bookingForm.add(new Label("Room Number"), 0, 3);
        bookingForm.add(roomNumberField, 1, 3);
        bookingForm.add(new Label("Stay Days"), 0, 4);
        bookingForm.add(stayDaysField, 1, 4);

        HBox bookingButtons = new HBox(10, bookButton, refreshButton, viewAvailableRoomsButton);

        GridPane checkoutForm = new GridPane();
        checkoutForm.setHgap(10);
        checkoutForm.setVgap(10);
        checkoutForm.add(new Label("Checkout Customer ID"), 0, 0);
        checkoutForm.add(checkoutIdField, 1, 0);
        checkoutForm.add(checkoutButton, 2, 0);

        styleCard(bookingForm);
        styleCard(checkoutForm);
        VBox root = new VBox(12, bookingForm, bookingButtons, checkoutForm, statusLabel, customerTable);
        root.setPadding(new Insets(12));
        root.setStyle("-fx-background-color: linear-gradient(to bottom right, #0f172a, #111827);");
        VBox.setVgrow(customerTable, Priority.ALWAYS);

        Tab tab = new Tab("Booking & Checkout", root);
        tab.setClosable(false);
        return tab;
    }

    private TableView<Room> createRoomTable() {
        TableView<Room> table = new TableView<>();
        styleTable(table);

        TableColumn<Room, Integer> numberCol = new TableColumn<>("Room No.");
        numberCol.setCellValueFactory(data -> new ReadOnlyObjectWrapper<>(data.getValue().getRoomNumber()));

        TableColumn<Room, String> typeCol = new TableColumn<>("Type");
        typeCol.setCellValueFactory(data -> new ReadOnlyStringWrapper(data.getValue().getRoomType().name()));

        TableColumn<Room, Double> priceCol = new TableColumn<>("Price/Day");
        priceCol.setCellValueFactory(data -> new ReadOnlyObjectWrapper<>(data.getValue().getPricePerDay()));

        TableColumn<Room, String> statusCol = new TableColumn<>("Availability");
        statusCol.setCellValueFactory(data ->
                new ReadOnlyStringWrapper(data.getValue().isAvailable() ? "Available" : "Occupied"));

        table.getColumns().addAll(numberCol, typeCol, priceCol, statusCol);
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        return table;
    }

    private TableView<Customer> createCustomerTable() {
        TableView<Customer> table = new TableView<>();
        styleTable(table);

        TableColumn<Customer, Integer> idCol = new TableColumn<>("Customer ID");
        idCol.setCellValueFactory(data -> new ReadOnlyObjectWrapper<>(data.getValue().getCustomerId()));

        TableColumn<Customer, String> nameCol = new TableColumn<>("Name");
        nameCol.setCellValueFactory(data -> new ReadOnlyStringWrapper(data.getValue().getName()));

        TableColumn<Customer, String> contactCol = new TableColumn<>("Contact");
        contactCol.setCellValueFactory(data -> new ReadOnlyStringWrapper(data.getValue().getContactNumber()));

        TableColumn<Customer, Integer> roomCol = new TableColumn<>("Room No.");
        roomCol.setCellValueFactory(data -> new ReadOnlyObjectWrapper<>(data.getValue().getRoomNumberAllocated()));

        table.getColumns().addAll(idCol, nameCol, contactCol, roomCol);
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        return table;
    }

    private void showAvailableRoomsDialog() {
        StringBuilder available = new StringBuilder();
        hotelService.getAvailableRooms().forEach(room -> available
                .append("Room ")
                .append(room.getRoomNumber())
                .append(" - ")
                .append(room.getRoomType())
                .append(" - Rs.")
                .append(room.getPricePerDay())
                .append(System.lineSeparator()));

        if (available.length() == 0) {
            available.append("No rooms are currently available.");
        }

        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Available Rooms");
        alert.setHeaderText("Current Availability");
        alert.setContentText(available.toString());
        alert.showAndWait();
    }

    private Tab createAnalyticsTab() {
        Label roomsValue = createMetricValueLabel();
        Label occupiedValue = createMetricValueLabel();
        Label availableValue = createMetricValueLabel();
        Label occupancyValue = createMetricValueLabel();
        Label profitValue = createMetricValueLabel();
        ProgressBar occupancyBar = new ProgressBar(0);
        occupancyBar.setPrefWidth(260);
        occupancyBar.setStyle("-fx-accent: #22c55e;");
        Label actionLabel = new Label("Dashboard ready.");
        actionLabel.setStyle("-fx-text-fill: #cbd5e1;");

        TableView<TransactionRecord> transactionTable = createTransactionTable();
        transactionTable.setItems(hotelService.getCompletedTransactions());

        Button refreshButton = new Button("Refresh Dashboard");
        Button exportButton = new Button("Export Transactions CSV");
        styleButton(refreshButton);
        styleButton(exportButton);
        refreshButton.setOnAction(event -> {
            updateMetrics(roomsValue, occupiedValue, availableValue, occupancyValue, profitValue, occupancyBar);
            transactionTable.refresh();
            actionLabel.setText("Dashboard refreshed.");
        });
        exportButton.setOnAction(event -> actionLabel.setText(hotelService.exportTransactionsReport()));

        updateMetrics(roomsValue, occupiedValue, availableValue, occupancyValue, profitValue, occupancyBar);

        VBox card1 = createMetricCard("Total Rooms", roomsValue);
        VBox card2 = createMetricCard("Occupied Rooms", occupiedValue);
        VBox card3 = createMetricCard("Available Rooms", availableValue);
        VBox card4 = createMetricCard("Occupancy Rate", occupancyValue);
        VBox card5 = createMetricCard("Total Profit Made", profitValue);
        VBox occupancyCard = new VBox(8, new Label("Occupancy Visual"), occupancyBar);
        occupancyCard.getChildren().get(0).setStyle("-fx-text-fill: #93c5fd; -fx-font-size: 12px;");
        styleCard(occupancyCard);

        HBox cardRow1 = new HBox(10, card1, card2, card3);
        HBox cardRow2 = new HBox(10, card4, card5, occupancyCard);
        cardRow1.getChildren().forEach(node -> HBox.setHgrow(node, Priority.ALWAYS));
        cardRow2.getChildren().forEach(node -> HBox.setHgrow(node, Priority.ALWAYS));

        VBox right = new VBox(10, new Label("Completed Transactions"), transactionTable);
        right.getChildren().get(0).setStyle("-fx-text-fill: white; -fx-font-weight: bold; -fx-font-size: 14px;");
        styleCard(right);
        VBox.setVgrow(transactionTable, Priority.ALWAYS);

        HBox actions = new HBox(10, refreshButton, exportButton, actionLabel);
        actions.setAlignment(Pos.CENTER_LEFT);
        VBox left = new VBox(10, cardRow1, cardRow2, actions);
        VBox.setVgrow(right, Priority.ALWAYS);

        VBox content = new VBox(12, left, right);
        content.setPadding(new Insets(12));
        content.setStyle("-fx-background-color: linear-gradient(to bottom right, #0f172a, #111827);");

        Tab tab = new Tab("Dashboard & Profit", content);
        tab.setClosable(false);
        return tab;
    }

    private TableView<TransactionRecord> createTransactionTable() {
        TableView<TransactionRecord> table = new TableView<>();
        styleTable(table);

        TableColumn<TransactionRecord, Integer> customerId = new TableColumn<>("Customer ID");
        customerId.setCellValueFactory(data -> new ReadOnlyObjectWrapper<>(data.getValue().getCustomerId()));

        TableColumn<TransactionRecord, String> customerName = new TableColumn<>("Name");
        customerName.setCellValueFactory(data -> new ReadOnlyStringWrapper(data.getValue().getCustomerName()));

        TableColumn<TransactionRecord, Integer> room = new TableColumn<>("Room");
        room.setCellValueFactory(data -> new ReadOnlyObjectWrapper<>(data.getValue().getRoomNumber()));

        TableColumn<TransactionRecord, Integer> days = new TableColumn<>("Days");
        days.setCellValueFactory(data -> new ReadOnlyObjectWrapper<>(data.getValue().getDaysStayed()));

        TableColumn<TransactionRecord, Double> amount = new TableColumn<>("Amount");
        amount.setCellValueFactory(data -> new ReadOnlyObjectWrapper<>(data.getValue().getAmount()));

        TableColumn<TransactionRecord, String> time = new TableColumn<>("Checkout Time");
        time.setCellValueFactory(data -> new ReadOnlyStringWrapper(data.getValue().getCheckoutTime()));

        table.getColumns().addAll(customerId, customerName, room, days, amount, time);
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        return table;
    }

    private void updateMetrics(Label roomsValue, Label occupiedValue, Label availableValue, Label occupancyValue, Label profitValue,
                               ProgressBar occupancyBar) {
        int totalRooms = hotelService.getTotalRooms();
        int occupied = hotelService.getOccupiedRoomsCount();
        int available = totalRooms - occupied;
        double occupancyRate = hotelService.getOccupancyRate();

        roomsValue.setText(String.valueOf(totalRooms));
        occupiedValue.setText(String.valueOf(occupied));
        availableValue.setText(String.valueOf(available));
        occupancyValue.setText(String.format("%.1f%%", occupancyRate));
        profitValue.setText(String.format("Rs. %.2f", hotelService.getTotalRevenue()));
        occupancyBar.setProgress(Math.max(0.0, Math.min(1.0, occupancyRate / 100.0)));
    }

    private Label createMetricValueLabel() {
        Label label = new Label();
        label.setStyle("-fx-text-fill: #e2e8f0; -fx-font-size: 22px; -fx-font-weight: bold;");
        return label;
    }

    private VBox createMetricCard(String title, Label valueLabel) {
        Label titleLabel = new Label(title);
        titleLabel.setStyle("-fx-text-fill: #93c5fd; -fx-font-size: 12px;");
        VBox box = new VBox(8, titleLabel, valueLabel);
        styleCard(box);
        box.setPrefWidth(200);
        return box;
    }

    private void styleCard(Region region) {
        region.setStyle("-fx-background-color: rgba(30,41,59,0.9); -fx-background-radius: 12; -fx-border-radius: 12; -fx-border-color: #334155; -fx-padding: 12;");
    }

    private void styleButton(Button button) {
        button.setStyle("-fx-background-color: #2563eb; -fx-text-fill: white; -fx-background-radius: 8; -fx-font-weight: bold; -fx-padding: 8 14 8 14;");
    }

    private void styleTable(TableView<?> table) {
        table.setStyle("-fx-background-color: #0b1220; -fx-control-inner-background: #111827; -fx-text-fill: #e5e7eb;");
    }

    public static void main(String[] args) {
        launch(args);
    }
}
