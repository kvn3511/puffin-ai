package com.example.puffinai.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import kotlinx.coroutines.launch

@Composable
fun FadeInText(
    text: String,
    modifier: Modifier = Modifier,
    color: Color = Color.Unspecified,
    style: TextStyle = LocalTextStyle.current,
    fontSize: androidx.compose.ui.unit.TextUnit = style.fontSize,
    lineHeight: androidx.compose.ui.unit.TextUnit = style.lineHeight,
    fontWeight: FontWeight? = style.fontWeight
) {
    val resolvedColor = if (color == Color.Unspecified) style.color else color
    val words = remember(text) { text.split(Regex("(?<=\\s)|(?=\\s)")).filter { it.isNotEmpty() } }

    val animatables = remember { mutableStateListOf<Animatable<Float, *>>() }
    val scope = rememberCoroutineScope()

    LaunchedEffect(words.size) {
        val newCount = words.size - animatables.size
        if (newCount > 0) {
            val startIndex = animatables.size
            repeat(newCount) { animatables.add(Animatable(0f)) }
            (startIndex until words.size).forEach { index ->
                scope.launch {
                    animatables[index].animateTo(
                        targetValue = 1f,
                        animationSpec = tween(durationMillis = 300, delayMillis = (index * 15).coerceAtMost(600))
                    )
                }
            }
        }
    }

    val annotated = buildAnnotatedString {
        words.forEachIndexed { index, word ->
            val alpha = animatables.getOrNull(index)?.value ?: 0f
            withStyle(SpanStyle(color = resolvedColor.copy(alpha = alpha))) {
                append(word)
            }
        }
    }
    Text(text = annotated, fontSize = fontSize, lineHeight = lineHeight, fontWeight = fontWeight, style = style.copy(color = resolvedColor), modifier = modifier)
}
