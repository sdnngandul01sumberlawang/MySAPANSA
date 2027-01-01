import SwiftUI
import WebKit

let home = URL(string: "https://mysapansa.blogspot.com/")!
let releases = URL(string: "https://github.com/sdnngandul01sumberlawang/MySAPANSA/releases")!

@main
struct MySAPANSAApp: App {
    var body: some Scene { WindowGroup { ContentView() } }
}

struct ContentView: View {
    @State private var splash = true
    var body: some View {
        ZStack {
            Color.black.ignoresSafeArea()
            Web()
            if splash {
                ZStack {
                    Color.black.ignoresSafeArea()
                    if let image = UIImage(named: "splash.png") {
                        Image(uiImage: image).resizable().scaledToFit().padding(36)
                    }
                }.transition(.opacity)
            }
        }
        .onAppear {
            DispatchQueue.main.asyncAfter(deadline: .now() + 2.5) {
                withAnimation(.easeInOut(duration: 0.7)) { splash = false }
            }
        }
    }
}

// Tarik halaman ke bawah untuk refresh; geser dari tepi untuk kembali.
struct Web: UIViewRepresentable {
    func makeCoordinator() -> Coordinator { Coordinator() }
    func makeUIView(context: Context) -> WKWebView {
        let config = WKWebViewConfiguration()
        config.allowsInlineMediaPlayback = true
        config.mediaTypesRequiringUserActionForPlayback = []
        let web = WKWebView(frame: .zero, configuration: config)
        web.allowsBackForwardNavigationGestures = true
        web.uiDelegate = context.coordinator
        let refresh = UIRefreshControl()
        refresh.addTarget(context.coordinator, action: #selector(Coordinator.reload(_:)), for: .valueChanged)
        web.scrollView.refreshControl = refresh
        context.coordinator.web = web
        web.load(URLRequest(url: home))
        return web
    }
    func updateUIView(_ view: WKWebView, context: Context) {}

    final class Coordinator: NSObject, WKUIDelegate {
        weak var web: WKWebView?
        @objc func reload(_ control: UIRefreshControl) {
            if web?.url == nil { web?.load(URLRequest(url: home)) } else { web?.reload() }
            control.endRefreshing()
        }
        func webView(_ webView: WKWebView, createWebViewWith configuration: WKWebViewConfiguration,
                     for action: WKNavigationAction, windowFeatures: WKWindowFeatures) -> WKWebView? {
            if action.targetFrame == nil { webView.load(action.request) }
            return nil
        }
    }
}
