package com.vidyavahini.app

import android.app.Application
import com.google.firebase.FirebaseApp
import com.google.firebase.database.FirebaseDatabase

/**
 * Application class for Vidya-Vahini.
 * Initializes Firebase and seeds route data on first launch.
 */
class VidyaVahiniApp : Application() {

    override fun onCreate() {
        super.onCreate()

        // Initialize Firebase
        FirebaseApp.initializeApp(this)

        // Disable persistence to minimize I/O on low-end emulators which might be causing ANRs
        try {
            FirebaseDatabase.getInstance().setPersistenceEnabled(false)
        } catch (_: Exception) {}
    }
}
