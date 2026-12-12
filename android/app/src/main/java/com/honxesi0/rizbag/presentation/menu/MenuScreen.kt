package com.honxesi0.rizbag.presentation.menu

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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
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
import com.honxesi0.rizbag.core.ui.HudPanel
import com.honxesi0.rizbag.core.ui.PrimaryButton
import com.honxesi0.rizbag.core.ui.SecondaryButton
import com.honxesi0.rizbag.core.ui.StatCard
import com.honxesi0.rizbag.core.ui.StationBackdrop
import com.honxesi0.rizbag.domain.model.ForecastDepth
import com.honxesi0.rizbag.domain.model.HeatReadout
import com.honxesi0.rizbag.domain.model.Protocol
import com.honxesi0.rizbag.presentation.dialog.FieldManualDialog
import com.honxesi0.rizbag.presentation.dialog.OptionsDialog

@Composable
fun MenuRoute(onPlay: () -> Unit) {
    val menuViewModel: MenuViewModel = viewModel(factory = AppViewModelFactory)
    val state by menuViewModel.state.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        menuViewModel.refresh()
    }

    MenuScreen(
        state = state,
        onPlay = onPlay,
        onRules = { menuViewModel.onManualToggle(true) },
        onRulesClose = { menuViewModel.onManualToggle(false) },
        onOptions = { menuViewModel.onOptionsToggle(true) },
        onOptionsClose = { menuViewModel.onOptionsToggle(false) },
        onProtocol = { value -> menuViewModel.onProtocol(value) },
        onDepth = { value -> menuViewModel.onDepth(value) },
        onReadout = { value -> menuViewModel.onReadout(value) }
    )
}

@Composable
private fun MenuScreen(
    state: MenuUiState,
    onPlay: () -> Unit,
    onRules: () -> Unit,
    onRulesClose: () -> Unit,
    onOptions: () -> Unit,
    onOptionsClose: () -> Unit,
    onProtocol: (Protocol) -> Unit,
    onDepth: (ForecastDepth) -> Unit,
    onReadout: (HeatReadout) -> Unit
) {
    var entered by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        entered = true
    }
    val reveal by animateFloatAsState(
        targetValue = if (entered) 1f else 0f,
        animationSpec = tween(durationMillis = 420, easing = FastOutSlowInEasing),
        label = "menuReveal"
    )

    StationBackdrop(
        overlay = listOf(
            Color(0xCC0A0A0F),
            Color(0x9916213E),
            Color(0xE60A0A0F)
        ),
        glow = Magma
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .padding(horizontal = 16.dp)
                .padding(top = 12.dp, bottom = 20.dp)
                .alpha(reveal)
                .offset(y = ((1f - reveal) * 16f).dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            MenuHeader()

            HudPanel(
                accent = Magma,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 14.dp)
                    .weight(1f)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 18.dp, vertical = 16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = stringResource(R.string.menu_hero_title),
                            style = MaterialTheme.typography.labelSmall,
                            fontSize = 12.sp,
                            letterSpacing = 3.sp,
                            color = Coolant
                        )
                        Text(
                            text = stringResource(R.string.menu_hero_body),
                            style = MaterialTheme.typography.bodyLarge,
                            fontSize = 15.sp,
                            lineHeight = 21.sp,
                            color = TextPrimary
                        )
                    }
                    Image(
                        painter = painterResource(R.drawable.sprite_4),
                        contentDescription = stringResource(R.string.cd_plume),
                        contentScale = ContentScale.Fit,
                        modifier = Modifier
                            .fillMaxHeight(0.86f)
                            .weight(0.9f)
                    )
                }
            }

            LegendRow(modifier = Modifier.padding(top = 12.dp))

            if (state.showStats) {
                StatRow(
                    state = state,
                    modifier = Modifier.padding(top = 12.dp)
                )
            } else {
                FirstShiftCard(modifier = Modifier.padding(top = 12.dp))
            }

            Text(
                text = stringResource(R.string.menu_hint),
                style = MaterialTheme.typography.labelSmall,
                fontSize = 11.sp,
                lineHeight = 15.sp,
                letterSpacing = 1.sp,
                textAlign = TextAlign.Center,
                color = TextTertiary,
                modifier = Modifier.padding(top = 16.dp, bottom = 8.dp)
            )

            PrimaryButton(
                text = stringResource(R.string.play),
                onClick = onPlay,
                icon = R.drawable.ic_play
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                SecondaryButton(
                    text = stringResource(R.string.rules),
                    onClick = onRules,
                    icon = R.drawable.ic_rules,
                    height = 52,
                    modifier = Modifier.weight(1f)
                )
                SecondaryButton(
                    text = stringResource(R.string.options),
                    onClick = onOptions,
                    icon = R.drawable.ic_options,
                    height = 52,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }

    if (state.manualOpen) {
        FieldManualDialog(onClose = onRulesClose)
    }
    if (state.optionsOpen) {
        OptionsDialog(
            protocol = state.protocol,
            depth = state.depth,
            readout = state.readout,
            onProtocol = onProtocol,
            onDepth = onDepth,
            onReadout = onReadout,
            onClose = onOptionsClose
        )
    }
}

