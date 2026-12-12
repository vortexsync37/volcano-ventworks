package com.honxesi0.rizbag.presentation.game.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.honxesi0.rizbag.R
import com.honxesi0.rizbag.core.theme.AmberWarn
import com.honxesi0.rizbag.core.theme.Coolant
import com.honxesi0.rizbag.core.theme.Magma
import com.honxesi0.rizbag.core.theme.PanelDeep
import com.honxesi0.rizbag.core.theme.TextTertiary
import com.honxesi0.rizbag.domain.model.ChamberForecast
import com.honxesi0.rizbag.domain.model.ForecastDepth
import com.honxesi0.rizbag.domain.model.ForecastStatus

@Composable
fun ForecastStrip(
    rows: List<ChamberForecast>,
    depth: ForecastDepth,
    modifier: Modifier = Modifier
) {
    if (rows.isEmpty()) return
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        color = PanelDeep.copy(alpha = 0.88f),
        border = BorderStroke(1.dp, Coolant.copy(alpha = 0.2f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp)
                .semantics { liveRegion = LiveRegionMode.Polite },
            verticalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            Text(
                text = stringResource(R.string.forecast_title),
                style = MaterialTheme.typography.labelSmall,
                fontSize = 9.sp,
                lineHeight = 12.sp,
                color = TextTertiary
            )
            for (row in rows) {
                val accent = when (row.status) {
                    ForecastStatus.BREACH -> Magma
                    ForecastStatus.RISING -> AmberWarn
                    ForecastStatus.STABLE -> Coolant
                }
                val label = when (row.status) {
                    ForecastStatus.BREACH -> stringResource(R.string.forecast_breach)
                    ForecastStatus.RISING -> stringResource(R.string.forecast_rising)
                    ForecastStatus.STABLE -> stringResource(R.string.forecast_stable)
                }
                val readout = if (depth == ForecastDepth.TWO) {
                    stringResource(
                        R.string.forecast_row_deep_fmt,
                        row.code,
                        row.current,
                        row.projected,
                        row.deepProjected
                    )
                } else {
                    stringResource(R.string.forecast_row_fmt, row.code, row.current, row.projected)
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = readout,
                        style = MaterialTheme.typography.labelMedium,
                        fontFamily = FontFamily.Monospace,
                        fontSize = 12.sp,
                        lineHeight = 16.sp,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelSmall,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp,
                        lineHeight = 15.sp,
                        letterSpacing = 1.sp,
                        color = accent
                    )
                }
            }
        }
    }
}
