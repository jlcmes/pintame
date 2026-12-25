package io.github.jlcmes.pintame;

import android.app.Activity;
import android.content.ActivityNotFoundException;
import android.content.ContentValues;
import android.content.Intent;
import android.graphics.Insets;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.provider.MediaStore;
import android.util.Base64;
import android.view.View;
import android.view.WindowInsets;
import android.view.WindowInsetsController;
import android.view.WindowManager;
import android.webkit.JavascriptInterface;
import android.webkit.RenderProcessGoneDetail;
import android.webkit.ValueCallback;
import android.webkit.WebChromeClient;
import android.webkit.WebResourceRequest;
import android.webkit.WebResourceResponse;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.FrameLayout;
import android.window.OnBackInvokedDispatcher;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.OutputStream;

/** Muestra el juego, que va dentro de la app, a pantalla completa y sin conexión. */
public class MainActivity extends Activity {
    private static final String HOST = "appassets.androidplatform.net";
    private static final int FOTO = 1, GUARDAR = 2;
    private WebView web;
    private ValueCallback<Uri[]> alElegir;
    private byte[] pendiente;

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        if (Build.VERSION.SDK_INT >= 30) {
            getWindow().setDecorFitsSystemWindows(false);
            getWindow().getAttributes().layoutInDisplayCutoutMode =
                    WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_ALWAYS;
        }
        FrameLayout raiz = new FrameLayout(this);
        raiz.setBackgroundColor(getColor(R.color.fondo));
        web = new WebView(this);
        web.setBackgroundColor(getColor(R.color.fondo));
        web.setOverScrollMode(View.OVER_SCROLL_NEVER);
        raiz.addView(web);
        setContentView(raiz);
        if (Build.VERSION.SDK_INT >= 30) raiz.setOnApplyWindowInsetsListener((v, i) -> {
            // Deja libres la muesca de la cámara y las barras del sistema mientras se ven.
            Insets m = i.getInsets(WindowInsets.Type.displayCutout() | WindowInsets.Type.systemBars());
            v.setPadding(m.left, m.top, m.right, m.bottom);
            return WindowInsets.CONSUMED;
        });

