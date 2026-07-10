# SimplyPaper — Modernization Roadmap

## Context

`simplypaper-android` is a wallpaper app (`com.dev.victor.spaper`, v2.1.4, last touched 2020) that
serves minimalist wallpapers sourced from the developer's own **Flickr** account. It works but is built
entirely on mid-2010s Android patterns that are now deprecated, unmaintained, or outright removed by
Google. The goal is to **rebuild it as a modern Android app** while keeping the same product (browse →
preview fullscreen → set wallpaper / download / share) and the same **Flickr content source**.

Decisions locked in with the user:
- **Approach:** greenfield rewrite (fresh Kotlin + Jetpack Compose module, port features screen-by-screen; legacy Java kept only as reference).
- **Repository:** stay in **this same repo** (same git history, `applicationId`, and Play listing) — this is *not* a new Android project. The rewrite lives in the existing `app/` module; the old Java is moved to a top-level **`legacy/`** reference folder during the transition and deleted once every screen is ported.
- **Content:** keep the Flickr REST API, but wrap it properly (Retrofit + repository) and move the API key out of source.
- **This deliverable:** roadmap/plan only — no code changes yet.

### Repository layout during the transition

Same repo throughout. The greenfield code is written fresh in `app/`; `legacy/` is plain reference source (NOT a Gradle module), so it neither compiles nor ships:

```
simplypaper-android/
├── app/                       ← new Kotlin + Compose app (the product that ships)
├── legacy/                    ← old Java app moved here, read-only reference while porting
├── gradle/libs.versions.toml
├── settings.gradle.kts        ← includes only :app  (never :legacy)
└── build.gradle.kts
```

`legacy/` is used as the behavioral spec for each screen and removed in the final phase once ported/verified. It stays out of `settings.gradle.kts`, so Gradle ignores it entirely.

### Current state (what we're replacing)

| Area | Legacy (today) | Problem |
|---|---|---|
| Language | 100% Java (40 files), Java 8 | No Kotlin, verbose, null-unsafe |
| UI | XML layouts + `findViewById` (120 calls), 10 Activities, 7 Fragments | No ViewBinding/Compose, huge duplication |
| Architecture | Logic inline in Activities/Fragments; POJO models only | No ViewModel/repository/domain; not testable |
| Networking | **Volley** 1.2.1 (+ vendored copy in `app/Volley/`), manual `org.json` parsing | Abandoned lib, hand-rolled parsing, hardcoded Flickr key `3a486f912...` |
| Images (thumbs) | **Picasso 2.5.2** | Ancient (2015) |
| Images (fullscreen) | Volley `ImageRequest` → Bitmap → WallpaperManager/Palette | Tangled with networking |
| Download | `AsyncTask` + `HttpURLConnection` + `WRITE_EXTERNAL_STORAGE` | `AsyncTask` deprecated; breaks on scoped storage (Android 10+) |
| Push | **GCM** (`play-services-gcm`, `gcm/` services, C2DM manifest) | GCM shut down by Google — push is dead |
| Navigation | Intents + `FragmentStatePagerAdapter`/`ViewPager` v1; JSON passed as string extras | No type safety, v1 ViewPager |
| DI | Singletons / service-locator (`AppController`, `VolleySingleton`, `MySingleton`) | No DI, hard to test |
| Persistence | Files on external storage + SharedPreferences (`es.dmoral.prefs`) | No Room/DataStore |
| Build | Groovy DSL, no version catalog, `jcenter()`, `android-apt`, RenderScript, Jetifier, `minifyEnabled false`, targetSdk 33 | Dead repos/plugins, no R8, SDK behind |
| Dead code | Unused **Butterknife**, vendored `app/Volley/`, `libs/YouTubeAndroidPlayerApi.jar`, empty `PreferenciasMD` | Bloat |
| Quality | Only `junit:4.12`, no tests, no CI | No safety net |

