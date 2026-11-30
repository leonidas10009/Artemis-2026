package com.limelight.utils;

import android.content.Context;
import android.opengl.GLSurfaceView;
import android.view.Surface;

import com.limelight.LimeLog;
import com.limelight.preferences.PreferenceConfiguration;

import javax.microedition.khronos.egl.EGLConfig;
import javax.microedition.khronos.opengles.GL10;

/**
 * No-3D build replacement for {@link Stereo3DRenderer}.
 *
 * <p>The lite APK does not ship the MiDaS model, OpenCV or LiteRT. This stub keeps
 * the same public surface used by {@code StreamContainer} and the performance overlay
 * so the rest of the app compiles and runs unchanged, while the 3D render modes are
 * disabled at runtime.</p>
 */
public class Stereo3DRenderer implements GLSurfaceView.Renderer {

    public static boolean isMovieMode = false;
    public static volatile float fps = 0;
    public static volatile float threeDFps = 0;
    public static volatile float drawDelay = 0.0f;
    public static Boolean isDebugMode = false;
    public static Boolean isActive = false;
    public static String renderer = "Unavailable";

    public interface OnSurfaceReadyListener {
        void onStereo3DSurfaceReady(Surface surface);
    }

    public Stereo3DRenderer(GLSurfaceView view, OnSurfaceReadyListener listener,
                            Context context, PreferenceConfiguration prefConfig) {
        LimeLog.warning("3D renderer requested in a build without the 3D stack; using 2D");
    }

    public void setPrefConfig(PreferenceConfiguration prefConfig) {
        // No-op in the lite build.
    }

    public void onSurfaceDestroyed() {
        // No-op in the lite build.
    }

    @Override
    public void onSurfaceCreated(GL10 gl, EGLConfig config) {
        // No-op in the lite build.
    }

    @Override
    public void onSurfaceChanged(GL10 gl, int width, int height) {
        // No-op in the lite build.
    }

    @Override
    public void onDrawFrame(GL10 gl) {
        // No-op in the lite build.
    }
}
