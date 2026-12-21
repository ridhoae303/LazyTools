package com.urara.inject;

import android.util.Log;

/** Logging facade reconstructed from log.smali. */
public class log {
    private static final String TAG = "damoyuan";
    private static final boolean isOpenDebug = true;
    private static final boolean isOpenError = true;
    private static final boolean isOpenInfo = true;
    private static final boolean isOpenWarn = true;

    public log() {
    }

    public static void d(String message) {
        Log.d(TAG, message);
    }

    public static void e(String message) {
        Log.e(TAG, message);
    }

    public static void fd(String message) {
        fullLog(TAG, message, 3);
    }

    public static void fe(String message) {
        fullLog(TAG, message, 6);
    }

    public static void fi(String message) {
        fullLog(TAG, message, 4);
    }

    public static void fullLog(String tag, String message, int priority) {
        if (message == null || message.length() == 0) {
            return;
        }

        int length = message.length();
        final int chunkSize = 0xC00;
        if (length <= chunkSize) {
            show(tag, message, priority);
            return;
        }

        show(tag, message.substring(0, chunkSize), priority);
        fullLog(tag, message.substring(chunkSize, length), priority);
    }

    public static void fw(String message) {
        fullLog(TAG, message, 5);
    }

    public static void i(String message) {
        Log.i(TAG, message);
    }

    private static void show(String tag, String message, int priority) {
        switch (priority) {
            case 6:
                Log.e(tag, message);
                return;
            case 5:
                Log.w(tag, message);
                return;
            case 4:
                Log.i(tag, message);
                return;
            case 3:
            default:
                Log.d(tag, message);
                return;
        }
    }

    public static void w(String message) {
        Log.w(TAG, message);
    }
}
