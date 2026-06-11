package com.example.umbrellatemplate.core.logger

import co.touchlab.kermit.Logger
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesBinding
import dev.zacsweers.metro.SingleIn
import dev.zacsweers.metro.binding

@SingleIn(AppScope::class)
@ContributesBinding(
    scope = AppScope::class,
    binding = binding<KMPLogger>(),
)
class DefaultKMPLogger(
    private val logger: Logger,
) : KMPLogger {
    override fun debug(
        message: String,
        error: Throwable?,
    ) {
        logger.d(throwable = error) { message }
    }

    override fun debug(
        error: Throwable?,
        lazyMessage: () -> String,
    ) {
        logger.d(throwable = error, message = lazyMessage)
    }

    override fun info(
        message: String,
        error: Throwable?,
    ) {
        logger.i(throwable = error) { message }
    }

    override fun info(
        error: Throwable?,
        lazyMessage: () -> String,
    ) {
        logger.i(throwable = error, message = lazyMessage)
    }

    override fun warn(
        message: String,
        error: Throwable?,
    ) {
        logger.w(throwable = error) { message }
    }

    override fun warn(
        error: Throwable?,
        lazyMessage: () -> String,
    ) {
        logger.w(throwable = error, message = lazyMessage)
    }

    override fun error(
        message: String,
        error: Throwable?,
    ) {
        logger.e(throwable = error) { message }
    }

    override fun error(
        error: Throwable?,
        lazyMessage: () -> String,
    ) {
        logger.e(throwable = error, message = lazyMessage)
    }

    override fun assert(
        message: String,
        error: Throwable?,
    ) {
        logger.a(throwable = error) { message }
    }

    override fun assert(
        error: Throwable?,
        lazyMessage: () -> String,
    ) {
        logger.a(throwable = error, message = lazyMessage)
    }

    override fun withTag(tag: String): KMPLogger = DefaultKMPLogger(logger.withTag(tag))
}
