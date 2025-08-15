package com.example.tonguetwister.ui.theme

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign

@Composable
fun TongueTwisterText(modifier: Modifier = Modifier, text: String, fontSize: androidx.compose.ui.unit.TextUnit, fontWeight: FontWeight) {
    val textStyle = TextStyle(
        color = Color.White,
        fontSize = fontSize,
        fontWeight = fontWeight,
        textAlign = TextAlign.Center,
        shadow = Shadow(
            color = Color.Black.copy(alpha = 0.5f),
            offset = Offset(4f, 4f),
            blurRadius = 8f
        )
    )
    Text(
        text = text,
        modifier = modifier,
        style = textStyle
    )
}
