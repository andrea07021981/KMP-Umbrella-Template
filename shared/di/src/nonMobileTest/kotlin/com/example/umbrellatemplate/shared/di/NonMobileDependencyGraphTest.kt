package com.example.umbrellatemplate.shared.di

import com.example.umbrellatemplate.observability.analytics.AnalyticsEvent
import kotlin.test.Test
import kotlin.test.assertNotNull

class NonMobileDependencyGraphTest {

    @Test
    fun createGraph_providesObservabilityAndLogger() {
        val graph =
            NonMobileDependencyGraphFactory.createGraph() as BaseDependencyGraph

        assertNotNull(graph.analyticsLogger)
        assertNotNull(graph.breadcrumbLogger)
        assertNotNull(graph.crashReporter)
        assertNotNull(graph.performanceTracer)
        assertNotNull(graph.remoteConfig)
        assertNotNull(graph.kmpLogger)
    }

    @Test
    fun analyticsLogger_track_noopDoesNotThrow() {
        val graph = NonMobileDependencyGraphFactory.createGraph()
        graph.analyticsLogger.track(
            object : AnalyticsEvent {
                override val name: String = "test_event"
                override val params: Map<String, Any> = emptyMap()
            },
        )
    }
}
