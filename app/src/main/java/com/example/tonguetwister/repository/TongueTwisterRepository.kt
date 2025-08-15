package com.example.tonguetwister.repository

import android.content.Context
import com.example.tonguetwister.data.TongueTwisterFavorite
import com.example.tonguetwister.data.TongueTwisterFavoriteDao
import com.example.tonguetwister.data.TongueTwisterHistory
import com.example.tonguetwister.data.TongueTwisterHistoryDao
import com.example.tonguetwister.model.TongueTwister
import com.example.tonguetwister.preferences.DailyTwisterPreferences
import com.example.tonguetwister.util.CsvReader
import kotlinx.coroutines.flow.Flow

class TongueTwisterRepository(
    private val context: Context,
    private val historyDao: TongueTwisterHistoryDao,
    private val favoriteDao: TongueTwisterFavoriteDao,
    private val dailyTwisterPrefs: DailyTwisterPreferences
) {

    private val defaultTwister = TongueTwister("default", "Could not load twister. Check CSV files.")

    private val malayalamTwisters: List<TongueTwister>
    private val englishTwisters: List<TongueTwister>

    init {
        val csvReader = CsvReader(context)
        malayalamTwisters = try {
            csvReader.getTongueTwisters("malayalam_tongue_twisters.csv").ifEmpty { listOf(defaultTwister) }
        } catch (e: Exception) {
            listOf(defaultTwister)
        }
        englishTwisters = try {
            csvReader.getTongueTwisters("english_tongue_twisters.csv").ifEmpty { listOf(defaultTwister) }
        } catch (e: Exception) {
            listOf(defaultTwister)
        }
    }

    suspend fun getDailyTongueTwister(language: String): TongueTwister {
        val twisters = if (language == "Malayalam") malayalamTwisters else englishTwisters
        val todaysId = dailyTwisterPrefs.getTodaysTwisterId(language)

        return if (todaysId != null) {
            twisters.firstOrNull { it.id == todaysId } ?: twisters.random()
        } else {
            val randomTwister = twisters.random()
            dailyTwisterPrefs.saveTodaysTwisterId(language, randomTwister.id)
            saveTwisterToHistory(randomTwister, language)
            randomTwister
        }
    }

    suspend fun getNewRandomTwister(language: String, currentId: String?, difficulty: String? = null): TongueTwister {
        val twisters = if (language == "Malayalam") malayalamTwisters else englishTwisters

        val pool = if (difficulty != null) {
            val filtered = twisters.filter { it.difficulty == difficulty && it.id != currentId }
            filtered.ifEmpty { twisters.filter { it.id != currentId }.ifEmpty { twisters } }
        } else {
            twisters.filter { it.id != currentId }.ifEmpty { twisters }
        }

        val randomTwister = pool.random()
        dailyTwisterPrefs.saveTodaysTwisterId(language, randomTwister.id)
        saveTwisterToHistory(randomTwister, language)
        return randomTwister
    }

    fun getHistory(): Flow<List<TongueTwisterHistory>> {
        return historyDao.getAllHistory()
    }

    fun getFavorites(): Flow<List<TongueTwisterFavorite>> = favoriteDao.getAllFavorites()

    suspend fun toggleFavorite(text: String, language: String) {
        if (favoriteDao.isFavorite(text, language) > 0) {
            favoriteDao.deleteByTextAndLanguage(text, language)
        } else {
            favoriteDao.insert(TongueTwisterFavorite(text = text, language = language))
        }
    }

    private suspend fun saveTwisterToHistory(tongueTwister: TongueTwister, language: String) {
        if (tongueTwister.id != "default") {
            val history = TongueTwisterHistory(
                text = tongueTwister.text,
                language = language
            )
            historyDao.insert(history)
        }
    }

    suspend fun clearHistory() {
        historyDao.clearHistory()
    }
}
