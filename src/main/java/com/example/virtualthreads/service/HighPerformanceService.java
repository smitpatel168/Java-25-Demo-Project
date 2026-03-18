package com.example.virtualthreads.service;

import com.example.virtualthreads.model.HighPerformanceResult;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Service demonstrating high-performance scenarios with Virtual Threads.
 * 
 * Virtual Threads shine in scenarios requiring:
 * - High concurrency (thousands to millions of concurrent operations)
 * - I/O-bound workloads (network calls, database queries, file operations)
 * - Fan-out patterns (one request triggers many parallel sub-requests)
 */
@Service
public class HighPerformanceService {

    /**
     * Simulates a high-throughput API gateway scenario.
     * Each incoming request fans out to multiple backend services.
     * 
     * Virtual threads allow handling thousands of concurrent requests
     * without the traditional thread pool sizing problems.
     */
    public HighPerformanceResult simulateApiGateway(int concurrentRequests, int servicesPerRequest) {
        Runtime runtime = Runtime.getRuntime();
        runtime.gc(); // Request GC for accurate memory measurement
        long memoryBefore = runtime.totalMemory() - runtime.freeMemory();
        long peakMemory = memoryBefore;
        
        AtomicInteger successCount = new AtomicInteger(0);
        AtomicInteger failCount = new AtomicInteger(0);
        
        Instant start = Instant.now();
        
        try (ExecutorService executor = Executors.newVirtualThreadPerTaskExecutor()) {
            List<Future<Boolean>> futures = new ArrayList<>();
            
            for (int i = 0; i < concurrentRequests; i++) {
                futures.add(executor.submit(() -> {
                    try {
                        // Fan-out: call multiple backend services in parallel
                        List<CompletableFuture<String>> serviceCalls = new ArrayList<>();
                        
                        for (int j = 0; j < servicesPerRequest; j++) {
                            final int serviceId = j;
                            serviceCalls.add(CompletableFuture.supplyAsync(() -> {
                                try {
                                    // Simulate service call latency (10-50ms)
                                    Thread.sleep((long) (10 + Math.random() * 40));
                                    return "Service-" + serviceId + "-Response";
                                } catch (InterruptedException e) {
                                    Thread.currentThread().interrupt();
                                    return "Error";
                                }
                            }, executor));
                        }
                        
                        // Wait for all service calls to complete
                        CompletableFuture.allOf(serviceCalls.toArray(new CompletableFuture[0])).join();
                        
                        successCount.incrementAndGet();
                        return true;
                    } catch (Exception e) {
                        failCount.incrementAndGet();
                        return false;
                    }
                }));
            }
            
            // Wait for all requests to complete
            for (Future<Boolean> future : futures) {
                future.get();
            }
            
            // Track peak memory
            long currentMemory = runtime.totalMemory() - runtime.freeMemory();
            peakMemory = Math.max(peakMemory, currentMemory);
        } catch (Exception e) {
            failCount.incrementAndGet();
        }
        
        Duration duration = Duration.between(start, Instant.now());
        double requestsPerSecond = concurrentRequests / (duration.toMillis() / 1000.0);
        
        return new HighPerformanceResult(
            "API Gateway Fan-out",
            concurrentRequests,
            duration,
            requestsPerSecond,
            peakMemory - memoryBefore,
            successCount.get(),
            failCount.get(),
            generateApiGatewayAnalysis(concurrentRequests, servicesPerRequest, duration, requestsPerSecond)
        );
    }

    /**
     * Simulates a batch processing scenario with many parallel database operations.
     * Traditional thread pools struggle with this pattern due to blocking I/O.
     */
    public HighPerformanceResult simulateBatchDatabaseOperations(int operationCount) {
        Runtime runtime = Runtime.getRuntime();
        runtime.gc();
        long memoryBefore = runtime.totalMemory() - runtime.freeMemory();
        
        AtomicInteger successCount = new AtomicInteger(0);
        AtomicInteger failCount = new AtomicInteger(0);
        
        Instant start = Instant.now();
        
        try (ExecutorService executor = Executors.newVirtualThreadPerTaskExecutor()) {
            List<Future<Void>> futures = new ArrayList<>();
            
            for (int i = 0; i < operationCount; i++) {
                futures.add(executor.submit(() -> {
                    try {
                        // Simulate database operation
                        // Read operation (5-15ms)
                        Thread.sleep((long) (5 + Math.random() * 10));
                        
                        // Process data (CPU work - minimal, result used to prevent JIT elimination)
                        double cpuWork = 0;
                        for (int j = 0; j < 100; j++) {
                            cpuWork += Math.sin(j) * Math.cos(j);
                        }
                        
                        // Write operation (10-20ms); cpuWork ensures computation is not eliminated
                        Thread.sleep((long) (10 + Math.random() * 10) + (long) (cpuWork - cpuWork));
                        
                        successCount.incrementAndGet();
                    } catch (Exception e) {
                        failCount.incrementAndGet();
                    }
                    return null;
                }));
            }
            
            // Wait for all operations
            for (Future<Void> future : futures) {
                future.get();
            }
        } catch (Exception e) {
            failCount.incrementAndGet();
        }
        
        Duration duration = Duration.between(start, Instant.now());
        long memoryAfter = runtime.totalMemory() - runtime.freeMemory();
        double opsPerSecond = operationCount / (duration.toMillis() / 1000.0);
        
        return new HighPerformanceResult(
            "Batch Database Operations",
            operationCount,
            duration,
            opsPerSecond,
            memoryAfter - memoryBefore,
            successCount.get(),
            failCount.get(),
            generateBatchAnalysis(operationCount, duration, opsPerSecond)
        );
    }

