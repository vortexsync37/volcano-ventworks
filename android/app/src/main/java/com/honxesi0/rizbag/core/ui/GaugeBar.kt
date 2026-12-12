package com.honxesi0.rizbag.core.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.honxesi0.rizbag.core.theme.PanelDeep

@Composable
fun GaugeBar(
    ratio: Float,
    color: Color,
    modifier: Modifier = Modifier,
    barHeight: Dp = 10.dp,
    track: Color = PanelDeep,
    marker: Float = -1f
) {
    val clamped = ratio.coerceIn(0f, 1f)
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(barHeight)
            .background(track, RoundedCornerShape(barHeight / 2))
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth(clamped)
                .fillMaxHeight()
                .background(
                    Brush.horizontalGradient(listOf(color.copy(alpha = 0.7f), color)),
                    RoundedCornerShape(barHeight / 2)
                )
        )
        if (marker > 0f && marker < 1f) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(marker)
                    .fillMaxHeight(),
                contentAlignment = Alignment.CenterEnd
            ) {
                Box(
                    modifier = Modifier
                        .width(1.5.dp)
                        .fillMaxHeight()
                        .background(Color.White.copy(alpha = 0.8f))
                )
            }
        }
    }
}
