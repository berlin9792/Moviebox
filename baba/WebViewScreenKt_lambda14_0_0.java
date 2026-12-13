    /* JADX INFO: Access modifiers changed from: private */
    public static final WebView WebViewScreen$lambda$14$0$0(DekhoHatkeBridge dekhoHatkeBridge, Function1 function1, String str, Map map, final MutableIntState mutableIntState, final MutableState mutableState, final MutableState mutableState2, MutableState mutableState3, Context ctx) {
        Intrinsics.checkNotNullParameter(ctx, "ctx");
        WebView webView = new WebView(ctx);
        webView.setLayoutParams(new ViewGroup.LayoutParams(-1, -1));
        webView.setBackgroundColor(Color.parseColor("#0A0C10"));
        webView.setVerticalScrollBarEnabled(false);
        webView.setHorizontalScrollBarEnabled(false);
        WebSettings settings = webView.getSettings();
        settings.setJavaScriptEnabled(true);
        settings.setDomStorageEnabled(true);
        settings.setDatabaseEnabled(true);
        settings.setMediaPlaybackRequiresUserGesture(true);
        settings.setAllowFileAccess(false);
        settings.setAllowContentAccess(true);
        settings.setCacheMode(-1);
        settings.setMixedContentMode(2);
        settings.setUseWideViewPort(true);
        settings.setLoadWithOverviewMode(true);
        settings.setSupportZoom(false);
        settings.setBuiltInZoomControls(false);
        settings.setDisplayZoomControls(false);
        settings.setUserAgentString(settings.getUserAgentString() + " DekhoHatkeAndroid/1.0");
        CookieManager.getInstance().setAcceptCookie(true);
        CookieManager.getInstance().setAcceptThirdPartyCookies(webView, true);
        webView.addJavascriptInterface(dekhoHatkeBridge, DekhoHatkeBridge.BRIDGE_NAME);
        dekhoHatkeBridge.attachWebView(webView);
        webView.setWebChromeClient(new WebChromeClient() { // from class: com.example.ui.webview.WebViewScreenKt$WebViewScreen$1$1$1$1$2
            @Override // android.webkit.WebChromeClient
            public void onProgressChanged(WebView view, int newProgress) {
                mutableIntState.setIntValue(newProgress);
                if (newProgress >= 95) {
                    WebViewScreenKt.WebViewScreen$lambda$5(mutableState, false);
                }
            }
        });
        webView.setWebViewClient(new WebViewClient() { // from class: com.example.ui.webview.WebViewScreenKt$WebViewScreen$1$1$1$1$3
            @Override // android.webkit.WebViewClient
            public void onPageStarted(WebView view, String url, Bitmap favicon) {
                super.onPageStarted(view, url, favicon);
                WebViewScreenKt.WebViewScreen$lambda$5(mutableState, true);
                WebViewScreenKt.WebViewScreen$lambda$8(mutableState2, false);
            }

            @Override // android.webkit.WebViewClient
            public void onPageFinished(WebView view, String url) {
                super.onPageFinished(view, url);
                WebViewScreenKt.WebViewScreen$lambda$5(mutableState, false);
            }

            @Override // android.webkit.WebViewClient
            public void onReceivedError(WebView view, WebResourceRequest request, WebResourceError error) {
                super.onReceivedError(view, request, error);
                if (request == null || !request.isForMainFrame()) {
                    return;
                }
                WebViewScreenKt.WebViewScreen$lambda$5(mutableState, false);
                WebViewScreenKt.WebViewScreen$lambda$8(mutableState2, true);
            }
        });
        mutableState3.setValue(webView);
        function1.invoke(webView);
        if (!WebViewScreen$lambda$7(mutableState2)) {
            webView.loadUrl(str, map);
        }
        return webView;
    }
