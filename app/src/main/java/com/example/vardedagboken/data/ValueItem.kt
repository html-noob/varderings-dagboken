package com.example.vardedagboken.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "values_table")
data class ValueItem(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val description: String = "",
    val isActive: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)
