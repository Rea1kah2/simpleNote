import AuthenticationServices
import LocalAuthentication
import SafariServices
import SwiftUI
import UIKit
import WebKit

extension Notification.Name {
    static let almiOpenURL = Notification.Name("AlmiOpenURLNotification")
}

@main
struct AlmiCapacitorApp: App {
    var body: some Scene {
        WindowGroup {
            CapacitorWebViewContainer()
                .ignoresSafeArea()
                .onOpenURL { url in
                    NotificationCenter.default.post(name: .almiOpenURL, object: url)
                }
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

final class LocalDocumentModalController: UIViewController {
    private let targetURL: URL
    private let schemeHandler: CapacitorSchemeHandler
    private let bgColor: UIColor

    init(url: URL, schemeHandler: CapacitorSchemeHandler, backgroundColor: UIColor) {
        self.targetURL = url
        self.schemeHandler = schemeHandler
        self.bgColor = backgroundColor
        super.init(nibName: nil, bundle: nil)
    }

    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }

    override func viewDidLoad() {
        super.viewDidLoad()
        view.backgroundColor = bgColor
        navigationItem.rightBarButtonItem = UIBarButtonItem(
            title: "Tutup",
            style: .done,
            target: self,
            action: #selector(closeSelf)
        )

        let config = WKWebViewConfiguration()
        config.setURLSchemeHandler(schemeHandler, forURLScheme: "capacitor")
        let modalWebView = WKWebView(frame: .zero, configuration: config)
        modalWebView.translatesAutoresizingMaskIntoConstraints = false
        modalWebView.backgroundColor = bgColor
        modalWebView.scrollView.backgroundColor = bgColor
        view.addSubview(modalWebView)
        NSLayoutConstraint.activate([
            modalWebView.topAnchor.constraint(equalTo: view.safeAreaLayoutGuide.topAnchor),
            modalWebView.bottomAnchor.constraint(equalTo: view.bottomAnchor),
            modalWebView.leadingAnchor.constraint(equalTo: view.leadingAnchor),
            modalWebView.trailingAnchor.constraint(equalTo: view.trailingAnchor)
        ])
        modalWebView.load(URLRequest(url: targetURL))
    }

    @objc private func closeSelf() {
        dismiss(animated: true)
    }
}

final class CapacitorBridgeViewController: UIViewController, WKScriptMessageHandler, WKNavigationDelegate, WKUIDelegate, ASWebAuthenticationPresentationContextProviding {
    private var webView: WKWebView!
    private let schemeHandler = CapacitorSchemeHandler()
    private var activeAuthSession: ASWebAuthenticationSession?
    private var isLightStatusBar = false
    private var privacyShieldEnabled = false
    private var privacyBlurView: UIVisualEffectView?
    private var currentCanvasColor = UIColor(red: 248.0 / 255.0, green: 245.0 / 255.0, blue: 240.0 / 255.0, alpha: 1.0)

    override var preferredStatusBarStyle: UIStatusBarStyle {
        return isLightStatusBar ? .lightContent : .darkContent
    }

    deinit {
        NotificationCenter.default.removeObserver(self)
    }

    override func viewDidLoad() {
        super.viewDidLoad()

        view.backgroundColor = currentCanvasColor

        let config = WKWebViewConfiguration()
        config.setURLSchemeHandler(schemeHandler, forURLScheme: "capacitor")
        config.allowsInlineMediaPlayback = true

        let contentController = WKUserContentController()
        contentController.add(self, name: "almiBridge")

        let bridgeJS = """
        (function() {
          var seq = 1;
          var pending = {};
          window.__almiResolveCallback = function(id, ok, payload) {
            var entry = pending[id];
            if (!entry) return;
            delete pending[id];
            if (ok) entry.resolve(payload);
            else entry.reject(new Error((payload && payload.message) || 'Operasi dibatalkan'));
          };
          function invoke(plugin, method, params, expectReply) {
            if (!expectReply) {
              try {
                window.webkit.messageHandlers.almiBridge.postMessage(
                  Object.assign({ plugin: plugin, method: method }, params || {})
                );
              } catch (e) {}
              return Promise.resolve();
            }
            return new Promise(function(resolve, reject) {
              var id = 'cb_' + (seq++);
              pending[id] = { resolve: resolve, reject: reject };
              try {
                window.webkit.messageHandlers.almiBridge.postMessage(
                  Object.assign({ callbackId: id, plugin: plugin, method: method }, params || {})
                );
              } catch (e) {
                delete pending[id];
                reject(e);
              }
            });
          }

          window.Capacitor = {
            isNativePlatform: function() { return true; },
            getPlatform: function() { return 'ios'; },
            Plugins: {
              Haptics: {
                impact: function(opts) {
                  return invoke('Haptics', 'impact', { style: (opts && opts.style) || 'Light' }, false);
                }
              },
              StatusBar: {
                setStyle: function(opts) {
                  return invoke('StatusBar', 'setStyle', {
                    style: (opts && opts.style) || 'LIGHT',
                    backgroundColor: (opts && opts.backgroundColor) || ''
                  }, false);
                }
              },
              Auth: {
                openOAuth: function(opts) {
                  return invoke('Auth', 'openOAuth', {
                    url: (opts && opts.url) || '',
                    callbackScheme: (opts && opts.callbackScheme) || 'almi'
                  }, true);
                }
              },
              Biometrics: {
                isAvailable: function() {
                  return invoke('Biometrics', 'isAvailable', {}, true);
                },
                authenticate: function(opts) {
                  return invoke('Biometrics', 'authenticate', {
                    reason: (opts && opts.reason) || 'Buka kunci jurnal Almi'
                  }, true);
                }
              },
              AppLock: {
                setPrivacyShield: function(opts) {
                  return invoke('AppLock', 'setPrivacyShield', {
                    enabled: Boolean(opts && opts.enabled)
                  }, false);
                }
              }
            }
          };
        })();
        """
        let script = WKUserScript(source: bridgeJS, injectionTime: .atDocumentStart, forMainFrameOnly: false)
        contentController.addUserScript(script)
        config.userContentController = contentController

        webView = WKWebView(frame: .zero, configuration: config)
        webView.translatesAutoresizingMaskIntoConstraints = false
        webView.navigationDelegate = self
        webView.uiDelegate = self
        webView.isOpaque = false
        webView.backgroundColor = currentCanvasColor
        webView.scrollView.backgroundColor = currentCanvasColor
        webView.scrollView.contentInsetAdjustmentBehavior = .never
        webView.scrollView.bounces = false

        view.addSubview(webView)
        NSLayoutConstraint.activate([
            webView.topAnchor.constraint(equalTo: view.topAnchor),
            webView.bottomAnchor.constraint(equalTo: view.bottomAnchor),
            webView.leadingAnchor.constraint(equalTo: view.leadingAnchor),
            webView.trailingAnchor.constraint(equalTo: view.trailingAnchor)
        ])

        NotificationCenter.default.addObserver(
            self,
            selector: #selector(handleOpenURLNotification(_:)),
            name: .almiOpenURL,
            object: nil
        )
        NotificationCenter.default.addObserver(
            self,
            selector: #selector(handleWillResignActive),
            name: UIApplication.willResignActiveNotification,
            object: nil
        )
        NotificationCenter.default.addObserver(
            self,
            selector: #selector(handleDidBecomeActive),
            name: UIApplication.didBecomeActiveNotification,
            object: nil
        )

        if let startUrl = URL(string: "capacitor://localhost/index.html") {
            webView.load(URLRequest(url: startUrl))
        }
    }

    // MARK: - ASWebAuthenticationPresentationContextProviding
    func presentationAnchor(for session: ASWebAuthenticationSession) -> ASPresentationAnchor {
        return view.window ?? ASPresentationAnchor()
    }

    // MARK: - Deep Link & Privacy Shield Lifecycle
    @objc private func handleOpenURLNotification(_ notification: Notification) {
        guard let url = notification.object as? URL else { return }
        let payload: [String: String] = ["url": url.absoluteString]
        guard let data = try? JSONSerialization.data(withJSONObject: payload),
              let json = String(data: data, encoding: .utf8) else { return }
        let js = "window.dispatchEvent(new CustomEvent('almi:deep-link', { detail: \(json) }));"
        DispatchQueue.main.async { [weak self] in
            self?.webView?.evaluateJavaScript(js, completionHandler: nil)
        }
    }

    @objc private func handleWillResignActive() {
        guard privacyShieldEnabled, privacyBlurView == nil else { return }
        let blur = UIVisualEffectView(effect: UIBlurEffect(style: .systemMaterial))
        blur.frame = view.bounds
        blur.autoresizingMask = [.flexibleWidth, .flexibleHeight]
        view.addSubview(blur)
        privacyBlurView = blur
    }

    @objc private func handleDidBecomeActive() {
        privacyBlurView?.removeFromSuperview()
        privacyBlurView = nil
    }

    // MARK: - Bridge Callback Resolver
    private func resolveJS(callbackId: String, ok: Bool, payload: [String: Any]) {
        guard let data = try? JSONSerialization.data(withJSONObject: payload),
              let json = String(data: data, encoding: .utf8) else { return }
        let escapedId = callbackId.replacingOccurrences(of: "'", with: "\\'")
        let js = "window.__almiResolveCallback && window.__almiResolveCallback('\(escapedId)', \(ok ? "true" : "false"), \(json));"
        DispatchQueue.main.async { [weak self] in
            self?.webView?.evaluateJavaScript(js, completionHandler: nil)
        }
    }

    // MARK: - WKScriptMessageHandler
    func userContentController(_ userContentController: WKUserContentController, didReceive message: WKScriptMessage) {
        guard let body = message.body as? [String: Any],
              let plugin = body["plugin"] as? String else { return }

        let method = (body["method"] as? String) ?? ""
        let callbackId = body["callbackId"] as? String

        switch plugin {
        case "Haptics":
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

        case "StatusBar":
            let styleStr = (body["style"] as? String)?.uppercased() ?? "LIGHT"
            let bgHex = (body["backgroundColor"] as? String) ?? ""
            isLightStatusBar = (styleStr == "DARK")
            if let parsed = colorFromHex(bgHex) {
                currentCanvasColor = parsed
            } else {
                currentCanvasColor = isLightStatusBar
                    ? UIColor(red: 18.0 / 255.0, green: 17.0 / 255.0, blue: 16.0 / 255.0, alpha: 1.0)
                    : UIColor(red: 248.0 / 255.0, green: 245.0 / 255.0, blue: 240.0 / 255.0, alpha: 1.0)
            }
            view.backgroundColor = currentCanvasColor
            webView.backgroundColor = currentCanvasColor
            webView.scrollView.backgroundColor = currentCanvasColor
            setNeedsStatusBarAppearanceUpdate()

        case "AppLock":
            if method == "setPrivacyShield" {
                privacyShieldEnabled = (body["enabled"] as? Bool) ?? false
            }

        case "Auth":
            guard method == "openOAuth", let cbId = callbackId else { return }
            guard let urlStr = body["url"] as? String,
                  let authUrl = URL(string: urlStr) else {
                resolveJS(callbackId: cbId, ok: false, payload: ["message": "URL autentikasi tidak valid"])
                return
            }
            let scheme = (body["callbackScheme"] as? String) ?? "almi"
            let session = ASWebAuthenticationSession(url: authUrl, callbackURLScheme: scheme) { [weak self] callbackURL, error in
                self?.activeAuthSession = nil
                if let url = callbackURL {
                    self?.resolveJS(callbackId: cbId, ok: true, payload: ["url": url.absoluteString])
                } else {
                    let msg = error?.localizedDescription ?? "Login dibatalkan"
                    self?.resolveJS(callbackId: cbId, ok: false, payload: ["message": msg])
                }
            }
            session.presentationContextProvider = self
            session.prefersEphemeralWebBrowserSession = false
            activeAuthSession = session
            if !session.start() {
                activeAuthSession = nil
                resolveJS(callbackId: cbId, ok: false, payload: ["message": "Gagal membuka sesi autentikasi"])
            }

        case "Biometrics":
            guard let cbId = callbackId else { return }
            let context = LAContext()
            var authError: NSError?
            if method == "isAvailable" {
                let canEval = context.canEvaluatePolicy(.deviceOwnerAuthenticationWithBiometrics, error: &authError)
                let bioType: String
                switch context.biometryType {
                case .faceID: bioType = "faceId"
                case .touchID: bioType = "touchId"
                default: bioType = "none"
                }
                resolveJS(callbackId: cbId, ok: true, payload: ["available": canEval, "biometryType": bioType])
            } else if method == "authenticate" {
                let reason = (body["reason"] as? String) ?? "Buka kunci jurnal Almi"
                if context.canEvaluatePolicy(.deviceOwnerAuthenticationWithBiometrics, error: &authError) {
                    context.evaluatePolicy(.deviceOwnerAuthenticationWithBiometrics, localizedReason: reason) { [weak self] success, err in
                        if success {
                            self?.resolveJS(callbackId: cbId, ok: true, payload: ["verified": true])
                        } else {
                            self?.resolveJS(callbackId: cbId, ok: true, payload: [
                                "verified": false,
                                "message": err?.localizedDescription ?? "Autentikasi biometrik gagal"
                            ])
                        }
                    }
                } else {
                    resolveJS(callbackId: cbId, ok: true, payload: ["verified": false])
                }
            }

        default:
            break
        }
    }

    // MARK: - WKNavigationDelegate & WKUIDelegate (External links + Legal modal)
    func webView(_ webView: WKWebView, decidePolicyFor navigationAction: WKNavigationAction, decisionHandler: @escaping (WKNavigationActionPolicy) -> Void) {
        guard let url = navigationAction.request.url else {
            decisionHandler(.allow)
            return
        }
        let scheme = (url.scheme ?? "").lowercased()
        if scheme == "capacitor" || scheme == "about" || scheme == "data" {
            decisionHandler(.allow)
            return
        }
        if scheme == "http" || scheme == "https" {
            if navigationAction.navigationType == .linkActivated {
                let safari = SFSafariViewController(url: url)
                present(safari, animated: true)
                decisionHandler(.cancel)
                return
            }
        }
        decisionHandler(.allow)
    }

    func webView(_ webView: WKWebView, createWebViewWith configuration: WKWebViewConfiguration, for navigationAction: WKNavigationAction, windowFeatures: WKWindowFeatures) -> WKWebView? {
        guard let url = navigationAction.request.url else { return nil }
        let scheme = (url.scheme ?? "").lowercased()
        if scheme == "capacitor" {
            let docVC = LocalDocumentModalController(url: url, schemeHandler: schemeHandler, backgroundColor: currentCanvasColor)
            let nav = UINavigationController(rootViewController: docVC)
            present(nav, animated: true)
            return nil
        }
        if scheme == "http" || scheme == "https" {
            let safari = SFSafariViewController(url: url)
            present(safari, animated: true)
        }
        return nil
    }

    private func colorFromHex(_ hex: String) -> UIColor? {
        let cleaned = hex.trimmingCharacters(in: CharacterSet.alphanumerics.inverted)
        guard cleaned.count == 6, let intVal = UInt64(cleaned, radix: 16) else { return nil }
        let r = CGFloat((intVal & 0xFF0000) >> 16) / 255.0
        let g = CGFloat((intVal & 0x00FF00) >> 8) / 255.0
        let b = CGFloat(intVal & 0x0000FF) / 255.0
        return UIColor(red: r, green: g, blue: b, alpha: 1.0)
    }
}
