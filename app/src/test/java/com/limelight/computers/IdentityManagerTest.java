package com.limelight.computers;

import android.content.Context;

import androidx.test.core.app.ApplicationProvider;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

@Config(sdk = {33})
@RunWith(RobolectricTestRunner.class)
public class IdentityManagerTest {

    private Context context;
    private File noBackupFile;
    private File legacyFile;

    @Before
    public void setUp() {
        context = ApplicationProvider.getApplicationContext();
        noBackupFile = new File(context.getNoBackupFilesDir(), "uniqueid");
        legacyFile = new File(context.getFilesDir(), "uniqueid");
        //noinspection ResultOfMethodCallIgnored
        noBackupFile.delete();
        //noinspection ResultOfMethodCallIgnored
        legacyFile.delete();
    }

    @Test
    public void generatedUidIsStableAndStoredOutsideBackup() {
        IdentityManager first = new IdentityManager(context);
        String uid = first.getUniqueId();

        assertTrue("UID should be 16 lowercase hex characters", uid.matches("[0-9a-f]{16}"));
        assertTrue(noBackupFile.isFile());
        assertFalse(legacyFile.exists());

        IdentityManager second = new IdentityManager(context);
        assertEquals(uid, second.getUniqueId());
    }

    @Test
    public void legacyUidIsMigratedWithoutChangingItsValue() throws IOException {
        String legacyUid = "0123456789abcdef";
        writeAll(legacyFile, legacyUid);

        IdentityManager manager = new IdentityManager(context);

        assertEquals(legacyUid, manager.getUniqueId());
        assertTrue(noBackupFile.isFile());
        assertFalse("Legacy UID should be removed after migration", legacyFile.exists());
    }

    @Test
    public void invalidLegacyUidIsReplacedWithAValidOne() throws IOException {
        writeAll(legacyFile, "not-a-valid-uid");

        IdentityManager manager = new IdentityManager(context);

        assertTrue(manager.getUniqueId().matches("[0-9a-f]{16}"));
        assertTrue(noBackupFile.isFile());
    }

    private static void writeAll(File file, String value) throws IOException {
        File parent = file.getParentFile();
        if (parent != null) {
            //noinspection ResultOfMethodCallIgnored
            parent.mkdirs();
        }
        try (FileOutputStream out = new FileOutputStream(file)) {
            out.write(value.getBytes(StandardCharsets.US_ASCII));
        }
    }
}
