package knowledgelms.controller;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import knowledgelms.model.LoggedInUser;

/**
 * Controller for the main dashboard — handles navigation between views.
 * Button visibility matches Main.java role-based logic.
 */
public class MainController {

    @FXML private Label userLabel;
    @FXML private StackPane contentArea;
    @FXML private Button reportsButton;
    @FXML private Button librariansButton;

    private LoggedInUser currentUser;

    @FXML
    public void initialize() {
        currentUser = LoginController.getCurrentUser();
        if (currentUser != null) {
            userLabel.setText("Logged in as: " + currentUser.getFullName() + " (" + currentUser.getRoleLabel() + ")");

            // Role-based visibility
            boolean isLibrarian = currentUser.isLibrarian();
            boolean canManageLibrarians = isLibrarian &&
                ("Head Librarian".equalsIgnoreCase(currentUser.getRoleLabel()) ||
                 "Senior Staff".equalsIgnoreCase(currentUser.getRoleLabel()));

            reportsButton.setVisible(isLibrarian);
            reportsButton.setManaged(isLibrarian);
            librariansButton.setVisible(canManageLibrarians);
            librariansButton.setManaged(canManageLibrarians);
        }

        // Keyboard shortcuts
        javafx.scene.input.KeyCombination booksCombo = new javafx.scene.input.KeyCodeCombination(
                javafx.scene.input.KeyCode.B, javafx.scene.input.KeyCombination.CONTROL_DOWN);
        javafx.scene.input.KeyCombination membersCombo = new javafx.scene.input.KeyCodeCombination(
                javafx.scene.input.KeyCode.M, javafx.scene.input.KeyCombination.CONTROL_DOWN);
        javafx.scene.input.KeyCombination txnsCombo = new javafx.scene.input.KeyCodeCombination(
                javafx.scene.input.KeyCode.T, javafx.scene.input.KeyCombination.CONTROL_DOWN);
        javafx.scene.input.KeyCombination reportsCombo = new javafx.scene.input.KeyCodeCombination(
                javafx.scene.input.KeyCode.R, javafx.scene.input.KeyCombination.CONTROL_DOWN);
        javafx.scene.input.KeyCombination librariansCombo = new javafx.scene.input.KeyCodeCombination(
                javafx.scene.input.KeyCode.L, javafx.scene.input.KeyCombination.CONTROL_DOWN);
        javafx.scene.input.KeyCombination accountCombo = new javafx.scene.input.KeyCodeCombination(
                javafx.scene.input.KeyCode.A, javafx.scene.input.KeyCombination.CONTROL_DOWN);

        if (userLabel.getScene() != null) {
            userLabel.getScene().getAccelerators().put(booksCombo, this::showBooks);
            userLabel.getScene().getAccelerators().put(membersCombo, this::showMembers);
            userLabel.getScene().getAccelerators().put(txnsCombo, this::showTransactions);
            userLabel.getScene().getAccelerators().put(reportsCombo, this::showReports);
            userLabel.getScene().getAccelerators().put(librariansCombo, this::showLibrarians);
            userLabel.getScene().getAccelerators().put(accountCombo, this::showAccount);
        }
    }

    @FXML
    private void showBooks() { loadView("/knowledgelms/view/BookManagementView.fxml"); }

    @FXML
    private void showMembers() { loadView("/knowledgelms/view/MemberManagementView.fxml"); }

    @FXML
    private void showTransactions() { loadView("/knowledgelms/view/TransactionView.fxml"); }

    @FXML
    private void showReports() {
        if (!currentUser.isLibrarian()) return;
        loadView("/knowledgelms/view/ReportsView.fxml");
    }

    @FXML
    private void showLibrarians() {
        if (!currentUser.isLibrarian()) return;
        String role = currentUser.getRoleLabel();
        if (!"Head Librarian".equalsIgnoreCase(role) && !"Senior Staff".equalsIgnoreCase(role)) return;
        loadView("/knowledgelms/view/LibrarianManagementView.fxml");
    }

    @FXML
    private void showAccount() { loadView("/knowledgelms/view/AccountView.fxml"); }

    @FXML
    private void handleLogout() {
        LoginController.setCurrentUser(null);
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/knowledgelms/view/LoginView.fxml"));
            Parent root = loader.load();
            Stage stage = (Stage) userLabel.getScene().getWindow();
            Scene scene = new Scene(root, 480, 520);
            scene.getStylesheets().add(getClass().getResource("/knowledgelms/view/style.css").toExternalForm());
            stage.setScene(scene);
            stage.setResizable(false);
            stage.setTitle("KnowledgeLMS 2.0 — Library Management System");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void loadView(String fxmlPath) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(fxmlPath));
            Parent view = loader.load();
            contentArea.getChildren().setAll(view);
        } catch (Exception e) {
            Label error = new Label("Failed to load view: " + e.getMessage());
            contentArea.getChildren().setAll(error);
        }
    }
}
