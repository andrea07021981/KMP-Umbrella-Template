package com.example.umbrellatemplate.observability.analytics

public interface AnalyticsEvent {
    public val name: String
    public val params: Map<String, Any>
}