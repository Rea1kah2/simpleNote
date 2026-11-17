import SwiftUI
import UIKit
import WebKit

@main
struct AlmiCapacitorApp: App {
    var body: some Scene {
        WindowGroup {
            CapacitorWebViewContainer()
                .ignoresSafeArea()
                .preferredColorScheme(.light)
        }
    }
}

struct CapacitorWebViewContainer: UIViewControllerRepresentable {
    func makeUIViewController(context: Context) -> CapacitorBridgeViewController {
        return CapacitorBridgeViewController()
    }

    func updateUIViewController(_ uiViewController: CapacitorBridgeViewController, context: Context) {}
}

final class CapacitorSchemeHandler: NSObject, WKURLSchemeHandler {
    func webView(_ webView: WKWebView, start urlSchemeTask: WKURLSchemeTask) {
        guard let requestUrl = urlSchemeTask.request.url else {
            urlSchemeTask.didFailWithError(URLError(.badURL))
            return
        }

        var relativePath = requestUrl.path
        if relativePath.isEmpty || relativePath == "/" {
            relativePath = "/index.html"
        }
        let cleanName = String(relativePath.dropFirst())

        guard let wwwRoot = Bundle.main.resourceURL?.appendingPathComponent("www"),
              let fileData = try? Data(contentsOf: wwwRoot.appendingPathComponent(cleanName)) else {
            urlSchemeTask.didFailWithError(URLError(.fileDoesNotExist))
            return
        }

        let ext = (cleanName as NSString).pathExtension.lowercased()
        let mimeType: String
        switch ext {
        case "html": mimeType = "text/html; charset=utf-8"
        case "js": mimeType = "application/javascript; charset=utf-8"
        case "css": mimeType = "text/css; charset=utf-8"
        case "json": mimeType = "application/json; charset=utf-8"
        case "svg": mimeType = "image/svg+xml"
        case "png": mimeType = "image/png"
        default: mimeType = "application/octet-stream"
        }

        let headers: [String: String] = [
            "Content-Type": mimeType,
            "Content-Length": "\(fileData.count)",
            "Access-Control-Allow-Origin": "*",
            "Cache-Control": "no-cache"
        ]

        if let response = HTTPURLResponse(
            url: requestUrl,
            statusCode: 200,
            httpVersion: "HTTP/1.1",
            headerFields: headers
        ) {
            urlSchemeTask.didReceive(response)
            urlSchemeTask.didReceive(fileData)
            urlSchemeTask.didFinish()
        } else {
            urlSchemeTask.didFailWithError(URLError(.cannotParseResponse))
        }
    }

    func webView(_ webView: WKWebView, stop urlSchemeTask: WKURLSchemeTask) {}
}

final class CapacitorBridgeViewController: UIViewController, WKScriptMessageHandler, WKNavigationDelegate {
    private var webView: WKWebView!
    private let schemeHandler = CapacitorSchemeHandler()

    override var preferredStatusBarStyle: UIStatusBarStyle {
        return .darkContent
    }

    override func viewDidLoad() {
        super.viewDidLoad()

        let paperColor = UIColor(red: 248.0 / 255.0, green: 245.0 / 255.0, blue: 240.0 / 255.0, alpha: 1.0)
        view.backgroundColor = paperColor

        let config = WKWebViewConfiguration()
        config.setURLSchemeHandler(schemeHandler, forURLScheme: "capacitor")
        config.allowsInlineMediaPlayback = true

        let contentController = WKUserContentController()
        contentController.add(self, name: "almiBridge")

        let bridgeJS = """
        window.Capacitor = {
          isNativePlatform: function() { return true; },
          getPlatform: function() { return 'ios'; },
          Plugins: {
            Haptics: {
              impact: function(opts) {
                try {
                  window.webkit.messageHandlers.almiBridge.postMessage({
                    plugin: 'Haptics',
                    method: 'impact',
                    style: (opts && opts.style) || 'Light'
                  });
                } catch (e) {}
                return Promise.resolve();
              }
            },
            StatusBar: {
              setStyle: function(opts) {
                try {
                  window.webkit.messageHandlers.almiBridge.postMessage({
                    plugin: 'StatusBar',
                    method: 'setStyle',
                    style: (opts && opts.style) || 'LIGHT'
                  });
                } catch (e) {}
                return Promise.resolve();
              }
            }
          }
        };
        """
        let script = WKUserScript(source: bridgeJS, injectionTime: .atDocumentStart, forMainFrameOnly: false)
        contentController.addUserScript(script)
        config.userContentController = contentController

        webView = WKWebView(frame: .zero, configuration: config)
        webView.translatesAutoresizingMaskIntoConstraints = false
        webView.navigationDelegate = self
        webView.isOpaque = false
        webView.backgroundColor = paperColor
        webView.scrollView.backgroundColor = paperColor
        webView.scrollView.contentInsetAdjustmentBehavior = .never
        webView.scrollView.bounces = false

        view.addSubview(webView)
        NSLayoutConstraint.activate([
            webView.topAnchor.constraint(equalTo: view.topAnchor),
            webView.bottomAnchor.constraint(equalTo: view.bottomAnchor),
            webView.leadingAnchor.constraint(equalTo: view.leadingAnchor),
            webView.trailingAnchor.constraint(equalTo: view.trailingAnchor)
        ])

        if let startUrl = URL(string: "capacitor://localhost/index.html") {
            webView.load(URLRequest(url: startUrl))
        }
    }

    func userContentController(_ userContentController: WKUserContentController, didReceive message: WKScriptMessage) {
        guard let body = message.body as? [String: Any],
              let plugin = body["plugin"] as? String else { return }

        if plugin == "Haptics" {
            let styleStr = (body["style"] as? String)?.lowercased() ?? "light"
            let feedbackStyle: UIImpactFeedbackGenerator.FeedbackStyle
            switch styleStr {
            case "heavy": feedbackStyle = .heavy
            case "medium": feedbackStyle = .medium
            default: feedbackStyle = .light
            }
            let generator = UIImpactFeedbackGenerator(style: feedbackStyle)
            generator.prepare()
            generator.impactOccurred()
        } else if plugin == "StatusBar" {
            setNeedsStatusBarAppearanceUpdate()
        }
    }
}
