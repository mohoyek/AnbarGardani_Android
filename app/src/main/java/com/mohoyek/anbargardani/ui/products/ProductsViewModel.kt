package com.mohoyek.anbargardani.ui.products

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mohoyek.anbargardani.data.local.entity.ProductEntity
import com.mohoyek.anbargardani.data.repository.ProductRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ProductsViewModel @Inject constructor(
    private val productRepository: ProductRepository
) : ViewModel() {

    private val query = MutableStateFlow("")
    val searchQuery: StateFlow<String> = query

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
        viewModelScope.launch { productRepository.seedIfNeeded() }
    }

    fun onQueryChange(value: String) {
        query.value = value
    }

    fun refresh() {
        viewModelScope.launch { productRepository.reseed() }
    }
}
