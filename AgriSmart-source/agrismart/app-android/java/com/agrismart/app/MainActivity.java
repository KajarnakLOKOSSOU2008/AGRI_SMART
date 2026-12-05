package com.agrismart.app;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.VibrationEffect;
import android.os.Vibrator;
import android.view.Window;
import android.webkit.ValueCallback;
import android.webkit.WebChromeClient;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.Toast;

/**
 * AgriSmart — wrapper Android du prototype hackathon.
 * Charge l'application HTML (assets/app/index.html) dans une WebView,
 * expose un pont JS minimal (vibration, toast) et gère la sélection
 * de photos pour le diagnostic des plantes.
 *
 * NB : toutes les classes sont nommées (pas de classes anonymes) pour
 * rester compatible avec les pipelines d8 minimalistes.
 */
public class MainActivity extends Activity {

    private WebView webView;
    private ValueCallback<Uri[]> filePathCallback;
    private static final int FILE_CHOOSER_REQUEST = 1001;

    @SuppressLint("SetJavaScriptEnabled")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        webView = new WebView(this);
        setContentView(webView);

        Window w = getWindow();
        w.setStatusBarColor(0xFF0B1512);

        WebSettings s = webView.getSettings();
        s.setJavaScriptEnabled(true);
        s.setDomStorageEnabled(true);
        s.setAllowFileAccess(true);
        s.setAllowContentAccess(true);
        s.setAllowUniversalAccessFromFileURLs(true);
        s.setMediaPlaybackRequiresUserGesture(false);
        s.setCacheMode(WebSettings.LOAD_DEFAULT);
        s.setTextZoom(100);

        webView.setWebViewClient(new AgriWebViewClient());
        webView.setWebChromeClient(new AgriWebChromeClient(this));
        webView.addJavascriptInterface(new JsBridge(this), "Android");
        webView.loadUrl("file:///android_asset/app/index.html");
    }

    /** Client WebView par défaut (garde la navigation dans l'app). */
    static class AgriWebViewClient extends WebViewClient { }

    /** Chrome client gérant l'entrée de type fichier (photo de feuille). */
    static class AgriWebChromeClient extends WebChromeClient {
        private final MainActivity activity;

        AgriWebChromeClient(MainActivity activity) {
            this.activity = activity;
        }

        @Override
        public boolean onShowFileChooser(WebView view, ValueCallback<Uri[]> callback,
                                         FileChooserParams params) {
            ValueCallback<Uri[]> pending = activity.filePathCallback;
            if (pending != null) {
                pending.onReceiveValue(null);
            }
            activity.filePathCallback = callback;
            Intent intent = new Intent(Intent.ACTION_GET_CONTENT);
            intent.addCategory(Intent.CATEGORY_OPENABLE);
            String type = "image/*";
            if (params != null && params.getAcceptTypes() != null
                    && params.getAcceptTypes().length > 0
                    && params.getAcceptTypes()[0] != null) {
                type = params.getAcceptTypes()[0];
            }
            intent.setType(type);
            Intent chooser = Intent.createChooser(intent, "Choisir une photo de feuille");
            try {
                activity.startActivityForResult(chooser, FILE_CHOOSER_REQUEST);
            } catch (Exception e) {
                activity.filePathCallback = null;
                return false;
            }
            return true;
        }
    }

    /** Pont JavaScript : l'application appelle Android.vibrate(ms) et Android.toast(msg). */
    static class JsBridge {
        private final MainActivity activity;

        JsBridge(MainActivity activity) {
            this.activity = activity;
        }

        @android.webkit.JavascriptInterface
        public void vibrate(final int ms) {
            try {
                Vibrator v = (Vibrator) activity.getSystemService(VIBRATOR_SERVICE);
                if (v == null) {
                    return;
                }
                int duration = Math.max(10, Math.min(ms, 500));
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    v.vibrate(VibrationEffect.createOneShot(duration,
                            VibrationEffect.DEFAULT_AMPLITUDE));
                } else {
                    v.vibrate(duration);
                }
            } catch (Exception ignored) {
                // vibration indisponible sur cet appareil
            }
        }

        @android.webkit.JavascriptInterface
        public void toast(final String msg) {
            activity.runOnUiThread(new UiToast(activity, msg));
        }
    }

    /** Runnable nommé affichant un toast sur le thread UI. */
    static class UiToast implements Runnable {
        private final MainActivity activity;
        private final String msg;

        UiToast(MainActivity activity, String msg) {
            this.activity = activity;
            this.msg = msg;
        }

        @Override
        public void run() {
            Toast.makeText(activity, msg, Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        if (requestCode == FILE_CHOOSER_REQUEST) {
            Uri[] results = null;
            if (resultCode == RESULT_OK && data != null && data.getData() != null) {
                results = new Uri[]{data.getData()};
            }
            if (filePathCallback != null) {
                filePathCallback.onReceiveValue(results);
                filePathCallback = null;
            }
        } else {
            super.onActivityResult(requestCode, resultCode, data);
        }
    }

    @Override
    public void onBackPressed() {
        if (webView != null && webView.canGoBack()) {
            webView.goBack();
        } else {
            super.onBackPressed();
        }
    }
}
