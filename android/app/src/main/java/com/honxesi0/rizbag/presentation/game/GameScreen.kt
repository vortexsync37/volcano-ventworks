package com.honxesi0.rizbag.presentation.game

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.honxesi0.rizbag.R
import com.honxesi0.rizbag.core.di.AppViewModelFactory
import com.honxesi0.rizbag.core.theme.Basalt
import com.honxesi0.rizbag.core.theme.Coolant
import com.honxesi0.rizbag.core.theme.Magma
import com.honxesi0.rizbag.core.theme.PanelDeep
import com.honxesi0.rizbag.core.theme.TextPrimary
import com.honxesi0.rizbag.core.theme.TextTertiary
import com.honxesi0.rizbag.core.ui.SecondaryButton
import com.honxesi0.rizbag.core.ui.StationBackdrop
import com.honxesi0.rizbag.domain.model.RunResult
import com.honxesi0.rizbag.presentation.dialog.FieldManualDialog
import com.honxesi0.rizbag.presentation.dialog.PauseDialog
import com.honxesi0.rizbag.presentation.game.components.CycleMeter
import com.honxesi0.rizbag.presentation.game.components.ForecastStrip
import com.honxesi0.rizbag.presentation.game.components.NetworkBoard
import androidx.compose.ui.graphics.Color

@Composable
fun GameRoute(
    token: Int,
    onMenu: () -> Unit,
    onGameOver: (RunResult) -> Unit
) {
    val gameViewModel: GameViewModel = viewModel(
        key = GAME_VM_KEY + token,
        factory = AppViewModelFactory
    )
    val state by gameViewModel.state.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        gameViewModel.events.collect { event ->
            when (event) {
                is GameEvent.Finished -> onGameOver(event.result)
            }
        }
    }

    DisposableEffect(Unit) {
        onDispose { gameViewModel.pause() }
    }

    GameScreen(
        state = state,
        onChamberTap = { index -> gameViewModel.onChamberTap(index) },
        onArmSeal = { gameViewModel.onArmSeal() },
        onHold = { gameViewModel.onHold() },
        onRewind = { gameViewModel.onRewind() },
        onPauseOpen = { gameViewModel.onPauseToggle(true) },
        onPauseClose = { gameViewModel.onPauseToggle(false) },
        onManualOpen = { gameViewModel.onManualToggle(true) },
        onManualClose = { gameViewModel.onManualToggle(false) },
        onMenu = onMenu
    )
}

private const val GAME_VM_KEY = "ventworks-game-"

@Composable
private fun GameScreen(
    state: GameUiState,
    onChamberTap: (Int) -> Unit,
    onArmSeal: () -> Unit,
    onHold: () -> Unit,
    onRewind: () -> Unit,
    onPauseOpen: () -> Unit,
    onPauseClose: () -> Unit,
    onManualOpen: () -> Unit,
    onManualClose: () -> Unit,
    onMenu: () -> Unit
) {
    StationBackdrop(
        overlay = listOf(
            Color(0xE60A0A0F),
            Color(0xCC12121F),
            Color(0xF20A0A0F)
        ),
        glow = Magma
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
        ) {
            GameHeader(
                cycle = state.cycle,
                totalCycles = state.totalCycles,
                onMenu = onMenu,
                onPause = onPauseOpen
            )

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .padding(horizontal = 16.dp)
            ) {
                CycleMeter(
                    secondsLeft = state.secondsLeft,
                    modifier = Modifier.padding(top = 10.dp)
                )

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .padding(vertical = 10.dp),
                    contentAlignment = Alignment.Center
                ) {
                    NetworkBoard(
                        chambers = state.chambers,
                        forecasts = state.forecasts,
                        readout = state.readout,
                        samplingIndex = state.samplingIndex,
                        sealArmed = state.sealArmed,
                        ventedIndex = state.ventedIndex,
                        quakeIndices = state.quakeIndices,
                        modifier = Modifier.fillMaxSize(),
                        onChamberTap = onChamberTap
                    )
                }

                ForecastStrip(
                    rows = state.topRisks,
                    depth = state.depth
                )

                ControlBlock(
                    state = state,
                    onArmSeal = onArmSeal,
                    onHold = onHold,
                    onRewind = onRewind
                )
            }
        }
    }

    if (state.manualOpen) {
        FieldManualDialog(onClose = onManualClose)
    } else if (state.paused) {
        PauseDialog(
            onResume = onPauseClose,
            onRules = onManualOpen,
            onMenu = onMenu
        )
    }
}

