package com.example.ev2_master_martini.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ev2_master_martini.data.ProductsRepository
import com.example.ev2_master_martini.data.remote.dto.ProductRequestDto
import com.example.ev2_master_martini.model.ProductsUiState
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class ProductsViewModel(
    private val productsRepository: ProductsRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(ProductsUiState())
    val uiState = _uiState.asStateFlow()

    init {
        loadProducts()
    }

    fun loadProducts() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            try {
                val products = productsRepository.getProducts()
                _uiState.update {
                    it.copy(isLoading = false, products = products, errorMessage = null)
                }
            } catch (exception: CancellationException) {
                throw exception
            } catch (_: Exception) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = "No se pudieron cargar los productos. Revisa que Spring Boot y XAMPP estén activos."
                    )
                }
            }
        }
    }

    fun createProduct(product: ProductRequestDto) {
        mutate("Producto creado") {
            productsRepository.createProduct(product)
        }
    }

    fun updateProduct(id: Long, product: ProductRequestDto) {
        mutate("Producto actualizado") {
            productsRepository.updateProduct(id, product)
        }
    }

    fun deleteProduct(id: Long) {
        mutate("Producto eliminado") {
            productsRepository.deleteProduct(id)
        }
    }

    private fun mutate(successMessage: String, operation: suspend () -> Unit) {
        viewModelScope.launch {
            _uiState.update {
                it.copy(isSaving = true, errorMessage = null, successMessage = null)
            }
            try {
                operation()
                val products = productsRepository.getProducts()
                _uiState.update {
                    it.copy(
                        isSaving = false,
                        products = products,
                        errorMessage = null,
                        successMessage = successMessage
                    )
                }
            } catch (exception: CancellationException) {
                throw exception
            } catch (_: Exception) {
                _uiState.update {
                    it.copy(
                        isSaving = false,
                        errorMessage = "No se pudo completar la operación. Revisa los datos y que el backend esté disponible."
                    )
                }
            }
        }
    }
}
