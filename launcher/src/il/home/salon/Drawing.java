package il.home.salon;

import android.graphics.Bitmap;
import android.util.Log;

/** A place drawn from a file. Whatever the file says, this draws within the picture and never throws. */
final class Drawing extends Place {
    private final Sheet.Plan plan;
    /** Painting happens on a worker, moving on the main thread. */
    private final Machine still = new Machine(), moving = new Machine();
    private boolean broken;

    Drawing(Sheet sheet, Sheet.Plan plan) {
        super(sheet.key, java.util.Arrays.asList(Sheet.COUNTRIES).indexOf(plan.country), plan.flagX, plan.flagY, plan.flagH, plan.boxes);
        this.plan = plan;
    }

    // ---- the still picture

    private void still(Machine.Block block, final Brush b, final Cloths dye) {
        still.light = b.e;
        still.wind = b.wind;
        still.run(block, new Machine.Pen() {
            @Override public void draw(Op op, double[] a, int n) {
                Drawing.draw(b, dye, op, a, n);
            }
        });
    }

    @Override void paint(Brush b) {
        still(plan.still, b, null);
    }

    @Override void part(Brush b, int i) {
        still(plan.parts[i], b, null);
    }

    @Override Bitmap cloth(Light e) {
        if (plan.cloth == null) return super.cloth(e);
        return Cloths.bake(60, e, new Cloths.Pattern() {
            @Override public void paint(Brush b, Cloths cloths) {
                still(plan.cloth, b, cloths);
            }
        });
    }

    /** A place on the canvas, or a size that may be 0. */
    private static double p(double v) {
        return Math.max(-3000, Math.min(3000, v));
    }

    /** A radius: Android refuses 0 for some shapes. */
    private static double r(double v) {
        return Math.max(.01, Math.min(2000, v));
    }

    private static double one(double v) {
        return Math.max(0, Math.min(1, v));
    }

    private static int whole(double v, int most) {
        return (int) Math.max(0, Math.min(most, v));
    }

    private static void draw(Brush b, Cloths dye, Op op, double[] a, int n) {
        int k = n == 0 ? 0 : Machine.colour(a[0]);
        if (dye != null) k = dye.k(k);
        switch (op) {
            case RECT: b.rect(k, p(a[1]), p(a[2]), p(a[3]), p(a[4])); break;
            case DISC: b.disc(k, p(a[1]), p(a[2]), r(a[3]), r(a[n - 1])); break;
            case RING: b.ring(k, r(a[1]), p(a[2]), p(a[3]), r(a[4])); break;
            case SEG:
            case POLY: {
                int from = op == Op.SEG ? 2 : 1;
                b.begin();
                for (int i = from; i < n; i += 2) b.line(p(a[i]), p(a[i + 1]));
                if (op == Op.SEG) b.stroke(k, r(a[1]));
                else b.close().fill(k);
                break;
            }
            case STAR: {
                b.begin();
                for (int i = 0; i < 10; i++) {
                    double q = -PI / 2 + i * PI / 5, s = i % 2 == 1 ? r(a[3]) * .4 : r(a[3]);
                    b.line(p(a[1]) + cos(q) * s, p(a[2]) + sin(q) * s);
                }
                b.close().fill(k);
                break;
            }
            case CAP: b.cap(k, p(a[1]), p(a[2]), r(a[3]), r(a[4])); break;
            case DOOR: b.door(k, p(a[1]), p(a[2]), r(a[3]), p(a[4])); break;
            case TWO: b.two(k, p(a[1]), p(a[2]), p(a[3]), p(a[4]), a[5], n > 6 ? one(a[6]) : .5); break;
            case ONION: b.onion(p(a[0]), p(a[1]), r(a[2]), r(a[3]), Machine.colour(a[4]), a[5]); break;
            case DOME: b.dome(p(a[0]), p(a[1]), r(a[2]), r(a[3]), Machine.colour(a[4]), a[5]); break;
            case GROUND: b.ground(k, p(a[1]), p(a[2]), a[3], n > 4 ? p(a[4]) : 0, n > 4 ? p(a[5]) : 1000); break;
            case PINE: b.pine(p(a[0]), p(a[1]), r(a[2]), Machine.colour(a[3])); break;
            case PANE: b.pane(a[0] != 0, p(a[1]), p(a[2]), p(a[3]), p(a[4]), a[5]); break;
            case SHINE: b.shine(p(a[0]), p(a[1]), r(a[2]), Machine.colour(a[3]), a[4]); break;
            case FILL: b.fill(k); break;
            case HOLES: b.fillHoles(k); break;
            case STROKE: b.stroke(k, r(a[1])); break;
            case SEA: b.sea(p(a[0]), Machine.colour(a[1]), a[2]); break;
            case POLE: b.pole(p(a[0]), p(a[1]), r(a[2]), p(a[3])); break;
            case LAMP: b.lamp(p(a[0]), p(a[1]), r(a[2])); break;
            case VEIL: b.veil(p(a[0]), p(a[1]), r(a[2]), r(a[3]), a[4]); break;
            case PEAK: {
                boolean all = n > 9;
                b.peak(p(a[0]), p(a[1]), p(a[2]), p(a[3]), p(a[4]), whole(a[5], 9999), a[6], Math.min(1, a[7]), Math.max(0, Math.min(5, a[8])),
                        all ? Math.max(.1, Math.min(5, a[9])) : 1, all ? one(a[10]) : .18, all ? 1 + whole(a[11], 40) : 9, all ? Machine.colour(a[12]) : Brush.ROCK);
                break;
            }
            case ROCK:
                b.rock(p(a[0]), p(a[1]), p(a[2]), r(a[3]), whole(a[4], 9999), a[5], Machine.colour(a[6]), Machine.colour(a[7]), Math.max(0, Math.min(3, a[8])), Math.max(.05, Math.min(5, a[9])), p(a[10]));
                break;
            case PATH: b.begin(); break;
            case MOVE: b.move(p(a[0]), p(a[1])); break;
            case LINE: b.line(p(a[0]), p(a[1])); break;
            case QUAD: b.quad(p(a[0]), p(a[1]), p(a[2]), p(a[3])); break;
            case CUBIC: b.cubic(p(a[0]), p(a[1]), p(a[2]), p(a[3]), p(a[4]), p(a[5])); break;
            case ARC: b.arc(p(a[0]), p(a[1]), r(a[2]), r(a[3]), p(a[4]), p(a[5])); break;
            case CLOSE: b.close(); break;
            case FADE: b.fade(p(a[0]), p(a[1]), p(a[2]), p(a[3]) + .01, new int[] {Machine.colour(a[4]), Machine.colour(a[5])}, null); break;
            case ERASE: b.erase(); break;
            case INSIDE: b.clip(); break;
            case WINDOW:
                b.c.save();
                b.c.clipRect((float) p(a[0]), (float) p(a[1]), (float) p(a[2]), (float) p(a[3]));
                break;
            case PUSH: b.push(p(a[0]), p(a[1]), a[2] % 360, size(a[3]), size(a[4])); break;
            case POP: b.pop(); break;
            default: break;
        }
    }

