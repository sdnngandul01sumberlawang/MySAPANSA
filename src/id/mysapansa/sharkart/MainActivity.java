package id.mysapansa.sharkart;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.DialogInterface;
import android.view.View;
import android.widget.*;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.webkit.*;

public class MainActivity extends Activity {
    private static final String HOME = "https://mysapansa.blogspot.com/";
    private WebView web;
    private ValueCallback<Uri[]> upload;
    private String lastUrl = HOME;
    private boolean failed;
    private TtsBridge voice;
    private SplashView splash;
    private String ttsJs = "";

    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        getWindow().setStatusBarColor(android.graphics.Color.BLACK);
        getWindow().setNavigationBarColor(android.graphics.Color.BLACK);
        getWindow().getDecorView().setSystemUiVisibility(0);
        web = new WebView(this);
        web.setFitsSystemWindows(true);
        android.widget.FrameLayout root = new android.widget.FrameLayout(this);
        root.addView(web);
        splash = new SplashView(this);
        root.addView(splash);
        setContentView(root);
        splash.postDelayed(new Runnable() { @Override public void run() { hideSplash(); } }, 12000);
        try {
            java.util.Scanner in = new java.util.Scanner(getAssets().open("tts.js"), "UTF-8").useDelimiter("\\A");
            ttsJs = in.next();
            in.close();
        } catch (java.io.IOException e) { }
        voice = new TtsBridge(this, web);
        web.addJavascriptInterface(voice, "AndroidTTS");
        WebSettings s = web.getSettings();
        s.setJavaScriptEnabled(true);
        s.setDomStorageEnabled(true);
        s.setMediaPlaybackRequiresUserGesture(false);
        s.setMixedContentMode(WebSettings.MIXED_CONTENT_COMPATIBILITY_MODE);
        CookieManager.getInstance().setAcceptThirdPartyCookies(web, true);
        setVolumeControlStream(android.media.AudioManager.STREAM_MUSIC);
        s.setUseWideViewPort(true);
        s.setLoadWithOverviewMode(true);
        s.setBuiltInZoomControls(true);
        s.setDisplayZoomControls(false);
        web.setWebViewClient(new WebViewClient() {
            @Override public void onPageStarted(WebView v, String url, android.graphics.Bitmap icon) {
                if (url.startsWith("http")) failed = false;
                voice.stop();
                v.evaluateJavascript(ttsJs, null);
            }
            @Override public boolean shouldOverrideUrlLoading(WebView v, String url) {
                if (url.startsWith("http://") || url.startsWith("https://")) return false;
                open(url);
                return true;
            }
            @Override public void onPageFinished(WebView v, String url) { hideSplash(); v.evaluateJavascript(ttsJs, null); }
            @Override public void onReceivedError(WebView v, int code, String desc, String url) {
                if (!url.equals(v.getUrl())) return;
                lastUrl = url;
                failed = true;
                hideSplash();
                String page = "<meta name='viewport' content='width=device-width'><body style='font-family:sans-serif;text-align:center;padding-top:30%'>"
                    + "<h3>Tidak dapat memuat halaman</h3><p>Periksa koneksi internet Anda.</p><a href='" + Uri.encode(lastUrl, ":/?&=#%") + "'>Coba lagi</a></body>";
                v.loadDataWithBaseURL(null, page, "text/html", "UTF-8", null);
            }
        });
        web.setWebChromeClient(new WebChromeClient() {
            @Override public void onProgressChanged(WebView v, int progress) { if (progress >= 90) hideSplash(); v.evaluateJavascript(ttsJs, null); }
            @Override public boolean onShowFileChooser(WebView v, ValueCallback<Uri[]> cb, FileChooserParams p) {
                if (upload != null) upload.onReceiveValue(null);
                upload = cb;
                try { startActivityForResult(p.createIntent(), 1); }
                catch (Exception e) { upload = null; return false; }
                return true;
            }
        });
        web.setDownloadListener(new DownloadListener() {
            @Override public void onDownloadStart(String url, String ua, String cd, String mime, long len) { open(url); }
        });
        if (state == null || web.restoreState(state) == null) web.loadUrl(HOME);
    }
    private void open(String url) {
        try { startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(url))); } catch (Exception e) { }
    }
    @Override protected void onActivityResult(int req, int res, Intent data) {
        if (req == 1 && upload != null) {
            upload.onReceiveValue(WebChromeClient.FileChooserParams.parseResult(res, data));
            upload = null;
        }
    }
    @Override protected void onSaveInstanceState(Bundle out) { super.onSaveInstanceState(out); web.saveState(out); }
    @Override public void onBackPressed() { showMenu(); }
    @Override protected void onPause() { voice.stop(); web.onPause(); super.onPause(); }
    @Override protected void onDestroy() { voice.shutdown(); super.onDestroy(); }
    @Override protected void onResume() { super.onResume(); web.onResume(); }
    private void hideSplash() {
        if (splash != null) splash.leave();
    }
    private static final String UPDATE_URL = "https://github.com/sdnngandul01sumberlawang/MySAPANSA/releases";

    private void showMenu() {
        LinearLayout row = new LinearLayout(this);
        int pad = Math.round(8 * getResources().getDisplayMetrics().density);
        row.setPadding(pad, pad, pad, pad);
        final AlertDialog d = new AlertDialog.Builder(this).setTitle("MySAPANSA")
            .setMessage("Apakah Anda ingin keluar?").setView(row).create();
        button(row, d, "Refresh", new Runnable() { @Override public void run() {
            web.stopLoading();
            if (failed) web.loadUrl(lastUrl); else web.reload();
        }});
        button(row, d, "Update", new Runnable() { @Override public void run() { open(UPDATE_URL); } });
        row.addView(new View(this), new LinearLayout.LayoutParams(0, 1, 1));
        final boolean back = web.canGoBack();
        button(row, d, back ? "Kembali" : "Tidak", new Runnable() { @Override public void run() { if (back) web.goBack(); } });
        button(row, d, "Keluar", new Runnable() { @Override public void run() { finish(); } });
        d.show();
    }
    private void button(LinearLayout row, final AlertDialog d, String text, final Runnable action) {
        Button b = new Button(this, null, android.R.attr.borderlessButtonStyle);
        b.setText(text);
        b.setAllCaps(false);
        b.setMinWidth(0);
        b.setMinimumWidth(0);
        int pad = Math.round(10 * getResources().getDisplayMetrics().density);
        b.setPadding(pad, 0, pad, 0);
        b.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { d.dismiss(); action.run(); }
        });
        row.addView(b, new LinearLayout.LayoutParams(-2, -2));
    }
}
