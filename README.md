# HaSalon (הסלון)

*[עברית](README.he.md)*

A home screen for Android TV: a cabin on a hill that changes with the hour and the weather, with a different place in the world behind it every 10 minutes. No ads, no background services, and one permission: internet, for the weather and new places.

![A day going by: Paris in the morning, then Mount Fuji, Giza, Sydney, London and New York at night](pictures/a-day.gif)

A day in a quarter of a minute. The pictures here were drawn by the app's own code, with made-up apps. On a TV, the tiles show the banners of the apps you have installed.

## Before you start
This was made for one living room, so it has limits:

- **The weather covers 15 cities in Israel**, on Israel time. To add another place, edit `Cities.java`, its name in `Words.java`, and the time zone in `Weather.java`
- **The first six apps** are ones popular in Israel. You can change the row with the remote; the starting list is in `RowStore.java`
- **It was tested on one TV**, a Xiaomi MiTV-MSSP3 with Android 9. The HDMI menu falls back to the TV app of that model

## Settings
| | |
|---|---|
| ![The settings](pictures/settings.png) | ![Choosing the places](pictures/places.png) |
| **Settings**, over the view | **Background places:** which ones to show |
| ![Choosing how often the place changes](pictures/interval.png) | ![Choosing a language](pictures/language.png) |
| **Change place every** 5, 10, 15 or 30 minutes, 1 hour or 3 hours | **Language:** the TV's own, or one you choose |
| ![Choosing a city](pictures/city.png) | ![The TV's HDMI inputs](pictures/hdmi.png) |
| **City for the weather** | **HDMI:** straight to one of the TV's inputs |
| ![All the apps](pictures/apps.png) | ![An app's small menu](pictures/hold.png) |
| **All apps** | **Hold OK** on an app to move, add or remove it |

## Languages
The launcher follows the TV's language, and you can choose another in the settings. It knows English, Hebrew, Arabic, Russian, French, Spanish, German, Italian and Portuguese, and uses English for any other. Hebrew and Arabic are laid out right to left. The names of your apps come from the apps themselves, in the TV's language.

To add a language or fix a word, edit `Words.java`.

## New places
19 places are part of the app. More can be added without a new version: the TV looks for them once a day at launcher.gor84.com/places, and keeps them for when there is no network. They join the rotation and the list in the settings by themselves. Prague is the first.

Each is a small drawing file in [`docs/places`](docs/places/README.md), which explains how to write one. After a change there, run `launcher/places.sh`. If you fork this, point `FROM` in `Library.java` at your own copy.

## What is here
- `launcher/`: the app. Plain Java, with no libraries and no Gradle
- `docs/`: the web page, and the places that TVs download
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

## Weather, new places and privacy
[Weather data by Open-Meteo.com](https://open-meteo.com/), under [CC BY 4.0](https://creativecommons.org/licenses/by/4.0/). The app turns their weather codes into its own wording and pictures. Their free service is for [non-commercial use](https://open-meteo.com/en/terms), so a commercial version needs its own plan with them.

The app sends them only the coordinates of the chosen city's centre. Once a day it also reads the list of places from this project's page, which GitHub hosts. It sends nothing about you or the TV there, but GitHub, like any website, sees the address the request comes from. The app collects nothing.

## License
[MIT](LICENSE). App names and logos belong to their owners. This project is not connected to Xiaomi, Google or any of the apps it opens.
