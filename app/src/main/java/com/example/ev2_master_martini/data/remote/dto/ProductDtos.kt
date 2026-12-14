package com.example.ev2_master_martini.data.remote.dto

import kotlinx.serialization.Serializable

@Serializable
data class ProductDto(
    val id: Long,
    val name: String,
    val category: String,
    val description: String? = null,
    val price: Double,
    val stock: Int
)

@Serializable
data class ProductRequestDto(
    val name: String,
    val category: String,
    val description: String?,
    val price: Double,
    val stock: Int
)
