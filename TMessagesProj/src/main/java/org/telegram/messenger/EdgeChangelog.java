package org.telegram.messenger;

import android.content.Context;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;

/** Human-readable changelog bundled with the app. Loaded from assets/edge_changelog.json. */
public class EdgeChangelog {

    public static class Entry {
        public final int versionCode;
        public final String version;
        public final String[] en;
        public final String[] ru;

        Entry(int versionCode, String version, String[] en, String[] ru) {
            this.versionCode = versionCode;
            this.version = version;
            this.en = en;
            this.ru = ru;
        }

        public String[] bullets() {
            return EdgeConfig.tr("en", "ru").equals("ru") ? ru : en;
        }
    }

    public static final Entry[] ENTRIES = load();

    private static Entry[] load() {
        try {
            final Context context = ApplicationLoader.applicationContext;
            if (context == null) {
                return new Entry[0];
            }
            final String json;
            try (InputStream is = context.getAssets().open("edge_changelog.json")) {
                final ByteArrayOutputStream out = new ByteArrayOutputStream();
                final byte[] buffer = new byte[8192];
                int read;
                while ((read = is.read(buffer)) > 0) {
                    out.write(buffer, 0, read);
                }
                json = new String(out.toByteArray(), StandardCharsets.UTF_8);
            }
            final JSONArray releases = new JSONObject(json).optJSONArray("releases");
            if (releases == null) {
                return new Entry[0];
            }
            final Entry[] entries = new Entry[releases.length()];
            for (int i = 0; i < entries.length; i++) {
                final JSONObject item = releases.getJSONObject(i);
                final JSONArray en = item.optJSONArray("en");
                final JSONArray ru = item.optJSONArray("ru");
                entries[i] = new Entry(
                        item.optInt("versionCode"),
                        item.optString("version"),
                        toStringArray(en),
                        toStringArray(ru));
            }
            return entries;
        } catch (Throwable e) {
            FileLog.e(e);
            return new Entry[0];
        }
    }

    private static String[] toStringArray(JSONArray array) {
        if (array == null) {
            return new String[0];
        }
        final String[] result = new String[array.length()];
        for (int i = 0; i < result.length; i++) {
            result[i] = array.optString(i, "");
        }
        return result;
    }

    public static Entry latest() {
        return ENTRIES.length == 0 ? null : ENTRIES[0];
    }
}
