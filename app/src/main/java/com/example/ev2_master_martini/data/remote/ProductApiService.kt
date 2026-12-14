package com.example.ev2_master_martini.data.remote

import com.example.ev2_master_martini.data.remote.dto.ProductDto
import com.example.ev2_master_martini.data.remote.dto.ProductRequestDto
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

interface ProductApiService {

    @GET("api/productos")
    suspend fun getProducts(): List<ProductDto>

    @GET("api/productos/{id}")
    suspend fun getProduct(@Path("id") id: Long): ProductDto

    @POST("api/productos")
    suspend fun createProduct(@Body product: ProductRequestDto): ProductDto

    @PUT("api/productos/{id}")
    suspend fun updateProduct(
        @Path("id") id: Long,
        @Body product: ProductRequestDto
    ): ProductDto

    @DELETE("api/productos/{id}")
    suspend fun deleteProduct(@Path("id") id: Long)
}
