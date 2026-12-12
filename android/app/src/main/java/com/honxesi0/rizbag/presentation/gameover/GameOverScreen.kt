package com.honxesi0.rizbag.presentation.gameover

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.honxesi0.rizbag.R
import com.honxesi0.rizbag.core.di.AppViewModelFactory
import com.honxesi0.rizbag.core.theme.ChamberSurface
import com.honxesi0.rizbag.core.theme.Coolant
import com.honxesi0.rizbag.core.theme.Magma
import com.honxesi0.rizbag.core.theme.Mint
import com.honxesi0.rizbag.core.theme.TextPrimary
import com.honxesi0.rizbag.core.theme.TextSecondary
import com.honxesi0.rizbag.core.theme.TextTertiary
import com.honxesi0.rizbag.core.ui.PrimaryButton
import com.honxesi0.rizbag.core.ui.SecondaryButton
import com.honxesi0.rizbag.core.ui.StatCard
import com.honxesi0.rizbag.core.ui.StationBackdrop
import com.honxesi0.rizbag.domain.model.RunResult

@Composable
fun GameOverRoute(
    result: RunResult,
    onPlayAgain: () -> Unit,
    onMenu: () -> Unit
) {
    val gameOverViewModel: GameOverViewModel = viewModel(factory = AppViewModelFactory)
    val state by gameOverViewModel.state.collectAsStateWithLifecycle()

    LaunchedEffect(result) {
        gameOverViewModel.refresh()
    }

    GameOverScreen(
        result = result,
        state = state,
        onPlayAgain = onPlayAgain,
        onMenu = onMenu
    )
}

@Composable
private fun GameOverScreen(
    result: RunResult,
    state: GameOverUiState,
    onPlayAgain: () -> Unit,
    onMenu: () -> Unit
) {
    var entered by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        entered = true
    }
    val reveal by animateFloatAsState(
        targetValue = if (entered) 1f else 0f,
        animationSpec = tween(durationMillis = 360, easing = FastOutSlowInEasing),
        label = "resultReveal"
    )

    val accent = if (result.won) Coolant else Magma
    val overlay = if (result.won) {
        listOf(Color(0xCC0A0A0F), Color(0x9900F5FF), Color(0xE60A0A0F))
    } else {
        listOf(Color(0xCC0A0A0F), Color(0x99FF4D1C), Color(0xE60A0A0F))
    }

    val title = if (result.won) {
        stringResource(R.string.result_win_title)
    } else {
        stringResource(R.string.result_loss_title)
    }
    val body = if (result.won) {
        stringResource(R.string.result_win_body)
    } else {
        stringResource(R.string.result_loss_body_fmt, result.failedCode, result.cyclesHeld + 1)
    }

    StationBackdrop(overlay = overlay, glow = accent) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .padding(horizontal = 16.dp)
                .padding(top = 24.dp, bottom = 20.dp)
                .alpha(reveal),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.displaySmall,
                fontSize = 30.sp,
                lineHeight = 36.sp,
                fontWeight = FontWeight.ExtraBold,
                textAlign = TextAlign.Center,
                color = TextPrimary,
                modifier = Modifier
                    .fillMaxWidth()
                    .semantics { liveRegion = LiveRegionMode.Polite }
            )
            Text(
                text = body,
                style = MaterialTheme.typography.bodyMedium,
                fontSize = 13.sp,
                lineHeight = 18.sp,
                letterSpacing = 1.sp,
                textAlign = TextAlign.Center,
                color = TextSecondary,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 12.dp)
            )

            Image(
                painter = painterResource(
                    if (result.won) R.drawable.sprite_5 else R.drawable.sprite_4
                ),
                contentDescription = stringResource(
                    if (result.won) R.string.cd_core else R.string.cd_plume
                ),
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .padding(top = 16.dp)
                    .weight(1f)
                    .fillMaxHeight()
            )

            if (!result.won && result.failedName.isNotEmpty()) {
                BreachReport(
                    name = result.failedName,
                    limit = result.failedLimit,
                    modifier = Modifier.padding(top = 8.dp)
                )
            }

            ResultStats(
                result = result,
                modifier = Modifier.padding(top = 12.dp)
            )

            if (state.bestCycles > 0) {
                Text(
                    text = if (result.newBest) {
                        stringResource(R.string.result_new_best)
                    } else {
                        stringResource(R.string.result_best_fmt, state.bestCycles)
                    },
                    style = MaterialTheme.typography.labelSmall,
                    fontFamily = FontFamily.Monospace,
                    fontSize = 11.sp,
                    lineHeight = 15.sp,
                    letterSpacing = 2.sp,
                    textAlign = TextAlign.Center,
                    color = if (result.newBest) accent else TextTertiary,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 14.dp)
                )
            }

            PrimaryButton(
                text = stringResource(R.string.play_again),
                onClick = onPlayAgain,
                icon = R.drawable.ic_play,
                modifier = Modifier.padding(top = 16.dp)
            )

            SecondaryButton(
                text = stringResource(R.string.menu),
                onClick = onMenu,
                icon = R.drawable.icon_home,
                iconTinted = false,
                height = 52,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 12.dp)
            )
        }
    }
}

@Composable
private fun BreachReport(name: String, limit: Int, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .height(72.dp),
        shape = RoundedCornerShape(14.dp),
        color = ChamberSurface.copy(alpha = 0.86f),
        border = BorderStroke(1.dp, Magma.copy(alpha = 0.45f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 14.dp),
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = stringResource(R.string.result_report_fmt, name, limit),
                style = MaterialTheme.typography.titleMedium,
                fontSize = 14.sp,
                lineHeight = 18.sp,
                color = TextPrimary
            )
            Text(
                text = stringResource(R.string.result_report_tip),
                style = MaterialTheme.typography.labelSmall,
                fontSize = 10.sp,
                lineHeight = 14.sp,
                letterSpacing = 1.sp,
                color = TextTertiary,
                modifier = Modifier.padding(top = 6.dp)
            )
        }
    }
}

@Composable
private fun ResultStats(result: RunResult, modifier: Modifier = Modifier) {
    var visible = 0
    if (result.cyclesHeld > 0) visible += 1
    if (result.cores > 0) visible += 1
    if (result.dissipated > 0) visible += 1
    if (visible < 2) return

    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        if (result.cyclesHeld > 0) {
            StatCard(
                value = result.cyclesHeld.toString(),
                label = stringResource(R.string.result_cycles_label),
                accent = Coolant,
                modifier = Modifier.weight(1f)
            )
        }
        if (result.cores > 0) {
            StatCard(
                value = result.cores.toString(),
                label = stringResource(R.string.result_cores_label),
                accent = Magma,
                painter = painterResource(R.drawable.sprite_5),
                spriteDescription = stringResource(R.string.cd_core),
                modifier = Modifier.weight(1f)
            )
        }
        if (result.dissipated > 0) {
            StatCard(
                value = result.dissipated.toString(),
                label = stringResource(R.string.result_dissipated_label),
                accent = Mint,
                painter = painterResource(R.drawable.sprite_3),
                spriteDescription = stringResource(R.string.cd_radiator),
                modifier = Modifier.weight(1f)
            )
        }
    }
}
