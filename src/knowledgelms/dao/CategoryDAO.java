package knowledgelms.dao;

import knowledgelms.util.DBConnection;

import java.sql.*;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * DAO for CATEGORIES table.
 */
public class CategoryDAO {

    /** Returns a map of CategoryID → CategoryName */
    public Map<Integer, String> getAllCategories() throws SQLException {
        String sql = "SELECT CategoryID, CategoryName FROM Categories ORDER BY CategoryName";
        Map<Integer, String> map = new LinkedHashMap<>();
        try (Statement st = DBConnection.getConnection().createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next())
                map.put(rs.getInt("CategoryID"), rs.getString("CategoryName"));
        }
        return map;
    }

    /** Add a brand new category and return its generated ID */
    public int addCategory(String name, String description) throws SQLException {
        String sql = "INSERT INTO Categories (CategoryName, Description) VALUES (?, ?)";
        try (PreparedStatement ps = DBConnection.getConnection()
                .prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, name);
            ps.setString(2, description);
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                return keys.next() ? keys.getInt(1) : -1;
            }
        }
    }
}
