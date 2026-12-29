package org.telegram.messenger;

import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.os.Build;

import androidx.core.content.FileProvider;

import org.json.JSONObject;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayList;

/** Over-the-air updates: a small JSON on the server, then a normal APK install. */
public class EdgeUpdater {

    public static final String DEFAULT_URL = "https://raw.githubusercontent.com/fraylist/EdgeGram/main/latest.json";
    private static boolean checking;
    private static final ArrayList<Callback> pendingCallbacks = new ArrayList<>();

    public static class Info {
        public int versionCode;
        public String versionName;
        public String url;
        public String sha256;
        public String changelog;
        public boolean force;
        public int minVersion;

        public boolean isForced(int currentVersionCode) {
            return force || (minVersion > 0 && currentVersionCode < minVersion);
        }
    }

    public interface Callback {
        void onResult(Info info, boolean upToDate);
    }

    public static String updateUrl() {
        final String custom = EdgeConfig.getString("updateUrl", "");
        return custom == null || custom.isEmpty() ? DEFAULT_URL : custom;
    }

    public static int currentVersionCode(Context context) {
        try {
            final android.content.pm.PackageInfo info = context.getPackageManager()
                    .getPackageInfo(context.getPackageName(), 0);
            if (Build.VERSION.SDK_INT >= 28) {
                return (int) info.getLongVersionCode();
            }
            return info.versionCode;
        } catch (Throwable e) {
            return 0;
        }
    }

    public static String currentVersionLabel(Context context) {
        final int code = currentVersionCode(context);
        for (EdgeChangelog.Entry entry : EdgeChangelog.ENTRIES) {
            if (entry.versionCode == code) {
                return entry.version;
            }
        }
        return code > 0 ? String.valueOf(code) : "";
    }

    public static void check(Context context, Callback callback) {
        if (context == null) {
            return;
        }
        if (checking) {
            if (callback != null) {
                pendingCallbacks.add(callback);
            }
            return;
        }
        checking = true;
        final Context appContext = context.getApplicationContext();
        EdgeLog.info("OTA", "check start source=" + (EdgeConfig.getString("updateUrl", "").isEmpty() ? "github" : "custom"));
        new Thread(() -> {
            Info info = null;
            try {
                info = fetch(updateUrl());
            } catch (Throwable e) {
                FileLog.e(e);
            }
            final Info result = info;
            final int current = currentVersionCode(appContext);
            AndroidUtilities.runOnUIThread(() -> {
                checking = false;
                final ArrayList<Callback> queued = new ArrayList<>(pendingCallbacks);
                pendingCallbacks.clear();
                final boolean upToDate = result == null || result.versionCode <= current;
                if (result == null) {
                    EdgeLog.warn("OTA", "check failed: no server response or bad manifest");
                } else {
                    EdgeLog.info("OTA", "check result version=" + result.versionCode + " current=" + current
                            + (upToDate ? " up-to-date" : " update-available"));
                }
                try {
                    if (callback != null) {
                        callback.onResult(result, upToDate);
                    }
                } catch (Throwable e) {
                    FileLog.e(e);
                }
                for (Callback queuedCallback : queued) {
                    try {
                        queuedCallback.onResult(result, upToDate);
                    } catch (Throwable e) {
                        FileLog.e(e);
                    }
                }
            });
        }, "edge-updater").start();
    }

    /** The manifest may carry a plain string or an object {url, sha256}; both are accepted. */
    private static String readUrl(JSONObject json, String key) {
        final Object value = json.opt(key);
        if (value instanceof JSONObject) {
            return ((JSONObject) value).optString("url", "");
        }
        return json.optString(key, "");
    }

