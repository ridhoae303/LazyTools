# LazyTools

> A few Android tools. Add what you need, wire them up, and carry on.

LazyTools is a small set of utilities for Android apps. It includes app-data injection, a launcher-based data setup flow, runtime signature checks, crash reports, and a simple Logcat helper. No giant framework, just the bits that do a job.

## What's included?

| Tool | What it does |
|---|---|
| **Data injection** | Extracts bundled app data into the app's private data, `Android/data`, and `Android/obb` directories. |
| **Launcher setup** | Runs the data setup flow from a launcher Activity, then opens the Activity you specify. |
| **Anti-tamper** | Checks the installed app's signing certificate and repeats the check in the background. |
| **Crash logging** | Saves uncaught-exception reports with device, app, and stack-trace details. |
| **Log helper** | Sends normal and long messages to Logcat. |

## Project structure

```text
LazyTools/
├── README.md
├── docs/
│   └── ReleaseData.xml
└── src/main/java/
    ├── com/ridhoae303/expert/
    │   ├── Activity.java
    │   └── Violation.java
    ├── com/urara/inject/
    │   ├── log.java
    │   ├── patch.java
    │   ├── patchv2.java
    │   └── release.java
    └── com/urara/log/injection/
        └── CrashLog.java
```

## Add it to your app

Copy the contents of `src/main/java/` into the same source directory of your Android app, keeping the package folders as they are. Merge the manifest entries only for the features you plan to use.

The project uses Android platform APIs. Use **compileSdk 28 or newer** for the signing-certificate check in `Activity.java`.

## Data injection

LazyTools has three data targets. The archive files must be placed directly in your app's `assets` folder before building the APK.

| Asset file | Extracted to | Purpose |
|---|---|---|
| `Miyo` | App private data directory (`ApplicationInfo.dataDir`) | Main app data. |
| `extMiyo` | `/Android/data/<PackageName>/` | App-specific external data. |
| `extobb.save` | `/Android/obb/<PackageName>/` | App-specific OBB data. |

`extObb` is the destination category; the exact asset filename expected by the code is **`extobb.save`** (all lowercase, with `.save`). Keep that spelling.

### Assets layout

```text
app/src/main/assets/
├── Miyo
├── extMiyo
├── extobb.save
└── Miyo.png       # Optional background for the launcher setup screen
```

`Miyo`, `extMiyo`, and `extobb.save` must each be ZIP archives. The extension is intentionally omitted from the first two filenames because LazyTools looks for those exact asset names.

Keep paths inside each archive relative to its destination. For example, an entry named `files/config.json` is extracted into the destination's `files/` directory. Add only files you trust; the extractors reject unsafe ZIP paths.

If an archive is not included, that destination is skipped. The data is bundled with the APK, so LazyTools does not download or create the archives for you.

## Choose how to run the injection

There are two entry points. Pick the one that fits your app. They keep their own restore status, so don't wire up both unless you deliberately want both flows to run.

### Option 1: Call `patchv2.Inject(context)` yourself

Use this when you want to trigger injection from your own startup code. The method reads the archives from `assets/` and performs the extraction on the thread that calls it. Run it in the background; don't block the main/UI thread with ZIP extraction.

Example using an `Application` class:

```java
package com.example.app;

import android.app.Application;
import android.content.Context;

import com.urara.inject.patchv2;

public class MyApplication extends Application {
    @Override
    public void onCreate() {
        super.onCreate();

        final Context appContext = getApplicationContext();
        new Thread(new Runnable() {
            @Override
            public void run() {
                patchv2.Inject(appContext);
            }
        }, "LazyTools-DataInjection").start();
    }
}
```

Register your `Application` class in the app manifest:

```xml
<application
    android:name=".MyApplication"
    ... >
    <!-- Your activities and other app components -->
</application>
```

`Inject` returns `void`. Any caught injection errors are written to Logcat. This entry point stores its completion version in the `frida` SharedPreferences file.

### Option 2: Use the XML launcher flow

Use this when you want LazyTools to handle setup before opening your app's actual Activity. In this mode, Android launches `com.urara.inject.patch`; that Activity checks whether data needs to be restored, calls `release` on a worker thread when needed, and then opens your configured target Activity.