Key files to read as the behavioral spec while porting:
- `app/src/main/java/com/dev/victor/spaper/Fragments/Fragmento_todas.java` — all-photos grid + Flickr `flickr.people.getPhotos`
- `.../Fragments/Fragmento_nuevas.java` — newest (per_page=10)
- `.../Fragments/FragmentoCategorias.java` — albums via `flickr.photosets.getList`
- `.../ActividadDetalleCategoria.java` — album photos via `flickr.photosets.getPhotos`
- `.../FullScreenActivity2.java` + `.../FullscreenActivity.java` — fullscreen viewer, set-wallpaper, Palette accent, MaterialSheetFab actions
- `.../FullscreenActivity.java` `DownloadTask` (~lines 639-790) — download-to-storage logic
- `app/src/main/AndroidManifest.xml`, `app/build.gradle` — permissions, deps, config

---

## Target architecture

Single-Activity **Kotlin + Jetpack Compose** app, MVVM + unidirectional data flow, layered:

```
app (Compose UI: MainActivity, NavHost, screens, ViewModels)
 └─ domain (models: Wallpaper, Album; repository interfaces; use cases)
      └─ data (Retrofit FlickrApi, DTOs + mappers, repository impls, Room cache, DataStore)
```

Recommended stack (all current, actively maintained):
- **Kotlin** + Coroutines/Flow (replaces AsyncTask/Threads/Volley callbacks)
- **Jetpack Compose** + Material 3 (replaces all XML layouts, `findViewById`, Butterknife, the abandoned UI libs)
- **Navigation Compose** (replaces Intents + ViewPager v1; type-safe routes replace JSON-string extras)
- **Retrofit + OkHttp + kotlinx.serialization/Moshi** (replaces Volley + manual `org.json`)
- **Coil** (Compose-native image loading; replaces Picasso *and* the Volley bitmap path)
- **Hilt** (replaces the singleton/service-locator soup)
- **Room** (optional offline cache of wallpaper lists) + **DataStore** (replaces SharedPreferences/`es.dmoral.prefs` for theme, column count, notif toggle)
- **Firebase Cloud Messaging** (replaces the dead GCM stack)
- **MediaStore API** (replaces `WRITE_EXTERNAL_STORAGE` file writes; scoped-storage compliant)
- Build: **Kotlin DSL + `gradle/libs.versions.toml` version catalog**, compileSdk/targetSdk 35, minSdk 24, R8 on for release
- **Coil `AsyncImage`** + `androidx.palette` still fine for accent extraction from the loaded bitmap

---

## Phased roadmap

Each phase is independently reviewable. Phases 0–2 are foundation; 3–6 port the actual product.

### Phase 0 — Project & build modernization
- **First: reorganize the repo (single "move" commit).** `git mv` the current `app/` and legacy build files into `legacy/` as read-only reference, then create the fresh `app/` module for the new Kotlin/Compose app. `legacy/` stays out of `settings.gradle.kts` so it never compiles or ships. Same repo, same `applicationId`, same git history.
- New Kotlin DSL build (`build.gradle.kts`, `settings.gradle.kts` including only `:app`); create `gradle/libs.versions.toml`.
- Remove `jcenter()`, `android-apt`, RenderScript flags, Jetifier, Butterknife, vendored `app/Volley/`, `libs/YouTubeAndroidPlayerApi.jar`, all abandoned UI libs (NineOldAndroids, materialish-progress, material-sheet-fab, material-ripple, blurry, recyclerview-animators, appintro, michael-rapp prefs, GrenderG Prefs).
- Set compileSdk=35, targetSdk=35, minSdk=24; enable `minifyEnabled true` + R8 for release.
- Add Compose, Hilt, Retrofit/OkHttp, Coil, Navigation, Room, DataStore, Coroutines.
- Move the Flickr API key out of source into `local.properties` → `BuildConfig` field (never commit the real key).

### Phase 1 — Data layer (Flickr, wrapped)
- `FlickrApi` Retrofit interface with the 4 existing calls: `people.getPhotos` (all), `people.getPhotos&per_page=10` (new), `photosets.getList` (albums), `photosets.getPhotos` (album photos).
- DTOs + mappers → clean domain models (`Wallpaper`, `Album`). Centralize the Flickr URL construction (currently duplicated & inconsistent: `farmN.static(flickr).com` vs `live.staticflickr.com`) into **one** `WallpaperUrl` helper.
- `WallpaperRepository` interface (domain) + Retrofit-backed impl (data), optional Room cache for offline.
- Provide everything via Hilt.

