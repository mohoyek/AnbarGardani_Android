package com.mohoyek.anbargardani.ui.select

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mohoyek.anbargardani.data.repository.CountRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

data class SelectOption(val value: Int, val label: String)

@HiltViewModel
class SelectViewModel @Inject constructor(
    private val countRepository: CountRepository
) : ViewModel() {

    val companies = listOf(
        SelectOption(4, "راینو"),
        SelectOption(5, "شرکت دوم")
    )
    val years = listOf(
        SelectOption(1404, "1404"),
        SelectOption(1405, "1405")
    )
    val warehouses = listOf(
        SelectOption(1, "سيلو يک"),
        SelectOption(2, "سيلو دو"),
        SelectOption(3, "انبار سوم")
    )

    var company by mutableStateOf(companies.first())
        private set
    var year by mutableStateOf(years.first())
        private set
    var warehouse by mutableStateOf(warehouses.first())
        private set

    fun selectCompany(option: SelectOption) { company = option }
    fun selectYear(option: SelectOption) { year = option }
    fun selectWarehouse(option: SelectOption) { warehouse = option }

    fun onContinue(onReady: (company: Int, year: Int, warehouse: Int) -> Unit) {
        viewModelScope.launch {
            countRepository.getOrCreateSession(company.value, year.value, warehouse.value)
            onReady(company.value, year.value, warehouse.value)
        }
    }
}
