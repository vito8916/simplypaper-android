# SimplyPaper Android

SimplyPaper is a wallpaper app that offers simple, minimalist images and illustrations to
decorate your phone's screen. Browse wallpapers by category, preview them fullscreen, and set,
download, or share them. Wallpapers are served from a Flickr account.

- **Play Store:** https://play.google.com/store/apps/details?id=com.dev.victor.spaper
- **Images server:** [Flickr](https://flickr.com)

## Status: modernization in progress

The app is being rebuilt from its original 2015-era Java/XML codebase into a modern
**Kotlin + Jetpack Compose** app. See the phased roadmap for the full plan.

- `app/` — the new Kotlin + Compose application (the product that ships).
- `legacy/` — the original Java/XML app, kept **only** as read-only reference while screens are
  ported. It is not a Gradle module and does not build or ship; it will be deleted once the
  rewrite is complete.

### Tech stack (new app)

- Kotlin, Coroutines/Flow
- Jetpack Compose + Material 3
- MVVM with a domain/data layering, Hilt for dependency injection
- Retrofit + OkHttp + kotlinx.serialization (Flickr REST API)
- Coil for image loading
- Gradle Kotlin DSL with a version catalog (`gradle/libs.versions.toml`)

Requirements: `minSdk 24`, `compileSdk`/`targetSdk 35`, JDK 17.

## Building

1. Install Android Studio (with the Android SDK) and JDK 17.
2. Provide your Flickr credentials in `local.properties` (this file is git-ignored):

   ```properties
   flickr.apiKey=YOUR_FLICKR_API_KEY
   flickr.userId=YOUR_FLICKR_USER_ID
   ```

   If omitted, the build falls back to the project's existing public values so the app still runs.
   The previously committed key is public in git history and should be rotated.
3. Build and run:

   ```bash
   ./gradlew assembleDebug   # build
   ./gradlew test            # unit tests
   ```

## License

[CC BY-NC 3.0](https://creativecommons.org/licenses/by-nc/3.0/)

## Feedback

If you have any feedback, please reach out at victoralvarado.dev@gmail.com
