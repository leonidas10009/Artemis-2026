package com.limelight;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.view.ContextThemeWrapper;

import androidx.appcompat.view.menu.MenuBuilder;
import androidx.preference.Preference;
import androidx.preference.PreferenceManager;
import androidx.preference.PreferenceScreen;
import androidx.test.core.app.ApplicationProvider;

import com.limelight.preferences.WebLauncherPreference;
import com.limelight.utils.HelpLauncher;

import org.junit.BeforeClass;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.Shadows;
import org.robolectric.annotation.Config;
import org.robolectric.shadows.ShadowPackageManager;

@Config(sdk = {33})
@RunWith(RobolectricTestRunner.class)
public class SupportIntegrationTest {
    private static final String SUPPORT_URL = "https://buymeacoffee.com/leonidas10009";

    @BeforeClass
    public static void suppressInvalidIdLogs() {
        TestLogSuppressor.install();
    }

    @Test
    public void supportPreferenceIsPresentAndUsesSupportUrl() {
        Context base = ApplicationProvider.getApplicationContext();
        Context context = new ContextThemeWrapper(base, R.style.AppTheme);
        PreferenceManager manager = new PreferenceManager(context);
        PreferenceScreen screen = manager.inflateFromResource(context, R.xml.preferences, null);
        Preference support = screen.findPreference("option_support_project");
        assertNotNull("Support preference must be present", support);
        assertTrue(support instanceof WebLauncherPreference);
        assertEquals(context.getString(R.string.title_support_project), support.getTitle().toString());
        assertEquals(context.getString(R.string.summary_support_project), support.getSummary().toString());
    }

    @Test
    public void supportMenuEntryExists() {
        Activity activity = Robolectric.buildActivity(Activity.class).create().get();
        MenuBuilder menu = new MenuBuilder(activity);
        activity.getMenuInflater().inflate(R.menu.pc_view_menu, menu);
        assertNotNull("Support menu item must be present", menu.findItem(R.id.action_support));
        assertEquals(activity.getString(R.string.action_support),
                menu.findItem(R.id.action_support).getTitle().toString());
    }

    @Test
    public void launchSupportOpensSupportUrlInBrowser() {
        Activity activity = Robolectric.buildActivity(Activity.class).create().get();
        HelpLauncher.launchSupport(activity);

        Intent started = Shadows.shadowOf(activity).getNextStartedActivity();
        assertNotNull(started);
        assertEquals(Intent.ACTION_VIEW, started.getAction());
        assertEquals(Uri.parse(SUPPORT_URL), started.getData());
    }

    @Test
    public void launchSupportUsesWebViewFallbackOnLeanback() {
        Activity activity = Robolectric.buildActivity(Activity.class).create().get();
        ShadowPackageManager packageManager = Shadows.shadowOf(activity.getPackageManager());
        packageManager.setSystemFeature(PackageManager.FEATURE_LEANBACK, true);

        HelpLauncher.launchSupport(activity);

        Intent started = Shadows.shadowOf(activity).getNextStartedActivity();
        assertNotNull(started);
        assertNotNull(started.getComponent());
        assertEquals(HelpActivity.class.getName(), started.getComponent().getClassName());
        assertEquals(Uri.parse(SUPPORT_URL), started.getData());
    }
}
