package id.mysapansa.sharkart;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.RectF;
import android.os.SystemClock;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.AccelerateDecelerateInterpolator;
import java.io.InputStream;

/** Tiga logo bergantian dengan efek memudar di latar hitam pekat. */
public class SplashView extends View {
    private static final long FADE = 450, HOLD = 500, STEP = FADE + HOLD + FADE;
    private final Bitmap[] logos = new Bitmap[3];
    private final Paint paint = new Paint(Paint.FILTER_BITMAP_FLAG | Paint.ANTI_ALIAS_FLAG);
    private final RectF box = new RectF();
    private long start;
    private boolean ready, leaving;

    SplashView(Context c) {
        super(c);
        setClickable(true);
        setBackgroundColor(Color.BLACK);
        for (int i = 0; i < logos.length; i++) {
            try {
                InputStream in = c.getAssets().open("logo_" + (i + 1) + ".png");
                logos[i] = BitmapFactory.decodeStream(in);
                in.close();
            } catch (java.io.IOException e) { }
        }
    }

    /** Dipanggil saat halaman siap. Logo ketiga tetap diselesaikan dulu. */
    void leave() { ready = true; }

    private static float smooth(float t) {
        t = Math.max(0f, Math.min(1f, t));
        return t * t * (3 - 2 * t);
    }

    @Override protected void onDraw(Canvas canvas) {
        long now = SystemClock.uptimeMillis();
        if (start == 0) start = now;
        long time = now - start;
        int i = (int) Math.min(time / STEP, logos.length - 1);
        long local = time - i * STEP;
        float alpha = smooth(local / (float) FADE);
        // Logo terakhir bertahan sampai halaman siap, lalu memudar bersama layar.
        if (i < logos.length - 1) alpha = Math.min(alpha, smooth((STEP - local) / (float) FADE));

        Bitmap logo = logos[i];
        if (logo != null) {
            // Lebar maksimal 60% layar, sehingga ada jarak di kiri dan kanan.
            float scale = Math.min(getWidth() * 0.60f / logo.getWidth(), getHeight() * 0.40f / logo.getHeight());
            float w = logo.getWidth() * scale, h = logo.getHeight() * scale;
            box.set((getWidth() - w) / 2, (getHeight() - h) / 2, (getWidth() + w) / 2, (getHeight() + h) / 2);
            paint.setAlpha(Math.round(255 * alpha));
            canvas.drawBitmap(logo, null, box, paint);
        }

        if (ready && !leaving && time >= (logos.length - 1) * STEP + FADE + HOLD) {
            leaving = true;
            animate().alpha(0f).setDuration(600)
                .setInterpolator(new AccelerateDecelerateInterpolator())
                .withEndAction(new Runnable() { @Override public void run() {
                    if (getParent() != null) ((ViewGroup) getParent()).removeView(SplashView.this);
                }});
        }
        if (!leaving) postInvalidateOnAnimation();
    }
}
