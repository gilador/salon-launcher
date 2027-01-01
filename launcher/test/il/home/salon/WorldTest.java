package il.home.salon;

import static il.home.salon.All.eq;
import static il.home.salon.All.near;
import static il.home.salon.All.ok;
import static il.home.salon.Rules.Family.COATS;
import static il.home.salon.Rules.Family.INSIDE;
import static il.home.salon.Rules.Family.SWINGS;

import java.util.Arrays;

final class WorldTest {
    // printed by the spike's own World at hours 6.65 and 16.75, for clear, cloudy, rain and storm
    private static final int[][] AT_RISE = {
        {0xff335689, 0xffba878a, 0xffedb98b, 0xff89728e, 0xff585472, 0xff2b2f47},
        {0xff516a8d, 0xffa2878e, 0xffc5a78e, 0xff857890, 0xff5f5e79, 0xff363b52},
        {0xff4a5e78, 0xff786f78, 0xff93857a, 0xff706a7f, 0xff575971, 0xff353b50},
        {0xff374558, 0xff4d4d58, 0xff645f5e, 0xff565466, 0xff4b4c63, 0xff2f3549}};
    private static final int[][] AT_SET = {
        {0xff33437a, 0xffb76869, 0xfff19f60, 0xff845779, 0xff513d5f, 0xff29233f},
        {0xff4c5980, 0xff9b7075, 0xffc3926e, 0xff7f627e, 0xff584967, 0xff332f49},
        {0xff45526d, 0xff725f68, 0xff917664, 0xff6a5870, 0xff504762, 0xff323048},
        {0xff343e52, 0xff49444f, 0xff62554f, 0xff52475b, 0xff453d56, 0xff2c2b42}};
    private static final float[][] DAYS = {{6.65f, 16.75f}, {5.55f, 19.8f}, {6.2f, 18.1f}};

    static World at(int condition, Rules.Family family, float temp, float hour, float rise, float set) {
        World w = new World();
        w.set(condition, family, temp, rise, set);
        w.settle(hour);
        return w;
    }

    private static World noon(int condition, Rules.Family family, float temp) {
        return at(condition, family, temp, 12, 6.65f, 16.75f);
    }

    private static void lamps(String what, int condition, float hour, float light, float tv, float nightlight) {
        World w = at(condition, INSIDE, 12, hour, 6.65f, 16.75f);
        eq(what + " lamps", light, w.light);
        eq(what + " television", tv, w.tv);
        eq(what + " nightlight", nightlight, w.nightlight);
    }

    static void run() {
        for (float[] d : DAYS) {
            for (int c = 0; c < 4; c++) {
                ok("sunrise palette " + d[0] + "/" + c, Arrays.equals(AT_RISE[c], at(c, INSIDE, 12, d[0], d[0], d[1]).p));
                ok("sunset palette " + d[1] + "/" + c, Arrays.equals(AT_SET[c], at(c, INSIDE, 12, d[1], d[0], d[1]).p));
            }
            float before = -1;
            boolean rising = true;
            for (float h = 0; h < 24; h += .05f) {
                float s = at(World.CLEAR, INSIDE, 12, h, d[0], d[1]).sun;
                rising &= s >= before;
                before = s;
            }
            ok("the scene's day only moves forward, " + d[0], rising);
            ok("no jump at midnight, " + d[0], Arrays.equals(at(0, INSIDE, 12, 0, d[0], d[1]).p, at(0, INSIDE, 12, 23.999f, d[0], d[1]).p));
        }
        for (float h = 0; h < 24; h += 1.5f) near("a December day is untouched at " + h, h, at(0, INSIDE, 12, h, 6.65f, 16.75f).sun, .001);
        ok("19:00 is still day in midsummer", at(0, SWINGS, 28, 19, 5.55f, 19.8f).night < .05f);
        ok("19:00 is night in December", at(0, INSIDE, 12, 19, 6.65f, 16.75f).night > .6f);

        eq("clear and mild: swings", 1f, noon(World.CLEAR, SWINGS, 20).out);
        eq("clear and mild: butterflies", 1f, noon(World.CLEAR, SWINGS, 20).flies);
        eq("cloudy and mild: swings", 1f, noon(World.CLOUDY, SWINGS, 20).out);
        eq("cloudy and mild: no butterflies", 0f, noon(World.CLOUDY, SWINGS, 20).flies);
        eq("clear and cool: ball", 1f, noon(World.CLEAR, COATS, 11).play);
        eq("clear and cool: no swings", 0f, noon(World.CLEAR, COATS, 11).out);
        eq("clear and cool: no butterflies", 0f, noon(World.CLEAR, COATS, 11).flies);
        eq("clear and cold: nobody", 0f, noon(World.CLEAR, INSIDE, 4).play + noon(World.CLEAR, INSIDE, 4).out);

        eq("no fire on a mild day", 0f, noon(World.CLEAR, SWINGS, 20).smoke);
        eq("fire when cool", 1f, noon(World.CLEAR, COATS, 11).smoke);
        eq("fire in warm rain", 1f, noon(World.RAIN, INSIDE, 20).smoke);
        eq("fire when the temperature is unknown", 1f, noon(World.CLEAR, INSIDE, Float.NaN).smoke);
        eq("fire after dark in summer", 1f, at(World.CLEAR, INSIDE, 28, 21.5f, 5.55f, 19.8f).smoke);
        eq("no fire on a summer morning before eight", 0f, at(World.CLEAR, INSIDE, 25, 7.5f, 5.55f, 19.8f).smoke);
        float minute = 1 / 60f;
        for (int c = 0; c < 4; c++) {
            lamps("20:59, " + c, c, 21 - minute, 1, 0, 0);
            lamps("21:00, " + c, c, 21, 0, 1, 0);
            lamps("22:59, " + c, c, 23 - minute, 0, 1, 0);
            lamps("23:00, " + c, c, 23, 0, 0, 1);
            lamps("midnight, " + c, c, 0, 0, 0, 1);
            lamps("5:17, " + c, c, 5.28f, 0, 0, 1);
            lamps("5:18, " + c, c, 5.3f, 1, 0, 0);
        }
        eq("television on a summer evening", 1f, at(World.CLEAR, INSIDE, 28, 21, 5.55f, 19.8f).tv);
        for (double t = 0; t < 120; t += .1) ok("television never goes black or glares", World.flicker(t) >= .5f && World.flicker(t) <= 1);

        World w = noon(World.CLEAR, SWINGS, 20);
        w.set(World.STORM, INSIDE, 9, 6.65f, 16.75f);
        w.step(.033f);
        ok("weather eases in", w.out > .9f && w.storm < .1f);
        for (int i = 0; i < 1200; i++) w.step(.033f);
        ok("and gets there", w.out < .01f && w.storm > .99f && w.smoke > .99f);
        w = at(0, INSIDE, 12, 23.98f, 6.65f, 16.75f);
        w.hourTarget = .02f;
        for (int i = 0; i < 300; i++) w.step(.033f);
        near("midnight passes the short way", .02, w.hour, .001);
    }
}
