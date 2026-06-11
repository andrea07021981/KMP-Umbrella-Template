package com.example.umbrellatemplate.platform.observability.firebase.di

import com.example.umbrellatemplate.core.foundation.util.Debug
import com.example.umbrellatemplate.core.foundation.util.Release
import com.example.umbrellatemplate.core.foundation.util.isDebug
import com.example.umbrellatemplate.observability.crashlytics.CrashPlatform
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.BindingContainer
import dev.zacsweers.metro.ContributesTo
import dev.zacsweers.metro.Provides

/**
 * Selects debug vs release [CrashPlatform] bindings contributed with [@Debug] / [@Release].
 * Facade types ([DefaultAnalyticsLogger], etc.) are contributed from `observability:impl`.
 */
@ContributesTo(AppScope::class)
@BindingContainer
object FirebaseObservabilityBindings {

    @Provides
    fun provideCrashPlatform(
        @Debug debugVersion: CrashPlatform,
        @Release releaseVersion: CrashPlatform,
    ): CrashPlatform = if (isDebug) debugVersion else releaseVersion
}
