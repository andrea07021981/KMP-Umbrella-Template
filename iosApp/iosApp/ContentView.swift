import SwiftUI
import SharedUmbrella

class TestSample: AnalyticsEvent {
    let params: [String: Any] = [
        "screen": "ContentView",
        "action": "tap",
        "timestamp": Date().timeIntervalSince1970,
        "value": 1,
    ]

    var name: String = "test_event"
}

struct ContentView: View {
    @State private var showContent = false

    var body: some View {
        VStack {
            Button("Click me!") {
                withAnimation {
                    showContent.toggle()
                }
                ShareLayerDependency.shared.analyticsLogger.track(event: TestSample())
            }

            if showContent {
                VStack(spacing: 16) {
                    Image(systemName: "swift")
                        .font(.system(size: 200))
                        .foregroundColor(.accentColor)
                    Text("SwiftUI: KMP observability graph ready")
                }
                .transition(.move(edge: .top).combined(with: .opacity))
            }
        }
        .frame(maxWidth: .infinity, maxHeight: .infinity, alignment: .top)
        .padding()
    }
}

struct ContentView_Previews: PreviewProvider {
    static var previews: some View {
        ContentView()
    }
}
