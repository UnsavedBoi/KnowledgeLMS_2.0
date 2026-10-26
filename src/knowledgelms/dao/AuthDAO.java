package knowledgelms.dao;

import knowledgelms.model.LoggedInUser;
import knowledgelms.util.DBConnection;

import java.sql.*;

/**
 * DAO for authentication.
 * Passwords are never stored in plain text: the database keeps SHA-256 hashes
 * (column PasswordHash) and we compare using SHA2(?, 256) inside the query,
 * so the plain password is never compared or printed in Java.
 */
public class AuthDAO {

    /**
     * Try to log in as a Member first, then as a Librarian.
     * @return the logged-in user, or null if email/password do not match.
     */
    public LoggedInUser authenticate(String email, String password) throws SQLException {
        LoggedInUser user = findMember(email, password);
        return (user != null) ? user : findLibrarian(email, password);
    }

    // ── Account self-service ────────────────────────────────────────────────
    // SQL text is chosen from fixed strings (never built from user input).

    /** True if this user's current password is {@code password}. */
    public boolean verifyPassword(LoggedInUser user, String password) throws SQLException {
        String sql = user.isLibrarian()
            ? "SELECT COUNT(*) FROM Librarians WHERE LibrarianID = ? AND PasswordHash = SHA2(?, 256)"
            : "SELECT COUNT(*) FROM Members    WHERE MemberID    = ? AND PasswordHash = SHA2(?, 256)";
        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql)) {
            ps.setInt   (1, user.getUserId());
            ps.setString(2, password);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        }
    }

    /** True if the email is used by ANY member or librarian (login emails must be unique across both). */
    public boolean isEmailTaken(String email) throws SQLException {
        String sql = "SELECT (SELECT COUNT(*) FROM Members    WHERE Email = ?) "
                   + "     + (SELECT COUNT(*) FROM Librarians WHERE Email = ?)";
        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql)) {
            ps.setString(1, email);
            ps.setString(2, email);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        }
    }

    public boolean updateEmail(LoggedInUser user, String newEmail) throws SQLException {
        String sql = user.isLibrarian()
            ? "UPDATE Librarians SET Email = ? WHERE LibrarianID = ?"
            : "UPDATE Members    SET Email = ? WHERE MemberID    = ?";
        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql)) {
            ps.setString(1, newEmail);
            ps.setInt   (2, user.getUserId());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean updatePassword(LoggedInUser user, String newPassword) throws SQLException {
        String sql = user.isLibrarian()
            ? "UPDATE Librarians SET PasswordHash = SHA2(?, 256) WHERE LibrarianID = ?"
            : "UPDATE Members    SET PasswordHash = SHA2(?, 256) WHERE MemberID    = ?";
        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql)) {
            ps.setString(1, newPassword);
            ps.setInt   (2, user.getUserId());
            return ps.executeUpdate() > 0;
        }
    }

    private LoggedInUser findMember(String email, String password) throws SQLException {
        String sql = "SELECT MemberID, FullName, Email, MembershipType "
                   + "FROM Members WHERE Email = ? AND PasswordHash = SHA2(?, 256)";
        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql)) {
            ps.setString(1, email);
            ps.setString(2, password);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) return null;
                return new LoggedInUser(
                    rs.getInt   ("MemberID"),
                    rs.getString("FullName"),
                    rs.getString("Email"),
                    LoggedInUser.TYPE_MEMBER,
                    rs.getString("MembershipType"));
            }
        }
    }

    private LoggedInUser findLibrarian(String email, String password) throws SQLException {
        String sql = "SELECT LibrarianID, FullName, Email, Role "
                   + "FROM Librarians WHERE Email = ? AND PasswordHash = SHA2(?, 256)";
        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql)) {
            ps.setString(1, email);
            ps.setString(2, password);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) return null;
                return new LoggedInUser(
                    rs.getInt   ("LibrarianID"),
                    rs.getString("FullName"),
                    rs.getString("Email"),
                    LoggedInUser.TYPE_LIBRARIAN,
                    rs.getString("Role"));
            }
        }
    }
}
