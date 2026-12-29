package org.telegram.ui;

import android.content.Context;
import android.content.Intent;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.text.SpannableStringBuilder;
import android.text.Spanned;
import android.text.TextUtils;
import android.text.style.ForegroundColorSpan;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.core.content.FileProvider;

import org.telegram.messenger.AccountInstance;
import org.telegram.messenger.AndroidUtilities;
import org.telegram.messenger.ApplicationLoader;
import org.telegram.messenger.EdgeConfig;
import org.telegram.messenger.EdgeLog;
import org.telegram.messenger.SendMessagesHelper;
import org.telegram.ui.ActionBar.ActionBar;
import org.telegram.ui.ActionBar.AlertDialog;
import org.telegram.ui.ActionBar.BaseFragment;
import org.telegram.ui.ActionBar.Theme;
import org.telegram.ui.Components.LayoutHelper;

import java.io.File;
import java.io.FileOutputStream;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Locale;

/** EdgeGram-only diagnostic log: visible, copyable, and sent to the author from inside the app. */
public class EdgeLogsActivity extends BaseFragment {

    private static final String AUTHOR_USERNAME = "fru2nyanya";
    private static final String FILTER_ALL = "all";
    private static final String FILTER_ERRORS = "errors";
    private static final String FILTER_OTA = "OTA";
    private static final String FILTER_STT = "STT";
    private static final String FILTER_SYNC = "SYNC";
    private static final int MESSAGE_PART_LIMIT = 3500;

    private LinearLayout list;
    private LinearLayout filterRow;
    private TextView logView;
    private TextView statsView;
    private final ArrayList<TextView> filterViews = new ArrayList<>();
    private String filter = FILTER_ALL;
    private boolean sending;
    private boolean confirming;

    private TextView textView(Context context, CharSequence text, float size, int color, boolean bold) {
        final TextView view = new TextView(context);
        view.setText(text);
        view.setTextSize(TypedValue.COMPLEX_UNIT_DIP, size);
        view.setTextColor(color);
        view.setTypeface(bold ? Typeface.DEFAULT_BOLD : Typeface.DEFAULT);
        view.setLineSpacing(AndroidUtilities.dp(1.5f), 1f);
        return view;
    }

    private GradientDrawable rounded(int color, float radius) {
        final GradientDrawable shape = new GradientDrawable();
        shape.setShape(GradientDrawable.RECTANGLE);
        shape.setColor(color);
        shape.setCornerRadius(radius);
        return shape;
    }

    private TextView chip(Context context, String value, int color, int background) {
        final TextView view = textView(context, value, 10.5f, color, false);
        view.setGravity(Gravity.CENTER);
        view.setPadding(AndroidUtilities.dp(9), AndroidUtilities.dp(4), AndroidUtilities.dp(9), AndroidUtilities.dp(4));
        view.setBackground(rounded(background, AndroidUtilities.dp(9)));
        return view;
    }

    private TextView button(Context context, String value, int textColor, int backgroundColor) {
        final TextView view = textView(context, value, 11.5f, textColor, true);
        view.setGravity(Gravity.CENTER);
        view.setPadding(AndroidUtilities.dp(8), AndroidUtilities.dp(10), AndroidUtilities.dp(8), AndroidUtilities.dp(10));
        view.setBackground(rounded(backgroundColor, AndroidUtilities.dp(12)));
        return view;
    }

