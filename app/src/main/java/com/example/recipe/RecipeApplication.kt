package com.example.recipe

import android.app.Application
import androidx.work.Configuration
import androidx.work.WorkManager
import com.example.recipe.di.AppContainer
import com.example.recipe.work.SyncScheduler
import com.example.recipe.work.SyncWorkerFactory

/**
 * Application entry point.
 *
 * Implements [Configuration.Provider] to supply a custom [SyncWorkerFactory]
 * so WorkManager can inject repositories into [com.example.recipe.work.SyncScheduler]
 * without casting to the Application class inside the worker.
 *
 * The default WorkManager initializer must be disabled in AndroidManifest.xml:
 * ```xml
 * <provider
 *     android:name="androidx.startup.InitializationProvider"
 *     android:authorities="${applicationId}.androidx-startup"
 *     android:exported="false"
 *     tools:node="merge">
 *     <meta-data
 *         android:name="androidx.work.WorkManagerInitializer"
 *         android:value="androidx.startup"
 *         tools:node="remove" />
 * </provider>
 * ```
 */

class RecipeApplication : Application() {

    val container: AppContainer by lazy {
        AppContainer(this)
    }

    override fun onCreate() {
        super.onCreate()
        initWorkManager()
        SyncScheduler.schedule(this)
    }

    private fun initWorkManager() {
        val config = Configuration.Builder()
            .setWorkerFactory(
                SyncWorkerFactory(
                    recipeRepository = container.recipeRepository,
                    preferencesRepository = container.preferencesRepository
                )
            )
            .build()
        WorkManager.initialize(this, config)
    }
}