@Composable
private fun GameHeader(
    cycle: Int,
    totalCycles: Int,
    onMenu: () -> Unit,
    onPause: () -> Unit
) {
    val cycleState = stringResource(R.string.state_cycle_fmt, cycle, totalCycles)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(60.dp)
            .background(Basalt.copy(alpha = 0.9f))
            .padding(horizontal = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        IconButton(onClick = onMenu, modifier = Modifier.size(48.dp)) {
            Image(
                painter = painterResource(R.drawable.icon_home),
                contentDescription = stringResource(R.string.cd_menu),
                contentScale = ContentScale.Fit,
                modifier = Modifier.size(24.dp)
            )
        }
        Text(
            text = stringResource(R.string.game_cycle_fmt, cycle, totalCycles),
            style = MaterialTheme.typography.labelMedium,
            fontFamily = FontFamily.Monospace,
            fontWeight = FontWeight.Bold,
            fontSize = 16.sp,
            lineHeight = 20.sp,
            color = TextPrimary,
            modifier = Modifier.semantics {
                liveRegion = LiveRegionMode.Polite
                stateDescription = cycleState
            }
        )
        IconButton(onClick = onPause, modifier = Modifier.size(48.dp)) {
            Image(
                painter = painterResource(R.drawable.icon_pause),
                contentDescription = stringResource(R.string.cd_pause),
                contentScale = ContentScale.Fit,
                modifier = Modifier.size(24.dp)
            )
        }
    }
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(1.dp)
            .background(Coolant.copy(alpha = 0.2f))
    )
}

@Composable
private fun ControlBlock(
    state: GameUiState,
    onArmSeal: () -> Unit,
    onHold: () -> Unit,
    onRewind: () -> Unit
) {
    val rewindState = if (state.canRewind) {
        stringResource(R.string.state_rewind_ready_fmt, state.rewinds)
    } else {
        stringResource(R.string.state_rewind_locked)
    }
    val sealState = when {
        state.sealArmed -> stringResource(R.string.state_seal_armed)
        state.seals > 0 -> stringResource(R.string.state_seal_ready_fmt, state.seals)
        else -> stringResource(R.string.state_seal_locked)
    }
    val badgeRewind = stringResource(R.string.game_badge_fmt, state.rewinds)
    val badgeSeal = stringResource(R.string.game_badge_fmt, state.seals)

    val coresCaption = stringResource(R.string.game_cores_fmt, state.cores)
    val sealsCaption = stringResource(R.string.game_seals_fmt, state.seals)
    val quakesCaption = stringResource(R.string.game_quakes_fmt, state.quakes)
    val captions = ArrayList<String>(3)
    if (state.cores > 0) captions.add(coresCaption)
    if (state.seals > 0) captions.add(sealsCaption)
    if (state.quakes > 0) captions.add(quakesCaption)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 10.dp, bottom = 14.dp)
            .background(PanelDeep.copy(alpha = 0.42f), RoundedCornerShape(18.dp))
            .padding(horizontal = 12.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally)
        ) {
            Image(
                painter = painterResource(R.drawable.sprite_1),
                contentDescription = stringResource(R.string.cd_vent),
                contentScale = ContentScale.Fit,
                modifier = Modifier.size(20.dp)
            )
            Text(
                text = stringResource(R.string.game_hint),
                style = MaterialTheme.typography.labelSmall,
                fontSize = 11.sp,
                lineHeight = 14.sp,
                letterSpacing = 1.sp,
                color = TextTertiary
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            SecondaryButton(
                text = stringResource(R.string.game_rewind),
                onClick = onRewind,
                icon = R.drawable.ic_rewind,
                enabled = state.canRewind,
                accent = Magma,
                height = 56,
                badge = badgeRewind,
                modifier = Modifier
                    .weight(1f)
                    .semantics { stateDescription = rewindState }
            )
            SecondaryButton(
                text = stringResource(R.string.game_seal),
                onClick = onArmSeal,
                icon = R.drawable.ic_seal,
                enabled = state.seals > 0,
                accent = if (state.sealArmed) Coolant else Coolant.copy(alpha = 0.8f),
                height = 56,
                badge = badgeSeal,
                modifier = Modifier
                    .weight(1f)
                    .semantics { stateDescription = sealState }
            )
            SecondaryButton(
                text = stringResource(R.string.game_hold),
                onClick = onHold,
                icon = R.drawable.ic_hold,
                accent = Coolant,
                height = 56,
                modifier = Modifier.weight(1f)
            )
        }

        if (captions.size >= 2) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(14.dp, Alignment.CenterHorizontally)
            ) {
                for (caption in captions) {
                    Text(
                        text = caption,
                        style = MaterialTheme.typography.labelSmall,
                        fontFamily = FontFamily.Monospace,
                        fontSize = 10.sp,
                        lineHeight = 13.sp,
                        letterSpacing = 0.5.sp,
                        color = TextTertiary
                    )
                }
            }
        }
    }
}