### Phase 2 — App shell & navigation
- Single `MainActivity` hosting a Compose `NavHost`.
- Recreate the nav drawer + 3 tabs (Categorías / Todas / Nuevas) with Compose `ModalNavigationDrawer` + `TabRow`/`HorizontalPager`.
- Theming with Material 3 + DataStore-backed theme/accent-color and grid-column preferences (ports the `themesetup`/`accentColorByTheme`/column-count settings).

### Phase 3 — Browse screens
- `GridScreen` (Todas/Nuevas) and `AlbumsScreen` (Categorías) + album detail, each with a ViewModel exposing `StateFlow<UiState>` (Loading/Content/Error + retry), Coil `AsyncImage` grid, pull-to-refresh, offline/no-network state. Replaces the near-identical `Fragmento_todas/nuevas` + `FragmentoCategorias` + their 4 adapters with one reusable grid.

### Phase 4 — Fullscreen viewer & wallpaper actions
- `FullscreenScreen` (consolidates `FullscreenActivity` + `FullScreenActivity2` + `FullscreenDescargas`): pinch-zoom (Compose `graphicsLayer` gestures or keep a `TouchImageView` interop), Palette accent from the loaded bitmap, action sheet (set wallpaper / download / share / back) replacing MaterialSheetFab.
- Set wallpaper via `WallpaperManager`; share via `FileProvider`.

### Phase 5 — Download & storage (scoped-storage safe)
- Replace `AsyncTask`+`HttpURLConnection`+`WRITE_EXTERNAL_STORAGE` with a Coroutine + OkHttp download writing through **MediaStore** to `Pictures/SimplyPaper/`.
- Rebuild the Downloads screen to query MediaStore instead of scanning a raw folder.
- Runtime permissions via `ActivityResult` APIs (drop TedPermission); on Android 13+ use `READ_MEDIA_IMAGES`.

### Phase 6 — Push (GCM → FCM) & polish
- Remove all GCM code (`gcm/` package, C2DM manifest entries, `play-services-gcm`).
- Add Firebase + `FirebaseMessagingService` with a notification channel (required since Android 8). Note: requires a Firebase project + `google-services.json` and updating/retiring the old PHP push backend (`simplypapergcm.pe.hu`).
- Onboarding/intro, About, Help screens in Compose.
- Add unit tests (repository/mappers/ViewModels with fake Flickr), and a **GitHub Actions CI** workflow (build + test + lint) — there is none today.
- **Delete the `legacy/` folder** once every screen is ported and verified — the rewrite is now the whole app.

---

## Verification (per phase, since this is a rewrite)

There is no automated test suite today, so verify behaviorally against the legacy app as the spec:
1. **Build:** `./gradlew assembleDebug` (and `lint`) green after each phase.
2. **Data layer:** unit-test `FlickrApi` DTO→domain mapping against a captured real JSON response; assert the constructed image URLs load.
3. **Browse:** run the app, confirm Todas/Nuevas/Categorías populate from Flickr, grid column-count preference works, offline shows the retry state.
4. **Fullscreen:** open an image, verify zoom, accent color, and that Set Wallpaper / Share / Download all succeed on an emulator (test Android 24, and 33/34 for scoped storage + notif permission).
5. **Download:** confirm the file lands in `Pictures/SimplyPaper/` and appears in the Downloads screen and system gallery.
6. **Push:** send a test FCM message, confirm the notification appears via the channel.
7. Add CI so `assembleDebug` + unit tests + lint run on every push.

## Notes / risks to flag before building
- **Flickr dependency:** the whole catalog is one Flickr account; the API key in source should be rotated (it's public in git history). Keeping Flickr is fine per the decision, but treat the key as compromised.
- **Push requires infra:** FCM needs a Firebase project and replacing the old PHP backend — larger than a code change.
- **minSdk bump:** raising 21→24 drops very old devices; confirm that's acceptable for the Play listing.
- Keep the legacy Java in the `legacy/` reference folder until each screen is ported and verified, then delete it (Phase 6). It never enters `settings.gradle.kts`, so it can't accidentally ship.