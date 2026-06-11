import SwiftUI

@main
struct iOSApp: App {
    init() {
        ShareLayerDependency.initialize()
    }

    var body: some Scene {
        WindowGroup {
            ContentView()
        }
    }
}
