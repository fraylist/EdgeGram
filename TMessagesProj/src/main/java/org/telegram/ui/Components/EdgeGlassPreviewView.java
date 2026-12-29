package org.telegram.ui.Components;

import android.content.Context;
import android.graphics.BlurMaskFilter;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.Shader;
import android.text.TextPaint;
import android.view.View;

import org.telegram.messenger.AndroidUtilities;
import org.telegram.messenger.EdgeConfig;
import org.telegram.ui.ActionBar.Theme;

/** A small live sample of the EdgeGram Glass settings: wallpaper, glass header, bubbles and input field. */
public class EdgeGlassPreviewView extends View {

    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint stroke = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final TextPaint text = new TextPaint(Paint.ANTI_ALIAS_FLAG);
    private final TextPaint small = new TextPaint(Paint.ANTI_ALIAS_FLAG);
    private final TextPaint bold = new TextPaint(Paint.ANTI_ALIAS_FLAG);
    private final RectF r = new RectF();
    private final Path clipPath = new Path();

    public EdgeGlassPreviewView(Context context) {
        super(context);
        setClickable(true);
        setFocusable(true);
        bold.setTypeface(AndroidUtilities.bold());
    }

    private float dp(float v) {
        return AndroidUtilities.dp(v);
    }

    private static int color(int key, int fallback) {
        try {
            return Theme.getColor(key);
        } catch (Throwable e) {
            return fallback;
        }
    }

    private void drawOrb(Canvas canvas, float cx, float cy, float radius, int color, int alpha, float blur) {
        paint.setShader(null);
        paint.setMaskFilter(null);
        paint.setColor(color);
        paint.setAlpha(alpha);
        if (blur > 0) {
            try {
                paint.setMaskFilter(new BlurMaskFilter(blur, BlurMaskFilter.Blur.NORMAL));
            } catch (Throwable ignore) {
            }
        }
        canvas.drawCircle(cx, cy, radius, paint);
        paint.setMaskFilter(null);
        paint.setAlpha(255);
    }

    private int highlightAlpha(boolean dark) {
        final int percent = EdgeConfig.glassHighlightPercent();
        if (percent <= 0) {
            return 0;
        }
        return Math.min(210, (dark ? 24 : 48) + percent * 155 / 100);
    }

    private static float centeredBaseline(TextPaint paint, float centerY) {
        final Paint.FontMetrics fm = paint.getFontMetrics();
        return centerY - (fm.ascent + fm.descent) / 2f;
    }

    private void glassRect(Canvas canvas, RectF rect, float radius, int baseColor, float alpha, boolean withRim, boolean dark) {
        paint.setShader(null);
        paint.setStyle(Paint.Style.FILL);
        paint.setColor(baseColor);
        paint.setAlpha((int) (Color.alpha(baseColor) * alpha));
        canvas.drawRoundRect(rect, radius, radius, paint);
        paint.setAlpha(255);
        if (withRim) {
            stroke.setStyle(Paint.Style.STROKE);
            stroke.setStrokeWidth(dp(1));
            stroke.setColor(0xFFFFFFFF);
            stroke.setAlpha(highlightAlpha(dark));
            final float inset = stroke.getStrokeWidth() / 2f;
            canvas.drawRoundRect(rect.left + inset, rect.top + inset, rect.right - inset, rect.bottom - inset, radius, radius, stroke);
        }
    }

