package com.example.recipe.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.core.IOException
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import java.sql.Timestamp


private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "user_preferences")
data class UserPreferences(
    val dailyCalorieTarget: Int = 2000,
    val preferredDiet: String = "",
    val preferredCuisine: String = "",
    val excludedIngredients: String = "",
    val darkModeEnabled: Boolean = true,
    val notificationsEnabled: Boolean = true,
    val lastSyncTimestamp: Long = 0L
)

class UserPreferenceDataStore(context: Context){

    private val dataStore = context.dataStore

    /** Emits the full [UserPreferences] object whenever any preference changes. */
    val userPreferencesFlow: Flow<UserPreferences> = dataStore.data
        .catch { exception ->
            if (exception is IOException) {
                emit(androidx.datastore.preferences.core.emptyPreferences())
            } else {
                throw exception
            }
        }
        .map { prefs -> prefs.toUserPreferences() }


    /** Convenience flows for individual preference values. */
    val darkModeFlow: Flow<Boolean> = userPreferencesFlow.map { it.darkModeEnabled }
    val preferredDietFlow: Flow<String> = userPreferencesFlow.map { it.preferredDiet }
    val lastSyncTimestampFlow: Flow<Long> = userPreferencesFlow.map { it.lastSyncTimestamp }

    // ── Write operations ────────────────────────────────────────────────────────

    suspend fun setDailyCalorieTarget(calories: Int) {
        dataStore.edit {
            it[PreferencesKeys.DAILY_CALORIE_TARGET] = calories
        }
    }

    suspend fun setPreferredDiet(diet: String){
        dataStore.edit {
            it[PreferencesKeys.PREFERRED_DIET] = diet
        }
    }

    suspend fun setPreferredCuisine(cuisine: String){
        dataStore.edit {
            it[PreferencesKeys.PREFERRED_CUISINE] = cuisine
        }
    }

    suspend fun setExcludedIngredients(ingredients: String){
        dataStore.edit {
            it[PreferencesKeys.EXCLUDED_INGREDIENTS] = ingredients
        }
    }

    suspend fun setDarkModeEnabled(enabled: Boolean) {
        dataStore.edit {
            it[PreferencesKeys.DARK_MODE_ENABLED] = enabled
        }
    }

    suspend fun setNotificationsEnabled (enabled: Boolean) {
        dataStore.edit {
            it[PreferencesKeys.NOTIFICATIONS_ENABLED] = enabled
        }
    }

    suspend fun updateLastSyncTimestamp(timestamp: Long = System.currentTimeMillis()){
        dataStore.edit {
            it[PreferencesKeys.LAST_SYNC_TIMESTAMP] = timestamp
        }
    }

    suspend fun clearAllPreferences(){
        dataStore.edit { it.clear() }
    }

    // ── Mapper ──────────────────────────────────────────────────────────────────
    private fun Preferences.toUserPreferences() = UserPreferences(
        dailyCalorieTarget = this[PreferencesKeys.DAILY_CALORIE_TARGET] ?: 2000,
        preferredDiet = this[PreferencesKeys.PREFERRED_DIET] ?: "",
        preferredCuisine = this[PreferencesKeys.PREFERRED_CUISINE] ?: "",
        excludedIngredients = this[PreferencesKeys.EXCLUDED_INGREDIENTS] ?: "",
        darkModeEnabled = this[PreferencesKeys.DARK_MODE_ENABLED] ?: true,
        notificationsEnabled = this[PreferencesKeys.NOTIFICATIONS_ENABLED] ?: true,
        lastSyncTimestamp = this[PreferencesKeys.LAST_SYNC_TIMESTAMP] ?: 0L
    )
}