package com.example.virtualthreads.model;

import java.time.Duration;

public record HighPerformanceResult(
    String scenario,
    int concurrentRequests,
    Duration totalDuration,
    double requestsPerSecond,
    long peakMemoryUsed,
    int successfulRequests,
    int failedRequests,
    String analysis
) {
    public String formattedDuration() {
        return totalDuration.toMillis() + " ms";
    }
    
    public String formattedMemory() {
        return String.format("%.2f MB", peakMemoryUsed / (1024.0 * 1024.0));
    }
}
