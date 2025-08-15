package com.example.tonguetwister.util

import android.content.Context
import com.example.tonguetwister.model.TongueTwister
import java.io.BufferedReader
import java.io.InputStreamReader

class CsvReader(private val context: Context) {

    fun getTongueTwisters(fileName: String): List<TongueTwister> {
        val tongueTwisters = mutableListOf<TongueTwister>()
        val inputStream = context.assets.open(fileName)
        val reader = BufferedReader(InputStreamReader(inputStream))

        reader.useLines { lines ->
            lines.drop(1) // Skip the header row
                .forEach { line ->
                    val tokens = line.split(",", limit = 3)
                    if (tokens.size >= 2) {
                        val id = tokens[0].trim()
                        val text = tokens[1].trim()
                        if (id.isBlank() || text.isBlank()) return@forEach
                        val difficulty = if (tokens.size >= 3) tokens[2].trim() else "Medium"
                        tongueTwisters.add(TongueTwister(id, text, difficulty))
                    }
                }
        }
        return tongueTwisters
    }
}
