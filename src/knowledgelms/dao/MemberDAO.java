package knowledgelms.dao;

import knowledgelms.model.Member;
import knowledgelms.util.DBConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO for MEMBERS table.
 */
public class MemberDAO {

    public boolean addMember(Member m, String password) throws SQLException {
        String sql = "INSERT INTO Members (FullName, Email, Phone, Address, MembershipDate, MembershipType, PasswordHash) "
                   + "VALUES (?, ?, ?, ?, CURRENT_DATE, ?, SHA2(?, 256))";
        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql)) {
            ps.setString(1, m.getFullName());
            ps.setString(2, m.getEmail());
            ps.setString(3, m.getPhone());
            ps.setString(4, m.getAddress());
            ps.setString(5, m.getMembershipType());
            ps.setString(6, password);
            return ps.executeUpdate() > 0;
        }
    }

    public List<Member> getAllMembers() throws SQLException {
        String sql = "SELECT * FROM Members ORDER BY FullName";
        List<Member> list = new ArrayList<>();
        try (Statement st = DBConnection.getConnection().createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) list.add(mapRow(rs));
        }
        return list;
    }

    public Member getMemberById(int memberId) throws SQLException {
        String sql = "SELECT * FROM Members WHERE MemberID = ?";
        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql)) {
            ps.setInt(1, memberId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapRow(rs) : null;
            }
        }
    }

    public List<Member> searchMembers(String keyword) throws SQLException {
        String sql = "SELECT * FROM Members WHERE FullName LIKE ? OR Email LIKE ? OR Phone LIKE ?";
        List<Member> list = new ArrayList<>();
        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql)) {
            String kw = "%" + keyword + "%";
            ps.setString(1, kw); ps.setString(2, kw); ps.setString(3, kw);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(mapRow(rs));
            }
        }
        return list;
    }

    public boolean updateMember(Member m) throws SQLException {
        String sql = "UPDATE Members SET FullName=?, Email=?, Phone=?, Address=?, MembershipType=? "
                   + "WHERE MemberID=?";
        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql)) {
            ps.setString(1, m.getFullName());
            ps.setString(2, m.getEmail());
            ps.setString(3, m.getPhone());
            ps.setString(4, m.getAddress());
            ps.setString(5, m.getMembershipType());
            ps.setInt   (6, m.getMemberId());
            return ps.executeUpdate() > 0;
        }
    }

    /** Count of books currently with this member (unreturned) */
    public int activeIssueCount(int memberId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM Transactions WHERE MemberID=? AND ReturnDate IS NULL";
        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql)) {
            ps.setInt(1, memberId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        }
    }

    private Member mapRow(ResultSet rs) throws SQLException {
        return new Member(
            rs.getInt   ("MemberID"),
            rs.getString("FullName"),
            rs.getString("Email"),
            rs.getString("Phone"),
            rs.getString("Address"),
            rs.getString("MembershipDate"),
            rs.getString("MembershipType")
        );
    }
}
