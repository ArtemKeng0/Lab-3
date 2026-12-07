package com.example.lines.util;

import android.util.Log;

import com.example.lines.BuildConfig;

import java.util.Arrays;
import java.util.Locale;

/**
 * Thin wrapper around {@link Log} used across the application.
 *
 * <ul>
 *   <li>All tags share the {@code Lines.} prefix, so logs can be filtered in Logcat
 *       with {@code tag:Lines}.</li>
 *   <li>DEBUG messages are emitted only in debug builds.</li>
 *   <li>Messages use {@link String#format} templates that are formatted lazily.</li>
 * </ul>
 */
public final class AppLogger {

    private static final String TAG_PREFIX = "Lines.";
    private static final int MAX_TAG_LENGTH = 23;

    private final String tag;

    private AppLogger(String tag) {
        this.tag = tag;
    }

    /** Creates a logger whose tag is derived from the simple name of {@code owner}. */
    public static AppLogger getLogger(Class<?> owner) {
        String name = TAG_PREFIX + owner.getSimpleName();
        if (name.length() > MAX_TAG_LENGTH) {
            name = name.substring(0, MAX_TAG_LENGTH);
        }
        return new AppLogger(name);
    }

    public void d(String format, Object... args) {
        if (BuildConfig.DEBUG) {
            Log.d(tag, format(format, args));
        }
    }

    public void i(String format, Object... args) {
        Log.i(tag, format(format, args));
    }

    public void w(String format, Object... args) {
        Log.w(tag, format(format, args));
    }

    public void e(String message, Throwable error) {
        Log.e(tag, message, error);
    }

    public void e(String format, Object... args) {
        Log.e(tag, format(format, args));
    }

    private static String format(String format, Object... args) {
        if (args == null || args.length == 0) {
            return format;
        }
        try {
            return String.format(Locale.ROOT, format, args);
        } catch (RuntimeException ex) {
            // Logging must never crash the application.
            return format + " " + Arrays.toString(args);
        }
    }
}
