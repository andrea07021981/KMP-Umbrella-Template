package com.example.umbrellatemplate.shared.di

import dev.zacsweers.metro.createGraphFactory

/**
 * Stable entry for Swift: `IosAppDependencyGraphFactory.shared.createGraph()`.
 *
 * Named distinctly from Metro's `IosDependencyGraph.Factory`, which exports to Swift as
 * the `IosDependencyGraphFactory` protocol — using the same name for this [object] would
 * shadow `.shared` on the singleton class.
 *
 * Re-exported via `SharedUmbrella` when using the iOS framework from [shared:umbrella].
 */
object IosAppDependencyGraphFactory {

    fun createGraph(): BaseDependencyGraph =
        createGraphFactory<IosDependencyGraph.Factory>().create()
}
