package knowledgelms.controller;

import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;

import knowledgelms.model.Book;
import knowledgelms.model.Member;
import knowledgelms.model.Transaction;
import knowledgelms.service.LibraryService;

import java.util.List;

public class ReportsController {

    @FXML private TableView<Object> reportTable;
    @FXML private TableColumn<Object, String> col1;
    @FXML private TableColumn<Object, String> col2;
    @FXML private TableColumn<Object, String> col3;
    @FXML private TableColumn<Object, String> col4;
    @FXML private TableColumn<Object, String> col5;

    private final LibraryService service = new LibraryService();

    @FXML
    public void initialize() {
        col1.setCellValueFactory(c -> new SimpleStringProperty(String.valueOf(getField(c.getValue(), 0))));
        col2.setCellValueFactory(c -> new SimpleStringProperty(String.valueOf(getField(c.getValue(), 1))));
        col3.setCellValueFactory(c -> new SimpleStringProperty(String.valueOf(getField(c.getValue(), 2))));
        col4.setCellValueFactory(c -> new SimpleStringProperty(String.valueOf(getField(c.getValue(), 3))));
        col5.setCellValueFactory(c -> new SimpleStringProperty(String.valueOf(getField(c.getValue(), 4))));
    }

    /**
     * Extracts a field from a Book, Member, or Transaction based on index.
     * Each type has exactly 5 columns mapped.
     */
    private Object getField(Object item, int index) {
        if (item instanceof Book b) {
            return switch (index) {
                case 0 -> b.getBookId();
                case 1 -> b.getTitle();
                case 2 -> b.getAuthor();
                case 3 -> b.getCategoryName();
                case 4 -> b.getAvailableCopies() + "/" + b.getTotalCopies();
                default -> "";
            };
        }
        if (item instanceof Member m) {
            return switch (index) {
                case 0 -> m.getMemberId();
                case 1 -> m.getFullName();
                case 2 -> m.getEmail();
                case 3 -> m.getPhone();
                case 4 -> m.getMembershipType();
                default -> "";
            };
        }
        if (item instanceof Transaction t) {
            return switch (index) {
                case 0 -> t.getTransactionId();
                case 1 -> t.getMemberName();
                case 2 -> t.getBookTitle();
                case 3 -> t.getIssueDate() + " → " + t.getDueDate();
                case 4 -> t.getStatus() + " | Rs." + String.format("%.2f", t.getFineAmount());
                default -> "";
            };
        }
        return "";
    }

    @FXML
    private void showAllBooks() {
        col1.setText("ID"); col2.setText("Title"); col3.setText("Author");
        col4.setText("Category"); col5.setText("Avail");
        List<Book> books = service.getAllBooks();
        List<Object> items = new java.util.ArrayList<>(books);
        reportTable.setItems(FXCollections.observableList(items));
    }

    @FXML
    private void showAllMembers() {
        col1.setText("ID"); col2.setText("Name"); col3.setText("Email");
        col4.setText("Phone"); col5.setText("Type");
        List<Member> members = service.getAllMembers();
        List<Object> items = new java.util.ArrayList<>(members);
        reportTable.setItems(FXCollections.observableList(items));
    }

    @FXML
    private void showAllTransactions() {
        col1.setText("TxnID"); col2.setText("Member"); col3.setText("Book");
        col4.setText("Issued → Due"); col5.setText("Status | Fine");
        List<Transaction> txns = service.getAllTransactions();
        List<Object> items = new java.util.ArrayList<>(txns);
        reportTable.setItems(FXCollections.observableList(items));
    }

    @FXML
    private void showOverdue() {
        col1.setText("TxnID"); col2.setText("Member"); col3.setText("Book");
        col4.setText("Issued → Due"); col5.setText("Status | Fine");
        List<Transaction> overdue = service.getOverdueTransactions();
        List<Object> items = new java.util.ArrayList<>(overdue);
        reportTable.setItems(FXCollections.observableList(items));
    }

    @FXML
    private void exportCsv() {
        if (reportTable.getItems().isEmpty()) {
            showAlert(Alert.AlertType.WARNING, "No Data", "No report data to export.");
            return;
        }

        javafx.stage.FileChooser fileChooser = new javafx.stage.FileChooser();
        fileChooser.setTitle("Save CSV Report");
        fileChooser.setInitialFileName("knowledgelms_report.csv");
        fileChooser.getExtensionFilters().add(
                new javafx.stage.FileChooser.ExtensionFilter("CSV Files", "*.csv"));

        java.io.File file = fileChooser.showSaveDialog(reportTable.getScene().getWindow());
        if (file == null) return;

        try (java.io.PrintWriter writer = new java.io.PrintWriter(file)) {
            // Write header row
            List<String> headers = new java.util.ArrayList<>();
            for (TableColumn<?, ?> col : reportTable.getColumns()) {
                headers.add(col.getText());
            }
            writer.println(String.join(",", headers));

            // Write data rows
            for (Object item : reportTable.getItems()) {
                List<String> row = new java.util.ArrayList<>();
                for (int i = 0; i < reportTable.getColumns().size(); i++) {
                    Object val = getField(item, i);
                    String cell = val == null ? "" : String.valueOf(val);
                    // Escape commas and quotes in CSV
                    if (cell.contains(",") || cell.contains("\"")) {
                        cell = "\"" + cell.replace("\"", "\"\"") + "\"";
                    }
                    row.add(cell);
                }
                writer.println(String.join(",", row));
            }

            showAlert(Alert.AlertType.INFORMATION, "Export Complete",
                    "Report exported to: " + file.getAbsolutePath());
        } catch (Exception e) {
            showAlert(Alert.AlertType.ERROR, "Export Failed", e.getMessage());
        }
    }

    private void showAlert(Alert.AlertType type, String title, String message) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
