package io.github.mifitness.bandspoof

import android.app.Application

/** Register the official service listener once before any settings Activity is created. */
class ModuleApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        FrameworkBridge.initialize(this)
    }
}
