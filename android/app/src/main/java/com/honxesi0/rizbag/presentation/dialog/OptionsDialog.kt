package com.honxesi0.rizbag.presentation.dialog

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.honxesi0.rizbag.R
import com.honxesi0.rizbag.core.theme.Basalt
import com.honxesi0.rizbag.core.theme.ChamberSurface
import com.honxesi0.rizbag.core.theme.Coolant
import com.honxesi0.rizbag.core.theme.Magma
import com.honxesi0.rizbag.core.theme.TextPrimary
import com.honxesi0.rizbag.core.theme.TextSecondary
import com.honxesi0.rizbag.core.theme.TextTertiary
import com.honxesi0.rizbag.domain.model.ForecastDepth
import com.honxesi0.rizbag.domain.model.HeatReadout
import com.honxesi0.rizbag.domain.model.Protocol

@Composable
fun OptionsDialog(
    protocol: Protocol,
    depth: ForecastDepth,
    readout: HeatReadout,
    onProtocol: (Protocol) -> Unit,
    onDepth: (ForecastDepth) -> Unit,
    onReadout: (HeatReadout) -> Unit,
    onClose: () -> Unit
) {
    val protocolLabels = listOf(
        stringResource(R.string.protocol_calm),
        stringResource(R.string.protocol_standard),
        stringResource(R.string.protocol_critical)
    )
    val depthLabels = listOf(
        stringResource(R.string.depth_one),
        stringResource(R.string.depth_two)
    )
    val readoutLabels = listOf(
        stringResource(R.string.readout_gauge),
        stringResource(R.string.readout_numbers)
    )

    AlertDialog(
        onDismissRequest = onClose,
        containerColor = Basalt,
        titleContentColor = TextPrimary,
        textContentColor = TextSecondary,
        shape = RoundedCornerShape(18.dp),
        tonalElevation = 0.dp,
        title = {
            Text(
                text = stringResource(R.string.options_title),
                style = MaterialTheme.typography.headlineMedium,
                fontSize = 18.sp
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                SegmentedRow(
                    caption = stringResource(R.string.options_protocol),
                    labels = protocolLabels,
                    selected = Protocol.entries.indexOf(protocol),
                    accent = Magma,
                    onSelect = { index -> onProtocol(Protocol.entries[index]) }
                )
                SegmentedRow(
                    caption = stringResource(R.string.options_forecast),
                    labels = depthLabels,
                    selected = ForecastDepth.entries.indexOf(depth),
                    accent = Coolant,
                    onSelect = { index -> onDepth(ForecastDepth.entries[index]) }
                )
                SegmentedRow(
                    caption = stringResource(R.string.options_readout),
                    labels = readoutLabels,
                    selected = HeatReadout.entries.indexOf(readout),
                    accent = Coolant,
                    onSelect = { index -> onReadout(HeatReadout.entries[index]) }
                )
            }
        },
        confirmButton = {
            TextButton(onClick = onClose) {
                Text(
                    text = stringResource(R.string.close),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = Coolant
                )
            }
        }
    )
}

@Composable
private fun SegmentedRow(
    caption: String,
    labels: List<String>,
    selected: Int,
    accent: androidx.compose.ui.graphics.Color,
    onSelect: (Int) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(
            text = caption,
            style = MaterialTheme.typography.labelSmall,
            fontSize = 10.sp,
            color = TextTertiary
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            labels.forEachIndexed { index, label ->
                val active = index == selected
                Surface(
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .semantics { stateDescription = label }
                        .clickable { onSelect(index) },
                    shape = RoundedCornerShape(10.dp),
                    color = if (active) accent.copy(alpha = 0.22f) else ChamberSurface,
                    border = BorderStroke(
                        1.dp,
                        if (active) accent else TextTertiary.copy(alpha = 0.35f)
                    )
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 4.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelSmall,
                            fontSize = 10.sp,
                            lineHeight = 13.sp,
                            letterSpacing = 1.sp,
                            textAlign = TextAlign.Center,
                            color = if (active) accent else TextSecondary
                        )
                    }
                }
            }
        }
    }
}
