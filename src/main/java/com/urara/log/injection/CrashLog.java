package com.urara.log.injection;

import android.content.Context;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.os.Build;
import android.util.Log;
import android.widget.Toast;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.text.SimpleDateFormat;
import java.util.Date;

/** Global uncaught-exception logger; CrashLog$1 is restored as an anonymous class. */
public final class CrashLog {
    public static final Thread.UncaughtExceptionHandler DEFAULT_UNCAUGHT_EXCEPTION_HANDLER;

    static {
        DEFAULT_UNCAUGHT_EXCEPTION_HANDLER =
                Thread.getDefaultUncaughtExceptionHandler();
    }

    public CrashLog() {
    }

    public static void run(final Context app, boolean enabled) {
        Thread.setDefaultUncaughtExceptionHandler(
                new Thread.UncaughtExceptionHandler() {
                    private void tryUncaughtException(
                            Thread thread, Throwable throwable) {
                        final int toastDuration = Toast.LENGTH_LONG;
                        Log.e("AppCrash", "Try saving log");

                        String timestamp = new SimpleDateFormat(
                                "yyyy_MM_dd-HH_mm_ss_SSS").format(new Date());
                        String fileName = "MyApp_crash_" + timestamp + ".txt";

                        File directory;
                        if (Build.VERSION.SDK_INT >= 19) {
                            directory = app.getExternalFilesDir("Documents");
                        } else {
                            directory = null;
                        }
                        if (directory == null) {
                            directory = new File(app.getFilesDir(), "Documents");
                        }

                        File outputFile = new File(directory, fileName);
                        String versionName = "unknown";
                        long versionCode = 0L;
                        try {
                            PackageManager packageManager = app.getPackageManager();
                            PackageInfo packageInfo = packageManager.getPackageInfo(
                                    app.getPackageName(), 0);
                            versionName = packageInfo.versionName;
                            if (Build.VERSION.SDK_INT >= 28) {
                                versionCode = packageInfo.getLongVersionCode();
                            } else {
                                versionCode = packageInfo.versionCode;
                            }
                        } catch (PackageManager.NameNotFoundException ignored) {
                        }

                        StringWriter stackTraceWriter = new StringWriter();
                        PrintWriter printWriter = new PrintWriter(stackTraceWriter);
                        throwable.printStackTrace(printWriter);
                        String stackTrace = stackTraceWriter.toString();
                        printWriter.close();

                        StringBuilder report = new StringBuilder();
                        report.append("************* Crash Head ****************\n");
                        report.append("Time Of Crash      : ").append(timestamp).append('\n');
                        report.append("Device Manufacturer: ")
                                .append(Build.MANUFACTURER).append('\n');
                        report.append("Device Model       : ")
                                .append(Build.MODEL).append('\n');
                        report.append("Android Version    : ")
                                .append(Build.VERSION.RELEASE).append('\n');
                        report.append("Android SDK        : ")
                                .append(Build.VERSION.SDK_INT).append('\n');
                        report.append("App VersionName    : ")
                                .append(versionName).append('\n');
                        report.append("App VersionCode    : ")
                                .append(versionCode).append('\n');
                        report.append("************* Crash Head ****************\n");
                        report.append('\n');
                        report.append(stackTrace);
                        String reportText = report.toString();

                        try {
                            writeFile(outputFile, reportText);
                        } catch (IOException externalWriteFailure) {
                            File internalDocuments =
                                    new File(app.getFilesDir(), "Documents");
                            File fallbackFile =
                                    new File(internalDocuments, outputFile.getName());
                            try {
                                writeFile(fallbackFile, reportText);
                                outputFile = fallbackFile;
                            } catch (IOException fallbackWriteFailure) {
                                Log.e("AppCrash", "Failed to save crash log",
                                        fallbackWriteFailure);
                                return;
                            }
                        }

                        Toast.makeText(app, "App has crashed unexpectedly",
                                toastDuration).show();
                        String displayedPath = String.valueOf(outputFile).replace(
                                "/storage/emulated/0/", "");
                        Toast.makeText(app, "Log saved to: " + displayedPath,
                                toastDuration).show();
                        Log.e("AppCrash", "Done");
                    }

                    private void writeFile(File file, String contents)
                            throws IOException {
                        File parent = file.getParentFile();
                        if (parent != null && !parent.exists()) {
                            parent.mkdirs();
                        }

                        try (FileOutputStream output = new FileOutputStream(file)) {
                            output.write(contents.getBytes("UTF-8"));
                            output.flush();
                        }
                    }

                    @Override
                    public void uncaughtException(Thread thread, Throwable throwable) {
                        Log.e("AppCrash", "Error just lunched ");
                        try {
                            tryUncaughtException(thread, throwable);
                        } catch (Throwable failure) {
                            failure.printStackTrace();
                        }

                        Thread.UncaughtExceptionHandler previous =
                                CrashLog.DEFAULT_UNCAUGHT_EXCEPTION_HANDLER;
                        if (previous != null) {
                            previous.uncaughtException(thread, throwable);
                        } else {
                            System.exit(2);
                        }
                    }
                });
    }
}