    private static String pickHash(JSONObject json, String chosenUrl, String arm64Url, String universalUrl) {
        if (chosenUrl != null && chosenUrl.equals(readUrl(json, "url"))) {
            final Object single = json.opt("url");
            final String singleHash = single instanceof JSONObject
                    ? ((JSONObject) single).optString("sha256", "") : json.optString("sha256", "");
            if (!singleHash.isEmpty()) {
                return singleHash;
            }
        }
        final String[] keys = new String[]{"arm64", "universal"};
        for (String key : keys) {
            final Object value = json.opt(key);
            if (value instanceof JSONObject) {
                final JSONObject object = (JSONObject) value;
                final String url = object.optString("url", "");
                if (url.equals(chosenUrl)) {
                    return object.optString("sha256", "");
                }
            }
        }
        return "";
    }

    /** arm64 phones take the small build, everything else falls back to the universal one. */
    private static String pickUrl(String single, String arm64, String universal) {
        boolean isArm64 = false;
        try {
            for (String abi : Build.SUPPORTED_ABIS) {
                if ("arm64-v8a".equals(abi)) {
                    isArm64 = true;
                    break;
                }
            }
        } catch (Throwable ignore) {
        }
        if (isArm64) {
            if (arm64 != null && !arm64.isEmpty()) {
                return arm64;
            }
            if (universal != null && !universal.isEmpty()) {
                return universal;
            }
        } else if (universal != null && !universal.isEmpty()) {
            return universal;
        }
        return single;
    }

    private static Info fetch(String url) throws Exception {
        HttpURLConnection connection = (HttpURLConnection) new URL(url).openConnection();
        connection.setConnectTimeout(10000);
        connection.setReadTimeout(10000);
        connection.setRequestProperty("User-Agent", "EdgeGram");
        try {
            final int code = connection.getResponseCode();
            if (code != 200) {
                return null;
            }
            final StringBuilder builder = new StringBuilder();
            try (InputStream is = connection.getInputStream()) {
                final byte[] buffer = new byte[8192];
                int read;
                while ((read = is.read(buffer)) > 0) {
                    builder.append(new String(buffer, 0, read, "UTF-8"));
                }
            }
            final JSONObject json = new JSONObject(builder.toString());
            final Info info = new Info();
            info.versionCode = json.optInt("versionCode", 0);
            info.versionName = json.optString("versionName", "");
            final String single = readUrl(json, "url");
            final String arm64 = readUrl(json, "arm64");
            final String universal = readUrl(json, "universal");
            info.url = pickUrl(single, arm64, universal);
            info.sha256 = pickHash(json, info.url, arm64, universal);
            info.changelog = json.optString("changelog", "");
            info.force = json.optBoolean("force", false);
            info.minVersion = json.optInt("minVersion", 0);
            return info.versionCode > 0 && !info.url.isEmpty() ? info : null;
        } finally {
            connection.disconnect();
        }
    }

    public static void showDialog(android.app.Activity activity, Info info) {
        if (activity == null || info == null) {
            return;
        }
        EdgeLog.info("OTA", "dialog version=" + info.versionCode
                + " forced=" + info.isForced(currentVersionCode(activity)));
        EdgeUpdateDialog.show(activity, info);
    }

