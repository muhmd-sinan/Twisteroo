package com.example.tonguetwister.ui.theme

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.TextUnit
import kotlinx.coroutines.delay

@Composable
fun AnimatingText(text: String, modifier: Modifier = Modifier, fontSize: TextUnit, fontWeight: FontWeight) {
    var displayedText by remember { mutableStateOf(text) }
    var hasAnimatedIn by remember { mutableStateOf(false) }

    LaunchedEffect(key1 = text) {
        // Only run the animation if the text has actually changed since the last composition
        if (displayedText == text && hasAnimatedIn) {
            return@LaunchedEffect
        }

        val originalText = text
        val sourceChars = originalText.filter { !it.isWhitespace() }
        val charPool = if (sourceChars.isNotEmpty()) sourceChars.toList() else ('a'..'z').toList()
        val duration = 500L
        val steps = originalText.length.coerceAtLeast(1)
        val delayPerStep = duration / (steps * 2) // Divide by 2 for a quick scramble + reveal

        // Scramble phase
        for (i in 0 until steps) {
            val scramblingText = displayedText.toMutableList()
            for (j in i until steps) {
                if (!originalText[j].isWhitespace()) {
                    scramblingText[j] = charPool.random()
                }
            }
            displayedText = scramblingText.joinToString("")
            delay(delayPerStep)
        }

        // Reveal phase
        for (i in 0 until steps) {
            val revealedText = originalText.substring(0, i + 1)
            displayedText = revealedText + displayedText.substring(i + 1)
            delay(delayPerStep)
        }
        hasAnimatedIn = true
    }

    TongueTwisterText(modifier = modifier, text = displayedText, fontSize = fontSize, fontWeight = fontWeight)
}
