package com.example.umbrellatemplate.platform.observability.firebase.crash

import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.convert
import platform.Foundation.NSError
import platform.Foundation.NSLocalizedDescriptionKey

private const val KOTLIN_STACK_TRACE_KEY = "KotlinStackTrace"
private const val KOTLIN_CAUSE_KEY = "KotlinCause"

@OptIn(ExperimentalForeignApi::class)
internal fun Throwable.toNSError(): NSError {
    val userInfo = mutableMapOf<Any?, Any?>(
        NSLocalizedDescriptionKey to (message ?: "Unknown error"),
        KOTLIN_STACK_TRACE_KEY to stackTraceToString(),
    )
    cause?.let { cause ->
        userInfo[KOTLIN_CAUSE_KEY] = cause.toString()
    }
    return NSError.errorWithDomain(
        domain = this::class.simpleName ?: "KotlinThrowable",
        code = 0.convert(),
        userInfo = userInfo,
    )
}
