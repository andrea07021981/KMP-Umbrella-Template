package com.example.umbrellatemplate.platform.observability.firebase.performance

import com.example.umbrellatemplate.observability.performance.PerformancePlatform
import com.example.umbrellatemplate.observability.performance.PlatformTrace
import com.google.firebase.perf.FirebasePerformance
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesBinding
import dev.zacsweers.metro.binding

@ContributesBinding(
    scope = AppScope::class,
    binding = binding<PerformancePlatform>(),
)
class FirebasePerformancePlatform(
    private val performance: FirebasePerformance,
) : PerformancePlatform {

    override fun startTrace(name: String): PlatformTrace {
        val trace = performance.newTrace(name)
        trace.start()
        return FirebasePlatformTrace(trace)
    }
}

class FirebasePlatformTrace(
    private val trace: com.google.firebase.perf.metrics.Trace,
) : PlatformTrace {

    override fun putAttribute(key: String, value: String) {
        trace.putAttribute(key, value)
    }

    override fun stop() {
        trace.stop()
    }
}
