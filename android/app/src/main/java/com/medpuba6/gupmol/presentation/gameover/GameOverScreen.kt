package com.medpuba6.gupmol.presentation.gameover

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.medpuba6.gupmol.R
import com.medpuba6.gupmol.core.di.AppViewModelFactory
import com.medpuba6.gupmol.core.theme.DangerRed
import com.medpuba6.gupmol.core.theme.FlagGold
import com.medpuba6.gupmol.core.theme.NeonCyan
import com.medpuba6.gupmol.core.theme.NeonMagenta
import com.medpuba6.gupmol.core.theme.OutlineDim
import com.medpuba6.gupmol.core.theme.ScoreNumberStyle
import com.medpuba6.gupmol.core.theme.SurfaceDeep
import com.medpuba6.gupmol.core.theme.TextPrimary
import com.medpuba6.gupmol.core.theme.TextSecondary
import com.medpuba6.gupmol.core.theme.VoidBlack
import com.medpuba6.gupmol.core.ui.PrimaryButton
import com.medpuba6.gupmol.core.ui.ScreenBackground
import com.medpuba6.gupmol.core.ui.SecondaryButton
import com.medpuba6.gupmol.core.ui.StatCard
import com.medpuba6.gupmol.core.ui.TelemetryChip
import com.medpuba6.gupmol.core.ui.formatScore
import com.medpuba6.gupmol.domain.model.Pace
import com.medpuba6.gupmol.domain.model.RunEnding
import com.medpuba6.gupmol.domain.model.RunResult

private data class ResultStat(
    val label: String,
    val value: String,
    val accent: Color
)

@Composable
fun GameOverScreen(
    result: RunResult,
    onPlayAgain: () -> Unit,
    onMenu: () -> Unit
) {
    val gameOverViewModel: GameOverViewModel = viewModel(factory = AppViewModelFactory)
    val state by gameOverViewModel.state.collectAsStateWithLifecycle()

    LaunchedEffect(result) {
        gameOverViewModel.refresh()
    }

    var target by remember { mutableIntStateOf(0) }
    val shown by animateIntAsState(
        targetValue = target,
        animationSpec = tween(700, easing = FastOutSlowInEasing),
        label = "scoreCount"
    )
    LaunchedEffect(result) {
        target = result.score
    }

    val overlay = Brush.verticalGradient(
        listOf(
            VoidBlack.copy(alpha = 0.95f),
            NeonMagenta.copy(alpha = 0.16f),
            SurfaceDeep.copy(alpha = 0.95f)
        )
    )

    val headline = when (result.ending) {
        RunEnding.FEATHERS_SPENT -> R.string.over_rails_down
        RunEnding.TIMER_EXPIRED -> R.string.over_signal_delivered
        RunEnding.ABORTED -> R.string.over_run_aborted
    }
    val paceLabel = when (result.pace) {
        Pace.STEADY -> R.string.settings_pace_steady
        Pace.SWIFT -> R.string.settings_pace_swift
    }

    val stats = ArrayList<ResultStat>(4)
    if (result.topCombo > 1) {
        stats.add(
            ResultStat(
                label = stringResource(R.string.stat_top_combo),
                value = stringResource(R.string.fmt_multiplier, result.topCombo),
                accent = NeonMagenta
            )
        )
    }
    if (result.flags > 0) {
        stats.add(
            ResultStat(
                label = stringResource(R.string.stat_flags),
                value = formatScore(result.flags),
                accent = FlagGold
            )
        )
    }
    if (result.distanceMetres > 0) {
        stats.add(
            ResultStat(
                label = stringResource(R.string.stat_distance),
                value = stringResource(R.string.fmt_metres, result.distanceMetres),
                accent = NeonCyan
            )
        )
    }
    if (result.dashBanked > 0) {
        stats.add(
            ResultStat(
                label = stringResource(R.string.stat_dash_banked),
                value = formatScore(result.dashBanked),
                accent = DangerRed
            )
        )
    }

    ScreenBackground(overlay = overlay) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .padding(horizontal = 22.dp, vertical = 18.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = stringResource(headline),
                style = MaterialTheme.typography.headlineMedium,
                color = TextPrimary,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(18.dp))

            Text(
                text = stringResource(R.string.over_score),
                style = MaterialTheme.typography.labelSmall,
                color = TextSecondary
            )
            Text(
                text = formatScore(shown),
                style = ScoreNumberStyle,
                color = NeonMagenta,
                modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite }
            )

            if (result.newBest) {
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = stringResource(R.string.over_new_best),
                    style = MaterialTheme.typography.titleMedium,
                    color = NeonCyan
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(16.dp)
            ) {
                val notches = minOf(result.flags, 26)
                drawLine(
                    color = OutlineDim,
                    start = Offset(0f, size.height / 2f),
                    end = Offset(size.width, size.height / 2f),
                    strokeWidth = 2.dp.toPx(),
                    cap = StrokeCap.Round
                )
                if (notches > 0) {
                    val step = size.width / (notches + 1)
                    for (index in 1..notches) {
                        val x = step * index
                        drawLine(
                            color = FlagGold,
                            start = Offset(x, size.height * 0.1f),
                            end = Offset(x, size.height * 0.9f),
                            strokeWidth = 2.dp.toPx(),
                            cap = StrokeCap.Round
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                if (stats.size >= 2) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        stats.chunked(2).forEach { chunk ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                chunk.forEach { stat ->
                                    StatCard(
                                        label = stat.label,
                                        value = stat.value,
                                        accent = stat.accent,
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                                if (chunk.size == 1) {
                                    Spacer(modifier = Modifier.weight(1f))
                                }
                            }
                        }
                    }
                } else {
                    Text(
                        text = stringResource(R.string.over_no_signal),
                        style = MaterialTheme.typography.labelSmall,
                        color = TextSecondary,
                        textAlign = TextAlign.Center
                    )
                }
            }

            TelemetryChip(
                label = stringResource(R.string.over_pace),
                value = stringResource(paceLabel),
                accent = NeonCyan
            )

            Spacer(modifier = Modifier.height(10.dp))

            TelemetryChip(
                label = stringResource(R.string.menu_best),
                value = formatScore(state.bestScore),
                accent = FlagGold
            )

            Spacer(modifier = Modifier.height(16.dp))

            PrimaryButton(
                text = stringResource(R.string.btn_play_again),
                onClick = onPlayAgain,
                iconRes = R.drawable.ic_refresh
            )

            Spacer(modifier = Modifier.height(12.dp))

            SecondaryButton(
                text = stringResource(R.string.btn_menu),
                onClick = onMenu,
                iconRes = R.drawable.icon_home,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}
