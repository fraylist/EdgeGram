package org.telegram.ui.Components;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.Shader;
import android.text.TextPaint;
import android.view.View;

import org.telegram.messenger.AndroidUtilities;
import org.telegram.messenger.EdgeConfig;
import org.telegram.messenger.EdgeNews;
import org.telegram.ui.ActionBar.Theme;

/** Hand drawn preview for a What's new card: no screenshots, so it looks the same in every theme. */
public class EdgeNewsPreview extends View {

    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint barPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final TextPaint chipPaint = new TextPaint(Paint.ANTI_ALIAS_FLAG);
    private final Paint trackPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF rect = new RectF();
    private final Path path = new Path();
    private int mode = EdgeNews.PREVIEW_SWITCHES;
    private String yearValue;

    public EdgeNewsPreview(Context context) {
        super(context);
        barPaint.setColor(0xff2a2a33);
        chipPaint.setTextSize(AndroidUtilities.dp(11));
        chipPaint.setTypeface(android.graphics.Typeface.DEFAULT_BOLD);
    }

    public void setMode(int value) {
        mode = value;
        invalidate();
    }

    /** Real numbers for the year story preview: without them the card shows a made up figure. */
    public void setYearValue(String value) {
        yearValue = value;
        invalidate();
    }

    private int bg() {
        return 0xff101016;
    }

    @Override
    protected void onDraw(Canvas canvas) {
        final int w = getWidth();
        final int h = getHeight();
        rect.set(0, 0, w, h);
        paint.setColor(bg());
        canvas.drawRoundRect(rect, AndroidUtilities.dp(14), AndroidUtilities.dp(14), paint);

        switch (mode) {
            case EdgeNews.PREVIEW_SWITCHES:
                drawRows(canvas, w, h, true);
                break;
            case EdgeNews.PREVIEW_SMALL_SWITCHES:
                drawStyleChoice(canvas, w, h);
                break;
            case EdgeNews.PREVIEW_CHIPS:
                drawChips(canvas, w, h);
                break;
            case EdgeNews.PREVIEW_STORAGE:
                drawStorage(canvas, w, h);
                break;
            case EdgeNews.PREVIEW_MEDIA:
                drawMedia(canvas, w, h);
                break;
            case EdgeNews.PREVIEW_YEAR:
                drawYear(canvas, w, h);
                break;
            case EdgeNews.PREVIEW_EDIT_DIFF:
                drawEditDiff(canvas, w, h);
                break;
            case EdgeNews.PREVIEW_COMMUNITY:
                drawCommunity(canvas, w, h);
                break;
        }
    }

    private void drawRows(Canvas canvas, int w, int h, boolean big) {
        final int rows = 3;
        final float rowHeight = h / (float) (rows + 1);
        final float barWidths[] = {0.42f, 0.55f, 0.34f};
        for (int i = 0; i < rows; i++) {
            final float cy = rowHeight * (i + 1);
            final float barWidth = w * barWidths[i % barWidths.length] * 0.7f;
            barPaint.setColor(0xff23232c);
            rect.set(AndroidUtilities.dp(16), cy - AndroidUtilities.dp(4), AndroidUtilities.dp(16) + barWidth, cy + AndroidUtilities.dp(4));
            canvas.drawRoundRect(rect, AndroidUtilities.dp(4), AndroidUtilities.dp(4), barPaint);
            drawSwitch(canvas, w - AndroidUtilities.dp(16) - (big ? AndroidUtilities.dp(44) : AndroidUtilities.dp(31)), cy, big, i != 1);
        }
    }

    private void drawSwitch(Canvas canvas, float left, float cy, boolean big, boolean on) {
        final float sw = big ? AndroidUtilities.dp(44) : AndroidUtilities.dp(31);
        final float sh = big ? AndroidUtilities.dp(26) : AndroidUtilities.dp(14);
        rect.set(left, cy - sh / 2f, left + sw, cy + sh / 2f);
        trackPaint.setColor(on ? 0xff5b7fe0 : 0xff2a2a33);
        canvas.drawRoundRect(rect, sh / 2f, sh / 2f, trackPaint);

        final float thumb = big ? AndroidUtilities.dp(22) : AndroidUtilities.dp(10);
        final float inset = big ? AndroidUtilities.dp(2) : AndroidUtilities.dp(2);
        final float cx = on ? left + sw - inset - thumb / 2f : left + inset + thumb / 2f;
        paint.setColor(0xffffffff);
        canvas.drawCircle(cx, cy, thumb / 2f, paint);
    }

