package com.example.umbrellatemplate.platform.observability.noop

import com.example.umbrellatemplate.observability.crashlytics.CrashReporter
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesBinding
import dev.zacsweers.metro.binding

@ContributesBinding(
    scope = AppScope::class,
    binding = binding<CrashReporter>(),
)
class NoOpCrashReporter : CrashReporter {

    override fun log(message: String) {}

    override fun recordException(throwable: Throwable) {}

    override fun setUserId(userId: String) {}

    override fun setCustomKey(key: String, value: String) {}
}
