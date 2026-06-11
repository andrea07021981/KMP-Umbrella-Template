package com.example.umbrellatemplate

import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import com.example.umbrellatemplate.shared.di.BaseDependencyGraph
import com.example.umbrellatemplate.shared.di.NonMobileDependencyGraphFactory

val desktopObservabilityGraph: BaseDependencyGraph by lazy(LazyThreadSafetyMode.PUBLICATION) {
    NonMobileDependencyGraphFactory.createGraph()
}

fun main() = application {
    val graph = desktopObservabilityGraph

    Window(
        onCloseRequest = ::exitApplication,
        title = "UmbrellaTemplate",
    ) {
        App(
            onTrackSampleEvent = {
                graph.analyticsLogger.track(SampleAnalyticsEvent)
            },
        )
    }
}
