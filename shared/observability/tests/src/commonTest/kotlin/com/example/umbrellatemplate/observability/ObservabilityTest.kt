package com.example.umbrellatemplate.observability

import com.example.umbrellatemplate.observability.analytics.AnalyticsEvent
import kotlin.test.Test
import kotlin.test.assertEquals

/**
 * Lightweight API contract tests. Metro graph smoke tests live in `shared:di`
 * ([NonMobileDependencyGraphTest]).
 */
class ObservabilityTest {

    @Test
    fun analyticsEvent_contract() {
        val event =
            object : AnalyticsEvent {
                override val name: String = "screen_view"
                override val params: Map<String, Any> = mapOf("screen" to "home")
            }

        assertEquals("screen_view", event.name)
        assertEquals("home", event.params["screen"])
    }
}
