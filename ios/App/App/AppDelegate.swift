import UIKit
import WebKit
import Capacitor

@UIApplicationMain
class AppDelegate: UIResponder, UIApplicationDelegate, WKHTTPCookieStoreObserver, WKNavigationDelegate {

    var window: UIWindow?
    private let siteHost = "cars46.in"
    private let siteURL = URL(string: "https://cars46.in/")!
    private let cookieDefaultsKey = "cars46_saved_cookies_v1"
    private var enhanced = false

    // Shows ONLY the compact bottom bar (.c46-footer-bottom: Copyright + quick links)
    // and hides the large footer sections (.c46-footer-cta, .c46-footer-main) while keeping .c46-app-bottom-nav
    private let appEnhanceJS = """
    (function(){
      var STYLE_ID='c46-app-style';
      function injectStyle(){
        var s=document.getElementById(STYLE_ID);
        if(!s){s=document.createElement('style');s.id=STYLE_ID;(document.head||document.documentElement).appendChild(s);}
        s.textContent='.c46-footer-cta,.c46-footer-main,#footer,.site-footer{display:none!important;height:0!important;max-height:0!important;overflow:hidden!important;visibility:hidden!important;margin:0!important;padding:0!important;}footer,.c46-footer{display:block!important;visibility:visible!important;height:auto!important;max-height:none!important;padding:0!important;margin:0!important;background:#141414!important;}.c46-footer-bottom{display:block!important;visibility:visible!important;margin:0!important;padding:16px 76px 18px 16px!important;border-top:1px solid rgba(255,255,255,0.12)!important;background:#141414!important;box-sizing:border-box!important;width:100%!important;font-size:12px!important;line-height:1.5!important;}.c46-footer-bottom .container,.c46-footer-bottom > div{padding-left:0!important;padding-right:0!important;margin:0!important;max-width:100%!important;display:flex!important;flex-direction:column!important;align-items:flex-start!important;gap:8px!important;text-align:left!important;}.c46-footer-bottom p,.c46-footer-bottom span,.c46-footer-bottom div{max-width:100%!important;word-wrap:break-word!important;}.c46-footer-bottom a{display:inline-block!important;margin-right:12px!important;margin-left:0!important;white-space:nowrap!important;}.c46-whatsapp-float{width:52px!important;height:52px!important;min-width:52px!important;min-height:52px!important;border-radius:50%!important;background:#25D366!important;color:#FFFFFF!important;display:flex!important;align-items:center!important;justify-content:center!important;padding:0!important;box-shadow:0 4px 14px rgba(0,0,0,0.32)!important;border:2px solid #FFFFFF!important;box-sizing:border-box!important;right:14px!important;}.c46-whatsapp-float i,.c46-whatsapp-float::before{display:none!important;}.c46-whatsapp-float svg{width:28px!important;height:28px!important;display:block!important;margin:0!important;padding:0!important;flex-shrink:0!important;}html,body{-webkit-tap-highlight-color:transparent;overscroll-behavior-y:contain;scroll-behavior:smooth;}body{padding-bottom:calc(72px + env(safe-area-inset-bottom,0px))!important;}';
      }
      function fixWhatsAppIcon(){
        var btns=document.querySelectorAll('.c46-whatsapp-float');
        for(var i=0;i<btns.length;i++){
          var b=btns[i];
          if(b.dataset.c46WaFixed) continue;
          b.dataset.c46WaFixed='1';
          b.innerHTML='<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 32 32" fill="#FFFFFF" aria-hidden="true"><path d="M16.004 3C8.832 3 3 8.832 3 16.004c0 2.293.599 4.534 1.737 6.506L3 29l6.662-1.747A12.95 12.95 0 0 0 16.004 29C23.176 29 29 23.176 29 16.004S23.176 3 16.004 3zm0 23.62c-1.95 0-3.862-.525-5.53-1.516l-.396-.235-3.953 1.037 1.056-3.854-.258-.41a10.58 10.58 0 0 1-1.622-5.638c0-5.853 4.763-10.616 10.62-10.616 5.854 0 10.616 4.763 10.616 10.616 0 5.854-4.762 10.616-10.616 10.616zm5.822-7.95c-.319-.16-1.886-.931-2.178-1.037-.292-.106-.505-.16-.717.16-.213.319-.824 1.037-1.01 1.25-.186.212-.372.239-.691.08-.319-.16-1.347-.497-2.565-1.584-.948-.846-1.588-1.89-1.774-2.209-.186-.319-.02-.491.14-.65.143-.143.319-.372.478-.558.16-.186.213-.319.319-.532.106-.212.053-.398-.027-.558-.08-.16-.717-1.728-.983-2.366-.259-.622-.522-.537-.717-.547l-.611-.011c-.213 0-.558.08-.85.399-.292.319-1.116 1.09-1.116 2.658 0 1.568 1.143 3.083 1.302 3.296.16.212 2.25 3.435 5.45 4.817.761.329 1.355.525 1.818.672.764.243 1.46.209 2.01.127.613-.092 1.886-.771 2.152-1.515.266-.744.266-1.382.186-1.515-.08-.133-.292-.213-.611-.372z"/></svg>';
        }
      }
      function updateFooterNodes(){
        var hideNodes=document.querySelectorAll('.c46-footer-cta,.c46-footer-main,#footer,.site-footer');
        for(var i=0;i<hideNodes.length;i++){hideNodes[i].style.setProperty('display','none','important');}
        var keep=document.querySelectorAll('.c46-footer,.c46-footer-bottom');
        for(var j=0;j<keep.length;j++){keep[j].style.setProperty('display','block','important');}
      }
      function checkRememberBox(){
        var r=document.querySelector('input[type="checkbox"][name="remember"]');
        if(r && !r.dataset.c46AutoChecked){r.checked=true;r.dataset.c46AutoChecked='1';}
      }
      function run(){injectStyle();updateFooterNodes();fixWhatsAppIcon();checkRememberBox();}
      run();
      if(document.readyState==='loading'){document.addEventListener('DOMContentLoaded',run);}
      window.addEventListener('load',run);
      try{
        var mo=new MutationObserver(function(){updateFooterNodes();fixWhatsAppIcon();checkRememberBox();});
        mo.observe(document.documentElement,{childList:true,subtree:true});
      }catch(e){}
    })();
    """

