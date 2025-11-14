package com.example.metrics;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class MetricsPublisherApplication {

    public static void main(String[] args) {
        SpringApplication.run(MetricsPublisherApplication.class, args);
        System.out.println("\n==============================================");
        System.out.println("Metrics Publisher Application Started!");
        System.out.println("==============================================");
        System.out.println("Access the API at: http://localhost:8080");
        System.out.println("Test endpoint: POST http://localhost:8080/api/metrics/push");
        System.out.println("Health check: GET http://localhost:8080/actuator/health");
        System.out.println("==============================================\n");
    }
}