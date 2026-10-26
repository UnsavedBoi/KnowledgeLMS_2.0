package knowledgelms.controller;

import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.ButtonBar.ButtonData;
import javafx.scene.layout.GridPane;
import javafx.geometry.Insets;

import knowledgelms.model.Book;
import knowledgelms.service.LibraryService;

import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Controller for the Book Management view.
 */
public class BookController {

    @FXML private TextField searchField;
    @FXML private TableView<Book> bookTable;
    @FXML private TableColumn<Book, Number> idCol;
    @FXML private TableColumn<Book, String> titleCol;
    @FXML private TableColumn<Book, String> authorCol;
    @FXML private TableColumn<Book, String> categoryCol;
    @FXML private TableColumn<Book, String> availCol;

    private final LibraryService service = new LibraryService();
    private boolean isLibrarian;

    @FXML
    public void initialize() {
        isLibrarian = LoginController.getCurrentUser() != null && LoginController.getCurrentUser().isLibrarian();

        idCol.setCellValueFactory(c -> new SimpleIntegerProperty(c.getValue().getBookId()));
        titleCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getTitle()));
        authorCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getAuthor()));
        categoryCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCategoryName()));
        availCol.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().getAvailableCopies() + "/" + c.getValue().getTotalCopies()));
        idCol.setSortable(true);
        titleCol.setSortable(true);
        authorCol.setSortable(true);
        categoryCol.setSortable(true);
        availCol.setSortable(true);
        loadBooks(service.getAllBooks());

        // Hide add/delete buttons for students
        if (!isLibrarian) {
            javafx.scene.Node addBtn = ((javafx.scene.Parent) bookTable.getParent()).lookup("#addButton");
            javafx.scene.Node deleteBtn = ((javafx.scene.Parent) bookTable.getParent()).lookup("#deleteButton");
            if (addBtn != null) { addBtn.setVisible(false); addBtn.setManaged(false); }
            if (deleteBtn != null) { deleteBtn.setVisible(false); deleteBtn.setManaged(false); }
        }
    }

    private void loadBooks(List<Book> books) {
        bookTable.setItems(FXCollections.observableList(books));
    }

    @FXML
    private void handleSearch() {
        String kw = searchField.getText().trim();
        if (kw.isEmpty()) {
            loadBooks(service.getAllBooks());
        } else {
            loadBooks(service.searchBooks(kw));
        }
    }

    @FXML
    private void handleAdd() {
        Dialog<Book> dialog = new Dialog<>();
        dialog.setTitle("Add New Book");
        dialog.setHeaderText("Enter book details");

        ButtonType addButtonType = new ButtonType("Add", ButtonData.OK_DONE);
        ButtonType cancelButtonType = new ButtonType("Cancel", ButtonData.CANCEL_CLOSE);
        dialog.getDialogPane().getButtonTypes().addAll(addButtonType, cancelButtonType);

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20));

        TextField titleField = new TextField();
        titleField.setPromptText("Title");
        TextField authorField = new TextField();
        authorField.setPromptText("Author");
        TextField publisherField = new TextField();
        publisherField.setPromptText("Publisher");
        TextField isbnField = new TextField();
        isbnField.setPromptText("ISBN");
        TextField copiesField = new TextField();
        copiesField.setPromptText("Number of copies");

        ComboBox<String> categoryCombo = new ComboBox<>();
        Map<Integer, String> categories = service.getAllCategories();
        categoryCombo.getItems().addAll(categories.values());
        categoryCombo.getItems().add("None");
        categoryCombo.setValue("None");

        grid.add(new Label("Title:"), 0, 0); grid.add(titleField, 1, 0);
        grid.add(new Label("Author:"), 0, 1); grid.add(authorField, 1, 1);
        grid.add(new Label("Publisher:"), 0, 2); grid.add(publisherField, 1, 2);
        grid.add(new Label("ISBN:"), 0, 3); grid.add(isbnField, 1, 3);
        grid.add(new Label("Copies:"), 0, 4); grid.add(copiesField, 1, 4);
        grid.add(new Label("Category:"), 0, 5); grid.add(categoryCombo, 1, 5);

        dialog.getDialogPane().setContent(grid);

        dialog.setResultConverter(dialogButton -> {
            if (dialogButton == addButtonType) {
                Book b = new Book();
                b.setTitle(titleField.getText().trim());
                b.setAuthor(authorField.getText().trim());
                b.setPublisher(publisherField.getText().trim());
                b.setIsbn(isbnField.getText().trim());
                try {
                    b.setTotalCopies(Integer.parseInt(copiesField.getText().trim()));
                    b.setAvailableCopies(b.getTotalCopies());
                } catch (NumberFormatException e) {
                    b.setTotalCopies(0);
                }
                return b;
            }
            return null;
        });

        Optional<Book> result = dialog.showAndWait();
        result.ifPresent(book -> {
            if (book.getTitle().isEmpty() || book.getAuthor().isEmpty()) {
                showAlert(Alert.AlertType.WARNING, "Validation", "Title and Author are required.");
                return;
            }
            // Find category ID
            int categoryId = 0;
            String selectedCat = categoryCombo.getValue();
            if (selectedCat != null && !selectedCat.equals("None")) {
                for (Map.Entry<Integer, String> entry : categories.entrySet()) {
                    if (entry.getValue().equals(selectedCat)) {
                        categoryId = entry.getKey();
                        break;
                    }
                }
            }
            String status = service.addBook(book, categoryId);
            switch (status) {
                case "OK" -> {
                    showAlert(Alert.AlertType.INFORMATION, "Success", "Book added successfully!");
                    loadBooks(service.getAllBooks());
                }
                case "DUPLICATE_ISBN" -> showAlert(Alert.AlertType.ERROR, "Error", "ISBN already exists.");
                default -> showAlert(Alert.AlertType.ERROR, "Error", "Failed to add book.");
            }
        });
    }

    @FXML
    private void handleDelete() {
        Book selected = bookTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert(Alert.AlertType.WARNING, "No Selection", "Please select a book to delete.");
            return;
        }

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Delete Book");
        confirm.setHeaderText("Delete \"" + selected.getTitle() + "\"?");
        confirm.setContentText("This action cannot be undone.");
        Optional<ButtonType> result = confirm.showAndWait();

        if (result.isPresent() && result.get() == ButtonType.OK) {
            String status = service.deleteBook(selected.getBookId());
            switch (status) {
                case "OK" -> {
                    showAlert(Alert.AlertType.INFORMATION, "Success", "Book deleted successfully.");
                    loadBooks(service.getAllBooks());
                }
                case "HAS_ACTIVE" -> showAlert(Alert.AlertType.ERROR, "Error",
                        "Cannot delete — this book is currently issued to a member.");
                case "NOT_FOUND" -> showAlert(Alert.AlertType.ERROR, "Error", "Book not found.");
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
