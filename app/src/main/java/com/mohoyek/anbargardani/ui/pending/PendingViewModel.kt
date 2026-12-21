package com.mohoyek.anbargardani.ui.pending

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mohoyek.anbargardani.data.local.entity.CountLineEntity
import com.mohoyek.anbargardani.data.repository.CountRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

@HiltViewModel
class PendingViewModel @Inject constructor(
    countRepository: CountRepository
) : ViewModel() {

    val lines: StateFlow<List<CountLineEntity>> = countRepository.observeLines()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())
}
