package com.honxesi0.rizbag.presentation.dialog

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.honxesi0.rizbag.R
import com.honxesi0.rizbag.core.theme.Basalt
import com.honxesi0.rizbag.core.theme.Coolant
import com.honxesi0.rizbag.core.theme.Magma
import com.honxesi0.rizbag.core.theme.TextPrimary
import com.honxesi0.rizbag.core.theme.TextSecondary

@Composable
fun FieldManualDialog(onClose: () -> Unit) {
    val steps = listOf(
        stringResource(R.string.manual_step_1),
        stringResource(R.string.manual_step_2),
        stringResource(R.string.manual_step_3),
        stringResource(R.string.manual_step_4)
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
                text = stringResource(R.string.manual_title),
                style = MaterialTheme.typography.headlineMedium,
                fontSize = 18.sp
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                steps.forEachIndexed { index, step ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .background(if (index % 2 == 0) Magma else Coolant, CircleShape)
                        )
                        Text(
                            text = step,
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary
                        )
                    }
                }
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
