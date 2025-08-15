package com.example.tonguetwister.ui

import android.content.Context
import android.content.Intent
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.tonguetwister.data.TongueTwisterFavorite
import com.example.tonguetwister.data.TongueTwisterHistory
import com.example.tonguetwister.model.TongueTwister
import com.example.tonguetwister.preferences.StreakPreferences
import com.example.tonguetwister.repository.TongueTwisterRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class MainViewModel(
    private val repository: TongueTwisterRepository,
    private val streakPrefs: StreakPreferences
) : ViewModel() {

    private val _malayalamTwister = MutableStateFlow<TongueTwister?>(null)
    val malayalamTwister: StateFlow<TongueTwister?> = _malayalamTwister

    private val _englishTwister = MutableStateFlow<TongueTwister?>(null)
    val englishTwister: StateFlow<TongueTwister?> = _englishTwister

    private val _isFlipped = MutableStateFlow(false)
    val isFlipped: StateFlow<Boolean> = _isFlipped

    private val _selectedDifficulty = MutableStateFlow<String?>(null)
    val selectedDifficulty: StateFlow<String?> = _selectedDifficulty

    val history: Flow<List<TongueTwisterHistory>> = repository.getHistory()
    val favorites: Flow<List<TongueTwisterFavorite>> = repository.getFavorites()

    val streak: Int get() = streakPrefs.getStreak()

    init {
        streakPrefs.updateStreak()
        viewModelScope.launch {
            _malayalamTwister.value = repository.getDailyTongueTwister("Malayalam")
            _englishTwister.value = repository.getDailyTongueTwister("English")
        }
    }

    fun refreshTwister() {
        viewModelScope.launch {
            if (_isFlipped.value) {
                val currentId = _englishTwister.value?.id
                _englishTwister.value = repository.getNewRandomTwister("English", currentId, _selectedDifficulty.value)
            } else {
                val currentId = _malayalamTwister.value?.id
                _malayalamTwister.value = repository.getNewRandomTwister("Malayalam", currentId, _selectedDifficulty.value)
            }
        }
    }

    fun flipCard() {
        _isFlipped.value = !_isFlipped.value
    }

    fun clearHistory() {
        viewModelScope.launch {
            repository.clearHistory()
        }
    }

    fun setDifficultyFilter(difficulty: String?) {
        _selectedDifficulty.value = difficulty
    }

    fun toggleFavorite(text: String, language: String) = viewModelScope.launch {
        repository.toggleFavorite(text, language)
    }

    fun shareCurrentTwister(context: Context) {
        val twister = if (_isFlipped.value) _englishTwister.value else _malayalamTwister.value
        val text = twister?.text ?: return
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, text)
        }
        context.startActivity(
            Intent.createChooser(intent, null).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
        )
    }
}
