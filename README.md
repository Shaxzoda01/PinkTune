# PinkTune ♡ — Your little world of music

Native Android app (Kotlin + Jetpack Compose + Material 3 + Media3 ExoPlayer + DataStore).
University project: *Media and Audio Applications*.

## Build the APK (Android Studio — easiest)
1. Install **Android Studio Koala (2024.1.1) or newer** (it includes the JDK and Android SDK).
2. `File > Open` and select this `PinkTune` folder. Wait for "Gradle sync" to finish (needs internet the first time).
3. If asked, accept "Install missing SDK platform 34".
4. Menu `Build > Build Bundle(s) / APK(s) > Build APK(s)`.
5. Click "locate" in the popup. The APK is at:
   `app/build/outputs/apk/debug/app-debug.apk`

## Run on a phone
Copy `app-debug.apk` to the phone, open it, allow "install unknown apps" when asked. Or plug in the phone
(USB debugging on) and press the green ▶ Run button in Android Studio.

## Run on an emulator
`Tools > Device Manager > Create device` (any Pixel, API 34), then press ▶ Run.

## Command line (optional)
With Gradle 8.7+ installed: `gradle assembleDebug` (or run `gradle wrapper` once, then `./gradlew assembleDebug`).

## Project map
- `data/` Models, DemoData (songs/videos/playlists), Store (DataStore persistence)
- `player/PlaybackService.kt` background music player (ExoPlayer + MediaSession + notification)
- `PinkViewModel.kt` app state + player control
- `ui/PinkApp.kt` navigation + bottom bar + mini-player
- `ui/screens/` Home, Explore, Music, Playlist, Videos, VideoDetail, Profile, NowPlaying
- `ui/components/` reusable UI (covers, song rows, cards, dialogs, mini-player)
- `res/raw/` 12 original songs (mp3) and 5 videos (mp4), `res/drawable-nodpi/` video thumbnails
- `tools/generate_music.py` script that synthesized the demo songs (so they are original / royalty-free)
