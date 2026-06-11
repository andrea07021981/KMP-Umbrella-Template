package com.example.umbrellatemplate.shared.di

import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.DependencyGraph

@DependencyGraph(scope = AppScope::class)
interface NonMobileDependencyGraph : BaseDependencyGraph {

    @DependencyGraph.Factory
    fun interface Factory {

        fun create(): NonMobileDependencyGraph
    }
}
