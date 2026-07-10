# Legacy SimplyPaper (reference only)

This folder holds the **original Java/XML app** (v2.1.4) as read-only reference during the
Kotlin + Jetpack Compose rewrite. It is intentionally **not** a Gradle module — it is never
listed in the root `settings.gradle.kts`, so it does not compile and cannot ship.

Use it as the behavioral spec while porting each screen. Once every screen has been ported and
verified in the new `app/` module, this folder will be deleted.

- `app/` — the original application module (Volley, Picasso, GCM, AsyncTask, XML layouts…)
- `build.gradle.orig` / `settings.gradle.orig` — the original Groovy build scripts
