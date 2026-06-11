package com.example.umbrellatemplate.core.logger.di

import co.touchlab.kermit.Logger
import co.touchlab.kermit.Severity
import co.touchlab.kermit.mutableLoggerConfigInit
import co.touchlab.kermit.platformLogWriter
import com.example.umbrellatemplate.core.foundation.util.isDebug
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.BindingContainer
import dev.zacsweers.metro.ContributesTo
import dev.zacsweers.metro.Provides

@ContributesTo(AppScope::class)
@BindingContainer
object LoggerBindings {

    @Provides
    fun provideKermitLogger(): Logger = Logger(
        tag = "UmbrellaTemplate",
        config = mutableLoggerConfigInit(
            platformLogWriter(),
            minSeverity = if (isDebug) Severity.Debug else Severity.Error,
        ),
    )
}
