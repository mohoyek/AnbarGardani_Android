package com.mohoyek.anbargardani.ui.products

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import com.mohoyek.anbargardani.data.repository.MockProductRepository
import com.mohoyek.anbargardani.domain.model.Product
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class ProductsViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    productRepository: MockProductRepository
) : ViewModel() {

    val company: Int = savedStateHandle.get<String>("company")?.toIntOrNull() ?: 4
    val year: Int = savedStateHandle.get<String>("year")?.toIntOrNull() ?: 1405
    val warehouse: Int = savedStateHandle.get<String>("warehouse")?.toIntOrNull() ?: 1

    val products: List<Product> = productRepository.getProducts()
}