    public static void downloadAndInstall(Context context, Info info) {
        if (context == null || info == null || info.url.isEmpty()) {
            return;
        }
        final Context appContext = context.getApplicationContext();
        final File dir = new File(appContext.getFilesDir(), "cache/updates");
        if (!dir.exists()) {
            dir.mkdirs();
        }
        final File target = new File(dir, "EdgeGram-update.apk");
        final android.app.Activity activity = context instanceof android.app.Activity ? (android.app.Activity) context : null;
        final org.telegram.ui.ActionBar.AlertDialog[] dialogRef = new org.telegram.ui.ActionBar.AlertDialog[1];
        final android.widget.TextView[] textRef = new android.widget.TextView[1];
        final android.widget.ProgressBar[] barRef = new android.widget.ProgressBar[1];
        final boolean[] cancelled = new boolean[]{false};

        if (activity != null) {
            AndroidUtilities.runOnUIThread(() -> {
                final android.widget.LinearLayout layout = new android.widget.LinearLayout(activity);
                layout.setOrientation(android.widget.LinearLayout.VERTICAL);
                final int pad = AndroidUtilities.dp(20);
                layout.setPadding(pad, pad, pad, pad);
                final android.widget.TextView text = new android.widget.TextView(activity);
                text.setText(EdgeConfig.tr("Downloading update\u2026 0%", "\u0417\u0430\u0433\u0440\u0443\u0437\u043a\u0430 \u043e\u0431\u043d\u043e\u0432\u043b\u0435\u043d\u0438\u044f\u2026 0%"));
                text.setTextSize(android.util.TypedValue.COMPLEX_UNIT_DIP, 15);
                text.setTextColor(org.telegram.ui.ActionBar.Theme.getColor(org.telegram.ui.ActionBar.Theme.key_dialogTextBlack));
                layout.addView(text);
                final android.widget.ProgressBar bar = new android.widget.ProgressBar(activity, null, android.R.attr.progressBarStyleHorizontal);
                bar.setMax(100);
                bar.setProgress(0);
                bar.setProgressTintList(android.content.res.ColorStateList.valueOf(
                        org.telegram.ui.ActionBar.Theme.getColor(org.telegram.ui.ActionBar.Theme.key_progressCircle)));
                bar.setProgressBackgroundTintList(android.content.res.ColorStateList.valueOf(
                        org.telegram.ui.ActionBar.Theme.getColor(org.telegram.ui.ActionBar.Theme.key_divider)));
                android.widget.LinearLayout.LayoutParams lp = new android.widget.LinearLayout.LayoutParams(
                        android.widget.LinearLayout.LayoutParams.MATCH_PARENT, AndroidUtilities.dp(6));
                lp.topMargin = AndroidUtilities.dp(14);
                layout.addView(bar, lp);
                textRef[0] = text;
                barRef[0] = bar;
                org.telegram.ui.ActionBar.AlertDialog.Builder builder = new org.telegram.ui.ActionBar.AlertDialog.Builder(activity);
                builder.setTitle(EdgeConfig.tr("Updating EdgeGram", "\u041e\u0431\u043d\u043e\u0432\u043b\u0435\u043d\u0438\u0435 EdgeGram"));
                builder.setView(layout);
                builder.setNegativeButton(EdgeConfig.tr("Cancel", "\u041e\u0442\u043c\u0435\u043d\u0430"), (d, w) -> {
                    cancelled[0] = true;
                    d.dismiss();
                });
                dialogRef[0] = builder.show();
            });
        }

        new Thread(() -> {
            try {
                HttpURLConnection connection = (HttpURLConnection) new URL(info.url).openConnection();
                connection.setConnectTimeout(15000);
                connection.setReadTimeout(30000);
                connection.setRequestProperty("User-Agent", "EdgeGram");
                final long total = Build.VERSION.SDK_INT >= 24
                        ? connection.getContentLengthLong() : connection.getContentLength();
                long written = 0;
                int lastPercent = -1;
                try (InputStream is = connection.getInputStream(); FileOutputStream os = new FileOutputStream(target)) {
                    final byte[] buffer = new byte[64 * 1024];
                    int read;
                    while ((read = is.read(buffer)) > 0) {
                        if (cancelled[0]) {
                            target.delete();
                            return;
                        }
                        os.write(buffer, 0, read);
                        written += read;
                        if (total > 0 && textRef[0] != null) {
                            final int percent = (int) (written * 100 / total);
                            if (percent != lastPercent) {
                                lastPercent = percent;
                                final int shown = percent;
                                AndroidUtilities.runOnUIThread(() -> {
                                    if (textRef[0] != null) {
                                        textRef[0].setText(EdgeConfig.tr("Downloading update\u2026 " + shown + "%",
                                                "\u0417\u0430\u0433\u0440\u0443\u0437\u043a\u0430 \u043e\u0431\u043d\u043e\u0432\u043b\u0435\u043d\u0438\u044f\u2026 " + shown + "%"));
                                    }
                                    if (barRef[0] != null) {
                                        barRef[0].setProgress(shown);
                                    }
                                });
                            }
                        }
                    }
                }
                final String expected = info.sha256;
                if (expected != null && !expected.isEmpty()) {
                    final String actual = sha256Of(target);
                    if (actual == null || !actual.equalsIgnoreCase(expected)) {
                        target.delete();
                        AndroidUtilities.runOnUIThread(() -> {
                            if (dialogRef[0] != null) {
                                dialogRef[0].dismiss();
                            }
                            android.widget.Toast.makeText(appContext,
                                    EdgeConfig.tr("Update file is corrupted, download cancelled", "\u0424\u0430\u0439\u043b \u043e\u0431\u043d\u043e\u0432\u043b\u0435\u043d\u0438\u044f \u043f\u043e\u0432\u0440\u0435\u0436\u0434\u0451\u043d, \u0437\u0430\u0433\u0440\u0443\u0437\u043a\u0430 \u043e\u0442\u043c\u0435\u043d\u0435\u043d\u0430"),
                                    android.widget.Toast.LENGTH_LONG).show();
                        });
                        return;
                    }
                }
                AndroidUtilities.runOnUIThread(() -> {
                    if (dialogRef[0] != null) {
                        dialogRef[0].dismiss();
                    }
                    install(appContext, target);
                });
            } catch (Throwable e) {
                FileLog.e(e);
                AndroidUtilities.runOnUIThread(() -> {
                    if (dialogRef[0] != null) {
                        dialogRef[0].dismiss();
                    }
                    android.widget.Toast.makeText(appContext,
                            EdgeConfig.tr("Download failed", "\u041d\u0435 \u0443\u0434\u0430\u043b\u043e\u0441\u044c \u0441\u043a\u0430\u0447\u0430\u0442\u044c \u043e\u0431\u043d\u043e\u0432\u043b\u0435\u043d\u0438\u0435"),
                            android.widget.Toast.LENGTH_LONG).show();
                });
            }
        }, "edge-update-download").start();
    }