    /** Two pills that read as a choice: MagicOS or the Telegram look. */
    private void drawStyleChoice(Canvas canvas, int w, int h) {
        final float pillW = Math.min(w - AndroidUtilities.dp(48), AndroidUtilities.dp(250));
        final float pillH = AndroidUtilities.dp(38);
        final float left = (w - pillW) / 2f;
        final float top = h / 2f - pillH / 2f;
        final float half = pillW / 2f;

        paint.setColor(0xff1c1c24);
        rect.set(left, top, left + pillW, top + pillH);
        canvas.drawRoundRect(rect, pillH / 2f, pillH / 2f, paint);

        paint.setColor(0xff5b7fe0);
        rect.set(left + AndroidUtilities.dp(3), top + AndroidUtilities.dp(3), left + half, top + pillH - AndroidUtilities.dp(3));
        canvas.drawRoundRect(rect, (pillH - AndroidUtilities.dp(6)) / 2f, (pillH - AndroidUtilities.dp(6)) / 2f, paint);

        chipPaint.setTextSize(AndroidUtilities.dp(12));
        chipPaint.setColor(0xffffffff);
        final String leftText = "MagicOS";
        final String rightText = EdgeConfig.tr("Telegram", "Telegram");
        canvas.drawText(leftText, left + half / 2f - chipPaint.measureText(leftText) / 2f, top + pillH / 2f + AndroidUtilities.dp(4), chipPaint);
        chipPaint.setColor(0xff9aa6b4);
        canvas.drawText(rightText, left + half + half / 2f - chipPaint.measureText(rightText) / 2f, top + pillH / 2f + AndroidUtilities.dp(4), chipPaint);
        chipPaint.setTextSize(AndroidUtilities.dp(11));
    }
    private void drawChips(Canvas canvas, int w, int h) {
        final String[] tags = {
                EdgeConfig.tr("debt", "должник"),
                EdgeConfig.tr("work", "работа"),
                EdgeConfig.tr("family", "семья"),
                EdgeConfig.tr("no reply", "не отвечать")
        };
        final int[] colors = {0xffff8080, 0xff6fb6ff, 0xff6fd39a, 0xff9aa6b4};
        final int[] fills = {0x2aff5c5c, 0x2a4fa3ff, 0x2658cc84, 0xff2a2a33};

        float total = 0;
        final float[] widths = new float[tags.length];
        for (int i = 0; i < tags.length; i++) {
            widths[i] = chipPaint.measureText(tags[i]) + AndroidUtilities.dp(18);
            total += widths[i];
        }
        total += AndroidUtilities.dp(6) * (tags.length - 1);

        float x = (w - total) / 2f;
        final float cy = h / 2f;
        for (int i = 0; i < tags.length; i++) {
            paint.setColor(fills[i]);
            rect.set(x, cy - AndroidUtilities.dp(11), x + widths[i], cy + AndroidUtilities.dp(11));
            canvas.drawRoundRect(rect, AndroidUtilities.dp(9), AndroidUtilities.dp(9), paint);
            chipPaint.setColor(colors[i]);
            canvas.drawText(tags[i], x + AndroidUtilities.dp(9), cy + AndroidUtilities.dp(4), chipPaint);
            x += widths[i] + AndroidUtilities.dp(6);
        }
    }

