package com.profilediscovery

import android.app.Application
import dagger.hilt.android.HiltAndroidApp

/**
 * Application entry point. Annotated with @HiltAndroidApp so Hilt generates
 * the dependency graph that backs every @AndroidEntryPoint / @HiltViewModel
 * in the app.
 */
@HiltAndroidApp
class ProfileDiscoveryApp : Application()
