import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.*;
import javafx.stage.Stage;

public class Main extends Application {

    private BorderPane root = new BorderPane();
    private String currentRole = null;

    @Override
    public void start(Stage stage) {

        // Start fresh every run
        HotelDataService.getInstance().resetDataFile();

        root.setCenter(new LoginView(this::showDashboard));

        Scene scene = new Scene(root, 1100, 650);
        scene.getStylesheets().add(getClass().getResource("styles.css").toExternalForm());

        stage.setTitle("Hotel Management System");
        stage.setScene(scene);
        stage.show();
    }

    private void showDashboard(String role) {
        currentRole = role;
        setPage(new DashboardView(role));
    }

    private void setPage(Region content) {
        if (currentRole == null) {
            return;
        }

        root.setTop(createTopBar());
        root.setLeft(createSidebar());
        root.setCenter(createDarkCenter(content));
        root.setStyle("-fx-background-color: linear-gradient(to bottom right, #0f172a, #111827);");
    }

    private HBox createTopBar() {
        HBox topBar = new HBox();
        topBar.getStyleClass().add("top-bar");
        topBar.setPadding(new Insets(14, 18, 14, 18));
        topBar.setSpacing(10);

        Label roleLabel = new Label("Logged in as: " + currentRole);
        roleLabel.setStyle("-fx-font-size: 18px; -fx-font-weight: bold; -fx-text-fill: white;");

        Button logoutBtn = new Button("Logout");
        logoutBtn.getStyleClass().add("danger-btn");

        logoutBtn.setOnAction(e -> {
            currentRole = null;
            root.setLeft(null);
            root.setTop(null);
            root.setCenter(new LoginView(this::showDashboard));
        });

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        topBar.getChildren().addAll(roleLabel, spacer, logoutBtn);
        return topBar;
    }

    private VBox createSidebar() {
        HotelDataService service = HotelDataService.getInstance();

        VBox box = new VBox(15);
        box.getStyleClass().add("sidebar");
        box.setPrefWidth(220);

        Button dashboardBtn = new Button("Dashboard");
        Button roomsBtn = new Button("Rooms");
        Button bookingBtn = new Button("Booking");

        styleSidebarButton(dashboardBtn);
        styleSidebarButton(roomsBtn);
        styleSidebarButton(bookingBtn);

        dashboardBtn.setOnAction(e -> setPage(new DashboardView(currentRole)));
        roomsBtn.setOnAction(e -> setPage(new RoomsViews()));
        bookingBtn.setOnAction(e -> setPage(new BookingView(this::refreshCurrentLayout)));

        box.getChildren().addAll(dashboardBtn, roomsBtn, bookingBtn);

        if ("USER".equals(currentRole) && !service.getBookings().isEmpty()) {
            Button cancelBookingBtn = new Button("Cancel Booking");
            Button userServicesBtn = new Button("Services");

            styleSidebarButton(cancelBookingBtn);
            styleSidebarButton(userServicesBtn);

            cancelBookingBtn.setOnAction(e -> setPage(new CancelBookingView(this::refreshCurrentLayout)));
            userServicesBtn.setOnAction(e -> setPage(new UserServiceView()));

            box.getChildren().addAll(cancelBookingBtn, userServicesBtn);
        }

        if ("ADMIN".equals(currentRole)) {
            Button addRoomBtn = new Button("Add Room");
            Button checkoutBtn = new Button("Checkout");
            Button guestsBtn = new Button("Guests");
            Button historyBtn = new Button("History");
            Button serviceBtn = new Button("Service Requests");
            Button calendarBtn = new Button("Calendar");

            styleSidebarButton(addRoomBtn);
            styleSidebarButton(checkoutBtn);
            styleSidebarButton(guestsBtn);
            styleSidebarButton(historyBtn);
            styleSidebarButton(serviceBtn);
            styleSidebarButton(calendarBtn);

            addRoomBtn.setOnAction(e -> setPage(new AddRoomView()));
            checkoutBtn.setOnAction(e -> setPage(new CheckoutView()));
            guestsBtn.setOnAction(e -> setPage(new GuestsView()));
            historyBtn.setOnAction(e -> setPage(new HistoryView()));
            serviceBtn.setOnAction(e -> setPage(new ServiceRequestView()));
            calendarBtn.setOnAction(e -> setPage(new CalendarView()));

            box.getChildren().addAll(addRoomBtn, checkoutBtn, guestsBtn, historyBtn, serviceBtn, calendarBtn);
        }

        return box;
    }

    private void refreshCurrentLayout() {
        if (currentRole == null) {
            return;
        }

        root.setLeft(createSidebar());
    }

    private StackPane createDarkCenter(Region content) {
        StackPane centerPane = new StackPane(content);
        centerPane.setStyle("-fx-background-color: linear-gradient(to bottom right, #0f172a, #111827);");
        return centerPane;
    }

    private void styleSidebarButton(Button button) {
        button.setMaxWidth(Double.MAX_VALUE);
        button.getStyleClass().add("sidebar-btn");
    }

    public static void main(String[] args) {
        launch();
    }
}