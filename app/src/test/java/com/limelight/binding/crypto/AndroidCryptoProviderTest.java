package com.limelight.binding.crypto;

import android.content.Context;

import androidx.test.core.app.ApplicationProvider;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.security.cert.X509Certificate;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

@Config(sdk = {33})
@RunWith(RobolectricTestRunner.class)
public class AndroidCryptoProviderTest {

    private Context context;

    @Before
    public void setUp() throws IOException {
        context = ApplicationProvider.getApplicationContext();
        deleteRecursively(new File(context.getNoBackupFilesDir(), "client.key"));
        deleteRecursively(new File(context.getNoBackupFilesDir(), "client.crt"));
        deleteRecursively(new File(context.getFilesDir(), "client.key"));
        deleteRecursively(new File(context.getFilesDir(), "client.crt"));
    }

    @Test
    public void generatedIdentityIsStoredOutsideBackup() {
        AndroidCryptoProvider provider = new AndroidCryptoProvider(context);

        X509Certificate certificate = provider.getClientCertificate();
        assertNotNull("Certificate should be generated", certificate);
        assertNotNull("Private key should be generated", provider.getClientPrivateKey());

        assertTrue(new File(context.getNoBackupFilesDir(), "client.key").isFile());
        assertTrue(new File(context.getNoBackupFilesDir(), "client.crt").isFile());
        assertFalse("Private key must not be in the backup-enabled files dir",
                new File(context.getFilesDir(), "client.key").exists());
        assertFalse("Certificate must not be in the backup-enabled files dir",
                new File(context.getFilesDir(), "client.crt").exists());
    }

    @Test
    public void legacyIdentityIsMigratedWithoutChangingIt() throws Exception {
        // Generate a valid identity, then simulate the pre-1.0.4 layout by moving
        // it to the backup-enabled files directory.
        AndroidCryptoProvider original = new AndroidCryptoProvider(context);
        assertNotNull(original.getClientCertificate());

        File noBackupKey = new File(context.getNoBackupFilesDir(), "client.key");
        File noBackupCert = new File(context.getNoBackupFilesDir(), "client.crt");
        byte[] keyBytes = readAll(noBackupKey);
        byte[] certBytes = readAll(noBackupCert);

        File legacyKey = new File(context.getFilesDir(), "client.key");
        File legacyCert = new File(context.getFilesDir(), "client.crt");
        writeAll(legacyKey, keyBytes);
        writeAll(legacyCert, certBytes);
        assertTrue(noBackupKey.delete());
        assertTrue(noBackupCert.delete());

        AndroidCryptoProvider migrated = new AndroidCryptoProvider(context);
        assertNotNull("Migrated certificate should load", migrated.getClientCertificate());
        assertNotNull("Migrated private key should load", migrated.getClientPrivateKey());

        assertArrayEquals(certBytes, readAll(noBackupCert));
        assertArrayEquals(keyBytes, readAll(noBackupKey));
        assertFalse("Legacy key should be removed after migration", legacyKey.exists());
        assertFalse("Legacy certificate should be removed after migration", legacyCert.exists());
    }

    private static byte[] readAll(File file) throws IOException {
        byte[] data = new byte[(int) file.length()];
        try (FileInputStream in = new FileInputStream(file)) {
            int offset = 0;
            while (offset < data.length) {
                int read = in.read(data, offset, data.length - offset);
                if (read < 0) {
                    break;
                }
                offset += read;
            }
        }
        return data;
    }

    private static void writeAll(File file, byte[] data) throws IOException {
        File parent = file.getParentFile();
        if (parent != null) {
            //noinspection ResultOfMethodCallIgnored
            parent.mkdirs();
        }
        try (FileOutputStream out = new FileOutputStream(file)) {
            out.write(data);
        }
    }

    private static void deleteRecursively(File file) {
        if (file == null || !file.exists()) {
            return;
        }
        if (file.isDirectory()) {
            File[] children = file.listFiles();
            if (children != null) {
                for (File child : children) {
                    deleteRecursively(child);
                }
            }
        }
        //noinspection ResultOfMethodCallIgnored
        file.delete();
    }
}
