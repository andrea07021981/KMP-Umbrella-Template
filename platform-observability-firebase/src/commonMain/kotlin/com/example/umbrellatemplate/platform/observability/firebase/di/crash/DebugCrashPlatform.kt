package com.example.umbrellatemplate.platform.observability.firebase.di.crash

import com.example.umbrellatemplate.core.foundation.util.Debug
import com.example.umbrellatemplate.core.logger.KMPLogger
import com.example.umbrellatemplate.observability.crashlytics.CrashPlatform
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesBinding
import dev.zacsweers.metro.binding

@Debug
@ContributesBinding(
    scope = AppScope::class,
    binding = binding<CrashPlatform>(),
)
class DebugCrashPlatform(
    logger: KMPLogger,
) : CrashPlatform {
    private val log = logger.withTag("DebugCrashPlatform")

    override fun log(message: String) {
        log.info(message = message)
    }

    override fun recordException(throwable: Throwable) {
        log.error(message = "Recorded exception", error = throwable)
    }

    override fun setUserId(userId: String) {
        log.info(message = "Set user ID: $userId")
    }

    override fun setCustomKey(key: String, value: String) {
        log.info(message = "Set custom key: $key = $value")
    }
}
