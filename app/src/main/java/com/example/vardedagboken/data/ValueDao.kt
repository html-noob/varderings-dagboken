package com.example.vardedagboken.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface ValueDao {
    @Query("SELECT * FROM values_table ORDER BY createdAt DESC")
    fun getAll(): Flow<List<ValueItem>>

    @Query("SELECT * FROM values_table WHERE isActive = 1")
    suspend fun getActiveValues(): List<ValueItem>

    @Query("SELECT * FROM values_table WHERE id = :id")
    suspend fun getById(id: Long): ValueItem?

    @Insert
    suspend fun insert(value: ValueItem): Long

    @Update
    suspend fun update(value: ValueItem)

    @Delete
    suspend fun delete(value: ValueItem)
}
