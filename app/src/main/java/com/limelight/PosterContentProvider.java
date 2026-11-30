package com.limelight;

import android.content.ContentProvider;
import android.content.ContentResolver;
import android.content.ContentValues;
import android.content.Context;
import android.content.UriMatcher;
import android.database.Cursor;
import android.net.Uri;
import android.os.ParcelFileDescriptor;

import com.limelight.grid.assets.DiskAssetLoader;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.util.List;
import java.util.regex.Pattern;

public class PosterContentProvider extends ContentProvider {


    public static final String AUTHORITY = "poster." + BuildConfig.APPLICATION_ID;
    public static final String PNG_MIME_TYPE = "image/png";
    public static final int APP_ID_PATH_INDEX = 2;
    public static final int COMPUTER_UUID_PATH_INDEX = 1;
    private DiskAssetLoader mDiskAssetLoader;

    // The provider is exported so Android TV can read channel artwork. Accept
    // only the canonical /boxart/{uuid}/{appId} shape and validate both parts.
    private static final Pattern UUID_PATTERN = Pattern.compile(
            "^[0-9a-fA-F]{8}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{12}$");
    private static final long MAX_POSTER_SIZE = 5 * 1024 * 1024;

    private static final UriMatcher sUriMatcher;
    private static final String BOXART_PATH = "boxart";
    private static final int BOXART_URI_ID = 1;

    static {
        sUriMatcher = new UriMatcher(UriMatcher.NO_MATCH);
        sUriMatcher.addURI(AUTHORITY, BOXART_PATH + "/*/*", BOXART_URI_ID);
    }

    @Override
    public ParcelFileDescriptor openFile(Uri uri, String mode) throws FileNotFoundException {
        if (sUriMatcher.match(uri) != BOXART_URI_ID) {
            throw new FileNotFoundException("Unsupported URI: " + uri);
        }
        return openBoxArtFile(uri, mode);
    }

    public ParcelFileDescriptor openBoxArtFile(Uri uri, String mode) throws FileNotFoundException {
        if (!"r".equals(mode)) {
            throw new UnsupportedOperationException("This provider is only for read mode");
        }

        List<String> segments = uri.getPathSegments();
        if (segments.size() != 3) {
            throw new FileNotFoundException("Invalid poster URI");
        }

        String uuid = segments.get(COMPUTER_UUID_PATH_INDEX);
        String appIdString = segments.get(APP_ID_PATH_INDEX);

        if (!UUID_PATTERN.matcher(uuid).matches()) {
            throw new FileNotFoundException("Invalid computer UUID");
        }

        final int appId;
        try {
            appId = Integer.parseInt(appIdString);
        } catch (NumberFormatException e) {
            throw new FileNotFoundException("Invalid app ID");
        }
        if (appId < 0) {
            throw new FileNotFoundException("Invalid app ID");
        }

        Context context = getContext();
        if (context == null) {
            throw new FileNotFoundException("Provider is not attached");
        }

        File file = mDiskAssetLoader.getFile(uuid, appId);

        // Defensively enforce that the resolved file is inside the boxart cache
        // directory, even if the loader or the UUID validation changes later.
        try {
            File boxartDir = new File(context.getCacheDir(), BOXART_PATH);
            String canonicalBase = boxartDir.getCanonicalPath() + File.separator;
            String canonicalFile = file.getCanonicalPath();
            if (!canonicalFile.startsWith(canonicalBase)) {
                throw new FileNotFoundException("Poster path escapes the cache directory");
            }
        } catch (IOException e) {
            throw new FileNotFoundException("Unable to resolve poster path");
        }

        if (!file.isFile() || file.length() > MAX_POSTER_SIZE) {
            throw new FileNotFoundException("Poster not found");
        }

        return ParcelFileDescriptor.open(file, ParcelFileDescriptor.MODE_READ_ONLY);
    }

    @Override
    public int delete(Uri uri, String selection, String[] selectionArgs) {
        throw new UnsupportedOperationException("This provider is only for read mode");
    }

    @Override
    public String getType(Uri uri) {
        if (sUriMatcher.match(uri) == BOXART_URI_ID) {
            return PNG_MIME_TYPE;
        }
        return null;
    }

    @Override
    public Uri insert(Uri uri, ContentValues values) {
        throw new UnsupportedOperationException("This provider is only for read mode");
    }

    @Override
    public boolean onCreate() {
        mDiskAssetLoader = new DiskAssetLoader(getContext());
        return true;
    }

    @Override
    public Cursor query(Uri uri, String[] projection, String selection,
                        String[] selectionArgs, String sortOrder) {
        throw new UnsupportedOperationException("This provider doesn't support query");
    }

    @Override
    public int update(Uri uri, ContentValues values, String selection,
                      String[] selectionArgs) {
        throw new UnsupportedOperationException("This provider is support read only");
    }


    public static Uri createBoxArtUri(String uuid, String appId) {
        return new Uri.Builder()
                .scheme(ContentResolver.SCHEME_CONTENT)
                .authority(AUTHORITY)
                .appendPath(BOXART_PATH)
                .appendPath(uuid)
                .appendPath(appId)
                .build();
    }

}
