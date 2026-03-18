package com.example.virtualthreads.controller;

import com.example.virtualthreads.model.HighPerformanceResult;
import com.example.virtualthreads.service.HighPerformanceService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * REST Controller demonstrating high-performance scenarios with Virtual Threads.
 * 
 * These endpoints simulate real-world high-concurrency scenarios where
 * virtual threads provide significant advantages.
 */
@RestController
@RequestMapping("/api/high-performance")
public class HighPerformanceController {

    private final HighPerformanceService highPerformanceService;

    public HighPerformanceController(HighPerformanceService highPerformanceService) {
        this.highPerformanceService = highPerformanceService;
    }

    /**
     * GET /api/high-performance/api-gateway
     * 
     * Simulates an API gateway that fans out each request to multiple backend services.
     * This is a common pattern in microservices architectures.
     * 
     * @param requests Number of concurrent incoming requests (default: 100)
     * @param services Number of backend services to call per request (default: 5)
     */
    @GetMapping("/api-gateway")
    public ResponseEntity<HighPerformanceResult> simulateApiGateway(
            @RequestParam(defaultValue = "100") int requests,
            @RequestParam(defaultValue = "5") int services) {
        
        HighPerformanceResult result = highPerformanceService.simulateApiGateway(requests, services);
        return ResponseEntity.ok(result);
    }

    /**
     * GET /api/high-performance/batch-db
     * 
     * Simulates batch database operations (read-process-write pattern).
     * Each operation involves blocking I/O that would traditionally require
     * careful thread pool management.
     * 
     * @param operations Number of database operations to perform (default: 500)
     */
    @GetMapping("/batch-db")
    public ResponseEntity<HighPerformanceResult> simulateBatchDatabase(
            @RequestParam(defaultValue = "500") int operations) {
        
        HighPerformanceResult result = highPerformanceService.simulateBatchDatabaseOperations(operations);
        return ResponseEntity.ok(result);
    }

    /**
     * GET /api/high-performance/web-scraper
     * 
     * Simulates a web scraper fetching many URLs concurrently.
     * Virtual threads make this trivial - no complex async code needed.
     * 
     * @param urls Number of URLs to fetch concurrently (default: 200)
     */
    @GetMapping("/web-scraper")
    public ResponseEntity<HighPerformanceResult> simulateWebScraper(
            @RequestParam(defaultValue = "200") int urls) {
        
        HighPerformanceResult result = highPerformanceService.simulateWebScraper(urls);
        return ResponseEntity.ok(result);
    }

    /**
     * GET /api/high-performance/stress-test
     * 
     * A stress test to push virtual threads to their limits.
     * Creates a large number of concurrent operations.
     * 
     * @param scale Scale factor (1-10, default: 1). Higher = more load.
     */
    @GetMapping("/stress-test")
    public ResponseEntity<Map<String, HighPerformanceResult>> stressTest(
            @RequestParam(defaultValue = "1") int scale) {
        
        int clampedScale = Math.max(1, Math.min(10, scale));
        
        HighPerformanceResult gatewayResult = highPerformanceService.simulateApiGateway(
            100 * clampedScale, 5);
        HighPerformanceResult dbResult = highPerformanceService.simulateBatchDatabaseOperations(
            500 * clampedScale);
        HighPerformanceResult scraperResult = highPerformanceService.simulateWebScraper(
            200 * clampedScale);
        
        return ResponseEntity.ok(Map.of(
            "apiGateway", gatewayResult,
            "batchDatabase", dbResult,
            "webScraper", scraperResult
        ));
    }
}
