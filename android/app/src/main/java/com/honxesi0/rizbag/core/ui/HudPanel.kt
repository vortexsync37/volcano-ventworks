package com.honxesi0.rizbag.core.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.honxesi0.rizbag.core.theme.ChamberSurface
import com.honxesi0.rizbag.core.theme.Coolant

@Composable
fun HudPanel(
    modifier: Modifier = Modifier,
    accent: Color = Coolant,
    container: Color = ChamberSurface.copy(alpha = 0.86f),
    corner: Dp = 18.dp,
    bracketLength: Dp = 16.dp,
    content: @Composable BoxScope.() -> Unit
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(corner),
        color = container,
        border = BorderStroke(1.dp, accent.copy(alpha = 0.24f))
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .drawWithContent {
                    drawContent()
                    val inset = 10.dp.toPx()
                    val length = bracketLength.toPx()
                    val stroke = 1.6f
                    val color = accent.copy(alpha = 0.55f)
                    val right = size.width - inset
                    val bottom = size.height - inset
                    drawLine(color, Offset(inset, inset), Offset(inset + length, inset), stroke)
                    drawLine(color, Offset(inset, inset), Offset(inset, inset + length), stroke)
                    drawLine(color, Offset(right, inset), Offset(right - length, inset), stroke)
                    drawLine(color, Offset(right, inset), Offset(right, inset + length), stroke)
                    drawLine(color, Offset(inset, bottom), Offset(inset + length, bottom), stroke)
                    drawLine(color, Offset(inset, bottom), Offset(inset, bottom - length), stroke)
                    drawLine(color, Offset(right, bottom), Offset(right - length, bottom), stroke)
                    drawLine(color, Offset(right, bottom), Offset(right, bottom - length), stroke)
                },
            content = content
        )
    }
}
