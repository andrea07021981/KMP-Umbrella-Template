package com.example.umbrellatemplate.observability.crashlytics

import kotlin.test.Test
import kotlin.test.assertEquals

class CrashReporterTest {

    @Test
    fun testCrashReporterImplementation() {
        var loggedMessage = ""
        var recordedException: Throwable? = null
        var userIdSet = ""
        val customKeys = mutableMapOf<String, String>()

        val reporter = object : CrashReporter {
            override fun log(message: String) { loggedMessage = message }
            override fun recordException(throwable: Throwable) { recordedException = throwable }
            override fun setUserId(userId: String) { userIdSet = userId }
            override fun setCustomKey(key: String, value: String) { customKeys[key] = value }
        }

        reporter.log("test message")
        reporter.recordException(RuntimeException("test"))
        reporter.setUserId("user123")
        reporter.setCustomKey("key1", "value1")

        assertEquals("test message", loggedMessage)
        assertEquals("test", recordedException?.message)
        assertEquals("user123", userIdSet)
        assertEquals("value1", customKeys["key1"])
    }
}
