package com.example.ui.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.unit.dp

@Composable
fun SfxIcon(
    enabled: Boolean,
    tint: Color,
    contentDescription: String?,
    modifier: Modifier = Modifier
) {
    Icon(
        imageVector = Icons.Rounded.GraphicEq,
        contentDescription = contentDescription,
        tint = tint,
        modifier = modifier.drawWithContent {
            drawContent()
            if (!enabled) {
                val stroke = 2.dp.toPx()
                val inset = size.minDimension * 0.14f
                drawLine(
                    color = tint,
                    start = Offset(inset, inset),
                    end = Offset(size.width - inset, size.height - inset),
                    strokeWidth = stroke,
                    cap = StrokeCap.Round
                )
            }
        }
    )
}
