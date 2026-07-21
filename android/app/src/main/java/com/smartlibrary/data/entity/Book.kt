@file:OptIn(InternalSerializationApi::class)

package com.smartlibrary.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.smartlibrary.data.SyncStatus
import kotlinx.serialization.InternalSerializationApi
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
@Entity(tableName = "books")
data class Book(
    @PrimaryKey val id: Long,
    val title: String,
    val author: String,
    @SerialName("book_code") val bookCode: String?,
    @SerialName("category_id") val categoryId: Long,
    @SerialName("status_id") val statusId: String,
    @SerialName("total_stock") val totalStock: Int = 1,
    @SerialName("available_qty") val availableQty: Int = 1,
    @SerialName("cover_url") val coverUrl: String?,
    val synopsis: String?,
    val syncStatus: SyncStatus = SyncStatus.SYNCED,
)