Add the permission directly under `<manifest>` and add the Activity plus metadata directly under `<application>`:

```xml
<manifest xmlns:android="http://schemas.android.com/apk/res/android"
    package="com.example.app">

    <uses-permission android:name="android.permission.ACCESS_NETWORK_STATE" />

    <application
        ... >

        <activity
            android:name="com.urara.inject.patch"
            android:exported="true"
            android:hardwareAccelerated="true"
            android:theme="@android:style/Theme.NoTitleBar.Fullscreen">
            <intent-filter>
                <action android:name="android.intent.action.MAIN" />
                <category android:name="android.intent.category.LAUNCHER" />
            </intent-filter>
        </activity>

        <meta-data
            android:name="ReleaseDataNextActivityClassName"
            android:value="com.example.app.MainActivity" />

    </application>
</manifest>
```

**Change `com.example.app.MainActivity` to the fully qualified class name of your real target Activity.** It must be an Activity belonging to the same app and declared in the manifest. `com.example.app.MainActivity` is only an example; do not leave it unchanged unless it is actually your Activity.

Since `patch` becomes the launcher, move the `MAIN` / `LAUNCHER` intent filter from your current launcher Activity to `com.urara.inject.patch`. Your target Activity should remain declared in the manifest, but it should not also be configured as a second launcher unless that is intentional.

The launcher flow handles the call to `release` for you. **Do not call `release.startReleaseData()` manually** when using this setup. If no supported archive is present or the restore was already completed, `patch` proceeds to the target Activity without running another restore.

`ACCESS_NETWORK_STATE` is used to check connectivity for the setup screen's status text. The extraction itself is local and reads from the bundled assets; it does not need an internet connection.

The same manifest snippet is available in [`docs/ReleaseData.xml`](docs/ReleaseData.xml). It is a snippet, not a complete manifest: put the permission under `<manifest>`, and put the Activity and `<meta-data>` inside `<application>`.

## Anti-tamper / runtime integrity

`com.ridhoae303.expert.Activity` checks the installed APK signing certificate against a SHA-256 digest and starts a background guard that repeats the check periodically.

Call it during app startup, for example from your main Activity:

```java
com.ridhoae303.expert.Activity.onCreate(this);
```

Before enabling it, open `Activity.java` and set `expectedSha256` to the SHA-256 digest of the signing certificate used for your app. The value currently in the source is only the bundled default; it will not automatically match your signing key.

A failed or mismatched check triggers the violation response and terminates the app process. Make sure the digest is correct for the certificate used in the build you are testing.

## Crash reports

Crash logging is installed automatically when `Activity.onCreate(context)` initializes its startup checks. If you want the crash handler without enabling the integrity check, you can initialize it directly:

```java
import com.ridhoae303.expert.Violation;

Violation.Rena(getApplicationContext(), false);
```

When an uncaught exception occurs, LazyTools writes a text report containing the timestamp, device details, app version, and stack trace. It first tries the app-specific external `Documents` directory and falls back to the app's internal `files/Documents` directory if needed. Reports use filenames like `MyApp_crash_<timestamp>.txt`.

## Logcat helper

Use `com.urara.inject.log` for quick Logcat messages:

```java
import com.urara.inject.log;

log.d("Debug message");
log.i("Info message");
log.w("Warning message");
log.e("Something went wrong");

// Long messages are split into smaller Logcat chunks.
log.fd("Long debug message...");
log.fi("Long info message...");
log.fw("Long warning message...");
log.fe("Long error message...");
```

## A couple of things to keep in mind

- Use either the direct `patchv2.Inject(context)` route or the XML launcher route for a given setup. They use separate restore-state preferences.
- Put every archive at the root of `app/src/main/assets/`, not in a nested folder.
- Keep the archive names exactly as shown, especially `extobb.save`.
- Set the target Activity in `ReleaseDataNextActivityClassName` when using the XML launcher flow.
- Access to app-specific external and OBB directories can vary with Android version and device policy. Test the paths on the Android versions you support.

That's pretty much it. Add the classes, drop your data archives into `assets`, pick your startup flow, and you're set.

## License

See [LICENSE](LICENSE) for license details.

Created by ridhoae303.