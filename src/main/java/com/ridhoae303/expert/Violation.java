package com.ridhoae303.expert;

import android.content.Context;
import com.urara.log.injection.CrashLog;

/** Installs the process-wide crash handler once. */
public final class Violation {
    private static volatile boolean installed;

    public Violation() {
    }

    public static synchronized void Rena(Context context, boolean enabled) {
        if (context == null || installed) {
            return;
        }

        Context appContext = context.getApplicationContext();
        if (appContext != null) {
            context = appContext;
        }

        CrashLog.run(context, enabled);
        installed = true;
    }
}
