package com.darkibrahim.app;

import android.graphics.Color;
import android.net.ConnectivityManager;
import android.net.Network;
import android.net.NetworkCapabilities;
import android.net.NetworkRequest;
import android.os.Bundle;
import android.view.ViewGroup;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.widget.Toast;
import androidx.activity.EdgeToEdge;
import androidx.activity.OnBackPressedCallback;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;
import com.getcapacitor.BridgeActivity;
import com.getcapacitor.WebViewListener;

/**
 * DARK IBRAHIM — Android shell.
 *
 * The live website (https://darkibrahim193-tech.github.io/) is the single
 * source of truth and is loaded remotely via Capacitor's server.url, so
 * website updates reach installed apps without a new APK. This class only
 * adds native behaviour around that WebView: back navigation,
 * pull-to-refresh, sensible cache refresh, offline recovery and
 * WebView hardening. External links open in the system browser because
 * only the official host is in allowNavigation.
 */
public class MainActivity extends BridgeActivity {

    private static final String SITE_URL = "https://darkibrahim193-tech.github.io/";
    private static final long STALE_AFTER_MS = 30L * 60L * 1000L; // 30 minutes

    private SwipeRefreshLayout swipeRefresh;
    private long lastLoadedAt = 0L;
    private boolean showingOfflinePage = false;
    private ConnectivityManager connectivityManager;
    private ConnectivityManager.NetworkCallback networkCallback;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        getWindow().setStatusBarColor(Color.parseColor("#0a0a0b"));
        getWindow().setNavigationBarColor(Color.parseColor("#0a0a0b"));

        WebView webView = getBridge() != null ? getBridge().getWebView() : null;
        if (webView == null) {
            return;
        }
        hardenWebView(webView);
        installPullToRefresh(webView);
        installBackHandling(webView);
        installNetworkRecovery(webView);

        getBridge().addWebViewListener(new WebViewListener() {
            @Override
            public void onPageLoaded(WebView view) {
                lastLoadedAt = System.currentTimeMillis();
                String url = view.getUrl();
                showingOfflinePage = url != null && url.contains("offline.html");
                view.getSettings().setCacheMode(WebSettings.LOAD_DEFAULT);
                if (swipeRefresh != null) {
                    swipeRefresh.setRefreshing(false);
                }
            }

            @Override
            public void onReceivedError(WebView view) {
                if (swipeRefresh != null) {
                    swipeRefresh.setRefreshing(false);
                }
            }
        });
    }

    private void hardenWebView(WebView webView) {
        WebSettings settings = webView.getSettings();
        settings.setMixedContentMode(WebSettings.MIXED_CONTENT_NEVER_ALLOW);
        settings.setGeolocationEnabled(false);
        settings.setAllowFileAccess(false);
        settings.setAllowContentAccess(false);
        settings.setSafeBrowsingEnabled(true);
        settings.setCacheMode(WebSettings.LOAD_DEFAULT);
        webView.setBackgroundColor(Color.parseColor("#0a0a0b"));
    }

    private void installPullToRefresh(WebView webView) {
        if (!(webView.getParent() instanceof ViewGroup)) {
            return;
        }
        ViewGroup parent = (ViewGroup) webView.getParent();
        int index = parent.indexOfChild(webView);
        parent.removeView(webView);

        swipeRefresh = new SwipeRefreshLayout(this);
        swipeRefresh.setColorSchemeColors(Color.parseColor("#dc2626"));
        swipeRefresh.setProgressBackgroundColorSchemeColor(Color.parseColor("#171717"));
        swipeRefresh.addView(
            webView,
            new ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
        );
        parent.addView(
            swipeRefresh,
            index,
            new ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
        );
        swipeRefresh.setOnChildScrollUpCallback((layout, child) -> webView.getScrollY() > 0);
        swipeRefresh.setOnRefreshListener(() -> freshReload(webView));
    }

    private void installBackHandling(WebView webView) {
        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                if (webView.canGoBack()) {
                    webView.goBack();
                } else {
                    setEnabled(false);
                    getOnBackPressedDispatcher().onBackPressed();
                }
            }
        });
    }

    /** Reload bypassing the HTTP cache so the newest published site shows. */
    private void freshReload(WebView webView) {
        if (!isOnline()) {
            if (swipeRefresh != null) {
                swipeRefresh.setRefreshing(false);
            }
            Toast.makeText(this, "You are offline", Toast.LENGTH_SHORT).show();
            return;
        }
        webView.getSettings().setCacheMode(WebSettings.LOAD_NO_CACHE);
        String url = webView.getUrl();
        if (url == null || url.contains("offline.html")) {
            webView.loadUrl(SITE_URL);
        } else {
            webView.reload();
        }
    }

    private boolean isOnline() {
        if (connectivityManager == null) {
            connectivityManager = (ConnectivityManager) getSystemService(CONNECTIVITY_SERVICE);
        }
        if (connectivityManager == null) {
            return true;
        }
        Network network = connectivityManager.getActiveNetwork();
        if (network == null) {
            return false;
        }
        NetworkCapabilities caps = connectivityManager.getNetworkCapabilities(network);
        return caps != null && caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET);
    }

    /** When connectivity returns while the offline page is up, recover. */
    private void installNetworkRecovery(WebView webView) {
        connectivityManager = (ConnectivityManager) getSystemService(CONNECTIVITY_SERVICE);
        if (connectivityManager == null) {
            return;
        }
        networkCallback = new ConnectivityManager.NetworkCallback() {
            @Override
            public void onAvailable(Network network) {
                runOnUiThread(() -> {
                    String url = webView.getUrl();
                    if (showingOfflinePage || (url != null && url.contains("offline.html"))) {
                        webView.loadUrl(SITE_URL);
                    }
                });
            }
        };
        NetworkRequest request = new NetworkRequest.Builder()
            .addCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
            .build();
        connectivityManager.registerNetworkCallback(request, networkCallback);
    }

    @Override
    protected void onResume() {
        super.onResume();
        WebView webView = getBridge() != null ? getBridge().getWebView() : null;
        if (
            webView != null &&
            lastLoadedAt > 0 &&
            System.currentTimeMillis() - lastLoadedAt > STALE_AFTER_MS &&
            isOnline()
        ) {
            freshReload(webView);
        }
    }

    @Override
    protected void onDestroy() {
        if (connectivityManager != null && networkCallback != null) {
            try {
                connectivityManager.unregisterNetworkCallback(networkCallback);
            } catch (IllegalArgumentException ignored) {
                // Already unregistered.
            }
        }
        super.onDestroy();
    }
}
