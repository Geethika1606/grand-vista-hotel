import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;

public class RoomsViews extends VBox {

    private HotelDataService service = HotelDataService.getInstance();
    private TableView<Room> table = new TableView<>();

    public RoomsViews() {

        setSpacing(15);
        setPadding(new Insets(20));
        setStyle("-fx-background-color: transparent;");

        Label title = new Label("Rooms");
        title.getStyleClass().add("section-title");

        TableColumn<Room, String> numberCol = new TableColumn<>("Room No");
        numberCol.setCellValueFactory(data ->
                new javafx.beans.property.SimpleStringProperty(
                        String.valueOf(data.getValue().getRoomNumber())
                )
        );
        numberCol.setPrefWidth(100);

        TableColumn<Room, String> typeCol = new TableColumn<>("Type");
        typeCol.setCellValueFactory(data ->
                new javafx.beans.property.SimpleStringProperty(
                        data.getValue().getType().toString()
                )
        );
        typeCol.setPrefWidth(120);

        TableColumn<Room, String> priceCol = new TableColumn<>("Price");
        priceCol.setCellValueFactory(data ->
                new javafx.beans.property.SimpleStringProperty(
                        "₹" + data.getValue().getType().getPrice()
                )
        );
        priceCol.setPrefWidth(120);

        TableColumn<Room, String> amenitiesCol = new TableColumn<>("Amenities");
        amenitiesCol.setCellValueFactory(data ->
                new javafx.beans.property.SimpleStringProperty(
                        data.getValue().getType().getAmenities()
                )
        );
        amenitiesCol.setPrefWidth(320);

        TableColumn<Room, String> statusCol = new TableColumn<>("Status");
        statusCol.setCellValueFactory(data -> {

            Room room = data.getValue();
            boolean booked = false;

            for (Booking b : service.getBookings()) {
                if (b.getRoom().getRoomNumber() == room.getRoomNumber()) {
                    booked = true;
                    break;
                }
            }

            return new javafx.beans.property.SimpleStringProperty(
                    booked ? "BOOKED" : "AVAILABLE"
            );
        });
        statusCol.setPrefWidth(120);

        table.getColumns().setAll(numberCol, typeCol, priceCol, amenitiesCol, statusCol);
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        table.setPrefHeight(420);
        table.getStyleClass().add("dark-table");

        refreshTable();

        this.sceneProperty().addListener((obs, oldScene, newScene) -> refreshTable());

        getChildren().addAll(title, table);
    }

    private void refreshTable() {
        table.setItems(FXCollections.observableArrayList(service.getRooms()));
        table.refresh();
    }
}