package com.example.umbrellatemplate.platform.observability.noop

import com.example.umbrellatemplate.observability.analytics.AnalyticsEvent
import com.example.umbrellatemplate.observability.analytics.AnalyticsLogger
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesBinding
import dev.zacsweers.metro.binding

@ContributesBinding(
    scope = AppScope::class,
    binding = binding<AnalyticsLogger>(),
)
class NoOpAnalyticsLogger : AnalyticsLogger {

    override fun track(event: AnalyticsEvent) {}
}
