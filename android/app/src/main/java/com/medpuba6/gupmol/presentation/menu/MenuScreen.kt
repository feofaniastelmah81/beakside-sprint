package com.medpuba6.gupmol.presentation.menu

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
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
import com.medpuba6.gupmol.core.theme.FlagGold
import com.medpuba6.gupmol.core.theme.NeonCyan
import com.medpuba6.gupmol.core.theme.NeonMagenta
import com.medpuba6.gupmol.core.theme.RailTint
import com.medpuba6.gupmol.core.theme.SurfaceDeep
import com.medpuba6.gupmol.core.theme.TextPrimary
import com.medpuba6.gupmol.core.theme.TextSecondary
import com.medpuba6.gupmol.core.theme.VoidBlack
import com.medpuba6.gupmol.core.ui.BracketSurface
import com.medpuba6.gupmol.core.ui.ScreenBackground
import com.medpuba6.gupmol.core.ui.SecondaryButton
import com.medpuba6.gupmol.core.ui.StatCard
import com.medpuba6.gupmol.core.ui.TelemetryChip
import com.medpuba6.gupmol.core.ui.PrimaryButton
import com.medpuba6.gupmol.core.ui.formatPadded
import com.medpuba6.gupmol.core.ui.formatScore

@Composable
fun MenuScreen(
    onStartRun: () -> Unit,
    onRules: () -> Unit,
    onSettings: () -> Unit
) {
    val menuViewModel: MenuViewModel = viewModel(factory = AppViewModelFactory)
    val state by menuViewModel.state.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        menuViewModel.refresh()
    }

    MenuContent(
        state = state,
        onStartRun = onStartRun,
        onRules = onRules,
        onSettings = onSettings
    )
}

@Composable
private fun MenuContent(
    state: MenuUiState,
    onStartRun: () -> Unit,
    onRules: () -> Unit,
    onSettings: () -> Unit
) {
    var entered by remember { mutableStateOf(false) }
    val heroLift by animateDpAsState(
        targetValue = if (entered) 0.dp else 24.dp,
        animationSpec = tween(420, easing = FastOutSlowInEasing),
        label = "heroLift"
    )
    val heroAlpha by animateFloatAsState(
        targetValue = if (entered) 1f else 0f,
        animationSpec = tween(420, easing = FastOutSlowInEasing),
        label = "heroAlpha"
    )
    val ctaScale by animateFloatAsState(
        targetValue = if (entered) 1f else 0.94f,
        animationSpec = tween(360, delayMillis = 120, easing = FastOutSlowInEasing),
        label = "ctaScale"
    )
    LaunchedEffect(Unit) {
        entered = true
    }

    val overlay = Brush.verticalGradient(
        listOf(
            VoidBlack.copy(alpha = 0.70f),
            SurfaceDeep.copy(alpha = 0.80f),
            RailTint.copy(alpha = 0.90f)
        )
    )

    val combo = state.topCombo
    val flags = state.totalFlags
    val showCombo = combo > 0
    val showFlags = flags > 0
    val showStats = showCombo && showFlags

    ScreenBackground(overlay = overlay) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .padding(start = 20.dp, end = 20.dp, top = 16.dp, bottom = 34.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Image(
                    painter = painterResource(R.drawable.logo),
                    contentDescription = stringResource(R.string.cd_logo),
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.size(40.dp)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = stringResource(R.string.app_title),
                    style = MaterialTheme.typography.titleMedium,
                    color = TextPrimary,
                    modifier = Modifier.weight(1f)
                )
                TelemetryChip(
                    label = stringResource(R.string.menu_best),
                    value = formatPadded(state.bestScore, 4),
                    accent = NeonCyan
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                BracketSurface(
                    modifier = Modifier
                        .weight(2f)
                        .fillMaxHeight()
                        .offset(y = heroLift)
                        .alpha(heroAlpha),
                    accent = NeonMagenta,
                    armLength = 26.dp
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val w = size.width
                        val h = size.height
                        val gap = w * 0.22f
                        listOf(w / 2f - gap, w / 2f + gap).forEach { x ->
                            drawLine(
                                color = NeonCyan.copy(alpha = 0.22f),
                                start = Offset(x, h * 0.18f),
                                end = Offset(x, h * 0.92f),
                                strokeWidth = 2.dp.toPx(),
                                cap = StrokeCap.Round
                            )
                        }
                    }
                    Image(
                        painter = painterResource(R.drawable.sprite_1),
                        contentDescription = stringResource(R.string.cd_bird),
                        contentScale = ContentScale.Fit,
                        modifier = Modifier
                            .align(Alignment.Center)
                            .size(104.dp)
                    )
                }

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight(),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    if (showStats) {
                        StatCard(
                            label = stringResource(R.string.stat_top_combo),
                            value = stringResource(R.string.fmt_multiplier, combo),
                            accent = NeonMagenta,
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f)
                                .alpha(heroAlpha)
                        )
                        StatCard(
                            label = stringResource(R.string.stat_flags),
                            value = formatScore(flags),
                            accent = FlagGold,
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f)
                                .alpha(heroAlpha)
                        )
                    } else {
                        BracketSurface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .fillMaxHeight()
                                .alpha(heroAlpha),
                            accent = NeonCyan,
                            armLength = 16.dp,
                            borderAlpha = 0.3f
                        ) {
                            Text(
                                text = stringResource(R.string.menu_no_run),
                                style = MaterialTheme.typography.labelSmall,
                                color = TextSecondary,
                                textAlign = TextAlign.Center,
                                modifier = Modifier
                                    .align(Alignment.Center)
                                    .padding(horizontal = 10.dp)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                SecondaryButton(
                    text = stringResource(R.string.menu_rules),
                    onClick = onRules,
                    iconRes = R.drawable.ic_rules,
                    modifier = Modifier.weight(1f)
                )
                SecondaryButton(
                    text = stringResource(R.string.menu_settings),
                    onClick = onSettings,
                    iconRes = R.drawable.ic_settings,
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = stringResource(R.string.menu_hint),
                style = MaterialTheme.typography.labelSmall,
                color = TextSecondary,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(10.dp))

            Box(modifier = Modifier.scale(ctaScale)) {
                PrimaryButton(
                    text = stringResource(R.string.btn_start_run),
                    onClick = onStartRun,
                    iconRes = R.drawable.ic_play
                )
            }
        }
    }
}
