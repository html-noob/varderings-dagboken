package com.example.vardedagboken.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "journal_entries")
data class JournalEntry(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val valueId: Long,
    // Vi sparar namnet separat så att gamla inlägg fortfarande visar rätt
    // värdering även om värderingen senare byter namn eller tas bort.
    val valueNameSnapshot: String,
    val date: String, // format "yyyy-MM-dd"
    val text: String,
    val createdAt: Long = System.currentTimeMillis()
)
