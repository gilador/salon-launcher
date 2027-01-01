package il.home.salon;

import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Typeface;

/** Sizes, type and surfaces shared by the row and the panels. Nothing here allocates while drawing. */
final class Look {
    static final int GLASS = 0x0f1930, RAISED = 0x34456b;
    static final float GAP = .625f; // between a tile and the ring around it

    final int W, H;
    final float q; // one percent of the width
    final float tileW, tileH, corner;
    final Typeface light = Typeface.create("sans-serif-light", Typeface.NORMAL), heavy = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD);
    final Paint plain = new Paint(Paint.ANTI_ALIAS_FLAG), bold = new Paint(Paint.ANTI_ALIAS_FLAG);
    final Paint fill = new Paint(Paint.ANTI_ALIAS_FLAG), ring = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF box = new RectF();

    Look(int W, int H) {
        this.W = W;
        this.H = H;
        q = W / 100f;
        tileW = (90 - 5 * 1.6f) / 6 * q;
        tileH = tileW * 9 / 16;
        corner = .8f * q;
        plain.setTypeface(Typeface.SANS_SERIF);
        bold.setTypeface(heavy);
        ring.setStyle(Paint.Style.STROKE);
        ring.setStrokeWidth(.35f * q);
    }

    void surface(Canvas c, float l, float t, float r, float b, float round, int rgb, float a) {
        box.set(l, t, r, b);
        fill.setColor(M.alpha(rgb, a));
        c.drawRoundRect(box, round, round, fill);
    }

    /** Text centred on the line y. The paint is plain or bold; size is in percent of the width. */
    void text(Canvas c, Paint p, String s, float x, float y, float size, Paint.Align align, float a) {
        if (s == null || s.isEmpty()) return;
        p.setTextSize(size * q);
        p.setTextAlign(align);
        p.setColor(M.alpha(0xffffff, a));
        c.drawText(s, x, y - (p.ascent() + p.descent()) / 2, p);
    }

    /** The same, made smaller when it is wider than it may be. */
    void text(Canvas c, Paint p, String s, float x, float y, float size, Paint.Align align, float a, float width) {
        if (s == null || s.isEmpty()) return;
        text(c, p, s, x, y, shrink(p, s, size, width), align, a);
    }

    float shrink(Paint p, String s, float size, float width) {
        p.setTextSize(size * q);
        float w = p.measureText(s);
        return w <= width ? size : size * width / w;
    }

    /** Cuts text to a width. Allocates, so it is for when content changes. */
    String fit(Paint p, String s, float size, float width) {
        p.setTextSize(size * q);
        if (p.measureText(s) <= width) return s;
        int n = s.length();
        while (n > 1 && p.measureText(s.substring(0, n) + "…") > width) n--;
        return s.substring(0, n).trim() + "…";
    }

    /** A tile with its picture, or its name on glass until there is one. In the row (named) an icon gets its name too; the grid has captions. */
    void tile(Canvas c, App app, float x, float y, float a, boolean named) {
        if (app.shown < 1) {
            surface(c, x, y, x + tileW, y + tileH, corner, named ? GLASS : 0xffffff, (named ? .8f : .08f) * a);
            text(c, bold, app.name, x + tileW / 2, y + tileH / 2, 1.7f, Paint.Align.CENTER, a * (1 - app.shown));
        }
        if (app.art == null) return;
        c.save();
        c.translate(Math.round(x), Math.round(y)); // whole pixels keep the picture sharp
        box.set(0, 0, tileW, tileH);
        app.paint.setAlpha(Math.round(255 * a * app.shown));
        c.drawRoundRect(box, corner, corner, app.paint);
        c.restore();
        if (named && !app.banner) text(c, bold, app.name, x + tileW / 2, y + tileH * .875f, 1.25f, Paint.Align.CENTER, a * app.shown);
    }

    /** The focus ring: glides within one area, and jumps to another. */
    final class Ring {
        private float l, t, r, b, tl, tt, tr, tb;
        private int area = -1;

        void aim(int area, float l, float t, float r, float b) {
            tl = l;
            tt = t;
            tr = r;
            tb = b;
            if (area == this.area) return;
            this.area = area;
            this.l = l;
            this.t = t;
            this.r = r;
            this.b = b;
        }

        /** Next time, appear in place. */
        void lose() {
            area = -1;
        }

        void step(float dt) {
            l = ease(l, tl, dt, .07f);
            t = ease(t, tt, dt, .07f);
            r = ease(r, tr, dt, .07f);
            b = ease(b, tb, dt, .07f);
        }

        void draw(Canvas c, float dy, float a) {
            if (a <= 0) return;
            float g = GAP * q;
            box.set(l - g, t - g + dy, r + g, b + g + dy);
            ring.setColor(M.alpha(0xffffff, a));
            c.drawRoundRect(box, corner + g, corner + g, ring);
        }
    }

    /** One frame's step from v towards a target, settling exactly. */
    static float ease(float v, float to, float dt, float time) {
        float n = v + (to - v) * (1 - (float) Math.exp(-dt / time));
        return Math.abs(to - n) < .004f ? to : n;
    }
}
