package com.example.umbrellatemplate.observability.analytics

import kotlin.test.Test
import kotlin.test.assertEquals

class AnalyticsEventTest {

    @Test
    fun testAnalyticsEventImplementation() {
        val event = object : AnalyticsEvent {
            override val name: String = "test_event"
            override val params: Map<String, Any> = mapOf("key" to "value")
        }

        assertEquals("test_event", event.name)
        assertEquals("value", event.params["key"])
    }
}