    private static double size(double v) {
        return Math.max(-50, Math.min(50, v));
    }

    // ---- what moves

    private Live v;
    private final Machine.Pen mover = new Machine.Pen() {
        @Override public void draw(Op op, double[] a, int n) {
            move(v, op, a, n);
        }
    };

    private void move(Machine.Block block, Live v) {
        if (broken || block == Machine.Block.EMPTY) return;
        this.v = v;
        moving.light = v.e;
        moving.wind = v.s.wind;
        moving.t = v.t;
        moving.air = v.air;
        moving.drift = v.drift;
        int depth = v.depth();
        try {
            moving.run(block, mover);
        } catch (RuntimeException e) { // a view that stands still is better than no home screen
            Log.w("Salon", "drawing " + key + ": " + e);
            broken = true;
        }
        v.back(depth);
    }

    @Override void behind(Live v) {
        move(plan.behind, v);
    }

    @Override void live(Live v) {
        move(plan.moving, v);
    }

    @Override float flagAlpha(Light e) {
        moving.light = e;
        return M.cl((float) moving.run(plan.flagAlpha, null));
    }

    private static void move(Live v, Op op, double[] a, int n) {
        int k = n == 0 ? 0 : Machine.colour(a[0]);
        if (op != Op.SPARK && op != Op.GLINTS && op != Op.GLITTER) v.flush(); // what comes later lies on top of the glints
        switch (op) {
            case RECT: v.rect(k, p(a[1]), p(a[2]), p(a[3]), p(a[4])); break;
            case DISC: v.disc(k, p(a[1]), p(a[2]), r(a[3]), r(a[n - 1])); break;
            case SEG: for (int i = 2; i + 3 < n; i += 2) v.seg(k, r(a[1]), p(a[i]), p(a[i + 1]), p(a[i + 2]), p(a[i + 3])); break;
            case SHINE: v.shine(p(a[0]), p(a[1]), r(a[2]), Machine.colour(a[3]), a[4]); break;
            case VEIL: v.veil(p(a[0]), p(a[1]), r(a[2]), r(a[3]), a[4]); break;
            case PART:
                if (n > 3) v.part(k, p(a[1]), p(a[2]), a[3] % 360, size(a[4]), size(a[5]), a[6]);
                else v.part(k, p(a[1]), p(a[2]));
                break;
            case SPARK: v.spark(k, a[1], p(a[2]), p(a[3]), r(a[4]), r(a[5])); break;
            case GLINTS: v.glints(p(a[0]), p(a[1]), p(a[2])); break;
            case GLITTER: v.glitter(p(a[0]), p(a[1]), p(a[2]), whole(a[3], 80), Machine.colour(a[4])); break;
            case BIRDS: v.birds(p(a[0]), p(a[1]), whole(a[2], 8)); break;
            case BEAM: v.beam(p(a[0]), p(a[1]), p(a[2]), p(a[3]), p(a[4]), p(a[5]), Machine.colour(a[6]), a[7]); break;
            case WINDOW: v.clip(p(a[0]), p(a[1]), p(a[2]), p(a[3])); break;
            case PUSH: v.push(p(a[0]), p(a[1]), a[2] % 360, size(a[3]), size(a[4])); break;
            case POP: v.pop(); break;
            default: break;
        }
    }
}