    func application(_ application: UIApplication, didFinishLaunchingWithOptions launchOptions: [UIApplication.LaunchOptionsKey: Any]?) -> Bool {
        // Restore saved cookies immediately at launch for permanent login persistence
        restoreCookies { [weak self] in
            DispatchQueue.main.async {
                self?.configureBridgeWebView()
            }
        }
        return true
    }

    func applicationDidBecomeActive(_ application: UIApplication) {
        if !enhanced {
            configureBridgeWebView()
        }
    }

    func applicationDidEnterBackground(_ application: UIApplication) {
        persistCookies()
    }

    func applicationWillTerminate(_ application: UIApplication) {
        persistCookies()
    }

    private func configureBridgeWebView() {
        guard let bridgeVC = window?.rootViewController as? CAPBridgeViewController,
              let webView = bridgeVC.webView else {
            return
        }
        guard !enhanced else { return }
        enhanced = true

        webView.backgroundColor = UIColor(red: 23/255, green: 23/255, blue: 23/255, alpha: 1)
        webView.scrollView.backgroundColor = UIColor(red: 23/255, green: 23/255, blue: 23/255, alpha: 1)
        webView.scrollView.bounces = true
        webView.allowsBackForwardNavigationGestures = true
        webView.navigationDelegate = self

        // Inject footer-removal & auto-remember script at document start and end
        let ucc = webView.configuration.userContentController
        let startScript = WKUserScript(source: appEnhanceJS, injectionTime: .atDocumentStart, forMainFrameOnly: false)
        let endScript = WKUserScript(source: appEnhanceJS, injectionTime: .atDocumentEnd, forMainFrameOnly: false)
        ucc.addUserScript(startScript)
        ucc.addUserScript(endScript)

        // Observe cookie changes to persist session cookies (e.g., PHPSESSID) permanently
        let cookieStore = webView.configuration.websiteDataStore.httpCookieStore
        cookieStore.add(self)

        // Pull-to-refresh control
        let refresh = UIRefreshControl()
        refresh.tintColor = UIColor(red: 204/255, green: 0, blue: 0, alpha: 1)
        refresh.addTarget(self, action: #selector(handlePullToRefresh(_:)), for: .valueChanged)
        webView.scrollView.refreshControl = refresh

        // Ensure script is applied to already-loaded content
        webView.evaluateJavaScript(appEnhanceJS, completionHandler: nil)
    }

    @objc private func handlePullToRefresh(_ sender: UIRefreshControl) {
        if let bridgeVC = window?.rootViewController as? CAPBridgeViewController,
           let webView = bridgeVC.webView {
            webView.reload()
        }
        DispatchQueue.main.asyncAfter(deadline: .now() + 1.0) {
            sender.endRefreshing()
        }
    }

    // MARK: - Permanent Login Cookie Persistence

    func cookiesDidChange(in cookieStore: WKHTTPCookieStore) {
        persistCookies()
    }

    private func persistCookies() {
        let cookieStore = WKWebsiteDataStore.default().httpCookieStore
        cookieStore.getAllCookies { [weak self] cookies in
            guard let self = self else { return }
            let tenYears = Date().addingTimeInterval(60 * 60 * 24 * 365 * 10)
            var saved: [[String: Any]] = []
            for cookie in cookies where cookie.domain.contains(self.siteHost) {
                var props = cookie.properties ?? [:]
                // Upgrade session cookies to persistent 10-year expiry
                if props[.expires] == nil {
                    props[.expires] = tenYears
                }
                if let name = props[.name] as? String,
                   let value = props[.value] as? String,
                   let domain = props[.domain] as? String,
                   let path = props[.path] as? String {
                    saved.append([
                        "name": name,
                        "value": value,
                        "domain": domain,
                        "path": path,
                        "secure": cookie.isSecure,
                        "expires": (props[.expires] as? Date ?? tenYears).timeIntervalSince1970
                    ])
                }
            }
            if !saved.isEmpty {
                UserDefaults.standard.set(saved, forKey: self.cookieDefaultsKey)
            }
        }
    }

    private func restoreCookies(completion: @escaping () -> Void) {
        guard let saved = UserDefaults.standard.array(forKey: cookieDefaultsKey) as? [[String: Any]],
              !saved.isEmpty else {
            completion()
            return
        }
        let cookieStore = WKWebsiteDataStore.default().httpCookieStore
        let group = DispatchGroup()
        for item in saved {
            guard let name = item["name"] as? String,
                  let value = item["value"] as? String,
                  let domain = item["domain"] as? String,
                  let path = item["path"] as? String else { continue }
            var props: [HTTPCookiePropertyKey: Any] = [
                .name: name,
                .value: value,
                .domain: domain,
                .path: path,
                .secure: (item["secure"] as? Bool) ?? true
            ]
            if let exp = item["expires"] as? TimeInterval {
                props[.expires] = Date(timeIntervalSince1970: exp)
            }
            if let cookie = HTTPCookie(properties: props) {
                group.enter()
                cookieStore.setCookie(cookie) { group.leave() }
            }
        }
        group.notify(queue: .main, execute: completion)
    }

    private func clearPersistedCookies() {
        UserDefaults.standard.removeObject(forKey: cookieDefaultsKey)
    }

    // MARK: - WKNavigationDelegate

    func webView(_ webView: WKWebView, decidePolicyFor navigationAction: WKNavigationAction, decisionHandler: @escaping (WKNavigationActionPolicy) -> Void) {
        guard let url = navigationAction.request.url else {
            decisionHandler(.allow)
            return
        }
        let lower = url.absoluteString.lowercased()
        if lower.contains("logout") {
            clearPersistedCookies()
        }
        let scheme = url.scheme?.lowercased() ?? ""
        let host = url.host?.lowercased() ?? ""

        if (scheme == "https" || scheme == "http") && (host == siteHost || host.hasSuffix(".\(siteHost)")) {
            decisionHandler(.allow)
            return
        }

        // Open WhatsApp, phone, email, SMS, Maps, and external links natively
        if UIApplication.shared.canOpenURL(url) {
            UIApplication.shared.open(url, options: [:], completionHandler: nil)
            decisionHandler(.cancel)
            return
        }
        decisionHandler(.allow)
    }

    func webView(_ webView: WKWebView, didFinish navigation: WKNavigation!) {
        webView.evaluateJavaScript(appEnhanceJS, completionHandler: nil)
        webView.scrollView.refreshControl?.endRefreshing()
        persistCookies()
    }

    // MARK: - Capacitor Delegates

    func application(_ app: UIApplication, open url: URL, options: [UIApplication.OpenURLOptionsKey: Any] = [:]) -> Bool {
        return ApplicationDelegateProxy.shared.application(app, open: url, options: options)
    }

    func application(_ application: UIApplication, continue userActivity: NSUserActivity, restorationHandler: @escaping ([UIUserActivityRestoring]?) -> Void) -> Bool {
        return ApplicationDelegateProxy.shared.application(application, continue: userActivity, restorationHandler: restorationHandler)
    }
}