    static String sha256Of(File file) {
        try (java.io.FileInputStream is = new java.io.FileInputStream(file)) {
            final java.security.MessageDigest digest = java.security.MessageDigest.getInstance("SHA-256");
            final byte[] buffer = new byte[8192];
            int read;
            while ((read = is.read(buffer)) > 0) {
                digest.update(buffer, 0, read);
            }
            final StringBuilder sb = new StringBuilder();
            for (byte b : digest.digest()) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString();
        } catch (Throwable e) {
            FileLog.e(e);
            return null;
        }
    }

    public static final int INSTALL_STARTED = 0;
    public static final int INSTALL_NEED_PERMISSION = 1;
    public static final int INSTALL_FAILED = 2;

    static int install(Context context, File apk) {
        try {
            if (Build.VERSION.SDK_INT >= 26 && !context.getPackageManager().canRequestPackageInstalls()) {
                EdgeLog.info("OTA", "install: opening unknown-sources permission");
                final Intent settings = new Intent(android.provider.Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES);
                settings.setData(Uri.parse("package:" + context.getPackageName()));
                settings.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                context.startActivity(settings);
                return INSTALL_NEED_PERMISSION;
            }
            final Uri uri = FileProvider.getUriForFile(context, context.getPackageName() + ".provider", apk);
            final Intent intent = new Intent(Intent.ACTION_VIEW);
            intent.setDataAndType(uri, "application/vnd.android.package-archive");
            intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION | Intent.FLAG_ACTIVITY_NEW_TASK);
            context.startActivity(intent);
            EdgeLog.info("OTA", "install: system installer opened");
            return INSTALL_STARTED;
        } catch (Throwable e) {
            FileLog.e(e);
            EdgeLog.error("OTA", "install failed: " + e.getClass().getSimpleName());
            return INSTALL_FAILED;
        }
    }
}
