# SimplyPaper Android

SimplyPaper is a minimalist wallpaper app that offers simple, elegant images and illustrations to
decorate your phone's screen. Browse wallpapers by category, preview them fullscreen, and set,
download, or share them.

The app is completely open-source and serves as a showcase for modern Android development
practices, having been fully rebuilt from its original 2015 Java/XML codebase.

- **Play Store:** [SimplyPaper](https://play.google.com/store/apps/details?id=com.dev.victor.spaper)
- **Images source:** [Flickr](https://flickr.com)

## Modern Tech Stack

The app follows modern Android development standards and architecture:

- **100% Kotlin** with Coroutines and Flow for asynchronous operations.
- **Jetpack Compose** with Material 3 for a modern, fluid user interface.
- **MVVM Architecture** with a clear separation of concerns (Domain/Data/UI layers).
- **Hilt** for dependency injection.
- **Retrofit + OkHttp** for networking with the Flickr REST API.
- **Paging 3** for efficient loading of large wallpaper collections.
- **Coil** for fast and modern image loading.
- **DataStore** for persistent user preferences (Theme, Grid layout).
- **MediaStore API** for Scoped Storage compliant wallpaper downloads.
- **Palette API** for dynamic color extraction from wallpapers.
- **Gradle Kotlin DSL** with a Version Catalog for manageable dependencies.

### Requirements
- **Minimum SDK:** 24 (Android 7.0)
- **Target SDK:** 37 (Android 15)
- **JDK:** 17

## Features

- **Home:** Latest wallpapers and quick category filters.
- **Collections:** Browse curated albums and categories.
- **Fullscreen Preview:** High-quality preview with pinch-to-zoom support.
- **Wallpaper Actions:** Set as Home/Lock screen, Download to gallery, or Share with friends.
- **Downloads:** Manage previously downloaded wallpapers directly in the app.
- **Onboarding:** A clean introduction for new users.
- **Settings:** Customize the experience with dark/light themes and grid column preferences.

## Building

1. Install **Android Studio** (Ladybug or newer) and **JDK 17**.
2. Provide your Flickr credentials in `local.properties` (this file is git-ignored):

   ```properties
   flickr.apiKey=YOUR_FLICKR_API_KEY
   flickr.userId=YOUR_FLICKR_USER_ID
   ```

   *If omitted, the build falls back to the project's public values so the app still runs out of the box.*
3. Build and run:

   ```bash
   ./gradlew assembleDebug   # build the APK
   ./gradlew test            # run unit tests
   ```

## License

[CC BY-NC 3.0](https://creativecommons.org/licenses/by-nc/3.0/)

## Feedback

If you have any feedback or suggestions, please reach out at victoralvarado.dev@gmail.com
