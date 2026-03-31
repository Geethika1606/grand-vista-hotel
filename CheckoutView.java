import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

public class CheckoutView extends VBox {

    private HotelDataService service = HotelDataService.getInstance();
    private TableView<Booking> table = new TableView<>();

    public CheckoutView() {

        setSpacing(15);
        setPadding(new Insets(20));
        setStyle("-fx-background-color: transparent;");

        Label title = new Label("Checkout Requests");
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
        paymentStatusCol.setPrefWidth(130);

        table.getColumns().setAll(
                guestCol, roomCol, checkInCol, checkOutCol,
                amountCol, paymentModeCol, paymentStatusCol
        );
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        table.setPrefHeight(360);
        table.getStyleClass().add("dark-table");

        Button markPaidBtn = new Button("Mark as Paid");
        Button approveBtn = new Button("Approve Checkout");
        Button rejectBtn = new Button("Reject Request");

        markPaidBtn.getStyleClass().add("primary-btn");
        approveBtn.getStyleClass().add("primary-btn");
        rejectBtn.getStyleClass().add("danger-btn");

        markPaidBtn.setOnAction(e -> {
            Booking selected = table.getSelectionModel().getSelectedItem();

            if (selected == null) {
                new Alert(Alert.AlertType.WARNING, "Select a booking first").show();
                return;
            }

            if (selected.isPaid()) {
                new Alert(Alert.AlertType.INFORMATION, "Already paid").show();
                return;
            }

            selected.markAsPaid();
            service.saveData();
            refreshTable();

            new Alert(Alert.AlertType.INFORMATION, "Payment marked as PAID").show();
        });

        approveBtn.setOnAction(e -> {
            Booking selected = table.getSelectionModel().getSelectedItem();

            if (selected == null) {
                new Alert(Alert.AlertType.WARNING, "Select a booking first").show();
                return;
            }

            if (!selected.isPaid()) {
                new Alert(Alert.AlertType.ERROR, "Payment is still UNPAID. Mark payment first.").show();
                return;
            }

            service.checkout(selected);
            String invoicePath = service.generateInvoice(selected);
            refreshTable();

            if (invoicePath != null) {
                new Alert(Alert.AlertType.INFORMATION, "Checkout approved successfully!\nInvoice generated: " + invoicePath).show();
            } else {
                new Alert(Alert.AlertType.INFORMATION, "Checkout approved successfully!").show();
            }
        });

        rejectBtn.setOnAction(e -> {
            Booking selected = table.getSelectionModel().getSelectedItem();

            if (selected == null) {
                new Alert(Alert.AlertType.WARNING, "Select a booking first").show();
                return;
            }

            service.rejectCheckoutRequest(selected);
            refreshTable();

            new Alert(Alert.AlertType.INFORMATION, "Checkout request rejected").show();
        });

        HBox buttons = new HBox(10, markPaidBtn, approveBtn, rejectBtn);

        refreshTable();

        getChildren().addAll(title, table, buttons);
    }

    private void refreshTable() {
        table.setItems(FXCollections.observableArrayList(service.getPendingCheckoutRequests()));
    }
}

