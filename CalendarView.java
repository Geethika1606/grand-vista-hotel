import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.Tooltip;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class CalendarView extends VBox {

    private final HotelDataService service = HotelDataService.getInstance();
    private static final int DAYS_TO_SHOW = 15;

    public CalendarView() {
        setSpacing(20);
        setPadding(new Insets(25));
        setStyle("-fx-background-color: transparent;");

        Label title = new Label("Visual Booking Calendar (15 Days)");
        title.setStyle("-fx-text-fill: white; -fx-font-size: 28px; -fx-font-weight: bold;");

        HBox legend = new HBox(15);
        legend.setAlignment(Pos.CENTER_LEFT);
        
        Label availableLabel = new Label("Available");
        availableLabel.setStyle("-fx-text-fill: white;");
        Label availableBox = new Label("    ");
        availableBox.setStyle("-fx-background-color: #22c55e; -fx-background-radius: 4;");
        
        Label bookedLabel = new Label("Booked");
        bookedLabel.setStyle("-fx-text-fill: white;");
        Label bookedBox = new Label("    ");
        bookedBox.setStyle("-fx-background-color: #ef4444; -fx-background-radius: 4;");

        legend.getChildren().addAll(availableBox, availableLabel, bookedBox, bookedLabel);

        GridPane grid = new GridPane();
        grid.setHgap(4);
        grid.setVgap(4);
        grid.setStyle("-fx-background-color: #1f2937; -fx-padding: 15; -fx-background-radius: 8;");

        LocalDate today = LocalDate.now();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd MMM");

        // Top-left blank space
        Label blank = new Label("");
        grid.add(blank, 0, 0);

        for (int i = 0; i < DAYS_TO_SHOW; i++) {
            LocalDate date = today.plusDays(i);
            Label dateLabel = new Label(date.format(formatter));
            dateLabel.setStyle("-fx-text-fill: #9ca3af; -fx-font-weight: bold; -fx-font-size: 11px;");
            dateLabel.setPrefWidth(60);
            dateLabel.setAlignment(Pos.CENTER);
            grid.add(dateLabel, i + 1, 0);
        }

        List<Room> rooms = service.getRooms();

        for (int r = 0; r < rooms.size(); r++) {
            Room room = rooms.get(r);
            Label roomLabel = new Label("Room " + room.getRoomNumber() + " (" + room.getType() + ")");
            roomLabel.setStyle("-fx-text-fill: white; -fx-font-weight: bold; -fx-font-size: 12px;");
            roomLabel.setPrefWidth(140);
            grid.add(roomLabel, 0, r + 1);

            for (int d = 0; d < DAYS_TO_SHOW; d++) {
                LocalDate date = today.plusDays(d);
                Label cell = new Label();
                cell.setPrefSize(60, 30);
                
                boolean available = service.isRoomAvailable(room, date, date.plusDays(1));
                
                if (available) {
                    cell.setStyle("-fx-background-color: #22c55e; -fx-background-radius: 4;");
                    Tooltip.install(cell, new Tooltip("Room " + room.getRoomNumber() + "\n" + date.format(formatter) + "\nAvailable"));
                } else {
                    cell.setStyle("-fx-background-color: #ef4444; -fx-background-radius: 4;");
                    Tooltip.install(cell, new Tooltip("Room " + room.getRoomNumber() + "\n" + date.format(formatter) + "\nBooked"));
                }
                
                grid.add(cell, d + 1, r + 1);
            }
        }

        ScrollPane scroll = new ScrollPane(grid);
        scroll.setStyle("-fx-background: transparent; -fx-background-color: transparent;");
        scroll.setFitToWidth(true);
        scroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);

        getChildren().addAll(title, legend, scroll);
    }
}
