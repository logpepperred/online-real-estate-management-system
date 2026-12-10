package com.realestate.dao;

import com.realestate.config.DatabaseConfig;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Repository;

import java.sql.*;
import java.time.LocalDate;
import java.util.*;

/**
 * JDBC DAO handling CRUD operations for property viewing appointments using PreparedStatement.
 */
@Repository
public class AppointmentDao {

    private static final Logger logger = LoggerFactory.getLogger(AppointmentDao.class);

    private final DatabaseConfig databaseConfig;

    public AppointmentDao(DatabaseConfig databaseConfig) {
        this.databaseConfig = databaseConfig;
    }

    public long save(long propertyId, Long visitorId, long agentId, String visitorName,
                     String visitorEmail, String visitorPhone, LocalDate appointmentDate,
                     String timeSlot, String notes) throws SQLException {
        String sql = "INSERT INTO appointments " +
                     "(property_id, visitor_id, agent_id, visitor_name, visitor_email, visitor_phone, " +
                     "appointment_date, time_slot, notes, status, created_at, updated_at) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, 'PENDING', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP)";

        try (Connection conn = databaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            pstmt.setLong(1, propertyId);
            if (visitorId != null) {
                pstmt.setLong(2, visitorId);
            } else {
                pstmt.setNull(2, Types.BIGINT);
            }
            pstmt.setLong(3, agentId);
            pstmt.setString(4, visitorName);
            pstmt.setString(5, visitorEmail);
            pstmt.setString(6, visitorPhone);
            pstmt.setDate(7, java.sql.Date.valueOf(appointmentDate));
            pstmt.setString(8, timeSlot);
            pstmt.setString(9, notes);

            pstmt.executeUpdate();
            try (ResultSet keys = pstmt.getGeneratedKeys()) {
                if (keys.next()) {
                    return keys.getLong(1);
                }
            }
        }
        return -1L;
    }

    public List<Map<String, Object>> findByAgentId(long agentId) {
        String sql = "SELECT a.id, a.property_id, p.title AS property_title, p.city AS property_city, " +
                     "a.agent_id, u.name AS agent_name, a.visitor_name, a.visitor_email, a.visitor_phone, " +
                     "a.appointment_date, a.time_slot, a.notes, a.status, a.created_at " +
                     "FROM appointments a " +
                     "INNER JOIN properties p ON a.property_id = p.id " +
                     "INNER JOIN users u ON a.agent_id = u.id " +
                     "WHERE a.agent_id = ? " +
                     "ORDER BY a.appointment_date ASC, a.created_at DESC";

        List<Map<String, Object>> list = new ArrayList<>();
        try (Connection conn = databaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setLong(1, agentId);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            logger.error("JDBC Error loading agent appointments: {}", e.getMessage(), e);
        }
        return list;
    }

    public List<Map<String, Object>> findAllWithDetails() {
        String sql = "SELECT a.id, a.property_id, p.title AS property_title, p.city AS property_city, " +
                     "a.agent_id, u.name AS agent_name, a.visitor_name, a.visitor_email, a.visitor_phone, " +
                     "a.appointment_date, a.time_slot, a.notes, a.status, a.created_at " +
                     "FROM appointments a " +
                     "INNER JOIN properties p ON a.property_id = p.id " +
                     "INNER JOIN users u ON a.agent_id = u.id " +
                     "ORDER BY a.appointment_date ASC, a.created_at DESC";

        List<Map<String, Object>> list = new ArrayList<>();
        try (Connection conn = databaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        } catch (SQLException e) {
            logger.error("JDBC Error loading all appointments: {}", e.getMessage(), e);
        }
        return list;
    }

    public boolean updateStatus(long id, String status) {
        String sql = "UPDATE appointments SET status = ?, updated_at = CURRENT_TIMESTAMP WHERE id = ?";
        try (Connection conn = databaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, status);
            pstmt.setLong(2, id);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            logger.error("JDBC Error updating appointment status {}: {}", id, e.getMessage(), e);
            return false;
        }
    }

    private Map<String, Object> mapRow(ResultSet rs) throws SQLException {
        Map<String, Object> row = new LinkedHashMap<>();
        row.put("id", rs.getLong("id"));
        row.put("propertyId", rs.getLong("property_id"));
        row.put("propertyTitle", rs.getString("property_title"));
        row.put("propertyCity", rs.getString("property_city"));
        row.put("agentId", rs.getLong("agent_id"));
        row.put("agentName", rs.getString("agent_name"));
        row.put("visitorName", rs.getString("visitor_name"));
        row.put("visitorEmail", rs.getString("visitor_email"));
        row.put("visitorPhone", rs.getString("visitor_phone"));
        row.put("appointmentDate", rs.getDate("appointment_date"));
        row.put("timeSlot", rs.getString("time_slot"));
        row.put("notes", rs.getString("notes"));
        row.put("status", rs.getString("status"));
        row.put("createdAt", rs.getTimestamp("created_at"));
        return row;
    }
}
