package com.example.virtualthreads.model;

import java.time.Duration;
import java.util.List;

public record TaskResult(
    String executionType,
    int totalTasks,
    Duration totalDuration,
    long memoryUsedBytes,
    String threadInfo,
    List<String> taskDetails
) {
    public String formattedDuration() {
        return totalDuration.toMillis() + " ms";
    }
    
    public String formattedMemory() {
        return String.format("%.2f MB", memoryUsedBytes / (1024.0 * 1024.0));
    }
}
