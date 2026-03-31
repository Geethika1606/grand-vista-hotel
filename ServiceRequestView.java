import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

public class ServiceRequestView extends VBox {

    private HotelDataService service = HotelDataService.getInstance();
    private TableView<ServiceRequest> table = new TableView<>();

    public ServiceRequestView() {

        setSpacing(15);
        setPadding(new Insets(20));
        setStyle("-fx-background-color: transparent;");

        Label title = new Label("Service Requests");
        title.getStyleClass().add("section-title");

        TableColumn<ServiceRequest, String> guestCol = new TableColumn<>("Guest");
        guestCol.setCellValueFactory(data ->
                new javafx.beans.property.SimpleStringProperty(
                        data.getValue().getBooking().getGuest().getName()
                )
        );
        guestCol.setPrefWidth(140);

        TableColumn<ServiceRequest, String> roomCol = new TableColumn<>("Room");
        roomCol.setCellValueFactory(data ->
                new javafx.beans.property.SimpleStringProperty(
                        String.valueOf(data.getValue().getBooking().getRoom().getRoomNumber())
                )
        );
        roomCol.setPrefWidth(90);

        TableColumn<ServiceRequest, String> serviceCol = new TableColumn<>("Service");
        serviceCol.setCellValueFactory(data ->
                new javafx.beans.property.SimpleStringProperty(
                        data.getValue().getServiceType()
                )
        );
        serviceCol.setPrefWidth(180);

        TableColumn<ServiceRequest, String> dateCol = new TableColumn<>("Request Date");
        dateCol.setCellValueFactory(data ->
                new javafx.beans.property.SimpleStringProperty(
                        data.getValue().getRequestDate().toString()
                )
        );
        dateCol.setPrefWidth(130);

        TableColumn<ServiceRequest, String> statusCol = new TableColumn<>("Status");
        statusCol.setCellValueFactory(data ->
                new javafx.beans.property.SimpleStringProperty(
                        data.getValue().getStatus()
                )
        );
        statusCol.setPrefWidth(140);

        table.getColumns().setAll(guestCol, roomCol, serviceCol, dateCol, statusCol);
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        table.setPrefHeight(380);
        table.getStyleClass().add("dark-table");

        Button inProgressBtn = new Button("Mark In Progress");
        inProgressBtn.getStyleClass().add("primary-btn");

        Button completeBtn = new Button("Mark Completed");
        completeBtn.getStyleClass().add("primary-btn");

        inProgressBtn.setOnAction(e -> {
            ServiceRequest selected = table.getSelectionModel().getSelectedItem();

            if (selected == null) {
                new Alert(Alert.AlertType.WARNING, "Select a service request first").show();
                return;
            }

            service.markServiceInProgress(selected);
            refreshTable();
            new Alert(Alert.AlertType.INFORMATION, "Service marked as IN_PROGRESS").show();
        });

        completeBtn.setOnAction(e -> {
            ServiceRequest selected = table.getSelectionModel().getSelectedItem();

            if (selected == null) {
                new Alert(Alert.AlertType.WARNING, "Select a service request first").show();
                return;
            }

            service.completeServiceRequest(selected);
            refreshTable();
            new Alert(Alert.AlertType.INFORMATION, "Service marked as COMPLETED").show();
        });

        HBox buttons = new HBox(10, inProgressBtn, completeBtn);

        refreshTable();

        getChildren().addAll(title, table, buttons);
    }

    private void refreshTable() {
        table.setItems(FXCollections.observableArrayList(service.getServiceRequests()));
        table.refresh();
    }
}