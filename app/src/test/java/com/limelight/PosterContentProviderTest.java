package com.limelight;

import android.content.Context;
import android.content.pm.ProviderInfo;
import android.net.Uri;
import android.os.ParcelFileDescriptor;

import androidx.test.core.app.ApplicationProvider;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;

import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

@Config(sdk = {33})
@RunWith(RobolectricTestRunner.class)
public class PosterContentProviderTest {

    private static final String VALID_UUID = "123e4567-e89b-12d3-a456-426614174000";

    private Context context;
    private PosterContentProvider provider;

    @Before
    public void setUp() {
        context = ApplicationProvider.getApplicationContext();
        provider = new PosterContentProvider();
        ProviderInfo info = new ProviderInfo();
        info.authority = PosterContentProvider.AUTHORITY;
        provider.attachInfo(context, info);
        assertTrue(provider.onCreate());
    }

    @Test
    public void validPosterCanBeOpened() throws IOException {
        File poster = createPoster(VALID_UUID, 42);
        assertTrue(poster.isFile());

        try (ParcelFileDescriptor descriptor = provider.openFile(
                PosterContentProvider.createBoxArtUri(VALID_UUID, "42"), "r")) {
            assertNotNull(descriptor);
        }
    }

    @Test(expected = FileNotFoundException.class)
    public void invalidUuidIsRejected() throws FileNotFoundException {
        provider.openFile(PosterContentProvider.createBoxArtUri("../../files", "42"), "r");
    }

    @Test(expected = FileNotFoundException.class)
    public void nonNumericAppIdIsRejected() throws FileNotFoundException {
        provider.openFile(PosterContentProvider.createBoxArtUri(VALID_UUID, "not-an-int"), "r");
    }

    @Test(expected = FileNotFoundException.class)
    public void negativeAppIdIsRejected() throws FileNotFoundException {
        provider.openFile(PosterContentProvider.createBoxArtUri(VALID_UUID, "-1"), "r");
    }

    @Test(expected = FileNotFoundException.class)
    public void unknownPathIsRejected() throws FileNotFoundException {
        provider.openFile(Uri.parse("content://" + PosterContentProvider.AUTHORITY + "/other/" + VALID_UUID + "/42"), "r");
    }

    @Test(expected = FileNotFoundException.class)
    public void missingPosterIsRejected() throws FileNotFoundException {
        provider.openFile(PosterContentProvider.createBoxArtUri(VALID_UUID, "99"), "r");
    }

    private File createPoster(String uuid, int appId) throws IOException {
        File dir = new File(context.getCacheDir(), "boxart/" + uuid);
        if (!dir.exists() && !dir.mkdirs()) {
            throw new IOException("Unable to create " + dir);
        }
        File poster = new File(dir, appId + ".png");
        try (FileOutputStream out = new FileOutputStream(poster)) {
            out.write(new byte[]{1, 2, 3});
        }
        return poster;
    }
}
