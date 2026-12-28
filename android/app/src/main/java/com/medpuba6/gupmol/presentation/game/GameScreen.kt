package com.medpuba6.gupmol.presentation.game

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.medpuba6.gupmol.R
import com.medpuba6.gupmol.core.di.AppViewModelFactory
import com.medpuba6.gupmol.core.theme.NeonCyan
import com.medpuba6.gupmol.core.theme.NeonMagenta
import com.medpuba6.gupmol.core.theme.RailTint
import com.medpuba6.gupmol.core.theme.TextSecondary
import com.medpuba6.gupmol.core.theme.VoidBlack
import com.medpuba6.gupmol.core.ui.ScreenBackground
import com.medpuba6.gupmol.domain.model.ControlScheme
import com.medpuba6.gupmol.domain.model.RunResult
import com.medpuba6.gupmol.presentation.dialog.PauseDialog

@Composable
fun GameScreen(
    runToken: Int,
    onFinished: (RunResult) -> Unit,
    onQuit: () -> Unit
) {
    val gameViewModel: GameViewModel = viewModel(factory = AppViewModelFactory)
    val state = gameViewModel.state.collectAsStateWithLifecycle()

    LaunchedEffect(runToken) {
        gameViewModel.beginRun(runToken)
    }
    LaunchedEffect(Unit) {
        gameViewModel.results.collect { result ->
            onFinished(result)
        }
    }
    DisposableEffect(Unit) {
        onDispose {
            gameViewModel.pause()
        }
    }

    val paused by remember { derivedStateOf { state.value.paused } }
    val score by remember { derivedStateOf { state.value.score } }
    val multiplier by remember { derivedStateOf { state.value.multiplier } }
    val streakProgress by remember { derivedStateOf { state.value.streakProgress } }
    val feathers by remember { derivedStateOf { state.value.feathers } }
    val maxFeathers by remember { derivedStateOf { state.value.maxFeathers } }
    val comboPulse by remember { derivedStateOf { state.value.comboPulse } }
    val dashCharges by remember { derivedStateOf { state.value.dashCharges } }
    val dashEnabled by remember { derivedStateOf { state.value.dashEnabled } }
    val hintVisible by remember { derivedStateOf { state.value.hintVisible } }
    val banner by remember { derivedStateOf { state.value.banner } }
    val control by remember { derivedStateOf { state.value.control } }

    BackHandler(enabled = !paused) {
        gameViewModel.pause()
    }

    val overlay = Brush.verticalGradient(
        listOf(
            VoidBlack.copy(alpha = 0.85f),
            RailTint.copy(alpha = 0.75f)
        )
    )

    ScreenBackground(overlay = overlay) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
        ) {
            GameHud(
                score = score,
                multiplier = multiplier,
                streakProgress = streakProgress,
                feathers = feathers,
                maxFeathers = maxFeathers,
                comboPulse = comboPulse,
                onPause = { gameViewModel.pause() }
            )

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .padding(horizontal = 12.dp, vertical = 10.dp)
            ) {
                val trackModifier = if (control == ControlScheme.TRACK_TOUCH) {
                    Modifier
                        .fillMaxSize()
                        .pointerInput(control) {
                            detectTapGestures {
                                gameViewModel.onTrackTouch()
                            }
                        }
                } else {
                    Modifier.fillMaxSize()
                }
                SprintTrack(state = state, modifier = trackModifier)

                if (control == ControlScheme.TWIN_PADS) {
                    LanePads(
                        onLeft = { gameViewModel.onLaneSelected(0) },
                        onRight = { gameViewModel.onLaneSelected(1) }
                    )
                }

                if (hintVisible) {
                    Text(
                        text = stringResource(R.string.game_hint),
                        style = MaterialTheme.typography.labelSmall,
                        color = TextSecondary,
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .align(Alignment.TopCenter)
                            .padding(top = 12.dp, start = 10.dp, end = 10.dp)
                            .background(VoidBlack.copy(alpha = 0.72f), RoundedCornerShape(6.dp))
                            .padding(horizontal = 12.dp, vertical = 8.dp)
                    )
                }

                val bannerRes = bannerText(banner)
                if (bannerRes != 0) {
                    Text(
                        text = stringResource(bannerRes),
                        style = MaterialTheme.typography.headlineMedium,
                        color = if (banner == Banner.SHIELD_HOLD) NeonCyan else NeonMagenta,
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .align(Alignment.Center)
                            .background(VoidBlack.copy(alpha = 0.6f), RoundedCornerShape(8.dp))
                            .padding(horizontal = 18.dp, vertical = 10.dp)
                    )
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(116.dp)
                    .padding(horizontal = 22.dp),
                contentAlignment = Alignment.CenterEnd
            ) {
                DashControl(
                    charges = dashCharges,
                    enabled = dashEnabled,
                    onDash = { gameViewModel.onDash() }
                )
            }
        }
    }

    if (paused) {
        PauseDialog(
            score = score,
            onResume = { gameViewModel.resume() },
            onMenu = {
                gameViewModel.quitRun()
                onQuit()
            }
        )
    }
}

private fun bannerText(banner: Banner): Int = when (banner) {
    Banner.NONE -> 0
    Banner.READY -> R.string.banner_ready
    Banner.DASH -> R.string.banner_dash
    Banner.PERFECT -> R.string.banner_perfect_dash
    Banner.SHIELD_HOLD -> R.string.banner_shield_hold
}
