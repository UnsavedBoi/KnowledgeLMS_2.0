package knowledgelms.controller;

import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.ButtonBar.ButtonData;
import javafx.scene.layout.GridPane;
import javafx.geometry.Insets;

import knowledgelms.model.Member;
import knowledgelms.service.LibraryService;

import java.util.List;
import java.util.Optional;

public class MemberController {

    @FXML private TextField searchField;
    @FXML private TableView<Member> memberTable;
    @FXML private TableColumn<Member, Number> idCol;
    @FXML private TableColumn<Member, String> nameCol;
    @FXML private TableColumn<Member, String> typeCol;
    @FXML private TableColumn<Member, String> emailCol;
    @FXML private TableColumn<Member, String> phoneCol;

    private final LibraryService service = new LibraryService();

    @FXML
    public void initialize() {
        boolean isLibrarian = LoginController.getCurrentUser() != null && LoginController.getCurrentUser().isLibrarian();

        idCol.setCellValueFactory(c -> new SimpleIntegerProperty(c.getValue().getMemberId()));
        nameCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getFullName()));
        typeCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getMembershipType()));
        emailCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getEmail()));
        phoneCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getPhone()));
        idCol.setSortable(true); nameCol.setSortable(true); typeCol.setSortable(true);
        emailCol.setSortable(true); phoneCol.setSortable(true);
        loadMembers(service.getAllMembers());

        // Students can only view and search, not add/update/view history
        if (!isLibrarian) {
            javafx.scene.Node addBtn = ((javafx.scene.Parent) memberTable.getParent()).lookup("#addMemberButton");
            javafx.scene.Node updateBtn = ((javafx.scene.Parent) memberTable.getParent()).lookup("#updateMemberButton");
            javafx.scene.Node historyBtn = ((javafx.scene.Parent) memberTable.getParent()).lookup("#historyButton");
            if (addBtn != null) { addBtn.setVisible(false); addBtn.setManaged(false); }
            if (updateBtn != null) { updateBtn.setVisible(false); updateBtn.setManaged(false); }
            if (historyBtn != null) { historyBtn.setVisible(false); historyBtn.setManaged(false); }
        }
    }

    private void loadMembers(List<Member> members) {
        memberTable.setItems(FXCollections.observableList(members));
    }

    @FXML
    private void handleUpdate() {
        Member selected = memberTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert(Alert.AlertType.WARNING, "No Selection", "Please select a member to update.");
            return;
        }

        Dialog<Void> dialog = new Dialog<>();
        dialog.setTitle("Update Member");
        dialog.setHeaderText("Update details for " + selected.getFullName());

        ButtonType saveButtonType = new ButtonType("Save", ButtonData.OK_DONE);
        ButtonType cancelButtonType = new ButtonType("Cancel", ButtonData.CANCEL_CLOSE);
        dialog.getDialogPane().getButtonTypes().addAll(saveButtonType, cancelButtonType);

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20));

        TextField nameField = new TextField(selected.getFullName());
        TextField phoneField = new TextField(selected.getPhone());
        TextField addressField = new TextField(selected.getAddress());

        grid.add(new Label("Full Name:"), 0, 0); grid.add(nameField, 1, 0);
        grid.add(new Label("Phone:"), 0, 1); grid.add(phoneField, 1, 1);
        grid.add(new Label("Address:"), 0, 2); grid.add(addressField, 1, 2);

        dialog.getDialogPane().setContent(grid);

        dialog.setResultConverter(dialogButton -> {
            if (dialogButton == saveButtonType) {
                if (!nameField.getText().trim().isEmpty()) selected.setFullName(nameField.getText().trim());
                if (!phoneField.getText().trim().isEmpty()) selected.setPhone(phoneField.getText().trim());
                if (!addressField.getText().trim().isEmpty()) selected.setAddress(addressField.getText().trim());

                String status = service.updateMember(selected);
                switch (status) {
                    case "OK" -> {
                        showAlert(Alert.AlertType.INFORMATION, "Success", "Member updated.");
                        loadMembers(service.getAllMembers());
                    }
                    case "DUPLICATE" -> showAlert(Alert.AlertType.ERROR, "Error",
                            "Phone number already used by another member.");
                    default -> showAlert(Alert.AlertType.ERROR, "Error", "Update failed.");
                }
            }
            return null;
        });

        dialog.showAndWait();
    }

    @FXML
    private void handleHistory() {
        Member selected = memberTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert(Alert.AlertType.WARNING, "No Selection", "Please select a member to view history.");
            return;
        }

        List<knowledgelms.model.Transaction> history = service.getMemberHistory(selected.getMemberId());
        if (history.isEmpty()) {
            showAlert(Alert.AlertType.INFORMATION, "No History",
                    selected.getFullName() + " has no borrow history.");
            return;
        }

        StringBuilder sb = new StringBuilder();
        sb.append("Borrow history for ").append(selected.getFullName()).append(":\n\n");
        for (knowledgelms.model.Transaction t : history) {
            sb.append("• ").append(t.getBookTitle())
              .append(" — Issued: ").append(t.getIssueDate())
              .append(" | Due: ").append(t.getDueDate())
              .append(" | Status: ").append(t.getStatus())
              .append(" | Fine: Rs.").append(String.format("%.2f", t.getFineAmount()))
              .append("\n");
        }

        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Borrow History");
        alert.setHeaderText("History for " + selected.getFullName());
        alert.setContentText(sb.toString());
        alert.getDialogPane().setPrefWidth(500);
        alert.showAndWait();
    }

    @FXML
    private void handleSearch() {
        String kw = searchField.getText().trim();
        loadMembers(kw.isEmpty() ? service.getAllMembers() : service.searchMembers(kw));
    }

    @FXML
    private void handleAdd() {
        Dialog<Member> dialog = new Dialog<>();
        dialog.setTitle("Add New Member");
        dialog.setHeaderText("Enter member details");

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
        TextField addressField = new TextField();
        addressField.setPromptText("Address");
        PasswordField passwordField = new PasswordField();
        passwordField.setPromptText("Password (min " + LibraryService.MIN_PASSWORD_LENGTH + " chars)");

        grid.add(new Label("Full Name:"), 0, 0); grid.add(nameField, 1, 0);
        grid.add(new Label("Email:"), 0, 1); grid.add(emailField, 1, 1);
        grid.add(new Label("Phone:"), 0, 2); grid.add(phoneField, 1, 2);
        grid.add(new Label("Address:"), 0, 3); grid.add(addressField, 1, 3);
        grid.add(new Label("Password:"), 0, 4); grid.add(passwordField, 1, 4);

        dialog.getDialogPane().setContent(grid);

        dialog.setResultConverter(dialogButton -> {
            if (dialogButton == addButtonType) {
                Member m = new Member();
                m.setFullName(nameField.getText().trim());
                m.setEmail(emailField.getText().trim());
                m.setPhone(phoneField.getText().trim());
                m.setAddress(addressField.getText().trim());
                return m;
            }
            return null;
        });

        Optional<Member> result = dialog.showAndWait();
        result.ifPresent(member -> {
            String password = passwordField.getText();
            if (member.getFullName().isEmpty() || member.getEmail().isEmpty()) {
                showAlert(Alert.AlertType.WARNING, "Validation", "Name and Email are required.");
                return;
            }
            if (password.length() < LibraryService.MIN_PASSWORD_LENGTH) {
                showAlert(Alert.AlertType.WARNING, "Validation",
                        "Password must be at least " + LibraryService.MIN_PASSWORD_LENGTH + " characters.");
                return;
            }
            String status = service.addMember(member, password);
            switch (status) {
                case "OK" -> {
                    showAlert(Alert.AlertType.INFORMATION, "Success",
                            "Member registered! They can log in with their email and password.");
                    loadMembers(service.getAllMembers());
                }
                case "DUPLICATE" -> showAlert(Alert.AlertType.ERROR, "Error",
                        "Email or Phone already exists.");
                default -> showAlert(Alert.AlertType.ERROR, "Error", "Failed to register member.");
            }
        });
    }

    private void showAlert(Alert.AlertType type, String title, String message) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
