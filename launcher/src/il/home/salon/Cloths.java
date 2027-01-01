package il.home.salon;

import android.graphics.Bitmap;
import android.graphics.Canvas;

/** The national flags, 60 by 40 (Switzerland's is square). Live waves them. */
final class Cloths {
    static final int CH = 0, EG = 1, FR = 2, JP = 3, GR = 4, US = 5, NO = 6, IT = 7, GB = 8, IL = 9, PE = 10, IN = 11, CN = 12, TZ = 13, BR = 14, AU = 15, VN = 16, NL = 17;
    /** Pixels per unit of cloth, and the clear rim that softens the edges. */
    static final int SCALE = 2, RIM = 2;
    private static final int WHITE = 0xfffafaf8;

    private final Brush b;

    private Cloths(Brush b) {
        this.b = b;
    }

    static int width(int id) {
        return id == CH ? 40 : 60;
    }

    interface Pattern {
        void paint(Brush b, Cloths cloths);
    }

    static Bitmap bake(final int id, Light e) {
        return bake(width(id), e, new Pattern() {
            @Override public void paint(Brush b, Cloths cloths) {
                cloths.paint(id);
            }
        });
    }

    static Bitmap bake(int width, Light e, Pattern pattern) {
        int w = width * SCALE, h = 40 * SCALE;
        Bitmap m = Bitmap.createBitmap(w + 2 * RIM, h + 2 * RIM, Bitmap.Config.ARGB_8888);
        Canvas c = new Canvas(m);
        c.clipRect(RIM, RIM, RIM + w, RIM + h);
        c.translate(RIM, RIM);
        c.scale(SCALE, SCALE);
        Brush b = new Brush(c, e, 0);
        pattern.paint(b, new Cloths(b));
        return m;
    }

    /** Lit from below after dark, so the colours still read. */
    int k(int v) {
        int lamp = M.rgb((int) ((v >> 16 & 255) * .95f), (int) ((v >> 8 & 255) * .88f), (int) ((v & 255) * .8f));
        return M.mix(b.lit(v, .05), lamp, .66f * M.sm(b.e.night * 1.3f) * b.e.lamp);
    }

    private void bar(int v, double x, double y, double w, double h) {
        b.rect(k(v), x, y, w, h);
    }

    private void star(int v, double x, double y, double r) {
        b.begin();
        for (int i = 0; i < 10; i++) {
            double a = -Math.PI / 2 + i * Math.PI / 5, q = i % 2 == 1 ? r * .4 : r;
            b.line(x + Math.cos(a) * q, y + Math.sin(a) * q);
        }
        b.close().fill(k(v));
    }

    private void bars(int v0, int v1, int v2) {
        bar(v0, 0, 0, 60, 13.4);
        bar(v1, 0, 13.3, 60, 13.4);
        bar(v2, 0, 26.6, 60, 13.4);
    }

    private void posts(int v0, int v1, int v2) {
        bar(v0, 0, 0, 20.1, 40);
        bar(v1, 20, 0, 20.1, 40);
        bar(v2, 40, 0, 20, 40);
    }

    private void slash(int v, double w, double x0, double y0, double x1, double y1) {
        double l = Math.hypot(x1 - x0, y1 - y0), dx = (x1 - x0) / l, dy = (y1 - y0) / l, nx = -dy * w / 2, ny = dx * w / 2;
        b.poly(k(v), x0 + nx, y0 + ny, x1 + nx, y1 + ny, x1 - nx, y1 - ny, x0 - nx, y0 - ny);
    }

    private void jack(double s) {
        int red = 0xffc8162e;
        b.c.save();
        b.c.scale((float) s, (float) s);
        b.c.clipRect(0, 0, 60, 40);
        bar(0xff16286a, 0, 0, 60, 40);
        slash(WHITE, 8, -6, -4, 66, 44);
        slash(WHITE, 8, 66, -4, -6, 44);
        slash(red, 2.7, 0, 1.6, 30, 21.6);
        slash(red, 2.7, 30, 18.4, 60, 38.4);
        slash(red, 2.7, 60, 1.6, 30, 21.6);
        slash(red, 2.7, 30, 18.4, 0, 38.4);
        bar(WHITE, 23.3, 0, 13.4, 40);
        bar(WHITE, 0, 13.3, 60, 13.4);
        bar(red, 26, 0, 8, 40);
        bar(red, 0, 16, 60, 8);
        b.c.restore();
    }

