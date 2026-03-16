package com.academic.credentialverification.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.CacheManager;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.sql.DataSource;
import java.lang.management.ManagementFactory;
import java.lang.management.MemoryMXBean;
import java.lang.management.ThreadMXBean;
import java.sql.Connection;
import java.util.HashMap;
import java.util.Map;

/**
 * Controller for monitoring system performance metrics
 */
@RestController
@RequestMapping("/api/performance")
public class PerformanceController {

    @Autowired
    private DataSource dataSource;

    @Autowired
    private CacheManager cacheManager;

    /**
     * Get comprehensive performance metrics
     */
    @GetMapping("/metrics")
    public ResponseEntity<Map<String, Object>> getPerformanceMetrics() {
        Map<String, Object> metrics = new HashMap<>();
        
        // JVM Memory metrics
        MemoryMXBean memoryBean = ManagementFactory.getMemoryMXBean();
        Map<String, Object> memory = new HashMap<>();
        memory.put("heapUsed", memoryBean.getHeapMemoryUsage().getUsed());
        memory.put("heapMax", memoryBean.getHeapMemoryUsage().getMax());
        memory.put("heapCommitted", memoryBean.getHeapMemoryUsage().getCommitted());
        memory.put("nonHeapUsed", memoryBean.getNonHeapMemoryUsage().getUsed());
        metrics.put("memory", memory);
        
        // Thread metrics
        ThreadMXBean threadBean = ManagementFactory.getThreadMXBean();
        Map<String, Object> threads = new HashMap<>();
        threads.put("threadCount", threadBean.getThreadCount());
        threads.put("peakThreadCount", threadBean.getPeakThreadCount());
        threads.put("daemonThreadCount", threadBean.getDaemonThreadCount());
        metrics.put("threads", threads);
        
        // Database connection pool metrics
        metrics.put("database", getDatabaseMetrics());
        
        // Cache metrics
        metrics.put("cache", getCacheMetrics());
        
        return ResponseEntity.ok(metrics);
    }

    /**
     * Get database connection pool metrics
     */
    private Map<String, Object> getDatabaseMetrics() {
        Map<String, Object> dbMetrics = new HashMap<>();
        
        try {
            // Test connection availability
            try (Connection connection = dataSource.getConnection()) {
                dbMetrics.put("connectionAvailable", true);
                dbMetrics.put("connectionValid", connection.isValid(5));
            }
        } catch (Exception e) {
            dbMetrics.put("connectionAvailable", false);
            dbMetrics.put("error", e.getMessage());
        }
        
        return dbMetrics;
    }

    /**
     * Get cache performance metrics
     */
    private Map<String, Object> getCacheMetrics() {
        Map<String, Object> cacheMetrics = new HashMap<>();
        
        // Get cache names and basic stats
        cacheManager.getCacheNames().forEach(cacheName -> {
            Map<String, Object> cacheStats = new HashMap<>();
            cacheStats.put("name", cacheName);
            
            // Try to get cache statistics if available
            try {
                var cache = cacheManager.getCache(cacheName);
                if (cache != null) {
                    cacheStats.put("present", true);
                } else {
                    cacheStats.put("present", false);
                }
            } catch (Exception e) {
                cacheStats.put("error", e.getMessage());
            }
            
            cacheMetrics.put(cacheName, cacheStats);
        });
        
        return cacheMetrics;
    }

    /**
     * Clear all caches (for performance testing)
     */
    @GetMapping("/cache/clear")
    public ResponseEntity<Map<String, String>> clearCaches() {
        Map<String, String> result = new HashMap<>();
        
        try {
            cacheManager.getCacheNames().forEach(cacheName -> {
                var cache = cacheManager.getCache(cacheName);
                if (cache != null) {
                    cache.clear();
                }
            });
            
            result.put("status", "success");
            result.put("message", "All caches cleared");
        } catch (Exception e) {
            result.put("status", "error");
            result.put("message", e.getMessage());
        }
        
        return ResponseEntity.ok(result);
    }
}