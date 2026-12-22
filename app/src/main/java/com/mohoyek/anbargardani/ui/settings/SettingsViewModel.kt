package com.mohoyek.anbargardani.ui.settings

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mohoyek.anbargardani.data.remote.SqlSession
import com.mohoyek.anbargardani.data.repository.CountRepository
import com.mohoyek.anbargardani.data.repository.ProductRepository
import com.mohoyek.anbargardani.data.repository.SettingsRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val settingsRepository: SettingsRepository,
    private val countRepository: CountRepository,
    private val productRepository: ProductRepository,
    private val sqlSession: SqlSession
) : ViewModel() {

    val twoUnitMode: StateFlow<Boolean> = settingsRepository.twoUnitMode
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), false)

    var server by mutableStateOf("")
        private set

    init {
        viewModelScope.launch {
            server = settingsRepository.server.first()
        }
    }

    fun setTwoUnit(enabled: Boolean) {
        viewModelScope.launch { settingsRepository.setTwoUnitMode(enabled) }
    }

    fun onServerChange(value: String) {
        server = value
        viewModelScope.launch { settingsRepository.setServer(value) }
    }

    fun clearAll(onDone: () -> Unit) {
        viewModelScope.launch {
            countRepository.clearAll()
            productRepository.clear()
            settingsRepository.clearAll()
            sqlSession.clear()
            server = SettingsRepository.DEFAULT_SERVER
            onDone()
        }
    }
}