    private void paint(int id) {
        switch (id) {
            case CH:
                bar(0xffd6242c, 0, 0, 40, 40);
                bar(WHITE, 16.5, 8, 7, 24);
                bar(WHITE, 8, 16.5, 24, 7);
                break;
            case EG:
                bars(0xffce202c, WHITE, 0xff1c1a1e);
                int gold = 0xffc69830;
                b.disc(k(gold), 30, 20, 2.2, 4.2);
                b.disc(k(gold), 30.6, 15.4, 1.6);
                for (int d = -1; d <= 1; d += 2) b.poly(k(gold), 30 + d * 1.4, 16.6, 30 + d * 5.4, 15.4, 30 + d * 5, 23, 30 + d * 1.6, 21.4);
                bar(gold, 26, 24, 8, 1.5);
                break;
            case FR:
                posts(0xff264296, WHITE, 0xffd63036);
                break;
            case JP:
                bar(WHITE, 0, 0, 60, 40);
                b.disc(k(0xffc81634), 30, 20, 12);
                break;
            case GR:
                for (int i = 0; i < 9; i++) bar(i % 2 == 1 ? WHITE : 0xff185cb0, 0, i * 40 / 9.0, 60, 4.5);
                bar(0xff185cb0, 0, 0, 22.2, 22.2);
                bar(WHITE, 8.9, 0, 4.5, 22.2);
                bar(WHITE, 0, 8.9, 22.2, 4.5);
                break;
            case US:
                for (int i = 0; i < 13; i++) bar(i % 2 == 1 ? WHITE : 0xffbe2234, 0, i * 40 / 13.0, 60, 3.2);
                bar(0xff2c3670, 0, 0, 26, 21.6);
                for (int j = 0; j < 9; j++) for (int i = 0; i < (j % 2 == 1 ? 5 : 6); i++) star(WHITE, 2.4 + i * 4.2 + (j % 2 == 1 ? 2.1 : 0), 2.4 + j * 2.1, 1.05);
                break;
            case NO:
                bar(0xffba0c2f, 0, 0, 60, 40);
                bar(WHITE, 16.4, 0, 10.9, 40);
                bar(WHITE, 0, 15, 60, 10);
                bar(0xff00205b, 19.1, 0, 5.5, 40);
                bar(0xff00205b, 0, 17.5, 60, 5);
                break;
            case IT:
                posts(0xff008c45, WHITE, 0xffcd212a);
                break;
            case GB:
                jack(1);
                break;
            case IL:
                bar(0xfffcfcfa, 0, 0, 60, 40);
                bar(0xff0038b8, 0, 4.6, 60, 6);
                bar(0xff0038b8, 0, 29.4, 60, 6);
                for (int s = -1; s <= 1; s += 2) {
                    b.begin();
                    for (int i = 0; i < 3; i++) {
                        double a = s * Math.PI / 2 + i * Math.PI * 2 / 3;
                        b.line(30 + Math.cos(a) * 7.4, 20 + Math.sin(a) * 7.4);
                    }
                    b.close().stroke(k(0xff0038b8), 1.5);
                }
                break;
            case PE:
                posts(0xffc8102e, WHITE, 0xffc8102e);
                break;
            case IN:
                bars(0xffff9933, WHITE, 0xff138808);
                int navy = k(0xff000080);
                b.ring(navy, 1, 30, 20, 5);
                for (int i = 0; i < 12; i++) b.seg(navy, .4, 30, 20, 30 + Math.cos(i * Math.PI / 6) * 5, 20 + Math.sin(i * Math.PI / 6) * 5);
                break;
            case CN:
                bar(0xffde2910, 0, 0, 60, 40);
                star(0xffffde00, 10, 10, 6);
                star(0xffffde00, 20, 4, 2.2);
                star(0xffffde00, 24, 8, 2.2);
                star(0xffffde00, 24, 14, 2.2);
                star(0xffffde00, 20, 18, 2.2);
                break;
            case TZ:
                bar(0xff1eb53a, 0, 0, 60, 40);
                b.poly(k(0xff00a3dd), 60, 0, 60, 40, 0, 40);
                b.poly(k(0xfffcd116), 0, 40, 0, 27, 41, 0, 60, 0, 60, 13, 19, 40);
                b.poly(k(0xff141416), 0, 40, 0, 31, 47, 0, 60, 0, 60, 9, 13, 40);
                break;
            case BR:
                bar(0xff009739, 0, 0, 60, 40);
                b.poly(k(0xfffedd00), 5, 20, 30, 4, 55, 20, 30, 36);
                b.disc(k(0xff012169), 30, 20, 8.4);
                b.begin().arc(27, 34, 15.4, 15.4, -1.98, -.86).stroke(k(WHITE), 1.5);
                break;
            case AU:
                bar(0xff00008b, 0, 0, 60, 40);
                jack(.5);
                star(WHITE, 15, 30, 5);
                star(WHITE, 45, 33.4, 2.9);
                star(WHITE, 38, 18, 2.9);
                star(WHITE, 45, 7, 2.9);
                star(WHITE, 52, 15, 2.9);
                star(WHITE, 48.4, 21.8, 1.6);
                break;
            case VN:
                bar(0xffda251d, 0, 0, 60, 40);
                star(0xffffff00, 30, 20.6, 12);
                break;
            default:
                bars(0xffae1c28, WHITE, 0xff21468b);
        }
    }
}
