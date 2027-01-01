package n1.mysapansa.sharkart.evo;

import android.app.job.JobParameters;
import android.app.job.JobService;

public class UpdateJob extends JobService {
    @Override public boolean onStartJob(final JobParameters params) {
        new Thread(new Runnable() { @Override public void run() {
            Updater.Release r = Updater.check(UpdateJob.this);
            if (r != null) Updater.notify(UpdateJob.this, r);
            jobFinished(params, false);
        }}).start();
        return true;
    }
    @Override public boolean onStopJob(JobParameters params) { return true; }
}
