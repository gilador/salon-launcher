# HaSalon (הסלון)

*[עברית](README.he.md)*

A home screen for Android TV: a cabin on a hill that changes with the hour and the weather, with a different place in the world behind it every 10 minutes. No ads, no background services, and one permission: internet, for the weather.

![The home screen, translated and drawn with made-up apps](launcher-on-tv-en.png)

This picture was drawn by the app's own code, with made-up apps and its Hebrew words translated. On a TV, the text is in Hebrew ([see it](launcher-on-tv.png)) and the tiles show the banners of the apps you have installed.

## Before you start
This was made for one living room, so it has limits:

- **The interface is in Hebrew only**, laid out right to left
- **The weather covers 15 cities in Israel**, on Israel time. To add another place, edit `Cities.java`, and the time zone in `Weather.java`
- **The first six apps** are ones popular in Israel. You can change the row with the remote; the starting list is in `RowStore.java`
- **It was tested on one TV**, a Xiaomi MiTV-MSSP3 with Android 9. The HDMI menu falls back to the TV app of that model

## Settings
Under Settings (הגדרות) you can choose:

- **Places in the background** (מקומות ברקע): which ones to show
- **How often they change** (החלפת מקום): every 5, 10, 15 or 30 minutes, every hour or every 3 hours
- **The city for the weather** (עיר למזג האוויר)

## What is here
- `launcher/`: the app. Plain Java, with no libraries and no Gradle
- `launcher-spec.md` (Hebrew) and `launcher-plan.md`: what it does and how it was built
- `living-home.html`: the live sketch it grew from. Opens in a browser

## Build and test
You need:

- A Java 17 JDK
- The Android SDK, with `platforms;android-28` and `build-tools;34.0.0`

The scripts look in the usual places on macOS and Linux. If they don't find yours, set `JAVA_HOME` and `ANDROID_HOME`.

```bash
cd launcher
./test.sh          # tests, no device needed
./build.sh         # build/salon.apk
./build.sh debug   # adds measurements and test options
```

## Install
Turn on USB or network debugging on the TV, then:

```bash
adb connect <TV address>:5555
adb install -r build/salon.apk
```

It now opens like any other app. To make it the home screen, turn Google's off:

```bash
adb shell pm disable-user --user 0 com.google.android.tvlauncher
adb shell cmd package set-home-activity il.home.salon/.MainActivity
```

## Go back to Google's home screen
Do this before you uninstall, or the TV may be left without a home screen. With the remote: Settings, Apps, Android TV Home, Enable. Or from a computer:

```bash
adb shell pm enable com.google.android.tvlauncher
```

If the home screen keeps crashing, a plain emergency screen opens instead, with a button that leads to the same setting.

## The signing key
The first build creates `launcher/debug.keystore`, which git ignores. Updates must be signed with the same file, so keep a backup. It has the standard debug password, so don't use it to sign an app you publish.

## Weather data and privacy
[Weather data by Open-Meteo.com](https://open-meteo.com/), under [CC BY 4.0](https://creativecommons.org/licenses/by/4.0/). The app turns their weather codes into its own wording and pictures. Their free service is for [non-commercial use](https://open-meteo.com/en/terms), so a commercial version needs its own plan with them.

The app sends them only the coordinates of the chosen city's centre. It collects nothing.

## License
[MIT](LICENSE). App names and logos belong to their owners. This project is not connected to Xiaomi, Google or any of the apps it opens.
