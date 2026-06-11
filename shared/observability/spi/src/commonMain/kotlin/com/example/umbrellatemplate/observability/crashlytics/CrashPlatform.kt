package com.example.umbrellatemplate.observability.crashlytics

public interface CrashPlatform {

    public fun log(message: String)

    public fun recordException(
        throwable: Throwable
    )

    public fun setUserId(
        userId: String
    )

    public fun setCustomKey(
        key: String,
        value: String
    )
}