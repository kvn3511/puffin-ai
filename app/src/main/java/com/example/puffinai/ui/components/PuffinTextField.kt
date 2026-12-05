package com.example.puffinai.ui.components

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun PuffinTextField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier,
    minLines: Int = 3
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        placeholder = { Text(placeholder, color = Color(0xFF6E6E73), fontSize = 13.5.sp) },
        modifier = modifier,
        minLines = minLines,
        shape = RoundedCornerShape(14.dp),
        keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
        colors = OutlinedTextFieldDefaults.colors(
            focusedContainerColor = Color(0xFF141618),
            unfocusedContainerColor = Color(0xFF141618),
            focusedBorderColor = Color(0x33FFFFFF),
            unfocusedBorderColor = Color(0x1FFFFFFF),
            cursorColor = Color(0xFF28638A),
            focusedTextColor = Color.White,
            unfocusedTextColor = Color.White,
        )
    )
}