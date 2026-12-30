package com.alikiyak.cufcuf;

import android.app.Activity;
import android.os.Bundle;
import android.view.View;
import android.view.WindowManager;
import android.webkit.JavascriptInterface;
import android.webkit.WebView;

public class MainActivity extends Activity {
    private WebView web;
    private boolean kilitli;

    /** Çocuk kilidi: ekranı uygulamaya sabitler. */
    private class Kilit {
        @JavascriptInterface public void ayar(boolean acik) {
            runOnUiThread(() -> {
                kilitli = acik;
                try { if (acik) startLockTask(); else stopLockTask(); } catch (RuntimeException ignored) { }
            });
        }
        @JavascriptInterface public void kapat() {
            runOnUiThread(() -> {
                try { stopLockTask(); } catch (RuntimeException ignored) { }
                finishAndRemoveTask();
            });
        }
    }

    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        web = new WebView(this);
        web.getSettings().setJavaScriptEnabled(true);
        web.getSettings().setDomStorageEnabled(true);
        web.getSettings().setMediaPlaybackRequiresUserGesture(false);
        web.getSettings().setTextZoom(100);
        web.setOverScrollMode(View.OVER_SCROLL_NEVER);
        web.addJavascriptInterface(new Kilit(), "kilit");
        setContentView(web);
        web.loadUrl("file:///android_asset/index.html");
    }

    @Override public void onWindowFocusChanged(boolean focus) {
        super.onWindowFocusChanged(focus);
        if (focus) web.setSystemUiVisibility(View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY | View.SYSTEM_UI_FLAG_FULLSCREEN
                | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION | View.SYSTEM_UI_FLAG_LAYOUT_STABLE
                | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION);
    }

    @Override public void onBackPressed() {
        web.evaluateJavascript("geri()", r -> { 
            if ("true".equals(r)) return;
            if (kilitli) web.evaluateJavascript("cikisIste()", null); else finish();
        });
    }

    @Override protected void onPause() { super.onPause(); web.onPause(); }
    @Override protected void onResume() { super.onResume(); web.onResume(); }
}
