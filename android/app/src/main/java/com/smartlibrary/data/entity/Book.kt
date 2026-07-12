package com.smartlibrary.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "books")
data class Book(
    @PrimaryKey val id: String,
    val title: String,
    val author: String,
    val isbn: String?,
    val categoryId: String,
    val statusId: String,
    val totalStock: Int = 1,
    val borrowedCount: Int = 0,
    val coverUrl: String?,
    val synopsis: String?,
)
