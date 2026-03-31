import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;

public class AddRoomView extends VBox {

    private HotelDataService service = HotelDataService.getInstance();

    public AddRoomView() {

        setSpacing(15);
        setPadding(new Insets(20));
        setStyle("-fx-background-color: transparent;");

        Label title = new Label("Add Room");
        title.getStyleClass().add("section-title");

        Label roomNumberLabel = new Label("Room Number");
        roomNumberLabel.getStyleClass().add("subtle-label");

        TextField roomNumberField = new TextField();
        roomNumberField.setPromptText("Enter Room Number");
        roomNumberField.getStyleClass().add("dark-field");

        Label roomTypeLabel = new Label("Room Type");
        roomTypeLabel.getStyleClass().add("subtle-label");

        ComboBox<RoomType> typeBox = new ComboBox<>();
        typeBox.getItems().addAll(RoomType.values());
        typeBox.setPromptText("Select Room Type");
        typeBox.getStyleClass().add("dark-combo");
        typeBox.setPrefWidth(270);

        Button addBtn = new Button("Add Room");
        addBtn.getStyleClass().add("primary-btn");

        addBtn.setOnAction(e -> {

            try {
                int number = Integer.parseInt(roomNumberField.getText());

                if (number <= 0) {
                    new Alert(Alert.AlertType.ERROR,
                            "Room number must be greater than 0").show();
                    return;
                }

                if (typeBox.getValue() == null) {
                    new Alert(Alert.AlertType.ERROR,
                            "Select room type").show();
                    return;
                }

                service.addRoom(number, typeBox.getValue());

                new Alert(Alert.AlertType.INFORMATION,
                        "Room Added Successfully!").show();

                roomNumberField.clear();
                typeBox.setValue(null);

            } catch (NumberFormatException ex) {
                new Alert(Alert.AlertType.ERROR,
                        "Enter valid room number").show();
            } catch (Exception ex) {
                new Alert(Alert.AlertType.ERROR,
                        ex.getMessage()).show();
            }
        });

        getChildren().addAll(
                title,
                roomNumberLabel, roomNumberField,
                roomTypeLabel, typeBox,
                addBtn
        );
    }
}