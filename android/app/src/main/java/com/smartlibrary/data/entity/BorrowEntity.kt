@file:OptIn(InternalSerializationApi::class)

package com.smartlibrary.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.smartlibrary.data.SyncStatus
import kotlinx.serialization.InternalSerializationApi
import kotlinx.serialization.Serializable

@Serializable
@Entity(tableName = "borrows")
data class BorrowEntity(
    @PrimaryKey(autoGenerate = true) val localId: Long = 0,
    val bookId: Long,
    val userId: String,
    val borrowDate: String,
    val returnDate: String,
    val status: String = "BORROWED",
    val syncStatus: SyncStatus = SyncStatus.PENDING_INSERT,
    val remoteId: Long? = null, // Filled after sync
)
