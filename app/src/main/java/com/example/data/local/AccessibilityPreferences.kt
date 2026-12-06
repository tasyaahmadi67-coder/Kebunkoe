package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "kebun_prefs")

enum class FontScaleLevel(val multiplier: Float) {
    NORMAL(1.0f),
    LARGE(1.16f),
    XLARGE(1.32f)
}

data class AccessibilityState(
    val fontScaleLevel: FontScaleLevel = FontScaleLevel.NORMAL,
    val highContrast: Boolean = false,
    val reduceMotion: Boolean = false,
    val loggedInUserId: String? = null
)

class AccessibilityPreferences(private val context: Context) {
    private object Keys {
        val FONT_SCALE = stringPreferencesKey("font_scale")
        val HIGH_CONTRAST = booleanPreferencesKey("high_contrast")
        val REDUCE_MOTION = booleanPreferencesKey("reduce_motion")
        val LOGGED_IN_USER_ID = stringPreferencesKey("logged_in_user_id")
    }

    val state: Flow<AccessibilityState> = context.dataStore.data.map { prefs ->
        val fontLevel = when (prefs[Keys.FONT_SCALE]) {
            FontScaleLevel.LARGE.name -> FontScaleLevel.LARGE
            FontScaleLevel.XLARGE.name -> FontScaleLevel.XLARGE
            else -> FontScaleLevel.NORMAL
        }
        AccessibilityState(
            fontScaleLevel = fontLevel,
            highContrast = prefs[Keys.HIGH_CONTRAST] ?: false,
            reduceMotion = prefs[Keys.REDUCE_MOTION] ?: false,
            loggedInUserId = prefs[Keys.LOGGED_IN_USER_ID]
        )
    }

    suspend fun setFontScale(level: FontScaleLevel) {
        context.dataStore.edit { it[Keys.FONT_SCALE] = level.name }
    }

    suspend fun setHighContrast(enabled: Boolean) {
        context.dataStore.edit { it[Keys.HIGH_CONTRAST] = enabled }
    }

    suspend fun setReduceMotion(enabled: Boolean) {
        context.dataStore.edit { it[Keys.REDUCE_MOTION] = enabled }
    }

    suspend fun setLoggedInUserId(userId: String?) {
        context.dataStore.edit { prefs ->
            if (userId == null) {
                prefs.remove(Keys.LOGGED_IN_USER_ID)
            } else {
                prefs[Keys.LOGGED_IN_USER_ID] = userId
            }
        }
    }
}
