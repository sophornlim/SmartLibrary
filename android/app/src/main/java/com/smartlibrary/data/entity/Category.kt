@file:OptIn(InternalSerializationApi::class)

package com.smartlibrary.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import kotlinx.serialization.InternalSerializationApi
import kotlinx.serialization.Serializable

@Serializable
@Entity(tableName = "categories")
data class Category(
    @PrimaryKey val id: Long,
    val name: String,
    val icon: String? = null,
)
