package com.alikiyak.cufcuf;

import android.app.Activity;
import android.os.Bundle;
import android.speech.tts.TextToSpeech;
import android.view.View;
import android.view.WindowManager;
import android.webkit.JavascriptInterface;
import android.webkit.WebView;
import android.widget.Toast;

import java.util.Locale;

public class MainActivity extends Activity {
    private WebView web;
    private boolean kilitli;
    private TextToSpeech tts;
    private boolean sesHazir;
    private String bekleyen;

    /** Telefonun kendi Türkçe sesiyle konuşur. */
    private void sesiKur() {
        tts = new TextToSpeech(this, durum -> runOnUiThread(() -> {
            if (tts == null) return;
            int d = durum == TextToSpeech.SUCCESS ? tts.setLanguage(new Locale("tr", "TR")) : TextToSpeech.LANG_NOT_SUPPORTED;
            if (d == TextToSpeech.LANG_MISSING_DATA || d == TextToSpeech.LANG_NOT_SUPPORTED) {
                Toast.makeText(this, "Telefonda Türkçe ses yok. Ayarlar > Metin okuma bölümünden Türkçe sesi indir.", Toast.LENGTH_LONG).show();
                return;
            }
            tts.setSpeechRate(0.9f);
            sesHazir = true;
            if (bekleyen != null) { konus(bekleyen, true); bekleyen = null; }
        }));
    }

    private void konus(String metin, boolean kes) {
        if (tts == null) return;
        if (!sesHazir) { bekleyen = metin.isEmpty() ? null : metin; return; }
        if (metin.isEmpty()) { tts.stop(); return; }
        tts.speak(metin, kes ? TextToSpeech.QUEUE_FLUSH : TextToSpeech.QUEUE_ADD, null, "cufcuf");
    }

    /** Çocuk kilidi: ekranı uygulamaya sabitler. */
    private class Kilit {
        @JavascriptInterface public void ayar(boolean acik) {
            runOnUiThread(() -> {
                kilitli = acik;
                try { if (acik) startLockTask(); else stopLockTask(); } catch (RuntimeException ignored) { }
            });
        }
        @JavascriptInterface public void soyle(String metin, boolean kes) {
            runOnUiThread(() -> konus(metin, kes));
        }
        /** İngilizce sayılar; konuşmadan sonra dil yine Türkçe olur. */
        @JavascriptInterface public void soyleEn(String metin, boolean kes) {
            runOnUiThread(() -> {
                if (tts == null || !sesHazir) return;
                int d = tts.setLanguage(Locale.US);
                if (d == TextToSpeech.LANG_MISSING_DATA || d == TextToSpeech.LANG_NOT_SUPPORTED)
                    Toast.makeText(MainActivity.this, "Telefonda İngilizce ses yok. Ayarlar > Metin okuma bölümünden indir.", Toast.LENGTH_LONG).show();
                else konus(metin, kes);
                tts.setLanguage(new Locale("tr", "TR"));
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
        sesiKur();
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

    @Override protected void onPause() { super.onPause(); web.onPause(); if (tts != null) tts.stop(); }
    @Override protected void onDestroy() {
        if (tts != null) { tts.shutdown(); tts = null; }
        super.onDestroy();
    }
    @Override protected void onResume() { super.onResume(); web.onResume(); }
}
