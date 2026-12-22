package com.mohoyek.anbargardani.ui.menu

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mohoyek.anbargardani.data.repository.MockPermissionsRepository
import com.mohoyek.anbargardani.data.repository.SettingsRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

data class MenuHeader(val company: String, val details: String)

@HiltViewModel
class MenuViewModel @Inject constructor(
    settingsRepository: SettingsRepository,
    permissions: MockPermissionsRepository
) : ViewModel() {

    val header: StateFlow<MenuHeader> = settingsRepository.selection
        .map { sel ->
            val company = permissions.companyName(sel.companyId) ?: ""
            val year = sel.fiscalYear?.let { "سال $it" } ?: ""
            val warehouse = permissions.warehouseName(sel.companyId, sel.warehouseId) ?: ""
            MenuHeader(company = company, details = listOf(year, warehouse).filter { it.isNotEmpty() }.joinToString(" - "))
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), MenuHeader("", ""))
}
