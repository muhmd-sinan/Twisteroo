package com.example.tonguetwister.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface TongueTwisterFavoriteDao {

    @Query("SELECT * FROM tongue_twister_favorites ORDER BY id DESC")
    fun getAllFavorites(): Flow<List<TongueTwisterFavorite>>

    @Insert
    suspend fun insert(favorite: TongueTwisterFavorite)

    @Query("DELETE FROM tongue_twister_favorites WHERE text = :text AND language = :language")
    suspend fun delete(text: String, language: String)

    @Query("SELECT COUNT(*) FROM tongue_twister_favorites WHERE text = :text AND language = :language")
    suspend fun isFavorite(text: String, language: String): Int
}
