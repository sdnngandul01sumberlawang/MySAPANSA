package n1.mysapansa.sharkart.evo;

import android.app.Notification;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.job.JobInfo;
import android.app.job.JobScheduler;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.os.Build;
import org.json.JSONObject;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;

/** Membandingkan versi terpasang dengan rilis terbaru di GitHub. */
final class Updater {
    static final String PAGE = "https://github.com/sdnngandul01sumberlawang/MySAPANSA/releases";
    private static final String API = "https://api.github.com/repos/sdnngandul01sumberlawang/MySAPANSA/releases/latest";

    static final class Release {
        String version, url;
    }

    /** Versi Play Store tidak boleh memperbarui diri dari luar toko. */
    static boolean fromStore(Context c) {
        try { c.getAssets().open("playstore").close(); return true; }
        catch (java.io.IOException e) { return false; }
    }

    /** Mengakses jaringan: jangan dipanggil di thread utama. Null jika tidak ada update. */
    static Release check(Context c) {
        if (fromStore(c)) return null;
        HttpURLConnection h = null;
        try {
            h = (HttpURLConnection) new URL(API).openConnection();
            h.setConnectTimeout(10000);
            h.setReadTimeout(10000);
            h.setRequestProperty("Accept", "application/vnd.github+json");
            h.setRequestProperty("User-Agent", "MySAPANSA");
            if (h.getResponseCode() != 200) return null;
            StringBuilder s = new StringBuilder();
            BufferedReader in = new BufferedReader(new InputStreamReader(h.getInputStream(), "UTF-8"));
            for (String line; (line = in.readLine()) != null;) s.append(line);
            in.close();
            JSONObject o = new JSONObject(s.toString());
            Release r = new Release();
            r.version = o.getString("tag_name");
            r.url = o.optString("html_url", PAGE);
            String mine = c.getPackageManager().getPackageInfo(c.getPackageName(), 0).versionName;
            return newer(r.version, mine) ? r : null;
        } catch (Exception e) {
            return null;
        } finally {
            if (h != null) h.disconnect();
        }
    }

    static boolean newer(String a, String b) {
        String[] x = a.replaceAll("^\\D+|\\D+$", "").split("\\D+");
        String[] y = b.replaceAll("^\\D+|\\D+$", "").split("\\D+");
        for (int i = 0; i < Math.max(x.length, y.length); i++) {
            int m = i < x.length && x[i].length() > 0 ? Integer.parseInt(x[i]) : 0;
            int n = i < y.length && y[i].length() > 0 ? Integer.parseInt(y[i]) : 0;
            if (m != n) return m > n;
        }
        return false;
    }

    /** Pengecekan berkala (kira-kira tiap 6 jam) walau aplikasi ditutup. */
    static void schedule(Context c) {
        JobScheduler js = (JobScheduler) c.getSystemService(Context.JOB_SCHEDULER_SERVICE);
        for (JobInfo job : js.getAllPendingJobs()) if (job.getId() == 1) return;
        js.schedule(new JobInfo.Builder(1, new ComponentName(c, UpdateJob.class))
            .setRequiredNetworkType(JobInfo.NETWORK_TYPE_ANY)
            .setPeriodic(6 * 60 * 60 * 1000L)
            .setPersisted(true)
            .build());
    }

    /** Satu notifikasi untuk tiap versi baru. */
    static void notify(Context c, Release r) {
        SharedPreferences p = c.getSharedPreferences("update", Context.MODE_PRIVATE);
        if (r.version.equals(p.getString("notified", ""))) return;
        try {
            NotificationManager nm = (NotificationManager) c.getSystemService(Context.NOTIFICATION_SERVICE);
            Notification.Builder b = new Notification.Builder(c);
            if (Build.VERSION.SDK_INT >= 26) {
                // Lewat refleksi karena SDK untuk membangun APK ini masih versi 23.
                Class<?> type = Class.forName("android.app.NotificationChannel");
                Object channel = type.getConstructor(String.class, CharSequence.class, int.class)
                    .newInstance("update", "Update aplikasi", 3);
                NotificationManager.class.getMethod("createNotificationChannel", type).invoke(nm, channel);
                Notification.Builder.class.getMethod("setChannelId", String.class).invoke(b, "update");
            }
            PendingIntent open = PendingIntent.getActivity(c, 0, new Intent(Intent.ACTION_VIEW, Uri.parse(r.url)),
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
            b.setSmallIcon(android.R.drawable.stat_sys_download_done)
                .setContentTitle("Update MySAPANSA tersedia")
                .setContentText("Versi " + r.version + ". Ketuk untuk mengunduh.")
                .setContentIntent(open)
                .setAutoCancel(true);
            nm.notify(1, b.build());
            if (Build.VERSION.SDK_INT < 33 || c.checkSelfPermission("android.permission.POST_NOTIFICATIONS") == 0)
                p.edit().putString("notified", r.version).apply();
        } catch (Exception e) { }
    }
}
