package com.honxesi0.rizbag.presentation.game.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.honxesi0.rizbag.R
import com.honxesi0.rizbag.core.theme.AmberWarn
import com.honxesi0.rizbag.core.theme.ChamberSurface
import com.honxesi0.rizbag.core.theme.Coolant
import com.honxesi0.rizbag.core.theme.CriticalRed
import com.honxesi0.rizbag.core.theme.Magma
import com.honxesi0.rizbag.core.theme.Mint
import com.honxesi0.rizbag.core.theme.PanelDeep
import com.honxesi0.rizbag.core.theme.TextPrimary
import com.honxesi0.rizbag.core.theme.TextTertiary
import com.honxesi0.rizbag.core.theme.heatRamp
import com.honxesi0.rizbag.core.ui.GaugeBar
import com.honxesi0.rizbag.domain.model.Chamber
import com.honxesi0.rizbag.domain.model.ChamberForecast
import com.honxesi0.rizbag.domain.model.ForecastStatus
import com.honxesi0.rizbag.domain.model.HeatReadout

@Composable
fun ChamberCard(
    chamber: Chamber,
    forecast: ChamberForecast?,
    readout: HeatReadout,
    sampling: Boolean,
    sealArmed: Boolean,
    flashing: Boolean,
    quaking: Boolean,
    outgoing: Int,
    size: Dp,
    onTap: () -> Unit
) {
    val ramp = heatRamp(chamber.heatRatio)
    val borderTarget = when {
        flashing -> Magma
        quaking -> CriticalRed
        sampling -> Coolant
        chamber.radiator -> Coolant.copy(alpha = 0.5f)
        else -> ramp.copy(alpha = 0.55f)
    }
    val borderColor by animateColorAsState(
        targetValue = borderTarget,
        animationSpec = tween(durationMillis = 320, easing = FastOutSlowInEasing),
        label = "chamberBorder"
    )
    val heatRatio by animateFloatAsState(
        targetValue = chamber.heatRatio,
        animationSpec = tween(durationMillis = 300, easing = FastOutSlowInEasing),
        label = "chamberHeat"
    )

    val statusLabel = when {
        chamber.radiator -> stringResource(R.string.forecast_stable)
        forecast?.status == ForecastStatus.BREACH -> stringResource(R.string.forecast_breach)
        forecast?.status == ForecastStatus.RISING -> stringResource(R.string.forecast_rising)
        else -> stringResource(R.string.forecast_stable)
    }
    val description = if (chamber.radiator) {
        stringResource(R.string.state_radiator_fmt, chamber.incoming)
    } else {
        stringResource(R.string.state_chamber_fmt, chamber.heat, chamber.heatLimit, statusLabel)
    }

    Surface(
        shape = RoundedCornerShape(12.dp),
        color = ChamberSurface.copy(alpha = 0.92f),
        border = BorderStroke(if (sampling || flashing) 2.dp else 1.dp, borderColor),
        modifier = Modifier
            .size(size)
            .semantics { stateDescription = description }
            .clickable(onClick = onTap)
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            if (sealArmed && !chamber.radiator) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(4.dp)
                        .border(1.dp, Coolant.copy(alpha = 0.7f), RoundedCornerShape(9.dp))
                )
            }
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 8.dp, vertical = 7.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                if (chamber.sealActive) {
                    Badge(
                        text = stringResource(R.string.game_sealed),
                        accent = Mint,
                        modifier = Modifier.align(Alignment.CenterHorizontally)
                    )
                } else if (sampling) {
                    Badge(
                        text = stringResource(R.string.game_sampling),
                        accent = Coolant,
                        modifier = Modifier.align(Alignment.CenterHorizontally)
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = chamber.code,
                        style = MaterialTheme.typography.labelMedium,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        lineHeight = 16.sp,
                        color = if (chamber.radiator) Coolant else ramp
                    )
                    Image(
                        painter = painterResource(
                            if (chamber.radiator) R.drawable.sprite_3 else R.drawable.sprite_2
                        ),
                        contentDescription = if (chamber.radiator) {
                            stringResource(R.string.cd_radiator)
                        } else {
                            stringResource(R.string.cd_instrument_fmt, chamber.name)
                        },
                        contentScale = ContentScale.Fit,
                        modifier = Modifier.size(22.dp)
                    )
                }

                if (chamber.radiator) {
                    Text(
                        text = chamber.incoming.toString(),
                        style = MaterialTheme.typography.labelMedium,
                        fontFamily = FontFamily.Monospace,
                        fontSize = 18.sp,
                        lineHeight = 22.sp,
                        color = Coolant
                    )
                } else if (readout == HeatReadout.NUMBERS) {
                    Text(
                        text = stringResource(R.string.game_heat_fmt, chamber.heat, chamber.heatLimit),
                        style = MaterialTheme.typography.labelMedium,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold,
                        fontSize = 17.sp,
                        lineHeight = 20.sp,
                        color = ramp
                    )
                } else {
                    GaugeBar(
                        ratio = heatRatio,
                        color = ramp,
                        barHeight = 10.dp
                    )
                }

                if (!chamber.radiator) {
                    GaugeBar(
                        ratio = chamber.pressureRatio,
                        color = Coolant.copy(alpha = 0.8f),
                        barHeight = 6.dp,
                        track = PanelDeep,
                        marker = 0.7f
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    ForecastChip(chamber = chamber, forecast = forecast)
                    if (!chamber.radiator && outgoing > 0) {
                        Text(
                            text = stringResource(R.string.game_out_fmt, outgoing),
                            style = MaterialTheme.typography.labelSmall,
                            fontFamily = FontFamily.Monospace,
                            fontSize = 9.sp,
                            lineHeight = 12.sp,
                            letterSpacing = 0.5.sp,
                            color = TextTertiary
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ForecastChip(chamber: Chamber, forecast: ChamberForecast?) {
    if (chamber.radiator || forecast == null) {
        Box(modifier = Modifier.height(16.dp))
        return
    }
    val delta = forecast.delta
    if (forecast.status != ForecastStatus.BREACH && delta == 0) {
        Box(modifier = Modifier.height(16.dp))
        return
    }
    val accent = when {
        forecast.status == ForecastStatus.BREACH -> Magma
        delta > 0 -> AmberWarn
        else -> Coolant
    }
    val label = when {
        forecast.status == ForecastStatus.BREACH -> stringResource(R.string.game_chip_breach)
        delta > 0 -> stringResource(R.string.game_chip_rise_fmt, delta)
        else -> stringResource(R.string.game_chip_fall_fmt, -delta)
    }
    Box(
        modifier = Modifier
            .height(16.dp)
            .background(accent.copy(alpha = 0.18f), RoundedCornerShape(4.dp))
            .padding(horizontal = 5.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            fontFamily = FontFamily.Monospace,
            fontSize = 9.sp,
            lineHeight = 12.sp,
            letterSpacing = 0.5.sp,
            color = accent
        )
    }
}

@Composable
private fun Badge(text: String, accent: Color, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .background(accent.copy(alpha = 0.24f), RoundedCornerShape(4.dp))
            .padding(horizontal = 5.dp, vertical = 1.dp)
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            fontSize = 8.sp,
            lineHeight = 11.sp,
            letterSpacing = 0.5.sp,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            color = TextPrimary
        )
    }
}
