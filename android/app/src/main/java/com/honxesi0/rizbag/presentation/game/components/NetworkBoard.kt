package com.honxesi0.rizbag.presentation.game.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.unit.dp
import com.honxesi0.rizbag.core.config.GameConfig
import com.honxesi0.rizbag.core.theme.Basalt
import com.honxesi0.rizbag.core.theme.Coolant
import com.honxesi0.rizbag.core.theme.Magma
import com.honxesi0.rizbag.core.theme.PanelDeep
import com.honxesi0.rizbag.domain.model.Chamber
import com.honxesi0.rizbag.domain.model.ChamberForecast
import com.honxesi0.rizbag.domain.model.HeatReadout
import com.honxesi0.rizbag.domain.model.neighboursOf
import kotlin.math.floor

@Composable
fun NetworkBoard(
    chambers: List<Chamber>,
    forecasts: List<ChamberForecast>,
    readout: HeatReadout,
    samplingIndex: Int,
    sealArmed: Boolean,
    ventedIndex: Int,
    quakeIndices: List<Int>,
    modifier: Modifier = Modifier,
    onChamberTap: (Int) -> Unit
) {
    val shake by animateFloatAsState(
        targetValue = if (quakeIndices.isEmpty()) 0f else 4f,
        animationSpec = tween(durationMillis = 180, easing = FastOutSlowInEasing),
        label = "boardShake"
    )

    BoxWithConstraints(modifier = modifier, contentAlignment = Alignment.Center) {
        val frame = GameConfig.BOARD_FRAME_DP.dp
        val gap = GameConfig.CELL_GAP_DP.dp
        val limit = minOf(maxWidth, maxHeight).coerceAtMost(GameConfig.BOARD_MAX_DP.dp)
        val cell = floor(((limit - frame * 2 - gap * 2) / GameConfig.GRID_COLS).value).dp
        val board = cell * GameConfig.GRID_COLS + gap * (GameConfig.GRID_COLS - 1) + frame * 2

        Box(
            modifier = Modifier
                .offset(x = shake.dp, y = (-shake).dp)
                .size(board)
                .background(Basalt.copy(alpha = 0.82f), RoundedCornerShape(14.dp))
                .border(1.dp, Coolant.copy(alpha = 0.22f), RoundedCornerShape(14.dp))
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val bracket = 14.dp.toPx()
                val inset = 6.dp.toPx()
                val stroke = 1.5f
                val accent = Coolant.copy(alpha = 0.5f)
                val w = size.width
                val h = size.height
                drawLine(accent, Offset(inset, inset), Offset(inset + bracket, inset), stroke)
                drawLine(accent, Offset(inset, inset), Offset(inset, inset + bracket), stroke)
                drawLine(accent, Offset(w - inset, inset), Offset(w - inset - bracket, inset), stroke)
                drawLine(accent, Offset(w - inset, inset), Offset(w - inset, inset + bracket), stroke)
                drawLine(accent, Offset(inset, h - inset), Offset(inset + bracket, h - inset), stroke)
                drawLine(accent, Offset(inset, h - inset), Offset(inset, h - inset - bracket), stroke)
                drawLine(accent, Offset(w - inset, h - inset), Offset(w - inset - bracket, h - inset), stroke)
                drawLine(accent, Offset(w - inset, h - inset), Offset(w - inset, h - inset - bracket), stroke)

                val framePx = frame.toPx()
                val cellPx = cell.toPx()
                val gapPx = gap.toPx()
                fun centre(index: Int): Offset {
                    val row = index / GameConfig.GRID_COLS
                    val col = index % GameConfig.GRID_COLS
                    return Offset(
                        framePx + col * (cellPx + gapPx) + cellPx / 2f,
                        framePx + row * (cellPx + gapPx) + cellPx / 2f
                    )
                }
                for (chamber in chambers) {
                    for (target in neighboursOf(chamber.index)) {
                        if (target <= chamber.index) continue
                        val targetIncoming = chambers.getOrNull(target)?.incoming ?: 0
                        val hot = targetIncoming > 0 || chamber.incoming > 0
                        drawLine(
                            color = if (hot) Magma.copy(alpha = 0.6f) else PanelDeep,
                            start = centre(chamber.index),
                            end = centre(target),
                            strokeWidth = 2.dp.toPx()
                        )
                    }
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(frame),
                verticalArrangement = Arrangement.spacedBy(gap)
            ) {
                for (row in 0 until GameConfig.GRID_ROWS) {
                    Row(horizontalArrangement = Arrangement.spacedBy(gap)) {
                        for (col in 0 until GameConfig.GRID_COLS) {
                            val index = row * GameConfig.GRID_COLS + col
                            val chamber = chambers.getOrNull(index)
                            if (chamber != null) {
                                ChamberCard(
                                    chamber = chamber,
                                    forecast = forecasts.getOrNull(index),
                                    readout = readout,
                                    sampling = index == samplingIndex,
                                    sealArmed = sealArmed,
                                    flashing = index == ventedIndex,
                                    quaking = quakeIndices.contains(index),
                                    outgoing = neighboursOf(index).size,
                                    size = cell,
                                    onTap = { onChamberTap(index) }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
