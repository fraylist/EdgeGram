package org.telegram.messenger;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.io.File;

import org.telegram.tgnet.TLRPC;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;

/** Local history of messages deleted by the other side and of message edits. One database per account. */
public class EdgeStore {

    public static class Edit {
        public int date;
        public String oldText;
        public String newText;
    }

    private static final EdgeStore[] instances = new EdgeStore[UserConfig.MAX_ACCOUNT_COUNT];

    /** Ready counts for the chat list, keyed by "account:dialogId". Never read the database on the UI thread. */
    private static final HashMap<String, Integer> deletedCountCache = new HashMap<>();
    /** Accounts whose counts are already in the cache (a missing dialog then means zero). */
    private static final HashSet<Integer> deletedCountLoaded = new HashSet<>();
    private static final HashSet<Integer> deletedCountLoading = new HashSet<>();

    private static String countKey(int account, long dialogId) {
        return account + ":" + dialogId;
    }

    /**
     * Cached number of saved deleted messages in a dialog. Returns -1 while the counts are still being read,
     * so the caller can simply skip drawing. Cheap enough for onMeasure: no disk access, no runnable.
     */
    public static int getDeletedCount(int account, long dialogId) {
        final String key = countKey(account, dialogId);
        synchronized (deletedCountCache) {
            Integer cached = deletedCountCache.get(key);
            if (cached != null) {
                return cached;
            }
            if (deletedCountLoaded.contains(account)) {
                deletedCountCache.put(key, 0);
                return 0;
            }
            loadDeletedCounts(account);
            return -1;
        }
    }

    /** Reads the per-dialog counts in one pass on the global queue, then asks the chat list to repaint. */
    public static void loadDeletedCounts(final int account) {
        synchronized (deletedCountCache) {
            if (!deletedCountLoading.add(account)) {
                return;
            }
        }
        try {
            Utilities.globalQueue.postRunnable(() -> {
                HashMap<Long, Integer> counts = new HashMap<>();
                try {
                    counts = getInstance(account).readDeletedCounts();
                } catch (Throwable e) {
                    FileLog.e(e);
                }
                synchronized (deletedCountCache) {
                    for (HashMap.Entry<Long, Integer> e : counts.entrySet()) {
                        deletedCountCache.put(countKey(account, e.getKey()), e.getValue());
                    }
                    deletedCountLoaded.add(account);
                    deletedCountLoading.remove(account);
                }
                AndroidUtilities.runOnUIThread(() -> NotificationCenter.getInstance(account).postNotificationName(NotificationCenter.edgeDeletedCountsLoaded));
            });
        } catch (Throwable e) {
            FileLog.e(e);
            synchronized (deletedCountCache) {
                deletedCountLoading.remove(account);
            }
        }
    }

    /** Drops the cached counts of the account and reads them again. Called when newly deleted messages are stored. */
    public static void invalidateDeletedCounts(int account) {
        synchronized (deletedCountCache) {
            final String prefix = account + ":";
            java.util.Iterator<String> it = deletedCountCache.keySet().iterator();
            while (it.hasNext()) {
                if (it.next().startsWith(prefix)) {
                    it.remove();
                }
            }
            deletedCountLoaded.remove(account);
            deletedCountLoading.remove(account);
        }
        loadDeletedCounts(account);
    }

    /** Puts a known count straight into the chat list cache and asks the list to repaint. */
    public static void setCachedDeletedCount(final int account, final long dialogId, int count) {
        synchronized (deletedCountCache) {
            deletedCountCache.put(countKey(account, dialogId), count);
        }
        AndroidUtilities.runOnUIThread(() -> NotificationCenter.getInstance(account).postNotificationName(NotificationCenter.edgeDeletedCountsLoaded));
    }

    private final HashMap<Long, String> personTagsCache = new HashMap<>();

    /** Colored labels the user attached to a contact. Kept locally, never sent to the server. */
    public ArrayList<String> getPersonTags(long uid) {
        final ArrayList<String> result = new ArrayList<>();
        String joined;
        synchronized (personTagsCache) {
            joined = personTagsCache.get(uid);
            if (joined == null) {
                joined = "";
                try (Cursor c = db().query("person_notes", new String[]{"tags"}, "uid = ?", new String[]{String.valueOf(uid)}, null, null, null)) {
                    if (c.moveToFirst()) {
                        joined = c.getString(0);
                    }
                } catch (Throwable ignore) {
                }
                personTagsCache.put(uid, joined);
            }
        }
        if (joined != null && joined.length() > 0) {
            for (String tag : joined.split("\n")) {
                if (tag.trim().length() > 0) {
                    result.add(tag.trim());
                }
            }
        }
        return result;
    }

