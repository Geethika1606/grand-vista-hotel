import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

public class LoginView extends StackPane {

    public interface LoginHandler {
        void onLogin(String role);
    }

    public LoginView(LoginHandler handler) {

        setStyle("-fx-background-color: linear-gradient(to right, #0f172a, #1e293b);");

        BorderPane shell = new BorderPane();
        shell.setMaxWidth(900);
        shell.setMaxHeight(520);
        shell.setStyle(
                "-fx-background-color: white;" +
                "-fx-background-radius: 24;" +
                "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.25), 30, 0.2, 0, 10);"
        );

        // LEFT PANEL
        VBox leftPanel = new VBox(18);
        leftPanel.setPadding(new Insets(40));
        leftPanel.setPrefWidth(380);
        leftPanel.setAlignment(Pos.CENTER_LEFT);
        leftPanel.setStyle(
                "-fx-background-color: linear-gradient(to bottom right, #2563eb, #7c3aed);" +
                "-fx-background-radius: 24 0 0 24;"
        );

        Label appTitle = new Label("Hotel Management");
        appTitle.setTextFill(Color.WHITE);
        appTitle.setFont(Font.font("Segoe UI", FontWeight.EXTRA_BOLD, 30));

        Label appSubtitle = new Label(
                "Secure access for administrators\nand quick booking access for users."
        );
        appSubtitle.setTextFill(Color.rgb(255, 255, 255, 0.9));
        appSubtitle.setFont(Font.font("Segoe UI", 16));

        VBox featureBox = new VBox(12);
        featureBox.getChildren().addAll(
                createFeature("Admin control for rooms, guests, and checkout"),
                createFeature("Simple booking flow for normal users"),
                createFeature("Clean role-based hotel dashboard")
        );

        leftPanel.getChildren().addAll(appTitle, appSubtitle, featureBox);

        // RIGHT PANEL
        VBox rightPanel = new VBox(18);
        rightPanel.setPadding(new Insets(45, 50, 45, 50));
        rightPanel.setAlignment(Pos.CENTER);
        rightPanel.setStyle(
                "-fx-background-color: white;" +
                "-fx-background-radius: 0 24 24 0;"
        );

        Label loginTitle = new Label("Welcome Back");
        loginTitle.setFont(Font.font("Segoe UI", FontWeight.BOLD, 28));
        loginTitle.setTextFill(Color.web("#0f172a"));

        Label loginSub = new Label("Choose how you want to continue");
        loginSub.setTextFill(Color.web("#64748b"));
        loginSub.setFont(Font.font("Segoe UI", 14));

        ToggleGroup roleGroup = new ToggleGroup();

        RadioButton adminRadio = new RadioButton();
        RadioButton userRadio = new RadioButton();
        adminRadio.setToggleGroup(roleGroup);
        userRadio.setToggleGroup(roleGroup);
        userRadio.setSelected(true);

        styleRadio(adminRadio);
        styleRadio(userRadio);

        VBox adminCard = createRoleCard(
                "Admin",
                "Add rooms, checkout guests, and manage records",
                adminRadio
        );

        VBox userCard = createRoleCard(
                "User",
                "View rooms, check prices, and book a stay",
                userRadio
        );

        PasswordField passwordField = new PasswordField();
        passwordField.setPromptText("Enter admin password");
        passwordField.setMaxWidth(280);
        passwordField.setVisible(false);
        passwordField.setManaged(false);
        passwordField.setStyle(
                "-fx-background-radius: 12;" +
                "-fx-border-radius: 12;" +
                "-fx-border-color: #cbd5e1;" +
                "-fx-padding: 12;" +
                "-fx-font-size: 14;"
        );

        Label hint = new Label("Admin password is required only for admin login.");
        hint.setTextFill(Color.web("#94a3b8"));
        hint.setFont(Font.font("Segoe UI", 12));

        adminRadio.setOnAction(e -> {
            passwordField.setVisible(true);
            passwordField.setManaged(true);
        });

        userRadio.setOnAction(e -> {
            passwordField.clear();
            passwordField.setVisible(false);
            passwordField.setManaged(false);
        });

        Button loginBtn = new Button("Continue");
        loginBtn.setPrefWidth(280);
        loginBtn.setPrefHeight(44);
        loginBtn.setStyle(
                "-fx-background-color: linear-gradient(to right, #2563eb, #7c3aed);" +
                "-fx-text-fill: white;" +
                "-fx-font-size: 15;" +
                "-fx-font-weight: bold;" +
                "-fx-background-radius: 12;" +
                "-fx-cursor: hand;"
        );

        loginBtn.setOnMouseEntered(e ->
                loginBtn.setStyle(
                        "-fx-background-color: linear-gradient(to right, #1d4ed8, #6d28d9);" +
                        "-fx-text-fill: white;" +
                        "-fx-font-size: 15;" +
                        "-fx-font-weight: bold;" +
                        "-fx-background-radius: 12;" +
                        "-fx-cursor: hand;"
                )
        );

        loginBtn.setOnMouseExited(e ->
                loginBtn.setStyle(
                        "-fx-background-color: linear-gradient(to right, #2563eb, #7c3aed);" +
                        "-fx-text-fill: white;" +
                        "-fx-font-size: 15;" +
                        "-fx-font-weight: bold;" +
                        "-fx-background-radius: 12;" +
                        "-fx-cursor: hand;"
                )
        );

        Label footer = new Label("Hotel access portal");
        footer.setTextFill(Color.web("#94a3b8"));
        footer.setFont(Font.font("Segoe UI", 12));

        loginBtn.setOnAction(e -> {
            if (adminRadio.isSelected()) {
                if (passwordField.getText().equals("Geya@2024")) {
                    handler.onLogin("ADMIN");
                } else {
                    showError("Wrong admin password");
                }
            } else {
                handler.onLogin("USER");
            }
        });

        rightPanel.getChildren().addAll(
                loginTitle,
                loginSub,
                adminCard,
                userCard,
                passwordField,
                hint,
                loginBtn,
                footer
        );

        shell.setLeft(leftPanel);
        shell.setCenter(rightPanel);

        getChildren().add(shell);
        setAlignment(Pos.CENTER);
        setPadding(new Insets(30));
    }

