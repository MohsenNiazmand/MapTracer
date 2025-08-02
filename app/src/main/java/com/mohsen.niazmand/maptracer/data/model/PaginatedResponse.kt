package com.mohsen.niazmand.maptracer.data.model

import com.google.gson.annotations.SerializedName

data class PaginatedResponse<T>(
    val totalSpaces: Int,
    val totalPages: Int,
    val currentPage: Int,
    @SerializedName("spaces")
    val items: List<T>
)