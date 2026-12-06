package org.telegram.ui;

import org.telegram.messenger.EdgeConfig;
import org.telegram.messenger.EdgeStore;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Locale;

/** Builds a readable HTML "chat diary" out of the saved deleted messages and edits. */
public class EdgeDiary {

    private static String esc(String s) {
        if (s == null) {
            return "";
        }
        StringBuilder sb = new StringBuilder(s.length() + 16);
        for (int i = 0; i < s.length(); i++) {
            final char c = s.charAt(i);
            switch (c) {
                case '<':
                    sb.append("&lt;");
                    break;
                case '>':
                    sb.append("&gt;");
                    break;
                case '&':
                    sb.append("&amp;");
                    break;
                case '"':
                    sb.append("&quot;");
                    break;
                default:
                    sb.append(c);
            }
        }
        return sb.toString();
    }

    private static String date(int unix) {
        try {
            return new SimpleDateFormat("dd.MM.yyyy · HH:mm", Locale.getDefault()).format(new Date(unix * 1000L));
        } catch (Throwable e) {
            return "";
        }
    }

    /**
     * @param hits  every saved row, newest first (kind 0 = deleted, 1 = edit)
     * @param names dialog id to a human readable name
     */
    public static String buildHtml(ArrayList<EdgeStore.Hit> hits, HashMap<Long, String> names, int account) {
        final String deletedLabel = EdgeConfig.tr("deleted", "удалено");
        final String editLabel = EdgeConfig.tr("edited", "правка");
        final String wasLabel = EdgeConfig.tr("was", "было");
        final String becameLabel = EdgeConfig.tr("became", "стало");

        int deletedCount = 0;
        int editCount = 0;
        // group by dialog, keeping the order of the (newest first) input
        final LinkedHashMap<Long, ArrayList<EdgeStore.Hit>> byDialog = new LinkedHashMap<>();
        for (int i = 0, n = hits.size(); i < n; i++) {
            final EdgeStore.Hit h = hits.get(i);
            if (h.kind == 0) {
                deletedCount++;
            } else {
                editCount++;
            }
            ArrayList<EdgeStore.Hit> list = byDialog.get(h.uid);
            if (list == null) {
                list = new ArrayList<>();
                byDialog.put(h.uid, list);
            }
            list.add(h);
        }

        final StringBuilder b = new StringBuilder(8192);
        b.append("<!doctype html><html lang=\"").append(EdgeConfig.tr("en", "ru")).append("\"><head><meta charset=\"utf-8\">");
        b.append("<meta name=\"viewport\" content=\"width=device-width, initial-scale=1\">");
        b.append("<title>EdgeGram · ").append(EdgeConfig.tr("chat diary", "дневник чатов")).append("</title><style>");
        b.append("body{font-family:-apple-system,'Segoe UI',Roboto,Helvetica,Arial,sans-serif;background:#f5f6f8;color:#1c1c1e;margin:0;padding:26px 18px 40px}");
        b.append("h1{font-size:22px;margin:0 0 6px}.sub{color:#6b7280;font-size:13px;margin-bottom:22px}");
        b.append(".chat{background:#fff;border-radius:14px;padding:16px 18px;margin:0 0 14px;box-shadow:0 1px 3px rgba(0,0,0,.07)}");
        b.append(".chat h2{font-size:17px;margin:0 0 2px}.count{color:#6b7280;font-size:12px;margin-bottom:10px}");
        b.append(".msg{padding:10px 0;border-top:1px solid #eef0f3}.msg:first-of-type{border-top:none}");
        b.append(".date{color:#9aa3ad;font-size:12px;margin-bottom:5px}");
        b.append(".text{white-space:pre-wrap;font-size:14px;line-height:1.45}");
        b.append(".media img{display:block;max-width:100%;max-height:420px;width:auto;border-radius:12px;margin:8px 0 4px}");
        b.append(".badge{display:inline-block;font-size:11px;font-weight:600;padding:2px 8px;border-radius:999px;margin-right:7px;vertical-align:1px}");
        b.append(".del{background:#fdecec;color:#c0392b}.edit{background:#eef4ff;color:#2563eb}");
        b.append(".old{color:#c0392b;text-decoration:line-through}.new{color:#1d9d54}");
        b.append(".empty{color:#6b7280;font-size:14px;background:#fff;border-radius:14px;padding:22px;text-align:center}");
        b.append(".foot{color:#9aa3ad;font-size:12px;margin-top:22px;text-align:center}");
        b.append("</style></head><body>");
        b.append("<h1>EdgeGram · ").append(EdgeConfig.tr("chat diary", "дневник чатов")).append("</h1>");
        b.append("<div class=\"sub\">");
        if (deletedCount > 0) {
            b.append(deletedCount).append(' ').append(EdgeConfig.tr(deletedCount == 1 ? "deleted message" : "deleted messages",
                    deletedCount == 1 ? "удалённое сообщение" : "удалённых сообщений"));
        }
        if (deletedCount > 0 && editCount > 0) {
            b.append(" · ");
        }
        if (editCount > 0) {
            b.append(editCount).append(' ').append(EdgeConfig.tr(editCount == 1 ? "edit" : "edits",
                    editCount == 1 ? "правка" : "правок"));
        }
        if (deletedCount == 0 && editCount == 0) {
            b.append(EdgeConfig.tr("nothing saved yet", "пока ничего не сохранено"));
        }
        b.append(" · ").append(date((int) (System.currentTimeMillis() / 1000)));
        b.append("</div>");

        if (byDialog.isEmpty()) {
            b.append("<div class=\"empty\">").append(EdgeConfig.tr(
                    "Nothing here yet. Saved deleted messages and edits will appear in this file.",
                    "Здесь пока пусто. Сохранённые удалённые сообщения и правки появятся в этом файле.")).append("</div>");
        }

        for (HashMap.Entry<Long, ArrayList<EdgeStore.Hit>> entry : byDialog.entrySet()) {
            final long did = entry.getKey();
            final ArrayList<EdgeStore.Hit> list = entry.getValue();
            String name = names != null ? names.get(did) : null;
            if (name == null || name.isEmpty()) {
                name = EdgeConfig.tr("chat", "чат") + " " + did;
            }
            int d = 0;
            int e = 0;
            for (int i = 0; i < list.size(); i++) {
                if (list.get(i).kind == 0) {
                    d++;
                } else {
                    e++;
                }
            }
            b.append("<div class=\"chat\"><h2>").append(esc(name)).append("</h2><div class=\"count\">");
            if (d > 0) {
                b.append(d).append(' ').append(EdgeConfig.tr("deleted", "удалено"));
            }
            if (d > 0 && e > 0) {
                b.append(" · ");
            }
            if (e > 0) {
                b.append(e).append(' ').append(EdgeConfig.tr("edited", "правок"));
            }
            b.append("</div>");

            for (int i = 0; i < list.size(); i++) {
                final EdgeStore.Hit h = list.get(i);
                b.append("<div class=\"msg\"><div class=\"date\">").append(date(h.date)).append("</div>");
                if (h.kind == 0) {
                    b.append("<span class=\"badge del\">").append(deletedLabel).append("</span>");
                    final boolean mediaOnly = h.mediaType != 0 &&
                            (h.text == null || h.text.equalsIgnoreCase(EdgeConfig.tr("photo", "фото"))
                                    || h.text.equalsIgnoreCase(EdgeConfig.tr("file", "файл")));
                    if (h.mediaType != 0) {
                        final String typeLabel = h.mediaType == 1 ? EdgeConfig.tr("photo", "фото")
                                : h.mediaType == 2 ? EdgeConfig.tr("video", "видео") : EdgeConfig.tr("file", "файл");
                        String image = null;
                        if (h.mediaType == 1) {
                            try {
                                final java.io.File file = EdgeStore.getInstance(account).mediaFile(h.mediaPath);
                                if (file != null) {
                                    image = inlineImage(file);
                                }
                            } catch (Throwable ignore) {
                            }
                        }
                        if (image != null) {
                            b.append("<div class=\"media\"><img src=\"").append(image).append("\" alt=\"\"></div>");
                        } else {
                            b.append("<span class=\"text\">").append(typeLabel);
                            if (h.mediaSize > 0) {
                                b.append(" \u00B7 ").append(esc(org.telegram.ui.Components.EdgeStorageChart.formatSize(h.mediaSize)));
                            }
                            b.append("</span>");
                        }
                    }
                    if (!mediaOnly) {
                        b.append("<span class=\"text\">").append(esc(h.text == null ? EdgeConfig.tr("no text", "без текста") : h.text)).append("</span>");
                    }
                } else {
                    b.append("<span class=\"badge edit\">").append(editLabel).append("</span>");
                    b.append("<span class=\"text\">");
                    b.append("<span class=\"old\">").append(esc(h.oldText == null || h.oldText.isEmpty() ? "—" : h.oldText)).append("</span>");
                    b.append(" &rarr; ");
                    b.append("<span class=\"new\">").append(esc(h.text == null || h.text.isEmpty() ? "—" : h.text)).append("</span>");
                    b.append("</span>");
                    b.append("<div class=\"date\" style=\"margin-top:4px\">").append(wasLabel).append(" &rarr; ").append(becameLabel).append("</div>");
                }
                b.append("</div>");
            }
            b.append("</div>");
        }

        b.append("<div class=\"foot\">").append(EdgeConfig.tr(
                "Made with EdgeGram. This file stays on your device.",
                "Сделано в EdgeGram. Файл остаётся у вас.")).append("</div>");
        b.append("</body></html>");
        return b.toString();
    }

    private static String inlineImage(java.io.File file) {
        try {
            final long size = file.length();
            if (size <= 0 || size > 2L * 1024 * 1024) {
                return null;
            }
            final byte[] data = new byte[(int) size];
            try (java.io.FileInputStream in = new java.io.FileInputStream(file)) {
                int offset = 0;
                int read;
                while (offset < data.length && (read = in.read(data, offset, data.length - offset)) > 0) {
                    offset += read;
                }
            }
            final String name = file.getName().toLowerCase();
            final String mime = name.endsWith(".png") ? "image/png" : "image/jpeg";
            return "data:" + mime + ";base64," + android.util.Base64.encodeToString(data, android.util.Base64.NO_WRAP);
        } catch (Throwable e) {
            return null;
        }
    }

    public static String suggestedFileName() {
        try {
            return "edgegram-diary-" + new SimpleDateFormat("yyyyMMdd-HHmm", Locale.US).format(new Date()) + ".html";
        } catch (Throwable e) {
            return "edgegram-diary.html";
        }
    }
}
