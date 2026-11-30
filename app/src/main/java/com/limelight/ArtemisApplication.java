package com.limelight;

import android.app.Application;
import android.widget.Toast;

import com.limelight.profiles.ProfilesManager;

public class ArtemisApplication extends Application {
    @Override
    public void onCreate() {
        super.onCreate();
        ProfilesManager profilesManager = ProfilesManager.getInstance();
        if (!profilesManager.load(this)) {
            // Application.onCreate can run in a JVM/Robolectric test without an
            // attached base context. Never let a best-effort warning crash startup.
            if (getBaseContext() != null) {
                Toast.makeText(this, R.string.profile_manager_failed_to_load, Toast.LENGTH_LONG).show();
            } else {
                LimeLog.warning("ProfilesManager failed to load and no base context is available");
            }
        }
    }
}
