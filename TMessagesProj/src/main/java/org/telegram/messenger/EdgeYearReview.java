package org.telegram.messenger;

import android.text.TextUtils;

import org.telegram.tlgen.TLGen_Chat;
import org.telegram.tlgen.TLGen_User;
import org.telegram.SQLite.SQLiteCursor;
import org.telegram.SQLite.SQLiteDatabase;

import java.io.File;
import java.util.Calendar;
import java.util.Locale;

/** Local year-in-review numbers for the EdgeGram story screen. Nothing leaves the device. */
public class EdgeYearReview {

    public static class Stats {
        public int year;
        public int daysTogether;
        public long messagesTotal;
        public long messagesOut;
        public long messagesIn;
        public long chats;
        public long photoBytes;
        public long videoBytes;
        public long fileBytes;
        public int favouriteHour = -1;
        public String mostActiveDay;
        public long mediaCount;
        public String topChatTitle;
        public long topChatMessages;

        public long mediaBytes() {
            return photoBytes + videoBytes + fileBytes;
        }
    }

    public interface Callback {
        void onStats(Stats stats);
    }

    public static void load(final int account, final Callback callback) {
        Utilities.globalQueue.postRunnable(() -> {
            final Stats stats = new Stats();
            try {
                collect(account, stats);
            } catch (Throwable e) {
                FileLog.e(e);
            }
            AndroidUtilities.runOnUIThread(() -> callback.onStats(stats));
        });
    }

    private static long yearStart() {
        final Calendar c = Calendar.getInstance();
        c.set(Calendar.DAY_OF_YEAR, 1);
        c.set(Calendar.HOUR_OF_DAY, 0);
        c.set(Calendar.MINUTE, 0);
        c.set(Calendar.SECOND, 0);
        c.set(Calendar.MILLISECOND, 0);
        return c.getTimeInMillis() / 1000L;
    }

    private static void collect(int account, Stats stats) {
        final SQLiteDatabase db = MessagesStorage.getInstance(account).getDatabase();
        if (db == null) {
            return;
        }
        final long since = yearStart();
        stats.year = Calendar.getInstance().get(Calendar.YEAR);

        SQLiteCursor cursor = null;
        try {
            cursor = db.queryFinalized("SELECT out, COUNT(*) FROM messages_v2 WHERE date >= " + since + " GROUP BY out");
            while (cursor.next()) {
                final int out = cursor.intValue(0);
                final long count = cursor.longValue(1);
                stats.messagesTotal += count;
                if (out == 1) {
                    stats.messagesOut += count;
                } else {
                    stats.messagesIn += count;
                }
            }
        } catch (Throwable e) {
            FileLog.e(e);
        } finally {
            if (cursor != null) {
                cursor.dispose();
            }
        }

        try {
            cursor = db.queryFinalized("SELECT COUNT(DISTINCT uid) FROM messages_v2 WHERE date >= " + since);
            if (cursor.next()) {
                stats.chats = cursor.longValue(0);
            }
        } catch (Throwable e) {
            FileLog.e(e);
        } finally {
            if (cursor != null) {
                cursor.dispose();
            }
        }

        try {
            cursor = db.queryFinalized("SELECT strftime('%H', date, 'unixepoch') AS h, COUNT(*) AS c FROM messages_v2 WHERE date >= "
                    + since + " GROUP BY h ORDER BY c DESC LIMIT 1");
            if (cursor.next()) {
                try {
                    stats.favouriteHour = Integer.parseInt(cursor.stringValue(0));
                } catch (Throwable ignore) {
                }
            }
        } catch (Throwable e) {
            FileLog.e(e);
        } finally {
            if (cursor != null) {
                cursor.dispose();
            }
        }

        try {
            cursor = db.queryFinalized("SELECT strftime('%Y-%m-%d', date, 'unixepoch') AS d, COUNT(*) AS c FROM messages_v2 WHERE date >= "
                    + since + " GROUP BY d ORDER BY c DESC LIMIT 1");
            if (cursor.next()) {
                stats.mostActiveDay = cursor.stringValue(0);
            }
        } catch (Throwable e) {
            FileLog.e(e);
        } finally {
            if (cursor != null) {
                cursor.dispose();
            }
        }

        try {
            cursor = db.queryFinalized("SELECT COUNT(*) FROM messages_v2 WHERE date >= " + since + " AND media != 0");
            if (cursor.next()) {
                stats.mediaCount = cursor.longValue(0);
            }
        } catch (Throwable e) {
            FileLog.e(e);
        } finally {
            if (cursor != null) {
                cursor.dispose();
            }
        }

        long topUid = 0;
        try {
            cursor = db.queryFinalized("SELECT uid, COUNT(*) AS c FROM messages_v2 WHERE date >= " + since + " GROUP BY uid ORDER BY c DESC LIMIT 1");
            if (cursor.next()) {
                topUid = cursor.longValue(0);
                stats.topChatMessages = cursor.longValue(1);
            }
        } catch (Throwable e) {
            FileLog.e(e);
        } finally {
            if (cursor != null) {
                cursor.dispose();
            }
        }
        if (topUid != 0) {
            final String title = dialogTitle(account, topUid);
            stats.topChatTitle = TextUtils.isEmpty(title) ? null : title;
        }

        stats.photoBytes = dirSize(FileLoader.getDirectory(FileLoader.MEDIA_DIR_IMAGE));
        stats.videoBytes = dirSize(FileLoader.getDirectory(FileLoader.MEDIA_DIR_VIDEO));
        stats.fileBytes = dirSize(FileLoader.getDirectory(FileLoader.MEDIA_DIR_DOCUMENT));

        try {
            final long installed = ApplicationLoader.applicationContext.getPackageManager()
                    .getPackageInfo(ApplicationLoader.applicationContext.getPackageName(), 0).firstInstallTime;
            stats.daysTogether = (int) Math.max(1, (System.currentTimeMillis() - installed) / 86400000L);
        } catch (Throwable ignore) {
            stats.daysTogether = 1;
        }
    }

    private static String dialogTitle(int account, long uid) {
        try {
            final MessagesController controller = MessagesController.getInstance(account);
            if (uid > 0) {
                final TLGen_User user = controller.getUser(uid);
                if (user != null) {
                    return ContactsController.formatName(user.first_name, user.last_name);
                }
            } else {
                final TLGen_Chat chat = controller.getChat(-uid);
                if (chat != null) {
                    return chat.title;
                }
            }
        } catch (Throwable ignore) {
        }
        return null;
    }

    private static long dirSize(File dir) {
        if (dir == null || !dir.exists()) {
            return 0;
        }
        long size = 0;
        final File[] files = dir.listFiles();
        if (files == null) {
            return 0;
        }
        for (File f : files) {
            if (f.isDirectory()) {
                size += dirSize(f);
            } else {
                size += f.length();
            }
        }
        return size;
    }

    public static String formatSize(long bytes) {
        if (bytes < 1024L * 1024L) {
            return String.format(Locale.US, "%d %s", bytes / 1024L, EdgeConfig.tr("KB", "КБ"));
        }
        if (bytes < 1024L * 1024L * 1024L) {
            return String.format(Locale.US, "%d %s", bytes / (1024L * 1024L), EdgeConfig.tr("MB", "МБ"));
        }
        return String.format(Locale.US, "%.0f %s", bytes / (1024.0 * 1024.0 * 1024.0), EdgeConfig.tr("GB", "ГБ"));
    }
}
