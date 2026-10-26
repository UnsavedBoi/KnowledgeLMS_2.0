package knowledgelms.dao;

import knowledgelms.model.Book;
import knowledgelms.util.DBConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO for BOOKS table — all JDBC / SQL operations.
 */
public class BookDAO {

    // ── Add a new book ───────────────────────────────────────────────────────
    public boolean addBook(Book b, int categoryId) throws SQLException {
        String sql = "INSERT INTO Books (Title, Author, Publisher, ISBN, CategoryID, TotalCopies, AvailableCopies) "
                   + "VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql)) {
            ps.setString(1, b.getTitle());
            ps.setString(2, b.getAuthor());
            ps.setString(3, b.getPublisher());
            ps.setString(4, b.getIsbn());
            if (categoryId > 0) ps.setInt(5, categoryId);
            else                ps.setNull(5, Types.INTEGER);
            ps.setInt(6, b.getTotalCopies());
            ps.setInt(7, b.getTotalCopies());
            return ps.executeUpdate() > 0;
        }
    }

    // ── Get all books (with category name) ───────────────────────────────────
    public List<Book> getAllBooks() throws SQLException {
        String sql = "SELECT b.BookID, b.Title, b.Author, b.Publisher, b.ISBN, "
                   + "COALESCE(c.CategoryName,'—') AS CategoryName, "
                   + "b.TotalCopies, b.AvailableCopies "
                   + "FROM Books b LEFT JOIN Categories c ON b.CategoryID = c.CategoryID "
                   + "ORDER BY c.CategoryName ASC, b.Title ASC";
        List<Book> list = new ArrayList<>();
        try (Statement st = DBConnection.getConnection().createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) list.add(mapRow(rs));
        }
        return list;
    }

    // ── Search books by title or author ──────────────────────────────────────
    public List<Book> searchBooks(String keyword) throws SQLException {
        String sql = "SELECT b.BookID, b.Title, b.Author, b.Publisher, b.ISBN, "
                   + "COALESCE(c.CategoryName,'—') AS CategoryName, "
                   + "b.TotalCopies, b.AvailableCopies "
                   + "FROM Books b LEFT JOIN Categories c ON b.CategoryID = c.CategoryID "
                   + "WHERE b.Title LIKE ? OR b.Author LIKE ? OR b.ISBN LIKE ? "
                   + "ORDER BY c.CategoryName ASC, b.Title ASC";
        List<Book> list = new ArrayList<>();
        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql)) {
            String kw = "%" + keyword + "%";
            ps.setString(1, kw); ps.setString(2, kw); ps.setString(3, kw);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(mapRow(rs));
            }
        }
        return list;
    }

    // ── Get single book by ID ─────────────────────────────────────────────────
    public Book getBookById(int bookId) throws SQLException {
        String sql = "SELECT b.BookID, b.Title, b.Author, b.Publisher, b.ISBN, "
                   + "COALESCE(c.CategoryName,'—') AS CategoryName, "
                   + "b.TotalCopies, b.AvailableCopies "
                   + "FROM Books b LEFT JOIN Categories c ON b.CategoryID = c.CategoryID "
                   + "WHERE b.BookID = ?";
        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql)) {
            ps.setInt(1, bookId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapRow(rs) : null;
            }
        }
    }

    // ── Delete a book by ID (only if no active unreturned transactions) ───────
    public String deleteBook(int bookId) throws SQLException {
        // Check for active (unreturned) transactions first
        String checkSQL = "SELECT COUNT(*) FROM Transactions WHERE BookID = ? AND ReturnDate IS NULL";
        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(checkSQL)) {
            ps.setInt(1, bookId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next() && rs.getInt(1) > 0) return "HAS_ACTIVE";
            }
        }
        // Safe to delete
        String deleteSQL = "DELETE FROM Books WHERE BookID = ?";
        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(deleteSQL)) {
            ps.setInt(1, bookId);
            int rows = ps.executeUpdate();
            return rows > 0 ? "OK" : "NOT_FOUND";
        }
    }
    public boolean decrementAvailable(int bookId) throws SQLException {
        String sql = "UPDATE Books SET AvailableCopies = AvailableCopies - 1 "
                   + "WHERE BookID = ? AND AvailableCopies > 0";
        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql)) {
            ps.setInt(1, bookId);
            return ps.executeUpdate() > 0;
        }
    }

    // ── Increment available copies when returned ─────────────────────────────
    public boolean incrementAvailable(int bookId) throws SQLException {
        String sql = "UPDATE Books SET AvailableCopies = AvailableCopies + 1 "
                   + "WHERE BookID = ? AND AvailableCopies < TotalCopies";
        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql)) {
            ps.setInt(1, bookId);
            return ps.executeUpdate() > 0;
        }
    }

    // ── Map ResultSet row → Book object ──────────────────────────────────────
    private Book mapRow(ResultSet rs) throws SQLException {
        return new Book(
            rs.getInt   ("BookID"),
            rs.getString("Title"),
            rs.getString("Author"),
            rs.getString("Publisher"),
            rs.getString("ISBN"),
            rs.getString("CategoryName"),
            rs.getInt   ("TotalCopies"),
            rs.getInt   ("AvailableCopies")
        );
    }
}
