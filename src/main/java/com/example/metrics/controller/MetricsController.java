package com.example.metrics.controller;

import com.example.metrics.service.MetricsService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@Slf4j
@RestController
@RequestMapping("/api/metrics")
public class MetricsController {

    @Autowired
    private MetricsService metricsService;

    /**
     * Push all metrics manually
     * POST http://localhost:8080/api/metrics/push
     */
    @PostMapping("/push")
    public ResponseEntity<Map<String, String>> pushMetrics() {
        try {
            log.info("Manual metrics push triggered via API");
            metricsService.pushAllMetrics();
            
            Map<String, String> response = new HashMap<>();
            response.put("status", "success");
            response.put("message", "All metrics pushed to InfluxDB successfully");
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            log.error("Error pushing metrics: {}", e.getMessage(), e);
            
            Map<String, String> response = new HashMap<>();
            response.put("status", "error");
            response.put("message", e.getMessage());
            
            return ResponseEntity.internalServerError().body(response);
        }
    }

    /**
     * Push only CPU metrics
     * POST http://localhost:8080/api/metrics/cpu
     */
    @PostMapping("/cpu")
    public ResponseEntity<Map<String, String>> pushCpuMetrics() {
        try {
            metricsService.pushCpuMetrics();
            
            Map<String, String> response = new HashMap<>();
            response.put("status", "success");
            response.put("message", "CPU metrics pushed successfully");
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, String> response = new HashMap<>();
            response.put("status", "error");
            response.put("message", e.getMessage());
            
            return ResponseEntity.internalServerError().body(response);
        }
    }

    /**
     * Push only Memory metrics
     * POST http://localhost:8080/api/metrics/memory
     */
    @PostMapping("/memory")
    public ResponseEntity<Map<String, String>> pushMemoryMetrics() {
        try {
            metricsService.pushMemoryMetrics();
            
            Map<String, String> response = new HashMap<>();
            response.put("status", "success");
            response.put("message", "Memory metrics pushed successfully");
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, String> response = new HashMap<>();
            response.put("status", "error");
            response.put("message", e.getMessage());
            
            return ResponseEntity.internalServerError().body(response);
        }
    }

    /**
     * Push only HTTP request metrics
     * POST http://localhost:8080/api/metrics/http
     */
    @PostMapping("/http")
    public ResponseEntity<Map<String, String>> pushHttpMetrics() {
        try {
            metricsService.pushHttpRequestMetrics();
            
            Map<String, String> response = new HashMap<>();
            response.put("status", "success");
            response.put("message", "HTTP request metrics pushed successfully");
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, String> response = new HashMap<>();
            response.put("status", "error");
            response.put("message", e.getMessage());
            
            return ResponseEntity.internalServerError().body(response);
        }
    }

    /**
     * Push only Disk metrics
     * POST http://localhost:8080/api/metrics/disk
     */
    @PostMapping("/disk")
    public ResponseEntity<Map<String, String>> pushDiskMetrics() {
        try {
            metricsService.pushDiskMetrics();
            
            Map<String, String> response = new HashMap<>();
            response.put("status", "success");
            response.put("message", "Disk metrics pushed successfully");
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, String> response = new HashMap<>();
            response.put("status", "error");
            response.put("message", e.getMessage());
            
            return ResponseEntity.internalServerError().body(response);
        }
    }

    /**
     * Health check endpoint
     * GET http://localhost:8080/api/metrics/health
     */
    @GetMapping("/health")
    public ResponseEntity<Map<String, String>> health() {
        Map<String, String> response = new HashMap<>();
        response.put("status", "UP");
        response.put("service", "Metrics Publisher");
        return ResponseEntity.ok(response);
    }
}