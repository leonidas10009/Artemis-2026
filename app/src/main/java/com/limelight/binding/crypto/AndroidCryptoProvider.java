package com.limelight.binding.crypto;

import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.StringWriter;
import java.math.BigInteger;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.KeyFactory;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.NoSuchAlgorithmException;
import java.security.PrivateKey;
import java.security.Provider;
import java.security.SecureRandom;
import java.security.Signature;
import java.security.cert.CertificateException;
import java.security.cert.CertificateFactory;
import java.security.cert.X509Certificate;
import java.security.spec.InvalidKeySpecException;
import java.security.spec.PKCS8EncodedKeySpec;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

import org.bouncycastle.asn1.x500.X500Name;
import org.bouncycastle.asn1.x500.X500NameBuilder;
import org.bouncycastle.asn1.x500.style.BCStyle;
import org.bouncycastle.asn1.x509.SubjectPublicKeyInfo;
import org.bouncycastle.cert.X509v3CertificateBuilder;
import org.bouncycastle.cert.jcajce.JcaX509CertificateConverter;
import org.bouncycastle.jce.provider.BouncyCastleProvider;
import org.bouncycastle.openssl.jcajce.JcaPEMWriter;
import org.bouncycastle.operator.ContentSigner;
import org.bouncycastle.operator.jcajce.JcaContentSignerBuilder;

import android.annotation.SuppressLint;
import android.content.Context;
import android.util.Base64;

import com.limelight.LimeLog;
import com.limelight.nvstream.http.LimelightCryptoProvider;

public class AndroidCryptoProvider implements LimelightCryptoProvider {

    private static final String CERT_FILE_NAME = "client.crt";
    private static final String KEY_FILE_NAME = "client.key";

    private final File certFile;
    private final File keyFile;

    private X509Certificate cert;
    private PrivateKey key;
    private byte[] pemCertBytes;

    private static final Object globalCryptoLock = new Object();

    private static final Provider bcProvider = new BouncyCastleProvider();

    public AndroidCryptoProvider(Context c) {
        // The client private key is a credential. Keep it out of Android Auto
        // Backup and device-to-device transfer by storing it in the no-backup
        // directory. Existing installations are migrated on first use.
        File noBackupCert = new File(c.getNoBackupFilesDir(), CERT_FILE_NAME);
        File noBackupKey = new File(c.getNoBackupFilesDir(), KEY_FILE_NAME);
        File legacyCert = new File(c.getFilesDir(), CERT_FILE_NAME);
        File legacyKey = new File(c.getFilesDir(), KEY_FILE_NAME);

        migrateLegacyIdentityFiles(legacyCert, noBackupCert, legacyKey, noBackupKey);

        if (noBackupCert.isFile() && noBackupKey.isFile()) {
            certFile = noBackupCert;
            keyFile = noBackupKey;
        } else if (legacyCert.isFile() && legacyKey.isFile()) {
            // Migration failed (for example, a read-only no-backup directory).
            // Keep using the legacy pair rather than generating a new identity
            // and losing every pairing. The backup rules exclude these paths.
            certFile = legacyCert;
            keyFile = legacyKey;
            LimeLog.warning("Using legacy client identity because migration did not complete");
        } else {
            certFile = noBackupCert;
            keyFile = noBackupKey;
        }
    }

    private static void migrateLegacyIdentityFiles(File legacyCert, File noBackupCert,
                                                   File legacyKey, File noBackupKey) {
        copyFileIfMissing(legacyCert, noBackupCert);
        copyFileIfMissing(legacyKey, noBackupKey);
    }

