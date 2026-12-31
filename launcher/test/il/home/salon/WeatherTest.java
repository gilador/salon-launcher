package il.home.salon;

import static il.home.salon.All.eq;
import static il.home.salon.All.near;
import static il.home.salon.All.ok;

final class WeatherTest {
    // a real reply for the centre of Tel Aviv
    static final String REAL = "{\"latitude\":32.09859,\"longitude\":34.83018,\"generationtime_ms\":16.314,\"utc_offset_seconds\":7200,"
            + "\"timezone\":\"Asia/Jerusalem\",\"timezone_abbreviation\":\"GMT+2\",\"elevation\":16.0,\"current_units\":{\"time\":\"iso8601\","
            + "\"interval\":\"seconds\",\"temperature_2m\":\"\u00b0C\",\"weather_code\":\"wmo code\",\"wind_speed_10m\":\"km/h\"},"
            + "\"current\":{\"time\":\"2026-12-31T08:45\",\"interval\":900,\"temperature_2m\":13.2,\"weather_code\":2,\"wind_speed_10m\":7.0},"
            + "\"daily_units\":{\"time\":\"iso8601\",\"sunrise\":\"iso8601\",\"sunset\":\"iso8601\"},\"daily\":{\"time\":[\"2026-12-31\"],"
            + "\"sunrise\":[\"2026-12-31T06:41\"],\"sunset\":[\"2026-12-31T16:46\"]}}";

    static void run() {
        Weather.Reading r = Weather.parse(REAL);
        ok("a real reply is read", r != null);
        if (r != null) {
            near("temperature", 13.2, r.temp, .001);
            eq("code", 2, r.code);
            near("wind", 7, r.wind, .001);
            near("sunrise", 6 + 41 / 60., r.rise, .001);
            near("sunset", 16 + 46 / 60., r.set, .001);
        }
        r = Weather.parse(REAL.replace("13.2", "-2.5e0"));
        near("below zero", -2.5, r == null ? 99 : r.temp, .001);

        bad("nothing", null);
        bad("empty", "");
        bad("a web page", "<html>sign in to the network</html>");
        bad("an error", "{\"error\":true,\"reason\":\"limit\"}");
        bad("a list", "[]");
        bad("no temperature", REAL.replace("\"temperature_2m\":13.2", "\"x\":1"));
        bad("temperature is null", REAL.replace("13.2", "null"));
        bad("temperature is text", REAL.replace("13.2", "\"13.2\""));
        bad("absurd temperature", REAL.replace("13.2", "900"));
        bad("absurd wind", REAL.replace(":7.0", ":-7.0"));
        bad("no sunrise", REAL.replace("[\"2026-12-31T06:41\"]", "[]"));
        bad("sunrise is not a time", REAL.replace("2026-12-31T06:41", "soon"));
        bad("sunrise at night", REAL.replace("T06:41", "T01:41"));
        bad("sunset in the morning", REAL.replace("T16:46", "T09:46"));
        bad("current is not an object", REAL.replace("\"current\":{", "\"current\":7,\"y\":{"));
        bad("trailing text", REAL + "x");
        StringBuilder deep = new StringBuilder();
        for (int i = 0; i < 50000; i++) deep.append('[');
        bad("endless nesting", deep.toString());
        int read = 0;
        for (int i = 0; i < REAL.length(); i++) if (Weather.parse(REAL.substring(0, i)) != null) read++;
        eq("a reply cut short anywhere is refused", 0, read);

        eq("escapes", "a\"\u05d0\n", Json.parse("\"a\\\"\\u05d0\\n\""));
        eq("bad escape", null, Json.parse("\"\\u05\""));

        eq("cities", 15, Cities.NAMES.length);
        eq("a place for each", 15, Cities.AT.length);
        eq("default", "תל אביב", Cities.NAMES[0]);
        for (int i = 0; i < Cities.AT.length; i++) {
            ok(Cities.NAMES[i] + " is in Israel", Cities.AT[i][0] > 29.4 && Cities.AT[i][0] < 33.4 && Cities.AT[i][1] > 34.2 && Cities.AT[i][1] < 35.7);
        }
        String url = Weather.url(0);
        ok("https only", url.startsWith("https://api.open-meteo.com/v1/forecast?latitude=32.08&longitude=34.78&"));
        for (String part : new String[] {"current=temperature_2m,weather_code,wind_speed_10m", "daily=sunrise,sunset", "timezone=Asia/Jerusalem", "forecast_days=1"}) {
            ok("asks for " + part, url.contains(part));
        }
    }

    private static void bad(String what, String json) {
        eq(what, null, Weather.parse(json));
    }
}