        web.getSettings().setJavaScriptEnabled(true);
        web.getSettings().setDomStorageEnabled(true);
        web.getSettings().setAllowFileAccess(false);
        web.getSettings().setAllowContentAccess(false);
        web.getSettings().setTextZoom(100);
        web.addJavascriptInterface(new Puente(), "Pintame");
        web.setWebViewClient(new WebViewClient() {
            @Override
            public WebResourceResponse shouldInterceptRequest(WebView v, WebResourceRequest r) {
                Uri u = r.getUrl();
                if ("data".equals(u.getScheme()) || "blob".equals(u.getScheme())) return null;
                String p = u.getPath();
                if (HOST.equals(u.getHost()) && p != null && p.length() > 1) {
                    try {
                        return new WebResourceResponse(tipo(p), p.endsWith(".html") ? "utf-8" : null,
                                getAssets().open(p.substring(1)));
                    } catch (IOException ignorado) { /* no existe: 404 */ }
                }
                return new WebResourceResponse("text/plain", "utf-8", 404, "Not Found", null,
                        new ByteArrayInputStream(new byte[0]));
            }

            @Override
            public boolean shouldOverrideUrlLoading(WebView v, WebResourceRequest r) {
                return true; // el juego nunca sale de su página
            }

            @Override
            public boolean onRenderProcessGone(WebView v, RenderProcessGoneDetail d) {
                v.destroy();
                web = null;
                recreate();
                return true;
            }
        });
        web.setWebChromeClient(new WebChromeClient() {
            @Override
            public boolean onShowFileChooser(WebView v, ValueCallback<Uri[]> cb, FileChooserParams p) {
                if (alElegir != null) alElegir.onReceiveValue(null);
                alElegir = cb;
                try {
                    startActivityForResult(p.createIntent(), FOTO);
                } catch (ActivityNotFoundException e) {
                    alElegir = null;
                    return false;
                }
                return true;
            }
        });
        if (Build.VERSION.SDK_INT >= 33) getOnBackInvokedDispatcher().registerOnBackInvokedCallback(
                OnBackInvokedDispatcher.PRIORITY_DEFAULT, this::atras);
        web.loadUrl("https://" + HOST + "/index.html");
    }

    private static String tipo(String p) {
        if (p.endsWith(".html")) return "text/html";
        if (p.endsWith(".png")) return "image/png";
        if (p.endsWith(".woff2")) return "font/woff2";
        return "application/octet-stream";
    }

    /** Atrás cierra la pantalla abierta (dibujos, foto) y, si no hay ninguna, sale. */
    private void atras() {
        if (web == null) { finish(); return; }
        web.evaluateJavascript("!!(window.pintameAtras&&pintameAtras())", r -> { if (!"true".equals(r)) finish(); });
    }

    // Solo para Android 12 y anteriores; desde Android 13 se usa el registro de onCreate.
    @Override
    @android.annotation.SuppressLint("GestureBackNavigation")
    @SuppressWarnings("deprecation")
    public void onBackPressed() { atras(); }

    @Override
    @SuppressWarnings("deprecation")
    public void onWindowFocusChanged(boolean foco) {
        super.onWindowFocusChanged(foco);
        if (!foco) return;
        if (Build.VERSION.SDK_INT >= 30) {
            WindowInsetsController c = getWindow().getInsetsController();
            if (c == null) return;
            c.setSystemBarsBehavior(WindowInsetsController.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE);
            c.hide(WindowInsets.Type.systemBars());
        } else getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
                | View.SYSTEM_UI_FLAG_FULLSCREEN | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION);
    }

    @Override protected void onPause() { if (web != null) web.onPause(); super.onPause(); }
    @Override protected void onResume() { super.onResume(); if (web != null) web.onResume(); }
    @Override protected void onDestroy() { if (web != null) { web.destroy(); web = null; } super.onDestroy(); }

    @Override
    protected void onActivityResult(int que, int res, Intent d) {
        super.onActivityResult(que, res, d);
        if (que == FOTO && alElegir != null) {
            alElegir.onReceiveValue(WebChromeClient.FileChooserParams.parseResult(res, d));
            alElegir = null;
        } else if (que == GUARDAR && pendiente != null) {
            byte[] png = pendiente;
            pendiente = null;
            if (res == RESULT_OK && d != null && d.getData() != null) escribir(d.getData(), png);
        }
    }

    private boolean escribir(Uri u, byte[] png) {
        try (OutputStream o = getContentResolver().openOutputStream(u)) {
            if (o == null) throw new IOException();
            o.write(png);
            aviso("Dibujo guardado");
            return true;
        } catch (IOException e) {
            aviso("No se ha podido guardar");
            return false;
        }
    }

    private void aviso(String t) {
        runOnUiThread(() -> { if (web != null) web.evaluateJavascript("window.pintameAviso&&pintameAviso('" + t + "')", null); });
    }

    private class Puente {
        @JavascriptInterface
        public void guardar(String base64) {
            byte[] png = Base64.decode(base64, Base64.DEFAULT);
            String nombre = "pintame-" + System.currentTimeMillis() + ".png";
            if (Build.VERSION.SDK_INT >= 29) {
                ContentValues v = new ContentValues();
                v.put(MediaStore.Images.Media.DISPLAY_NAME, nombre);
                v.put(MediaStore.Images.Media.MIME_TYPE, "image/png");
                v.put(MediaStore.Images.Media.RELATIVE_PATH, Environment.DIRECTORY_PICTURES + "/Pintame");
                Uri u = getContentResolver().insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, v);
                if (u == null) aviso("No se ha podido guardar");
                else if (!escribir(u, png)) getContentResolver().delete(u, null, null);
            } else runOnUiThread(() -> {
                pendiente = png;
                try {
                    startActivityForResult(new Intent(Intent.ACTION_CREATE_DOCUMENT).addCategory(Intent.CATEGORY_OPENABLE)
                            .setType("image/png").putExtra(Intent.EXTRA_TITLE, nombre), GUARDAR);
                } catch (ActivityNotFoundException e) {
                    pendiente = null;
                    aviso("No se ha podido guardar");
                }
            });
        }
    }
}
