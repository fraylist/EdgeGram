package org.telegram.ui.Components;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.os.Build;
import android.text.Layout;
import android.text.StaticLayout;
import android.text.TextPaint;
import android.text.TextUtils;
import android.view.View;

import org.telegram.messenger.AndroidUtilities;
import org.telegram.ui.ActionBar.Theme;

import java.util.ArrayList;

/**
 * Card in the profile that shows the private note about a person plus the local colored tags.
 * Drawn on canvas the same way the chat list cells are, so it matches the rest of the UI.
 */
public class EdgeNoteCell extends View {

    private final Paint cardPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint chipPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final TextPaint titlePaint = new TextPaint(Paint.ANTI_ALIAS_FLAG);
    private final TextPaint actionPaint = new TextPaint(Paint.ANTI_ALIAS_FLAG);
    private final TextPaint textPaint = new TextPaint(Paint.ANTI_ALIAS_FLAG);
    private final TextPaint emptyPaint = new TextPaint(Paint.ANTI_ALIAS_FLAG);
    private final TextPaint chipTextPaint = new TextPaint(Paint.ANTI_ALIAS_FLAG);
    private final RectF rect = new RectF();

    private final ArrayList<String> tags = new ArrayList<>();
    private CharSequence note;
    private StaticLayout layout;
    private boolean hasNote;
    private Runnable clickListener;
    private float downX;
    private float downY;

    public void setOnCellClick(Runnable listener) {
        clickListener = listener;
        setClickable(true);
    }

    @Override
    public boolean onTouchEvent(android.view.MotionEvent event) {
        switch (event.getAction()) {
            case android.view.MotionEvent.ACTION_DOWN:
                downX = event.getX();
                downY = event.getY();
                return true;
            case android.view.MotionEvent.ACTION_UP:
                if (clickListener != null
                        && Math.abs(event.getX() - downX) < AndroidUtilities.dp(12)
                        && Math.abs(event.getY() - downY) < AndroidUtilities.dp(12)) {
                    clickListener.run();
                }
                return true;
        }
        return super.onTouchEvent(event);
    }

    public EdgeNoteCell(Context context) {
        super(context);
        titlePaint.setTextSize(AndroidUtilities.dp(11));
        actionPaint.setTextSize(AndroidUtilities.dp(13));
        textPaint.setTextSize(AndroidUtilities.dp(14));
        emptyPaint.setTextSize(AndroidUtilities.dp(14));
        chipTextPaint.setTextSize(AndroidUtilities.dp(12));
        setWillNotDraw(false);
    }

    public void setNote(CharSequence text, ArrayList<String> newTags) {
        note = text;
        hasNote = !TextUtils.isEmpty(text);
        tags.clear();
        if (newTags != null) {
            tags.addAll(newTags);
        }
        layout = null;
        requestLayout();
        invalidate();
    }

    private int chipsHeight() {
        return tags.isEmpty() ? 0 : AndroidUtilities.dp(24);
    }

    private StaticLayout buildLayout(int width) {
        if (width <= 0) {
            return null;
        }
        final CharSequence text = hasNote ? note : org.telegram.messenger.EdgeConfig.tr("Add a note", "Добавить заметку");
        if (Build.VERSION.SDK_INT >= 23) {
            return StaticLayout.Builder.obtain(text, 0, text.length(), hasNote ? textPaint : emptyPaint, width)
                    .setAlignment(Layout.Alignment.ALIGN_NORMAL)
                    .setLineSpacing(AndroidUtilities.dp(2), 1f)
                    .setIncludePad(false)
                    .setMaxLines(4)
                    .setEllipsize(TextUtils.TruncateAt.END)
                    .build();
        }
        return new StaticLayout(text, hasNote ? textPaint : emptyPaint, width, Layout.Alignment.ALIGN_NORMAL, 1f, AndroidUtilities.dp(2), false);
    }

