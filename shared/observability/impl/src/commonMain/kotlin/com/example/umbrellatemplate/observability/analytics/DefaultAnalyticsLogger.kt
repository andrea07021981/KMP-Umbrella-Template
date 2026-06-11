package com.example.umbrellatemplate.observability.analytics

import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesBinding
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.binding

@Inject
@ContributesBinding(
    scope = AppScope::class,
    binding = binding<AnalyticsLogger>()
)
class DefaultAnalyticsLogger(
    private val platform: AnalyticsPlatform
) : AnalyticsLogger {

    override fun track(
        event: AnalyticsEvent
    ) {

        platform.logEvent(
            event.name,
            event.params
        )
    }
}