@Composable
private fun MenuHeader() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(52.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Image(
            painter = painterResource(R.drawable.logo),
            contentDescription = stringResource(R.string.cd_logo),
            contentScale = ContentScale.Fit,
            modifier = Modifier.size(40.dp)
        )
        Text(
            text = stringResource(R.string.splash_title),
            style = MaterialTheme.typography.headlineMedium,
            fontSize = 17.sp,
            lineHeight = 22.sp,
            letterSpacing = 1.5.sp,
            fontWeight = FontWeight.ExtraBold,
            color = TextPrimary,
            modifier = Modifier.weight(1f)
        )
        Surface(
            shape = RoundedCornerShape(6.dp),
            color = Color.Transparent,
            border = BorderStroke(1.dp, Coolant.copy(alpha = 0.5f))
        ) {
            Text(
                text = stringResource(R.string.menu_station),
                style = MaterialTheme.typography.labelSmall,
                fontSize = 9.sp,
                lineHeight = 12.sp,
                letterSpacing = 1.sp,
                color = Coolant,
                modifier = Modifier.padding(horizontal = 7.dp, vertical = 4.dp)
            )
        }
    }
}

@Composable
private fun LegendRow(modifier: Modifier = Modifier) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        LegendTile(
            drawable = R.drawable.sprite_1,
            description = stringResource(R.string.cd_vent),
            label = stringResource(R.string.menu_legend_vent),
            accent = Magma,
            modifier = Modifier.weight(1f)
        )
        LegendTile(
            drawable = R.drawable.sprite_2,
            description = stringResource(R.string.menu_legend_sensor),
            label = stringResource(R.string.menu_legend_sensor),
            accent = Coolant,
            modifier = Modifier.weight(1f)
        )
        LegendTile(
            drawable = R.drawable.sprite_3,
            description = stringResource(R.string.cd_radiator),
            label = stringResource(R.string.menu_legend_radiator),
            accent = Mint,
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun LegendTile(
    drawable: Int,
    description: String,
    label: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.height(84.dp),
        shape = RoundedCornerShape(14.dp),
        color = ChamberSurface.copy(alpha = 0.78f),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.3f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Image(
                painter = painterResource(drawable),
                contentDescription = description,
                contentScale = ContentScale.Fit,
                modifier = Modifier.size(34.dp)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                fontSize = 9.sp,
                lineHeight = 12.sp,
                letterSpacing = 1.sp,
                textAlign = TextAlign.Center,
                color = TextSecondary,
                modifier = Modifier.padding(top = 6.dp)
            )
        }
    }
}

@Composable
private fun StatRow(state: MenuUiState, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        if (state.bestCycles > 0) {
            StatCard(
                value = state.bestCycles.toString(),
                label = stringResource(R.string.menu_best_label),
                accent = Coolant,
                modifier = Modifier.weight(1f)
            )
        }
        if (state.totalCores > 0) {
            StatCard(
                value = state.totalCores.toString(),
                label = stringResource(R.string.menu_cores_label),
                accent = Magma,
                painter = painterResource(R.drawable.sprite_5),
                spriteDescription = stringResource(R.string.cd_core),
                modifier = Modifier.weight(1f)
            )
        }
        if (state.runsPlayed > 0) {
            StatCard(
                value = state.runsPlayed.toString(),
                label = stringResource(R.string.menu_runs_label),
                accent = Mint,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun FirstShiftCard(modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .height(92.dp),
        shape = RoundedCornerShape(16.dp),
        color = ChamberSurface.copy(alpha = 0.82f),
        border = BorderStroke(1.dp, Coolant.copy(alpha = 0.3f))
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Image(
                painter = painterResource(R.drawable.sprite_5),
                contentDescription = stringResource(R.string.cd_core),
                contentScale = ContentScale.Fit,
                modifier = Modifier.size(42.dp)
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(R.string.menu_first_title),
                    style = MaterialTheme.typography.labelSmall,
                    fontSize = 11.sp,
                    letterSpacing = 2.sp,
                    color = Coolant
                )
                Text(
                    text = stringResource(R.string.menu_first_body),
                    style = MaterialTheme.typography.bodyMedium,
                    fontSize = 12.sp,
                    lineHeight = 16.sp,
                    color = TextSecondary,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }
        }
    }
}
