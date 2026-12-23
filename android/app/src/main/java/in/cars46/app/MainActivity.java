package in.cars46.app;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.net.ConnectivityManager;
import android.net.NetworkCapabilities;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.webkit.CookieManager;
import android.webkit.WebChromeClient;
import android.webkit.WebResourceError;
import android.webkit.WebResourceRequest;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.OnBackPressedCallback;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.core.view.WindowInsetsControllerCompat;

import com.getcapacitor.BridgeActivity;

public class MainActivity extends BridgeActivity {

    private static final String SITE_URL = "https://cars46.in/";
    private static final String PREFS_NAME = "cars46_session_prefs";
    private static final String KEY_COOKIES = "saved_cookies_v1";
    private static final long TEN_YEARS_SECONDS = 315360000L;

    // Shows ONLY the compact bottom bar (.c46-footer-bottom: Copyright + quick links)
    // and hides the large footer sections (.c46-footer-cta, .c46-footer-main) while keeping .c46-app-bottom-nav
    private static final String APP_ENHANCE_JS =
            "(function(){"
            + "var STYLE_ID='c46-app-style';"
            + "function injectStyle(){"
            + "  var s=document.getElementById(STYLE_ID);"
            + "  if(!s){s=document.createElement('style');s.id=STYLE_ID;(document.head||document.documentElement).appendChild(s);}"
            + "  s.textContent="
            + "    '.c46-footer-cta,.c46-footer-main,#footer,.site-footer{display:none!important;height:0!important;max-height:0!important;overflow:hidden!important;visibility:hidden!important;margin:0!important;padding:0!important;}'"
            + "    +'footer,.c46-footer{display:block!important;visibility:visible!important;height:auto!important;max-height:none!important;padding:0!important;margin:0!important;background:#141414!important;}'"
            + "    +'.c46-footer-bottom{display:block!important;visibility:visible!important;margin:0!important;padding:16px 76px 18px 16px!important;border-top:1px solid rgba(255,255,255,0.12)!important;background:#141414!important;box-sizing:border-box!important;width:100%!important;font-size:12px!important;line-height:1.5!important;}'"
            + "    +'.c46-footer-bottom .container,.c46-footer-bottom > div{padding-left:0!important;padding-right:0!important;margin:0!important;max-width:100%!important;display:flex!important;flex-direction:column!important;align-items:flex-start!important;gap:8px!important;text-align:left!important;}'"
            + "    +'.c46-footer-bottom p,.c46-footer-bottom span,.c46-footer-bottom div{max-width:100%!important;word-wrap:break-word!important;}'"
            + "    +'.c46-footer-bottom a{display:inline-block!important;margin-right:12px!important;margin-left:0!important;white-space:nowrap!important;}'"
            + "    +'.c46-whatsapp-float{width:52px!important;height:52px!important;min-width:52px!important;min-height:52px!important;border-radius:50%!important;background:#25D366!important;color:#FFFFFF!important;display:flex!important;align-items:center!important;justify-content:center!important;padding:0!important;box-shadow:0 4px 14px rgba(0,0,0,0.32)!important;border:2px solid #FFFFFF!important;box-sizing:border-box!important;right:14px!important;}'"
            + "    +'.c46-whatsapp-float i,.c46-whatsapp-float::before{display:none!important;}'"
            + "    +'.c46-whatsapp-float svg{width:28px!important;height:28px!important;display:block!important;margin:0!important;padding:0!important;flex-shrink:0!important;}'"
            + "    +'html,body{-webkit-tap-highlight-color:transparent;overscroll-behavior-y:contain;scroll-behavior:smooth;}'"
            + "    +'body{padding-bottom:calc(72px + env(safe-area-inset-bottom,0px))!important;}';"
            + "}"
            + "function fixWhatsAppIcon(){"
            + "  var btns=document.querySelectorAll('.c46-whatsapp-float');"
            + "  for(var i=0;i<btns.length;i++){"
            + "    var b=btns[i];"
            + "    if(b.dataset.c46WaFixed) continue;"
            + "    b.dataset.c46WaFixed='1';"
            + "    b.innerHTML='<svg xmlns=\"http://www.w3.org/2000/svg\" viewBox=\"0 0 32 32\" fill=\"#FFFFFF\" aria-hidden=\"true\"><path d=\"M16.004 3C8.832 3 3 8.832 3 16.004c0 2.293.599 4.534 1.737 6.506L3 29l6.662-1.747A12.95 12.95 0 0 0 16.004 29C23.176 29 29 23.176 29 16.004S23.176 3 16.004 3zm0 23.62c-1.95 0-3.862-.525-5.53-1.516l-.396-.235-3.953 1.037 1.056-3.854-.258-.41a10.58 10.58 0 0 1-1.622-5.638c0-5.853 4.763-10.616 10.62-10.616 5.854 0 10.616 4.763 10.616 10.616 0 5.854-4.762 10.616-10.616 10.616zm5.822-7.95c-.319-.16-1.886-.931-2.178-1.037-.292-.106-.505-.16-.717.16-.213.319-.824 1.037-1.01 1.25-.186.212-.372.239-.691.08-.319-.16-1.347-.497-2.565-1.584-.948-.846-1.588-1.89-1.774-2.209-.186-.319-.02-.491.14-.65.143-.143.319-.372.478-.558.16-.186.213-.319.319-.532.106-.212.053-.398-.027-.558-.08-.16-.717-1.728-.983-2.366-.259-.622-.522-.537-.717-.547l-.611-.011c-.213 0-.558.08-.85.399-.292.319-1.116 1.09-1.116 2.658 0 1.568 1.143 3.083 1.302 3.296.16.212 2.25 3.435 5.45 4.817.761.329 1.355.525 1.818.672.764.243 1.46.209 2.01.127.613-.092 1.886-.771 2.152-1.515.266-.744.266-1.382.186-1.515-.08-.133-.292-.213-.611-.372z\"/></svg>';"
            + "  }"
            + "}"
            + "function updateFooterNodes(){"
            + "  var hideSel='.c46-footer-cta,.c46-footer-main,#footer,.site-footer';"
            + "  var hideNodes=document.querySelectorAll(hideSel);"
            + "  for(var i=0;i<hideNodes.length;i++){hideNodes[i].style.setProperty('display','none','important');}"
            + "  var keep=document.querySelectorAll('.c46-footer,.c46-footer-bottom');"
            + "  for(var j=0;j<keep.length;j++){keep[j].style.setProperty('display','block','important');}"
            + "}"
            + "function checkRememberBox(){"
            + "  var r=document.querySelector('input[type=\"checkbox\"][name=\"remember\"]');"
            + "  if(r && !r.dataset.c46AutoChecked){r.checked=true;r.dataset.c46AutoChecked='1';}"
            + "}"
            + "function run(){injectStyle();updateFooterNodes();fixWhatsAppIcon();checkRememberBox();}"
            + "run();"
            + "if(document.readyState==='loading'){document.addEventListener('DOMContentLoaded',run);}"
            + "window.addEventListener('load',run);"
            + "try{"
            + "  var mo=new MutationObserver(function(){updateFooterNodes();fixWhatsAppIcon();checkRememberBox();});"
            + "  mo.observe(document.documentElement,{childList:true,subtree:true});"
            + "}catch(e){}"
            + "})();";

