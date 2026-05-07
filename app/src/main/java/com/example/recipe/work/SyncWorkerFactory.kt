package com.example.recipe.work

import android.content.Context
import androidx.work.ListenableWorker
import androidx.work.WorkerFactory
import androidx.work.WorkerParameters
import com.example.recipe.data.repository.PreferencesRepository
import com.example.recipe.data.repository.RecipeRepository


/**
 * Custom [WorkerFactory] that injects [com.example.recipe.data.repository.RecipeRepository]
 * and [PreferencesRepository] into [SyncWorker] without needing to cast to the Application class.
 *
 * Must be registered in [com.example.recipe.RecipeApplication] by disabling the default WorkManager
 * initializer and providing this factory via [androidx.work.Configuration].
 */

class SyncWorkerFactory(
    private val recipeRepository: RecipeRepository,
    private val preferencesRepository: PreferencesRepository
) : WorkerFactory(){
    override fun createWorker(
        appContext: Context,
        workerClassName: String,
        workerParameters: WorkerParameters
    ): ListenableWorker? {

        //Instantiating your worker, in this case, SyncWorker
        return when (workerClassName) {
            SyncWorker::class.java.name -> SyncWorker(
                context = appContext,
                workerParams = workerParameters,
                recipeRepository = recipeRepository,
                preferencesRepository = preferencesRepository
            )
            else -> null //let the default factory handle other workers
        }
    }
}