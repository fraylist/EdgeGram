package org.telegram.ui.Components;

import android.content.Context;
import android.content.res.Configuration;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.text.TextPaint;
import android.view.MotionEvent;
import android.view.View;

import org.telegram.messenger.AndroidUtilities;
import org.telegram.messenger.EdgeConfig;
import org.telegram.ui.ActionBar.Theme;

/** Slider with four stops that sets the maximum size of the kept deleted messages. */
public class EdgeStorageSlider extends View {

    /** Megabytes, 0 means no limit. */
    public static final int[] STEPS = {5120, 15360, 35840, 0};

    private final Paint trackPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint activePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint thumbPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint dotPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final TextPaint labelPaint = new TextPaint(Paint.ANTI_ALIAS_FLAG);
    private final TextPaint activeLabelPaint = new TextPaint(Paint.ANTI_ALIAS_FLAG);
    private final RectF rect = new RectF();

    private int index;
    private boolean dragging;
    private boolean horizontal;
    private float downX;
    private float downY;
    private OnChange onChange;

    public interface OnChange {
        void onChanged(int mb);
    }

    public EdgeStorageSlider(Context context) {
        super(context);
        labelPaint.setTextSize(AndroidUtilities.dp(12));
        activeLabelPaint.setTextSize(AndroidUtilities.dp(12));
        activeLabelPaint.setTypeface(android.graphics.Typeface.DEFAULT_BOLD);
        dotPaint.setStyle(Paint.Style.FILL);
        setClickable(true);
    }

    public void setSelected(int mb) {
        index = 0;
        for (int i = 0; i < STEPS.length; i++) {
            if (STEPS[i] == mb) {
                index = i;
                break;
            }
        }
        invalidate();
    }

    public void setOnChange(OnChange listener) {
        onChange = listener;
    }

    private static String label(int mb) {
        if (mb == 0) {
            return "\u221E";
        }
        final int gb = mb / 1024;
        return EdgeConfig.tr(gb + " GB", gb + " ГБ");
    }

    private float xForIndex(int i, int width) {
        final float left = AndroidUtilities.dp(14);
        final float right = width - AndroidUtilities.dp(14);
        return left + (right - left) * i / (float) (STEPS.length - 1);
    }

    private int indexForX(float x, int width) {
        final float left = AndroidUtilities.dp(14);
        final float right = width - AndroidUtilities.dp(14);
        final float step = (right - left) / (STEPS.length - 1);
        int i = Math.round((x - left) / step);
        return Math.max(0, Math.min(STEPS.length - 1, i));
    }

    private void apply(float x, int width) {
        final int i = indexForX(x, width);
        if (i != index) {
            index = i;
            invalidate();
            if (onChange != null) {
                onChange.onChanged(STEPS[index]);
            }
        }
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        switch (event.getAction()) {
            case MotionEvent.ACTION_DOWN:
                downX = event.getX();
                downY = event.getY();
                dragging = false;
                horizontal = false;
                return true;
            case MotionEvent.ACTION_MOVE:
                if (!horizontal) {
                    final float dx = Math.abs(event.getX() - downX);
                    final float dy = Math.abs(event.getY() - downY);
                    if (dy > AndroidUtilities.dp(6) && dy > dx) {
                        // the list is being scrolled, do not steal the gesture
                        return false;
                    }
                    if (dx > AndroidUtilities.dp(6) && dx > dy) {
                        horizontal = true;
                        getParent().requestDisallowInterceptTouchEvent(true);
                    }
                }
                if (horizontal) {
                    dragging = true;
                    apply(event.getX(), getWidth());
                }
                return true;
            case MotionEvent.ACTION_UP:
                if (!horizontal) {
                    apply(event.getX(), getWidth());
                } else {
                    apply(event.getX(), getWidth());
                }
                dragging = false;
                horizontal = false;
                getParent().requestDisallowInterceptTouchEvent(false);
                return true;
            case MotionEvent.ACTION_CANCEL:
                dragging = false;
                horizontal = false;
                getParent().requestDisallowInterceptTouchEvent(false);
                return true;
        }
        return super.onTouchEvent(event);
    }

    @Override
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        final int width = MeasureSpec.getSize(widthMeasureSpec);
        int height = AndroidUtilities.dp(58);
        if (getPaddingLeft() != 0 || getPaddingRight() != 0) {
            height += getPaddingTop() + getPaddingBottom();
        }
        setMeasuredDimension(width, height);
    }

    @Override
    protected void onDraw(Canvas canvas) {
        final int w = getWidth();
        final int h = getHeight();
        final int accent = Theme.getColor(Theme.key_featuredStickers_addButton);
        final int trackColor = 0xff2a2a33;
        final float left = AndroidUtilities.dp(14);
        final float right = w - AndroidUtilities.dp(14);
        final float cy = AndroidUtilities.dp(16);
        final float radius = AndroidUtilities.dp(2);

        trackPaint.setColor(trackColor);
        rect.set(left, cy - radius, right, cy + radius);
        canvas.drawRoundRect(rect, radius, radius, trackPaint);

        final float thumbX = xForIndex(index, w);
        activePaint.setColor(accent);
        rect.set(left, cy - radius, thumbX, cy + radius);
        canvas.drawRoundRect(rect, radius, radius, activePaint);

        for (int i = 0; i < STEPS.length; i++) {
            final float x = xForIndex(i, w);
            dotPaint.setColor(i <= index ? accent : trackColor);
            canvas.drawCircle(x, cy, AndroidUtilities.dp(i == index ? 4 : 2.5f), dotPaint);
        }

        thumbPaint.setColor(accent);
        canvas.drawCircle(thumbX, cy, AndroidUtilities.dp(dragging ? 9 : 8), thumbPaint);
        thumbPaint.setColor(0xff0f0f14);
        canvas.drawCircle(thumbX, cy, AndroidUtilities.dp(3), thumbPaint);

        for (int i = 0; i < STEPS.length; i++) {
            final String text = label(STEPS[i]);
            final TextPaint paint = i == index ? activeLabelPaint : labelPaint;
            paint.setColor(i == index ? accent : Theme.getColor(Theme.key_windowBackgroundWhiteGrayText2));
            final float x = xForIndex(i, w);
            final float textWidth = paint.measureText(text);
            float tx = x - textWidth / 2f;
            tx = Math.max(AndroidUtilities.dp(2), Math.min(w - textWidth - AndroidUtilities.dp(2), tx));
            canvas.drawText(text, tx, cy + AndroidUtilities.dp(30), paint);
        }
    }
}