    private HBox createFeature(String text) {
        Label bullet = new Label("●");
        bullet.setTextFill(Color.WHITE);
        bullet.setFont(Font.font("Segoe UI", FontWeight.BOLD, 14));

        Label label = new Label(text);
        label.setWrapText(true);
        label.setTextFill(Color.WHITE);
        label.setFont(Font.font("Segoe UI", 14));

        HBox row = new HBox(10, bullet, label);
        row.setAlignment(Pos.TOP_LEFT);
        return row;
    }

    private VBox createRoleCard(String title, String subtitle, RadioButton radio) {
        Label titleLabel = new Label(title);
        titleLabel.setFont(Font.font("Segoe UI", FontWeight.BOLD, 16));
        titleLabel.setTextFill(Color.web("#0f172a"));

        Label subLabel = new Label(subtitle);
        subLabel.setWrapText(true);
        subLabel.setTextFill(Color.web("#64748b"));
        subLabel.setFont(Font.font("Segoe UI", 13));

        HBox top = new HBox(10, radio, titleLabel);
        top.setAlignment(Pos.CENTER_LEFT);

        VBox card = new VBox(8, top, subLabel);
        card.setPrefWidth(300);
        card.setPadding(new Insets(14));
        card.setStyle(
                "-fx-background-color: #f8fafc;" +
                "-fx-border-color: #e2e8f0;" +
                "-fx-border-radius: 14;" +
                "-fx-background-radius: 14;"
        );

        return card;
    }

    private void styleRadio(RadioButton radio) {
        radio.setText("");
        radio.setFont(Font.font("Segoe UI", 14));
    }

    private void showError(String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Login Error");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}