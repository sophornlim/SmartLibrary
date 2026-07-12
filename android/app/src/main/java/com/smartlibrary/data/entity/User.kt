package com.smartlibrary.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "users")
data class User(
    @PrimaryKey val id: String,
    val username: String,
    val email: String,
    val fullName: String,
    val password: String,
    val role: String, // "admin", "superuser", or "user"
)
