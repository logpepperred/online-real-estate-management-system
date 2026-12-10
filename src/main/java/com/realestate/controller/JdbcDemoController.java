package com.realestate.controller;

import com.realestate.concurrency.SystemMetricsTracker;
import com.realestate.config.DatabaseConfig;
import com.realestate.dao.PropertyDao;
import com.realestate.util.ApiResponse;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Controller exposing JDBC PreparedStatement operations, database health verification,
 * and concurrency metrics.
 */
@RestController
@RequestMapping("/api/jdbc")
public class JdbcDemoController {

    private final PropertyDao propertyDao;
    private final DatabaseConfig databaseConfig;
    private final SystemMetricsTracker metricsTracker;

    public JdbcDemoController(PropertyDao propertyDao,
                              DatabaseConfig databaseConfig,
                              SystemMetricsTracker metricsTracker) {
        this.propertyDao = propertyDao;
        this.databaseConfig = databaseConfig;
        this.metricsTracker = metricsTracker;
    }

    /**
     * Verifies live JDBC database connectivity without exposing credentials.
     */
    @GetMapping("/health")
    public ApiResponse<Map<String, Object>> checkDatabaseHealth() {
        Map<String, Object> dbInfo = databaseConfig.verifyConnection();
        return ApiResponse.success("JDBC connectivity verified", dbInfo);
    }

    /**
     * Executes parameterized JDBC PreparedStatement price-range query.
     */
    @GetMapping("/filter")
    public ApiResponse<List<Map<String, Object>>> filterByPriceJdbc(
            @RequestParam(value = "min", defaultValue = "0") double min,
            @RequestParam(value = "max", defaultValue = "100000") double max) {

        metricsTracker.incrementSearchQueries();
        List<Map<String, Object>> results = propertyDao.findPropertiesByPriceRange(min, max);
        return ApiResponse.success("Properties fetched via direct JDBC PreparedStatement", results);
    }

    /**
     * Computes live JDBC aggregate financial summary and thread-safe concurrency counters.
     */
    @GetMapping("/metrics")
    public ApiResponse<Map<String, Object>> getLiveSystemMetrics() {
        metricsTracker.incrementPageRequests();

        Map<String, Object> combinedMetrics = new HashMap<>();
        combinedMetrics.put("jdbcFinancialSummary", propertyDao.getFinancialSummaryJdbc());

        Map<String, Object> threadMetrics = new HashMap<>();
        threadMetrics.put("totalPageRequests", metricsTracker.getTotalPageRequests());
        threadMetrics.put("totalSearchQueries", metricsTracker.getTotalSearchQueries());
        threadMetrics.put("activeUserSessions", metricsTracker.getActiveUserSessions());
        threadMetrics.put("trackerStatus", "Thread-Safe AtomicLong & Synchronized Lock Active");

        combinedMetrics.put("concurrencyMetrics", threadMetrics);

        return ApiResponse.success("Live JDBC & Concurrency Metrics computed successfully", combinedMetrics);
    }
}
