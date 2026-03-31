import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;

public class UserServiceView extends VBox {

    private HotelDataService service = HotelDataService.getInstance();
    private TableView<Booking> bookingTable = new TableView<>();

    public UserServiceView() {

        setSpacing(15);
        setPadding(new Insets(20));
        setStyle("-fx-background-color: transparent;");

        Label title = new Label("Request Hotel Service");
        title.getStyleClass().add("section-title");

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

        bookingTable.getColumns().setAll(guestCol, roomCol, checkInCol, checkOutCol);
        bookingTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        bookingTable.setPrefHeight(260);
        bookingTable.getStyleClass().add("dark-table");

        Label serviceLabel = new Label("Select Service");
        serviceLabel.getStyleClass().add("subtle-label");

        ComboBox<String> serviceBox = new ComboBox<>();
        serviceBox.getItems().addAll(
                "Room Cleaning",
                "Laundry",
                "Food Delivery",
                "Extra Pillow",
                "Wake-up Call"
        );
        serviceBox.setPromptText("Select Service");
        serviceBox.getStyleClass().add("dark-combo");
        serviceBox.setPrefWidth(270);

        Button requestBtn = new Button("Request Service");
        requestBtn.getStyleClass().add("primary-btn");

        requestBtn.setOnAction(e -> {
            Booking selectedBooking = bookingTable.getSelectionModel().getSelectedItem();
            String selectedService = serviceBox.getValue();

            if (selectedBooking == null) {
                new Alert(Alert.AlertType.WARNING, "Select a booking first").show();
                return;
            }

            if (selectedService == null) {
                new Alert(Alert.AlertType.WARNING, "Select a service").show();
                return;
            }

            try {
                ServiceRequest request = new ServiceRequest(selectedBooking, selectedService);
                service.addServiceRequest(request);
                serviceBox.setValue(null);
                new Alert(Alert.AlertType.INFORMATION, "Service request sent successfully").show();
            } catch (Exception ex) {
                new Alert(Alert.AlertType.ERROR, ex.getMessage()).show();
            }
        });

        refreshTable();

        getChildren().addAll(title, bookingTable, serviceLabel, serviceBox, requestBtn);
    }

    private void refreshTable() {
        bookingTable.setItems(FXCollections.observableArrayList(service.getBookings()));
        bookingTable.refresh();
    }
}