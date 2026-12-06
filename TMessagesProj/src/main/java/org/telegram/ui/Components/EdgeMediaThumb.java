package org.telegram.ui.Components;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.view.View;

import org.telegram.messenger.AndroidUtilities;
import org.telegram.messenger.FileLog;
import org.telegram.messenger.Utilities;
import org.telegram.ui.ActionBar.Theme;

import java.io.File;

/** Small rounded preview of the media kept from a deleted message. */
public class EdgeMediaThumb extends View {

    private final Paint bitmapPaint = new Paint(Paint.FILTER_BITMAP_FLAG | Paint.ANTI_ALIAS_FLAG);
    private final Paint placeholderPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint iconPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF rect = new RectF();
    private final Path path = new Path();

    private Bitmap bitmap;
    private boolean loading;
    private int type;
    private String filePath;
    private int radius;

    public EdgeMediaThumb(Context context) {
        super(context);
        radius = AndroidUtilities.dp(10);
    }

    public void setMedia(String filePath, int mediaType) {
        if (filePath != null && filePath.equals(this.filePath) && mediaType == type) {
            return;
        }
        this.filePath = filePath;
        type = mediaType;
        bitmap = null;
        if (filePath == null) {
            invalidate();
            return;
        }
        load();
    }

    private void load() {
        if (loading || filePath == null) {
            return;
        }
        loading = true;
        final String target = filePath;
        Utilities.globalQueue.postRunnable(() -> {
            Bitmap decoded = null;
            try {
                final BitmapFactory.Options options = new BitmapFactory.Options();
                options.inJustDecodeBounds = true;
                BitmapFactory.decodeFile(target, options);
                int sample = 1;
                final int max = Math.max(options.outWidth, options.outHeight);
                while (max / sample > 256) {
                    sample *= 2;
                }
                options.inJustDecodeBounds = false;
                options.inSampleSize = sample;
                decoded = BitmapFactory.decodeFile(target, options);
            } catch (Throwable e) {
                FileLog.e(e);
            }
            final Bitmap result = decoded;
            AndroidUtilities.runOnUIThread(() -> {
                loading = false;
                if (target.equals(filePath)) {
                    bitmap = result;
                    invalidate();
                }
            });
        });
    }

    @Override
    protected void onDraw(Canvas canvas) {
        final int w = getWidth();
        final int h = getHeight();
        rect.set(0, 0, w, h);
        path.reset();
        path.addRoundRect(rect, radius, radius, Path.Direction.CW);

        if (bitmap != null) {
            canvas.save();
            canvas.clipPath(path);
            final float scale = Math.max(w / (float) bitmap.getWidth(), h / (float) bitmap.getHeight());
            final float dw = bitmap.getWidth() * scale;
            final float dh = bitmap.getHeight() * scale;
            final float left = (w - dw) / 2f;
            final float top = (h - dh) / 2f;
            canvas.drawBitmap(bitmap, null, new RectF(left, top, left + dw, top + dh), bitmapPaint);
            canvas.restore();
        } else {
            placeholderPaint.setColor(Theme.getColor(Theme.key_windowBackgroundGray));
            canvas.drawPath(path, placeholderPaint);
        }

        if (type == 2) {
            // play mark for videos
            final float cx = w / 2f;
            final float cy = h / 2f;
            iconPaint.setColor(0xCC000000);
            canvas.drawCircle(cx, cy, AndroidUtilities.dp(11), iconPaint);
            iconPaint.setColor(0xFFFFFFFF);
            final Path triangle = new Path();
            triangle.moveTo(cx - AndroidUtilities.dp(3), cy - AndroidUtilities.dp(5));
            triangle.lineTo(cx + AndroidUtilities.dp(5), cy);
            triangle.lineTo(cx - AndroidUtilities.dp(3), cy + AndroidUtilities.dp(5));
            triangle.close();
            canvas.drawPath(triangle, iconPaint);
        } else if (type == 3) {
            iconPaint.setColor(0xCC000000);
            canvas.drawCircle(w / 2f, h / 2f, AndroidUtilities.dp(11), iconPaint);
            iconPaint.setColor(0xFFFFFFFF);
            final float left = w / 2f - AndroidUtilities.dp(5);
            final float top = h / 2f - AndroidUtilities.dp(6);
            rect.set(left, top, left + AndroidUtilities.dp(10), top + AndroidUtilities.dp(12));
            canvas.drawRoundRect(rect, AndroidUtilities.dp(2), AndroidUtilities.dp(2), iconPaint);
        }
    }
}