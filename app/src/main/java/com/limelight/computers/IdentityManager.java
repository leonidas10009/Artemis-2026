package com.limelight.computers;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;
import java.util.Locale;

import com.limelight.LimeLog;

import android.content.Context;

public class IdentityManager {
    private static final String UNIQUE_ID_FILE_NAME = "uniqueid";
    private static final int UID_SIZE_IN_BYTES = 8;
    private static final int UID_HEX_LENGTH = UID_SIZE_IN_BYTES * 2;

    private String uniqueId;

    public IdentityManager(Context c) {
        uniqueId = loadUniqueId(c);
        if (uniqueId == null) {
            uniqueId = generateNewUniqueId(c);
        }

        LimeLog.info("UID is now: " + uniqueId);
    }

    public String getUniqueId() {
        return uniqueId;
    }

    private static File getNoBackupFile(Context c) {
        return new File(c.getNoBackupFilesDir(), UNIQUE_ID_FILE_NAME);
    }

    private static File getLegacyFile(Context c) {
        return new File(c.getFilesDir(), UNIQUE_ID_FILE_NAME);
    }

    private static String readUniqueId(File file) {
        if (!file.isFile()) {
            return null;
        }

        try (FileInputStream in = new FileInputStream(file)) {
            byte[] data = new byte[128];
            int length = in.read(data);
            if (length <= 0) {
                return null;
            }

            String value = new String(data, 0, length, StandardCharsets.US_ASCII).trim();
            if (value.length() != UID_HEX_LENGTH) {
                LimeLog.severe("UID file data is truncated or has an invalid length");
                return null;
            }

            for (int i = 0; i < value.length(); i++) {
                if (Character.digit(value.charAt(i), 16) < 0) {
                    LimeLog.severe("UID file contains non-hexadecimal data");
                    return null;
                }
            }

            return value;
        } catch (IOException e) {
            LimeLog.severe("Error while reading UID file: " + e.getMessage());
            return null;
        }
    }

    private static String loadUniqueId(Context c) {
        File noBackupFile = getNoBackupFile(c);
        String id = readUniqueId(noBackupFile);
        if (id != null) {
            return id;
        }

        // Migrate installations that stored the UID in the backup-enabled files
        // directory before the no-backup move. Keep the old value so existing hosts
        // continue to recognize this client.
        File legacyFile = getLegacyFile(c);
        String legacyId = readUniqueId(legacyFile);
        if (legacyId == null) {
            return null;
        }

        if (writeUniqueId(noBackupFile, legacyId)) {
            LimeLog.info("Migrated UID to no-backup storage");
            if (!legacyFile.delete()) {
                LimeLog.warning("Unable to delete legacy UID file " + legacyFile);
            }
        } else {
            LimeLog.warning("Unable to persist migrated UID; continuing with the legacy value");
        }

        return legacyId;
    }

    private static String generateNewUniqueId(Context c) {
        byte[] bytes = new byte[UID_SIZE_IN_BYTES];
        new SecureRandom().nextBytes(bytes);

        StringBuilder builder = new StringBuilder(UID_HEX_LENGTH);
        for (byte b : bytes) {
            builder.append(String.format(Locale.ROOT, "%02x", b & 0xFF));
        }

        String uidStr = builder.toString();
        if (!writeUniqueId(getNoBackupFile(c), uidStr)) {
            // We can return a UID even if I/O fails; the next launch will try again.
            LimeLog.severe("Unable to write UID file");
        }

        return uidStr;
    }

    private static boolean writeUniqueId(File target, String uidStr) {
        File parent = target.getParentFile();
        if (parent != null && !parent.exists() && !parent.mkdirs()) {
            LimeLog.severe("Unable to create UID directory " + parent);
            return false;
        }

        File temp = new File(target.getPath() + ".tmp");
        try (FileOutputStream out = new FileOutputStream(temp)) {
            out.write(uidStr.getBytes(StandardCharsets.US_ASCII));
            out.flush();
            out.getFD().sync();
        } catch (IOException e) {
            LimeLog.severe("Error while writing UID file: " + e.getMessage());
            //noinspection ResultOfMethodCallIgnored
            temp.delete();
            return false;
        }

        // Rename is atomic on the same filesystem; fall back to delete-then-rename
        // only when the platform cannot replace an existing file.
        if (!temp.renameTo(target)) {
            if (!(target.exists() && target.delete() && temp.renameTo(target))) {
                //noinspection ResultOfMethodCallIgnored
                temp.delete();
                return false;
            }
        }

        return true;
    }
}
