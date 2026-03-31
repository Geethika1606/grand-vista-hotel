import javafx.geometry.Insets;
import javafx.scene.control.Label;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.scene.chart.BarChart;
import javafx.scene.chart.CategoryAxis;
import javafx.scene.chart.NumberAxis;
import javafx.scene.chart.PieChart;
import javafx.scene.chart.XYChart;

public class DashboardView extends VBox {

    private HotelDataService service = HotelDataService.getInstance();

    public DashboardView(String role) {

        setSpacing(25);
        setPadding(new Insets(25));
        setStyle("-fx-background-color: transparent;");

        Label title = new Label("Dashboard");
        title.setStyle("-fx-text-fill: white; -fx-font-size: 32px; -fx-font-weight: bold;");

        int totalRooms = service.getRooms().size();
        int bookedRooms = service.getBookings().size();
        int availableRooms = totalRooms - bookedRooms;

        VBox card1 = createCard("Total Rooms", String.valueOf(totalRooms), "🛏");
        VBox card2 = createCard("Active Bookings", String.valueOf(bookedRooms), "📖");
        VBox card3 = createCard("Available Rooms", String.valueOf(availableRooms), "✨");

        GridPane grid = new GridPane();
        grid.setHgap(20);
        grid.setVgap(20);

        grid.add(card1, 0, 0);
        grid.add(card2, 1, 0);
        grid.add(card3, 2, 0);

        getChildren().addAll(title, grid);

        if ("ADMIN".equals(role)) {
            double totalRevenue = service.getTotalRevenue();
            double paidRevenue = service.getPaidRevenue();
            double pendingRevenue = service.getPendingRevenue();

            Label revenueTitle = new Label("Revenue Overview");
            revenueTitle.setStyle("-fx-text-fill: white; -fx-font-size: 24px; -fx-font-weight: bold;");

            VBox revenueCard1 = createCard("Total Revenue", "₹" + formatAmount(totalRevenue), "💰");
            VBox revenueCard2 = createCard("Paid Revenue", "₹" + formatAmount(paidRevenue), "✅");
            VBox revenueCard3 = createCard("Pending Revenue", "₹" + formatAmount(pendingRevenue), "⏳");

            GridPane revenueGrid = new GridPane();
            revenueGrid.setHgap(20);
            revenueGrid.setVgap(20);

            revenueGrid.add(revenueCard1, 0, 0);
            revenueGrid.add(revenueCard2, 1, 0);
            revenueGrid.add(revenueCard3, 2, 0);

            // Add Charts
            HBox chartsBox = new HBox(30);
            
            ObservableList<PieChart.Data> pieChartData =
                FXCollections.observableArrayList(
                new PieChart.Data("Occupied", bookedRooms),
                new PieChart.Data("Available", availableRooms));
            PieChart pieChart = new PieChart(pieChartData);
            pieChart.setTitle("Current Room Occupancy");
            // Set preferred styles to fit dark mode better
            pieChart.setStyle("-fx-text-fill: white; -fx-title-side: top;");

            CategoryAxis xAxis = new CategoryAxis();
            xAxis.setLabel("Payment Status");
            NumberAxis yAxis = new NumberAxis();
            yAxis.setLabel("Revenue (₹)");

            BarChart<String, Number> barChart = new BarChart<>(xAxis, yAxis);
            barChart.setTitle("Revenue Breakdown");

            XYChart.Series<String, Number> series = new XYChart.Series<>();
            series.setName("Revenue");
            series.getData().add(new XYChart.Data<>("Paid", paidRevenue));
            series.getData().add(new XYChart.Data<>("Pending", pendingRevenue));

            barChart.getData().add(series);
            
            pieChart.setPrefWidth(350);
            pieChart.setPrefHeight(300);
            barChart.setPrefWidth(400);
            barChart.setPrefHeight(300);

            chartsBox.getChildren().addAll(pieChart, barChart);

            getChildren().addAll(revenueTitle, revenueGrid, chartsBox);
        } else {
            // For general user, maybe just show the pie chart
            ObservableList<PieChart.Data> pieChartData =
                FXCollections.observableArrayList(
                new PieChart.Data("Occupied", bookedRooms),
                new PieChart.Data("Available", availableRooms));
            PieChart pieChart = new PieChart(pieChartData);
            pieChart.setTitle("Current Room Occupancy");
            pieChart.setPrefHeight(300);
            pieChart.setPrefWidth(350);

            getChildren().add(pieChart);
        }

    }

    private VBox createCard(String title, String value, String emoji) {

        VBox box = new VBox(10);
        box.setPadding(new Insets(18));
        box.setPrefWidth(220);
        box.setPrefHeight(140);
        box.setStyle(
                "-fx-background-color: #1f2937;" +
                "-fx-background-radius: 18;" +
                "-fx-border-color: #374151;" +
                "-fx-border-radius: 18;"
        );

        Label icon = new Label(emoji);
        icon.setStyle("-fx-font-size: 22px; -fx-text-fill: white;");

        Label t = new Label(title);
        t.setStyle("-fx-text-fill: #9ca3af; -fx-font-size: 14px;");

        Label v = new Label(value);
        v.setStyle("-fx-text-fill: white; -fx-font-size: 26px; -fx-font-weight: bold;");

        box.getChildren().addAll(icon, t, v);

        return box;
    }

    private String formatAmount(double amount) {
        return String.format("%.0f", amount);
    }
}