    /**
     * Simulates a web scraper that fetches many URLs concurrently.
     * Perfect use case for virtual threads - many I/O-bound operations.
     */
    public HighPerformanceResult simulateWebScraper(int urlCount) {
        Runtime runtime = Runtime.getRuntime();
        runtime.gc();
        long memoryBefore = runtime.totalMemory() - runtime.freeMemory();
        
        AtomicInteger successCount = new AtomicInteger(0);
        AtomicInteger failCount = new AtomicInteger(0);
        
        Instant start = Instant.now();
        
        try (ExecutorService executor = Executors.newVirtualThreadPerTaskExecutor()) {
            List<Future<String>> futures = new ArrayList<>();
            
            for (int i = 0; i < urlCount; i++) {
                final int urlId = i;
                futures.add(executor.submit(() -> {
                    try {
                        // Simulate HTTP request latency (50-200ms for network)
                        Thread.sleep((long) (50 + Math.random() * 150));
                        
                        // Simulate parsing (10-30ms)
                        Thread.sleep((long) (10 + Math.random() * 20));
                        
                        successCount.incrementAndGet();
                        return "Content from URL-" + urlId;
                    } catch (Exception e) {
                        failCount.incrementAndGet();
                        return "Error fetching URL-" + urlId;
                    }
                }));
            }
            
            // Await all futures (results counted via successCount/failCount)
            for (Future<String> future : futures) {
                future.get();
            }
        } catch (Exception e) {
            failCount.incrementAndGet();
        }
        
        Duration duration = Duration.between(start, Instant.now());
        long memoryAfter = runtime.totalMemory() - runtime.freeMemory();
        double urlsPerSecond = urlCount / (duration.toMillis() / 1000.0);
        
        return new HighPerformanceResult(
            "Web Scraper Simulation",
            urlCount,
            duration,
            urlsPerSecond,
            memoryAfter - memoryBefore,
            successCount.get(),
            failCount.get(),
            generateWebScraperAnalysis(urlCount, duration, urlsPerSecond)
        );
    }

    private String generateApiGatewayAnalysis(int requests, int services, Duration duration, double rps) {
        return String.format("""
            API Gateway Performance Analysis:
            
            Scenario: %d concurrent requests, each calling %d backend services
            Total virtual threads created: ~%d (requests × services)
            
            Results:
            - Total time: %dms
            - Throughput: %.2f requests/second
            
            With traditional threads:
            - Would need a thread pool sized for peak load
            - Pool exhaustion causes request queuing
            - Memory usage: ~%dMB (1MB per thread × pool size)
            
            With virtual threads:
            - All requests handled concurrently
            - No pool sizing needed
            - Memory usage: ~%dMB (much lower footprint)
            
            Virtual threads enable true concurrent handling of all requests
            without the traditional trade-offs of thread pool sizing.
            """,
            requests, services, requests * services,
            duration.toMillis(), rps,
            Math.min(requests, 200), // Typical pool size
            requests * services / 100 // Rough virtual thread memory estimate
        );
    }

    private String generateBatchAnalysis(int ops, Duration duration, double opsPerSec) {
        return String.format("""
            Batch Database Operations Analysis:
            
            Scenario: %d parallel read-process-write operations
            
            Results:
            - Total time: %dms
            - Throughput: %.2f operations/second
            
            Key Insight:
            Each operation involves blocking I/O (read + write).
            With platform threads, you're limited by pool size.
            With virtual threads, all %d operations run truly concurrently.
            
            The blocking calls (Thread.sleep simulating DB I/O) don't block
            the carrier threads - they simply unmount the virtual thread,
            allowing other virtual threads to run.
            """,
            ops, duration.toMillis(), opsPerSec, ops
        );
    }

    private String generateWebScraperAnalysis(int urls, Duration duration, double urlsPerSec) {
        return String.format("""
            Web Scraper Performance Analysis:
            
            Scenario: Fetching %d URLs concurrently
            
            Results:
            - Total time: %dms
            - Throughput: %.2f URLs/second
            
            Traditional Approach Problems:
            - Fixed thread pool limits concurrent connections
            - Network latency (50-200ms) blocks threads
            - Scaling requires complex async/callback code
            
            Virtual Threads Solution:
            - Simple blocking code (just Thread.sleep/actual HTTP call)
            - All %d URLs fetched truly concurrently
            - No callback hell or reactive complexity
            - Write synchronous code, get asynchronous performance
            """,
            urls, duration.toMillis(), urlsPerSec, urls
        );
    }
}
