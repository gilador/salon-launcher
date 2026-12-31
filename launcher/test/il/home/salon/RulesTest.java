package il.home.salon;

import static il.home.salon.All.eq;
import static il.home.salon.All.ok;
import static il.home.salon.Rules.Family.COATS;
import static il.home.salon.Rules.Family.INSIDE;
import static il.home.salon.Rules.Family.SWINGS;

final class RulesTest {
    private static final float RISE = 6.65f, SET = 16.75f;

    static void run() {
        eq("early retry", 0L, Rules.retryAfter(3));
        eq("later retry", 300000L, Rules.retryAfter(4));
        codes(World.CLEAR, 0, 1);
        codes(World.CLOUDY, 2, 3, 45, 48);
        codes(World.RAIN, 51, 53, 55, 56, 57, 61, 63, 65, 66, 67, 71, 73, 75, 77, 80, 81, 85, 86);
        codes(World.STORM, 82, 95, 96, 99);
        codes(World.CLOUDY, -1, 4, 44, 50, 68, 70, 78, 79, 83, 84, 87, 94, 100);
        eq("wind 50", World.CLEAR, Rules.condition(0, 50));
        eq("wind 51", World.STORM, Rules.condition(0, 51));
        eq("wind 51 over snow", World.STORM, Rules.condition(73, 51));

        eq("clear", "בהיר", Rules.label(0, World.CLEAR));
        eq("cloudy", "מעונן", Rules.label(45, World.CLOUDY));
        eq("rain", "גשום", Rules.label(61, World.RAIN));
        eq("storm", "סוער", Rules.label(95, World.STORM));
        for (int code : new int[] {71, 73, 75, 77, 85, 86}) {
            eq("snow " + code, "שלג", Rules.label(code, World.RAIN));
            eq("snow in a storm " + code, "סוער", Rules.label(code, World.STORM));
        }
        eq("showers are not snow", "גשום", Rules.label(80, World.RAIN));

        temp(7.4f, INSIDE);
        temp(7.5f, COATS);
        temp(8, COATS);
        temp(14.4f, COATS);
        temp(14.5f, SWINGS);
        temp(15, SWINGS);
        temp(38, SWINGS);
        temp(-3, INSIDE);
        temp(Float.NaN, INSIDE);
        eq("rain", INSIDE, Rules.family(World.RAIN, 20, 12, RISE, SET));
        eq("storm", INSIDE, Rules.family(World.STORM, 20, 12, RISE, SET));
        eq("7:59", INSIDE, Rules.family(World.CLEAR, 20, 7 + 59 / 60f, RISE, SET));
        eq("8:00", SWINGS, Rules.family(World.CLEAR, 20, 8, RISE, SET));
        eq("minute before sunset", SWINGS, Rules.family(World.CLEAR, 20, SET - 1 / 60f, RISE, SET));
        eq("sunset", INSIDE, Rules.family(World.CLEAR, 20, SET, RISE, SET));
        eq("summer evening", SWINGS, Rules.family(World.CLEAR, 28, 19, 5.6f, 19.8f));
        eq("night", INSIDE, Rules.family(World.CLEAR, 20, 2, RISE, SET));
        eq("sunrise after eight", INSIDE, Rules.family(World.CLEAR, 20, 8.1f, 8.3f, SET));

        long h = 3600000L, now = 1800000000000L;
        ok("fresh now", Rules.fresh(now, now));
        ok("fresh just under 3h", Rules.fresh(now - 3 * h + 1, now));
        ok("not fresh at 3h", !Rules.fresh(now - 3 * h, now));
        ok("not fresh when never fetched", !Rules.fresh(0, now));
        ok("not fresh from the future", !Rules.fresh(now + 1, now));
        ok("not due at once", !Rules.due(now, now));
        ok("not due just under 30min", !Rules.due(now - h / 2 + 1, now));
        ok("due at 30min", Rules.due(now - h / 2, now));
        ok("due when never fetched", Rules.due(0, now));
        ok("due when the clock went back", Rules.due(now + 1, now));
    }

    private static void codes(int want, int... codes) {
        for (int c : codes) eq("code " + c, want, Rules.condition(c, 10));
    }

    private static void temp(float t, Rules.Family want) {
        eq(t + " clear", want, Rules.family(World.CLEAR, t, 12, RISE, SET));
        eq(t + " cloudy", want, Rules.family(World.CLOUDY, t, 12, RISE, SET));
    }
}