    private void drawStorage(Canvas canvas, int w, int h) {
        final float radius = Math.min(w, h) * 0.26f;
        final float cx = w * 0.3f;
        final float cy = h / 2f;
        final float stroke = AndroidUtilities.dp(14);

        trackPaint.setStyle(Paint.Style.STROKE);
        trackPaint.setStrokeWidth(stroke);
        trackPaint.setColor(0xff23232b);
        canvas.drawCircle(cx, cy, radius, trackPaint);

        rect.set(cx - radius, cy - radius, cx + radius, cy + radius);
        trackPaint.setColor(0xff4f8bf0);
        canvas.drawArc(rect, -90, 55, false, trackPaint);
        trackPaint.setColor(0xff58cc84);
        canvas.drawArc(rect, -35, 250, false, trackPaint);
        trackPaint.setColor(0xffe8a33d);
        canvas.drawArc(rect, 215, 55, false, trackPaint);
        trackPaint.setStyle(Paint.Style.FILL);

        final int[] dotColors = {0xff4f8bf0, 0xff58cc84, 0xffe8a33d};
        final String[] labels = {
                EdgeConfig.tr("deleted", "удалёнки"),
                EdgeConfig.tr("edits", "правки"),
                EdgeConfig.tr("files", "файлы")
        };
        float y = cy - AndroidUtilities.dp(26);
        for (int i = 0; i < 3; i++) {
            paint.setColor(dotColors[i]);
            canvas.drawCircle(w * 0.58f, y, AndroidUtilities.dp(4), paint);
            chipPaint.setColor(0xff9aa6b4);
            canvas.drawText(labels[i], w * 0.58f + AndroidUtilities.dp(11), y + AndroidUtilities.dp(4), chipPaint);
            y += AndroidUtilities.dp(20);
        }
    }

    private void drawMedia(Canvas canvas, int w, int h) {
        final int cols = 3;
        final int rows = 2;
        final float gap = AndroidUtilities.dp(6);
        final float left = AndroidUtilities.dp(14);
        final float top = AndroidUtilities.dp(12);
        final float cellW = (w - left * 2 - gap * (cols - 1)) / cols;
        final float cellH = (h - top * 2 - gap * (rows - 1)) / rows;
        final int[] colors = {
                0xff37547a, 0xff4b3b6b, 0xff2f6b5a,
                0xff6b4a3b, 0xff3b5f6b, 0xff5a3b6b
        };
        for (int i = 0; i < cols * rows; i++) {
            final int col = i % cols;
            final int row = i / cols;
            final float l = left + col * (cellW + gap);
            final float t = top + row * (cellH + gap);
            rect.set(l, t, l + cellW, t + cellH);
            paint.setShader(new LinearGradient(l, t, l + cellW, t + cellH, colors[i % colors.length], 0xff14141a, Shader.TileMode.CLAMP));
            canvas.drawRoundRect(rect, AndroidUtilities.dp(9), AndroidUtilities.dp(9), paint);
            paint.setShader(null);
        }
    }

    /** A story slide: progress segments on top and one big number. */
    private void drawYear(Canvas canvas, int w, int h) {
        final int segs = 5;
        final float gap = AndroidUtilities.dp(3);
        final float segW = (w - AndroidUtilities.dp(28) - gap * (segs - 1)) / segs;
        final float top = AndroidUtilities.dp(16);
        for (int i = 0; i < segs; i++) {
            paint.setColor(i <= 1 ? 0xffffffff : 0x2affffff);
            rect.set(AndroidUtilities.dp(14) + i * (segW + gap), top,
                    AndroidUtilities.dp(14) + i * (segW + gap) + segW, top + AndroidUtilities.dp(3));
            canvas.drawRoundRect(rect, AndroidUtilities.dp(2), AndroidUtilities.dp(2), paint);
        }

        chipPaint.setTextSize(AndroidUtilities.dp(30));
        chipPaint.setFakeBoldText(true);
        chipPaint.setColor(0xffffffff);
        final String num = yearValue != null ? yearValue : "27 431";
        final float numW = chipPaint.measureText(num);
        canvas.drawText(num, (w - numW) / 2f, h / 2f, chipPaint);

        chipPaint.setTextSize(AndroidUtilities.dp(11));
        chipPaint.setFakeBoldText(false);
        chipPaint.setColor(0xff9aa6b4);
        final String label = EdgeConfig.tr("messages this year", "сообщений за год");
        canvas.drawText(label, (w - chipPaint.measureText(label)) / 2f, h / 2f + AndroidUtilities.dp(20), chipPaint);

        chipPaint.setTextSize(AndroidUtilities.dp(11));
    }

