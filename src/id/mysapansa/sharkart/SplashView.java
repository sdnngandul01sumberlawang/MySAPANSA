package id.mysapansa.sharkart;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Movie;
import android.os.SystemClock;
import android.view.View;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;

/** Animasi pembuka berlatar hitam pekat. */
public class SplashView extends View {
    private Movie movie;
    private long start;

    SplashView(Context c) {
        super(c);
        setClickable(true);
        setLayerType(LAYER_TYPE_SOFTWARE, null);
        try {
            InputStream in = c.getAssets().open("splash.gif");
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            byte[] buf = new byte[16384];
            for (int n; (n = in.read(buf)) > 0;) out.write(buf, 0, n);
            in.close();
            byte[] data = out.toByteArray();
            movie = Movie.decodeByteArray(data, 0, data.length);
        } catch (java.io.IOException e) { }
    }

    @Override protected void onDraw(Canvas canvas) {
        canvas.drawColor(Color.BLACK);
        if (movie == null || movie.width() == 0) return;
        long now = SystemClock.uptimeMillis();
        if (start == 0) start = now;
        movie.setTime((int) ((now - start) % Math.max(movie.duration(), 1)));
        float scale = Math.min(getWidth() * 0.94f / movie.width(), getHeight() * 0.8f / movie.height());
        canvas.scale(scale, scale);
        movie.draw(canvas, (getWidth() / scale - movie.width()) / 2, (getHeight() / scale - movie.height()) / 2);
        postInvalidateOnAnimation();
    }
}
