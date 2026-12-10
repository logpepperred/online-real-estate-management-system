package com.realestate.dao;

import com.realestate.config.DatabaseConfig;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Repository;

import java.sql.*;
import java.util.*;

/**
 * JDBC DAO handling CRUD operations for property_inquiries using PreparedStatement.
 */
@Repository
public class PropertyInquiryDao {

    private static final Logger logger = LoggerFactory.getLogger(PropertyInquiryDao.class);

    private final DatabaseConfig databaseConfig;

    public PropertyInquiryDao(DatabaseConfig databaseConfig) {
        this.databaseConfig = databaseConfig;
    }

    public long save(Long propertyId, Long userId, String senderName, String senderEmail,
                     String senderPhone, String subject, String message, String inquiryType) throws SQLException {
        String sql = "INSERT INTO property_inquiries " +
                     "(property_id, user_id, sender_name, sender_email, sender_phone, subject, message, inquiry_type, status, created_at, updated_at) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?, ?, 'NEW', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP)";

        try (Connection conn = databaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            if (propertyId != null) {
                pstmt.setLong(1, propertyId);
            } else {
                pstmt.setNull(1, Types.BIGINT);
            }
            if (userId != null) {
                pstmt.setLong(2, userId);
            } else {
                pstmt.setNull(2, Types.BIGINT);
            }
            pstmt.setString(3, senderName);
            pstmt.setString(4, senderEmail);
            pstmt.setString(5, senderPhone);
            pstmt.setString(6, subject);
            pstmt.setString(7, message);
            pstmt.setString(8, inquiryType != null ? inquiryType : (propertyId != null ? "PROPERTY" : "GENERAL"));

            pstmt.executeUpdate();
            try (ResultSet keys = pstmt.getGeneratedKeys()) {
                if (keys.next()) {
                    return keys.getLong(1);
                }
            }
        }
        return -1L;
    }

    public List<Map<String, Object>> findAllWithDetails() {
        String sql = "SELECT i.id, i.property_id, p.title AS property_title, p.manager_id, " +
                     "i.sender_name, i.sender_email, i.sender_phone, i.subject, i.message, " +
                     "i.inquiry_type, i.status, i.created_at " +
                     "FROM property_inquiries i " +
                     "LEFT JOIN properties p ON i.property_id = p.id " +
                     "ORDER BY i.created_at DESC";

        List<Map<String, Object>> list = new ArrayList<>();
        try (Connection conn = databaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        } catch (SQLException e) {
            logger.error("JDBC Error loading inquiries: {}", e.getMessage(), e);
        }
        return list;
    }

    public List<Map<String, Object>> findByManagerId(long managerId) {
        String sql = "SELECT i.id, i.property_id, p.title AS property_title, p.manager_id, " +
                     "i.sender_name, i.sender_email, i.sender_phone, i.subject, i.message, " +
                     "i.inquiry_type, i.status, i.created_at " +
                     "FROM property_inquiries i " +
                     "INNER JOIN properties p ON i.property_id = p.id " +
                     "WHERE p.manager_id = ? " +
                     "ORDER BY i.created_at DESC";

        List<Map<String, Object>> list = new ArrayList<>();
        try (Connection conn = databaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setLong(1, managerId);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            logger.error("JDBC Error loading manager inquiries: {}", e.getMessage(), e);
        }
        return list;
    }

    public boolean updateStatus(long id, String status) {
        String sql = "UPDATE property_inquiries SET status = ?, updated_at = CURRENT_TIMESTAMP WHERE id = ?";
        try (Connection conn = databaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, status);
            pstmt.setLong(2, id);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            logger.error("JDBC Error updating inquiry status {}: {}", id, e.getMessage(), e);
            return false;
        }
    }

    public long countByStatus(String status) {
        String sql = "SELECT COUNT(*) FROM property_inquiries WHERE status = ?";
        try (Connection conn = databaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, status);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getLong(1);
                }
            }
        } catch (SQLException e) {
            logger.error("JDBC Error counting inquiries: {}", e.getMessage(), e);
        }
        return 0L;
    }

    private Map<String, Object> mapRow(ResultSet rs) throws SQLException {
        Map<String, Object> row = new LinkedHashMap<>();
        row.put("id", rs.getLong("id"));
        row.put("propertyId", rs.getObject("property_id"));
        row.put("propertyTitle", rs.getString("property_title"));
        row.put("managerId", rs.getObject("manager_id"));
        row.put("senderName", rs.getString("sender_name"));
        row.put("senderEmail", rs.getString("sender_email"));
        row.put("senderPhone", rs.getString("sender_phone"));
        row.put("subject", rs.getString("subject"));
        row.put("message", rs.getString("message"));
        row.put("inquiryType", rs.getString("inquiry_type"));
        row.put("status", rs.getString("status"));
        row.put("createdAt", rs.getTimestamp("created_at"));
        return row;
    }
}
