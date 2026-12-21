package com.urara.inject;

import android.app.Activity;
import android.content.Context;
import android.content.SharedPreferences;
import android.content.res.AssetManager;
import android.util.Log;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;

/**
 * Second asset-restoration implementation. The oddly named character/counter
 * methods are retained because they are present in the supplied bytecode.
 */
public final class patchv2 extends Activity {
    private static int PdsjdolaSd;
    private static int daDakdsIID;

    static {
        PdsjdolaSd = 0;
        daDakdsIID = 0;
    }

    public patchv2() {
        super();
    }

    public static boolean ExistsInArray(String[] values, String wanted) {
        if (values == null || wanted == null) {
            return false;
        }
        for (int i = 0; i < values.length; i++) {
            if (values[i].equals(wanted)) {
                return true;
            }
        }
        return false;
    }

    private static String IcvaeLIJAFL() {
        daDakdsIID++;
        return Character.toString((char) 0x62);
    }

    public static void Inject(Context context) {
        try {
            SmartDataRestoreForYou(context, context.getAssets(), context.getPackageName());
        } catch (Exception exception) {
            String tag = context.getPackageName() + ":fridamessages";
            Log.e(tag, "Message: " + exception.getMessage());
            exception.printStackTrace();
        }
    }

    private static String JaEBhFLsj() {
        daDakdsIID++;
        return Character.toString((char) 0x73);
    }

    private static String MNTRGWO() {
        daDakdsIID++;
        return Character.toString((char) 0x6f);
    }

    private static String SWoFpOGUOR() {
        daDakdsIID++;
        return Character.toString((char) 0x6d);
    }

    private static synchronized void SmartDataRestoreForYou(
            Context context, AssetManager assets, String packageName) throws Exception {
        SharedPreferences preferences = context.getSharedPreferences("frida", 0);
        int restoreVersion = preferences.getInt("restore_version", 0);
        if (restoreVersion >= 2) {
            return;
        }

        String[] assetNames = assets.list("");
        boolean foundAnyArchive = false;
        boolean allRestored = true;

        final String internalArchive = "Miyo";
        if (ExistsInArray(assetNames, internalArchive)) {
            foundAnyArchive = true;
            if (!restoreAsset(context, assets, internalArchive, 0)) {
                allRestored = false;
            }
        }

        final String externalArchive = "extMiyo";
        if (ExistsInArray(assetNames, externalArchive)) {
            foundAnyArchive = true;
            if (!restoreAsset(context, assets, externalArchive, 1)) {
                allRestored = false;
            }
        }

        final String obbArchive = "extobb.save";
        if (ExistsInArray(assetNames, obbArchive)) {
            foundAnyArchive = true;
            if (!restoreAsset(context, assets, obbArchive, 2)) {
                allRestored = false;
            }
        }

        if (foundAnyArchive && allRestored) {
            SharedPreferences.Editor editor =
                    context.getSharedPreferences("frida", 0).edit();
            editor.putBoolean("notfirst", true);
            editor.putInt("restore_version", 2);
            if (editor.commit()) {
                Log.i("PatchV2", "Restoring completed");
            }
        }
    }

    private static String VNoYQilb() {
        daDakdsIID++;
        return Character.toString((char) 0x20);
    }

    private static String cTDeCJR() {
        daDakdsIID++;
        return Character.toString((char) 0x73);
    }

    private static String gwlVJD() {
        daDakdsIID++;
        return Character.toString((char) 0x79);
    }

