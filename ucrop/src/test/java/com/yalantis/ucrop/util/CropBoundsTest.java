package com.yalantis.ucrop.util;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import org.junit.Test;

/**
 * The crop rectangle BitmapCropTask hands to Bitmap.createBitmap must lie inside the bitmap.
 * Bitmap.createBitmap throws "x + width must be <= bitmap.width()" otherwise (InPlan
 * Crashlytics d8ec7ff7, both axes, every crop entry point).
 */
public class CropBoundsTest {

    /** createBitmap's own checks, so the test fails the way the app did. */
    private static void assertCreatableFrom(CropBounds b, int bitmapWidth, int bitmapHeight) {
        assertTrue("x must be >= 0", b.x >= 0);
        assertTrue("y must be >= 0", b.y >= 0);
        assertTrue("width must be > 0", b.width > 0);
        assertTrue("height must be > 0", b.height > 0);
        assertTrue("x + width must be <= bitmap.width()", b.x + b.width <= bitmapWidth);
        assertTrue("y + height must be <= bitmap.height()", b.y + b.height <= bitmapHeight);
    }

    @Test
    public void cropAtRightEdgeWithHalfPixelsFitsTheBitmap() {
        // 200.5 + 879.5 = 1080: rounding each gives 201 + 880 = 1081.
        CropBounds b = CropBounds.fit(200.5f, 0f, 879.5f, 1080f, 1080, 1350);
        assertCreatableFrom(b, 1080, 1350);
        assertEquals(201, b.x);
        assertEquals(879, b.width);
    }

    @Test
    public void cropAtBottomEdgeWithHalfPixelsFitsTheBitmap() {
        CropBounds b = CropBounds.fit(0f, 300.5f, 1080f, 1049.5f, 1080, 1350);
        assertCreatableFrom(b, 1080, 1350);
        assertEquals(301, b.y);
        assertEquals(1049, b.height);
    }

    @Test
    public void cropJustLeftOfTheImageIsMovedInside() {
        CropBounds b = CropBounds.fit(-0.6f, 0f, 1080.4f, 1080f, 1080, 1080);
        assertCreatableFrom(b, 1080, 1080);
        assertEquals(0, b.x);
        assertEquals(1079, b.width);
    }

    @Test
    public void cropInsideTheBitmapIsUnchanged() {
        CropBounds b = CropBounds.fit(10.2f, 20.7f, 500.4f, 600.6f, 1080, 1350);
        assertEquals(10, b.x);
        assertEquals(21, b.y);
        assertEquals(500, b.width);
        assertEquals(601, b.height);
    }

    @Test
    public void largeMismatchStillFailsAndSaysWhy() {
        try {
            CropBounds.fit(0f, 0f, 1200f, 1080f, 1080, 1080);
            fail("a crop 120 px wider than the bitmap must not be trimmed silently");
        } catch (IllegalArgumentException e) {
            assertTrue(e.getMessage(), e.getMessage().contains("bitmap 1080x1080"));
            assertTrue(e.getMessage(), e.getMessage().contains("w=1200"));
        }
    }
}
