package com.example.umbrellatemplate.observability

import com.example.umbrellatemplate.observability.analytics.AnalyticsLogger
import com.example.umbrellatemplate.observability.analytics.AnalyticsEvent
import com.example.umbrellatemplate.observability.breadcrumbs.BreadcrumbLogger
import com.example.umbrellatemplate.observability.breadcrumbs.Breadcrumb
import com.example.umbrellatemplate.observability.crashlytics.CrashReporter
import com.example.umbrellatemplate.observability.performance.PerformanceTracer
import com.example.umbrellatemplate.observability.remoteconfig.RemoteConfig
import kotlin.test.Test
import kotlin.test.assertNotNull

class ObservabilityApiSanityTest {

    @Test
    fun verifyInterfacesExist() {
        // This test ensures that the interfaces are correctly defined and accessible.
        // It's a basic sanity check for the API module.
        
        val analyticsLogger = object : AnalyticsLogger {
            override fun track(event: AnalyticsEvent) {}
        }
        assertNotNull(analyticsLogger)

        val breadcrumbLogger = object : BreadcrumbLogger {
            override fun leaveBreadcrumb(breadcrumb: Breadcrumb) {}
        }
        assertNotNull(breadcrumbLogger)

        val crashReporter = object : CrashReporter {
            override fun recordException(throwable: Throwable) {}
            override fun log(message: String) {}
            override fun setUserId(userId: String) {}
            override fun setCustomKey(key: String, value: String) {}
        }
        assertNotNull(crashReporter)

        val performanceTracer = object : PerformanceTracer {
            override fun startTrace(name: String): com.example.umbrellatemplate.observability.performance.PerformanceTrace {
                return object : com.example.umbrellatemplate.observability.performance.PerformanceTrace {
                    override fun putAttribute(key: String, value: String) {}
                    override fun stop() {}
                }
            }
        }
        assertNotNull(performanceTracer)

        val remoteConfig = object : RemoteConfig {
            override suspend fun fetchAndActivate() {}
            override fun getString(key: String): String = ""
            override fun getBoolean(key: String): Boolean = false
            override fun getLong(key: String): Long = 0L
        }
        assertNotNull(remoteConfig)
    }
}
