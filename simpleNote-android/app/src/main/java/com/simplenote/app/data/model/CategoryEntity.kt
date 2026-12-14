package com.simplenote.app.data.model

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "categories")
data class CategoryEntity(
    @PrimaryKey
    val id: String,
    val name: String,
    val icon: String = "sparkles",
    val isDefault: Boolean = false,
    @ColumnInfo(defaultValue = "expense")
    val type: String = "expense",
    val updatedAt: String? = null,
    val deletedAt: String? = null,
    @ColumnInfo(defaultValue = "0")
    val isDirty: Boolean = false
)
