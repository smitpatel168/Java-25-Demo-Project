package com.example.virtualthreads.service;

import com.example.virtualthreads.model.ComparisonResult;
import com.example.virtualthreads.model.TaskResult;
import org.springframework.stereotype.Service;

/**
 * Service that compares Virtual Threads vs Platform Threads performance.
 * 
 * Key Benefits of Virtual Threads:
 * 1. Lightweight - Can create millions without memory issues
 * 2. Efficient I/O - Blocking operations don't block OS threads
 * 3. Simple programming model - Write blocking code, get async performance
 * 4. Better resource utilization - No thread pool sizing headaches
 */
@Service
public class ComparisonService {

    private final VirtualThreadService virtualThreadService;

    public ComparisonService(VirtualThreadService virtualThreadService) {
        this.virtualThreadService = virtualThreadService;
    }

    /**
     * Compare Virtual Threads vs Platform Threads for I/O-bound workloads.
     * 
     * This demonstrates the primary use case for virtual threads:
     * - Many concurrent I/O operations (HTTP calls, DB queries, file operations)
     * - Each operation blocks waiting for external resources
     * - Virtual threads handle this efficiently without thread pool limitations
     */
    public ComparisonResult compareIOBoundTasks(int taskCount, int sleepMillis, int platformPoolSize) {
        // Run with Virtual Threads first
        TaskResult virtualResult = virtualThreadService.executeWithVirtualThreads(taskCount, sleepMillis);
        
        // Run with Platform Threads
        TaskResult platformResult = virtualThreadService.executeWithPlatformThreads(
            taskCount, sleepMillis, platformPoolSize
        );
        
        // Calculate speedup
        double speedup = (double) platformResult.totalDuration().toMillis() / 
                        virtualResult.totalDuration().toMillis();
        
        String summary = generateSummary(virtualResult, platformResult, speedup, taskCount, sleepMillis);
        
        return new ComparisonResult(virtualResult, platformResult, summary, speedup);
    }

    /**
     * Compare thread creation overhead.
     * Virtual threads have minimal creation overhead compared to platform threads.
     */
    public ComparisonResult compareThreadCreationOverhead(int threadCount) {
        // Virtual threads - minimal overhead
        TaskResult virtualResult = virtualThreadService.executeWithVirtualThreads(threadCount, 1);
        
        // Platform threads with same count as pool size (worst case for creation)
        TaskResult platformResult = virtualThreadService.executeWithPlatformThreads(
            threadCount, 1, Math.min(threadCount, 200) // Cap pool size to avoid OOM
        );
        
        double speedup = (double) platformResult.totalDuration().toMillis() / 
                        Math.max(1, virtualResult.totalDuration().toMillis());
        
        String summary = String.format("""
            Thread Creation Overhead Comparison:
            
            Virtual Threads: Created %d threads in %s
            Platform Threads: Used pool of %d threads, completed in %s
            
            Key Insight: Virtual threads have negligible creation cost (~few KB each)
            compared to platform threads (~1MB stack each). This allows creating
            a virtual thread per task without pooling concerns.
            """,
            threadCount, virtualResult.formattedDuration(),
            Math.min(threadCount, 200), platformResult.formattedDuration()
        );
        
        return new ComparisonResult(virtualResult, platformResult, summary, speedup);
    }

    private String generateSummary(TaskResult virtual, TaskResult platform, 
                                   double speedup, int taskCount, int sleepMillis) {
        return String.format("""
            I/O-Bound Task Comparison Summary:
            
            Scenario: %d tasks, each sleeping %dms (simulating I/O wait)
            
            Virtual Threads:
            - Duration: %s
            - Memory Delta: %s
            - Approach: One virtual thread per task, no pooling needed
            
            Platform Threads:
            - Duration: %s  
            - Memory Delta: %s
            - Approach: Fixed thread pool, tasks queue when pool exhausted
            
            Speedup Factor: %.2fx faster with Virtual Threads
            
            Why Virtual Threads Win:
            1. No thread pool bottleneck - all %d tasks start immediately
            2. Blocking I/O releases carrier thread for other virtual threads
            3. Minimal memory footprint per thread
            4. Simpler code - no need to tune pool sizes
            """,
            taskCount, sleepMillis,
            virtual.formattedDuration(), virtual.formattedMemory(),
            platform.formattedDuration(), platform.formattedMemory(),
            speedup, taskCount
        );
    }
}
