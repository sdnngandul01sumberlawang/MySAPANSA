package n1.mysapansa.sharkart.evo;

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

/** Satu gambar pembuka dengan efek memudar di latar hitam pekat. */
public class SplashView extends View {
    private static final long FADE = 700, MIN_SHOW = 2000;
    private Bitmap image;
    private final Paint paint = new Paint(Paint.FILTER_BITMAP_FLAG | Paint.ANTI_ALIAS_FLAG);
    private final RectF box = new RectF();
    private long start;
    private boolean ready, leaving;

    SplashView(Context c) {
        super(c);
        setClickable(true);
        setBackgroundColor(Color.BLACK);
        try {
            InputStream in = c.getAssets().open("splash.png");
            image = BitmapFactory.decodeStream(in);
            in.close();
        } catch (java.io.IOException e) { }
    }

    /** Dipanggil saat halaman siap. */
    void leave() { ready = true; }

    @Override protected void onDraw(Canvas canvas) {
        long now = SystemClock.uptimeMillis();
        if (start == 0) start = now;
        long time = now - start;
        float t = Math.min(1f, time / (float) FADE);

        if (image != null) {
            // Maksimal 82% lebar layar, sehingga ada jarak di kiri dan kanan.
            float scale = Math.min(getWidth() * 0.82f / image.getWidth(), getHeight() * 0.75f / image.getHeight());
            float w = image.getWidth() * scale, h = image.getHeight() * scale;
            box.set((getWidth() - w) / 2, (getHeight() - h) / 2, (getWidth() + w) / 2, (getHeight() + h) / 2);
            paint.setAlpha(Math.round(255 * t * t * (3 - 2 * t)));
            canvas.drawBitmap(image, null, box, paint);
        }

        if (ready && !leaving && time >= MIN_SHOW) {
            leaving = true;
            animate().alpha(0f).setDuration(FADE)
                .setInterpolator(new AccelerateDecelerateInterpolator())
                .withEndAction(new Runnable() { @Override public void run() {
                    if (getParent() != null) ((ViewGroup) getParent()).removeView(SplashView.this);
                }});
        }
        if (!leaving) postInvalidateOnAnimation();
    }
}
