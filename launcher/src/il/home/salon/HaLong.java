package il.home.salon;

/** Green limestone islands in a calm bay. Moving: junks with red sails and lanterns, mist. */
final class HaLong extends Place {
    HaLong() {
        super("halong", Cloths.VN, 297, 282, 17, box(-24, -47, 26, 3));
    }

    private static void island(Brush b, double x, double y, double by, double w, int s, double d, double sharp) {
        b.rock(x, y, by, w, s, d, c(160, 160, 152), c(74, 124, 88), 1.5, sharp, 0);
    }

    @Override void paint(Brush b) {
        double[][] far = {{36, 280, 40, 901}, {118, 262, 38, 903}, {300, 270, 36, 905}, {420, 254, 40, 907}, {560, 276, 38, 909}, {650, 290, 40, 911}, {760, 284, 34, 913}, {850, 296, 46, 915}, {960, 286, 40, 917}};
        for (double[] q : far) island(b, q[0], q[1], 328, q[2], (int) q[3], .6, .5);
        b.sea(326, c(72, 150, 146), .24);
        b.veil(320, 322, 300, 9, .6);
        double[][] mid = {{196, 196, 46, 921}, {262, 250, 34, 925}, {508, 226, 42, 929}};
        for (double[] q : mid) {
            island(b, q[0], q[1], 342, q[2], (int) q[3], .34, .44);
            b.disc(b.lit(c(50, 84, 84), .3, .5), q[0], 342.5, q[2] * 1.06, 1.6);
        }
        b.rock(372, 142, 346, 56, 937, .18, c(160, 160, 152), c(74, 124, 88), 2, .42, 6);
        island(b, 438, 232, 347, 34, 941, .18, .44);
        b.disc(b.lit(c(44, 78, 78), .2, .6), 392, 347, 88, 2);
        b.cap(b.lit(c(64, 66, 70), .18), 362, 347, 11, 12); // a cave at the waterline
        b.pole(297, 282, 17, 356);
        b.poly(b.lit(c(150, 146, 136), .16), 282, 362, 288, 350, 304, 349, 312, 362);
    }

    @Override void part(Brush b, int n) {
        int mast = b.lit(c(90, 62, 50), .06), sail = b.lit(c(206, 84, 52), .05), rib = b.lit(c(150, 50, 40), .05);
        b.poly(b.lit(c(104, 66, 48), .06), -23, -8, -20, 2, 17, 2, 25, -6, 14, -3.6, -14, -3.6, -15, -8);
        b.rect(b.lit(c(150, 96, 62), .06), -14, -9, 20, 5.6);
        for (int i = 0; i < 5; i++) b.pane(true, -12.4 + i * 3.8, -7.8, 2.2, 2.6, .12);
        for (int k = 0; k < 2; k++) {
            double m = k == 0 ? -9 : 7, h = k == 0 ? 30 : 38, w = k == 0 ? 15 : 18;
            b.seg(mast, 1.1, m, -4, m, -h - 8);
            b.begin().move(m - w * .36, -11).quad(m - w * .56, -h * .6, m - w * .2, -h - 6).line(m + w * .36, -h).quad(m + w * .86, -h * .5, m + w * .62, -11).close().fill(sail);
            for (int i = 1; i < 5; i++) b.seg(rib, .6, m - w * .46 + i * .5, -11 - i * (h - 8) / 5, m + w * .68 - i * .8, -11 - i * (h - 10) / 5);
        }
        for (int i = 0; i < 5; i++) b.lamp(-18 + i * 9, -12 + sin(i * 1.6) * 1.4, 1.5);
    }

    private static void junk(Live v, double speed, double y, double s, double from) {
        double x = v.cross(speed, from, 640);
        v.part(0, x, y, M.sin(v.t * .6 + from) * 1.4, speed < 0 ? -s : s, s, 1);
        v.shine(x, y - 9 * s, 32 * s, 0xffff9650, .42 * v.e.lamp);
    }

    @Override void live(Live v) {
        v.glints(346, 0, 1000);
        v.glitter(346, 120, 560, 50, 0xffffaa64);
        v.flush();
        v.veil(320 + M.sin(v.t * .03) * 40, 330, 240, 9, .35);
        junk(v, .5, 344, .5, 560);
        junk(v, -.7, 349, .72, 470);
        junk(v, 1, 353, 1.1, 160);
        v.birds(280, 190, 4);
    }
}
