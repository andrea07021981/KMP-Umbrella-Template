package com.example.umbrellatemplate.shared.di

import com.example.umbrellatemplate.observability.di.ObservabilityGraph
import dev.zacsweers.metro.createGraphFactory

object NonMobileDependencyGraphFactory {

    fun createGraph(): BaseDependencyGraph =
        createGraphFactory<NonMobileDependencyGraph.Factory>().create()
}
