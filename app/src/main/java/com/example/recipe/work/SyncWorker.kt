package com.example.recipe.work

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.example.recipe.data.repository.PreferencesRepository
import com.example.recipe.data.repository.RecipeRepository

/**
 * Background sync worker. Triggered by WorkManager when the device reconnects to the internet.
 * Clears stale non-favorited recipes and fetches fresh data from Spoonacular.
 *
 * Dependencies are injected via [SyncWorkerFactory] — no cast to Application class needed.
 */


class SyncWorker(
    context: Context,
    workerParams: WorkerParameters,
    private val recipeRepository: RecipeRepository,
    private val preferencesRepository: PreferencesRepository
) : CoroutineWorker(context, workerParams) {

    //where the actual background work happens

    override suspend fun doWork(): Result {
        return try {
            val syncResult = recipeRepository.syncRecipes()
            if (syncResult.isSuccess) {
                preferencesRepository.updateLastSyncTimestamp(System.currentTimeMillis())
                Result.success()
            } else {
                Result.retry()
            }
        } catch (e: Exception) {
            if (runAttemptCount < 3) Result.retry() else Result.failure()
        }
    }
}
