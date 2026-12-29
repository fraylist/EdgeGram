package org.telegram.messenger;

import android.app.Activity;
import android.app.Application;
import android.app.Dialog;
import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.os.Bundle;
import android.text.SpannableStringBuilder;
import android.text.Spanned;
import android.text.style.StyleSpan;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import org.telegram.ui.ActionBar.Theme;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.Locale;

/** Compact, three-state OTA window: available, downloading and ready to install. */
public class EdgeUpdateDialog {

    private static EdgeUpdateDialog current;

    private final Activity activity;
    private final EdgeUpdater.Info info;
    private final boolean forced;
    private final boolean dark;
    private final Dialog dialog;
    private final LinearLayout root;
    private final int background;
    private final int titleColor;
    private final int subColor;
    private final int accent;
    private final int fieldColor;
    private final int dividerColor;
    private final int successColor;

    private ProgressBar progressBar;
    private TextView percentView;
    private TextView sizeView;
    private TextView etaView;
    private volatile boolean cancelled;
    private boolean downloading;
    private boolean forceRetryNextLaunch;
    private boolean installAfterPermission;
    private File downloadedFile;
    private int lastLoggedProgress = -1;
    private volatile HttpURLConnection activeConnection;
    private final Application.ActivityLifecycleCallbacks lifecycleCallbacks;

