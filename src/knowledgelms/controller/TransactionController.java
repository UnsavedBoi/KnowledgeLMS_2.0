package knowledgelms.controller;

import javafx.beans.property.SimpleDoubleProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.ButtonBar.ButtonData;
import javafx.scene.layout.GridPane;
import javafx.geometry.Insets;

import knowledgelms.model.Transaction;
import knowledgelms.service.LibraryService;

import java.util.List;
import java.util.Optional;

public class TransactionController {

    @FXML private TableView<Transaction> txnTable;
    @FXML private TableColumn<Transaction, Number> idCol;
    @FXML private TableColumn<Transaction, String> memberCol;
    @FXML private TableColumn<Transaction, String> bookCol;
    @FXML private TableColumn<Transaction, String> issuedCol;
    @FXML private TableColumn<Transaction, String> dueCol;
    @FXML private TableColumn<Transaction, String> statusCol;
    @FXML private TableColumn<Transaction, Number> fineCol;
    @FXML private Button issueButton;
    @FXML private Button returnButton;

    private final LibraryService service = new LibraryService();

    @FXML
    public void initialize() {
        var user = LoginController.getCurrentUser();
        boolean isStudent = user != null && !user.isLibrarian();
        boolean isHeadLibrarian = user != null && user.isLibrarian() && "Head Librarian".equalsIgnoreCase(user.getRoleLabel());
        boolean isSeniorOrStaff = user != null && user.isLibrarian() && !isHeadLibrarian;

        idCol.setCellValueFactory(c -> new SimpleIntegerProperty(c.getValue().getTransactionId()));
        memberCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getMemberName()));
        bookCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getBookTitle()));
        issuedCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getIssueDate()));
        dueCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getDueDate()));
        statusCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getStatus()));
        fineCol.setCellValueFactory(c -> new SimpleDoubleProperty(c.getValue().getFineAmount()));
        idCol.setSortable(true); memberCol.setSortable(true); bookCol.setSortable(true);
        issuedCol.setSortable(true); dueCol.setSortable(true); statusCol.setSortable(true);
        fineCol.setSortable(true);

        // Students can issue and return; Head Librarian cannot issue/return; other staff can issue but not return
        if (isHeadLibrarian) {
            issueButton.setVisible(false); issueButton.setManaged(false);
            returnButton.setVisible(false); returnButton.setManaged(false);
        } else if (isSeniorOrStaff) {
            returnButton.setVisible(false); returnButton.setManaged(false);
        }

        loadTransactions(service.getAllTransactions());
    }

    private void loadTransactions(List<Transaction> txns) {
        txnTable.setItems(FXCollections.observableList(txns));
    }

    @FXML
    private void handleIssue() {
        Dialog<Void> dialog = new Dialog<>();
        dialog.setTitle("Issue a Book");
        dialog.setHeaderText("Enter issue details");

        ButtonType issueButtonType = new ButtonType("Issue", ButtonData.OK_DONE);
        ButtonType cancelButtonType = new ButtonType("Cancel", ButtonData.CANCEL_CLOSE);
        dialog.getDialogPane().getButtonTypes().addAll(issueButtonType, cancelButtonType);

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20));

        TextField memberIdField = new TextField();
        memberIdField.setPromptText("Member ID");
        TextField bookIdField = new TextField();
        bookIdField.setPromptText("Book ID");
        TextField librarianIdField = new TextField();
        librarianIdField.setPromptText("Librarian ID");

        grid.add(new Label("Member ID:"), 0, 0); grid.add(memberIdField, 1, 0);
        grid.add(new Label("Book ID:"), 0, 1); grid.add(bookIdField, 1, 1);
        grid.add(new Label("Librarian ID:"), 0, 2); grid.add(librarianIdField, 1, 2);

        dialog.getDialogPane().setContent(grid);

        dialog.setResultConverter(dialogButton -> {
            if (dialogButton == issueButtonType) {
                try {
                    int memberId = Integer.parseInt(memberIdField.getText().trim());
                    int bookId = Integer.parseInt(bookIdField.getText().trim());
                    int librarianId = Integer.parseInt(librarianIdField.getText().trim());

                    String status = service.issueBook(memberId, bookId, librarianId);
                    switch (status) {
                        case "OK" -> showAlert(Alert.AlertType.INFORMATION, "Success",
                                "Book issued! Due in " + LibraryService.LOAN_DAYS + " days.");
                        case "LIMIT" -> showAlert(Alert.AlertType.ERROR, "Error",
                                "Member has reached their borrow limit.");
                        case "UNAVAILABLE" -> showAlert(Alert.AlertType.ERROR, "Error",
                                "No copies available.");
                        case "NOT_FOUND" -> showAlert(Alert.AlertType.ERROR, "Error",
                                "Member or Book not found.");
                        default -> showAlert(Alert.AlertType.ERROR, "Error", "Unexpected error.");
                    }
                    loadTransactions(service.getAllTransactions());
                } catch (NumberFormatException e) {
                    showAlert(Alert.AlertType.WARNING, "Validation", "Please enter valid numbers.");
                }
            }
            return null;
        });

        dialog.showAndWait();
    }

    @FXML
    private void handleReturn() {
        Dialog<Void> dialog = new Dialog<>();
        dialog.setTitle("Return a Book");
        dialog.setHeaderText("Enter return details");

        ButtonType returnButtonType = new ButtonType("Return", ButtonData.OK_DONE);
        ButtonType cancelButtonType = new ButtonType("Cancel", ButtonData.CANCEL_CLOSE);
        dialog.getDialogPane().getButtonTypes().addAll(returnButtonType, cancelButtonType);

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20));

        TextField txnIdField = new TextField();
        txnIdField.setPromptText("Transaction ID");
        TextField bookIdField = new TextField();
        bookIdField.setPromptText("Book ID");

        grid.add(new Label("Transaction ID:"), 0, 0); grid.add(txnIdField, 1, 0);
        grid.add(new Label("Book ID:"), 0, 1); grid.add(bookIdField, 1, 1);

        dialog.getDialogPane().setContent(grid);

        dialog.setResultConverter(dialogButton -> {
            if (dialogButton == returnButtonType) {
                try {
                    int txnId = Integer.parseInt(txnIdField.getText().trim());
                    int bookId = Integer.parseInt(bookIdField.getText().trim());

                    double fine = service.returnBook(txnId, bookId);
                    if (fine < 0) {
                        showAlert(Alert.AlertType.ERROR, "Error",
                                "Transaction not found or book already returned.");
                    } else if (fine == 0) {
                        showAlert(Alert.AlertType.INFORMATION, "Success",
                                "Book returned on time. No fine.");
                    } else {
                        showAlert(Alert.AlertType.INFORMATION, "Book Returned",
                                "Fine Amount: Rs." + String.format("%.2f", fine));
                    }
                    loadTransactions(service.getAllTransactions());
                } catch (NumberFormatException e) {
                    showAlert(Alert.AlertType.WARNING, "Validation", "Please enter valid numbers.");
                }
            }
            return null;
        });

        dialog.showAndWait();
    }

    @FXML
    private void handleActive() {
        var user = LoginController.getCurrentUser();
        if (user != null && !user.isLibrarian()) {
            // Students only see their own active transactions
            loadTransactions(service.getMemberHistory(user.getUserId()).stream()
                    .filter(t -> "—".equals(t.getReturnDate()))
                    .toList());
        } else {
            loadTransactions(service.getActiveTransactions());
        }
    }

    @FXML
    private void handleOverdue() {
        var user = LoginController.getCurrentUser();
        if (user != null && !user.isLibrarian()) {
            // Students only see their own overdue
            loadTransactions(service.getMemberHistory(user.getUserId()).stream()
                    .filter(t -> {
                        if ("Overdue".equalsIgnoreCase(t.getStatus())) return true;
                        if (t.getFineAmount() > 0) return true;
                        try {
                            boolean unreturned = "—".equals(t.getReturnDate());
                            boolean pastDue = java.time.LocalDate.parse(t.getDueDate()).isBefore(java.time.LocalDate.now());
                            return unreturned && pastDue;
                        } catch (Exception e) { return false; }
                    })
                    .toList());
        } else {
            loadTransactions(service.getOverdueTransactions());
        }
    }

    private void showAlert(Alert.AlertType type, String title, String message) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
