package com.proyectoclaudita.entreno.data.settings

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

private val Context.dataStore by preferencesDataStore(name = "settings")

data class UserSettings(
    val bodyWeightKg: Double? = null,
    val heightCm: Int? = null,
    /** Descanso general en segundos (RF-22). */
    val restSeconds: Int = DEFAULT_REST,
    val vibrate: Boolean = true,
) {
    companion object {
        const val DEFAULT_REST = 90
        const val MIN_REST = 30
        const val MAX_REST = 300
    }
}

/** Perfil (RF-03) y ajustes, guardados en el teléfono. */
@Singleton
class SettingsRepository @Inject constructor(@ApplicationContext private val context: Context) {

    private object Keys {
        val bodyWeight = doublePreferencesKey("body_weight_kg")
        val height = intPreferencesKey("height_cm")
        val rest = intPreferencesKey("rest_seconds")
        val vibrate = booleanPreferencesKey("vibrate")
    }

    val settings: Flow<UserSettings> = context.dataStore.data.map { p ->
        UserSettings(
            bodyWeightKg = p[Keys.bodyWeight],
            heightCm = p[Keys.height],
            restSeconds = p[Keys.rest] ?: UserSettings.DEFAULT_REST,
            vibrate = p[Keys.vibrate] ?: true,
        )
    }

    suspend fun setProfile(bodyWeightKg: Double?, heightCm: Int?) {
        context.dataStore.edit { p ->
            if (bodyWeightKg == null) p.remove(Keys.bodyWeight) else p[Keys.bodyWeight] = bodyWeightKg
            if (heightCm == null) p.remove(Keys.height) else p[Keys.height] = heightCm
        }
    }

    suspend fun setRestSeconds(seconds: Int) {
        context.dataStore.edit {
            it[Keys.rest] = seconds.coerceIn(UserSettings.MIN_REST, UserSettings.MAX_REST)
        }
    }

    suspend fun setVibrate(enabled: Boolean) {
        context.dataStore.edit { it[Keys.vibrate] = enabled }
    }
}
