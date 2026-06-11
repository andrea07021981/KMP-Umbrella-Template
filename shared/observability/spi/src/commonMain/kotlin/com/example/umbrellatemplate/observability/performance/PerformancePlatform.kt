package com.example.umbrellatemplate.observability.performance

public interface PlatformTrace {

    public fun putAttribute(
        key: String,
        value: String
    )

    public fun stop()
}

public interface PerformancePlatform {

    public fun startTrace(
        name: String
    ): PlatformTrace
}