    @Override
    protected void onDraw(Canvas canvas) {
        final int w = getWidth();
        final int h = getHeight();
        if (w < dp(20) || h < dp(20)) {
            return;
        }
        final boolean dark = Theme.isCurrentThemeDark();
        final float pad = dp(12);
        final float clipRadius = dp(20);
        final float opacity = EdgeConfig.glassOpacityPercent() / 100f;
        final boolean bubbles = EdgeConfig.glassBubbles();

        clipPath.reset();
        clipPath.addRoundRect(new RectF(pad, pad, w - pad, h - pad), clipRadius, clipRadius, Path.Direction.CW);
        final int saved = canvas.save();
        canvas.clipPath(clipPath);

        // wallpaper: two gradients would look flat, so use a few soft coloured orbs behind the glass
        paint.setStyle(Paint.Style.FILL);
        paint.setMaskFilter(null);
        paint.setAlpha(255);
        paint.setShader(new LinearGradient(0, 0, w, h,
                dark ? new int[]{0xFF081524, 0xFF1C1239, 0xFF0B2037}
                     : new int[]{0xFFB7DFFF, 0xFFE8D6FF, 0xFFD4F5EF},
                null, Shader.TileMode.CLAMP));
        canvas.drawRect(pad, pad, w - pad, h - pad, paint);
        paint.setShader(null);

        final float blur = dp(Math.max(4f, EdgeConfig.glassBlurDp() * 0.9f));
        drawOrb(canvas, w * 0.16f, h * 0.32f, w * 0.27f, dark ? 0xFF1CB7EA : 0xFF74B9FF, dark ? 165 : 190, blur);
        drawOrb(canvas, w * 0.84f, h * 0.42f, w * 0.28f, dark ? 0xFF7B46E8 : 0xFFF29AD8, dark ? 150 : 180, blur);
        drawOrb(canvas, w * 0.45f, h * 0.98f, w * 0.25f, dark ? 0xFFE64A9A : 0xFF7EE6B7, dark ? 100 : 170, blur);

        final int panelColor = color(Theme.key_chat_messagePanelBackground, dark ? 0xFF172337 : 0xFFFFFFFF);
        final int primary = dark ? 0xFFF1F8FF : 0xFF102B42;
        final int secondary = dark ? 0xFFBBD4E7 : 0xFF3C6483;
        final float glassAlpha = EdgeConfig.glassEnhanced() ? opacity : 0.85f;
        final float radius = dp(15);
        final float headerTop = pad + dp(10);
        final float headerHeight = dp(30);
        final float sidePad = dp(10);

        // header
        final float headerLeft = pad + sidePad;
        final float headerRight = w - pad - sidePad;
        r.set(headerLeft, headerTop, headerRight, headerTop + headerHeight);
        glassRect(canvas, r, headerHeight / 2f, panelColor, glassAlpha, EdgeConfig.glassStroke(), dark);

        paint.setStyle(Paint.Style.FILL);
        paint.setColor(dark ? 0xFF5AA9FF : 0xFF4A9BFF);
        paint.setAlpha(255);
        canvas.drawCircle(headerLeft + dp(15), headerTop + headerHeight / 2f, dp(9), paint);
        final float headerCenterY = headerTop + headerHeight / 2f;
        bold.setTextSize(dp(12));
        bold.setColor(primary);
        canvas.drawText(EdgeConfig.tr("EdgeGram Glass", "Стекло EdgeGram"), headerLeft + dp(31), centeredBaseline(bold, headerCenterY), bold);
        small.setTextSize(dp(8));
        small.setColor(secondary);
        final String values = EdgeConfig.glassOpacityPercent() + "%  ·  " + EdgeConfig.glassBlurDp() + " dp  ·  " + EdgeConfig.glassHighlightPercent() + "%";
        canvas.drawText(values, headerRight - dp(8) - small.measureText(values), centeredBaseline(small, headerCenterY), small);

        // incoming bubble
        final float msgTop = headerTop + headerHeight + dp(10);
        final float msgHeight = dp(29);
        final String inText = EdgeConfig.tr("Look, real glass!", "Смотри, настоящее стекло!");
        text.setTextSize(dp(11));
        final float inTextWidth = text.measureText(inText);
        float inWidth = Math.min(w * 0.64f, inTextWidth + dp(20));
        r.set(pad + sidePad, msgTop, pad + sidePad + inWidth, msgTop + msgHeight);
        final int inBubble = color(Theme.key_chat_inBubble, dark ? 0xFF25354A : 0xFFEAF3FF);
        glassRect(canvas, r, radius, inBubble, (bubbles && EdgeConfig.glassEnhanced()) ? opacity : 1f,
                bubbles && EdgeConfig.glassEnhanced() && EdgeConfig.glassStroke(), dark);
        text.setColor(primary);
        canvas.drawText(inText, r.left + (r.width() - inTextWidth) / 2f, centeredBaseline(text, msgTop + msgHeight / 2f), text);

        // outgoing bubble
        final float outTop = msgTop + msgHeight + dp(10);
        final String outText = EdgeConfig.tr("Yes, it feels different", "Да, ощущается иначе");
        final float outTextWidth = text.measureText(outText);
        float outWidth = Math.min(w * 0.68f, outTextWidth + dp(20));
        r.set(w - pad - sidePad - outWidth, outTop, w - pad - sidePad, outTop + msgHeight);
        final int outBubble = color(Theme.key_chat_outBubble, dark ? 0xFF2F7EC9 : 0xFFD9ECFF);
        glassRect(canvas, r, radius, outBubble, (bubbles && EdgeConfig.glassEnhanced()) ? opacity : 1f,
                bubbles && EdgeConfig.glassEnhanced() && EdgeConfig.glassStroke(), dark);
        canvas.drawText(outText, r.left + (r.width() - outTextWidth) / 2f, centeredBaseline(text, outTop + msgHeight / 2f), text);

        // input field: attach circle, glass pill, emoji dot and mic circle
        final float fieldHeight = dp(34);
        final float fieldBottom = h - pad - dp(10);
        final float fieldTop = fieldBottom - fieldHeight;
        final float attachRadius = fieldHeight / 2f;
        final float attachCx = pad + sidePad + attachRadius;
        final float fieldLeft = attachCx + attachRadius + dp(6);
        final float fieldRight = w - fieldLeft;
        final float micCx = fieldRight + dp(6) + attachRadius;
        r.set(fieldLeft, fieldTop, fieldRight, fieldBottom);
        glassRect(canvas, r, fieldHeight / 2f, panelColor, glassAlpha, EdgeConfig.glassStroke(), dark);
        paint.setColor(panelColor);
        paint.setAlpha((int) (Color.alpha(panelColor) * glassAlpha));
        canvas.drawCircle(attachCx, fieldTop + attachRadius, attachRadius, paint);
        paint.setAlpha(255);
        if (EdgeConfig.glassStroke()) {
            stroke.setStyle(Paint.Style.STROKE);
            stroke.setStrokeWidth(dp(1));
            stroke.setColor(0xFFFFFFFF);
            stroke.setAlpha(highlightAlpha(dark));
            canvas.drawCircle(attachCx, fieldTop + attachRadius, attachRadius - dp(0.5f), stroke);
        }

        small.setTextSize(dp(12));
        small.setColor(secondary);
        small.setAlpha(190);
        canvas.drawText(EdgeConfig.tr("Message", "Сообщение"), fieldLeft + dp(12), centeredBaseline(small, fieldTop + attachRadius), small);
        small.setAlpha(255);
        paint.setColor(secondary);
        paint.setAlpha(160);
        canvas.drawCircle(fieldRight - dp(22), fieldTop + attachRadius, dp(6), paint);
        paint.setAlpha(255);
        paint.setStyle(Paint.Style.FILL);
        paint.setColor(dark ? 0xFF3DA7FF : 0xFF5AB0FF);
        canvas.drawCircle(micCx, fieldTop + attachRadius, attachRadius, paint);
        if (EdgeConfig.glassStroke()) {
            stroke.setStyle(Paint.Style.STROKE);
            stroke.setStrokeWidth(dp(1));
            stroke.setColor(0xFFFFFFFF);
            stroke.setAlpha(Math.min(255, highlightAlpha(dark) + 40));
            canvas.drawCircle(micCx, fieldTop + attachRadius, attachRadius - dp(0.5f), stroke);
        }

        canvas.restoreToCount(saved);
    }
}
