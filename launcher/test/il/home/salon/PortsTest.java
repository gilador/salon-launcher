package il.home.salon;

import static il.home.salon.All.eq;

import java.util.Arrays;

final class PortsTest {
    private static final String P = "com.mediatek.tvinput/.hdmi.HDMIInputService/HW";

    private static String list(String[] ids, String[] labels) {
        StringBuilder b = new StringBuilder();
        for (Ports.Port p : Ports.list(ids, labels)) b.append(p.id.substring(p.id.length() - 1)).append('=').append(p.name).append('/').append(p.note).append(' ');
        return b.toString().trim();
    }

    static void run() {
        String[] ids = {P + 4, P + 2, P + 3};
        eq("numbered in order", "2=HDMI 1/ 3=HDMI 2/ 4=HDMI 3/", list(ids, new String[] {"", null, "HDMI"}));
        eq("the TV's own numbers win", "3=HDMI 1/ 2=HDMI 2/ 4=HDMI 3/", list(ids, new String[] {"HDMI 3", "HDMI2", "hdmi-1"}));
        eq("a device name is kept", "2=HDMI 1/PlayStation 3=HDMI 2/ 4=HDMI 3/", list(ids, new String[] {"HDMI 3", "PlayStation", "HDMI 2"}));
        eq("clashing numbers are ignored", "2=HDMI 1/ 3=HDMI 2/ 4=HDMI 3/", list(ids, new String[] {"HDMI 1", "HDMI 1", "HDMI 1"}));
        eq("HW10 follows HW2", "2=HDMI 1/ 0=HDMI 2/", list(new String[] {P + 10, P + 2}, new String[] {null, null}));
        eq("ARC is a note, not a name", "2=HDMI 1/ 3=HDMI 2/ARC 4=HDMI 3/", list(ids, new String[] {"HDMI 3", "HDMI 1", "HDMI 2(ARC)"}));
        eq("none", "", list(new String[0], new String[0]));
        eq("inputs are untouched", Arrays.asList(P + 4, P + 2, P + 3), Arrays.asList(ids));
    }
}
