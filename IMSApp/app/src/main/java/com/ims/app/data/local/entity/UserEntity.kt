package com.ims.app.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "users")
data class UserEntity(
    @PrimaryKey val userId: String,
    val name: String,
    val email: String,
    val password: String,   // plain-text for prototype only
    val role: String,       // "TEACHER" | "STUDENT"
    val batchId: String = "" // only for students
)
