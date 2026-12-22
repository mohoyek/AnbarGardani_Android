package com.mohoyek.anbargardani.ui.products

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mohoyek.anbargardani.data.local.entity.ProductEntity
import com.mohoyek.anbargardani.data.repository.ProductRepository
import com.mohoyek.anbargardani.data.repository.Selection
import com.mohoyek.anbargardani.data.repository.SettingsRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ProductsViewModel @Inject constructor(
    private val productRepository: ProductRepository,
    private val settingsRepository: SettingsRepository
) : ViewModel() {

    private val query = MutableStateFlow("")
    val searchQuery: StateFlow<String> = query

    var syncing by mutableStateOf(false)
        private set
    var error by mutableStateOf<String?>(null)
        private set

    val products: StateFlow<List<ProductEntity>> =
        combine(productRepository.observeProducts(), query) { list, q ->
            val term = q.trim()
            if (term.isEmpty()) {
                list
            } else {
                list.filter { product ->
                    product.nameKala?.contains(term, ignoreCase = true) == true ||
                        product.codeSpeed?.contains(term, ignoreCase = true) == true
                }
            }
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    init {
        viewModelScope.launch { syncFromSelection() }
    }

    fun onQueryChange(value: String) {
        query.value = value
    }

    fun refresh() {
        viewModelScope.launch { syncFromSelection() }
    }

    private suspend fun syncFromSelection() {
        val selection = settingsRepository.selection.first()
        val companyId = selection.companyId
        val fiscalYear = selection.fiscalYear
        val warehouseId = selection.warehouseId
        if (companyId == null || fiscalYear == null || warehouseId == null) {
            error = "شرکت، سال مالی و انبار را انتخاب کنید"
            return
        }
        sync(selection)
    }

    private suspend fun sync(selection: Selection) {
        val companyId = selection.companyId ?: return
        val fiscalYear = selection.fiscalYear ?: return
        val warehouseId = selection.warehouseId ?: return
        syncing = true
        error = null
        try {
            productRepository.syncFromServer(companyId, fiscalYear, warehouseId)
        } catch (e: Exception) {
            error = "خطا در دریافت کالاها: ${e.message?.takeIf { it.isNotBlank() } ?: e.javaClass.simpleName}"
        } finally {
            syncing = false
        }
    }
}
