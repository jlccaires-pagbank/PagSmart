package com.jlccaires.pagsmart

import android.app.Application

/**
 * Application class for instrumented tests that does NOT initialize Koin.
 * Each test class manages its own Koin instance with test modules.
 */
class TestApplication : Application()
