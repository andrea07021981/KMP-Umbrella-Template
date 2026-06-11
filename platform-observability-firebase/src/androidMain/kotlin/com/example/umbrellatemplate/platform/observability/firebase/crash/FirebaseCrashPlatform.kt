package com.example.umbrellatemplate.platform.observability.firebase.crash

import com.example.umbrellatemplate.core.foundation.util.Release
import com.example.umbrellatemplate.observability.crashlytics.CrashPlatform
import com.google.firebase.crashlytics.FirebaseCrashlytics
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesBinding
import dev.zacsweers.metro.binding

@Release
@ContributesBinding(
    scope = AppScope::class,
    binding = binding<CrashPlatform>(),
)
class FirebaseCrashPlatform(
    private val crashlytics: FirebaseCrashlytics,
) : CrashPlatform {

    override fun log(message: String) {
        crashlytics.log(message)
    }

    override fun recordException(throwable: Throwable) {
        crashlytics.recordException(throwable)
    }

    override fun setUserId(userId: String) {
        crashlytics.setUserId(userId)
    }

    override fun setCustomKey(key: String, value: String) {
        crashlytics.setCustomKey(key, value)
    }
}
