package com.example.umbrellatemplate.platform.observability.noop

import com.example.umbrellatemplate.observability.performance.PerformanceTrace
import com.example.umbrellatemplate.observability.performance.PerformanceTracer
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesBinding
import dev.zacsweers.metro.binding

@ContributesBinding(
    scope = AppScope::class,
    binding = binding<PerformanceTracer>(),
)
class NoOpPerformanceTracer : PerformanceTracer {

    override fun startTrace(name: String): PerformanceTrace = NoOpPerformanceTrace
}

private object NoOpPerformanceTrace : PerformanceTrace {

    override fun putAttribute(key: String, value: String) {}

    override fun stop() {}
}
