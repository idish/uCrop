package com.yalantis.ucrop.util;

import java.util.Locale;

/**
 * The pixel rectangle {@link com.yalantis.ucrop.task.BitmapCropTask} cuts out of the bitmap.
 * <p/>
 * The crop rectangle is known in float view coordinates. Its offset and its size are each
 * rounded to whole pixels, so at the image's right or bottom edge the two can add up to a pixel
 * more than the bitmap has (offset 200.5 + width 879.5 = 1080 becomes 201 + 880 = 1081), and
 * {@code Bitmap.createBitmap} then throws "x + width must be <= bitmap.width()". The same edge
 * snapping that wraps the image to the crop bounds puts the crop rectangle exactly there.
 * <p/>
 * {@link #fit} trims such an overshoot, up to the same tolerance {@code shouldCrop} uses for
 * matrix rounding (one pixel plus one per 1000). A larger mismatch is a real disagreement between
 * the crop state and the bitmap: it throws with the numbers, so the failure says what happened.
 */
public final class CropBounds {

    public final int x;
    public final int y;
    public final int width;
    public final int height;

    private CropBounds(int x, int y, int width, int height) {
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
    }

    /**
     * @param offsetX      crop left edge in bitmap pixels (float, before rounding)
     * @param offsetY      crop top edge in bitmap pixels
     * @param width        crop width in bitmap pixels
     * @param height       crop height in bitmap pixels
     * @param bitmapWidth  width of the bitmap the crop is cut from
     * @param bitmapHeight height of the bitmap the crop is cut from
     */
    public static CropBounds fit(float offsetX, float offsetY, float width, float height,
                                 int bitmapWidth, int bitmapHeight) {
        int x = Math.round(offsetX);
        int y = Math.round(offsetY);
        int w = Math.round(width);
        int h = Math.round(height);
        int tolerance = 1 + Math.round(Math.max(w, h) / 1000f);

        int[] xw = fitAxis(x, w, bitmapWidth, tolerance);
        int[] yh = fitAxis(y, h, bitmapHeight, tolerance);
        if (xw == null || yh == null) {
            throw new IllegalArgumentException(String.format(Locale.US,
                    "Crop rect doesn't fit the bitmap: x=%d y=%d w=%d h=%d (unrounded %.2f %.2f %.2f %.2f), bitmap %dx%d",
                    x, y, w, h, offsetX, offsetY, width, height, bitmapWidth, bitmapHeight));
        }
        return new CropBounds(xw[0], yh[0], xw[1], yh[1]);
    }

    /** Returns {offset, size} inside [0, limit], or null when it is off by more than the tolerance. */
    private static int[] fitAxis(int offset, int size, int limit, int tolerance) {
        if (offset < 0) {
            if (-offset > tolerance) return null;
            size += offset;
            offset = 0;
        }
        int overshoot = offset + size - limit;
        if (overshoot > 0) {
            if (overshoot > tolerance) return null;
            size -= overshoot;
        }
        if (size <= 0) return null;
        return new int[]{offset, size};
    }
}
