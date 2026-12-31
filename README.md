# הסלון

מסך בית לטלוויזיית אנדרואיד: בקתה על גבעה שמשתנה לפי השעה ומזג האוויר, ומאחוריה מקום אחר בעולם בכל שעה, בלי פרסומות ובלי שירותי רקע

![הסלון על הטלוויזיה](launcher-on-tv.png)

נבנה ונבדק על Xiaomi MiTV-MSSP3 עם אנדרואיד 9

## מה יש כאן
- `launcher/` האפליקציה: Java בלבד, בלי ספריות ובלי Gradle
- `launcher-spec.md` האפיון, `launcher-plan.md` תוכנית הבנייה
- `living-home.html` הסקיצה החיה, נפתחת בדפדפן

## בנייה ובדיקות
צריך Java 17, ואת `platforms;android-28` ו-`build-tools;34.0.0` של Android SDK. הנתיבים מוגדרים בתחילת `build.sh`

```bash
cd launcher
./test.sh          # בדיקות, בלי מכשיר
./build.sh         # build/salon.apk
./build.sh debug   # גרסה עם מדידות ופרמטרים לבדיקה
```

## התקנה
```bash
adb connect <כתובת הטלוויזיה>:5555
adb install -r build/salon.apk
adb shell pm disable-user --user 0 com.google.android.tvlauncher
adb shell cmd package set-home-activity il.home.salon/.MainActivity
```

## חזרה למסך הבית של Google
מהשלט: הגדרות, אפליקציות, Android TV Home, ואז Enable. או מהמחשב:

```bash
adb shell pm enable com.google.android.tvlauncher
```

## מפתח החתימה
`launcher/debug.keystore` נוצר בבנייה הראשונה ולא נשמר בגיט. עדכון של עותק מותקן חייב להיחתם באותו קובץ, ולכן כדאי לגבות אותו. בלעדיו צריך להסיר את האפליקציה ולהתקין מחדש, ולפני כן להפעיל את מסך הבית של Google

## קרדיט
מזג אוויר: [Open-Meteo](https://open-meteo.com/), CC BY 4.0