    public void setPersonTags(final long uid, final ArrayList<String> tags) {
        final StringBuilder sb = new StringBuilder();
        for (String tag : tags) {
            if (tag == null) {
                continue;
            }
            final String trimmed = tag.trim();
            if (trimmed.length() == 0) {
                continue;
            }
            if (sb.length() > 0) {
                sb.append('\n');
            }
            sb.append(trimmed);
        }
        final String joined = sb.toString();
        synchronized (personTagsCache) {
            personTagsCache.put(uid, joined);
        }
        Utilities.globalQueue.postRunnable(() -> {
            try {
                final ContentValues cv = new ContentValues();
                cv.put("uid", uid);
                cv.put("tags", joined);
                db().insertWithOnConflict("person_notes", null, cv, SQLiteDatabase.CONFLICT_REPLACE);
            } catch (Throwable ignore) {
            }
        });
    }

    public static EdgeStore getInstance(int account) {
        synchronized (instances) {
            if (instances[account] == null) {
                instances[account] = new EdgeStore(account);
            }
            return instances[account];
        }
    }

    private static class Helper extends SQLiteOpenHelper {
        Helper(Context context, int account) {
            super(context, "edgegram_" + account + ".db", null, 7);
        }

        @Override
        public void onCreate(SQLiteDatabase db) {
            db.execSQL("CREATE TABLE IF NOT EXISTS deleted(uid INTEGER, mid INTEGER, date INTEGER, text TEXT, read INTEGER DEFAULT 0, PRIMARY KEY(uid, mid))");
            db.execSQL("CREATE TABLE IF NOT EXISTS edits(uid INTEGER, mid INTEGER, date INTEGER, old_text TEXT, new_text TEXT)");
            db.execSQL("CREATE INDEX IF NOT EXISTS edits_idx ON edits(uid, mid)");
            db.execSQL("CREATE TABLE IF NOT EXISTS kept_dialogs(did INTEGER PRIMARY KEY, date INTEGER, name TEXT, archived INTEGER, folder INTEGER, readonly INTEGER, top INTEGER, channel INTEGER)");
            db.execSQL("CREATE TABLE IF NOT EXISTS person_notes(uid INTEGER PRIMARY KEY, tags TEXT)");
            db.execSQL("CREATE TABLE IF NOT EXISTS media(uid INTEGER, mid INTEGER, type INTEGER, path TEXT, size INTEGER, PRIMARY KEY(uid, mid))");
        }

