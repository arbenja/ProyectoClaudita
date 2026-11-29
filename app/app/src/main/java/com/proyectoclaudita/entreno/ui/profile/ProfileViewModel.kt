package com.proyectoclaudita.entreno.ui.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.proyectoclaudita.entreno.data.settings.SettingsRepository
import com.proyectoclaudita.entreno.data.settings.UserSettings
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ProfileViewModel @Inject constructor(private val repo: SettingsRepository) : ViewModel() {

    val settings: StateFlow<UserSettings?> =
        repo.settings.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    fun saveProfile(weightText: String, heightText: String) = viewModelScope.launch {
        val weight = weightText.replace(',', '.').toDoubleOrNull()?.takeIf { it in 20.0..400.0 }
        val height = heightText.toIntOrNull()?.takeIf { it in 100..250 }
        repo.setProfile(weight, height)
    }

    fun changeRest(deltaSeconds: Int) = viewModelScope.launch {
        val current = settings.value?.restSeconds ?: UserSettings.DEFAULT_REST
        repo.setRestSeconds(current + deltaSeconds)
    }

    fun setVibrate(enabled: Boolean) = viewModelScope.launch { repo.setVibrate(enabled) }
}
