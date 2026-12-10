package com.realestate.dao;

import com.realestate.config.DatabaseConfig;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Repository;

import java.sql.*;
import java.util.*;

/**
 * Pure JDBC Data Access Object for Properties using PreparedStatement and explicit resource handling.
 */
@Repository
public class PropertyDao {

    private static final Logger logger = LoggerFactory.getLogger(PropertyDao.class);

    private final DatabaseConfig databaseConfig;

    public PropertyDao(DatabaseConfig databaseConfig) {
        this.databaseConfig = databaseConfig;
    }

    /**
     * Fetches approved properties filtered by optional price range via PreparedStatement.
     */
    public List<Map<String, Object>> findPropertiesByPriceRange(double minPrice, double maxPrice) {
        String sql = "SELECT p.id, p.title, p.city, p.state, p.price, p.property_type, " +
                     "p.bedrooms, p.bathrooms, p.area_sq_ft, p.status, p.views_count, " +
                     "c.name AS category_name " +
                     "FROM properties p " +
                     "LEFT JOIN property_categories c ON p.category_id = c.id " +
                     "WHERE p.price BETWEEN ? AND ? ORDER BY p.price ASC";

        List<Map<String, Object>> results = new ArrayList<>();

        try (Connection conn = databaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setDouble(1, minPrice);
            pstmt.setDouble(2, maxPrice);

            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    results.add(mapPropertyRow(rs));
                }
            }
        } catch (SQLException e) {
            logger.error("JDBC Error in findPropertiesByPriceRange: {}", e.getMessage(), e);
        }

        return results;
    }

    /**
     * Finds a single property record by ID using PreparedStatement.
     */
    public Optional<Map<String, Object>> findById(long id) {
        String sql = "SELECT p.id, p.title, p.city, p.state, p.price, p.property_type, " +
                     "p.bedrooms, p.bathrooms, p.area_sq_ft, p.status, p.views_count, " +
                     "c.name AS category_name " +
                     "FROM properties p " +
                     "LEFT JOIN property_categories c ON p.category_id = c.id " +
                     "WHERE p.id = ?";

        try (Connection conn = databaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setLong(1, id);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapPropertyRow(rs));
                }
            }
        } catch (SQLException e) {
            logger.error("JDBC Error in findById({}): {}", id, e.getMessage(), e);
        }
        return Optional.empty();
    }

    /**
     * Inserts a new property record via JDBC PreparedStatement and returns the generated primary key.
     */
    public long insertProperty(String title, String description, String address, String city, String state,
                               String zipCode, double price, Double securityDeposit, int bedrooms, int bathrooms,
                               Double areaSqFt, String propertyType, Long categoryId, String imageUrl,
                               String status, long managerId) throws SQLException {
        String sql = "INSERT INTO properties (title, description, address, city, state, zip_code, price, " +
                     "security_deposit, bedrooms, bathrooms, area_sq_ft, property_type, category_id, image_url, " +
                     "status, manager_id, views_count, is_featured, created_at, updated_at) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, 0, TRUE, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP)";

        try (Connection conn = databaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            pstmt.setString(1, title);
            pstmt.setString(2, description);
            pstmt.setString(3, address);
            pstmt.setString(4, city);
            pstmt.setString(5, state);
            pstmt.setString(6, zipCode);
            pstmt.setDouble(7, price);
            if (securityDeposit != null) {
                pstmt.setDouble(8, securityDeposit);
            } else {
                pstmt.setNull(8, Types.DOUBLE);
            }
            pstmt.setInt(9, bedrooms);
            pstmt.setInt(10, bathrooms);
            if (areaSqFt != null) {
                pstmt.setDouble(11, areaSqFt);
            } else {
                pstmt.setNull(11, Types.DOUBLE);
            }
            pstmt.setString(12, propertyType);
            if (categoryId != null) {
                pstmt.setLong(13, categoryId);
            } else {
                pstmt.setNull(13, Types.BIGINT);
            }
            pstmt.setString(14, imageUrl);
            pstmt.setString(15, status);
            pstmt.setLong(16, managerId);

            pstmt.executeUpdate();
            try (ResultSet keys = pstmt.getGeneratedKeys()) {
                if (keys.next()) {
                    return keys.getLong(1);
                }
            }
        }
        return -1L;
    }

    /**
     * Updates a property's price and status using JDBC PreparedStatement.
     */
    public boolean updatePropertyPriceAndStatus(long id, double price, String status) {
        String sql = "UPDATE properties SET price = ?, status = ?, updated_at = CURRENT_TIMESTAMP WHERE id = ?";
        try (Connection conn = databaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setDouble(1, price);
            pstmt.setString(2, status);
            pstmt.setLong(3, id);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            logger.error("JDBC Error updating property {}: {}", id, e.getMessage(), e);
            return false;
        }
    }

    /**
     * Deletes a property record by ID using JDBC PreparedStatement.
     */
    public boolean deletePropertyById(long id) {
        String sql = "DELETE FROM properties WHERE id = ?";
        try (Connection conn = databaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setLong(1, id);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            logger.error("JDBC Error deleting property {}: {}", id, e.getMessage(), e);
            return false;
        }
    }

    /**
     * Computes real-time financial summary across approved properties using JDBC.
     */
    public Map<String, Object> getFinancialSummaryJdbc() {
        String sql = "SELECT COUNT(*) AS total_count, " +
                     "COALESCE(SUM(price), 0) AS total_revenue, " +
                     "COALESCE(AVG(price), 0) AS avg_rent, " +
                     "COALESCE(MAX(price), 0) AS max_rent, " +
                     "COALESCE(MIN(price), 0) AS min_rent " +
                     "FROM properties WHERE status = ?";

        Map<String, Object> summary = new HashMap<>();

        try (Connection conn = databaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, "APPROVED");
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    summary.put("totalCount", rs.getLong("total_count"));
                    summary.put("totalRevenue", rs.getDouble("total_revenue"));
                    summary.put("avgRent", rs.getDouble("avg_rent"));
                    summary.put("maxRent", rs.getDouble("max_rent"));
                    summary.put("minRent", rs.getDouble("min_rent"));
                }
            }
        } catch (SQLException e) {
            logger.error("JDBC Error in getFinancialSummaryJdbc: {}", e.getMessage(), e);
        }

        return summary;
    }

    /**
     * Demonstrates JDBC batch transaction management with explicit commit and rollback.
     */
    public boolean updatePropertyViewsBatch(Map<Long, Integer> viewIncrements) {
        String sql = "UPDATE properties SET views_count = views_count + ? WHERE id = ?";

        Connection conn = null;
        try {
            conn = databaseConfig.getConnection();
            conn.setAutoCommit(false);

            try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
                for (Map.Entry<Long, Integer> entry : viewIncrements.entrySet()) {
                    pstmt.setInt(1, entry.getValue());
                    pstmt.setLong(2, entry.getKey());
                    pstmt.addBatch();
                }
                pstmt.executeBatch();
            }

            conn.commit();
            return true;
        } catch (SQLException e) {
            logger.error("JDBC batch error, rolling back transaction: {}", e.getMessage(), e);
            if (conn != null) {
                try {
                    conn.rollback();
                } catch (SQLException ex) {
                    logger.error("Rollback failed: {}", ex.getMessage(), ex);
                }
            }
            return false;
        } finally {
            if (conn != null) {
                try {
                    conn.setAutoCommit(true);
                    conn.close();
                } catch (SQLException e) {
                    logger.error("Closing connection failed: {}", e.getMessage(), e);
                }
            }
        }
    }

    private Map<String, Object> mapPropertyRow(ResultSet rs) throws SQLException {
        Map<String, Object> row = new LinkedHashMap<>();
        row.put("id", rs.getLong("id"));
        row.put("title", rs.getString("title"));
        row.put("city", rs.getString("city"));
        row.put("state", rs.getString("state"));
        row.put("price", rs.getDouble("price"));
        row.put("propertyType", rs.getString("property_type"));
        row.put("categoryName", rs.getString("category_name"));
        row.put("bedrooms", rs.getInt("bedrooms"));
        row.put("bathrooms", rs.getInt("bathrooms"));
        row.put("areaSqFt", rs.getObject("area_sq_ft"));
        row.put("status", rs.getString("status"));
        row.put("viewsCount", rs.getInt("views_count"));
        return row;
    }
}
