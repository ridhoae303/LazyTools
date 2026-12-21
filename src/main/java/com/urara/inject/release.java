package com.urara.inject;

import android.app.Activity;
import android.app.ProgressDialog;
import android.content.Context;
import android.content.SharedPreferences;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.content.res.AssetManager;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.os.Environment;
import android.os.Handler;
import android.os.Message;
import android.util.Log;
import android.util.DisplayMetrics;

import java.io.Closeable;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.Scanner;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;

/**
 * Asset/data restoration manager. The generated release$a handler has been
 * reconstructed as the nested class a below.
 */
public class release {
    private static String[] assetsFileNames;
    private static final String copyTips =
            "Processing your content, please wait a moment...";
    private static int curDatasizes;
    private static final String dataZipFileName = "Miyo";
    private static final String extdataReleasePathPrdfix;
    private static final String extdataZipFileName = "extMiyo";
    private static final String extobbReleasePathPrdfix;
    private static final String extobbZipFileName = "extobb.save";
    private static Context fridaContext;
    private static Handler handler;
    private static final String mIsFirstRunKey = "isFirstRun";
    private static final String mIsNeedReleaseDataKey = "isNeedReleaseData";
    private static final String mNextActivityClassNameKey =
            "ReleaseDataNextActivityClassName";
    private static final String mSharedFileName = "bzReleaseData";
    private static int maxDatasize;
    private static ProgressDialog progressDialog;

    public static final String readExternalStorage =
            "android.permission.READ_EXTERNAL_STORAGE";
    public static final String writeExternalStorage =
            "android.permission.WRITE_EXTERNAL_STORAGE";

    static {
        progressDialog = null;
        extdataReleasePathPrdfix =
                Environment.getExternalStorageDirectory().getAbsolutePath()
                        + "/Android/data/";
        extobbReleasePathPrdfix =
                Environment.getExternalStorageDirectory().getAbsolutePath()
                        + "/Android/obb/";
        assetsFileNames = null;
        curDatasizes = 0;
        maxDatasize = 0;
        fridaContext = null;
        handler = new a();
    }

    public release() {
    }

    public static String InputStreamString2String(InputStream input) throws Exception {
        Scanner scanner = new Scanner(input, "utf-8");
        scanner.useDelimiter("\\A");
        if (scanner.hasNext()) {
            String value = scanner.next();
            scanner.close();
            return value;
        }
        scanner.close();
        return "";
    }

    private static void closeQuietly(Closeable closeable) {
        if (closeable == null) {
            return;
        }
        try {
            closeable.close();
        } catch (IOException ignored) {
        }
    }

    static void copyFile2Where(InputStream input, String destinationPath)
            throws IOException {
        try (FileOutputStream output = new FileOutputStream(destinationPath)) {
            byte[] buffer = new byte[0x2000];
            int count;
            while ((count = input.read(buffer)) > 0) {
                output.write(buffer, 0, count);
                curDatasizes += count;
            }
        }
    }

    public static int dip2px(Activity activity, float dpValue) {
        DisplayMetrics metrics = activity.getResources().getDisplayMetrics();
        return (int) (metrics.density * dpValue + 0.5f);
    }

    public static String[] getAssetsFileNames(AssetManager assets) throws Exception {
        return assets.list("");
    }

    public static String getNextActivityClassName(Context context) {
        if (context == null) {
            return null;
        }

        try {
            PackageManager packageManager = context.getPackageManager();
            String packageName = context.getPackageName();
            ApplicationInfo applicationInfo =
                    packageManager.getApplicationInfo(packageName, 0x80);
            return applicationInfo.metaData.getString(mNextActivityClassNameKey);
        } catch (Exception exception) {
            exception.printStackTrace();
            log.e(Log.getStackTraceString(exception));
            return null;
        }
    }

    public static String getVersionCode(Context context)
            throws PackageManager.NameNotFoundException {
        PackageManager packageManager = context.getPackageManager();
        PackageInfo packageInfo = packageManager.getPackageInfo(
                context.getPackageName(), 0);
        return String.valueOf(packageInfo.versionCode);
    }

    public static boolean hasInternetConnection(Context context) {
        if (context == null) {
            return false;
        }

        try {
            ConnectivityManager manager = (ConnectivityManager)
                    context.getSystemService("connectivity");
            if (manager == null) {
                return false;
            }
            NetworkInfo activeNetwork = manager.getActiveNetworkInfo();
            return activeNetwork != null && activeNetwork.isConnected();
        } catch (Exception ignored) {
            return false;
        }
    }

