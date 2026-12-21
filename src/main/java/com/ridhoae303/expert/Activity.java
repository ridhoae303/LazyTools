package com.ridhoae303.expert;

import android.content.Context;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.content.pm.Signature;
import android.os.Build;
import android.os.Process;

import java.security.MessageDigest;
import java.security.SecureRandom;

/** Runtime integrity checks reconstructed from the supplied DEX smali. */
public final class Activity {
    private static volatile boolean zzf;

    public Activity() {
    }

    public static synchronized void onCreate(Context context) {
        if (zzf) {
            return;
        }
        zzf = true;

        Context appContext = context;
        if (context != null) {
            Context candidate = context.getApplicationContext();
            if (candidate != null) {
                appContext = candidate;
            }
        }

        try {
            Violation.Rena(appContext, false);
        } catch (Throwable ignored) {
            // The original bytecode intentionally ignores installation failures.
        }

        boolean valid = false;
        try {
            valid = zza(appContext);
        } catch (Throwable ignored) {
            // Treat unexpected verification failures as an invalid signature.
        }

        if (!valid) {
            try {
                if (context instanceof android.app.Activity) {
                    ((android.app.Activity) context).finish();
                }
            } catch (Throwable ignored) {
            }

            try {
                Thread.setDefaultUncaughtExceptionHandler(null);
            } catch (Throwable ignored) {
            }

            try {
                Process.killProcess(Process.myPid());
            } catch (Throwable ignored) {
            }

            try {
                Runtime.getRuntime().halt(1);
            } catch (Throwable ignored) {
            }

            try {
                System.exit(1);
            } catch (Throwable ignored) {
            }

            throw new RuntimeException("Urara: Violation detected");
        }

        Thread guardThread = new Thread(
                new RuntimeGuard(appContext),
                "Urara-RuntimeGuard");
        guardThread.setDaemon(true);
        guardThread.start();
    }

    public static boolean zza(Context context) {
        final String expectedSha256 =
                "e4201e2e32724c1ba1ef1100d35ff9f75c5d3e888a58c68b7747808f4c87607b";
        final boolean invalid = false;

        try {
            PackageManager packageManager = context.getPackageManager();
            if (packageManager == null) {
                return invalid;
            }

            String packageName = context.getPackageName();
            if (packageName == null) {
                return invalid;
            }

            android.content.pm.ApplicationInfo applicationInfo =
                    context.getApplicationInfo();
            if (applicationInfo != null && applicationInfo.sourceDir != null) {
                int flags = Build.VERSION.SDK_INT >= 28 ? 0x08000000 : 0x40;
                PackageInfo archiveInfo = packageManager.getPackageArchiveInfo(
                        applicationInfo.sourceDir, flags);
                if (archiveInfo != null) {
                    int archiveResult = zzh(archiveInfo, expectedSha256);
                    if (archiveResult != -1) {
                        return archiveResult == 1;
                    }
                }
            }

            int flags = Build.VERSION.SDK_INT >= 28 ? 0x08000000 : 0x40;
            PackageInfo packageInfo = packageManager.getPackageInfo(packageName, flags);
            if (packageInfo == null) {
                return invalid;
            }

            int result = zzh(packageInfo, expectedSha256);
            if (result == -1) {
                return invalid;
            }
            return result == 1;
        } catch (Throwable ignored) {
            return invalid;
        }
    }

    private static int zzd(Signature[] signatures, String expectedSha256,
                           boolean requireAllSigners) {
        if (signatures == null || expectedSha256 == null || signatures.length == 0) {
            return -1;
        }

        try {
            boolean matchedAny = false;
            for (int i = 0; i < signatures.length; i++) {
                Signature signature = signatures[i];
                if (signature == null) {
                    return -1;
                }

                String digest = zze(signature);
                if (digest == null) {
                    return -1;
                }

                boolean matches = expectedSha256.equalsIgnoreCase(digest);
                if (matches) {
                    matchedAny = true;
                    if (!requireAllSigners) {
                        return 1;
                    }
                } else if (requireAllSigners) {
                    return 0;
                }
            }
            return matchedAny ? 1 : 0;
        } catch (Throwable ignored) {
            return -1;
        }
    }

    private static String zze(Signature signature) {
        if (signature == null) {
            return null;
        }

        try {
            byte[] signatureBytes = signature.toByteArray();
            if (signatureBytes == null) {
                return null;
            }

            byte[] digest = MessageDigest.getInstance("SHA-256").digest(signatureBytes);
            final char[] hex = "0123456789abcdef".toCharArray();
            StringBuilder result = new StringBuilder(digest.length * 2);
            for (int i = 0; i < digest.length; i++) {
                int value = digest[i] & 0xff;
                result.append(hex[(value >>> 4) & 0x0f]);
                result.append(hex[value & 0x0f]);
            }
            return result.toString();
        } catch (Throwable ignored) {
            return null;
        }
    }

    public static void zzg() {
        try {
            Thread.setDefaultUncaughtExceptionHandler(null);
        } catch (Throwable ignored) {
        }

        try {
            Process.killProcess(Process.myPid());
        } catch (Throwable ignored) {
        }

        try {
            Runtime.getRuntime().halt(1);
        } catch (Throwable ignored) {
        }

        try {
            System.exit(1);
        } catch (Throwable ignored) {
        }

        throw new RuntimeException("Urara: Violation detected");
    }

    private static int zzh(PackageInfo packageInfo, String expectedSha256) {
        if (packageInfo == null || expectedSha256 == null) {
            return -1;
        }

        try {
            if (Build.VERSION.SDK_INT >= 28 && packageInfo.signingInfo != null) {
                Signature[] currentSigners =
                        packageInfo.signingInfo.getApkContentsSigners();
                int signingInfoResult = zzd(currentSigners, expectedSha256, true);
                if (signingInfoResult != -1) {
                    return signingInfoResult;
                }
            }

            Signature[] legacySignatures = packageInfo.signatures;
            if (legacySignatures == null || legacySignatures.length == 0) {
                return -1;
            }
            boolean multipleSigners = legacySignatures.length > 1;
            return zzd(legacySignatures, expectedSha256, multipleSigners);
        } catch (Throwable ignored) {
            return -1;
        }
    }

    /** Compiler-generated companion class Activity$RuntimeGuard, restored as an inner class. */
    static final class RuntimeGuard implements Runnable {
        private final Context context;
        private final SecureRandom random;

        public RuntimeGuard(Context context) {
            this.context = context;
            this.random = new SecureRandom();
        }

        @Override
        public void run() {
            for (;;) {
                try {
                    int delayMillis = random.nextInt(300001) + 120000;
                    Thread.sleep(delayMillis);
                } catch (InterruptedException ignored) {
                    // The smali catches interruption and continues with verification.
                }

                if (!Activity.zza(context)) {
                    Activity.zzg();
                    return;
                }
            }
        }
    }
}
