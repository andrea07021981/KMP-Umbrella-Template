package com.example.umbrellatemplate.observability.di

import com.example.umbrellatemplate.observability.analytics.AnalyticsLogger
import com.example.umbrellatemplate.observability.breadcrumbs.BreadcrumbLogger
import com.example.umbrellatemplate.observability.crashlytics.CrashReporter
import com.example.umbrellatemplate.observability.performance.PerformanceTracer
import com.example.umbrellatemplate.observability.remoteconfig.RemoteConfig

/**
 * Cross-platform DI graph surface for observability. Extended by `BaseDependencyGraph` in
 * `shared:di`; platform graphs implement `BaseDependencyGraph`.
 */
public interface ObservabilityGraph {
    public val analyticsLogger: AnalyticsLogger
    public val breadcrumbLogger: BreadcrumbLogger
    public val crashReporter: CrashReporter
    public val performanceTracer: PerformanceTracer
    public val remoteConfig: RemoteConfig
}
