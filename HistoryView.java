import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;

public class HistoryView extends VBox {

    private HotelDataService service = HotelDataService.getInstance();
    private TableView<Booking> table = new TableView<>();

    public HistoryView() {

        setSpacing(15);
        setPadding(new Insets(20));
        setStyle("-fx-background-color: transparent;");

        Label title = new Label("Booking History");
        title.getStyleClass().add("section-title");

        TableColumn<Booking, String> guestCol = new TableColumn<>("Guest");
        guestCol.setCellValueFactory(data ->
                new javafx.beans.property.SimpleStringProperty(data.getValue().getGuest().getName()));
        guestCol.setPrefWidth(120);

        TableColumn<Booking, String> roomCol = new TableColumn<>("Room");
        roomCol.setCellValueFactory(data ->
                new javafx.beans.property.SimpleStringProperty(String.valueOf(data.getValue().getRoom().getRoomNumber())));
        roomCol.setPrefWidth(80);

        TableColumn<Booking, String> checkInCol = new TableColumn<>("Check-In");
        checkInCol.setCellValueFactory(data ->
                new javafx.beans.property.SimpleStringProperty(data.getValue().getCheckIn().toString()));
        checkInCol.setPrefWidth(110);

        TableColumn<Booking, String> checkOutCol = new TableColumn<>("Check-Out");
        checkOutCol.setCellValueFactory(data ->
                new javafx.beans.property.SimpleStringProperty(data.getValue().getCheckOut().toString()));
        checkOutCol.setPrefWidth(110);

        TableColumn<Booking, String> daysCol = new TableColumn<>("Days");
        daysCol.setCellValueFactory(data ->
                new javafx.beans.property.SimpleStringProperty(String.valueOf(data.getValue().getTotalDays())));
        daysCol.setPrefWidth(70);

        TableColumn<Booking, String> amountCol = new TableColumn<>("Amount");
        amountCol.setCellValueFactory(data ->
                new javafx.beans.property.SimpleStringProperty("₹" + data.getValue().getTotalAmount()));
        amountCol.setPrefWidth(110);

        TableColumn<Booking, String> paymentModeCol = new TableColumn<>("Payment Mode");
        paymentModeCol.setCellValueFactory(data ->
                new javafx.beans.property.SimpleStringProperty(data.getValue().getPaymentMode()));
        paymentModeCol.setPrefWidth(140);

        TableColumn<Booking, String> paymentStatusCol = new TableColumn<>("Payment Status");
        paymentStatusCol.setCellValueFactory(data ->
                new javafx.beans.property.SimpleStringProperty(data.getValue().isPaid() ? "PAID" : "UNPAID"));
        paymentStatusCol.setPrefWidth(120);

        table.getColumns().setAll(
                guestCol, roomCol, checkInCol, checkOutCol,
                daysCol, amountCol, paymentModeCol, paymentStatusCol
        );
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        table.setPrefHeight(420);
        table.getStyleClass().add("dark-table");

        Button downloadBtn = new Button("Download Invoice");
        downloadBtn.getStyleClass().add("primary-btn");

        downloadBtn.setOnAction(e -> {
            Booking selected = table.getSelectionModel().getSelectedItem();
            if (selected == null) {
                new Alert(Alert.AlertType.WARNING, "Select a booking first").show();
                return;
            }

            String path = service.generateInvoice(selected);
            if (path != null) {
                new Alert(Alert.AlertType.INFORMATION, "Invoice regenerated successfully at:\n" + path).show();
            } else {
                new Alert(Alert.AlertType.ERROR, "Failed to regenerate invoice.").show();
            }
        });

        refreshTable();

        getChildren().addAll(title, table, downloadBtn);
    }

    private void refreshTable() {
        table.setItems(FXCollections.observableArrayList(service.getHistory()));
    }
}