    private ProgressBar progressBar;
    private View offlineView;
    private long lastBackPressTime = 0L;
    private boolean pageErrorOccurred = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        // Restore persistent login cookies BEFORE Capacitor WebView initializes and loads cars46.in
        restorePersistedCookies();

        super.onCreate(savedInstanceState);

        configureSystemBars();

        WebView webView = getBridge() != null ? getBridge().getWebView() : null;
        if (webView != null) {
            setupWebView(webView);
            setupOverlayUi(webView);
            applySafeAreaInsets(webView);
        }

        setupBackNavigation();
    }

    private void configureSystemBars() {
        Window window = getWindow();
        window.setStatusBarColor(Color.parseColor("#171717"));
        window.setNavigationBarColor(Color.parseColor("#171717"));
        WindowInsetsControllerCompat controller = WindowCompat.getInsetsController(window, window.getDecorView());
        if (controller != null) {
            controller.setAppearanceLightStatusBars(false);
            controller.setAppearanceLightNavigationBars(false);
        }
    }

    private void applySafeAreaInsets(View rootTarget) {
        View parent = (View) rootTarget.getParent();
        if (parent == null) return;
        ViewCompat.setOnApplyWindowInsetsListener(parent, (v, insets) -> {
            Insets sys = insets.getInsets(WindowInsetsCompat.Type.systemBars() | WindowInsetsCompat.Type.ime());
            v.setPadding(sys.left, sys.top, sys.right, sys.bottom);
            v.setBackgroundColor(Color.parseColor("#171717"));
            return insets;
        });
    }

    private void setupWebView(WebView webView) {
        webView.setBackgroundColor(Color.parseColor("#171717"));
        webView.setLayerType(View.LAYER_TYPE_HARDWARE, null);
        webView.setVerticalScrollBarEnabled(false);
        webView.setHorizontalScrollBarEnabled(false);
        webView.setOverScrollMode(View.OVER_SCROLL_NEVER);

        WebSettings settings = webView.getSettings();
        settings.setJavaScriptEnabled(true);
        settings.setDomStorageEnabled(true);
        settings.setDatabaseEnabled(true);
        settings.setCacheMode(WebSettings.LOAD_DEFAULT);
        settings.setLoadWithOverviewMode(true);
        settings.setUseWideViewPort(true);
        settings.setBuiltInZoomControls(false);
        settings.setDisplayZoomControls(false);
        settings.setSupportZoom(false);
        settings.setAllowFileAccess(true);
        settings.setAllowContentAccess(true);
        settings.setMediaPlaybackRequiresUserGesture(false);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            settings.setMixedContentMode(WebSettings.MIXED_CONTENT_NEVER_ALLOW);
        }

        // Append app marker to User-Agent while preserving full mobile Chrome compatibility
        String ua = settings.getUserAgentString();
        if (ua != null && !ua.contains("Cars46App")) {
            settings.setUserAgentString(ua + " Cars46App/1.0");
        }

        // Enable persistent cookies
        CookieManager cm = CookieManager.getInstance();
        cm.setAcceptCookie(true);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            cm.setAcceptThirdPartyCookies(webView, true);
        }

        final WebViewClient defaultClient = webView.getWebViewClient();
        webView.setWebViewClient(new WebViewClient() {
            @Override
            public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest request) {
                Uri uri = request.getUrl();
                if (handleSpecialOrExternalUri(uri)) {
                    return true;
                }
                String urlStr = uri.toString().toLowerCase();
                if (urlStr.contains("logout")) {
                    clearPersistedCookies();
                }
                return false;
            }

            @Override
            public void onPageStarted(WebView view, String url, Bitmap favicon) {
                pageErrorOccurred = false;
                if (progressBar != null) {
                    progressBar.setVisibility(View.VISIBLE);
                    progressBar.setProgress(15);
                }
                if (offlineView != null) {
                    offlineView.setVisibility(View.GONE);
                }
                if (url != null && url.toLowerCase().contains("logout")) {
                    clearPersistedCookies();
                }
                view.evaluateJavascript(APP_ENHANCE_JS, null);
                super.onPageStarted(view, url, favicon);
            }

            @Override
            public void onPageCommitVisible(WebView view, String url) {
                view.evaluateJavascript(APP_ENHANCE_JS, null);
                super.onPageCommitVisible(view, url);
            }

            @Override
            public void onPageFinished(WebView view, String url) {
                view.evaluateJavascript(APP_ENHANCE_JS, null);
                persistCurrentCookies();
                if (progressBar != null) {
                    progressBar.setProgress(100);
                    progressBar.postDelayed(() -> progressBar.setVisibility(View.GONE), 180);
                }
                if (!pageErrorOccurred && offlineView != null) {
                    offlineView.setVisibility(View.GONE);
                }
                super.onPageFinished(view, url);
            }

            @Override
            public void onReceivedError(WebView view, WebResourceRequest request, WebResourceError error) {
                if (request.isForMainFrame()) {
                    pageErrorOccurred = true;
                    if (!isNetworkAvailable() && offlineView != null) {
                        offlineView.setVisibility(View.VISIBLE);
                    }
                    if (progressBar != null) {
                        progressBar.setVisibility(View.GONE);
                    }
                }
                super.onReceivedError(view, request, error);
            }
        });

        final WebChromeClient defaultChrome = webView.getWebChromeClient();
        webView.setWebChromeClient(new WebChromeClient() {
            @Override
            public void onProgressChanged(WebView view, int newProgress) {
                if (progressBar != null) {
                    progressBar.setProgress(newProgress);
                    if (newProgress >= 100) {
                        progressBar.postDelayed(() -> progressBar.setVisibility(View.GONE), 180);
                    } else if (progressBar.getVisibility() != View.VISIBLE) {
                        progressBar.setVisibility(View.VISIBLE);
                    }
                }
                if (newProgress >= 40) {
                    view.evaluateJavascript(APP_ENHANCE_JS, null);
                }
                if (defaultChrome != null) {
                    defaultChrome.onProgressChanged(view, newProgress);
                } else {
                    super.onProgressChanged(view, newProgress);
                }
            }

            @Override
            public boolean onShowFileChooser(WebView view,
                                             android.webkit.ValueCallback<Uri[]> filePathCallback,
                                             FileChooserParams fileChooserParams) {
                if (defaultChrome != null) {
                    return defaultChrome.onShowFileChooser(view, filePathCallback, fileChooserParams);
                }
                return super.onShowFileChooser(view, filePathCallback, fileChooserParams);
            }
        });
    }

    private void setupOverlayUi(WebView webView) {
        ViewGroup parent = (ViewGroup) webView.getParent();
        if (parent == null) return;

        // Top slim progress bar
        progressBar = new ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal);
        progressBar.setMax(100);
        progressBar.setVisibility(View.GONE);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            progressBar.setProgressTintList(android.content.res.ColorStateList.valueOf(Color.parseColor("#CC0000")));
            progressBar.setProgressBackgroundTintList(android.content.res.ColorStateList.valueOf(Color.parseColor("#2A2A2A")));
        }
        int barHeightPx = (int) (3 * getResources().getDisplayMetrics().density);
        FrameLayout.LayoutParams barParams = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, barHeightPx, Gravity.TOP
        );
        parent.addView(progressBar, barParams);

        // Offline retry screen
        LinearLayout offline = new LinearLayout(this);
        offline.setOrientation(LinearLayout.VERTICAL);
        offline.setGravity(Gravity.CENTER);
        offline.setBackgroundColor(Color.parseColor("#171717"));
        int pad = (int) (32 * getResources().getDisplayMetrics().density);
        offline.setPadding(pad, pad, pad, pad);
        offline.setVisibility(View.GONE);

        TextView title = new TextView(this);
        title.setText("No Internet Connection");
        title.setTextColor(Color.WHITE);
        title.setTextSize(20);
        title.setGravity(Gravity.CENTER);

        TextView msg = new TextView(this);
        msg.setText("Please check your mobile data or Wi-Fi and try again.");
        msg.setTextColor(Color.parseColor("#BDBDBD"));
        msg.setTextSize(14);
        msg.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams msgParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT
        );
        msgParams.topMargin = (int) (10 * getResources().getDisplayMetrics().density);
        msgParams.bottomMargin = (int) (24 * getResources().getDisplayMetrics().density);

        Button retryBtn = new Button(this);
        retryBtn.setText("Retry");
        retryBtn.setTextColor(Color.WHITE);
        retryBtn.setBackgroundColor(Color.parseColor("#CC0000"));
        retryBtn.setOnClickListener(v -> {
            offline.setVisibility(View.GONE);
            WebView wv = getBridge() != null ? getBridge().getWebView() : null;
            if (wv != null) {
                if (wv.getUrl() != null && wv.getUrl().startsWith("https://cars46.in")) {
                    wv.reload();
                } else {
                    wv.loadUrl(SITE_URL);
                }
            }
        });

        offline.addView(title);
        offline.addView(msg, msgParams);
        offline.addView(retryBtn);

        FrameLayout.LayoutParams offlineParams = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT
        );
        parent.addView(offline, offlineParams);
        offlineView = offline;
    }

    private void setupBackNavigation() {
        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                WebView webView = getBridge() != null ? getBridge().getWebView() : null;
                if (webView != null && webView.canGoBack()) {
                    webView.goBack();
                    return;
                }
                long now = System.currentTimeMillis();
                if (now - lastBackPressTime < 2000L) {
                    finish();
                } else {
                    lastBackPressTime = now;
                    Toast.makeText(MainActivity.this, "Press back again to exit Cars46", Toast.LENGTH_SHORT).show();
                }
            }
        });
    }

    private boolean handleSpecialOrExternalUri(Uri uri) {
        if (uri == null) return false;
        String scheme = uri.getScheme() != null ? uri.getScheme().toLowerCase() : "";
        String host = uri.getHost() != null ? uri.getHost().toLowerCase() : "";

        // Keep cars46.in inside the app WebView
        if (("https".equals(scheme) || "http".equals(scheme)) &&
                (host.equals("cars46.in") || host.endsWith(".cars46.in"))) {
            return false;
        }

        // Open WhatsApp, phone dialer, email, SMS, Maps, UPI, external sites in native apps
        try {
            Intent intent = new Intent(Intent.ACTION_VIEW, uri);
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(intent);
            return true;
        } catch (Exception e) {
            return !("https".equals(scheme) || "http".equals(scheme));
        }
    }

    private boolean isNetworkAvailable() {
        ConnectivityManager cm = (ConnectivityManager) getSystemService(Context.CONNECTIVITY_SERVICE);
        if (cm == null) return false;
        NetworkCapabilities nc = cm.getNetworkCapabilities(cm.getActiveNetwork());
        return nc != null && (nc.hasTransport(NetworkCapabilities.TRANSPORT_WIFI)
                || nc.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR)
                || nc.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET));
    }

    private void persistCurrentCookies() {
        try {
            CookieManager cm = CookieManager.getInstance();
            String cookieHeader = cm.getCookie(SITE_URL);
            if (cookieHeader != null && !cookieHeader.trim().isEmpty()) {
                SharedPreferences prefs = getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
                prefs.edit().putString(KEY_COOKIES, cookieHeader).apply();
            }
            cm.flush();
        } catch (Exception ignored) {
        }
    }

    private void restorePersistedCookies() {
        try {
            SharedPreferences prefs = getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
            String saved = prefs.getString(KEY_COOKIES, null);
            if (saved == null || saved.trim().isEmpty()) return;

            CookieManager cm = CookieManager.getInstance();
            cm.setAcceptCookie(true);
            String[] pairs = saved.split(";");
            for (String pair : pairs) {
                String trimmed = pair.trim();
                if (!trimmed.isEmpty() && trimmed.contains("=")) {
                    // Convert session cookie (e.g., PHPSESSID) into a long-lived persistent cookie
                    cm.setCookie(SITE_URL, trimmed + "; Path=/; Secure; Max-Age=" + TEN_YEARS_SECONDS);
                }
            }
            cm.flush();
        } catch (Exception ignored) {
        }
    }

    private void clearPersistedCookies() {
        try {
            SharedPreferences prefs = getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
            prefs.edit().remove(KEY_COOKIES).apply();
        } catch (Exception ignored) {
        }
    }

    @Override
    public void onPause() {
        persistCurrentCookies();
        super.onPause();
    }

    @Override
    public void onStop() {
        persistCurrentCookies();
        super.onStop();
    }

    @Override
    public void onDestroy() {
        persistCurrentCookies();
        super.onDestroy();
    }
}