    public static boolean hasSomeFileInAssetsFileNames(String fileName, Context context)
            throws Exception {
        if (assetsFileNames == null) {
            assetsFileNames = getAssetsFileNames(context.getAssets());
        }

        for (int i = 0; i < assetsFileNames.length; i++) {
            if (assetsFileNames[i].equals(fileName)) {
                return true;
            }
        }
        return false;
    }

    static boolean isFirstRun(Context context) {
        try {
            SharedPreferences preferences =
                    context.getSharedPreferences(mSharedFileName, 0);
            boolean firstRun = preferences.getBoolean(mIsFirstRunKey, true);
            if (firstRun) {
                context.getSharedPreferences(mSharedFileName, 0)
                        .edit()
                        .putBoolean(mIsFirstRunKey, false)
                        .apply();
            }
            return firstRun;
        } catch (Exception exception) {
            exception.printStackTrace();
            log.e(Log.getStackTraceString(exception));
            return false;
        }
    }

    public static boolean isNeedReleaseData(Context context) {
        try {
            SharedPreferences preferences =
                    context.getSharedPreferences(mSharedFileName, 0);
            int restoreVersion = preferences.getInt("storage_restore_version", 0);
            if (restoreVersion >= 2) {
                return false;
            }

            String[] names = context.getAssets().list("");
            for (int i = 0; i < names.length; i++) {
                String name = names[i];
                if (dataZipFileName.equals(name)
                        || extdataZipFileName.equals(name)
                        || extobbZipFileName.equals(name)) {
                    progressDialog = new ProgressDialog(context);
                    return true;
                }
            }
            return false;
        } catch (Exception exception) {
            exception.printStackTrace();
            log.e(Log.getStackTraceString(exception));
            return false;
        }
    }

    private static boolean isPathWithin(String rootPath, File candidate) {
        try {
            String canonicalRoot = new File(rootPath).getCanonicalPath();
            String rootWithSeparator = canonicalRoot + File.separator;
            String canonicalCandidate = candidate.getCanonicalPath();
            return canonicalCandidate.equals(canonicalRoot)
                    || canonicalCandidate.startsWith(rootWithSeparator);
        } catch (IOException ignored) {
            return false;
        }
    }

    private static boolean isSafeEntryName(String entryName) {
        if (entryName == null) {
            return false;
        }
        String normalized = entryName.replace('\\', '/');
        return !normalized.contains("../")
                && !normalized.equals("..")
                && !normalized.endsWith("/..")
                && !normalized.startsWith("/");
    }

    public static synchronized boolean startReleaseData(Context context) {
        System.out.println("startReleaseData: call");
        if (context == null) {
            return false;
        }

        SharedPreferences preferences =
                context.getSharedPreferences(mSharedFileName, 0);
        int restoreVersion = preferences.getInt("storage_restore_version", 0);
        if (restoreVersion >= 2) {
            return true;
        }

        Context applicationContext = context.getApplicationContext();
        fridaContext = applicationContext != null ? applicationContext : context;
        curDatasizes = 0;
        maxDatasize = 0;

        InputStream dataInput = null;
        InputStream externalInput = null;
        InputStream obbInput = null;

        try {
            AssetManager assets = context.getAssets();
            String dataDirectory = context.getApplicationInfo().dataDir;

            File externalFilesDirectory = context.getExternalFilesDir(null);
            String externalDirectory = null;
            if (externalFilesDirectory != null
                    && externalFilesDirectory.getParentFile() != null) {
                externalDirectory = externalFilesDirectory.getParentFile().getAbsolutePath();
            }

            File obbDirectoryFile = context.getObbDir();
            String obbDirectory = obbDirectoryFile != null
                    ? obbDirectoryFile.getAbsolutePath() : null;

            String[] names = assets.list("");
            for (int i = 0; i < names.length; i++) {
                String name = names[i];

                if (dataZipFileName.equals(name)) {
                    dataInput = assets.open(dataZipFileName);
                    maxDatasize += dataInput.available();
                }

                if (extdataZipFileName.equals(name)) {
                    externalInput = assets.open(extdataZipFileName);
                    maxDatasize += externalInput.available();
                }

                if (extobbZipFileName.equals(name)) {
                    obbInput = assets.open(extobbZipFileName);
                    try {
                        maxDatasize += obbInput.available();
                    } catch (Exception archiveReadException) {
                        closeQuietly(dataInput);
                        closeQuietly(externalInput);
                        closeQuietly(obbInput);
                        log.e(Log.getStackTraceString(archiveReadException));
                        handler.sendEmptyMessage(2);
                        return false;
                    }
                }
            }

            if (maxDatasize <= 0) {
                maxDatasize = 1;
            }

            handler.sendEmptyMessage(0);

            if (dataInput != null) {
                unzipFile(context, dataInput, dataDirectory);
                dataInput.close();
                dataInput = null;
            }

            if (externalInput != null) {
                if (externalDirectory == null) {
                    throw new IOException(
                            "External app-specific directory is unavailable");
                }
                unzipFile(context, externalInput, externalDirectory);
                externalInput.close();
                externalInput = null;
            }

            if (obbInput != null) {
                if (obbDirectory == null) {
                    throw new IOException("OBB app-specific directory is unavailable");
                }
                unzipFile(context, obbInput, obbDirectory);
                obbInput.close();
                obbInput = null;
            }

            if (curDatasizes <= 0) {
                log.e("The data release is incomplete!");
                handler.sendEmptyMessage(-1);
                return false;
            }

            SharedPreferences.Editor editor =
                    context.getSharedPreferences(mSharedFileName, 0).edit();
            editor.putBoolean(mIsNeedReleaseDataKey, false);
            editor.putInt("storage_restore_version", 2);
            if (editor.commit()) {
                handler.sendEmptyMessage(-1);
                return true;
            }

            log.e("Unable to persist storage restore completion state");
            handler.sendEmptyMessage(-1);
            return false;
        } catch (Exception exception) {
            closeQuietly(dataInput);
            closeQuietly(externalInput);
            closeQuietly(obbInput);
            exception.printStackTrace();
            log.e(Log.getStackTraceString(exception));
            handler.sendEmptyMessage(-1);
            return false;
        }
    }

