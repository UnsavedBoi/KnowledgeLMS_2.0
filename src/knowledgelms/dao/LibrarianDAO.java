package knowledgelms.dao;

import knowledgelms.model.Librarian;
import knowledgelms.util.DBConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO for LIBRARIANS table.
 */
public class LibrarianDAO {

    public List<Librarian> getAllLibrarians() throws SQLException {
        String sql = "SELECT LibrarianID, FullName, Email, Phone, Role, JoinDate "
                   + "FROM Librarians ORDER BY "
                   + "CASE Role "
                   + "  WHEN 'Head Librarian' THEN 1 "
                   + "  WHEN 'Senior Staff'   THEN 2 "
                   + "  WHEN 'Staff'          THEN 3 "
                   + "  WHEN 'Assistant'      THEN 4 "
                   + "  ELSE 5 END, "
                   + "FullName ASC";
        List<Librarian> list = new ArrayList<>();
        try (Statement st = DBConnection.getConnection().createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                list.add(new Librarian(
                    rs.getInt   ("LibrarianID"),
                    rs.getString("FullName"),
                    rs.getString("Email"),
                    rs.getString("Phone"),
                    rs.getString("Role"),
                    rs.getString("JoinDate")
                ));
            }
        }
        return list;
    }

    public List<Librarian> searchLibrarians(String keyword) throws SQLException {
        String sql = "SELECT LibrarianID, FullName, Email, Phone, Role, JoinDate "
                   + "FROM Librarians "
                   + "WHERE FullName LIKE ? OR Email LIKE ? OR Phone LIKE ? OR Role LIKE ? "
                   + "ORDER BY "
                   + "CASE Role "
                   + "  WHEN 'Head Librarian' THEN 1 "
                   + "  WHEN 'Senior Staff'   THEN 2 "
                   + "  WHEN 'Staff'          THEN 3 "
                   + "  WHEN 'Assistant'      THEN 4 "
                   + "  ELSE 5 END, "
                   + "FullName ASC";
        List<Librarian> list = new ArrayList<>();
        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql)) {
            String kw = "%" + keyword + "%";
            ps.setString(1, kw); ps.setString(2, kw); ps.setString(3, kw); ps.setString(4, kw);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new Librarian(
                        rs.getInt   ("LibrarianID"),
                        rs.getString("FullName"),
                        rs.getString("Email"),
                        rs.getString("Phone"),
                        rs.getString("Role"),
                        rs.getString("JoinDate")
                    ));
                }
            }
        }
        return list;
    }

    public boolean addLibrarian(Librarian l, String password) throws SQLException {
        String sql = "INSERT INTO Librarians (FullName, Email, Phone, Role, JoinDate, PasswordHash) "
                   + "VALUES (?, ?, ?, ?, CURRENT_DATE, SHA2(?, 256))";
        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql)) {
            ps.setString(1, l.getFullName());
            ps.setString(2, l.getEmail());
            ps.setString(3, l.getPhone());
            ps.setString(4, l.getRole());
            ps.setString(5, password);
            return ps.executeUpdate() > 0;
        }
    }

    public String deleteLibrarian(int librarianId) throws SQLException {
        // Block deletion if librarian has any transactions
        String checkSQL = "SELECT COUNT(*) FROM Transactions WHERE LibrarianID = ?";
        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(checkSQL)) {
            ps.setInt(1, librarianId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next() && rs.getInt(1) > 0) return "HAS_TRANSACTIONS";
            }
        }
        String deleteSQL = "DELETE FROM Librarians WHERE LibrarianID = ?";
        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(deleteSQL)) {
            ps.setInt(1, librarianId);
            int rows = ps.executeUpdate();
            return rows > 0 ? "OK" : "NOT_FOUND";
        }
    }

    public Librarian getLibrarianById(int id) throws SQLException {
        String sql = "SELECT LibrarianID, FullName, Email, Phone, Role, JoinDate "
                   + "FROM Librarians WHERE LibrarianID = ?";
        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new Librarian(
                        rs.getInt   ("LibrarianID"),
                        rs.getString("FullName"),
                        rs.getString("Email"),
                        rs.getString("Phone"),
                        rs.getString("Role"),
                        rs.getString("JoinDate")
                    );
                }
            }
        }
        return null;
    }

}
