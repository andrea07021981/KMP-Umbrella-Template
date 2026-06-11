package com.example.umbrellatemplate.observability.analytics

public interface AnalyticsPlatform {

    public fun logEvent(
        name: String,
        params: Map<String, Any>
    )
}