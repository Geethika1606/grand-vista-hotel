import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

import java.time.LocalDate;

public class BookingView extends VBox {

    private final HotelDataService service = HotelDataService.getInstance();
    private final ComboBox<Room> roomBox = new ComboBox<>();
    private final TableView<Booking> bookingTable = new TableView<>();
    private final Runnable onBookingChanged;

    public BookingView() {
        this(null);
    }

    public BookingView(Runnable onBookingChanged) {
        this.onBookingChanged = onBookingChanged;

        setSpacing(0);
        setPadding(new Insets(0));
        setStyle("-fx-background-color: transparent;");

        VBox content = new VBox(15);
        content.setPadding(new Insets(20));
        content.setStyle("-fx-background-color: transparent;");

        Label formTitle = new Label("Book a Room");
        formTitle.getStyleClass().add("section-title");

        Label amenitiesTitle = new Label("Room Type Amenities");
        amenitiesTitle.getStyleClass().add("section-title");

        Label singleAmenities = createAmenityLabel("SINGLE", RoomType.SINGLE);
        Label doubleAmenities = createAmenityLabel("DOUBLE", RoomType.DOUBLE);
        Label deluxeAmenities = createAmenityLabel("DELUXE", RoomType.DELUXE);

        Label guestLabel = new Label("Guest Name");
        guestLabel.getStyleClass().add("subtle-label");

        TextField nameField = new TextField();
        nameField.setPromptText("Guest Name");
        nameField.getStyleClass().add("dark-field");

        Label phoneLabel = new Label("Phone");
        phoneLabel.getStyleClass().add("subtle-label");

        HBox phoneBox = new HBox(10);
        TextField phoneField = new TextField();
        phoneField.setPromptText("Phone (10 digits)");
        phoneField.getStyleClass().add("dark-field");

        Button lookupBtn = new Button("Lookup");
        lookupBtn.getStyleClass().add("primary-btn");
        phoneBox.getChildren().addAll(phoneField, lookupBtn);

        CheckBox usePointsBox = new CheckBox("Redeem Loyalty Points");
        usePointsBox.setStyle("-fx-text-fill: white;");
        usePointsBox.setDisable(true);



        Label addressLabel = new Label("Home Address");
        addressLabel.getStyleClass().add("subtle-label");

        TextArea addressArea = new TextArea();
        addressArea.setPromptText("Enter full home address");
        addressArea.getStyleClass().add("dark-field");
        addressArea.setWrapText(true);
        addressArea.setPrefRowCount(3);
        addressArea.setPrefHeight(90);
        addressArea.setMaxHeight(120);

        Label proofTypeLabel = new Label("Security ID Proof");
        proofTypeLabel.getStyleClass().add("subtle-label");

        ComboBox<String> proofTypeBox = new ComboBox<>();
        proofTypeBox.getItems().addAll("AADHAAR", "PASSPORT");
        proofTypeBox.setPromptText("Select Aadhaar or Passport");
        proofTypeBox.getStyleClass().add("dark-combo");
        proofTypeBox.setPrefWidth(270);

        Label proofNumberLabel = new Label("ID Proof Number");
        proofNumberLabel.getStyleClass().add("subtle-label");

        TextField proofNumberField = new TextField();
        proofNumberField.setPromptText("Enter Aadhaar / Passport number");
        proofNumberField.getStyleClass().add("dark-field");

        lookupBtn.setOnAction(e -> {
            Guest g = service.getGuestByPhone(phoneField.getText());
            if (g != null) {
                nameField.setText(g.getName());
                addressArea.setText(g.getAddress());
                proofTypeBox.setValue(g.getIdProofType());
                proofNumberField.setText(g.getIdProofNumber());
                usePointsBox.setText("Redeem Loyalty Points (" + g.getLoyaltyPoints() + " available)");
                usePointsBox.setDisable(g.getLoyaltyPoints() <= 0);
            } else {
                usePointsBox.setText("Redeem Loyalty Points");
                usePointsBox.setDisable(true);
                new Alert(Alert.AlertType.INFORMATION, "No guest found. Proceed to enter details manually.").show();
            }
        });

        Label filterLabel = new Label("Room Filters (Optional)");
        filterLabel.getStyleClass().add("subtle-label");

        HBox filterBox = new HBox(10);
        TextField maxPriceField = new TextField();
        maxPriceField.setPromptText("Max Price (e.g. 3000)");
        maxPriceField.getStyleClass().add("dark-field");

        ComboBox<String> typeFilter = new ComboBox<>();
        typeFilter.getItems().addAll("ALL", "SINGLE", "DOUBLE", "DELUXE");
        typeFilter.setValue("ALL");
        typeFilter.getStyleClass().add("dark-combo");

        TextField amenityFilter = new TextField();
        amenityFilter.setPromptText("Amenity (e.g. Sea View)");
        amenityFilter.getStyleClass().add("dark-field");

        filterBox.getChildren().addAll(maxPriceField, typeFilter, amenityFilter);

        Label checkInLabel = new Label("Check-In Date");
        checkInLabel.getStyleClass().add("subtle-label");

        DatePicker checkInPicker = new DatePicker();
        checkInPicker.getStyleClass().add("dark-combo");
        checkInPicker.setEditable(false);

        Label checkOutLabel = new Label("Check-Out Date");
        checkOutLabel.getStyleClass().add("subtle-label");

        DatePicker checkOutPicker = new DatePicker();
        checkOutPicker.getStyleClass().add("dark-combo");
        checkOutPicker.setEditable(false);

        disablePastDates(checkInPicker);
        disablePastDates(checkOutPicker);

        Label roomLabel = new Label("Available Room");
        roomLabel.getStyleClass().add("subtle-label");

        roomBox.setPromptText("Select Available Room");
        roomBox.getStyleClass().add("dark-combo");
        roomBox.setPrefWidth(270);

        Label selectedAmenitiesLabel = new Label("Select dates and a room to see amenities.");
        selectedAmenitiesLabel.getStyleClass().add("subtle-label");
        selectedAmenitiesLabel.setWrapText(true);

        roomBox.setOnAction(e -> {
            Room selected = roomBox.getValue();
            if (selected == null) {
                selectedAmenitiesLabel.setText("Select dates and a room to see amenities.");
            } else {
                selectedAmenitiesLabel.setText(
                        selected.getType() + " Amenities: " + selected.getType().getAmenities()
                );
            }
        });

        Label paymentLabel = new Label("Payment Mode");
        paymentLabel.getStyleClass().add("subtle-label");

        ComboBox<String> paymentBox = new ComboBox<>();
        paymentBox.getItems().addAll("PREPAID", "PAY_AT_CHECKOUT");
        paymentBox.setPromptText("Select Payment Mode");
        paymentBox.getStyleClass().add("dark-combo");
        paymentBox.setPrefWidth(270);

        Label infoLabel = new Label("Select dates first to load available rooms.");
        infoLabel.getStyleClass().add("subtle-label");

        Runnable refreshAction = () -> refreshRoomsForDates(checkInPicker, checkOutPicker, infoLabel, maxPriceField, typeFilter, amenityFilter);

        checkInPicker.setOnAction(e -> refreshAction.run());
        checkOutPicker.setOnAction(e -> refreshAction.run());
        typeFilter.setOnAction(e -> refreshAction.run());
        maxPriceField.textProperty().addListener((obs, old, newVal) -> refreshAction.run());
        amenityFilter.textProperty().addListener((obs, old, newVal) -> refreshAction.run());

        TextField promoField = new TextField();
        promoField.setPromptText("Promo Code (e.g. WELCOME10)");
        promoField.getStyleClass().add("dark-field");
        promoField.setPrefWidth(270);

        Button bookBtn = new Button("Book Room");
        bookBtn.getStyleClass().add("primary-btn");

        bookBtn.setOnAction(e -> {
            try {
                String name = nameField.getText();
                String phone = phoneField.getText();
                String address = addressArea.getText();
                String proofType = proofTypeBox.getValue();
                String proofNumber = proofNumberField.getText();
                LocalDate checkIn = checkInPicker.getValue();
                LocalDate checkOut = checkOutPicker.getValue();
                Room selectedRoom = roomBox.getValue();
                String paymentMode = paymentBox.getValue();

                if (checkIn == null || checkOut == null) {
                    new Alert(Alert.AlertType.ERROR, "Select check-in and check-out dates").show();
                    return;
                }

                if (!checkOut.isAfter(checkIn)) {
                    new Alert(Alert.AlertType.ERROR, "Check-out must be after check-in").show();
                    return;
                }

                if (selectedRoom == null) {
                    new Alert(Alert.AlertType.ERROR, "Select an available room").show();
                    return;
                }

                if (paymentMode == null) {
                    new Alert(Alert.AlertType.ERROR, "Select payment mode").show();
                    return;
                }

                Guest guest = service.getGuestByPhone(phone);
                if (guest == null) {
                    guest = new Guest(
                            service.getGuests().size() + 1,
                            name,
                            phone,
                            address,
                            proofType,
                            proofNumber
                    );
                    service.addGuest(guest);
                } else {
                    // Update existing info
                    guest.setAddress(address);
                }

                Booking booking = new Booking(selectedRoom, guest, checkIn, checkOut, paymentMode, promoField.getText(), usePointsBox.isSelected());

                service.addBooking(booking);
                service.saveData();

                String msg = "Booking Successful!"
                        + "\nRoom: " + selectedRoom.getRoomNumber()
                        + "\nStay: " + booking.getCheckIn() + " to " + booking.getCheckOut()
                        + "\nDays: " + booking.getTotalDays()
                        + "\nAmount: ₹" + booking.getTotalAmount()
                        + "\nPayment: " + booking.getPaymentMode()
                        + "\nStatus: " + (booking.isPaid() ? "PAID" : "UNPAID");

                new Alert(Alert.AlertType.INFORMATION, msg).show();

                refreshBookings();
                refreshAction.run();

                nameField.clear();
                phoneField.clear();
                addressArea.clear();
                proofTypeBox.setValue(null);
                proofNumberField.clear();
                paymentBox.setValue(null);
                roomBox.setValue(null);
                promoField.clear();
                usePointsBox.setSelected(false);
                usePointsBox.setDisable(true);
                usePointsBox.setText("Redeem Loyalty Points");
                selectedAmenitiesLabel.setText("Select dates and a room to see amenities.");

                if (onBookingChanged != null) {
                    onBookingChanged.run();
                }

            } catch (Exception ex) {
                new Alert(Alert.AlertType.ERROR, ex.getMessage()).show();
            }
        });

        Label bookingTitle = new Label("Your Bookings");
        bookingTitle.getStyleClass().add("section-title");

        TableColumn<Booking, String> guestCol = new TableColumn<>("Guest");
        guestCol.setCellValueFactory(data ->
                new javafx.beans.property.SimpleStringProperty(data.getValue().getGuest().getName()));

        TableColumn<Booking, String> roomCol = new TableColumn<>("Room");
        roomCol.setCellValueFactory(data ->
                new javafx.beans.property.SimpleStringProperty(String.valueOf(data.getValue().getRoom().getRoomNumber())));

        TableColumn<Booking, String> checkInCol = new TableColumn<>("Check-In");
        checkInCol.setCellValueFactory(data ->
                new javafx.beans.property.SimpleStringProperty(data.getValue().getCheckIn().toString()));

        TableColumn<Booking, String> checkOutCol = new TableColumn<>("Check-Out");
        checkOutCol.setCellValueFactory(data ->
                new javafx.beans.property.SimpleStringProperty(data.getValue().getCheckOut().toString()));

        TableColumn<Booking, String> daysCol = new TableColumn<>("Days");
        daysCol.setCellValueFactory(data ->
                new javafx.beans.property.SimpleStringProperty(String.valueOf(data.getValue().getTotalDays())));

        TableColumn<Booking, String> amountCol = new TableColumn<>("Amount");
        amountCol.setCellValueFactory(data ->
                new javafx.beans.property.SimpleStringProperty("₹" + data.getValue().getTotalAmount()));

        TableColumn<Booking, String> paymentModeCol = new TableColumn<>("Payment Mode");
        paymentModeCol.setCellValueFactory(data ->
                new javafx.beans.property.SimpleStringProperty(data.getValue().getPaymentMode()));

        TableColumn<Booking, String> paymentStatusCol = new TableColumn<>("Payment Status");
        paymentStatusCol.setCellValueFactory(data ->
                new javafx.beans.property.SimpleStringProperty(data.getValue().isPaid() ? "PAID" : "UNPAID"));

        TableColumn<Booking, String> checkoutStatusCol = new TableColumn<>("Checkout Status");
        checkoutStatusCol.setCellValueFactory(data ->
                new javafx.beans.property.SimpleStringProperty(
                        data.getValue().isCheckoutRequested() ? "Requested" : "Not Requested"));

        TableColumn<Booking, String> bookingStatusCol = new TableColumn<>("Booking Status");
        bookingStatusCol.setCellValueFactory(data ->
                new javafx.beans.property.SimpleStringProperty(data.getValue().getBookingStatus()));

        bookingTable.getColumns().setAll(
                guestCol, roomCol, checkInCol, checkOutCol, daysCol,
                amountCol, paymentModeCol, paymentStatusCol, checkoutStatusCol, bookingStatusCol
        );
        bookingTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        bookingTable.setPrefHeight(280);
        bookingTable.getStyleClass().add("dark-table");

        refreshBookings();

        content.getChildren().addAll(
                formTitle,
                amenitiesTitle,
                singleAmenities,
                doubleAmenities,
                deluxeAmenities,
                guestLabel, nameField,
                phoneLabel, phoneBox,
                addressLabel, addressArea,
                proofTypeLabel, proofTypeBox,
                proofNumberLabel, proofNumberField,
                filterLabel, filterBox,
                checkInLabel, checkInPicker,
                checkOutLabel, checkOutPicker,
                roomLabel, roomBox,
                selectedAmenitiesLabel,
                paymentLabel, paymentBox,
                promoField, usePointsBox,
                infoLabel,
                bookBtn,
                new Separator(),
                bookingTitle,
                bookingTable
        );

        ScrollPane scrollPane = new ScrollPane(content);
        scrollPane.setFitToWidth(true);
        scrollPane.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scrollPane.setVbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);
        scrollPane.setStyle("-fx-background: transparent; -fx-background-color: transparent;");