    static void unzipFile(Context context, InputStream input, String destinationPath)
            throws IOException {
        File destinationRoot = new File(destinationPath);
        if (!destinationRoot.exists()) {
            destinationRoot.mkdirs();
        }
        if (!destinationRoot.isDirectory()) {
            throw new IOException("Unable to create ZIP destination directory");
        }

        ZipInputStream zip = new ZipInputStream(input);
        boolean containsEntries = false;
        try {
            ZipEntry entry;
            while ((entry = zip.getNextEntry()) != null) {
                containsEntries = true;
                String entryName = entry.getName().replace('\\', '/');
                if (!isSafeEntryName(entryName)) {
                    throw new IOException("Unsafe ZIP entry path");
                }

                File destination = new File(destinationPath, entryName);
                if (!isPathWithin(destinationPath, destination)) {
                    throw new IOException("Unsafe ZIP entry path");
                }

                if (entry.isDirectory()) {
                    if (!destination.exists()) {
                        destination.mkdirs();
                    }
                    if (!destination.isDirectory()) {
                        throw new IOException("Unable to create ZIP destination directory");
                    }
                    continue;
                }

                File parent = destination.getParentFile();
                if (parent != null && !parent.exists()) {
                    parent.mkdirs();
                }
                if (parent == null || !parent.isDirectory()) {
                    throw new IOException("Unable to create ZIP destination directory");
                }

                copyFile2Where(zip, destination.getAbsolutePath());
            }

            if (!containsEntries) {
                throw new IOException("ZIP asset contains no entries");
            }
            zip.closeEntry();
        } finally {
            zip.close();
        }
    }

    /** Restored from the compiler-generated release$a class. */
    static final class a extends Handler {
        @Override
        public void handleMessage(Message message) {
            int what = message.what;
            boolean connected = hasInternetConnection(fridaContext);
            String title = connected
                    ? copyTips
                    : "Processing local data, please wait...";

            switch (what) {
                case 2:
                    try {
                        android.widget.Toast.makeText(
                                fridaContext,
                                "The obb file cannot be released, please use the installer.",
                                android.widget.Toast.LENGTH_LONG).show();
                    } catch (Exception ignored) {
                    }
                    if (progressDialog != null) {
                        progressDialog.dismiss();
                        progressDialog = null;
                    }
                    return;
                case 1:
                    return;
                case 0:
                    progressDialog.setTitle(title);
                    progressDialog.setCancelable(false);
                    progressDialog.setProgressStyle(ProgressDialog.STYLE_HORIZONTAL);
                    progressDialog.setIndeterminate(true);
                    progressDialog.show();
                    return;
                case -1:
                    if (progressDialog != null) {
                        progressDialog.dismiss();
                        progressDialog = null;
                    }
                    return;
                default:
                    return;
            }
        }
    }
}