    private static void copyFileIfMissing(File source, File target) {
        if (target.exists() || !source.isFile()) {
            return;
        }

        File parent = target.getParentFile();
        if (parent != null && !parent.exists() && !parent.mkdirs()) {
            LimeLog.warning("Unable to create identity directory: " + parent);
            return;
        }

        File temp = new File(target.getPath() + ".migrating");
        try {
            try (InputStream in = new FileInputStream(source);
                 FileOutputStream out = new FileOutputStream(temp)) {
                byte[] buffer = new byte[8192];
                int read;
                while ((read = in.read(buffer)) != -1) {
                    out.write(buffer, 0, read);
                }
                out.flush();
                out.getFD().sync();
            }

            if (!temp.renameTo(target)) {
                throw new IOException("Unable to rename " + temp + " to " + target);
            }

            LimeLog.info("Migrated legacy identity file " + source.getName() + " to no-backup storage");

            // Remove the old copy so it cannot be captured by Auto Backup on
            // devices that already had a backup scheduled. Failure is non-fatal:
            // the backup rules also exclude these paths.
            if (!source.delete()) {
                LimeLog.warning("Unable to delete legacy identity file " + source);
            }
        } catch (IOException e) {
            LimeLog.warning("Unable to migrate legacy identity file " + source + ": " + e.getMessage());
            //noinspection ResultOfMethodCallIgnored
            temp.delete();
        }
    }

    private byte[] loadFileToBytes(File f) {
        if (!f.exists()) {
            return null;
        }

        try (final FileInputStream fin = new FileInputStream(f)) {
            byte[] fileData = new byte[(int) f.length()];
            if (fin.read(fileData) != f.length()) {
                // Failed to read
                fileData = null;
            }
            return fileData;
        } catch (IOException e) {
            return null;
        }
    }

    private boolean loadCertKeyPair() {
        byte[] certBytes = loadFileToBytes(certFile);
        byte[] keyBytes = loadFileToBytes(keyFile);

        // If either file was missing, we definitely can't succeed
        if (certBytes == null || keyBytes == null) {
            LimeLog.info("Missing cert or key; need to generate a new one");
            return false;
        }

        try {
            CertificateFactory certFactory = CertificateFactory.getInstance("X.509", bcProvider);
            cert = (X509Certificate) certFactory.generateCertificate(new ByteArrayInputStream(certBytes));
            pemCertBytes = certBytes;
            KeyFactory keyFactory = KeyFactory.getInstance("RSA", bcProvider);
            key = keyFactory.generatePrivate(new PKCS8EncodedKeySpec(keyBytes));
        } catch (CertificateException e) {
            // May happen if the cert is corrupt
            LimeLog.warning("Corrupted certificate");
            return false;
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException(e);
        } catch (InvalidKeySpecException e) {
            // May happen if the key is corrupt
            LimeLog.warning("Corrupted key");
            return false;
        }

        // A certificate and key from different generations would fail pairing in a
        // confusing way. Verify they belong together before using them.
        if (!doesPrivateKeyMatchCertificate(cert, key)) {
            LimeLog.warning("Client certificate and private key do not match; generating a new identity");
            cert = null;
            key = null;
            pemCertBytes = null;
            return false;
        }

        return true;
    }

    private static boolean doesPrivateKeyMatchCertificate(X509Certificate certificate, PrivateKey privateKey) {
        try {
            byte[] challenge = new byte[32];
            new SecureRandom().nextBytes(challenge);

            Signature signer = Signature.getInstance("SHA256withRSA", bcProvider);
            signer.initSign(privateKey);
            signer.update(challenge);
            byte[] signature = signer.sign();

            Signature verifier = Signature.getInstance("SHA256withRSA", bcProvider);
            verifier.initVerify(certificate.getPublicKey());
            verifier.update(challenge);
            return verifier.verify(signature);
        } catch (GeneralSecurityException e) {
            LimeLog.warning("Unable to verify client identity: " + e.getMessage());
            return false;
        }
    }

