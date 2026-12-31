package il.home.salon;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Paint;

/**
 * Many thin bending shapes (grass, stems, cypresses, laundry, rain) in ONE drawBitmapMesh call.
 *
 * Each ribbon is a stack of horizontal rows, four vertices wide: transparent, solid, solid, transparent.
 * The outer pair is a one pixel feather, which gives antialiased edges without any Path work.
 * A row collapsed to a point at either end makes the joins between ribbons zero-area.
 */
final class Ribbons {
    private final int rows, stride;
    private final float[] v;
    private final int[] c;

    Ribbons(int count, int rows) {
        this.rows = rows;
        stride = (rows + 2) * 4;
        v = new float[count * stride * 2];
        c = new int[count * stride];
    }

    /** Row r of ribbon i, centred on x, hw pixels to either side. */
    void row(int i, int r, float x, float y, float hw) {
        float in = hw > .5f ? hw - .5f : 0, out = hw + .5f;
        int o = (i * stride + (r + 1) * 4) * 2;
        v[o] = x - out;
        v[o + 1] = y;
        v[o + 2] = x - in;
        v[o + 3] = y;
        v[o + 4] = x + in;
        v[o + 5] = y;
        v[o + 6] = x + out;
        v[o + 7] = y;
        if (r == 0) point(o - 8, x, y);
        if (r == rows - 1) point(o + 8, x, y);
    }

    private void point(int o, float x, float y) {
        for (int k = 0; k < 8; k += 2) {
            v[o + k] = x;
            v[o + k + 1] = y;
        }
    }

    /** Alpha that keeps a sub-pixel ribbon's coverage right. */
    static float cover(float hw) {
        return hw >= .5f ? 1 : 2 * hw / (hw + .5f);
    }

    void colour(int i, int r, int rgb, float a) {
        int o = i * stride + (r + 1) * 4, clear = rgb & 0xffffff, solid = M.alpha(rgb, a);
        c[o] = c[o + 3] = clear;
        c[o + 1] = c[o + 2] = solid;
        if (r == 0) c[o - 4] = c[o - 3] = c[o - 2] = c[o - 1] = clear;
        if (r == rows - 1) c[o + 4] = c[o + 5] = c[o + 6] = c[o + 7] = clear;
    }

    void draw(Canvas canvas, int count, Bitmap white, Paint paint) {
        if (count > 0) canvas.drawBitmapMesh(white, 3, count * (rows + 2) - 1, v, 0, c, 0, paint);
    }
}
