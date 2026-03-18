package com.example.virtualthreads.model;

public record ComparisonResult(
    TaskResult virtualThreadResult,
    TaskResult platformThreadResult,
    String summary,
    double speedupFactor
) {}
