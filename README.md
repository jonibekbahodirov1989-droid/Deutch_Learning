# Deutsch B1 – personal German learning app

Offline Android app for the **Xiaomi Pad 7** (landscape, two-pane tablet layout):
B1 grammar (24 topics), A2 listening, a Daily 5-Minute Mix with spaced repetition, and local progress tracking.

Everything lives in this folder: you can open, edit, build and install it yourself with
Android Studio or VS Code, no cloud service needed.

## Tech stack

| Part | Choice |
|---|---|
| Language / UI | Kotlin 2.4, Jetpack Compose, Material 3 |
| Build | Gradle 9.9 (wrapper included), Android Gradle Plugin 9.5, JDK 17+ (Android Studio's bundled JDK works) |
| Database | Room 2.8 (progress, mistakes queue, bookmarks, notes, streak) |
| Settings | DataStore (theme, font size) |
| Audio | Media3 ExoPlayer (offline clips from `assets/audio`) |
| Content | JSON in `assets/content`, parsed with kotlinx.serialization |
| Min / target SDK | Android 10 (API 29) / API 36 |

## Project layout

```
GermanLearn/
├── app/src/main/
│   ├── assets/content/      ← topic_01.json … topic_24.json, horen_a2.json  (your lessons)
│   ├── assets/audio/        ← .mp3/.ogg listening clips
│   └── java/com/azim/deutsch/
│       ├── MainActivity.kt, MainViewModel.kt, DeutschApp.kt
│       ├── data/            ← JSON loading, Room database, settings, spaced repetition
│       └── ui/
│           ├── AppShell.kt      ← navigation rail + Daily Mix / Mistakes overlay
│           ├── theme/           ← Light / Dark / Sepia / System palettes + font scaling
│           ├── common/          ← two-pane layout, rich text, small components
│           ├── exercise/        ← the 4 exercise types, ä ö ü ß bar, practice sessions
│           ├── home/  grammar/  listening/  settings/
├── CONTENT_GUIDE.md         ← how to write the JSON lessons
└── gradle/libs.versions.toml ← all dependency versions in one place
```

## Open and run in Android Studio

1. **File → Open…** and choose the `GermanLearn` folder (not the parent folder).
2. Wait for the Gradle sync to finish (first time takes a few minutes; it downloads dependencies).
3. Create a tablet emulator that matches the Pad 7:
   **Device Manager → + → New Hardware Profile**: 11.2", **3200 × 2136** px, density **xhdpi (320)** or ~360 dpi,
   then pick an API 35/36 system image. Start it in landscape.
4. Press **Run ▶** (`app` configuration).

## Build from the command line (PowerShell)

Use Android Studio's bundled JDK if `java` is not on your PATH:

```powershell
$env:JAVA_HOME = "C:\Program Files\Android\Android Studio\jbr"
```

```powershell
.\gradlew.bat assembleDebug
```

The debug APK is written to `app\build\outputs\apk\debug\app-debug.apk`.

## Install on the Xiaomi Pad 7 (sideload)

1. On the tablet: **Settings → About device → tap "OS version" 7 times** to enable Developer options.
2. **Settings → Additional settings → Developer options → USB debugging: on**
   (HyperOS may also ask you to enable *Install via USB*).
3. Connect the USB cable and accept the "Allow USB debugging" prompt on the tablet.
4. Install:

```powershell
& "$env:LOCALAPPDATA\Android\Sdk\platform-tools\adb.exe" install -r app\build\outputs\apk\debug\app-debug.apk
```

Or simply press **Run ▶** in Android Studio with the tablet selected as the device.

### Signed release APK

Easiest: **Build → Generate Signed App Bundle / APK… → APK**, create a new keystore, choose `release`.
Keep the `.jks` file and passwords safe: updates must be signed with the same key, otherwise you'd have to
uninstall (and lose progress) first.

Command-line alternative: create `keystore.properties` in this folder (it is git-ignored):

```
storeFile=C:/Users/you/keys/deutsch.jks
storePassword=...
keyAlias=deutsch
keyPassword=...
```

```powershell
.\gradlew.bat assembleRelease
```

Output: `app\build\outputs\apk\release\app-release.apk`.

## Replacing the mock content

See **[CONTENT_GUIDE.md](CONTENT_GUIDE.md)**. In short: edit/replace the JSON files in
`app/src/main/assets/content/`, drop audio files in `app/src/main/assets/audio/`, rebuild, reinstall.
Progress is stored by exercise `id`, so keep ids stable when you edit existing questions.

## How the learning logic works

- **Instant feedback**: every answer is checked immediately (green/red + explanation).
- **Mistakes queue**: a wrong answer adds the question to the queue; answering it correctly later removes it.
- **Spaced repetition** (Leitner boxes): correct answers push a question to a later review day
  (0, 1, 2, 4, 7, 14, 30 days); a wrong answer resets it.
- **Daily 5-Minute Mix**: 10 questions from topics you've already practised – mistakes first, then due
  questions, then unseen ones.
- **Mastered**: a topic is marked mastered after a practice session with ≥ 80 %.
- **Streak**: counts consecutive days with at least one answered question.

## Where data is stored

On the tablet only (app-private storage): `deutsch.db` (Room) and the `settings` DataStore.
Uninstalling the app deletes progress; installing an update over it keeps progress.
If you change a Room entity later, bump the database `version` in `data/db/Database.kt` and add a migration.
