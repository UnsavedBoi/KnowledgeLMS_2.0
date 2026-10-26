package knowledgelms.controller;

import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.ButtonBar.ButtonData;
import javafx.scene.layout.GridPane;
import javafx.geometry.Insets;

import knowledgelms.model.LoggedInUser;
import knowledgelms.service.LibraryService;

import java.util.Optional;

public class AccountController {

    @FXML private Label nameLabel;
    @FXML private Label emailLabel;

    private final LibraryService service = new LibraryService();

    @FXML
    public void initialize() {
        LoggedInUser user = LoginController.getCurrentUser();
        if (user != null) {
            nameLabel.setText("Name: " + user.getFullName());
            emailLabel.setText("Email: " + user.getEmail());
        }
    }

    @FXML
    private void handleChangeEmail() {
        LoggedInUser currentUser = LoginController.getCurrentUser();
        if (currentUser == null) return;

        Dialog<Void> dialog = new Dialog<>();
        dialog.setTitle("Change Email");
        dialog.setHeaderText("Enter new email and current password");

        ButtonType saveButtonType = new ButtonType("Save", ButtonData.OK_DONE);
        ButtonType cancelButtonType = new ButtonType("Cancel", ButtonData.CANCEL_CLOSE);
        dialog.getDialogPane().getButtonTypes().addAll(saveButtonType, cancelButtonType);

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20));

        TextField newEmailField = new TextField();
        newEmailField.setPromptText("New email");
        PasswordField currentPasswordField = new PasswordField();
        currentPasswordField.setPromptText("Current password");

        grid.add(new Label("New Email:"), 0, 0); grid.add(newEmailField, 1, 0);
        grid.add(new Label("Current Password:"), 0, 1); grid.add(currentPasswordField, 1, 1);

        dialog.getDialogPane().setContent(grid);

        dialog.setResultConverter(dialogButton -> {
            if (dialogButton == saveButtonType) {
                String newEmail = newEmailField.getText().trim();
                String currentPassword = currentPasswordField.getText();

                if (newEmail.isEmpty() || currentPassword.isEmpty()) {
                    showAlert(Alert.AlertType.WARNING, "Validation", "All fields are required.");
                    return null;
                }

                String status = service.changeEmail(currentUser, currentPassword, newEmail);
                switch (status) {
                    case "OK" -> {
                        LoginController.setCurrentUser(currentUser.withEmail(newEmail));
                        emailLabel.setText("Email: " + newEmail);
                        showAlert(Alert.AlertType.INFORMATION, "Success",
                                "Email updated. Use " + newEmail + " next time you log in.");
                    }
                    case "WRONG_PASSWORD" -> showAlert(Alert.AlertType.ERROR, "Error",
                            "Incorrect current password.");
                    case "INVALID_EMAIL" -> showAlert(Alert.AlertType.ERROR, "Error",
                            "That does not look like a valid email.");
                    case "SAME_EMAIL" -> showAlert(Alert.AlertType.ERROR, "Error",
                            "That is already your email.");
                    case "DUPLICATE" -> showAlert(Alert.AlertType.ERROR, "Error",
                            "Email already used by another account.");
                    default -> showAlert(Alert.AlertType.ERROR, "Error", "Update failed.");
                }
            }
            return null;
        });

        dialog.showAndWait();
    }

    @FXML
    private void handleChangePassword() {
        LoggedInUser currentUser = LoginController.getCurrentUser();
        if (currentUser == null) return;

        Dialog<Void> dialog = new Dialog<>();
        dialog.setTitle("Change Password");
        dialog.setHeaderText("Enter current and new password");

        ButtonType saveButtonType = new ButtonType("Save", ButtonData.OK_DONE);
        ButtonType cancelButtonType = new ButtonType("Cancel", ButtonData.CANCEL_CLOSE);
        dialog.getDialogPane().getButtonTypes().addAll(saveButtonType, cancelButtonType);

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20));

        PasswordField currentPasswordField = new PasswordField();
        currentPasswordField.setPromptText("Current password");
        PasswordField newPasswordField = new PasswordField();
        newPasswordField.setPromptText("New password (min " + LibraryService.MIN_PASSWORD_LENGTH + " chars)");
        PasswordField confirmPasswordField = new PasswordField();
        confirmPasswordField.setPromptText("Confirm new password");

        grid.add(new Label("Current Password:"), 0, 0); grid.add(currentPasswordField, 1, 0);
        grid.add(new Label("New Password:"), 0, 1); grid.add(newPasswordField, 1, 1);
        grid.add(new Label("Confirm:"), 0, 2); grid.add(confirmPasswordField, 1, 2);

        dialog.getDialogPane().setContent(grid);

        dialog.setResultConverter(dialogButton -> {
            if (dialogButton == saveButtonType) {
                String currentPassword = currentPasswordField.getText();
                String newPassword = newPasswordField.getText();
                String confirmPassword = confirmPasswordField.getText();

                if (currentPassword.isEmpty() || newPassword.isEmpty()) {
                    showAlert(Alert.AlertType.WARNING, "Validation", "All fields are required.");
                    return null;
                }
                if (!newPassword.equals(confirmPassword)) {
                    showAlert(Alert.AlertType.ERROR, "Error", "Passwords do not match.");
                    return null;
                }

                String status = service.changePassword(currentUser, currentPassword, newPassword);
                switch (status) {
                    case "OK" -> showAlert(Alert.AlertType.INFORMATION, "Success",
                            "Password changed successfully.");
                    case "WRONG_PASSWORD" -> showAlert(Alert.AlertType.ERROR, "Error",
                            "Incorrect current password.");
                    case "SAME_PASSWORD" -> showAlert(Alert.AlertType.ERROR, "Error",
                            "New password must be different.");
                    case "TOO_SHORT" -> showAlert(Alert.AlertType.ERROR, "Error",
                            "Minimum " + LibraryService.MIN_PASSWORD_LENGTH + " characters.");
                    default -> showAlert(Alert.AlertType.ERROR, "Error", "Update failed.");
                }
            }
            return null;
        });

        dialog.showAndWait();
    }

    private void showAlert(Alert.AlertType type, String title, String message) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
