package com.example.virtualthreads.service;

import com.example.virtualthreads.model.TaskResult;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

/**
 * Service demonstrating Virtual Threads capabilities in Java 25.
 * 
 * Virtual Threads (Project Loom) are lightweight threads that dramatically reduce
 * the resource cost of threads, allowing millions of concurrent threads.
 */
@Service
public class VirtualThreadService {

    /**
     * Execute I/O-bound tasks using Virtual Threads.
     * Virtual threads excel at I/O-bound operations because they can be suspended
     * during blocking operations without consuming OS thread resources.
     */
    public TaskResult executeWithVirtualThreads(int taskCount, int sleepMillis) {
        Runtime runtime = Runtime.getRuntime();
        long memoryBefore = runtime.totalMemory() - runtime.freeMemory();
        Instant start = Instant.now();
        
        List<String> taskDetails = new ArrayList<>();
        
        // Virtual thread executor - can handle millions of threads efficiently
        try (ExecutorService executor = Executors.newVirtualThreadPerTaskExecutor()) {
            List<Future<String>> futures = new ArrayList<>();
            
            for (int i = 0; i < taskCount; i++) {
                final int taskId = i;
                futures.add(executor.submit(() -> {
                    String threadName = Thread.currentThread().toString();
                    // Simulate I/O operation (database call, HTTP request, file read)
                    Thread.sleep(sleepMillis);
                    return "Task " + taskId + " completed on " + threadName;
                }));
            }
            
            // Collect results
            for (Future<String> future : futures) {
                taskDetails.add(future.get());
            }
        } catch (Exception e) {
            taskDetails.add("Error: " + e.getMessage());
        }
        
        Duration duration = Duration.between(start, Instant.now());
        long memoryAfter = runtime.totalMemory() - runtime.freeMemory();
        
        return new TaskResult(
            "Virtual Threads",
            taskCount,
            duration,
            memoryAfter - memoryBefore,
            "Using Executors.newVirtualThreadPerTaskExecutor()",
            taskDetails.subList(0, Math.min(5, taskDetails.size())) // Return first 5 for brevity
        );
    }

    /**
     * Execute tasks using traditional Platform Threads with a fixed thread pool.
     * Platform threads are OS-level threads with significant memory overhead (~1MB stack per thread).
     */
    public TaskResult executeWithPlatformThreads(int taskCount, int sleepMillis, int poolSize) {
        Runtime runtime = Runtime.getRuntime();
        long memoryBefore = runtime.totalMemory() - runtime.freeMemory();
        Instant start = Instant.now();
        
        List<String> taskDetails = new ArrayList<>();
        
        // Traditional fixed thread pool - limited by available OS threads
        try (ExecutorService executor = Executors.newFixedThreadPool(poolSize)) {
            List<Future<String>> futures = new ArrayList<>();
            
            for (int i = 0; i < taskCount; i++) {
                final int taskId = i;
                futures.add(executor.submit(() -> {
                    String threadName = Thread.currentThread().getName();
                    // Simulate I/O operation
                    Thread.sleep(sleepMillis);
                    return "Task " + taskId + " completed on " + threadName;
                }));
            }
            
            // Collect results
            for (Future<String> future : futures) {
                taskDetails.add(future.get());
            }
        } catch (Exception e) {
            taskDetails.add("Error: " + e.getMessage());
        }
        
        Duration duration = Duration.between(start, Instant.now());
        long memoryAfter = runtime.totalMemory() - runtime.freeMemory();
        
        return new TaskResult(
            "Platform Threads (Pool Size: " + poolSize + ")",
            taskCount,
            duration,
            memoryAfter - memoryBefore,
            "Using Executors.newFixedThreadPool(" + poolSize + ")",
            taskDetails.subList(0, Math.min(5, taskDetails.size()))
        );
    }

    /**
     * Demonstrates structured concurrency with Virtual Threads using try-with-resources.
     * This pattern ensures all subtasks complete before the scope exits.
     */
    public TaskResult executeStructuredConcurrency(int taskCount) {
        Runtime runtime = Runtime.getRuntime();
        long memoryBefore = runtime.totalMemory() - runtime.freeMemory();
        Instant start = Instant.now();
        
        List<String> taskDetails = new ArrayList<>();
        
        // Using virtual threads with structured concurrency pattern
        try (var executor = Executors.newVirtualThreadPerTaskExecutor()) {
            List<Future<String>> futures = new ArrayList<>();
            
            for (int i = 0; i < taskCount; i++) {
                final int taskId = i;
                futures.add(executor.submit(() -> {
                    // Simulate varying workloads
                    Thread.sleep((long) (Math.random() * 100));
                    return "Structured task " + taskId + " on " + Thread.currentThread();
                }));
            }
            
            for (Future<String> future : futures) {
                taskDetails.add(future.get());
            }
        } catch (Exception e) {
            taskDetails.add("Error: " + e.getMessage());
        }
        
        Duration duration = Duration.between(start, Instant.now());
        long memoryAfter = runtime.totalMemory() - runtime.freeMemory();
        
        return new TaskResult(
            "Structured Concurrency with Virtual Threads",
            taskCount,
            duration,
            memoryAfter - memoryBefore,
            "Guaranteed cleanup and error propagation",
            taskDetails.subList(0, Math.min(5, taskDetails.size()))
        );
    }
}
