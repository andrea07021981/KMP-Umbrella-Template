package com.example.umbrellatemplate

import com.example.umbrellatemplate.observability.analytics.AnalyticsEvent

/** Shared sample event for the template demo (Android, desktop, web, iOS). */
object SampleAnalyticsEvent : AnalyticsEvent {
    override val name: String = "test_event"

    override val params: Map<String, Any> =
        mapOf(
            "screen" to "App",
            "action" to "tap",
            "param1" to "value1",
            "param2" to 123,
            "param3" to true,
        )
}
