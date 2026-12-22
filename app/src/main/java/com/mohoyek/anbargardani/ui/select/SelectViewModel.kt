package com.mohoyek.anbargardani.ui.select

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mohoyek.anbargardani.data.repository.MockPermissionsRepository
import com.mohoyek.anbargardani.data.repository.SettingsRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

data class SelectOption(val value: Int, val label: String)

@HiltViewModel
class SelectViewModel @Inject constructor(
    private val permissions: MockPermissionsRepository,
    private val settingsRepository: SettingsRepository
) : ViewModel() {

    val companies: List<SelectOption> =
        permissions.companies.map { SelectOption(it.id, it.name) }

    var years by mutableStateOf<List<SelectOption>>(emptyList())
        private set
    var warehouses by mutableStateOf<List<SelectOption>>(emptyList())
        private set

    var company by mutableStateOf<SelectOption?>(null)
        private set
    var year by mutableStateOf<SelectOption?>(null)
        private set
    var warehouse by mutableStateOf<SelectOption?>(null)
        private set

    fun selectCompany(option: SelectOption) {
        if (company == option) return
        company = option
        year = null
        warehouse = null
        warehouses = emptyList()
        years = permissions.years(option.value).map { SelectOption(it, it.toString()) }
    }

    fun selectYear(option: SelectOption) {
        if (year == option) return
        year = option
        warehouse = null
        val currentCompany = company ?: return
        warehouses = permissions.warehouses(currentCompany.value, option.value)
            .map { SelectOption(it.id, it.name) }
    }

    fun selectWarehouse(option: SelectOption) {
        warehouse = option
    }

    fun canContinue(): Boolean = company != null && year != null && warehouse != null

    fun onContinue(onReady: () -> Unit) {
        val c = company ?: return
        val y = year ?: return
        val w = warehouse ?: return
        viewModelScope.launch {
            settingsRepository.saveSelection(c.value, y.value, w.value)
            onReady()
        }
    }
}
