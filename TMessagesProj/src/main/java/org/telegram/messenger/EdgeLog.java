package org.telegram.messenger;

import android.content.Context;
import android.os.Build;

import java.text.SimpleDateFormat;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Date;
import java.util.Locale;

/** Small in-memory log for EdgeGram events. Safe fields only: never put messages, keys, ids or URLs in here. */
public class EdgeLog {

    public static final int MAX_ENTRIES = 400;
    private static final int MAX_MESSAGE_LENGTH = 320;
    private static final char LEVEL_INFO = 'I';
    private static final char LEVEL_WARN = 'W';
    private static final char LEVEL_ERROR = 'E';
    private static final ArrayDeque<Entry> ENTRIES = new ArrayDeque<>();

    public static final class Entry {
        public final long time;
        public final char level;
        public final String tag;
        public final String message;

        Entry(long time, char level, String tag, String message) {
            this.time = time;
            this.level = level;
            this.tag = tag;
            this.message = message;
        }

        public String line() {
            return new SimpleDateFormat("HH:mm:ss.SSS", Locale.US).format(new Date(time))
                    + "  " + level + "/" + tag + "  " + message;
        }
    }

    public static void info(String tag, String message) {
        add(LEVEL_INFO, tag, message);
    }

    public static void warn(String tag, String message) {
        add(LEVEL_WARN, tag, message);
    }

    public static void error(String tag, String message) {
        add(LEVEL_ERROR, tag, message);
    }

    private static void add(char level, String tag, String message) {
        String safeTag = tag == null ? "EDGE" : tag.toUpperCase(Locale.US);
        String safeMessage = message == null ? "" : message;
        if (safeMessage.length() > MAX_MESSAGE_LENGTH) {
            safeMessage = safeMessage.substring(0, MAX_MESSAGE_LENGTH - 1) + "…";
        }
        final Entry entry = new Entry(System.currentTimeMillis(), level, safeTag, safeMessage);
        synchronized (ENTRIES) {
            ENTRIES.addLast(entry);
            if (ENTRIES.size() > MAX_ENTRIES) {
                ENTRIES.removeFirst();
            }
        }
    }

    public static ArrayList<Entry> entries() {
        synchronized (ENTRIES) {
            return new ArrayList<>(ENTRIES);
        }
    }

    public static void clear() {
        synchronized (ENTRIES) {
            ENTRIES.clear();
        }
    }

    public static String header(Context context) {
        final String versionName;
        final int versionCode = EdgeUpdater.currentVersionCode(context);
        final EdgeChangelog.Entry latest = EdgeChangelog.latest();
        versionName = latest != null ? latest.version : ("build " + versionCode);
        return "EdgeGram " + versionName + " (" + versionCode + ")\n"
                + "Android " + Build.VERSION.RELEASE + " (API " + Build.VERSION.SDK_INT + ")\n"
                + "Device: " + Build.MANUFACTURER + " " + Build.MODEL;
    }

    public static String text(Context context) {
        final StringBuilder builder = new StringBuilder();
        builder.append(header(context)).append('\n');
        builder.append("EdgeGram events only — no messages, phone numbers, keys or account ids\n");
        builder.append("----------------\n");
        for (Entry entry : entries()) {
            builder.append(entry.line()).append('\n');
        }
        return builder.toString().trim();
    }
}
