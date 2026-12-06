package org.telegram.ui.Components;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.text.TextPaint;
import android.view.View;

import org.telegram.messenger.AndroidUtilities;
import org.telegram.ui.ActionBar.Theme;

/** Donut chart with the space taken by the kept deleted messages and the edit history. */
public class EdgeStorageChart extends View {

    public static final int COLOR_DELETED = 0xff4f8bf0;
    public static final int COLOR_EDITS = 0xff58cc84;
    public static final int COLOR_PHOTO = 0xff57c4c4;
    public static final int COLOR_FILES = 0xffe8a33d;
    public static final int COLOR_VIDEO = 0xff7b6cf6;

    private final Paint arcPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint trackPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final TextPaint bigPaint = new TextPaint(Paint.ANTI_ALIAS_FLAG);
    private final TextPaint unitPaint = new TextPaint(Paint.ANTI_ALIAS_FLAG);
    private final RectF rect = new RectF();

    private long deletedBytes;
    private long editsBytes;
    private long photoBytes;
    private long videoBytes;
    private long fileBytes;

    public EdgeStorageChart(Context context) {
        super(context);
        arcPaint.setStyle(Paint.Style.STROKE);
        arcPaint.setStrokeWidth(AndroidUtilities.dp(22));
        arcPaint.setStrokeCap(Paint.Cap.BUTT);
        trackPaint.setStyle(Paint.Style.STROKE);
        trackPaint.setStrokeWidth(AndroidUtilities.dp(22));
        trackPaint.setColor(0xff23232b);
        bigPaint.setTextSize(AndroidUtilities.dp(26));
        bigPaint.setTypeface(android.graphics.Typeface.DEFAULT_BOLD);
        bigPaint.setTextAlign(Paint.Align.CENTER);
        unitPaint.setTextSize(AndroidUtilities.dp(12));
        unitPaint.setTextAlign(Paint.Align.CENTER);
    }

    public void setData(long deleted, long edits) {
        deletedBytes = Math.max(0, deleted);
        editsBytes = Math.max(0, edits);
        photoBytes = 0;
        videoBytes = 0;
        fileBytes = 0;
        invalidate();
    }

    public void setData(long deleted, long edits, long photos, long videos, long files) {
        deletedBytes = Math.max(0, deleted);
        editsBytes = Math.max(0, edits);
        photoBytes = Math.max(0, photos);
        videoBytes = Math.max(0, videos);
        fileBytes = Math.max(0, files);
        invalidate();
    }

    /** "214,4 МБ" or "214.4 MB", rounded up so that a non empty database never shows 0. */
    public static String formatSize(long bytes) {
        if (bytes <= 0) {
            return org.telegram.messenger.EdgeConfig.tr("0 MB", "0 МБ");
        }
        final boolean ru = "ru".equals(org.telegram.messenger.EdgeConfig.tr("en", "ru"));
        final String[] units = ru
                ? new String[]{"Б", "КБ", "МБ", "ГБ"}
                : new String[]{"B", "KB", "MB", "GB"};
        double value = bytes;
        int unit = 0;
        while (value >= 1024 && unit < units.length - 1) {
            value /= 1024;
            unit++;
        }
        final String number = unit == 0
                ? String.valueOf((long) value)
                : String.format(java.util.Locale.US, "%.1f", value).replace('.', ru ? ',' : '.');
        return number + " " + units[unit];
    }

    private void drawSegment(Canvas canvas, float start, long bytes, long total, int color) {
        if (bytes <= 0 || total <= 0) {
            return;
        }
        final float sweep = 360f * bytes / total;
        arcPaint.setColor(color);
        canvas.drawArc(rect, start, Math.max(0.6f, sweep - 1.2f), false, arcPaint);
    }

    @Override
    protected void onDraw(Canvas canvas) {
        final int w = getWidth();
        final int h = getHeight();
        final float cx = w / 2f;
        final float cy = h / 2f;
        final float stroke = AndroidUtilities.dp(22);
        final float radius = Math.min(cx, cy) - stroke / 2f - AndroidUtilities.dp(6);
        rect.set(cx - radius, cy - radius, cx + radius, cy + radius);

        canvas.drawCircle(cx, cy, radius, trackPaint);

        final long total = deletedBytes + editsBytes + photoBytes + videoBytes + fileBytes;
        if (total > 0) {
            float start = -90f;
            final int[] sweeps = new int[]{0};
            drawSegment(canvas, start, deletedBytes, total, COLOR_DELETED);
            start += 360f * deletedBytes / total;
            drawSegment(canvas, start, editsBytes, total, COLOR_EDITS);
            start += 360f * editsBytes / total;
            drawSegment(canvas, start, photoBytes, total, COLOR_PHOTO);
            start += 360f * photoBytes / total;
            drawSegment(canvas, start, videoBytes, total, COLOR_VIDEO);
            start += 360f * videoBytes / total;
            drawSegment(canvas, start, fileBytes, total, COLOR_FILES);
        }

        bigPaint.setColor(Theme.getColor(Theme.key_windowBackgroundWhiteBlackText));
        unitPaint.setColor(Theme.getColor(Theme.key_windowBackgroundWhiteGrayText2));
        final String text = formatSize(total);
        final int space = text.lastIndexOf(' ');
        final String number = space > 0 ? text.substring(0, space) : text;
        final String unit = space > 0 ? text.substring(space + 1) : "";
        canvas.drawText(number, cx, cy + AndroidUtilities.dp(4), bigPaint);
        canvas.drawText(unit, cx, cy + AndroidUtilities.dp(24), unitPaint);
    }
}
