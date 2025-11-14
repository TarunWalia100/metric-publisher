package com.example.metrics.service;

import com.example.metrics.model.MetricData;
import com.influxdb.client.WriteApiBlocking;
import com.influxdb.client.domain.WritePrecision;
import com.influxdb.client.write.Point;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.lang.management.ManagementFactory;
import java.lang.management.MemoryMXBean;
import java.lang.management.OperatingSystemMXBean;
import java.time.Instant;
import java.util.HashMap;
import java.util.Map;
import java.util.Random;

@Slf4j
@Service
public class MetricsService {

    private final Random random = new Random();
    private final OperatingSystemMXBean osBean = ManagementFactory.getOperatingSystemMXBean();
    private final MemoryMXBean memoryBean = ManagementFactory.getMemoryMXBean();
    @Autowired
    private WriteApiBlocking writeApi;
    @Autowired
    private String influxOrg;
    @Autowired
    private String influxBucket;
    @Value("${metrics.host.name}")
    private String hostName;
    @Value("${metrics.host.region}")
    private String region;
    @Value("${metrics.host.environment}")
    private String environment;
    @Value("${metrics.host.service}")
    private String service;

    /**
     * Write a single metric to InfluxDB
     */
    public void writeMetric(MetricData metricData) {
        try {
            Point point = Point.measurement(metricData.getMeasurement());

            // Add tags
            metricData.getTags().forEach(point::addTag);

            // Add fields
            metricData.getFields().forEach((key, value) -> {
                if (value instanceof Double) {
                    point.addField(key, (Double) value);
                } else if (value instanceof Long) {
                    point.addField(key, (Long) value);
                } else if (value instanceof Integer) {
                    point.addField(key, (Integer) value);
                } else if (value instanceof String) {
                    point.addField(key, (String) value);
                } else if (value instanceof Boolean) {
                    point.addField(key, (Boolean) value);
                }
            });

            // Add timestamp
            point.time(metricData.getTimestamp(), WritePrecision.NS);

            // Write to InfluxDB
            writeApi.writePoint(influxBucket, influxOrg, point);

            log.debug("Successfully wrote metric: {} with tags: {}",
                    metricData.getMeasurement(), metricData.getTags());
        } catch (Exception e) {
            log.error("Error writing metric to InfluxDB: {}", e.getMessage(), e);
            throw new RuntimeException("Failed to write metric to InfluxDB", e);
        }
    }

    /**
     * Collect and push CPU metrics
     */
    public void pushCpuMetrics() {
        Map<String, String> tags = createCommonTags();

        // Get system CPU load (0.0 to 1.0)
        double cpuLoad = osBean.getSystemLoadAverage() / osBean.getAvailableProcessors() * 100;
        if (cpuLoad < 0) {
            cpuLoad = random.nextDouble() * 100; // Fallback if not available
        }

        Map<String, Object> fields = new HashMap<>();
        fields.put("usage_percent", Math.round(cpuLoad * 100.0) / 100.0);
        fields.put("idle_percent", Math.round((100 - cpuLoad) * 100.0) / 100.0);
        fields.put("cores", osBean.getAvailableProcessors());

        MetricData metric = MetricData.builder()
                .measurement("cpu_metrics")
                .tags(tags)
                .fields(fields)
                .timestamp(Instant.now())
                .build();

        writeMetric(metric);
        log.info("Pushed CPU metrics: {}% usage", fields.get("usage_percent"));
    }

