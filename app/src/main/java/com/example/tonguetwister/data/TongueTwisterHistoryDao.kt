package com.example.tonguetwister.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface TongueTwisterHistoryDao {
    @Query("SELECT * FROM tongue_twister_history ORDER BY id DESC")
    fun getAllHistory(): Flow<List<TongueTwisterHistory>>

    @Insert
    suspend fun insert(tongueTwisterHistory: TongueTwisterHistory)

    @Query("DELETE FROM tongue_twister_history")
    suspend fun clearHistory()
}
