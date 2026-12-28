package com.medpuba6.gupmol.presentation.splash

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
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
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.medpuba6.gupmol.R
import com.medpuba6.gupmol.core.di.AppViewModelFactory
import com.medpuba6.gupmol.core.theme.NeonCyan
import com.medpuba6.gupmol.core.theme.NeonMagenta
import com.medpuba6.gupmol.core.theme.SurfaceRaised
import com.medpuba6.gupmol.core.theme.TextPrimary
import com.medpuba6.gupmol.core.theme.TextSecondary
import com.medpuba6.gupmol.core.theme.VoidBlack
import com.medpuba6.gupmol.core.ui.ScreenBackground

@Composable
fun SplashScreen(onFinished: () -> Unit) {
    val splashViewModel: SplashViewModel = viewModel(factory = AppViewModelFactory)
    val state by splashViewModel.state.collectAsStateWithLifecycle()
    var handled by remember { mutableStateOf(false) }

    LaunchedEffect(state.finished) {
        if (state.finished && !handled) {
            handled = true
            onFinished()
        }
    }

    SplashContent()
}

@Composable
private fun SplashContent() {
    val overlay = Brush.verticalGradient(
        listOf(
            VoidBlack.copy(alpha = 0.94f),
            VoidBlack.copy(alpha = 0.90f),
            SurfaceRaised.copy(alpha = 0.92f)
        )
    )
    val decor = rememberInfiniteTransition(label = "splashDecor")
    val railShift by decor.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(2600, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "railShift"
    )
    val sweep by decor.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1800, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "sweep"
    )
    val bracketAlpha by decor.animateFloat(
        initialValue = 0.45f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1400, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "bracketAlpha"
    )
    var entered by remember { mutableStateOf(false) }
    val entryScale by animateFloatAsState(
        targetValue = if (entered) 1f else 0.86f,
        animationSpec = tween(620, easing = FastOutSlowInEasing),
        label = "entryScale"
    )
    val entryAlpha by animateFloatAsState(
        targetValue = if (entered) 1f else 0f,
        animationSpec = tween(620, easing = FastOutSlowInEasing),
        label = "entryAlpha"
    )
    LaunchedEffect(Unit) {
        entered = true
    }

    ScreenBackground(overlay = overlay) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .padding(horizontal = 32.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier.size(220.dp),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val w = size.width
                    val h = size.height
                    val railGap = w * 0.26f
                    val travel = (railShift * h * 0.5f)
                    listOf(w / 2f - railGap, w / 2f + railGap).forEach { x ->
                        var y = -h * 0.5f + travel
                        while (y < h) {
                            drawLine(
                                color = NeonMagenta.copy(alpha = 0.22f),
                                start = Offset(x, y),
                                end = Offset(x, y + h * 0.22f),
                                strokeWidth = 2.dp.toPx(),
                                cap = StrokeCap.Round
                            )
                            y += h * 0.5f
                        }
                    }
                    val arm = 28.dp.toPx()
                    val stroke = 2.dp.toPx()
                    val inset = 4.dp.toPx()
                    val color = NeonCyan.copy(alpha = bracketAlpha)
                    drawLine(color, Offset(inset, inset), Offset(inset + arm, inset), stroke, StrokeCap.Round)
                    drawLine(color, Offset(inset, inset), Offset(inset, inset + arm), stroke, StrokeCap.Round)
                    drawLine(color, Offset(w - inset, inset), Offset(w - inset - arm, inset), stroke, StrokeCap.Round)
                    drawLine(color, Offset(w - inset, inset), Offset(w - inset, inset + arm), stroke, StrokeCap.Round)
                    drawLine(color, Offset(inset, h - inset), Offset(inset + arm, h - inset), stroke, StrokeCap.Round)
                    drawLine(color, Offset(inset, h - inset), Offset(inset, h - inset - arm), stroke, StrokeCap.Round)
                    drawLine(color, Offset(w - inset, h - inset), Offset(w - inset - arm, h - inset), stroke, StrokeCap.Round)
                    drawLine(color, Offset(w - inset, h - inset), Offset(w - inset, h - inset - arm), stroke, StrokeCap.Round)
                    val sweepY = h * sweep
                    drawLine(
                        color = NeonCyan.copy(alpha = 0.5f),
                        start = Offset(inset, sweepY),
                        end = Offset(w - inset, sweepY),
                        strokeWidth = stroke * 0.75f,
                        cap = StrokeCap.Round
                    )
                }
                Image(
                    painter = painterResource(R.drawable.logo),
                    contentDescription = stringResource(R.string.cd_logo),
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .size(132.dp)
                        .scale(entryScale)
                        .alpha(entryAlpha)
                )
            }

            Spacer(modifier = Modifier.height(28.dp))

            Box(contentAlignment = Alignment.Center) {
                Text(
                    text = stringResource(R.string.app_title),
                    style = MaterialTheme.typography.displayMedium,
                    color = NeonMagenta.copy(alpha = 0.55f),
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .padding(top = 3.dp)
                        .alpha(entryAlpha)
                )
                Text(
                    text = stringResource(R.string.app_title),
                    style = MaterialTheme.typography.displayMedium,
                    color = TextPrimary,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.alpha(entryAlpha)
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = stringResource(R.string.splash_tagline),
                style = MaterialTheme.typography.labelSmall,
                color = TextSecondary,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(44.dp))

            LinearProgressIndicator(
                color = NeonCyan,
                trackColor = SurfaceRaised,
                modifier = Modifier
                    .width(180.dp)
                    .height(3.dp)
            )

            Spacer(modifier = Modifier.height(14.dp))

            Text(
                text = stringResource(R.string.splash_loading),
                style = MaterialTheme.typography.labelSmall,
                color = TextSecondary,
                textAlign = TextAlign.Center
            )
        }
    }
}