    public EdgeUpdateDialog(Activity activity, EdgeUpdater.Info info) {
        this.activity = activity;
        this.info = info;
        this.forced = info.isForced(EdgeUpdater.currentVersionCode(activity));
        this.dark = Theme.isCurrentThemeDark();
        this.background = themeColor(Theme.key_dialogBackground, dark ? 0xFF182532 : 0xFFFFFFFF);
        this.titleColor = themeColor(Theme.key_dialogTextBlack, dark ? 0xFFF1F7FE : 0xFF172432);
        this.subColor = themeColor(Theme.key_dialogTextGray2, dark ? 0xFF8EA7BE : 0xFF657B90);
        this.accent = themeColor(Theme.key_featuredStickers_addButton, 0xFF3E97F2);
        this.fieldColor = dark ? 0xFF142536 : 0xFFEDF4FB;
        this.dividerColor = dark ? 0xFF233647 : 0xFFDDE8F1;
        this.successColor = 0xFF65C79B;

        lifecycleCallbacks = new Application.ActivityLifecycleCallbacks() {
            @Override public void onActivityCreated(Activity a, Bundle b) { }
            @Override public void onActivityStarted(Activity a) { }
            @Override public void onActivityResumed(Activity a) {
                if (a == activity && installAfterPermission) {
                    if (Build.VERSION.SDK_INT >= 26 && !activity.getPackageManager().canRequestPackageInstalls()) {
                        return;
                    }
                    installAfterPermission = false;
                    if (downloadedFile != null && dialog.isShowing()) {
                        final int result = EdgeUpdater.install(activity.getApplicationContext(), downloadedFile);
                        if (result == EdgeUpdater.INSTALL_STARTED) {
                            if (forced) {
                                forceRetryNextLaunch = true;
                                EdgeConfig.setString("lastUpdateCheck", "");
                            }
                            dialog.dismiss();
                        } else if (result == EdgeUpdater.INSTALL_NEED_PERMISSION) {
                            installAfterPermission = true;
                        } else {
                            Toast.makeText(activity.getApplicationContext(),
                                    EdgeConfig.tr("Couldn't open the installer", "Не удалось открыть установщик"),
                                    Toast.LENGTH_LONG).show();
                        }
                    }
                }
            }
            @Override public void onActivityPaused(Activity a) { }
            @Override public void onActivityStopped(Activity a) { }
            @Override public void onActivitySaveInstanceState(Activity a, Bundle b) { }
            @Override
            public void onActivityDestroyed(Activity a) {
                if (a == activity) {
                    cancelled = true;
                    try {
                        if (dialog.isShowing()) {
                            dialog.dismiss();
                        }
                    } catch (Throwable ignore) {
                    }
                }
            }
        };

        dialog = new Dialog(activity);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        root = new LinearLayout(activity);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(18), dp(18), dp(18), dp(12));
        final GradientDrawable shape = new GradientDrawable();
        shape.setShape(GradientDrawable.RECTANGLE);
        shape.setColor(background);
        shape.setCornerRadius(dp(24));
        root.setBackground(shape);
        dialog.setContentView(root);
        dialog.setOnDismissListener(d -> {
            if (downloading && !cancelled) {
                cancelled = true;
            }
            if (!cancelled && !forceRetryNextLaunch) {
                EdgeConfig.setString("lastUpdateCheck", String.valueOf(System.currentTimeMillis()));
            }
            try {
                activity.getApplication().unregisterActivityLifecycleCallbacks(lifecycleCallbacks);
            } catch (Throwable ignore) {
            }
            if (current == this) {
                current = null;
            }
        });
    }

    public static void show(Activity activity, EdgeUpdater.Info info) {
        if (activity == null || info == null || activity.isFinishing()
                || (Build.VERSION.SDK_INT >= Build.VERSION_CODES.JELLY_BEAN_MR1 && activity.isDestroyed())) {
            return;
        }
        if (current != null) {
            return;
        }
        final EdgeUpdateDialog updateDialog = new EdgeUpdateDialog(activity, info);
        current = updateDialog;
        updateDialog.showAvailable();
    }

    private int dp(float value) {
        return AndroidUtilities.dp(value);
    }

    private int themeColor(int key, int fallback) {
        try {
            final int color = Theme.getColor(key);
            return color == 0 ? fallback : color;
        } catch (Throwable e) {
            return fallback;
        }
    }

    private TextView text(CharSequence value, float size, int color, boolean bold) {
        final TextView view = new TextView(activity);
        view.setText(value);
        view.setTextSize(TypedValue.COMPLEX_UNIT_DIP, size);
        view.setTextColor(color);
        view.setTypeface(bold ? Typeface.DEFAULT_BOLD : Typeface.DEFAULT);
        view.setIncludeFontPadding(false);
        view.setLineSpacing(0, 1.12f);
        return view;
    }

    private static LinearLayout.LayoutParams lp(int width, int height) {
        return new LinearLayout.LayoutParams(width, height);
    }

    private static LinearLayout.LayoutParams lp(int width, int height, int left, int top, int right, int bottom) {
        final LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(width, height);
        params.setMargins(left, top, right, bottom);
        return params;
    }

    private GradientDrawable rounded(int color, float radius) {
        final GradientDrawable shape = new GradientDrawable();
        shape.setShape(GradientDrawable.RECTANGLE);
        shape.setColor(color);
        shape.setCornerRadius(radius);
        return shape;
    }

    private void setContent(View content) {
        root.removeAllViews();
        final LinearLayout.LayoutParams params = lp(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        content.setLayoutParams(params);
        root.addView(content);
        root.requestLayout();
        if (dialog.isShowing()) {
            root.post(this::resizeWindow);
        }
    }

    private void resizeWindow() {
        final Window window = dialog.getWindow();
        if (window != null) {
            window.setLayout(dp(316), WindowManager.LayoutParams.WRAP_CONTENT);
        }
    }

    private boolean openWindow(boolean cancellable) {
        dialog.setCancelable(cancellable);
        dialog.setCanceledOnTouchOutside(cancellable);
        try {
            activity.getApplication().registerActivityLifecycleCallbacks(lifecycleCallbacks);
        } catch (Throwable ignore) {
        }
        try {
            dialog.show();
        } catch (Throwable e) {
            FileLog.e(e);
            cancelled = true;
            try {
                activity.getApplication().unregisterActivityLifecycleCallbacks(lifecycleCallbacks);
            } catch (Throwable ignore) {
            }
            if (current == this) {
                current = null;
            }
            return false;
        }
        final Window window = dialog.getWindow();
        if (window != null) {
            window.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            window.addFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND);
            window.setDimAmount(0.72f);
            window.setGravity(Gravity.CENTER);
            window.setLayout(dp(316), WindowManager.LayoutParams.WRAP_CONTENT);
        }
        return true;
    }

    private View appHeader(String title, String subtitle) {
        final LinearLayout row = new LinearLayout(activity);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);

        final TextView icon = text("↓", 22, Color.WHITE, true);
        icon.setGravity(Gravity.CENTER);
        icon.setPadding(0, 0, 0, dp(2));
        final GradientDrawable iconBg = new GradientDrawable(
                GradientDrawable.Orientation.TL_BR,
                new int[]{0xFF5CB9FF, 0xFF2D7FDC});
        iconBg.setCornerRadius(dp(12));
        icon.setBackground(iconBg);
        row.addView(icon, lp(dp(40), dp(40)));

        final LinearLayout labels = new LinearLayout(activity);
        labels.setOrientation(LinearLayout.VERTICAL);
        labels.addView(text(title, 17, titleColor, true));
        final TextView sub = text(subtitle, 11, subColor, false);
        sub.setPadding(0, dp(3), 0, 0);
        labels.addView(sub);
        final LinearLayout.LayoutParams labelParams = new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
        labelParams.leftMargin = AndroidUtilities.dp(11);
        row.addView(labels, labelParams);
        return row;
    }

    private TextView pill(String value, boolean incoming, boolean newBuild) {
        final TextView view = text(value, 10.5f, newBuild ? accent : subColor, true);
        view.setGravity(Gravity.CENTER);
        view.setPadding(AndroidUtilities.dp(8), 0, AndroidUtilities.dp(8), 0);
        final int fill = newBuild ? (dark ? 0xFF183552 : 0xFFDDF0FF) : (dark ? 0xFF213446 : 0xFFE5EDF5);
        view.setBackground(rounded(fill, dp(8)));
        return view;
    }

    private String buildLabel(String version) {
        if (version == null) {
            return "";
        }
        final String value = version.trim();
        final int index = value.toLowerCase(Locale.US).lastIndexOf("build");
        if (index >= 0) {
            return "build " + value.substring(index + 5).trim();
        }
        return value;
    }

    private String currentBuildLabel() {
        final EdgeChangelog.Entry current = EdgeChangelog.latest();
        if (current != null) {
            return buildLabel(current.version);
        }
        return "build " + EdgeUpdater.currentVersionCode(activity);
    }

    private String nextBuildLabel() {
        final String label = buildLabel(info.versionName);
        return label.isEmpty() ? info.versionName : label;
    }

    private boolean hasChecksum() {
        return info.sha256 != null && !info.sha256.trim().isEmpty();
    }

    private boolean canUpdateUi() {
        return !cancelled && dialog.isShowing() && !activity.isFinishing()
                && !(Build.VERSION.SDK_INT >= Build.VERSION_CODES.JELLY_BEAN_MR1 && activity.isDestroyed());
    }

    private String baseVersion() {
        final String value = info.versionName == null ? "" : info.versionName;
        final int index = value.toLowerCase(Locale.US).indexOf("build");
        return (index > 0 ? value.substring(0, index) : value).trim();
    }

    private void addVersionLine(LinearLayout content) {
        final LinearLayout line = new LinearLayout(activity);
        line.setOrientation(LinearLayout.HORIZONTAL);
        line.setGravity(Gravity.CENTER_VERTICAL);
        line.addView(pill(currentBuildLabel(), true, false));
        final TextView arrow = text("→", 13, subColor, false);
        final LinearLayout.LayoutParams arrowParams = lp(LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        arrowParams.leftMargin = AndroidUtilities.dp(6);
        arrowParams.rightMargin = AndroidUtilities.dp(6);
        line.addView(arrow, arrowParams);
        line.addView(pill(nextBuildLabel(), true, true));
        content.addView(line, lp(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT, 0, AndroidUtilities.dp(14), 0, 0));
    }

    private void addSectionTitle(LinearLayout content, String value) {
        final TextView label = text(value, 10, subColor, true);
        label.setLetterSpacing(0.08f);
        content.addView(label, lp(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT, 1, AndroidUtilities.dp(15), 0, 0));
    }

    private void addBody(LinearLayout content) {
        final String changelog = info.changelog == null ? "" : info.changelog.trim();
        if (changelog.isEmpty()) {
            return;
        }
        addSectionTitle(content, EdgeConfig.tr("WHAT'S NEW", "ЧТО НОВОГО"));
        final int maxHeight = AndroidUtilities.dp(136);
        final ScrollView scroll = new ScrollView(activity) {
            @Override
            protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
                super.onMeasure(widthMeasureSpec, MeasureSpec.makeMeasureSpec(maxHeight, MeasureSpec.AT_MOST));
            }
        };
        scroll.setFillViewport(false);
        scroll.setVerticalScrollBarEnabled(false);
        scroll.setClipToPadding(false);
        final TextView body = text(changelog, 11.5f, titleColor, false);
        body.setAlpha(0.9f);
        body.setLineSpacing(AndroidUtilities.dp(1.6f), 1f);
        body.setPadding(AndroidUtilities.dp(2), 0, AndroidUtilities.dp(2), 0);
        scroll.addView(body, new ScrollView.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT));
        content.addView(scroll, lp(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT, 0, AndroidUtilities.dp(5), 0, 0));
    }

    private void addFyi(LinearLayout content, CharSequence value, int topMargin) {
        final TextView note = text(value, 10.5f, subColor, false);
        note.setLineSpacing(AndroidUtilities.dp(1.2f), 1f);
        note.setPadding(AndroidUtilities.dp(10), AndroidUtilities.dp(8), AndroidUtilities.dp(10), AndroidUtilities.dp(8));
        note.setBackground(rounded(fieldColor, dp(11)));
        content.addView(note, lp(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT, 0, topMargin, 0, 0));
    }

    private CharSequence lead(String lead, String rest) {
        final SpannableStringBuilder builder = new SpannableStringBuilder(lead).append(rest);
        builder.setSpan(new StyleSpan(Typeface.BOLD), 0, lead.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        return builder;
    }

    private TextView primaryButton(String value) {
        final TextView view = text(value, 12.5f, Color.WHITE, true);
        view.setGravity(Gravity.CENTER);
        view.setPadding(AndroidUtilities.dp(15), AndroidUtilities.dp(10), AndroidUtilities.dp(15), AndroidUtilities.dp(10));
        view.setBackground(rounded(accent, dp(12)));
        return view;
    }

    private TextView quietButton(String value) {
        final TextView view = text(value, 12, accent, true);
        view.setGravity(Gravity.CENTER);
        view.setPadding(AndroidUtilities.dp(7), AndroidUtilities.dp(10), AndroidUtilities.dp(7), AndroidUtilities.dp(10));
        return view;
    }

    private void addButtons(LinearLayout content, TextView quiet, TextView primary, int topMargin) {
        final LinearLayout row = new LinearLayout(activity);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.END | Gravity.CENTER_VERTICAL);
        if (quiet != null) {
            row.addView(quiet);
        }
        if (primary != null) {
            final LinearLayout.LayoutParams p = lp(LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT);
            if (quiet != null) {
                p.leftMargin = AndroidUtilities.dp(7);
            }
            row.addView(primary, p);
        }
        content.addView(row, lp(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT, 0, topMargin, 0, 0));
    }

    private void showAvailable() {
        final LinearLayout content = new LinearLayout(activity);
        content.setOrientation(LinearLayout.VERTICAL);
        content.addView(appHeader(
                EdgeConfig.tr("Update available", "Доступно обновление"),
                "EdgeGram " + baseVersion()));
        addVersionLine(content);
        addBody(content);
        addFyi(content, lead(
                EdgeConfig.tr("Your data stays.", "Данные останутся на месте. "),
                EdgeConfig.tr(" Installs over the app; chats and settings stay untouched.",
                        " Установится поверх приложения, чаты и настройки не тронет.")), AndroidUtilities.dp(12));

        final TextView later = quietButton(EdgeConfig.tr("Later", "Позже"));
        later.setOnClickListener(v -> dialog.dismiss());
        final TextView update = primaryButton(EdgeConfig.tr("Update", "Обновить"));
        update.setOnClickListener(v -> startDownload());
        addButtons(content, forced ? null : later, update, AndroidUtilities.dp(12));

        setContent(content);
        openWindow(!forced);
    }

    private void showLoading() {
        final LinearLayout content = new LinearLayout(activity);
        content.setOrientation(LinearLayout.VERTICAL);
        content.addView(text(EdgeConfig.tr("Downloading update", "Загрузка обновления"), 17, titleColor, true));
        final TextView sub = text(baseVersion() + "  ·  " + nextBuildLabel(), 11, subColor, false);
        sub.setPadding(0, dp(3), 0, 0);
        content.addView(sub);

        final LinearLayout progressWrap = new LinearLayout(activity);
        progressWrap.setOrientation(LinearLayout.VERTICAL);
        progressWrap.setGravity(Gravity.CENTER_HORIZONTAL);
        progressWrap.setPadding(0, AndroidUtilities.dp(18), 0, 0);
        percentView = text("0%", 46, titleColor, true);
        percentView.setGravity(Gravity.CENTER);
        progressWrap.addView(percentView);

        progressBar = new ProgressBar(activity, null, android.R.attr.progressBarStyleHorizontal);
        progressBar.setMax(100);
        progressBar.setProgress(0);
        progressBar.setProgressTintList(ColorStateList.valueOf(accent));
        progressBar.setProgressBackgroundTintList(ColorStateList.valueOf(dark ? 0xFF30485E : 0xFFC7DCEE));
        progressWrap.addView(progressBar, lp(LinearLayout.LayoutParams.MATCH_PARENT, dp(6), 0, AndroidUtilities.dp(17), 0, 0));

        final LinearLayout labels = new LinearLayout(activity);
        labels.setOrientation(LinearLayout.HORIZONTAL);
        labels.setGravity(Gravity.CENTER_VERTICAL);
        sizeView = text(EdgeConfig.tr("Starting…", "Начинаем…"), 10, subColor, false);
        etaView = text("", 10, subColor, true);
        etaView.setGravity(Gravity.END);
        labels.addView(sizeView, new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
        labels.addView(etaView, lp(LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT));
        progressWrap.addView(labels, lp(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT, 0, AndroidUtilities.dp(8), 0, 0));
        content.addView(progressWrap);

        addFyi(content, hasChecksum()
                        ? EdgeConfig.tr("After the download we check SHA-256 and only then open the installer. You can cancel at any time.",
                                "После загрузки проверим SHA-256 и только потом откроем установку. Можно отменить в любой момент.")
                        : EdgeConfig.tr("After the download Android will open its installer.",
                                "После загрузки откроется системное окно установки."),
                AndroidUtilities.dp(13));

        if (!forced) {
            final TextView cancel = primaryButton(EdgeConfig.tr("Cancel download", "Отменить загрузку"));
            cancel.setBackground(rounded(dark ? 0xFF223548 : 0xFFE3EEF8, dp(12)));
            cancel.setTextColor(subColor);
            cancel.setOnClickListener(v -> cancelDownload());
            addButtons(content, null, cancel, AndroidUtilities.dp(12));
        }

        setContent(content);
        dialog.setCancelable(false);
        dialog.setCanceledOnTouchOutside(false);
    }

    private void cancelDownload() {
        cancelled = true;
        EdgeLog.info("OTA", "download cancel requested");
        final HttpURLConnection connection = activeConnection;
        if (connection != null) {
            try {
                connection.disconnect();
            } catch (Throwable ignore) {
            }
        }
        dialog.dismiss();
    }

    private void startDownload() {
        if (downloading) {
            return;
        }
        downloading = true;
        cancelled = false;
        lastLoggedProgress = -1;
        final Context appContext = activity.getApplicationContext();
        showLoading();
        EdgeLog.info("OTA", "download start");

        new Thread(() -> {
            FileOutputStream os = null;
            HttpURLConnection connection = null;
            File target = null;
            try {
                final File dir = new File(appContext.getFilesDir(), "cache/updates");
                if (!dir.exists()) {
                    dir.mkdirs();
                }
                final File[] oldFiles = dir.listFiles((d, n) -> n.startsWith("EdgeGram-update"));
                if (oldFiles != null) {
                    for (File old : oldFiles) {
                        old.delete();
                    }
                }
                target = new File(dir, "EdgeGram-update-" + System.nanoTime() + ".apk");
                downloadedFile = target;
                connection = (HttpURLConnection) new URL(info.url).openConnection();
                activeConnection = connection;
                connection.setConnectTimeout(15000);
                connection.setReadTimeout(30000);
                connection.setRequestProperty("User-Agent", "EdgeGram");
                final long total = Build.VERSION.SDK_INT >= 24
                        ? connection.getContentLengthLong() : connection.getContentLength();
                final long started = System.currentTimeMillis();
                long written = 0;
                int lastPercent = -1;
                final byte[] buffer = new byte[64 * 1024];
                os = new FileOutputStream(target);
                try (InputStream is = connection.getInputStream()) {
                    if (total <= 0) {
                        AndroidUtilities.runOnUIThread(() -> {
                            if (percentView != null) {
                                percentView.setText("…");
                            }
                            if (progressBar != null) {
                                progressBar.setIndeterminate(true);
                            }
                        });
                    }
                    int read;
                    while ((read = is.read(buffer)) > 0) {
                        if (cancelled) {
                            target.delete();
                            return;
                        }
                        os.write(buffer, 0, read);
                        written += read;
                        if (total > 0) {
                            final int percent = (int) Math.min(100, written * 100 / total);
                            if (percent != lastPercent) {
                                lastPercent = percent;
                                final long elapsed = Math.max(1, System.currentTimeMillis() - started);
                                final long etaSeconds = written > 0 ? Math.max(1, (total - written) * elapsed / 1000 / written) : -1;
                                final long currentWritten = written;
                                AndroidUtilities.runOnUIThread(() -> updateProgress(percent, currentWritten, total, etaSeconds));
                            }
                        }
                    }
                } finally {
                    try {
                        os.close();
                    } catch (Throwable ignore) {
                    }
                }
                if (activeConnection == connection) {
                    activeConnection = null;
                }
                connection.disconnect();
                if (cancelled) {
                    EdgeLog.info("OTA", "download cancelled");
                    target.delete();
                    return;
                }

                final String expected = info.sha256;
                if (expected != null && !expected.isEmpty()) {
                    final String actual = EdgeUpdater.sha256Of(target);
                    if (actual == null || !actual.equalsIgnoreCase(expected)) {
                        EdgeLog.error("OTA", "sha256 mismatch");
                        target.delete();
                        AndroidUtilities.runOnUIThread(this::showCorrupted);
                        return;
                    }
                }
                downloadedFile = target;
                EdgeLog.info("OTA", "download complete, " + (hasChecksum() ? "sha256 ok" : "no sha256 in manifest"));
                AndroidUtilities.runOnUIThread(this::showReady);
            } catch (Throwable e) {
                FileLog.e(e);
                EdgeLog.error("OTA", "download failed: " + e.getClass().getSimpleName());
                if (os != null) {
                    try {
                        os.close();
                    } catch (Throwable ignore) {
                    }
                }
                if (target != null) {
                    target.delete();
                }
                if (activeConnection == connection) {
                    activeConnection = null;
                }
                if (cancelled) {
                    return;
                }
                AndroidUtilities.runOnUIThread(this::showFailed);
            }
        }, "edge-update-download").start();
    }

    private void updateProgress(int percent, long written, long total, long etaSeconds) {
        if (cancelled || !dialog.isShowing()) {
            return;
        }
        if (percentView != null) {
            percentView.setText(percent + "%");
        }
        final int milestone = percent / 25 * 25;
        if (milestone > lastLoggedProgress) {
            lastLoggedProgress = milestone;
            EdgeLog.info("OTA", "download " + Math.min(100, milestone) + "%");
        }
        if (progressBar != null) {
            progressBar.setProgress(percent);
        }
        if (sizeView != null) {
            sizeView.setText(EdgeConfig.tr(
                    String.format(Locale.US, "%.1f / %.1f MB", written / 1048576f, total / 1048576f),
                    String.format(Locale.US, "%.1f из %.1f МБ", written / 1048576f, total / 1048576f)));
        }
        if (etaView != null) {
            etaView.setText(etaText(etaSeconds));
        }
    }

    private String etaText(long seconds) {
        if (seconds <= 0) {
            return "";
        }
        if (seconds < 90) {
            return EdgeConfig.tr("~" + seconds + " sec", "~" + seconds + " сек");
        }
        final long minutes = Math.max(1, Math.round(seconds / 60f));
        return EdgeConfig.tr("~" + minutes + " min", "~" + minutes + " мин");
    }

    private void showCorrupted() {
        if (!canUpdateUi()) {
            return;
        }
        EdgeLog.error("OTA", "update file is corrupted");
        downloading = false;
        showFailure(EdgeConfig.tr("The update file is corrupted", "Файл обновления повреждён"),
                EdgeConfig.tr("The download was cancelled. Please try again.",
                        "Загрузка отменена. Попробуйте ещё раз."));
    }

    private void showFailed() {
        if (!canUpdateUi()) {
            return;
        }
        EdgeLog.error("OTA", "download failed");
        downloading = false;
        showFailure(EdgeConfig.tr("Couldn't download the update", "Не удалось скачать обновление"),
                EdgeConfig.tr("Check your connection and try again.",
                        "Проверьте подключение и попробуйте ещё раз."));
    }

    private void showFailure(String heading, String message) {
        final LinearLayout content = new LinearLayout(activity);
        content.setOrientation(LinearLayout.VERTICAL);
        content.addView(text(heading, 17, titleColor, true));
        final TextView body = text(message, 11.5f, subColor, false);
        body.setPadding(0, dp(6), 0, 0);
        content.addView(body);
        final TextView close = quietButton(EdgeConfig.tr("Close", "Закрыть"));
        close.setOnClickListener(v -> dialog.dismiss());
        final TextView retry = primaryButton(EdgeConfig.tr("Try again", "Повторить"));
        retry.setOnClickListener(v -> {
            downloading = false;
            startDownload();
        });
        addButtons(content, forced ? null : close, retry, AndroidUtilities.dp(16));
        setContent(content);
        dialog.setCancelable(!forced);
        dialog.setCanceledOnTouchOutside(!forced);
    }

    private void showReady() {
        if (!canUpdateUi()) {
            return;
        }
        EdgeLog.info("OTA", "ready to install");
        downloading = false;
        final LinearLayout content = new LinearLayout(activity);
        content.setOrientation(LinearLayout.VERTICAL);

        final TextView check = text("✓", 27, accent, true);
        check.setGravity(Gravity.CENTER);
        final GradientDrawable checkBg = new GradientDrawable();
        checkBg.setShape(GradientDrawable.OVAL);
        checkBg.setColor(dark ? 0xFF193652 : 0xFFDFF0FF);
        check.setBackground(checkBg);
        final LinearLayout checkRow = new LinearLayout(activity);
        checkRow.setGravity(Gravity.CENTER_HORIZONTAL);
        checkRow.addView(check, lp(dp(53), dp(53)));
        content.addView(checkRow, lp(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT, 0, AndroidUtilities.dp(2), 0, 0));

        final TextView heading = text(EdgeConfig.tr("Ready to install", "Готово к установке"), 18, titleColor, true);
        heading.setGravity(Gravity.CENTER);
        content.addView(heading, lp(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT, 0, AndroidUtilities.dp(13), 0, 0));

        final TextView body = text(EdgeConfig.tr("The file is ready. Android will open its installer — tap Install.",
                "Файл скачан. Откроется системное окно — нажмите «Установить»."), 10.5f, subColor, false);
        body.setGravity(Gravity.CENTER);
        content.addView(body, lp(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT, 0, AndroidUtilities.dp(7), 0, 0));

        if (hasChecksum()) {
            final TextView verified = text("✓  " + EdgeConfig.tr("SHA-256 matches", "SHA-256 совпадает"), 9.5f, successColor, true);
            verified.setGravity(Gravity.CENTER);
            verified.setBackground(rounded(dark ? 0xFF163326 : 0xFFE1F5EB, dp(17)));
            verified.setPadding(AndroidUtilities.dp(9), AndroidUtilities.dp(5), AndroidUtilities.dp(9), AndroidUtilities.dp(5));
            final LinearLayout verifiedRow = new LinearLayout(activity);
            verifiedRow.setGravity(Gravity.CENTER_HORIZONTAL);
            verifiedRow.addView(verified);
            content.addView(verifiedRow, lp(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT, 0, AndroidUtilities.dp(10), 0, 0));
        }

        addFyi(content, lead(
                EdgeConfig.tr("Your data stays.", "Данные останутся на месте. "),
                EdgeConfig.tr(" Chats, accounts and settings stay untouched.",
                        " Чаты, аккаунты и настройки не тронет.")), AndroidUtilities.dp(13));

        final TextView later = quietButton(EdgeConfig.tr("Later", "Позже"));
        later.setOnClickListener(v -> dialog.dismiss());
        final TextView install = primaryButton(EdgeConfig.tr("Install", "Установить"));
        install.setOnClickListener(v -> {
            if (downloadedFile != null) {
                final int result = EdgeUpdater.install(activity.getApplicationContext(), downloadedFile);
                if (result == EdgeUpdater.INSTALL_NEED_PERMISSION) {
                    installAfterPermission = true;
                    Toast.makeText(activity.getApplicationContext(),
                            EdgeConfig.tr("Allow installs for EdgeGram and come back — installation will continue.",
                                    "Разрешите установку для EdgeGram и вернитесь — установка продолжится."),
                            Toast.LENGTH_LONG).show();
                    return;
                }
                if (result == EdgeUpdater.INSTALL_FAILED) {
                    Toast.makeText(activity.getApplicationContext(),
                            EdgeConfig.tr("Couldn't open the installer", "Не удалось открыть установщик"),
                            Toast.LENGTH_LONG).show();
                    return;
                }
            }
            if (forced) {
                forceRetryNextLaunch = true;
                EdgeConfig.setString("lastUpdateCheck", "");
            }
            dialog.dismiss();
        });
        addButtons(content, forced ? null : later, install, AndroidUtilities.dp(12));

        setContent(content);
        dialog.setCancelable(!forced);
        dialog.setCanceledOnTouchOutside(!forced);
    }

}
