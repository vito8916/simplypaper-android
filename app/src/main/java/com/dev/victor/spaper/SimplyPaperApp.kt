package com.dev.victor.spaper

import android.app.Application
import dagger.hilt.android.HiltAndroidApp

/**
 * Application entry point. [HiltAndroidApp] triggers Hilt's code generation and creates the
 * app-level dependency container. Replaces the legacy `util.AppController` Volley singleton.
 */
@HiltAndroidApp
class SimplyPaperApp : Application()
