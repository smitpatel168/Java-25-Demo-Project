package com.example.virtualthreads.controller;

import com.example.virtualthreads.model.TaskResult;
import com.example.virtualthreads.service.VirtualThreadService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * REST Controller demonstrating Virtual Threads usage.
 * 
 * With spring.threads.virtual.enabled=true in application.yml,
 * Spring Boot 4 automatically uses virtual threads for handling HTTP requests.
 */
@RestController
@RequestMapping("/api/virtual-threads")
public class VirtualThreadController {

    private final VirtualThreadService virtualThreadService;

    public VirtualThreadController(VirtualThreadService virtualThreadService) {
        this.virtualThreadService = virtualThreadService;
    }

    /**
     * GET /api/virtual-threads/info
     * 
     * Returns information about the current thread handling this request.
     * With virtual threads enabled, this will show a virtual thread.
     */
    @GetMapping("/info")
    public ResponseEntity<Map<String, Object>> getThreadInfo() {
        Thread currentThread = Thread.currentThread();
        
        return ResponseEntity.ok(Map.of(
            "threadName", currentThread.getName(),
            "threadId", currentThread.threadId(),
            "isVirtual", currentThread.isVirtual(),
            "threadClass", currentThread.getClass().getName(),
            "message", currentThread.isVirtual() 
                ? "This request is handled by a Virtual Thread!" 
                : "This request is handled by a Platform Thread"
        ));
    }

    /**
     * GET /api/virtual-threads/execute
     * 
     * Execute I/O-bound tasks using virtual threads.
     * 
     * @param tasks Number of concurrent tasks to execute (default: 100)
     * @param sleepMs Simulated I/O delay per task in milliseconds (default: 100)
     */
    @GetMapping("/execute")
    public ResponseEntity<TaskResult> executeVirtualThreadTasks(
            @RequestParam(defaultValue = "100") int tasks,
            @RequestParam(defaultValue = "100") int sleepMs) {
        
        TaskResult result = virtualThreadService.executeWithVirtualThreads(tasks, sleepMs);
        return ResponseEntity.ok(result);
    }

    /**
     * GET /api/virtual-threads/execute-platform
     * 
     * Execute the same tasks using traditional platform threads for comparison.
     * 
     * @param tasks Number of tasks to execute
     * @param sleepMs Simulated I/O delay per task
     * @param poolSize Size of the thread pool (default: 10)
     */
    @GetMapping("/execute-platform")
    public ResponseEntity<TaskResult> executePlatformThreadTasks(
            @RequestParam(defaultValue = "100") int tasks,
            @RequestParam(defaultValue = "100") int sleepMs,
            @RequestParam(defaultValue = "10") int poolSize) {
        
        TaskResult result = virtualThreadService.executeWithPlatformThreads(tasks, sleepMs, poolSize);
        return ResponseEntity.ok(result);
    }

    /**
     * GET /api/virtual-threads/structured-concurrency
     * 
     * Demonstrates structured concurrency pattern with virtual threads.
     */
    @GetMapping("/structured-concurrency")
    public ResponseEntity<TaskResult> executeStructuredConcurrency(
            @RequestParam(defaultValue = "50") int tasks) {
        
        TaskResult result = virtualThreadService.executeStructuredConcurrency(tasks);
        return ResponseEntity.ok(result);
    }
}