    @Override
    public View createView(Context context) {
        filter = FILTER_ALL;
        filterViews.clear();
        actionBar.setBackButtonImage(org.telegram.messenger.R.drawable.ic_ab_back);
        actionBar.setAllowOverlayTitle(true);
        actionBar.setTitle(EdgeConfig.tr("EdgeGram logs", "Логи EdgeGram"));
        actionBar.setOccupyStatusBar(!AndroidUtilities.isTablet());
        actionBar.setActionBarMenuOnItemClick(new ActionBar.ActionBarMenuOnItemClick() {
            @Override
            public void onItemClick(int id) {
                if (id == -1) {
                    finishFragment();
                }
            }
        });

        final FrameLayout root = new FrameLayout(context);
        root.setBackgroundColor(Theme.getColor(Theme.key_windowBackgroundGray));
        fragmentView = root;

        final ScrollView scroll = new ScrollView(context);
        scroll.setClipToPadding(false);
        list = new LinearLayout(context);
        list.setOrientation(LinearLayout.VERTICAL);
        list.setPadding(AndroidUtilities.dp(15), AndroidUtilities.dp(12), AndroidUtilities.dp(15), AndroidUtilities.dp(28));
        scroll.addView(list, LayoutHelper.createScroll(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, Gravity.TOP));
        root.addView(scroll, LayoutHelper.createFrame(LayoutHelper.MATCH_PARENT, LayoutHelper.MATCH_PARENT));

        final int primary = Theme.getColor(Theme.key_windowBackgroundWhiteBlackText);
        final int secondary = Theme.getColor(Theme.key_windowBackgroundWhiteGrayText2);
        final int accent = Theme.getColor(Theme.key_featuredStickers_addButton);
        final int card = Theme.getColor(Theme.key_windowBackgroundWhite);

        final TextView lead = textView(context,
                EdgeConfig.tr("Only EdgeGram events: updates, voice transcription, sync and errors. No messages, phone numbers, keys or account ids.",
                        "Только события EdgeGram: обновления, расшифровка голосовых, синхронизация и ошибки. Без сообщений, номеров, ключей и аккаунтов."),
                12.5f, secondary, false);
        list.addView(lead);

        final String appVersion = EdgeConfig.tr("EdgeGram ", "EdgeGram ") + (org.telegram.messenger.EdgeChangelog.latest() != null
                ? org.telegram.messenger.EdgeChangelog.latest().version : ("build " + org.telegram.messenger.EdgeUpdater.currentVersionCode(context)));
        final LinearLayout meta1 = new LinearLayout(context);
        meta1.setOrientation(LinearLayout.HORIZONTAL);
        meta1.setPadding(0, AndroidUtilities.dp(11), 0, 0);
        meta1.addView(chip(context, appVersion, accent, 0x224F8BF0));
        final LinearLayout.LayoutParams androidParams = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        androidParams.leftMargin = AndroidUtilities.dp(6);
        meta1.addView(chip(context, "Android " + android.os.Build.VERSION.RELEASE + " (API " + android.os.Build.VERSION.SDK_INT + ")", secondary, 0x1A172533), androidParams);
        list.addView(meta1);
        final LinearLayout meta2 = new LinearLayout(context);
        meta2.setOrientation(LinearLayout.HORIZONTAL);
        meta2.setPadding(0, AndroidUtilities.dp(6), 0, 0);
        meta2.addView(chip(context, android.os.Build.MANUFACTURER + " " + android.os.Build.MODEL, secondary, 0x1A172533));
        list.addView(meta2);

        final LinearLayout actions = new LinearLayout(context);
        actions.setOrientation(LinearLayout.HORIZONTAL);
        actions.setPadding(0, AndroidUtilities.dp(13), 0, 0);
        final TextView copy = button(context, EdgeConfig.tr("Copy", "Скопировать"), accent, 0x1A2D70B0);
        final TextView share = button(context, EdgeConfig.tr("Share", "Поделиться"), accent, 0x1A2D70B0);
        final TextView clear = button(context, EdgeConfig.tr("Clear", "Очистить"), 0xFFFF9C9C, 0x222A202B);
        copy.setOnClickListener(v -> copyLogs());
        share.setOnClickListener(v -> shareLogs());
        clear.setOnClickListener(v -> confirmClear());
        addWeighted(actions, copy, 1);
        addWeighted(actions, share, 1);
        addWeighted(actions, clear, 1);
        list.addView(actions);

        filterRow = new LinearLayout(context);
        filterRow.setOrientation(LinearLayout.HORIZONTAL);
        filterRow.setPadding(0, AndroidUtilities.dp(13), 0, 0);
        addFilter(context, filterRow, FILTER_ALL, EdgeConfig.tr("All", "Все"));
        addFilter(context, filterRow, FILTER_ERRORS, EdgeConfig.tr("Errors", "Ошибки"));
        addFilter(context, filterRow, FILTER_OTA, "OTA");
        addFilter(context, filterRow, FILTER_STT, "STT");
        addFilter(context, filterRow, FILTER_SYNC, EdgeConfig.tr("Sync", "Синхр."));
        list.addView(filterRow);

        final LinearLayout logBox = new LinearLayout(context);
        logBox.setOrientation(LinearLayout.VERTICAL);
        logBox.setPadding(AndroidUtilities.dp(12), AndroidUtilities.dp(10), AndroidUtilities.dp(12), AndroidUtilities.dp(10));
        logBox.setBackground(rounded(Theme.isCurrentThemeDark() ? 0xFF09111B : 0xFFF0F5FA, AndroidUtilities.dp(17)));
        final LinearLayout.LayoutParams logBoxParams = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        logBoxParams.topMargin = AndroidUtilities.dp(11);
        list.addView(logBox, logBoxParams);

        statsView = textView(context, "", 10.5f, secondary, false);
        logBox.addView(statsView);
        logView = textView(context, "", 10.5f, primary, false);
        logView.setTypeface(Typeface.MONOSPACE);
        logView.setTextIsSelectable(true);
        logView.setLineSpacing(AndroidUtilities.dp(4), 1f);
        logView.setPadding(0, AndroidUtilities.dp(8), 0, 0);
        logBox.addView(logView);

        final TextView footer = textView(context,
                EdgeConfig.tr("Nothing is sent automatically. After confirming, a .txt file goes to @fru2nyanya from your account.",
                        "Ничего не отправляется автоматически. После подтверждения файл .txt уходит в @fru2nyanya от твоего аккаунта."),
                11, secondary, false);
        footer.setPadding(0, AndroidUtilities.dp(13), 0, 0);
        list.addView(footer);

        final TextView send = button(context, EdgeConfig.tr("Send logs to developer", "Отправить логи разработчику"), 0xFFFFFFFF, accent);
        send.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 12);
        send.setOnClickListener(v -> confirmSendLogs());
        final LinearLayout.LayoutParams sendParams = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        sendParams.topMargin = AndroidUtilities.dp(13);
        list.addView(send, sendParams);

