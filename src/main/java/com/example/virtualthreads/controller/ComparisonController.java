package com.example.virtualthreads.controller;

import com.example.virtualthreads.model.ComparisonResult;
import com.example.virtualthreads.service.ComparisonService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * REST Controller for comparing Virtual Threads vs Platform Threads.
 * 
 * These endpoints demonstrate the performance differences between
 * virtual threads and traditional platform thread pools.
 */
@RestController
@RequestMapping("/api/comparison")
public class ComparisonController {

    private final ComparisonService comparisonService;

    public ComparisonController(ComparisonService comparisonService) {
        this.comparisonService = comparisonService;
    }

    /**
     * GET /api/comparison/io-bound
     * 
     * Compare virtual threads vs platform threads for I/O-bound workloads.
     * This is the primary use case where virtual threads excel.
     * 
     * Example:
     * - 1000 tasks with 100ms sleep each
     * - Platform pool of 10 threads: 1000 * 100ms / 10 = ~10,000ms
     * - Virtual threads: All run concurrently, ~100ms total
     * 
     * @param tasks Number of I/O-bound tasks (default: 500)
     * @param sleepMs Simulated I/O wait time per task (default: 100)
     * @param poolSize Platform thread pool size (default: 10)
     */
    @GetMapping("/io-bound")
    public ResponseEntity<ComparisonResult> compareIOBound(
            @RequestParam(defaultValue = "500") int tasks,
            @RequestParam(defaultValue = "100") int sleepMs,
            @RequestParam(defaultValue = "10") int poolSize) {
        
        ComparisonResult result = comparisonService.compareIOBoundTasks(tasks, sleepMs, poolSize);
        return ResponseEntity.ok(result);
    }

    /**
     * GET /api/comparison/thread-creation
     * 
     * Compare the overhead of creating many threads.
     * Virtual threads have minimal creation overhead compared to platform threads.
     * 
     * @param count Number of threads to create (default: 1000)
     */
    @GetMapping("/thread-creation")
    public ResponseEntity<ComparisonResult> compareThreadCreation(
            @RequestParam(defaultValue = "1000") int count) {
        
        ComparisonResult result = comparisonService.compareThreadCreationOverhead(count);
        return ResponseEntity.ok(result);
    }

    /**
     * GET /api/comparison/quick-demo
     * 
     * A quick demonstration with reasonable defaults to show the difference.
     * Good for initial testing.
     */
    @GetMapping("/quick-demo")
    public ResponseEntity<ComparisonResult> quickDemo() {
        // 200 tasks, 50ms each, 10 thread pool
        // Platform: 200 * 50 / 10 = ~1000ms
        // Virtual: ~50ms (all concurrent)
        return ResponseEntity.ok(comparisonService.compareIOBoundTasks(200, 50, 10));
    }
}
