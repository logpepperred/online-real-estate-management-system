package com.realestate.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Reusable Database Configuration and JDBC Connection Factory.
 * Obtains connections from the Spring-managed DataSource pool and supports
 * explicit DriverManager connectivity using externalized configuration properties.
 */
@Component
public class DatabaseConfig {

    private static final Logger logger = LoggerFactory.getLogger(DatabaseConfig.class);

    private final DataSource dataSource;

    @Value("${spring.datasource.url}")
    private String dbUrl;

    @Value("${spring.datasource.driverClassName:org.h2.Driver}")
    private String driverClassName;

    @Value("${spring.datasource.username:sa}")
    private String dbUser;

    @Value("${spring.datasource.password:}")
    private String dbPassword;

    public DatabaseConfig(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    /**
     * Obtains a standard JDBC Connection from the configured DataSource pool.
     */
    public Connection getConnection() throws SQLException {
        if (dataSource != null) {
            return dataSource.getConnection();
        }
        return getDirectDriverConnection();
    }

    /**
     * Obtains a direct JDBC Connection via DriverManager using configured driver and credentials.
     */
    public Connection getDirectDriverConnection() throws SQLException {
        try {
            Class.forName(driverClassName);
        } catch (ClassNotFoundException e) {
            logger.error("JDBC Driver class not found: {}", driverClassName, e);
            throw new SQLException("JDBC Driver not found: " + driverClassName, e);
        }
        return DriverManager.getConnection(dbUrl, dbUser, dbPassword);
    }

    /**
     * Verifies database connectivity and returns safe metadata (never exposing credentials).
     */
    public Map<String, Object> verifyConnection() {
        Map<String, Object> info = new LinkedHashMap<>();
        try (Connection conn = getConnection()) {
            DatabaseMetaData meta = conn.getMetaData();
            info.put("connected", !conn.isClosed());
            info.put("databaseProduct", meta.getDatabaseProductName());
            info.put("databaseVersion", meta.getDatabaseProductVersion());
            info.put("driverName", meta.getDriverName());
            info.put("driverVersion", meta.getDriverVersion());
        } catch (SQLException e) {
            logger.error("Database connectivity check failed: {}", e.getMessage());
            info.put("connected", false);
            info.put("error", e.getMessage());
        }
        return info;
    }
}
