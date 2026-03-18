package com.example.virtualthreads.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Home controller providing API documentation and available endpoints.
 */
@RestController
public class HomeController {

    @GetMapping("/")
    public ResponseEntity<Map<String, Object>> home() {
        Map<String, Object> response = new LinkedHashMap<>();
        
        response.put("title", "Java 25 Virtual Threads Demo");
        response.put("description", "Spring Boot 4 application demonstrating Virtual Threads capabilities");
        response.put("javaVersion", System.getProperty("java.version"));
        response.put("currentThreadIsVirtual", Thread.currentThread().isVirtual());
        
        Map<String, String> endpoints = new LinkedHashMap<>();
        
        // Virtual Thread Basics
        endpoints.put("GET /api/virtual-threads/info", "Get current thread information");
        endpoints.put("GET /api/virtual-threads/execute?tasks=100&sleepMs=100", "Execute tasks with virtual threads");
        endpoints.put("GET /api/virtual-threads/execute-platform?tasks=100&sleepMs=100&poolSize=10", "Execute tasks with platform threads");
        endpoints.put("GET /api/virtual-threads/structured-concurrency?tasks=50", "Demonstrate structured concurrency");
        
        // Comparison
        endpoints.put("GET /api/comparison/io-bound?tasks=500&sleepMs=100&poolSize=10", "Compare virtual vs platform for I/O tasks");
        endpoints.put("GET /api/comparison/thread-creation?count=1000", "Compare thread creation overhead");
        endpoints.put("GET /api/comparison/quick-demo", "Quick comparison demo");
        
        // High Performance Scenarios
        endpoints.put("GET /api/high-performance/api-gateway?requests=100&services=5", "Simulate API gateway fan-out");
        endpoints.put("GET /api/high-performance/batch-db?operations=500", "Simulate batch database operations");
        endpoints.put("GET /api/high-performance/web-scraper?urls=200", "Simulate concurrent web scraping");
        endpoints.put("GET /api/high-performance/stress-test?scale=1", "Run stress test (scale 1-10)");
        
        response.put("endpoints", endpoints);
        
        Map<String, String> usageTips = new LinkedHashMap<>();
        usageTips.put("tip1", "Start with /api/comparison/quick-demo to see virtual threads in action");
        usageTips.put("tip2", "Increase 'tasks' parameter to see how virtual threads scale");
        usageTips.put("tip3", "Compare poolSize effects on platform thread performance");
        usageTips.put("tip4", "Check /api/virtual-threads/info to verify virtual threads are enabled");
        
        response.put("usageTips", usageTips);
        
        return ResponseEntity.ok(response);
    }
}
