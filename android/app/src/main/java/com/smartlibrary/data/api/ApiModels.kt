@file:OptIn(InternalSerializationApi::class)
@file:Suppress("UnusedImport", "UnusedSymbol", "PropertyName")

package com.smartlibrary.data.api

import kotlinx.serialization.InternalSerializationApi
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class BookResponse(
    val id: Long,
    @SerialName("book_code") val bookCode: String?,
    @SerialName("image_url") val imageUrl: String?,
    val title: String,
    val author: String,
    val description: String?,
    @SerialName("book_qty") val bookQty: Long,
    @SerialName("available_qty") val availableQty: Long,
    val categories: Set<CategoryResponse> = emptySet(),
)

@Serializable
data class CategoryResponse(
    val id: Long,
    @SerialName("category_name") val categoryName: String,
)

@Serializable
data class UserResponse(
    val id: String,
    @SerialName("full_name") val fullName: String,
    val email: String? = null,
    val gender: String? = null,
    @SerialName("phone_number") val phoneNumber: String? = null,
    val role: String,
)

@Serializable
data class BorrowsBooksResponse(
    val id: Long,
    val user: UserResponse? = null,
    val book: BookResponse,
    @SerialName("borrow_date") val borrowDate: String,
    @SerialName("return_date") val returnDate: String,
    val status: String,
)
