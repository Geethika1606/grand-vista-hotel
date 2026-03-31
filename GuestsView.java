import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;

public class GuestsView extends VBox {

    private HotelDataService service = HotelDataService.getInstance();
    private TableView<Guest> table = new TableView<>();

    public GuestsView() {

        setSpacing(15);
        setPadding(new Insets(20));
        setStyle("-fx-background-color: transparent;");

        Label title = new Label("Guests");
        title.getStyleClass().add("section-title");

        TableColumn<Guest, String> idCol = new TableColumn<>("Guest ID");
        idCol.setCellValueFactory(data ->
                new javafx.beans.property.SimpleStringProperty(String.valueOf(data.getValue().getId())));
        idCol.setPrefWidth(90);

        TableColumn<Guest, String> nameCol = new TableColumn<>("Name");
        nameCol.setCellValueFactory(data ->
                new javafx.beans.property.SimpleStringProperty(data.getValue().getName()));
        nameCol.setPrefWidth(130);

        TableColumn<Guest, String> phoneCol = new TableColumn<>("Phone");
        phoneCol.setCellValueFactory(data ->
                new javafx.beans.property.SimpleStringProperty(data.getValue().getPhone()));
        phoneCol.setPrefWidth(120);

        TableColumn<Guest, String> addressCol = new TableColumn<>("Address");
        addressCol.setCellValueFactory(data ->
                new javafx.beans.property.SimpleStringProperty(data.getValue().getAddress()));
        addressCol.setPrefWidth(220);

        TableColumn<Guest, String> proofTypeCol = new TableColumn<>("ID Type");
        proofTypeCol.setCellValueFactory(data ->
                new javafx.beans.property.SimpleStringProperty(data.getValue().getIdProofType()));
        proofTypeCol.setPrefWidth(90);

        TableColumn<Guest, String> proofNoCol = new TableColumn<>("ID Number");
        proofNoCol.setCellValueFactory(data ->
                new javafx.beans.property.SimpleStringProperty(data.getValue().getIdProofNumber()));
        proofNoCol.setPrefWidth(130);

        table.getColumns().setAll(idCol, nameCol, phoneCol, addressCol, proofTypeCol, proofNoCol);
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        table.setPrefHeight(420);
        table.getStyleClass().add("dark-table");

        refreshTable();

        getChildren().addAll(title, table);
    }

    private void refreshTable() {
        table.setItems(FXCollections.observableArrayList(service.getGuests()));
    }
}