        scroll.post(() -> {
            final int pad = Math.max(AndroidUtilities.dp(8), actionBar.getHeight() - AndroidUtilities.statusBarHeight + AndroidUtilities.dp(6));
            list.setPadding(AndroidUtilities.dp(15), pad, AndroidUtilities.dp(15), AndroidUtilities.dp(28));
        });

        refreshUi(context);
        return root;
    }

    private void addWeighted(LinearLayout row, View view, float weight) {
        final LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, weight);
        params.leftMargin = AndroidUtilities.dp(3);
        params.rightMargin = AndroidUtilities.dp(3);
        row.addView(view, params);
    }

    private void addFilter(Context context, LinearLayout row, String key, String label) {
        final TextView chip = chip(context, label, Theme.getColor(Theme.key_windowBackgroundWhiteGrayText2), 0x1A172533);
        chip.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 10);
        chip.setPadding(AndroidUtilities.dp(8), AndroidUtilities.dp(5), AndroidUtilities.dp(8), AndroidUtilities.dp(5));
        chip.setTag(key);
        chip.setOnClickListener(v -> {
            filter = key;
            refreshUi(context);
        });
        filterViews.add(chip);
        final LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        params.rightMargin = AndroidUtilities.dp(5);
        row.addView(chip, params);
    }

    private void updateFilters(Context context) {
        final int accent = Theme.getColor(Theme.key_featuredStickers_addButton);
        final int secondary = Theme.getColor(Theme.key_windowBackgroundWhiteGrayText2);
        for (TextView view : filterViews) {
            final boolean active = String.valueOf(view.getTag()).equals(filter);
            view.setTextColor(active ? 0xFFFFFFFF : secondary);
            view.setBackground(rounded(active ? 0xCC2A5E99 : 0x1A172533, AndroidUtilities.dp(15)));
        }
    }

    private boolean isFiltered(EdgeLog.Entry entry) {
        if (FILTER_ALL.equals(filter)) {
            return true;
        }
        if (FILTER_ERRORS.equals(filter)) {
            return entry.level == 'W' || entry.level == 'E';
        }
        return filter.equals(entry.tag);
    }

    private void refreshUi(Context context) {
        if (logView == null) {
            return;
        }
        updateFilters(context);
        final ArrayList<EdgeLog.Entry> entries = EdgeLog.entries();
        final SpannableStringBuilder builder = new SpannableStringBuilder();
        int shown = 0;
        int bytes = 0;
        final int primary = Theme.getColor(Theme.key_windowBackgroundWhiteBlackText);
        final int warning = Theme.isCurrentThemeDark() ? 0xFFF4CB76 : 0xFFA15B00;
        final int error = Theme.isCurrentThemeDark() ? 0xFFFF8D8D : 0xFFB3261E;
        for (EdgeLog.Entry entry : entries) {
            if (!isFiltered(entry)) {
                continue;
            }
            final String line = entry.line();
            final int start = builder.length();
            builder.append(line).append('\n');
            builder.setSpan(new ForegroundColorSpan(entry.level == 'E' ? error : entry.level == 'W' ? warning : primary),
                    start, start + line.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
            shown++;
            bytes += line.length() * 2;
        }
        if (shown == 0) {
            logView.setText(EdgeConfig.tr("No events yet. Reproduce the problem and come back.",
                    "Событий пока нет. Повтори действие и вернись на этот экран."));
        } else {
            logView.setText(builder);
        }
        final int kb = (bytes + 1023) / 1024;
        statsView.setText(shown + " " + EdgeConfig.tr("lines", "строк") + "  ·  "
                + EdgeConfig.tr("memory only", "только в памяти") + "  ·  "
                + kb + " " + EdgeConfig.tr("KB", "КБ"));
    }

    private String fullLog(Context context) {
        return EdgeLog.text(context);
    }

    private File writeLogFile(Context context) throws Exception {
        final File dir = new File(context.getFilesDir(), "cache");
        if (!dir.exists()) {
            dir.mkdirs();
        }
        final File file = new File(dir, "EdgeGram-logs.txt");
        try (OutputStreamWriter writer = new OutputStreamWriter(
                new FileOutputStream(file), StandardCharsets.UTF_8)) {
            writer.write(fullLog(context));
        }
        return file;
    }

    private boolean hasLogs() {
        if (EdgeLog.entries().isEmpty()) {
            final Context context = getParentActivity();
            if (context != null) {
                Toast.makeText(context, EdgeConfig.tr("No events yet", "Событий пока нет"), Toast.LENGTH_SHORT).show();
            }
            return false;
        }
        return true;
    }

    private void copyLogs() {
        if (!hasLogs()) {
            return;
        }
        final Context context = getParentActivity();
        if (context == null) {
            return;
        }
        AndroidUtilities.addToClipboard(fullLog(context));
        Toast.makeText(context, EdgeConfig.tr("Logs copied", "Логи скопированы"), Toast.LENGTH_SHORT).show();
    }

    private void shareLogs() {
        if (!hasLogs()) {
            return;
        }
        final Context context = getParentActivity();
        if (context == null) {
            return;
        }
        try {
            final File file = writeLogFile(context);
            final Uri uri = FileProvider.getUriForFile(context, context.getPackageName() + ".provider", file);
            final Intent intent = new Intent(Intent.ACTION_SEND);
            intent.setType("text/plain");
            intent.putExtra(Intent.EXTRA_SUBJECT, "EdgeGram logs");
            intent.putExtra(Intent.EXTRA_STREAM, uri);
            intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
            context.startActivity(Intent.createChooser(intent, EdgeConfig.tr("Share logs", "Поделиться логами")));
        } catch (Throwable e) {
            Toast.makeText(context, EdgeConfig.tr("Couldn't share logs", "Не удалось поделиться логами"), Toast.LENGTH_SHORT).show();
        }
    }

    private void confirmClear() {
        if (EdgeLog.entries().isEmpty()) {
            return;
        }
        final Context context = getParentActivity();
        if (context == null) {
            return;
        }
        new AlertDialog.Builder(context)
                .setTitle(EdgeConfig.tr("Clear logs?", "Очистить логи?"))
                .setMessage(EdgeConfig.tr("All EdgeGram log entries will be removed.", "Все записи логов EdgeGram будут удалены."))
                .setPositiveButton(EdgeConfig.tr("Clear", "Очистить"), (d, w) -> {
                    EdgeLog.clear();
                    refreshUi(context);
                })
                .setNegativeButton(EdgeConfig.tr("Cancel", "Отмена"), null)
                .show();
    }

    private void confirmSendLogs() {
        if (sending || confirming) {
            return;
        }
        if (!hasLogs()) {
            return;
        }
        final Context context = getParentActivity();
        if (context == null) {
            return;
        }
        final int count = EdgeLog.entries().size();
        confirming = true;
        final AlertDialog dialog = new AlertDialog.Builder(context)
                .setTitle(EdgeConfig.tr("Send logs to the developer?", "Отправить логи разработчику?"))
                .setMessage(EdgeConfig.tr("The EdgeGram log (" + count + " lines) will be sent to @fru2nyanya as a .txt file from your account. Its caption contains only the version, Android and device model; the file contains EdgeGram events: no messages, keys or personal data.",
                        "Лог EdgeGram (" + count + " строк) уйдёт в личные сообщения @fru2nyanya файлом .txt от твоего аккаунта. В подписи — только версия, Android и модель устройства; в файле — события EdgeGram: без сообщений, ключей и личных данных."))
                .setPositiveButton(EdgeConfig.tr("Send", "Отправить"), (d, w) -> sendLogsToDeveloper())
                .setNegativeButton(EdgeConfig.tr("Cancel", "Отмена"), null)
                .create();
        dialog.setOnDismissListener(d -> confirming = false);
        dialog.show();
    }

    private void sendLogsToDeveloper() {
        if (sending) {
            return;
        }
        final Context context = getParentActivity();
        if (context == null) {
            return;
        }
        sending = true;
        final File logFile;
        final Uri logUri;
        try {
            logFile = writeLogFile(context);
            logUri = FileProvider.getUriForFile(context, context.getPackageName() + ".provider", logFile);
        } catch (Throwable e) {
            sending = false;
            Toast.makeText(context, EdgeConfig.tr("Couldn't prepare the log file", "Не удалось подготовить файл лога"), Toast.LENGTH_SHORT).show();
            return;
        }
        final String header = EdgeLog.header(context);
        final int count = EdgeLog.entries().size();
        final int account = currentAccount;
        Toast.makeText(context, EdgeConfig.tr("Sending logs…", "Отправляю логи…"), Toast.LENGTH_SHORT).show();
        org.telegram.messenger.MessagesController.getInstance(account).getUserNameResolver().resolve(AUTHOR_USERNAME, peerId -> {
            sending = false;
            final Context ctx = ApplicationLoader.applicationContext;
            if (peerId == null || peerId == Long.MAX_VALUE) {
                Toast.makeText(ctx, EdgeConfig.tr("Couldn't find @fru2nyanya. Check your connection.",
                        "Не удалось найти @fru2nyanya. Проверьте подключение."), Toast.LENGTH_LONG).show();
                return;
            }
            SendMessagesHelper.prepareSendingDocument(
                    AccountInstance.getInstance(account),
                    null,
                    null,
                    logUri,
                    header,
                    "text/plain",
                    peerId,
                    null,
                    null,
                    null,
                    null,
                    null,
                    true,
                    0,
                    null,
                    null,
                    false);
            EdgeLog.info("LOGS", "sent file to @fru2nyanya: lines=" + count);
            if (getParentActivity() != null) {
                refreshUi(getParentActivity());
            }
            Toast.makeText(ctx, EdgeConfig.tr("Log file sent to @fru2nyanya", "Файл логов отправлен @fru2nyanya"), Toast.LENGTH_SHORT).show();
        });
    }

    private static ArrayList<String> splitMessages(String text) {
        final ArrayList<String> parts = new ArrayList<>();
        int start = 0;
        while (start < text.length()) {
            int end = Math.min(text.length(), start + MESSAGE_PART_LIMIT);
            if (end < text.length()) {
                final int newline = text.lastIndexOf('\n', end);
                if (newline > start + MESSAGE_PART_LIMIT / 2) {
                    end = newline + 1;
                }
            }
            parts.add(text.substring(start, end));
            start = end;
        }
        if (parts.isEmpty()) {
            parts.add("");
        }
        return parts;
    }

    @Override
    public void onResume() {
        super.onResume();
        if (getParentActivity() != null) {
            refreshUi(getParentActivity());
        }
    }
}
