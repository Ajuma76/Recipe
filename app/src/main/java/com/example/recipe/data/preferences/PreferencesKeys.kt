package com.example.recipe.data.preferences

import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey


object PreferencesKeys {
    val DAILY_CALORIE_TARGET = intPreferencesKey("daily_calorie_target")
    val PREFERRED_DIET = stringPreferencesKey("preferred_diet")           // e.g. "vegetarian"
    val PREFERRED_CUISINE = stringPreferencesKey("preferred_cuisine")     // e.g. "Italian"
    val EXCLUDED_INGREDIENTS = stringPreferencesKey("excluded_ingredients") // comma-separated
    val DARK_MODE_ENABLED = booleanPreferencesKey("dark_mode_enabled")
    val NOTIFICATIONS_ENABLED = booleanPreferencesKey("notifications_enabled")
    val LAST_SYNC_TIMESTAMP = androidx.datastore.preferences.core.longPreferencesKey("last_sync_timestamp")
}