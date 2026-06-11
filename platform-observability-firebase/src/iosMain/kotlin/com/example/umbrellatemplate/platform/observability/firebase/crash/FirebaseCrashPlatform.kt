package com.example.umbrellatemplate.platform.observability.firebase.crash

import com.example.umbrellatemplate.core.foundation.util.Release
import com.example.umbrellatemplate.observability.crashlytics.CrashPlatform
import kotlinx.cinterop.ExperimentalForeignApi
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesBinding
import dev.zacsweers.metro.binding
import swiftPMImport.UmbrellaTemplate.platform.observability.firebase.FIRCrashlytics

@Release
@ContributesBinding(
    scope = AppScope::class,
    binding = binding<CrashPlatform>(),
)
class FirebaseCrashPlatform : CrashPlatform {

    @OptIn(ExperimentalForeignApi::class)
    private val crashlytics = FIRCrashlytics.crashlytics()

    @OptIn(ExperimentalForeignApi::class)
    override fun log(message: String) {
        crashlytics.log(message)
    }

    @OptIn(ExperimentalForeignApi::class)
    override fun recordException(throwable: Throwable) {
        crashlytics.recordError(throwable.toNSError())
    }

    @OptIn(ExperimentalForeignApi::class)
    override fun setUserId(userId: String) {
        crashlytics.setUserID(userId)
    }

    @OptIn(ExperimentalForeignApi::class)
    override fun setCustomKey(key: String, value: String) {
        crashlytics.setCustomValue(value, key)
    }
}
