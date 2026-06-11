//
//  ShareLayerDependency.swift
//  iosApp
//
//  Created by Andrea Franco on 2026-05-19.
//

import SharedUmbrella
import Foundation

public struct ShareLayerDependency {

    public static nonisolated(unsafe) var instance: Self?

    public static var shared: Self {
        guard let instance else {
            fatalError("Initialize ShareLayerDependency before use (call initialize() from iOSApp)")
        }
        return instance
    }

    private let graph: any BaseDependencyGraph

    public var analyticsLogger: any AnalyticsLogger {
        graph.analyticsLogger
    }

    public var kmpLogger: any KMPLogger {
        graph.kmpLogger
    }

    public static func initialize() {
        instance = Self(graph: IosAppDependencyGraphFactory.shared.createGraph())
    }

    private init(graph: any BaseDependencyGraph) {
        self.graph = graph
    }
}
