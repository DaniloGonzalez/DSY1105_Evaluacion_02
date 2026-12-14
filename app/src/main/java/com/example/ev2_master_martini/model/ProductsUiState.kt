package com.example.ev2_master_martini.model

import com.example.ev2_master_martini.data.remote.dto.ProductDto

data class ProductsUiState(
    val isLoading: Boolean = true,
    val isSaving: Boolean = false,
    val products: List<ProductDto> = emptyList(),
    val errorMessage: String? = null,
    val successMessage: String? = null
)
