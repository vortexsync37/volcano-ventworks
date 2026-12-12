package com.honxesi0.rizbag.presentation.game.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.honxesi0.rizbag.core.config.GameConfig
import com.honxesi0.rizbag.core.theme.Coolant
import com.honxesi0.rizbag.core.theme.PanelDeep

@Composable
fun CycleMeter(
    secondsLeft: Int,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(6.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        for (pip in 1..GameConfig.CYCLE_SECONDS) {
            val lit = pip <= secondsLeft
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(6.dp)
                    .background(
                        if (lit) Coolant.copy(alpha = 0.85f) else PanelDeep,
                        RoundedCornerShape(3.dp)
                    )
            )
        }
    }
}
