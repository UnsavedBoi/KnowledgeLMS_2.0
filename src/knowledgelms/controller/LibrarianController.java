package knowledgelms.controller;

import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.ButtonBar.ButtonData;
import javafx.scene.layout.GridPane;
import javafx.geometry.Insets;

import knowledgelms.model.Librarian;
import knowledgelms.service.LibraryService;

import java.util.List;
import java.util.Optional;

public class LibrarianController {

    @FXML private TextField searchField;
    @FXML private TableView<Librarian> librarianTable;
    @FXML private TableColumn<Librarian, Number> idCol;
    @FXML private TableColumn<Librarian, String> nameCol;
    @FXML private TableColumn<Librarian, String> roleCol;
    @FXML private TableColumn<Librarian, String> emailCol;

    private final LibraryService service = new LibraryService();

    @FXML
    public void initialize() {
        idCol.setCellValueFactory(c -> new SimpleIntegerProperty(c.getValue().getLibrarianId()));
        nameCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getFullName()));
        roleCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getRole()));
        emailCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getEmail()));
        // Enable sorting
        idCol.setSortable(true); nameCol.setSortable(true); roleCol.setSortable(true);
        emailCol.setSortable(true);
        loadLibrarians(service.getAllLibrarians());
    }

    private void loadLibrarians(List<Librarian> librarians) {
        librarianTable.setItems(FXCollections.observableList(librarians));
    }

    @FXML
    private void handleSearch() {
        String kw = searchField.getText().trim();
        loadLibrarians(kw.isEmpty() ? service.getAllLibrarians() : service.searchLibrarians(kw));
    }

    @FXML
    private void handleAdd() {
        Dialog<Librarian> dialog = new Dialog<>();
        dialog.setTitle("Add New Librarian");
        dialog.setHeaderText("Enter librarian details");

        ButtonType addButtonType = new ButtonType("Add", ButtonData.OK_DONE);
        ButtonType cancelButtonType = new ButtonType("Cancel", ButtonData.CANCEL_CLOSE);
        dialog.getDialogPane().getButtonTypes().addAll(addButtonType, cancelButtonType);

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20));

        TextField nameField = new TextField();
        nameField.setPromptText("Full Name");
        TextField emailField = new TextField();
        emailField.setPromptText("Email");
        TextField phoneField = new TextField();
        phoneField.setPromptText("Phone");
        TextField roleField = new TextField();
        roleField.setPromptText("Role (Head Librarian / Senior Staff / Staff / Assistant)");
        PasswordField passwordField = new PasswordField();
        passwordField.setPromptText("Password (min " + LibraryService.MIN_PASSWORD_LENGTH + " chars)");

        grid.add(new Label("Full Name:"), 0, 0); grid.add(nameField, 1, 0);
        grid.add(new Label("Email:"), 0, 1); grid.add(emailField, 1, 1);
        grid.add(new Label("Phone:"), 0, 2); grid.add(phoneField, 1, 2);
        grid.add(new Label("Role:"), 0, 3); grid.add(roleField, 1, 3);
        grid.add(new Label("Password:"), 0, 4); grid.add(passwordField, 1, 4);

        dialog.getDialogPane().setContent(grid);

        dialog.setResultConverter(dialogButton -> {
            if (dialogButton == addButtonType) {
                Librarian l = new Librarian();
                l.setFullName(nameField.getText().trim());
                l.setEmail(emailField.getText().trim());
                l.setPhone(phoneField.getText().trim());
                l.setRole(roleField.getText().trim());
                return l;
            }
            return null;
        });

        Optional<Librarian> result = dialog.showAndWait();
        result.ifPresent(librarian -> {
            String password = passwordField.getText();
            if (librarian.getFullName().isEmpty() || librarian.getEmail().isEmpty()) {
                showAlert(Alert.AlertType.WARNING, "Validation", "Name and Email are required.");
                return;
            }
            if (password.length() < LibraryService.MIN_PASSWORD_LENGTH) {
                showAlert(Alert.AlertType.WARNING, "Validation",
                        "Password must be at least " + LibraryService.MIN_PASSWORD_LENGTH + " characters.");
                return;
            }
            String status = service.addLibrarian(librarian, password);
            switch (status) {
                case "OK" -> {
                    showAlert(Alert.AlertType.INFORMATION, "Success",
                            "Librarian \"" + librarian.getFullName() + "\" added!");
                    loadLibrarians(service.getAllLibrarians());
                }
                case "DUPLICATE" -> showAlert(Alert.AlertType.ERROR, "Error",
                        "Email or Phone already exists.");
                default -> showAlert(Alert.AlertType.ERROR, "Error", "Failed to add librarian.");
            }
        });
    }

    @FXML
    private void handleDelete() {
        Librarian selected = librarianTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert(Alert.AlertType.WARNING, "No Selection", "Please select a librarian to delete.");
            return;
        }

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Delete Librarian");
        confirm.setHeaderText("Delete \"" + selected.getFullName() + "\" (" + selected.getRole() + ")?");
        confirm.setContentText("This action cannot be undone.");
        Optional<ButtonType> result = confirm.showAndWait();

        if (result.isPresent() && result.get() == ButtonType.OK) {
            String status = service.deleteLibrarian(selected.getLibrarianId());
            switch (status) {
                case "OK" -> {
                    showAlert(Alert.AlertType.INFORMATION, "Success",
                            "Librarian \"" + selected.getFullName() + "\" deleted.");
                    loadLibrarians(service.getAllLibrarians());
                }
                case "HAS_TRANSACTIONS" -> showAlert(Alert.AlertType.ERROR, "Error",
                        "Cannot delete — this librarian has transaction records.");
                case "NOT_FOUND" -> showAlert(Alert.AlertType.ERROR, "Error", "Librarian not found.");
                default -> showAlert(Alert.AlertType.ERROR, "Error", "Unexpected error.");
            }
        }
    }

    private void showAlert(Alert.AlertType type, String title, String message) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
