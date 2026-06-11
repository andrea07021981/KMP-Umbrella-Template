package com.example.umbrellatemplate.platform.observability.firebase.performance

import com.example.umbrellatemplate.observability.performance.PerformancePlatform
import com.example.umbrellatemplate.observability.performance.PlatformTrace
import kotlinx.cinterop.ExperimentalForeignApi
import swiftPMImport.UmbrellaTemplate.platform.observability.firebase.FIRPerformance
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesBinding
import dev.zacsweers.metro.binding
import swiftPMImport.UmbrellaTemplate.platform.observability.firebase.FIRTrace

@ContributesBinding(
    scope = AppScope::class,
    binding = binding<PerformancePlatform>(),
)
class FirebasePerformancePlatform : PerformancePlatform {

    @OptIn(ExperimentalForeignApi::class)
    override fun startTrace(name: String): PlatformTrace {
        val trace = FIRPerformance.startTraceWithName(name)!!
        return IosPlatformTrace(trace)
    }
}

class IosPlatformTrace @OptIn(ExperimentalForeignApi::class) constructor(
    private val trace: FIRTrace,
) : PlatformTrace {

    @OptIn(ExperimentalForeignApi::class)
    override fun putAttribute(key: String, value: String) {
        trace.setValue(value, key)
    }

    @OptIn(ExperimentalForeignApi::class)
    override fun stop() {
        trace.stop()
    }
}
