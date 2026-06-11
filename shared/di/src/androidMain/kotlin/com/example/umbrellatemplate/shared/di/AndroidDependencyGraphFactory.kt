package com.example.umbrellatemplate.shared.di

import com.example.umbrellatemplate.observability.di.ObservabilityGraph
import dev.zacsweers.metro.createGraphFactory

object AndroidDependencyGraphFactory {

    fun createGraph(): BaseDependencyGraph =
        createGraphFactory<AndroidDependencyGraph.Factory>().create()
}
