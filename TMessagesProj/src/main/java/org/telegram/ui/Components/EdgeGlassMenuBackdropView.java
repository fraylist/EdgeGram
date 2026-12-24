package org.telegram.ui.Components;

import android.content.Context;
import android.graphics.BlurMaskFilter;
import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Shader;
import android.view.View;

import org.telegram.messenger.AndroidUtilities;
import org.telegram.messenger.EdgeConfig;
import org.telegram.ui.ActionBar.Theme;

/** Soft wallpaper under the EdgeGram settings list: it gives the transparent glass cards something to show through. */
public class EdgeGlassMenuBackdropView extends View {

    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);

    public EdgeGlassMenuBackdropView(Context context) {
        super(context);
        setWillNotDraw(false);
        setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);
        setClickable(false);
    }

    private float dp(float v) {
        return AndroidUtilities.dp(v);
    }

    private void orb(Canvas canvas, float cx, float cy, float radius, int color, int alpha, float blur) {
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

    @Override
    protected void onDraw(Canvas canvas) {
        final int w = getWidth();
        final int h = getHeight();
        if (w <= 0 || h <= 0) {
            return;
        }
        final boolean dark = Theme.isCurrentThemeDark();
        paint.setStyle(Paint.Style.FILL);
        paint.setMaskFilter(null);
        paint.setAlpha(255);
        paint.setShader(new LinearGradient(0, 0, w, h,
                dark ? new int[]{0xFF081524, 0xFF1C1239, 0xFF0B2037}
                     : new int[]{0xFFB7DFFF, 0xFFE8D6FF, 0xFFD4F5EF},
                null, Shader.TileMode.CLAMP));
        canvas.drawRect(0, 0, w, h, paint);
        paint.setShader(null);

        final float blur = dp(Math.max(4f, EdgeConfig.glassBlurDp() * 1.4f));
        orb(canvas, w * 0.10f, h * 0.18f, w * 0.46f, dark ? 0xFF1CB7EA : 0xFF74B9FF, dark ? 165 : 190, blur * 2.0f);
        orb(canvas, w * 0.95f, h * 0.28f, w * 0.45f, dark ? 0xFF7B46E8 : 0xFFF29AD8, dark ? 150 : 180, blur * 2.0f);
        orb(canvas, w * 0.18f, h * 0.82f, w * 0.42f, dark ? 0xFFE64A9A : 0xFF7EE6B7, dark ? 105 : 170, blur * 2.0f);
        orb(canvas, w * 0.90f, h * 0.86f, w * 0.36f, dark ? 0xFFE0A51B : 0xFFA78BFA, dark ? 90 : 160, blur * 2.0f);

        // keep the explanatory text outside the cards readable on top of the coloured wallpaper
        paint.setShader(null);
        paint.setMaskFilter(null);
        paint.setColor(dark ? 0x4006111E : 0x20FFFFFF);
        canvas.drawRect(0, 0, w, h, paint);
        paint.setAlpha(255);
    }
}
