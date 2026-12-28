package com.medpuba6.gupmol.presentation.game

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.medpuba6.gupmol.R
import com.medpuba6.gupmol.core.theme.HudNumberStyle
import com.medpuba6.gupmol.core.theme.NeonCyan
import com.medpuba6.gupmol.core.theme.NeonMagenta
import com.medpuba6.gupmol.core.theme.OutlineDim
import com.medpuba6.gupmol.core.theme.SurfaceDeep
import com.medpuba6.gupmol.core.theme.TextPrimary
import com.medpuba6.gupmol.core.theme.TextSecondary
import com.medpuba6.gupmol.core.ui.formatScore

@Composable
fun GameHud(
    score: Int,
    multiplier: Int,
    streakProgress: Float,
    feathers: Int,
    maxFeathers: Int,
    comboPulse: Int,
    onPause: () -> Unit,
    modifier: Modifier = Modifier
) {
    val pulse = remember { Animatable(1f) }
    LaunchedEffect(comboPulse) {
        if (comboPulse > 0) {
            pulse.animateTo(1.18f, animationSpec = tween(220))
            pulse.animateTo(1f, animationSpec = tween(220))
        }
    }
    val scoreLabel = stringResource(R.string.state_score, score, multiplier)
    val featherLabel = stringResource(R.string.state_feathers, feathers, maxFeathers)

    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(68.dp)
            .background(SurfaceDeep.copy(alpha = 0.8f))
            .padding(horizontal = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .semantics {
                    liveRegion = LiveRegionMode.Polite
                    contentDescription = scoreLabel
                }
        ) {
            Text(
                text = stringResource(R.string.hud_score),
                style = MaterialTheme.typography.labelSmall,
                color = TextSecondary
            )
            Text(
                text = formatScore(score),
                style = HudNumberStyle,
                color = TextPrimary
            )
        }

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.width(84.dp)
        ) {
            Box(
                modifier = Modifier
                    .scale(pulse.value)
                    .background(SurfaceDeep.copy(alpha = 0.9f), RoundedCornerShape(6.dp))
                    .border(1.dp, NeonMagenta.copy(alpha = 0.5f), RoundedCornerShape(6.dp))
                    .padding(horizontal = 10.dp, vertical = 3.dp)
            ) {
                Text(
                    text = stringResource(R.string.fmt_multiplier, multiplier),
                    style = MaterialTheme.typography.titleMedium,
                    color = NeonMagenta
                )
            }
            Spacer(modifier = Modifier.height(5.dp))
            Box(
                modifier = Modifier
                    .width(64.dp)
                    .height(3.dp)
                    .background(OutlineDim, RoundedCornerShape(2.dp))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(streakProgress.coerceIn(0f, 1f))
                        .height(3.dp)
                        .background(NeonCyan, RoundedCornerShape(2.dp))
                )
            }
            Spacer(modifier = Modifier.height(3.dp))
            Text(
                text = stringResource(R.string.hud_combo),
                style = MaterialTheme.typography.labelSmall,
                color = TextSecondary
            )
        }

        Row(
            modifier = Modifier
                .weight(1f)
                .semantics { contentDescription = featherLabel },
            horizontalArrangement = Arrangement.End,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Canvas(
                modifier = Modifier
                    .width(62.dp)
                    .height(20.dp)
            ) {
                val step = size.width / maxFeathers
                for (index in 0 until maxFeathers) {
                    val cx = step * (index + 0.5f)
                    val tint = if (index < feathers) NeonCyan else OutlineDim
                    drawLine(
                        color = tint,
                        start = Offset(cx - 7.dp.toPx(), size.height * 0.72f),
                        end = Offset(cx, size.height * 0.24f),
                        strokeWidth = 2.5f * 1.dp.toPx(),
                        cap = StrokeCap.Round
                    )
                    drawLine(
                        color = tint,
                        start = Offset(cx, size.height * 0.24f),
                        end = Offset(cx + 7.dp.toPx(), size.height * 0.72f),
                        strokeWidth = 2.5f * 1.dp.toPx(),
                        cap = StrokeCap.Round
                    )
                }
            }
            Spacer(modifier = Modifier.width(6.dp))
            IconButton(
                onClick = onPause,
                modifier = Modifier
                    .size(48.dp)
                    .background(SurfaceDeep.copy(alpha = 0.9f), CircleShape)
                    .border(1.dp, NeonCyan.copy(alpha = 0.4f), CircleShape)
            ) {
                Image(
                    painter = painterResource(R.drawable.icon_pause),
                    contentDescription = stringResource(R.string.cd_pause),
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.size(22.dp)
                )
            }
        }
    }
}
