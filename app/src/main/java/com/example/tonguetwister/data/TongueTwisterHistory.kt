package com.example.tonguetwister.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "tongue_twister_history")
data class TongueTwisterHistory(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val text: String,
    val language: String,
    val timestamp: Long = System.currentTimeMillis()
)
