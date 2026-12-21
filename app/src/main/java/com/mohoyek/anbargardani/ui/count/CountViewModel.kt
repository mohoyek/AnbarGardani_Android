package com.mohoyek.anbargardani.ui.count

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mohoyek.anbargardani.data.repository.CountRepository
import com.mohoyek.anbargardani.data.repository.MockProductRepository
import com.mohoyek.anbargardani.data.repository.SettingsRepository
import com.mohoyek.anbargardani.domain.model.Product
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

@HiltViewModel
class CountViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    productRepository: MockProductRepository,
    private val countRepository: CountRepository,
    settingsRepository: SettingsRepository
) : ViewModel() {

    private val idKala: Int = savedStateHandle.get<String>("idKala")?.toIntOrNull() ?: 0
    val product: Product? = productRepository.findById(idKala)

    var count1 by mutableStateOf("")
    var count2 by mutableStateOf("")
    var description by mutableStateOf("")
    var error by mutableStateOf<String?>(null)
        private set

    val doubleCountEnabled: StateFlow<Boolean> = settingsRepository.doubleCountEnabled
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), true)

    fun clearError() {
        error = null
    }

    suspend fun save(): Boolean {
        val product = product ?: return false
        val c1 = count1.trim().toDoubleOrNull()
        if (c1 == null) {
            error = "شمارش ۱ را وارد کنید"
            return false
        }
        val c2 = if (doubleCountEnabled.value) count2.trim().toDoubleOrNull() else null
        countRepository.saveLine(
            product = product,
            count1 = c1,
            count2 = c2,
            description = description
        )
        return true
    }
}
