package knowledgelms.dao;

import knowledgelms.model.Transaction;
import knowledgelms.util.DBConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO for TRANSACTIONS table — issue, return, fine calculation.
 */
public class TransactionDAO {

    private static final double FINE_PER_DAY = 2.0;   // Rs.2 per day overdue

    // ── Issue a book ─────────────────────────────────────────────────────────
    public boolean issueBook(int memberId, int bookId, int librarianId, int dueDays)
            throws SQLException {
        String sql = "INSERT INTO Transactions "
                   + "(MemberID, BookID, LibrarianID, IssueDate, DueDate, Status) "
                   + "VALUES (?, ?, ?, CURRENT_DATE, DATE_ADD(CURRENT_DATE, INTERVAL ? DAY), 'Issued')";
        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql)) {
            ps.setInt(1, memberId);
            ps.setInt(2, bookId);
            ps.setInt(3, librarianId);
            ps.setInt(4, dueDays);
            return ps.executeUpdate() > 0;
        }
    }

    // ── Return a book & calculate fine ───────────────────────────────────────
    public double returnBook(int transactionId) throws SQLException {
        // 1. Get due date
        String getSQL = "SELECT DueDate FROM Transactions WHERE TransactionID = ? AND ReturnDate IS NULL";
        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(getSQL)) {
            ps.setInt(1, transactionId);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) return -1;   // not found or already returned
                Date dueDate = rs.getDate("DueDate");
                Date today   = new Date(System.currentTimeMillis());

                long diff = today.getTime() - dueDate.getTime();
                long daysOverdue = diff / (1000 * 60 * 60 * 24);
                double fine = daysOverdue > 0 ? Math.min(daysOverdue * FINE_PER_DAY, 500.0) : 0.0;  // capped at Rs.500
                String status = daysOverdue > 0 ? "Overdue" : "Returned";

                // 2. Update transaction
                String updSQL = "UPDATE Transactions SET ReturnDate=CURRENT_DATE, "
                              + "FineAmount=?, Status=? WHERE TransactionID=?";
                try (PreparedStatement ps2 = DBConnection.getConnection().prepareStatement(updSQL)) {
                    ps2.setDouble(1, fine);
                    ps2.setString(2, status);
                    ps2.setInt   (3, transactionId);
                    ps2.executeUpdate();
                }
                return fine;
            }
        }
    }

    // ── All active (unreturned) transactions ──────────────────────────────────
    public List<Transaction> getActiveTransactions() throws SQLException {
        String sql = "SELECT t.TransactionID, t.MemberID, t.BookID, t.LibrarianID, "
                   + "m.FullName AS MemberName, b.Title AS BookTitle, l.FullName AS LibrarianName, "
                   + "t.IssueDate, t.DueDate, t.ReturnDate, t.FineAmount, t.Status, t.Remarks "
                   + "FROM Transactions t "
                   + "JOIN Members m    ON t.MemberID    = m.MemberID "
                   + "JOIN Books b      ON t.BookID      = b.BookID "
                   + "JOIN Librarians l ON t.LibrarianID = l.LibrarianID "
                   + "WHERE t.ReturnDate IS NULL ORDER BY t.DueDate";
        return query(sql);
    }

    // ── Overdue transactions ──────────────────────────────────────────────────
    public List<Transaction> getOverdueTransactions() throws SQLException {
        String sql = "SELECT t.TransactionID, t.MemberID, t.BookID, t.LibrarianID, "
                   + "m.FullName AS MemberName, b.Title AS BookTitle, l.FullName AS LibrarianName, "
                   + "t.IssueDate, t.DueDate, t.ReturnDate, t.FineAmount, "
                   + "CASE WHEN t.Status='Issued' AND t.ReturnDate IS NULL AND t.DueDate < CURRENT_DATE "
                   + "THEN 'Overdue' ELSE t.Status END AS Status, t.Remarks "
                   + "FROM Transactions t "
                   + "JOIN Members m    ON t.MemberID    = m.MemberID "
                   + "JOIN Books b      ON t.BookID      = b.BookID "
                   + "JOIN Librarians l ON t.LibrarianID = l.LibrarianID "
                   + "WHERE t.Status = 'Overdue' "
                   + "   OR (t.Status = 'Issued' AND t.ReturnDate IS NULL AND t.DueDate < CURRENT_DATE) "
                   + "ORDER BY t.DueDate";
        return query(sql);
    }

    // ── History for a specific member ─────────────────────────────────────────
    public List<Transaction> getMemberHistory(int memberId) throws SQLException {
        String sql = "SELECT t.TransactionID, t.MemberID, t.BookID, t.LibrarianID, "
                   + "m.FullName AS MemberName, b.Title AS BookTitle, l.FullName AS LibrarianName, "
                   + "t.IssueDate, t.DueDate, t.ReturnDate, t.FineAmount, t.Status, t.Remarks "
                   + "FROM Transactions t "
                   + "JOIN Members m    ON t.MemberID    = m.MemberID "
                   + "JOIN Books b      ON t.BookID      = b.BookID "
                   + "JOIN Librarians l ON t.LibrarianID = l.LibrarianID "
                   + "WHERE t.MemberID = ? ORDER BY t.IssueDate DESC";
        List<Transaction> list = new ArrayList<>();
        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql)) {
            ps.setInt(1, memberId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(mapRow(rs));
            }
        }
        return list;
    }

    // ── Full history ──────────────────────────────────────────────────────────
    public List<Transaction> getAllTransactions() throws SQLException {
        String sql = "SELECT t.TransactionID, t.MemberID, t.BookID, t.LibrarianID, "
                   + "m.FullName AS MemberName, b.Title AS BookTitle, l.FullName AS LibrarianName, "
                   + "t.IssueDate, t.DueDate, t.ReturnDate, t.FineAmount, t.Status, t.Remarks "
                   + "FROM Transactions t "
                   + "JOIN Members m    ON t.MemberID    = m.MemberID "
                   + "JOIN Books b      ON t.BookID      = b.BookID "
                   + "JOIN Librarians l ON t.LibrarianID = l.LibrarianID "
                   + "ORDER BY t.IssueDate DESC";
        return query(sql);
    }

    // ── Shared query runner ───────────────────────────────────────────────────
    private List<Transaction> query(String sql) throws SQLException {
        List<Transaction> list = new ArrayList<>();
        try (Statement st = DBConnection.getConnection().createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) list.add(mapRow(rs));
        }
        return list;
    }

    private Transaction mapRow(ResultSet rs) throws SQLException {
        Transaction t = new Transaction();
        t.setTransactionId (rs.getInt   ("TransactionID"));
        t.setMemberId      (rs.getInt   ("MemberID"));
        t.setBookId        (rs.getInt   ("BookID"));
        t.setLibrarianId   (rs.getInt   ("LibrarianID"));
        t.setMemberName    (rs.getString("MemberName"));
        t.setBookTitle     (rs.getString("BookTitle"));
        t.setLibrarianName (rs.getString("LibrarianName"));
        t.setIssueDate     (String.valueOf(rs.getDate("IssueDate")));
        t.setDueDate       (String.valueOf(rs.getDate("DueDate")));
        Date ret = rs.getDate("ReturnDate");
        t.setReturnDate    (ret != null ? ret.toString() : "—");
        t.setFineAmount    (rs.getDouble("FineAmount"));
        t.setStatus        (rs.getString("Status"));
        t.setRemarks       (rs.getString("Remarks"));
        return t;
    }
}