    @SuppressLint("TrulyRandom")
    private boolean generateCertKeyPair() {
        byte[] snBytes = new byte[8];
        new SecureRandom().nextBytes(snBytes);

        KeyPair keyPair;
        try {
            KeyPairGenerator keyPairGenerator = KeyPairGenerator.getInstance("RSA", bcProvider);
            keyPairGenerator.initialize(2048);
            keyPair = keyPairGenerator.generateKeyPair();
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException(e);
        }

        Date now = new Date();

        // Expires in 20 years
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(now);
        calendar.add(Calendar.YEAR, 20);
        Date expirationDate = calendar.getTime();

        BigInteger serial = new BigInteger(snBytes).abs();

        X500NameBuilder nameBuilder = new X500NameBuilder(BCStyle.INSTANCE);
        nameBuilder.addRDN(BCStyle.CN, "NVIDIA GameStream Client");
        X500Name name = nameBuilder.build();

        X509v3CertificateBuilder certBuilder = new X509v3CertificateBuilder(name, serial, now, expirationDate, Locale.ENGLISH, name,
            SubjectPublicKeyInfo.getInstance(keyPair.getPublic().getEncoded()));

        try {
            ContentSigner sigGen = new JcaContentSignerBuilder("SHA256withRSA").setProvider(bcProvider).build(keyPair.getPrivate());
            cert = new JcaX509CertificateConverter().setProvider(bcProvider).getCertificate(certBuilder.build(sigGen));
            key = keyPair.getPrivate();
        } catch (Exception e) {
            throw new RuntimeException(e);
        }

        LimeLog.info("Generated a new key pair");

        // Save the resulting pair. If it cannot be persisted, do not pretend the
        // identity was generated: the next launch would create a different one and
        // pairing would be lost.
        if (!saveCertKeyPair()) {
            cert = null;
            key = null;
            pemCertBytes = null;
            return false;
        }

        return true;
    }

    private boolean saveCertKeyPair() {
        try {
            // Write the certificate in OpenSSL PEM format (important for the server)
            StringWriter strWriter = new StringWriter();
            try (final JcaPEMWriter pemWriter = new JcaPEMWriter(strWriter)) {
                pemWriter.writeObject(cert);
            }

            // Line endings MUST be UNIX for the PC to accept the cert properly
            String pemStr = strWriter.getBuffer().toString().replace("\r", "");

            writeFileAtomically(certFile, pemStr.getBytes(StandardCharsets.US_ASCII));
            writeFileAtomically(keyFile, key.getEncoded());

            LimeLog.info("Saved generated key pair to disk");
            return true;
        } catch (IOException e) {
            // This isn't good because it means we'll have
            // to re-pair next time
            LimeLog.warning("Unable to save generated key pair: " + e.getMessage());
            return false;
        }
    }

    private static void writeFileAtomically(File target, byte[] data) throws IOException {
        File parent = target.getParentFile();
        if (parent != null && !parent.exists() && !parent.mkdirs()) {
            throw new IOException("Unable to create directory " + parent);
        }

        File temp = new File(target.getPath() + ".tmp");
        try (final FileOutputStream out = new FileOutputStream(temp)) {
            out.write(data);
            out.flush();
            out.getFD().sync();
        }

        // Rename is atomic on the same filesystem. On platforms where rename
        // cannot replace an existing file, fall back to delete-then-rename.
        if (!temp.renameTo(target)) {
            if (!(target.exists() && target.delete() && temp.renameTo(target))) {
                //noinspection ResultOfMethodCallIgnored
                temp.delete();
                throw new IOException("Unable to rename " + temp + " to " + target);
            }
        }
    }

    public X509Certificate getClientCertificate() {
        // Use a lock here to ensure only one guy will be generating or loading
        // the certificate and key at a time
        synchronized (globalCryptoLock) {
            // Return a loaded cert if we have one
            if (cert != null) {
                return cert;
            }

            // No loaded cert yet, let's see if we have one on disk
            if (loadCertKeyPair()) {
                // Got one
                return cert;
            }

            // Try to generate a new key pair
            if (!generateCertKeyPair()) {
                // Failed
                return null;
            }

            // Load the generated pair
            loadCertKeyPair();
            return cert;
        }
    }

    public PrivateKey getClientPrivateKey() {
        // Use a lock here to ensure only one guy will be generating or loading
        // the certificate and key at a time
        synchronized (globalCryptoLock) {
            // Return a loaded key if we have one
            if (key != null) {
                return key;
            }

            // No loaded key yet, let's see if we have one on disk
            if (loadCertKeyPair()) {
                // Got one
                return key;
            }

            // Try to generate a new key pair
            if (!generateCertKeyPair()) {
                // Failed
                return null;
            }

            // Load the generated pair
            loadCertKeyPair();
            return key;
        }
    }

    public byte[] getPemEncodedClientCertificate() {
        synchronized (globalCryptoLock) {
            // Call our helper function to do the cert loading/generation for us
            getClientCertificate();

            // Return a cached value if we have it
            return pemCertBytes;
        }
    }

    @Override
    public String encodeBase64String(byte[] data) {
        return Base64.encodeToString(data, Base64.NO_WRAP);
    }
}
