package com.masb.browser;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Color;
import android.net.Uri;
import android.os.Bundle;
import android.view.Gravity;
import android.view.KeyEvent;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.webkit.JavascriptInterface;
import android.webkit.WebChromeClient;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;

public class MainActivity extends Activity {
    private WebView webView;
    private EditText addressBar;
    private ProgressBar progress;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(Color.rgb(10, 18, 38));

        LinearLayout header = new LinearLayout(this);
        header.setOrientation(LinearLayout.HORIZONTAL);
        header.setGravity(Gravity.CENTER_VERTICAL);
        header.setPadding(10, 10, 10, 6);

        TextView brand = new TextView(this);
        brand.setText("A");
        brand.setTextSize(24);
        brand.setTextColor(Color.rgb(70, 170, 255));
        brand.setGravity(Gravity.CENTER);
        brand.setPadding(8, 0, 12, 0);

        addressBar = new EditText(this);
        addressBar.setHint("Search or enter website");
        addressBar.setSingleLine(true);
        addressBar.setTextSize(14);
        addressBar.setTextColor(Color.WHITE);
        addressBar.setHintTextColor(Color.LTGRAY);
        addressBar.setPadding(14, 8, 14, 8);
        addressBar.setBackgroundColor(Color.rgb(35, 49, 75));
        addressBar.setImeOptions(EditorInfo.IME_ACTION_GO);

        Button go = new Button(this);
        go.setText("GO");
        go.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View view) {
                loadAddress(addressBar.getText().toString());
            }
        });

        header.addView(brand);
        header.addView(addressBar, new LinearLayout.LayoutParams(0, -2, 1));
        header.addView(go);

        progress = new ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal);
        progress.setMax(100);
        progress.setVisibility(View.GONE);

        LinearLayout controls = new LinearLayout(this);
        controls.setOrientation(LinearLayout.HORIZONTAL);
        controls.setGravity(Gravity.CENTER);
        addControl(controls, "Back", new Runnable() {
            public void run() { if (webView.canGoBack()) webView.goBack(); }
        });
        addControl(controls, "Forward", new Runnable() {
            public void run() { if (webView.canGoForward()) webView.goForward(); }
        });
        addControl(controls, "Reload", new Runnable() {
            public void run() { webView.reload(); }
        });
        addControl(controls, "Home", new Runnable() {
            public void run() { webView.loadUrl("file:///android_asset/home.html"); }
        });

        webView = new WebView(this);
        WebSettings settings = webView.getSettings();
        settings.setJavaScriptEnabled(true);
        settings.setDomStorageEnabled(true);
        settings.setDatabaseEnabled(true);
        settings.setLoadsImagesAutomatically(true);
        settings.setCacheMode(WebSettings.LOAD_DEFAULT);
        settings.setUseWideViewPort(true);
settings.setLoadWithOverviewMode(false);
settings.setTextZoom(100);
settings.setSupportZoom(false);
settings.setBuiltInZoomControls(false);
settings.setDisplayZoomControls(false);
        webView.addJavascriptInterface(new MasbHomeBridge(), "MASB");
        webView.setWebViewClient(new WebViewClient() {
            @Override public void onPageFinished(WebView view, String url) {
                addressBar.setText(url == null ? "" : url);
            }
        });
        webView.setWebChromeClient(new WebChromeClient() {
            @Override public void onProgressChanged(WebView view, int newProgress) {
                progress.setProgress(newProgress);
                progress.setVisibility(newProgress >= 1 && newProgress <= 99 ? View.VISIBLE : View.GONE);
            }
        });

        root.addView(header);
        root.addView(progress);
        root.addView(controls);
        root.addView(webView, new LinearLayout.LayoutParams(-1, 0, 1));
        setContentView(root);

        addressBar.setOnEditorActionListener(new TextView.OnEditorActionListener() {
            @Override public boolean onEditorAction(TextView textView, int actionId, KeyEvent event) {
                if (actionId == EditorInfo.IME_ACTION_GO ||
                    (event != null && event.getKeyCode() == KeyEvent.KEYCODE_ENTER &&
                     event.getAction() == KeyEvent.ACTION_DOWN)) {
                    loadAddress(addressBar.getText().toString());
                    return true;
                }
                return false;
            }
        });

        handleIntent(getIntent());
        if (webView.getUrl() == null) {
            webView.loadUrl("file:///android_asset/home.html");
        }
    }

    private void addControl(LinearLayout controls, String label, final Runnable action) {
        Button button = new Button(this);
        button.setText(label);
        button.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View view) { action.run(); }
        });
        controls.addView(button, new LinearLayout.LayoutParams(0, -2, 1));
    }

    @Override protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        handleIntent(intent);
    }

    private void handleIntent(Intent intent) {
        if (intent == null || intent.getData() == null) return;
        webView.loadUrl(intent.getData().toString());
    }

    private void loadAddress(String input) {
        String value = input == null ? "" : input.trim();
        if (value.length() == 0) return;
        String url;
        if (value.startsWith("https://") || value.startsWith("http://")) {
            url = value;
        } else if (value.contains(".") && !value.contains(" ")) {
            url = "https://" + value;
        } else {
            url = "https://www.google.com/search?q=" + Uri.encode(value);
        }
        webView.loadUrl(url);
    }

    final class MasbHomeBridge {
        @JavascriptInterface
        public void search(final String query) {
            runOnUiThread(new Runnable() {
                public void run() { loadAddress(query); }
            });
        }

        @JavascriptInterface
        public void open(final String url) {
            runOnUiThread(new Runnable() {
                public void run() { webView.loadUrl(url); }
            });
        }
    }

    @Override public void onBackPressed() {
        if (webView.canGoBack()) webView.goBack();
        else super.onBackPressed();
    }

    @Override protected void onDestroy() {
        webView.destroy();
        super.onDestroy();
    }
}
