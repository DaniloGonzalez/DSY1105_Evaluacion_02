package com.example.ev2_master_martini.data

import com.example.ev2_master_martini.data.remote.ProductApiService
import com.example.ev2_master_martini.data.remote.dto.ProductDto
import com.example.ev2_master_martini.data.remote.dto.ProductRequestDto

class ProductsRepository(
    private val api: ProductApiService
) {
    suspend fun getProducts(): List<ProductDto> = api.getProducts()

    suspend fun createProduct(product: ProductRequestDto): ProductDto =
        api.createProduct(product)

    suspend fun updateProduct(id: Long, product: ProductRequestDto): ProductDto =
        api.updateProduct(id, product)

    suspend fun deleteProduct(id: Long) {
        api.deleteProduct(id)
    }
}