        getChildren().add(scrollPane);
        VBox.setVgrow(scrollPane, Priority.ALWAYS);
    }

    private Label createAmenityLabel(String roomName, RoomType type) {
        Label label = new Label(roomName + " → ₹" + type.getPrice() + " → " + type.getAmenities());
        label.getStyleClass().add("subtle-label");
        label.setWrapText(true);
        return label;
    }

    private void disablePastDates(DatePicker picker) {
        picker.setDayCellFactory(dp -> new DateCell() {
            @Override
            public void updateItem(LocalDate item, boolean empty) {
                super.updateItem(item, empty);
                setDisable(empty || item.isBefore(LocalDate.now()));
            }
        });
    }

    private void refreshRoomsForDates(DatePicker checkInPicker, DatePicker checkOutPicker, Label infoLabel, TextField maxPriceField, ComboBox<String> typeFilter, TextField amenityFilter) {
        LocalDate in = checkInPicker.getValue();
        LocalDate out = checkOutPicker.getValue();

        roomBox.getItems().clear();
        roomBox.setValue(null);

        if (in == null || out == null) {
            infoLabel.setText("Select both check-in and check-out dates.");
            return;
        }

        if (!out.isAfter(in)) {
            infoLabel.setText("Check-out must be after check-in.");
            return;
        }

        java.util.List<Room> available = service.getAvailableRooms(in, out);
        
        double maxPrice = Double.MAX_VALUE;
        try {
            if (!maxPriceField.getText().trim().isEmpty()) {
                maxPrice = Double.parseDouble(maxPriceField.getText().trim());
            }
        } catch (NumberFormatException ignored) {}

        String type = typeFilter.getValue();
        String amenity = amenityFilter.getText().trim().toLowerCase();

        java.util.List<Room> filtered = new java.util.ArrayList<>();
        for (Room r : available) {
            boolean priceOk = r.getType().getPrice() <= maxPrice;
            boolean typeOk = "ALL".equals(type) || r.getType().name().equals(type);
            boolean amenityOk = amenity.isEmpty() || r.getType().getAmenities().toLowerCase().contains(amenity);
            
            if (priceOk && typeOk && amenityOk) {
                filtered.add(r); // Matches all filters
            }
        }

        roomBox.setItems(FXCollections.observableArrayList(filtered));

        if (roomBox.getItems().isEmpty()) {
            infoLabel.setText("No rooms available for selected dates and filters.");
        } else {
            infoLabel.setText("Available rooms loaded based on filters.");
        }
    }

    private void refreshBookings() {
        bookingTable.setItems(FXCollections.observableArrayList(service.getBookings()));
        bookingTable.refresh();
    }
}