    private static String iiAqKeUvKgqUd() {
        daDakdsIID++;
        return Character.toString((char) 0x4d);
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

    private static String ldpSDcTKVdWbP() {
        daDakdsIID++;
        return Character.toString((char) 0x6f);
    }

    private static String plKpPgCYGa() {
        daDakdsIID++;
        return Character.toString((char) 0x20);
    }

    private static boolean restoreAsset(Context context, AssetManager assets,
                                        String assetName, int destinationType) {
        InputStream input = null;
        try {
            File destination;
            if (destinationType != 0) {
                if (destinationType == 1) {
                    File externalFiles = context.getExternalFilesDir(null);
                    if (externalFiles == null) {
                        throw new IOException(
                                "External app-specific directory is unavailable");
                    }
                    destination = externalFiles.getParentFile();
                } else {
                    destination = context.getObbDir();
                }
            } else {
                String dataDirectory = context.getApplicationInfo().dataDir;
                destination = new File(dataDirectory);
            }

            if (destination == null) {
                throw new IOException("Destination directory is unavailable");
            }

            if (!destination.exists() && !destination.mkdirs() && !destination.exists()) {
                throw new IOException("Unable to create destination directory");
            }
            if (!destination.isDirectory()) {
                throw new IOException("Destination directory is unavailable");
            }

            String destinationPath = destination.getAbsolutePath();
            input = assets.open(assetName);
            unZipIt(input, destinationPath);
            input.close();
            input = null;
            return true;
        } catch (Exception exception) {
            if (input != null) {
                try {
                    input.close();
                } catch (Exception ignored) {
                }
            }
            Log.e("PatchV2", assetName + ": restore failed: " + exception.getMessage(),
                    exception);
            return false;
        }
    }

    private static String tIdtgslWSDS() {
        daDakdsIID++;
        return Character.toString((char) 0x64);
    }

    private static void unZipIt(InputStream input, String outputPath) throws Exception {
        ZipInputStream zip = new ZipInputStream(input);
        FileOutputStream output = null;

        try {
            if (daDakdsIID != PdsjdolaSd) {
                throw new Exception("System error...");
            }

            byte[] buffer = new byte[0x400];
            File outputRoot = new File(outputPath);
            if (!isPathWithin(outputPath, outputRoot)) {
                throw new IOException("Unsafe ZIP entry path");
            }
            outputRoot.mkdirs();
            if (!outputRoot.isDirectory()) {
                throw new IOException("Unable to create ZIP destination");
            }

            ZipEntry entry = zip.getNextEntry();
            if (entry == null) {
                throw new IOException("ZIP asset contains no entries");
            }

            while (entry != null) {
                if (daDakdsIID != PdsjdolaSd) {
                    throw new Exception("System error! please don't cheat...");
                }

                String entryName = entry.getName().replace('\\', '/');
                if (!isSafeEntryName(entryName)) {
                    throw new IOException("Unsafe ZIP entry path");
                }

                if (entry.isDirectory()) {
                    File directory = new File(outputPath, entryName);
                    if (!isPathWithin(outputPath, directory)) {
                        throw new IOException("Unsafe ZIP entry path");
                    }
                    if (!directory.exists()) {
                        directory.mkdirs();
                    }
                    if (!directory.isDirectory()) {
                        throw new IOException("Unable to create ZIP destination");
                    }
                    entry = zip.getNextEntry();
                    continue;
                }

                int slashIndex = entryName.lastIndexOf('/');
                if (slashIndex < 0) {
                    slashIndex = 0;
                }
                String parentRelativePath = entryName.substring(0, slashIndex);
                File parentDirectory = new File(outputPath + "/" + parentRelativePath);
                parentDirectory.mkdirs();

                File destinationFile = new File(outputPath + "/" + entryName);
                if (!isPathWithin(outputPath, destinationFile)) {
                    throw new IOException("Unsafe ZIP entry path");
                }
                output = new FileOutputStream(destinationFile, false);
                if (daDakdsIID != PdsjdolaSd) {
                    output.close();
                    output = null;
                    throw new Exception("You are clever...");
                }

                int count;
                while ((count = zip.read(buffer)) > 0) {
                    output.write(buffer, 0, count);
                }
                output.close();
                output = null;
                entry = zip.getNextEntry();
            }

            if (daDakdsIID != PdsjdolaSd) {
                throw new Exception("And again...");
            }
            zip.closeEntry();
        } finally {
            if (output != null) {
                try {
                    output.close();
                } catch (Throwable ignored) {
                }
            }
            try {
                zip.close();
            } catch (Throwable ignored) {
            }
        }
    }

    private static String wrEBJneYLx() {
        daDakdsIID++;
        return Character.toString((char) 0x79);
    }
}
