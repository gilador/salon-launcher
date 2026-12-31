package il.home.salon;

import static il.home.salon.All.eq;
import static il.home.salon.All.near;
import static il.home.salon.All.ok;

final class LightTest {
    private static Light at(int weather, float hour) {
        Light l = new Light();
        l.set(WorldTest.at(weather, Rules.Family.INSIDE, 14, hour, World.RISE, World.SET));
        return l;
    }

    static void run() {
        Light noon = at(World.CLEAR, 12), night = at(World.CLEAR, 22), storm = at(World.STORM, 12);
        near("no lamps at noon", 0, noon.lamp, 0);
        ok("lamps at night", night.lamp > .75f);
        ok("some lamps in a storm by day", storm.lamp > .4f && storm.lamp < .7f);
        ok("fewer lamps while the house sleeps", at(World.CLEAR, 23.5f).lamp < .65f * night.lamp);
        ok("sun crosses from right to left", at(World.CLEAR, 8).side == 0 && at(World.CLEAR, 15).side == 1);

        eq("up close at noon a colour is itself", 0xffc86432, noon.lit(0xffc86432, 0));
        eq("all the way out it is the haze", noon.haze, noon.lit(0xffc86432, 1));
        ok("darker at night", (night.lit(0xffffffff, 0) >> 16 & 255) < 140);
        eq("see-through", 0x80, noon.lit(0xffffffff, 0, .5) >>> 24);

        // windows must not turn see-through while the lamps come up
        eq("a lamp that is off changes nothing", 0xcc4a5870, Light.over(0xcc4a5870, 0x00ffc870));
        eq("a full lamp hides the glass", 0xffffc870, Light.over(0xcc4a5870, 0xffffc870));
        for (int a = 0; a < 256; a += 5) {
            int k = Light.over(0xff544864, a << 24 | 0xffc870);
            ok("solid at lamp " + a, k >>> 24 == 255 && (k >> 16 & 255) >= 0x54);
        }

        Light copy = new Light();
        copy.copy(noon);
        near("a copy is no different", 0, noon.differs(copy), 0);
        eq("a copy lights the same", noon.lit(0xff8899aa, .3), copy.lit(0xff8899aa, .3));
        ok("a minute at noon is not worth repainting", noon.differs(at(World.CLEAR, 12 + 1 / 60f)) < .03f);
        ok("dusk is, within minutes", at(World.CLEAR, 17).differs(at(World.CLEAR, 17.2f)) > .03f);
        ok("a storm is, at once", noon.differs(storm) > .12f);
        near("nothing changes through a clear night", 0, night.differs(at(World.CLEAR, 23)), .03);
    }
}
