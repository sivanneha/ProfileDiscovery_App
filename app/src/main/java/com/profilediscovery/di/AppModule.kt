package com.profilediscovery.di

// SessionManager is provided automatically via its own @Inject constructor
// (see data/local/datastore/SessionManager.kt) - it's @Singleton-scoped and
// requests @ApplicationContext Context, which Hilt provides out of the box.
// No manual @Provides binding is needed here; this module is kept as the
// natural place to add future app-wide singletons (analytics, logging, etc).
