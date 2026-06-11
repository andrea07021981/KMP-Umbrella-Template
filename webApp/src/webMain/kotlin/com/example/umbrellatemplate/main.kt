package com.example.umbrellatemplate

import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.window.ComposeViewport
import com.example.umbrellatemplate.shared.di.BaseDependencyGraph
import com.example.umbrellatemplate.shared.di.NonMobileDependencyGraphFactory

private val webObservabilityGraph: BaseDependencyGraph by lazy(LazyThreadSafetyMode.PUBLICATION) {
    NonMobileDependencyGraphFactory.createGraph()
}

@OptIn(ExperimentalComposeUiApi::class)
fun main() {
    val graph = webObservabilityGraph
    ComposeViewport {
        App(
            onTrackSampleEvent = {
                graph.analyticsLogger.track(SampleAnalyticsEvent)
            },
        )
    }
}
