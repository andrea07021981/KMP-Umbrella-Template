package com.example.umbrellatemplate.observability.analytics

public interface AnalyticsLogger {
    public fun track(
        event: AnalyticsEvent
    )
}