    @Override
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        final int width = MeasureSpec.getSize(widthMeasureSpec);
        final int inner = width - AndroidUtilities.dp(24) - AndroidUtilities.dp(28);
        layout = buildLayout(inner);
        int height = AndroidUtilities.dp(10) + AndroidUtilities.dp(16)
                + (tags.isEmpty() ? 0 : AndroidUtilities.dp(8) + chipsHeight())
                + AndroidUtilities.dp(6) + (layout == null ? 0 : layout.getHeight())
                + AndroidUtilities.dp(14);
        setMeasuredDimension(width, height);
    }

    /** Colour of a note tag: the built-in ones are semantic, custom tags use the theme accent. */
    public static int tagColor(String tag) {
        final String value = tag == null ? "" : tag.trim().toLowerCase();
        if (value.equals("должник") || value.equals("debt") || value.equals("debtor")) {
            return 0xffe0524d;
        }
        if (value.equals("работа") || value.equals("work")) {
            return 0xff3d8bfd;
        }
        if (value.equals("семья") || value.equals("family")) {
            return 0xff4cb05f;
        }
        if (value.equals("не отвечать") || value.equals("no reply") || value.equals("ignore")) {
            return 0xff8a97a3;
        }
        return Theme.getColor(Theme.key_featuredStickers_addButton);
    }

    @Override
    protected void onDraw(Canvas canvas) {
        final int w = getWidth();
        final int h = getHeight();
        final int left = AndroidUtilities.dp(12);
        final int right = w - AndroidUtilities.dp(12);

        cardPaint.setColor(Theme.getColor(Theme.key_windowBackgroundWhite));
        rect.set(left, AndroidUtilities.dp(4), right, h - AndroidUtilities.dp(4));
        canvas.drawRoundRect(rect, AndroidUtilities.dp(18), AndroidUtilities.dp(18), cardPaint);

        final int accent = Theme.getColor(Theme.key_featuredStickers_addButton);
        final int textColor = Theme.getColor(Theme.key_windowBackgroundWhiteBlackText);
        final int gray = Theme.getColor(Theme.key_windowBackgroundWhiteGrayText2);

        int x = left + AndroidUtilities.dp(14);
        int y = AndroidUtilities.dp(4) + AndroidUtilities.dp(12);

        titlePaint.setColor(accent);
        canvas.drawText(org.telegram.messenger.EdgeConfig.tr("NOTE", "ЗАМЕТКА"), x, y + AndroidUtilities.dp(11), titlePaint);

        actionPaint.setColor(accent);
        final String action = hasNote ? org.telegram.messenger.EdgeConfig.tr("edit", "изменить") : org.telegram.messenger.EdgeConfig.tr("add", "добавить");
        canvas.drawText(action, right - AndroidUtilities.dp(14) - actionPaint.measureText(action), y + AndroidUtilities.dp(11), actionPaint);

        y += AndroidUtilities.dp(16);

        if (!tags.isEmpty()) {
            y += AndroidUtilities.dp(8);
            float cx = x;
            final float chipTop = y;
            final float chipHeight = AndroidUtilities.dp(24);
            for (int i = 0; i < tags.size(); i++) {
                final String tag = tags.get(i);
                final float tw = chipTextPaint.measureText(tag);
                final float chipWidth = tw + AndroidUtilities.dp(18);
                if (cx + chipWidth > right - AndroidUtilities.dp(14)) {
                    break;
                }
                final int tagColor = tagColor(tag);
                chipPaint.setColor(tagColor);
                chipPaint.setAlpha(40);
                rect.set(cx, chipTop, cx + chipWidth, chipTop + chipHeight);
                canvas.drawRoundRect(rect, AndroidUtilities.dp(9), AndroidUtilities.dp(9), chipPaint);
                chipTextPaint.setColor(tagColor);
                canvas.drawText(tag, cx + AndroidUtilities.dp(9), chipTop + chipHeight / 2f + AndroidUtilities.dp(4), chipTextPaint);
                cx += chipWidth + AndroidUtilities.dp(6);
            }
            y += chipsHeight();
        }

        y += AndroidUtilities.dp(6);
        if (layout != null) {
            canvas.save();
            canvas.translate(x, y);
            if (!hasNote) {
                emptyPaint.setColor(gray);
            } else {
                textPaint.setColor(textColor);
            }
            layout.draw(canvas);
            canvas.restore();
        }
    }
}
