# הסלון

*[English](README.md)*

מסך בית לטלוויזיית אנדרואיד: בקתה על גבעה שמשתנה לפי השעה ומזג האוויר, ומאחוריה מקום אחר בעולם כל 10 דקות, או בקצב שתבחרו בהגדרות, בלי פרסומות ובלי שירותי רקע

![יום שלם: פריז בבוקר, ואחריה הר פוג'י, גיזה, סידני, לונדון וניו יורק בלילה](pictures/a-day.gif)

התמונות כאן צוירו בקוד של האפליקציה עצמה, באנגלית ועם אפליקציות לדוגמה. [תמונות של כל ההגדרות](README.md#settings)

השפה היא השפה של הטלוויזיה, ואפשר לבחור אחרת בהגדרות: עברית, אנגלית, ערבית, רוסית, צרפתית, ספרדית, גרמנית, איטלקית ופורטוגזית

נבנה ונבדק על Xiaomi MiTV-MSSP3 עם אנדרואיד 9

## מקומות חדשים
19 מקומות הם חלק מהאפליקציה. אפשר להוסיף עוד בלי גרסה חדשה: הטלוויזיה בודקת פעם ביום ב-launcher.gor84.com/places, מורידה מה שחדש ושומרת אותו גם למצב בלי רשת. כל מקום הוא קובץ ציור קטן בתיקייה [`docs/places`](docs/places/README.md), עם הסבר באנגלית איך כותבים אחד. אחרי כל שינוי שם מריצים `launcher/places.sh`

## מה יש כאן
- `launcher/` האפליקציה: Java בלבד, בלי ספריות ובלי Gradle
- `launcher-spec.md` האפיון, `launcher-plan.md` תוכנית הבנייה
- `living-home.html` הסקיצה החיה, נפתחת בדפדפן

## בנייה ובדיקות
צריך Java 17, ואת `platforms;android-28` ו-`build-tools;34.0.0` של Android SDK. הסקריפטים מחפשים במקומות המקובלים ב-macOS וב-Linux. אם לא נמצא, מגדירים `JAVA_HOME` ו-`ANDROID_HOME`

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
מזג אוויר: [Open-Meteo.com](https://open-meteo.com/), ברישיון [CC BY 4.0](https://creativecommons.org/licenses/by/4.0/). השירות החינמי שלהם מיועד ל[שימוש לא מסחרי](https://open-meteo.com/en/terms)

## רישיון
[MIT](LICENSE)
