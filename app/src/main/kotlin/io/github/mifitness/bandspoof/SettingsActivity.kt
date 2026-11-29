package io.github.mifitness.bandspoof

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge

class SettingsActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        FrameworkBridge.initialize(applicationContext)
        val catalog = try {
            ModelCatalog.load(this)
        } catch (failure: Exception) {
            emptyList<ModelCatalog.Entry>()
        }
        setContent {
            val framework = FrameworkBridge.snapshot
            SettingsScreen(
                initial = framework.values,
                catalog = catalog,
                shared = framework.available,
                frameworkStatus = framework.status,
                frameworks = framework.choices,
                onSelectFramework = FrameworkBridge::select,
                onSave = FrameworkBridge::save,
                onDisable = FrameworkBridge::disable,
            )
        }
    }
}
