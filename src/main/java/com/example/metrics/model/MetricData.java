package com.example.metrics.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.Map;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MetricData {
    private String measurement;           // e.g., "cpu_metrics", "http_requests"
    private Map<String, String> tags;     // e.g., {host: "server-1", region: "us-west-2"}
    private Map<String, Object> fields;   // e.g., {usage_percent: 75.5, cores: 8}
    private Instant timestamp;            // When the metric was collected
}