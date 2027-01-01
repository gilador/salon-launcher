# Salon Launcher Implementation Plan

**Goal:** Turn the measured spike into a usable home-screen app that runs beside the existing one.
**Architecture:** Copy `tv-spike/` to `launcher/` and keep its scene and caches. Pure-Java rule classes decide weather and family; Android classes fetch, store and draw. One custom-drawn view, no view hierarchy for tiles.
**Tech Stack:** Java 8 source, `android.*` only, `build.sh` with the bare SDK tools, plain-Java tests.
**Spec:** `launcher-spec.md` (approved; wins over this plan on behaviour)

## Global Constraints
- Package `il.home.salon`, label "הסלון", minSdk and targetSdk 28, no libraries
- INTERNET is the only permission. **No HOME category anywhere in this stage**
- All interface text in Hebrew, RTL whatever the TV's locale (it is en-US). Since version 1.4 the launcher follows the TV's language instead, see `Words.java`. No full stop at the end of a label
- 30fps, at most 40MB PSS on screen, no allocation per frame in steady state, all I/O and image decoding off the UI thread
- No drawing and no network when stopped; frozen on `onPause`, still drawn

## Review Focus
1. An app in the row is uninstalled: its tile disappears, no crash, focus stays valid
2. No network, or a malformed reply: last value stays, hidden after 3 hours, never a crash
3. The clock or date changes while the TV slept: correct on the first frame after waking
4. Row emptied completely: the top menu remains reachable and apps can be added back
5. OK held down: opens the menu once, and releasing it does not also launch the app

## Task 1: Rules (pure Java, tests first)
`Rules.java`: `enum Family {SWINGS, COATS, INSIDE}`; `static int condition(int wmo, float windKmh)` returns World.CLEAR/CLOUDY/RAIN/STORM; `static String label(int wmo, int condition)`; `static Family family(int condition, float temp, float hour, float rise, float set)`; `static boolean fresh(long fetchedMs, long nowMs)` (3h); `static boolean due(long fetchedMs, long nowMs)` (30min, also true if the clock went backwards).
- WMO: 0,1 clear; 2,3,45,48 cloudy; 51-67, 71-77, 80, 81, 85, 86 rain; 82, 95-99 storm; wind over 50 storm; unknown code cloudy. Label "שלג" for 71-77, 85, 86 unless storm
- Family: only when dry and between 8:00 and sunset. Round temp to whole degrees first, as displayed: >=15 SWINGS, 8..14 COATS, below 8 INSIDE. With no known temperature use INSIDE
- Tests: every boundary (7.4/7.5, 14.4/14.5, 7:59/8:00, sunset, wind 50/51) and every WMO group

## Task 2: World driven by real data
`World.set(int condition, Family family, float temp, float rise, float set)`. Sun path and the sky key hours are anchored to the real sunrise and sunset, so midsummer looks right; test that at sunrise and sunset the palette equals the spike's at 6.65 and 16.75. Butterflies need CLEAR and SWINGS. Fire and smoke when family is not SWINGS, or when dark. House light: as in the spike, full and equal in any weather.

## Task 3: Weather
`Weather.java`: HTTPS GET to `api.open-meteo.com/v1/forecast` with latitude, longitude, `current=temperature_2m,weather_code,wind_speed_10m`, `daily=sunrise,sunset`, `timezone=Asia/Jerusalem`, `forecast_days=1`; 10s timeouts; generic User-Agent; reply capped at 64KB; `static Reading parse(String json)` (null when unusable); stored in SharedPreferences. Checked on start and each minute while visible, through `Rules.due`; after a failure retry in 5 minutes. City change fetches at once.
`Cities.java`: Tel Aviv (default), Jerusalem, Haifa, Rishon LeZion, Petah Tikva, Ashdod, Netanya, Beer Sheva, Holon, Herzliya, Modiin, Raanana, Kfar Saba, Tiberias, Eilat; Hebrew names, city-centre coordinates to 2 decimals.

## Task 4: Apps and row
`Apps.java`: LEANBACK_LAUNCHER activities, excluding ourselves and `il.home.spike`; refresh on resume and on package broadcasts registered only while started. Art: activity or app banner, else icon on a colour taken from it; decoded at tile size, RGB_565 when opaque, released on stop.
`RowStore.java`: ordered package list in SharedPreferences. Default: `com.google.android.youtube.tv`, `com.netflix.ninja`, `com.applicaster.il.ch1`, `com.applicaster.iReshet`, `com.disney.disneyplus`, `com.spotify.tv.android`; at most 6. Unit-test add, remove, move, missing packages and a full row.

## Task 5: Interaction
Focus moves between the row and the top menu. Panels: app menu (הזזה, הסרה מהשורה), all apps (scrolling grid; long OK gives הוספה לשורה, or הסרה if present; when full say "השורה מלאה"), HDMI, settings (הגדרות הטלוויזיה, עיר, "מזג אוויר: Open-Meteo"). Move mode: left/right shifts, OK or Back ends. Back closes a panel, otherwise does nothing. A failed launch shows a short Hebrew notice.
HDMI: list passthrough inputs from TvInputManager with label and "HDMI n"; open with `ACTION_VIEW` on `TvContract.buildChannelUriForPassthroughInput(id)`; if nothing handles it, open `com.mediatek.wwtv.tvcenter`.

## Task 6: Accessibility and logs
`contentDescription` updates and a focus announcement when TalkBack is on. Keep the spike's test extras (`weather`, `hour`, plus float `temp`) and 5-second stats, only in a build made with `./build.sh debug`.

## Done
`./build.sh` and `./test.sh` exit 0; the manifest shows INTERNET only and no HOME.
On-TV checks are done by the main session: launches, three HDMI inputs, reorder surviving a restart, network off, screen off and on, memory, frames, zero work in the background.
