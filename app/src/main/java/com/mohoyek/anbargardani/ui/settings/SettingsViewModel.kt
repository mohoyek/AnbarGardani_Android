package com.mohoyek.anbargardani.ui.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mohoyek.anbargardani.data.repository.SettingsRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val settingsRepository: SettingsRepository
) : ViewModel() {

    val doubleCountEnabled: StateFlow<Boolean> = settingsRepository.doubleCountEnabled
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), true)

    fun setDoubleCount(enabled: Boolean) {
        viewModelScope.launch {
            settingsRepository.setDoubleCountEnabled(enabled)
        }
    }
}
