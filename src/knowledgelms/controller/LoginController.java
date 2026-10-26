package knowledgelms.controller;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Stage;

import knowledgelms.model.LoggedInUser;
import knowledgelms.service.LibraryService;

/**
 * Controller for the Login screen.
 */
public class LoginController {

    @FXML private TextField emailField;
    @FXML private PasswordField passwordField;
    @FXML private Button loginButton;
    @FXML private Label errorLabel;

    private final LibraryService service = new LibraryService();
    private static LoggedInUser currentUser;

    public static LoggedInUser getCurrentUser() { return currentUser; }
    public static void setCurrentUser(LoggedInUser u) { currentUser = u; }

    @FXML
    private void handleLogin() {
        errorLabel.setVisible(false);
        String email = emailField.getText().trim();
        String password = passwordField.getText();

        if (email.isEmpty() || password.isEmpty()) {
            showError("Please enter both email and password.");
            return;
        }

        try {
            LoggedInUser user = service.login(email, password);
            if (user != null) {
                currentUser = user;
                openMainView();
            } else {
                showError("Invalid email or password.");
            }
        } catch (Exception e) {
            showError("Error: " + e.getMessage());
        }
    }

    private void openMainView() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/knowledgelms/view/MainView.fxml"));
            Parent root = loader.load();
            Stage stage = (Stage) loginButton.getScene().getWindow();
            Scene scene = new Scene(root, 800, 600);
            scene.getStylesheets().add(getClass().getResource("/knowledgelms/view/style.css").toExternalForm());
            stage.setScene(scene);
            stage.setResizable(true);
            stage.setTitle("KnowledgeLMS 2.0 — " + currentUser.getFullName() + " (" + currentUser.getRoleLabel() + ")");
        } catch (Exception e) {
            showError("Failed to load main view: " + e.getMessage());
        }
    }

    private void showError(String msg) {
        errorLabel.setText(msg);
        errorLabel.setVisible(true);
    }
}
