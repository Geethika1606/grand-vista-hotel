import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;

public class CancelBookingView extends VBox {

    private HotelDataService service = HotelDataService.getInstance();
    private TableView<Booking> table = new TableView<>();

    public CancelBookingView(Runnable onBookingCancelled) {

        setSpacing(15);
        setPadding(new Insets(20));
        setStyle("-fx-background-color: transparent;");

        Label title = new Label("Cancel Booking");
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

        TableColumn<Booking, String> amountCol = new TableColumn<>("Amount");
        amountCol.setCellValueFactory(data ->
                new javafx.beans.property.SimpleStringProperty("₹" + data.getValue().getTotalAmount()));

        TableColumn<Booking, String> paymentCol = new TableColumn<>("Payment");
        paymentCol.setCellValueFactory(data ->
                new javafx.beans.property.SimpleStringProperty(data.getValue().isPaid() ? "PAID" : "UNPAID"));

        table.getColumns().setAll(guestCol, roomCol, checkInCol, checkOutCol, amountCol, paymentCol);
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        table.setPrefHeight(420);
        table.getStyleClass().add("dark-table");

        Button cancelBtn = new Button("Cancel Selected Booking");
        cancelBtn.getStyleClass().add("danger-btn");

        cancelBtn.setOnAction(e -> {
            Booking selected = table.getSelectionModel().getSelectedItem();

            if (selected == null) {
                new Alert(Alert.AlertType.WARNING, "Select a booking first").show();
                return;
            }

            Alert confirm = new Alert(
                    Alert.AlertType.CONFIRMATION,
                    "Are you sure you want to cancel this booking?",
                    ButtonType.YES,
                    ButtonType.NO
            );
            confirm.setHeaderText("Confirm Cancellation");

            confirm.showAndWait().ifPresent(response -> {
                if (response == ButtonType.YES) {
                    service.cancelBooking(selected);
                    refreshTable();

                    new Alert(Alert.AlertType.INFORMATION, "Booking cancelled successfully").show();

                    if (onBookingCancelled != null) {
                        onBookingCancelled.run();
                    }
                }
            });
        });

        refreshTable();

        getChildren().addAll(title, table, cancelBtn);
    }

    private void refreshTable() {
        table.setItems(FXCollections.observableArrayList(service.getBookings()));
        table.refresh();
    }
}