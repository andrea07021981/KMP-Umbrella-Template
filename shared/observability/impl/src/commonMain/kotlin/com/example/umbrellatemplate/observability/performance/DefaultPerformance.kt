package com.example.umbrellatemplate.observability.performance

import com.example.umbrellatemplate.observability.breadcrumbs.BreadcrumbLogger
import com.example.umbrellatemplate.observability.breadcrumbs.BreadcrumbPlatform
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesBinding
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.binding

@Inject
@ContributesBinding(
    scope = AppScope::class,
    binding = binding<PerformanceTracer>()
)
class DefaultPerformanceTracer(
    private val platform: PerformancePlatform
) : PerformanceTracer {

    override fun startTrace(
        name: String
    ): PerformanceTrace {
        val trace = platform.startTrace(name)

        return object : PerformanceTrace {

            override fun putAttribute(
                key: String,
                value: String
            ) {
                trace.putAttribute(key, value)
            }

            override fun stop() {
                trace.stop()
            }
        }
    }
}