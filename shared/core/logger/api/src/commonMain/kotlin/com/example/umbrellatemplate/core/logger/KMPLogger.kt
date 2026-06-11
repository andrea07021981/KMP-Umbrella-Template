package com.example.umbrellatemplate.core.logger

public interface KMPLogger {
    public fun debug(
        message: String,
        error: Throwable? = null,
    )

    public fun debug(
        error: Throwable? = null,
        lazyMessage: () -> String,
    )

    public fun info(
        message: String,
        error: Throwable? = null,
    )

    public fun info(
        error: Throwable? = null,
        lazyMessage: () -> String,
    )

    public fun warn(
        message: String,
        error: Throwable? = null,
    )

    public fun warn(
        error: Throwable? = null,
        lazyMessage: () -> String,
    )

    public fun error(
        message: String,
        error: Throwable? = null,
    )

    public fun error(
        error: Throwable? = null,
        lazyMessage: () -> String,
    )

    public fun assert(
        message: String,
        error: Throwable? = null,
    )

    public fun assert(
        error: Throwable? = null,
        lazyMessage: () -> String,
    )

    public fun withTag(tag: String): KMPLogger

    public enum class Severity {
        Debug,
        Info,
        Warn,
        Error,
        Assert,
    }

    public companion object
}
