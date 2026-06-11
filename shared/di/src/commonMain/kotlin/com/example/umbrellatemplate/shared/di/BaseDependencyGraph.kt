package com.example.umbrellatemplate.shared.di

import com.example.umbrellatemplate.core.logger.KMPLogger
import com.example.umbrellatemplate.observability.di.ObservabilityGraph

/**
 * Mandatory app dependencies on every platform: observability plus shared core (logger, etc.).
 * Platform graphs ([AndroidDependencyGraph], [IosDependencyGraph], [NonMobileDependencyGraph])
 * implement this interface.
 */
public interface BaseDependencyGraph : ObservabilityGraph {
    public val kmpLogger: KMPLogger
}
