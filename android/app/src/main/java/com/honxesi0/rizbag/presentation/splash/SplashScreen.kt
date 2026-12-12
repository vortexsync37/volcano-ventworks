package com.honxesi0.rizbag.presentation.splash

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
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
import com.honxesi0.rizbag.core.theme.Coolant
import com.honxesi0.rizbag.core.theme.Magma
import com.honxesi0.rizbag.core.theme.PanelDeep
import com.honxesi0.rizbag.core.theme.TextPrimary
import com.honxesi0.rizbag.core.theme.TextSecondary
import com.honxesi0.rizbag.core.theme.TextTertiary
import com.honxesi0.rizbag.core.ui.StationBackdrop

@Composable
fun SplashRoute(onFinished: () -> Unit) {
    val splashViewModel: SplashViewModel = viewModel(factory = AppViewModelFactory)
    val finished by splashViewModel.finished.collectAsStateWithLifecycle()

    LaunchedEffect(finished) {
        if (finished && splashViewModel.consumeHandOff()) {
            onFinished()
        }
    }

    SplashScreen()
}

@Composable
private fun SplashScreen() {
    var entered by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        entered = true
    }

    val logoScale by animateFloatAsState(
        targetValue = if (entered) 1f else 0.86f,
        animationSpec = tween(durationMillis = 520, easing = FastOutSlowInEasing),
        label = "logoScale"
    )
    val logoAlpha by animateFloatAsState(
        targetValue = if (entered) 1f else 0f,
        animationSpec = tween(durationMillis = 420, easing = LinearEasing),
        label = "logoAlpha"
    )

    val transition = rememberInfiniteTransition(label = "splashLoop")
    val glow by transition.animateFloat(
        initialValue = 0.25f,
        targetValue = 0.55f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "glow"
    )
    val emberOne by transition.animateFloat(
        initialValue = 0f,
        targetValue = -26f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 3100, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "emberOne"
    )
    val emberTwo by transition.animateFloat(
        initialValue = 0f,
        targetValue = -22f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 3600, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "emberTwo"
    )
    val emberThree by transition.animateFloat(
        initialValue = 0f,
        targetValue = -18f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 4200, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "emberThree"
    )

    StationBackdrop(
        overlay = listOf(
            Color(0xF50A0A0F),
            Color(0xE612121F),
            Color(0xF80A0A0F)
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 32.dp, vertical = 48.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier
                    .size(220.dp)
                    .drawBehind {
                        val bracket = 18.dp.toPx()
                        val stroke = 1.4f
                        val color = Coolant.copy(alpha = 0.55f)
                        val w = size.width
                        val h = size.height
                        drawLine(color, Offset(0f, 0f), Offset(bracket, 0f), stroke)
                        drawLine(color, Offset(0f, 0f), Offset(0f, bracket), stroke)
                        drawLine(color, Offset(w, 0f), Offset(w - bracket, 0f), stroke)
                        drawLine(color, Offset(w, 0f), Offset(w, bracket), stroke)
                        drawLine(color, Offset(0f, h), Offset(bracket, h), stroke)
                        drawLine(color, Offset(0f, h), Offset(0f, h - bracket), stroke)
                        drawLine(color, Offset(w, h), Offset(w - bracket, h), stroke)
                        drawLine(color, Offset(w, h), Offset(w, h - bracket), stroke)
                    },
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(190.dp)
                        .alpha(glow)
                        .background(
                            Brush.radialGradient(
                                colors = listOf(Magma.copy(alpha = 0.55f), Color.Transparent)
                            ),
                            CircleShape
                        )
                )
                Image(
                    painter = painterResource(R.drawable.logo),
                    contentDescription = stringResource(R.string.cd_logo),
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .size(148.dp)
                        .scale(logoScale)
                        .alpha(logoAlpha)
                )
            }

            Row(
                modifier = Modifier.padding(top = 18.dp),
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                EmberDot(offsetY = emberOne, color = Magma)
                EmberDot(offsetY = emberTwo, color = Coolant)
                EmberDot(offsetY = emberThree, color = Magma)
            }

            Text(
                text = stringResource(R.string.splash_title),
                style = MaterialTheme.typography.displaySmall,
                fontWeight = FontWeight.ExtraBold,
                textAlign = TextAlign.Center,
                color = TextPrimary,
                modifier = Modifier.padding(top = 26.dp)
            )
            Text(
                text = stringResource(R.string.splash_subtitle),
                style = MaterialTheme.typography.labelSmall,
                fontSize = 12.sp,
                color = TextSecondary,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(top = 10.dp)
            )

            LinearProgressIndicator(
                color = Coolant,
                trackColor = PanelDeep,
                modifier = Modifier
                    .padding(top = 34.dp)
                    .width(180.dp)
                    .height(3.dp)
            )
            Text(
                text = stringResource(R.string.splash_status),
                style = MaterialTheme.typography.labelSmall,
                fontSize = 11.sp,
                color = TextTertiary,
                modifier = Modifier.padding(top = 14.dp)
            )
        }
    }
}

@Composable
private fun EmberDot(offsetY: Float, color: Color) {
    Box(
        modifier = Modifier
            .offset(y = offsetY.dp)
            .size(6.dp)
            .background(color.copy(alpha = 0.75f), CircleShape)
    )
}
