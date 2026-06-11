package com.example.umbrellatemplate.observability.performance

public interface PerformanceTrace {

    public fun putAttribute(
        key: String,
        value: String
    )

    public fun stop()
}

public interface PerformanceTracer {

    public fun startTrace(
        name: String
    ): PerformanceTrace
}