        @Override
        public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
            if (oldVersion < 7) {
                try {
                    db.execSQL("CREATE TABLE IF NOT EXISTS media(uid INTEGER, mid INTEGER, type INTEGER, path TEXT, size INTEGER, PRIMARY KEY(uid, mid))");
                } catch (Throwable ignore) {
                }
            }
            if (oldVersion < 6) {
                try {
                    db.execSQL("CREATE TABLE IF NOT EXISTS person_notes(uid INTEGER PRIMARY KEY, tags TEXT)");
                } catch (Throwable ignore) {
                }
            }
            if (oldVersion < 5) {
                try {
                    // everything kept before this version counts as already seen, so the new counter starts empty
                    db.execSQL("ALTER TABLE deleted ADD COLUMN read INTEGER DEFAULT 1");
                } catch (Throwable ignore) {
                }
            }
            if (oldVersion < 4) {
                try {
                    db.execSQL("ALTER TABLE kept_dialogs ADD COLUMN channel INTEGER");
                } catch (Throwable ignore) {
                }
            }
            if (oldVersion < 3) {
                try {
                    db.execSQL("CREATE TABLE IF NOT EXISTS kept_dialogs(did INTEGER PRIMARY KEY, date INTEGER, name TEXT, archived INTEGER, folder INTEGER, readonly INTEGER, top INTEGER, channel INTEGER)");
                } catch (Throwable ignore) {
                }
            }
            if (oldVersion < 2) {
                try {
                    db.execSQL("ALTER TABLE deleted ADD COLUMN text TEXT");
                } catch (Throwable ignore) {
                }
            }
        }
    }

    /** A dialog kept after the server-side removal, so the cached history stays reachable. */
    public static class KeptDialog {
        public long did;
        public int date;
        public String name;
        public boolean archived;
        public int folder;
        public boolean readOnly;
        public int top;
        public boolean channel;
    }

    private final int account;
    private Helper helper;
    private boolean loaded;
    private final HashMap<Long, HashSet<Integer>> deleted = new HashMap<>();
    /** Subset of {@link #deleted} that the user has not seen yet: this is what the chat list counter shows. */
    private final HashMap<Long, HashSet<Integer>> deletedUnread = new HashMap<>();
    private final HashSet<String> edited = new HashSet<>();

    private EdgeStore(int account) {
        this.account = account;
    }

    private synchronized SQLiteDatabase db() {
        if (helper == null) {
            helper = new Helper(ApplicationLoader.applicationContext, account);
        }
        return helper.getWritableDatabase();
    }

    private synchronized void ensureLoaded() {
        if (loaded) {
            return;
        }
        loaded = true;
        try {
            SQLiteDatabase d = db();
            Cursor c = d.rawQuery("SELECT uid, mid, read FROM deleted", null);
            while (c.moveToNext()) {
                addDeletedToCache(c.getLong(0), c.getInt(1), c.isNull(2) || c.getInt(2) == 0);
            }
            c.close();
            c = d.rawQuery("SELECT DISTINCT uid, mid FROM edits", null);
            while (c.moveToNext()) {
                edited.add(c.getLong(0) + ":" + c.getInt(1));
            }
            c.close();
        } catch (Throwable e) {
            FileLog.e(e);
        }
    }

    private void addDeletedToCache(long uid, int mid, boolean unread) {
        HashSet<Integer> set = deleted.get(uid);
        if (set == null) {
            set = new HashSet<>();
            deleted.put(uid, set);
        }
        set.add(mid);
        if (unread) {
            HashSet<Integer> pending = deletedUnread.get(uid);
            if (pending == null) {
                pending = new HashSet<>();
                deletedUnread.put(uid, pending);
            }
            pending.add(mid);
        }
    }

    public synchronized boolean isDeleted(long dialogId, int mid) {
        ensureLoaded();
        HashSet<Integer> set = deleted.get(dialogId);
        return set != null && set.contains(mid);
    }

    public synchronized boolean hasEdits(long dialogId, int mid) {
        ensureLoaded();
        return edited.contains(dialogId + ":" + mid);
    }

    /** Saved deleted messages of one dialog that the user has not seen yet. O(1), straight from the cache. */
    public synchronized int countDeleted(long dialogId) {
        ensureLoaded();
        HashSet<Integer> set = deletedUnread.get(dialogId);
        return set == null ? 0 : set.size();
    }

    /** Number of unseen saved deleted messages per dialog. Reads the database, so it must run off the UI thread. */
    public synchronized HashMap<Long, Integer> readDeletedCounts() {
        ensureLoaded();
        HashMap<Long, Integer> counts = new HashMap<>();
        for (HashMap.Entry<Long, HashSet<Integer>> e : deletedUnread.entrySet()) {
            if (e.getValue() != null && !e.getValue().isEmpty()) {
                counts.put(e.getKey(), e.getValue().size());
            }
        }
        return counts;
    }

    /**
     * Marks everything kept from this dialog as seen: the chat list counter for it goes to zero.
     * Cheap and idempotent, so it can be called every time the chat is opened. Does the disk work off the UI thread.
     */
    public void markDeletedRead(final long dialogId) {
        if (dialogId == 0) {
            return;
        }
        Utilities.globalQueue.postRunnable(() -> {
            boolean hadUnread = false;
            synchronized (this) {
                try {
                    ensureLoaded();
                    final HashSet<Integer> pending = deletedUnread.remove(dialogId);
                    hadUnread = pending != null && !pending.isEmpty();
                    if (hadUnread) {
                        db().execSQL("UPDATE deleted SET read = 1 WHERE uid = " + dialogId);
                    }
                } catch (Throwable e) {
                    FileLog.e(e);
                }
            }
            if (hadUnread) {
                setCachedDeletedCount(account, dialogId, 0);
            }
        });
    }

    /** Must be called on the messages storage queue. key = dialog id, or 0 when the dialog is not known. */
    public void onServerDeleted(long key, ArrayList<Integer> mids) {
        try {
            ArrayList<long[]> pairs;
            if (key != 0) {
                pairs = new ArrayList<>();
                for (int i = 0; i < mids.size(); i++) {
                    pairs.add(new long[]{key, mids.get(i)});
                }
            } else {
                pairs = MessagesStorage.getInstance(account).edgeResolveDialogs(mids);
            }
            if (pairs.isEmpty()) {
                return;
            }
            EdgeLog.info("STORE", "deleted events=" + pairs.size());
            ensureLoaded();
            pruneIfNeeded();
            final int now = (int) (System.currentTimeMillis() / 1000);
            final HashMap<Long, ArrayList<Integer>> byDialog = new HashMap<>();
            final ArrayList<Object[]> pendingMedia = new ArrayList<>();
            synchronized (this) {
                SQLiteDatabase d = db();
                d.beginTransaction();
                try {
                    for (long[] pair : pairs) {
                        if (EdgeConfig.isNoSaveDialog(account, pair[0])) {
                            continue;
                        }
                        ContentValues cv = new ContentValues();
                        cv.put("uid", pair[0]);
                        cv.put("mid", pair[1]);
                        cv.put("date", now);
                        String text = null;
                        TLRPC.Message message = null;
                        try {
                            final TLRPC.Message m = MessagesStorage.getInstance(account).edgeGetMessage(pair[0], (int) pair[1]);
                            if (m != null) {
                                message = m;
                                if (m.message != null) {
                                    text = m.message.length() > 500 ? m.message.substring(0, 500) : m.message;
                                }
                            }
                        } catch (Throwable ignore) {
                        }
                        if (text != null) {
                            cv.put("text", text);
                        }
                        cv.put("read", 0);
                        d.insertWithOnConflict("deleted", null, cv, SQLiteDatabase.CONFLICT_REPLACE);
                        addDeletedToCache(pair[0], (int) pair[1], true);
                        if (message != null && message.media != null) {
                            pendingMedia.add(new Object[]{pair[0], (int) pair[1], message});
                        }
                        ArrayList<Integer> list = byDialog.get(pair[0]);
                        if (list == null) {
                            list = new ArrayList<>();
                            byDialog.put(pair[0], list);
                        }
                        list.add((int) pair[1]);
                    }
                    d.setTransactionSuccessful();
                } finally {
                    d.endTransaction();
                }
            }
            invalidateDeletedCounts(account);
            // Tell the UI about the deletion before copying media: copying a file must not delay the mark.
            AndroidUtilities.runOnUIThread(() -> postDeletedToUi(byDialog));
            for (int i = 0; i < pendingMedia.size(); i++) {
                final Object[] item = pendingMedia.get(i);
                try {
                    if (!copyMediaFile((Long) item[0], (Integer) item[1], (TLRPC.Message) item[2])) {
                        EdgeDeletedMedia.onDeleted(account, (Long) item[0], (Integer) item[1], (TLRPC.Message) item[2]);
                    }
                } catch (Throwable e) {
                    FileLog.e(e);
                }
            }
            if (!pendingMedia.isEmpty()) {
                // A copied file lives in our own folder now; let the open chat pick the new path.
                AndroidUtilities.runOnUIThread(() -> postDeletedToUi(byDialog));
            }
        } catch (Throwable e) {
            FileLog.e(e);
            EdgeLog.error("STORE", "onServerDeleted failed: " + e.getClass().getSimpleName());
        }
    }

    private void postDeletedToUi(HashMap<Long, ArrayList<Integer>> byDialog) {
        for (HashMap.Entry<Long, ArrayList<Integer>> e : byDialog.entrySet()) {
            NotificationCenter.getInstance(account).postNotificationName(NotificationCenter.edgeMessagesDeleted, e.getKey(), e.getValue());
        }
    }

    private File mediaDir() {
        File dir = new File(ApplicationLoader.getFilesDirFixed(), "edgegram_media");
        if (account != 0) {
            dir = new File(dir, "acc" + account);
        }
        if (!dir.exists()) {
            dir.mkdirs();
        }
        return dir;
    }

    /** Absolute path of a kept media file, or null when it is gone. */
    public File mediaFile(String relativePath) {
        if (relativePath == null || relativePath.length() == 0) {
            return null;
        }
        final File file = new File(mediaDir(), relativePath);
        return file.exists() ? file : null;
    }

    /** Saved media of a deleted message, or null when it was not kept. */
    public synchronized File mediaFileForMessage(long dialogId, int mid) {
        ensureLoaded();
        Cursor c = null;
        try {
            c = db().rawQuery("SELECT path FROM media WHERE uid = ? AND mid = ? LIMIT 1",
                    new String[]{String.valueOf(dialogId), String.valueOf(mid)});
            if (c.moveToFirst()) {
                return mediaFile(c.getString(0));
            }
        } catch (Throwable e) {
            FileLog.e(e);
        } finally {
            if (c != null) {
                c.close();
            }
        }
        return null;
    }

    /** Copies the file of a deleted message into our own storage before Telegram drops it from the cache. */
    private boolean copyMediaFile(long uid, int mid, TLRPC.Message message) {
        final int type;
        final org.telegram.tgnet.TLObject object;
        if (message.media instanceof TLRPC.TL_messageMediaPhoto && message.media.photo != null) {
            type = 1;
            object = message.media.photo;
        } else if (message.media instanceof TLRPC.TL_messageMediaDocument && message.media.document != null) {
            object = message.media.document;
            type = MessageObject.isVideoDocument(message.media.document) ? 2 : 3;
        } else {
            return false;
        }
        final File source;
        try {
            source = FileLoader.getInstance(account).getPathToMessage(message);
        } catch (Throwable e) {
            return false;
        }
        if (source == null || !source.isFile()) {
            return false;
        }
        try {
            if (source.getCanonicalPath().startsWith(mediaDir().getCanonicalPath())) {
                return true;
            }
        } catch (Throwable ignore) {
        }
        final long size = source.length();
        if (size <= 0 || size > EdgeConfig.deletedMediaLimitBytes()) {
            return false;
        }
        String ext = "";
        final String name = source.getName();
        final int dot = name.lastIndexOf('.');
        if (dot > 0) {
            ext = name.substring(dot);
        }
        final File target = new File(mediaDir(), uid + "_" + mid + ext);
        try (java.io.InputStream in = new java.io.FileInputStream(source);
             java.io.OutputStream out = new java.io.FileOutputStream(target)) {
            final byte[] buffer = new byte[64 * 1024];
            int read;
            while ((read = in.read(buffer)) > 0) {
                out.write(buffer, 0, read);
            }
        } catch (Throwable e) {
            FileLog.e(e);
            return false;
        }
        final ContentValues cv = new ContentValues();
        cv.put("uid", uid);
        cv.put("mid", mid);
        cv.put("type", type);
        cv.put("path", target.getName());
        cv.put("size", target.length());
        try {
            db().insertWithOnConflict("media", null, cv, SQLiteDatabase.CONFLICT_REPLACE);
        } catch (Throwable e) {
            FileLog.e(e);
            return false;
        }
        return true;
    }

    /** Copies the cached media of a message that was already deleted (called after a late download). */
    public void saveDeletedMedia(long uid, int mid, TLRPC.Message message) {
        try {
            copyMediaFile(uid, mid, message);
        } catch (Throwable e) {
            FileLog.e(e);
        }
    }

    /** {photos, videos, files} bytes. */
    public synchronized long[] mediaBytes() {
        final long[] result = new long[3];
        try {
            Cursor c = db().rawQuery("SELECT type, IFNULL(SUM(size), 0) FROM media GROUP BY type", null);
            while (c.moveToNext()) {
                final int type = c.getInt(0);
                if (type >= 1 && type <= 3) {
                    result[type - 1] += c.getLong(1);
                }
            }
            c.close();
        } catch (Throwable e) {
            FileLog.e(e);
        }
        return result;
    }

    /** Removes media rows and files that no longer belong to a kept deleted message. */
    private void cleanupOrphanMedia() {
        try {
            final ArrayList<String> paths = new ArrayList<>();
            Cursor c = db().rawQuery("SELECT m.path FROM media m LEFT JOIN deleted d ON d.uid = m.uid AND d.mid = m.mid WHERE d.uid IS NULL", null);
            while (c.moveToNext()) {
                paths.add(c.getString(0));
            }
            c.close();
            db().execSQL("DELETE FROM media WHERE NOT EXISTS (SELECT 1 FROM deleted d WHERE d.uid = media.uid AND d.mid = media.mid)");
            if (!paths.isEmpty()) {
                final File dir = mediaDir();
                for (int i = 0; i < paths.size(); i++) {
                    final String path = paths.get(i);
                    if (path != null) {
                        new File(dir, path).delete();
                    }
                }
            }
        } catch (Throwable e) {
            FileLog.e(e);
        }
    }

    /** Debug helper: rows in the media table and files present on disk. */
    public synchronized String mediaDebug() {
        int rows = 0;
        try {
            Cursor c = db().rawQuery("SELECT COUNT(*) FROM media", null);
            if (c.moveToFirst()) {
                rows = c.getInt(0);
            }
            c.close();
        } catch (Throwable e) {
            FileLog.e(e);
        }
        String[] files = mediaDir().list();
        int count = files == null ? 0 : files.length;
        return rows + " rows / " + count + " files";
    }
    /** Remembers the previous text of an edited message. Safe to call from any thread, before the new version is stored. */
    public void recordEdit(TLRPC.Message message) {
        if (message == null || message.message == null) {
            return;
        }
        final long dialogId = MessageObject.getDialogId(message);
        final int mid = message.id;
        final String newText = message.message;
        final int editDate = message.edit_date != 0 ? message.edit_date : (int) (System.currentTimeMillis() / 1000);
        MessagesStorage.getInstance(account).getStorageQueue().postRunnable(() -> {
            try {
                TLRPC.Message old = MessagesStorage.getInstance(account).edgeGetMessage(dialogId, mid);
                if (old == null || old.message == null || old.message.equals(newText)) {
                    return;
                }
                ensureLoaded();
                synchronized (this) {
                    ContentValues cv = new ContentValues();
                    cv.put("uid", dialogId);
                    cv.put("mid", mid);
                    cv.put("date", editDate);
                    cv.put("old_text", old.message);
                    cv.put("new_text", newText);
                    db().insert("edits", null, cv);
                    edited.add(dialogId + ":" + mid);
                }
            } catch (Throwable e) {
                FileLog.e(e);
            }
        });
    }

    public static class Hit {
        public int kind; // 0 - deleted, 1 - edit
        public long uid;
        public int mid;
        public int date;
        public String text;
        public String oldText;
        /** 1 photo, 2 video, 3 file, 0 no media. */
        public int mediaType;
        public String mediaPath;
        public long mediaSize;
    }

    private static String mediaLabel(TLRPC.Message m) {
        try {
            if (m.media instanceof TLRPC.TL_messageMediaPhoto) {
                return EdgeConfig.tr("photo", "фото");
            }
            if (m.media instanceof TLRPC.TL_messageMediaDocument) {
                return EdgeConfig.tr("file", "файл");
            }
            if (m.media instanceof TLRPC.TL_messageMediaGeo || m.media instanceof TLRPC.TL_messageMediaVenue) {
                return EdgeConfig.tr("location", "геометка");
            }
            if (m.media instanceof TLRPC.TL_messageMediaContact) {
                return EdgeConfig.tr("contact", "контакт");
            }
            if (m.media instanceof TLRPC.TL_messageMediaPoll) {
                return EdgeConfig.tr("poll", "опрос");
            }
            if (m.action != null) {
                return EdgeConfig.tr("service message", "служебное");
            }
        } catch (Throwable ignore) {
        }
        return EdgeConfig.tr("no text", "без текста");
    }

    /** Every saved version of one message, oldest first. */
    public ArrayList<Hit> editsFor(long uid, int mid) {
        final ArrayList<Hit> list = new ArrayList<>();
        Cursor c = null;
        try {
            c = db().rawQuery("SELECT date, old_text, new_text FROM edits WHERE uid = " + uid + " AND mid = " + mid + " ORDER BY date ASC", null);
            while (c.moveToNext()) {
                final Hit h = new Hit();
                h.kind = 1;
                h.uid = uid;
                h.mid = mid;
                h.date = c.getInt(0);
                h.oldText = c.getString(1);
                h.text = c.getString(2);
                list.add(h);
            }
        } catch (Throwable e) {
            FileLog.e(e);
        } finally {
            if (c != null) {
                c.close();
            }
        }
        return list;
    }

    /** mode: 0 both, 1 deleted only, 2 edits only. Runs off the UI thread; may read the message database. */
    public ArrayList<Hit> search(String query, int mode, int limit) {
        final String q = query == null ? "" : query.trim();
        final String like = "%" + q.replace("'", "''") + "%";
        final ArrayList<Hit> out = new ArrayList<>();
        ensureLoaded();
        try {
            if (mode != 2) {
                Cursor c;
                if (q.isEmpty()) {
                    c = db().rawQuery("SELECT d.uid, d.mid, d.date, d.text, m.type, m.path, m.size FROM deleted d LEFT JOIN media m ON d.uid = m.uid AND d.mid = m.mid ORDER BY d.date DESC LIMIT " + limit, null);
                } else {
                    c = db().rawQuery("SELECT d.uid, d.mid, d.date, d.text, m.type, m.path, m.size FROM deleted d LEFT JOIN media m ON d.uid = m.uid AND d.mid = m.mid WHERE d.text LIKE ? ORDER BY d.date DESC LIMIT " + limit, new String[]{like});
                }
                while (c.moveToNext()) {
                    Hit h = new Hit();
                    h.kind = 0;
                    h.uid = c.getLong(0);
                    h.mid = c.getInt(1);
                    h.date = c.getInt(2);
                    h.text = c.isNull(3) ? null : c.getString(3);
                    h.mediaType = c.isNull(4) ? 0 : c.getInt(4);
                    h.mediaPath = c.isNull(5) ? null : c.getString(5);
                    h.mediaSize = c.isNull(6) ? 0 : c.getLong(6);
                    out.add(h);
                }
                c.close();
            }
            if (mode != 1) {
                Cursor c;
                if (q.isEmpty()) {
                    c = db().rawQuery("SELECT uid, mid, date, old_text, new_text FROM edits ORDER BY date DESC LIMIT " + limit, null);
                } else {
                    c = db().rawQuery("SELECT uid, mid, date, old_text, new_text FROM edits WHERE new_text LIKE ? OR old_text LIKE ? ORDER BY date DESC LIMIT " + limit, new String[]{like, like});
                }
                while (c.moveToNext()) {
                    Hit h = new Hit();
                    h.kind = 1;
                    h.uid = c.getLong(0);
                    h.mid = c.getInt(1);
                    h.date = c.getInt(2);
                    h.oldText = c.isNull(3) ? null : c.getString(3);
                    h.text = c.isNull(4) ? null : c.getString(4);
                    out.add(h);
                }
                c.close();
            }
        } catch (Throwable e) {
            FileLog.e(e);
        }
        // fill missing texts of older rows from the message database, then sort newest first
        for (Hit h : out) {
            if (h.text != null && !h.text.isEmpty()) {
                continue;
            }
            try {
                TLRPC.Message m = MessagesStorage.getInstance(account).edgeGetMessage(h.uid, h.mid);
                if (m == null) {
                    continue;
                }
                if (m.date != 0) {
                    h.date = m.date;
                }
                if (m.message != null && !m.message.isEmpty()) {
                    h.text = m.message;
                    if (h.kind == 0) {
                        ContentValues cv = new ContentValues();
                        cv.put("text", h.text.length() > 500 ? h.text.substring(0, 500) : h.text);
                        db().update("deleted", cv, "uid = ? AND mid = ?", new String[]{String.valueOf(h.uid), String.valueOf(h.mid)});
                    }
                } else {
                    h.text = mediaLabel(m);
                }
            } catch (Throwable ignore) {
            }
        }
        java.util.Collections.sort(out, (a, b) -> Integer.compare(b.date, a.date));
        if (out.size() > limit) {
            return new ArrayList<>(out.subList(0, limit));
        }
        return out;
    }

    /** {deleted count, edits count} */
    public synchronized int[] counts() {
        int[] r = new int[2];
        try {
            Cursor c = db().rawQuery("SELECT COUNT(*) FROM deleted", null);
            if (c.moveToFirst()) {
                r[0] = c.getInt(0);
            }
            c.close();
            c = db().rawQuery("SELECT COUNT(*) FROM edits", null);
            if (c.moveToFirst()) {
                r[1] = c.getInt(0);
            }
            c.close();
        } catch (Throwable e) {
            FileLog.e(e);
        }
        return r;
    }

    /** Runs the age-based cleanup at most once a day, on the background queue. */
    public void pruneIfNeeded() {
        final int days = EdgeConfig.retentionDays();
        final int limitMb = EdgeConfig.storageLimitMb();
        if (days <= 0 && limitMb <= 0) {
            return;
        }
        Utilities.globalQueue.postRunnable(() -> {
            if (days > 0 && EdgeConfig.shouldPruneToday()) {
                pruneOlderThan(days);
            }
            if (limitMb > 0) {
                pruneToBytes(limitMb * 1024L * 1024L);
            }
        });
    }

    /** Space taken by the kept deleted messages text. */
    public synchronized long deletedBytes() {
        try {
            Cursor c = db().rawQuery("SELECT IFNULL(SUM(LENGTH(CAST(text AS BLOB))), 0) FROM deleted", null);
            final long value = c.moveToFirst() ? c.getLong(0) : 0;
            c.close();
            return value;
        } catch (Throwable e) {
            FileLog.e(e);
            return 0;
        }
    }

    /** Space taken by the saved edit history. */
    public synchronized long editsBytes() {
        try {
            Cursor c = db().rawQuery("SELECT IFNULL(SUM(LENGTH(CAST(old_text AS BLOB))) + SUM(LENGTH(CAST(new_text AS BLOB))), 0) FROM edits", null);
            final long value = c.moveToFirst() ? c.getLong(0) : 0;
            c.close();
            return value;
        } catch (Throwable e) {
            FileLog.e(e);
            return 0;
        }
    }

    /** Space per chat: {dialogId, bytes}, biggest first. */
    public synchronized ArrayList<long[]> dialogBytes(int limit) {
        final ArrayList<long[]> result = new ArrayList<>();
        try {
            Cursor c = db().rawQuery("SELECT uid, IFNULL(SUM(LENGTH(CAST(text AS BLOB))), 0) AS b FROM deleted GROUP BY uid ORDER BY b DESC LIMIT " + Math.max(1, limit), null);
            while (c.moveToNext()) {
                result.add(new long[]{c.getLong(0), c.getLong(1)});
            }
            c.close();
        } catch (Throwable e) {
            FileLog.e(e);
        }
        return result;
    }

    /** Drops the oldest records until the kept data fits into the given number of bytes. */
    public synchronized int pruneToBytes(long maxBytes) {
        if (maxBytes <= 0) {
            return 0;
        }
        long total = deletedBytes() + editsBytes();
        if (total <= maxBytes) {
            return 0;
        }
        int removed = 0;
        try {
            ensureLoaded();
            Cursor c = db().rawQuery("SELECT uid, mid, date, IFNULL(LENGTH(CAST(text AS BLOB)), 0) AS b FROM deleted ORDER BY date ASC", null);
            while (c.moveToNext() && total > maxBytes) {
                final long uid = c.getLong(0);
                final long mid = c.getLong(1);
                final long bytes = c.getLong(3);
                db().delete("deleted", "uid = ? AND mid = ?", new String[]{String.valueOf(uid), String.valueOf(mid)});
                total -= bytes;
                removed++;
            }
            c.close();
            if (total > maxBytes) {
                c = db().rawQuery("SELECT rowid, date, IFNULL(LENGTH(CAST(old_text AS BLOB)) + LENGTH(CAST(new_text AS BLOB)), 0) AS b FROM edits ORDER BY date ASC", null);
                while (c.moveToNext() && total > maxBytes) {
                    final long rowid = c.getLong(0);
                    final long bytes = c.getLong(2);
                    db().delete("edits", "rowid = ?", new String[]{String.valueOf(rowid)});
                    total -= bytes;
                    removed++;
                }
                c.close();
            }
            if (removed > 0) {
                deleted.clear();
                deletedUnread.clear();
                edited.clear();
                loaded = false;
            }
        } catch (Throwable e) {
            FileLog.e(e);
        }
        if (removed > 0) {
            invalidateDeletedCounts(account);
        }
        return removed;
    }

    /** Removes saved deleted messages and edits older than the given number of days. Runs off the UI thread. */
    public synchronized int pruneOlderThan(int days) {
        if (days <= 0) {
            return 0;
        }
        int removed = 0;
        try {
            ensureLoaded();
            final int cutoff = (int) (System.currentTimeMillis() / 1000) - days * 86400;
            Cursor c = db().rawQuery("SELECT COUNT(*) FROM deleted WHERE date < " + cutoff, null);
            if (c.moveToFirst()) {
                removed += c.getInt(0);
            }
            c.close();
            c = db().rawQuery("SELECT COUNT(*) FROM edits WHERE date < " + cutoff, null);
            if (c.moveToFirst()) {
                removed += c.getInt(0);
            }
            c.close();
            if (removed > 0) {
                db().execSQL("DELETE FROM deleted WHERE date < " + cutoff);
                db().execSQL("DELETE FROM edits WHERE date < " + cutoff);
                deleted.clear();
                deletedUnread.clear();
                edited.clear();
                loaded = false;
            }
        } catch (Throwable e) {
            FileLog.e(e);
        }
        if (removed > 0) {
            invalidateDeletedCounts(account);
        }
        return removed;
    }

    public synchronized void clearAll() {
        try {
            db().execSQL("DELETE FROM deleted");
            db().execSQL("DELETE FROM edits");
            deleted.clear();
            deletedUnread.clear();
            edited.clear();
        } catch (Throwable e) {
            FileLog.e(e);
        }
        invalidateDeletedCounts(account);
    }

    public synchronized ArrayList<Edit> getEdits(long dialogId, int mid) {
        ArrayList<Edit> result = new ArrayList<>();
        try {
            Cursor c = db().rawQuery("SELECT date, old_text, new_text FROM edits WHERE uid = ? AND mid = ? ORDER BY date ASC, rowid ASC", new String[]{String.valueOf(dialogId), String.valueOf(mid)});
            while (c.moveToNext()) {
                Edit e = new Edit();
                e.date = c.getInt(0);
                e.oldText = c.getString(1);
                e.newText = c.getString(2);
                result.add(e);
            }
            c.close();
        } catch (Throwable e) {
            FileLog.e(e);
        }
        return result;
    }

    public synchronized void keepDialog(KeptDialog kept) {
        if (kept == null || kept.did == 0) {
            return;
        }
        try {
            db().execSQL("INSERT OR REPLACE INTO kept_dialogs(did, date, name, archived, folder, readonly, top, channel) VALUES(?,?,?,?,?,?,?,?)",
                    new Object[]{kept.did, kept.date, kept.name, kept.archived ? 1 : 0, kept.folder, kept.readOnly ? 1 : 0, kept.top, kept.channel ? 1 : 0});
        } catch (Throwable e) {
            FileLog.e(e);
        }
    }

    public synchronized boolean isKeptDialog(long did) {
        try {
            SQLiteDatabase d = db();
            Cursor c = d.rawQuery("SELECT 1 FROM kept_dialogs WHERE did = " + did, null);
            boolean found = c.moveToNext();
            c.close();
            return found;
        } catch (Throwable e) {
            FileLog.e(e);
            return false;
        }
    }

    public synchronized void unkeepDialog(long did) {
        try {
            db().execSQL("DELETE FROM kept_dialogs WHERE did = " + did);
        } catch (Throwable e) {
            FileLog.e(e);
        }
    }

    public synchronized int getKeptDialogsCount() {
        try {
            SQLiteDatabase d = db();
            Cursor c = d.rawQuery("SELECT COUNT(*) FROM kept_dialogs", null);
            int count = c.moveToNext() ? c.getInt(0) : 0;
            c.close();
            return count;
        } catch (Throwable e) {
            FileLog.e(e);
            return 0;
        }
    }

    public synchronized ArrayList<KeptDialog> getKeptDialogs() {
        ArrayList<KeptDialog> result = new ArrayList<>();
        try {
            SQLiteDatabase d = db();
            Cursor c = d.rawQuery("SELECT did, date, name, archived, folder, readonly, top, channel FROM kept_dialogs ORDER BY date DESC", null);
            while (c.moveToNext()) {
                KeptDialog kept = new KeptDialog();
                kept.did = c.getLong(0);
                kept.date = c.getInt(1);
                kept.name = c.getString(2);
                kept.archived = c.getInt(3) != 0;
                kept.folder = c.getInt(4);
                kept.readOnly = c.getInt(5) != 0;
                kept.top = c.getInt(6);
                kept.channel = c.getInt(7) != 0;
                result.add(kept);
            }
            c.close();
        } catch (Throwable e) {
            FileLog.e(e);
        }
        return result;
    }

    public synchronized long getKeptDialogsBytes() {
        try {
            SQLiteDatabase d = db();
            Cursor c = d.rawQuery("SELECT COALESCE(SUM(LENGTH(IFNULL(name,''))),0) FROM kept_dialogs", null);
            long bytes = c.moveToNext() ? c.getLong(0) : 0;
            c.close();
            return bytes;
        } catch (Throwable e) {
            FileLog.e(e);
            return 0;
        }
    }

}