    /**
     * Collect and push Memory metrics
     */
    public void pushMemoryMetrics() {
        Map<String, String> tags = createCommonTags();

        long usedMemory = memoryBean.getHeapMemoryUsage().getUsed();
        long maxMemory = memoryBean.getHeapMemoryUsage().getMax();
        long availableMemory = maxMemory - usedMemory;
        double usedPercent = (double) usedMemory / maxMemory * 100;

        Map<String, Object> fields = new HashMap<>();
        fields.put("used_bytes", usedMemory);
        fields.put("available_bytes", availableMemory);
        fields.put("max_bytes", maxMemory);
        fields.put("used_percent", Math.round(usedPercent * 100.0) / 100.0);

        MetricData metric = MetricData.builder()
                .measurement("memory_metrics")
                .tags(tags)
                .fields(fields)
                .timestamp(Instant.now())
                .build();

        writeMetric(metric);
        log.info("Pushed Memory metrics: {}% usage", fields.get("used_percent"));
    }

    /**
     * Simulate and push HTTP request metrics
     */
    public void pushHttpRequestMetrics() {
        Map<String, String> tags = createCommonTags();

        // Add HTTP-specific tags
        String[] endpoints = {"/api/users", "/api/orders", "/api/products", "/api/health"};
        String[] methods = {"GET", "POST", "PUT", "DELETE"};
        String[] statuses = {"200", "201", "400", "404", "500"};

        tags.put("endpoint", endpoints[random.nextInt(endpoints.length)]);
        tags.put("method", methods[random.nextInt(methods.length)]);
        tags.put("status", statuses[random.nextInt(statuses.length)]);

        // Simulate response time (20ms to 500ms)
        double responseTime = 20 + random.nextDouble() * 480;

        Map<String, Object> fields = new HashMap<>();
        fields.put("count", 1);
        fields.put("response_time_ms", Math.round(responseTime * 100.0) / 100.0);
        fields.put("bytes_in", random.nextInt(2048) + 512);
        fields.put("bytes_out", random.nextInt(4096) + 1024);

        MetricData metric = MetricData.builder()
                .measurement("http_requests")
                .tags(tags)
                .fields(fields)
                .timestamp(Instant.now())
                .build();

        writeMetric(metric);
        log.info("Pushed HTTP request metric: {} {} - {} ({}ms)",
                tags.get("method"), tags.get("endpoint"), tags.get("status"), fields.get("response_time_ms"));
    }

    /**
     * Simulate and push Disk metrics
     */
    public void pushDiskMetrics() {
        Map<String, String> tags = createCommonTags();
        tags.put("mount_point", "/");
        tags.put("device", "/dev/sda1");

        // Simulate disk usage
        long totalSpace = 500_000_000_000L; // 500 GB
        long usedSpace = (long) (totalSpace * (0.5 + random.nextDouble() * 0.3)); // 50-80% used
        long availableSpace = totalSpace - usedSpace;
        double usedPercent = (double) usedSpace / totalSpace * 100;

        Map<String, Object> fields = new HashMap<>();
        fields.put("used_bytes", usedSpace);
        fields.put("available_bytes", availableSpace);
        fields.put("total_bytes", totalSpace);
        fields.put("used_percent", Math.round(usedPercent * 100.0) / 100.0);
        fields.put("read_ops", random.nextInt(10000) + 1000);
        fields.put("write_ops", random.nextInt(5000) + 500);

        MetricData metric = MetricData.builder()
                .measurement("disk_metrics")
                .tags(tags)
                .fields(fields)
                .timestamp(Instant.now())
                .build();

        writeMetric(metric);
        log.info("Pushed Disk metrics: {}% usage", fields.get("used_percent"));
    }

    /**
     * Push all metric types at once
     */
    public void pushAllMetrics() {
        log.info("=== Pushing all metrics ===");
        pushCpuMetrics();
        pushMemoryMetrics();
        pushHttpRequestMetrics();
        pushDiskMetrics();
        log.info("=== All metrics pushed successfully ===");
    }

    /**
     * Create common tags used across all metrics
     */
    private Map<String, String> createCommonTags() {
        Map<String, String> tags = new HashMap<>();
        tags.put("host", hostName);
        tags.put("region", region);
        tags.put("environment", environment);
        tags.put("service", service);
        return tags;
    }
}