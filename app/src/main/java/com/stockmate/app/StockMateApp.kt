package com.stockmate.app

import android.app.Application
import dagger.hilt.android.HiltAndroidApp

/**
 * Application entry point — enables Hilt's component hierarchy.
 *
 * Registered in AndroidManifest.xml:
 *   <application android:name=".StockMateApp" ...>
 */
@HiltAndroidApp
class StockMateApp : Application()
