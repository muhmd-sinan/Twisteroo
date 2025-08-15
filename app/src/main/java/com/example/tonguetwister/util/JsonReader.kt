
package com.example.tonguetwister.util

import android.content.Context
import com.example.tonguetwister.model.TongueTwister
import org.json.JSONArray

class JsonReader(private val context: Context) {

    fun getTongueTwisters(fileName: String): List<TongueTwister> {
        val tongueTwisters = mutableListOf<TongueTwister>()
        val jsonString = context.assets.open(fileName).bufferedReader().use { it.readText() }
        val jsonArray = JSONArray(jsonString)

        for (i in 0 until jsonArray.length()) {
            val jsonObject = jsonArray.getJSONObject(i)
            val id = jsonObject.getString("id")
            val text = jsonObject.getString("text")
            tongueTwisters.add(TongueTwister(id, text))
        }

        return tongueTwisters
    }
}