    /** Two lines: the old text with a struck-through red word, the new text with a green word. */
    private void drawEditDiff(Canvas canvas, int w, int h) {
        chipPaint.setFakeBoldText(false);
        chipPaint.setTextSize(AndroidUtilities.dp(13));

        final String removedWord = EdgeConfig.tr("done?", "готово?");
        final String keptBefore = "Привет, ";
        final String keptAfter = "Привет, ";
        final String addedWord = EdgeConfig.tr("ready", "готово");

        final float left = AndroidUtilities.dp(16);
        final float y1 = h / 2f - AndroidUtilities.dp(9);
        final float y2 = h / 2f + AndroidUtilities.dp(17);

        chipPaint.setColor(0xffe4eaf1);
        canvas.drawText(keptBefore, left, y1, chipPaint);
        final float xAfterBefore = left + chipPaint.measureText(keptBefore);
        chipPaint.setColor(0xffff6b6b);
        canvas.drawText(removedWord, xAfterBefore, y1, chipPaint);
        final float removedW = chipPaint.measureText(removedWord);
        chipPaint.setColor(0xffff6b6b);
        canvas.drawLine(xAfterBefore, y1 - AndroidUtilities.dp(4), xAfterBefore + removedW, y1 - AndroidUtilities.dp(4), chipPaint);

        chipPaint.setColor(0xffe4eaf1);
        canvas.drawText(keptAfter, left, y2, chipPaint);
        final float xAfterAfter = left + chipPaint.measureText(keptAfter);
        chipPaint.setColor(0xff6ee7a8);
        canvas.drawText(addedWord, xAfterAfter, y2, chipPaint);

        chipPaint.setTextSize(AndroidUtilities.dp(11));
    }

    /** Two rounded tiles: a blue channel and a green chat. */
    private void drawCommunity(Canvas canvas, int w, int h) {
        final float gap = AndroidUtilities.dp(9);
        final float left = AndroidUtilities.dp(16);
        final float tileW = (w - left * 2 - gap) / 2f;
        final float top = AndroidUtilities.dp(18);
        final float tileH = h - top * 2;

        // blue channel tile
        paint.setShader(new LinearGradient(left, top, left + tileW, top + tileH, 0x4d3d8bfd, 0xff1e3454, Shader.TileMode.CLAMP));
        rect.set(left, top, left + tileW, top + tileH);
        canvas.drawRoundRect(rect, AndroidUtilities.dp(14), AndroidUtilities.dp(14), paint);
        paint.setShader(null);

        // green chat tile
        paint.setShader(new LinearGradient(left + tileW + gap, top, left + tileW * 2 + gap, top + tileH, 0x4d4cb05f, 0xff1a3a24, Shader.TileMode.CLAMP));
        rect.set(left + tileW + gap, top, left + tileW * 2 + gap, top + tileH);
        canvas.drawRoundRect(rect, AndroidUtilities.dp(14), AndroidUtilities.dp(14), paint);
        paint.setShader(null);

        chipPaint.setTextSize(AndroidUtilities.dp(12));
        chipPaint.setFakeBoldText(true);
        chipPaint.setColor(0xffffffff);
        final String channel = EdgeConfig.tr("Channel", "Канал");
        final String chat = EdgeConfig.tr("Chat", "Чат");
        canvas.drawText(channel, left + tileW / 2f - chipPaint.measureText(channel) / 2f, top + tileH / 2f + AndroidUtilities.dp(4), chipPaint);
        canvas.drawText(chat, left + tileW + gap + tileW / 2f - chipPaint.measureText(chat) / 2f, top + tileH / 2f + AndroidUtilities.dp(4), chipPaint);
        chipPaint.setTextSize(AndroidUtilities.dp(11));
    }
}