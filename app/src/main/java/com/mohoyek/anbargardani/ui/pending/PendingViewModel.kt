package com.mohoyek.anbargardani.ui.pending

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mohoyek.anbargardani.data.local.entity.CountLineEntity
import com.mohoyek.anbargardani.data.repository.CountRepository
import com.mohoyek.anbargardani.util.NetworkMonitor
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

enum class SubmitStatus { IDLE, LOADING, SUCCESS, OFFLINE }

@HiltViewModel
class PendingViewModel @Inject constructor(
    private val countRepository: CountRepository,
    private val networkMonitor: NetworkMonitor
) : ViewModel() {

    val lines: StateFlow<List<CountLineEntity>> = countRepository.observeLines()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    var submitStatus by mutableStateOf(SubmitStatus.IDLE)
        private set

    fun submit(line: CountLineEntity) {
        viewModelScope.launch {
            if (!networkMonitor.isOnline()) {
                submitStatus = SubmitStatus.OFFLINE
                return@launch
            }
            submitStatus = SubmitStatus.LOADING
            delay(500)
            val shFactor = (1000..9999).random()
            countRepository.updateStatus(line.id, "SUBMITTED", shFactor)
            submitStatus = SubmitStatus.SUCCESS
        }
    }

    fun acknowledge() {
        submitStatus = SubmitStatus.IDLE
    }

    fun delete(line: CountLineEntity) {
        viewModelScope.launch { countRepository.deleteLine(line.id) }
    }
}
