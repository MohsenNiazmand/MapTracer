package com.mohsenniazmand.maptracer.presentation.ui.components

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.sp


/**
 * A reusable composable for label-value pairs using theme typography styles.
 */
@Composable
fun InfoText(
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Text(
        text = buildAnnotatedString {
            withStyle(style = MaterialTheme.typography.titleMedium.toSpanStyle()) {
                append("$label: ")
            }
            withStyle(
                style = MaterialTheme.typography.bodyLarge.toSpanStyle()
                    .copy(color = Color.DarkGray)
            ) {
                append(value)
            }
        },
        fontSize = 12.sp,
        color = Color.Black,
        modifier = modifier.fillMaxWidth()
    )
}

