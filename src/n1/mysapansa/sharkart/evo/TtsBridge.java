package n1.mysapansa.sharkart.evo;

import android.app.Activity;
import android.os.Bundle;
import android.speech.tts.TextToSpeech;
import android.speech.tts.UtteranceProgressListener;
import android.webkit.JavascriptInterface;
import android.webkit.WebView;
import android.widget.Toast;
import java.util.HashMap;
import java.util.Locale;

public class TtsBridge implements TextToSpeech.OnInitListener {
    private final Activity app;
    private final WebView web;
    private final TextToSpeech tts;
    private boolean ready, dead;
    private Runnable waiting;

    TtsBridge(Activity a, WebView w) { app = a; web = w; tts = new TextToSpeech(a, this); }

    @Override public void onInit(final int status) {
        app.runOnUiThread(new Runnable() { @Override public void run() {
            ready = status == TextToSpeech.SUCCESS;
            dead = !ready;
            if (ready) tts.setOnUtteranceProgressListener(new UtteranceProgressListener() {
                @Override public void onStart(String id) { if (id.endsWith("-first")) send(id, "start"); }
                @Override public void onDone(String id) { if (id.endsWith("-last")) send(id, "end"); }
                @Override public void onError(String id) { send(id, "error"); }
            });
            if (waiting != null) { waiting.run(); waiting = null; }
        }});
    }
    private void send(String id, String type) {
        final String js = "window.__tts&&window.__tts.event('" + id.split("-")[0].replaceAll("\\D", "") + "','" + type + "')";
        app.runOnUiThread(new Runnable() { @Override public void run() { web.evaluateJavascript(js, null); } });
    }
    @JavascriptInterface public void speak(final String id, final String text, final String lang, final float rate, final float pitch, final float volume) {
        app.runOnUiThread(new Runnable() { @Override public void run() {
            final Runnable job = new Runnable() { @Override public void run() { say(id, text, lang, rate, pitch, volume); } };
            if (ready || dead) job.run(); else waiting = job;
        }});
    }
    private void say(String id, String text, String lang, float rate, float pitch, float volume) {
        if (dead) {
            Toast.makeText(app, "Mesin suara HP belum aktif. Periksa pengaturan Text-to-Speech.", Toast.LENGTH_LONG).show();
            send(id, "error");
            return;
        }
        if (tts.setLanguage(Locale.forLanguageTag(lang.replace('_', '-'))) < 0) tts.setLanguage(Locale.getDefault());
        tts.setSpeechRate(rate);
        tts.setPitch(pitch);
        Bundle p = new Bundle();
        p.putFloat(TextToSpeech.Engine.KEY_PARAM_VOLUME, volume);
        int max = 3500, start = 0, part = 0;
        do {
            int end = Math.min(start + max, text.length());
            if (end < text.length()) { int space = text.lastIndexOf(' ', end); if (space > start) end = space; }
            boolean last = end >= text.length();
            String key = id + "-" + part + (part == 0 ? "-first" : "") + (last ? "-last" : "");
            tts.speak(text.substring(start, end), part == 0 ? TextToSpeech.QUEUE_FLUSH : TextToSpeech.QUEUE_ADD, p, key);
            start = end; part++;
        } while (start < text.length());
    }
    @JavascriptInterface public void stop() {
        app.runOnUiThread(new Runnable() { @Override public void run() { waiting = null; tts.stop(); } });
    }
    void shutdown() { tts.stop(); tts.shutdown(); }
}
