package com.example.umbrellatemplate.observability.crashlytics

import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesBinding
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.binding

@Inject
@ContributesBinding(
    scope = AppScope::class,
    binding = binding<CrashReporter>()
)
class DefaultCrashReporter(
    private val platform: CrashPlatform
) : CrashReporter {

    override fun log(message: String) {
        platform.log(message)
    }

    override fun recordException(throwable: Throwable) {
        platform.recordException(throwable)
    }

    override fun setUserId(userId: String) {
        platform.setUserId(userId)
    }

    override fun setCustomKey(key: String, value: String) {
        platform.setCustomKey(key, value)
    }
}