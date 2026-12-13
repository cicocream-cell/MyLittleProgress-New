
package com.mylittleprogress

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "habits")
data class Habit(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,

    val name: String,

    val category: String = "Umum",

    val isActive: Boolean = true,

    val createdAt: Long = System.currentTimeMillis()
)
