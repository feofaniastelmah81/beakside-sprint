package com.medpuba6.gupmol.presentation.game

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.unit.dp
import com.medpuba6.gupmol.R
import com.medpuba6.gupmol.core.theme.NeonCyan
import com.medpuba6.gupmol.core.theme.NeonCyanDeep
import com.medpuba6.gupmol.core.theme.OutlineDim
import com.medpuba6.gupmol.core.theme.SurfaceDeep
import com.medpuba6.gupmol.core.theme.SurfaceRaised
import com.medpuba6.gupmol.core.theme.TextMuted
import com.medpuba6.gupmol.core.theme.TextPrimary
import com.medpuba6.gupmol.core.theme.TextSecondary

@Composable
fun DashControl(
    charges: Int,
    enabled: Boolean,
    onDash: () -> Unit,
    modifier: Modifier = Modifier
) {
    val readyLabel = stringResource(R.string.state_dash_ready)
    val idleLabel = stringResource(R.string.state_dash_unavailable)
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.End
    ) {
        Row(
            modifier = Modifier
                .background(SurfaceDeep.copy(alpha = 0.85f), RoundedCornerShape(6.dp))
                .border(1.dp, NeonCyan.copy(alpha = 0.35f), RoundedCornerShape(6.dp))
                .padding(horizontal = 10.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Image(
                painter = painterResource(R.drawable.sprite_5),
                contentDescription = stringResource(R.string.cd_dash_cell),
                contentScale = ContentScale.Fit,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = stringResource(R.string.fmt_dash_charges, charges),
                style = MaterialTheme.typography.labelSmall,
                color = if (charges > 0) TextPrimary else TextSecondary
            )
        }

        Spacer(modifier = Modifier.width(14.dp))

        Button(
            onClick = onDash,
            enabled = enabled,
            shape = CircleShape,
            border = BorderStroke(2.dp, if (enabled) TextPrimary.copy(alpha = 0.7f) else OutlineDim),
            colors = ButtonDefaults.buttonColors(
                containerColor = Color.Transparent,
                disabledContainerColor = Color.Transparent
            ),
            contentPadding = PaddingValues(0.dp),
            modifier = Modifier
                .size(76.dp)
                .semantics { stateDescription = if (enabled) readyLabel else idleLabel }
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        brush = if (enabled) {
                            Brush.radialGradient(listOf(NeonCyan, NeonCyanDeep))
                        } else {
                            Brush.radialGradient(listOf(SurfaceRaised, SurfaceDeep))
                        },
                        shape = CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = stringResource(R.string.btn_dash),
                    style = MaterialTheme.typography.titleMedium,
                    color = if (enabled) TextPrimary else TextMuted
                )
            }
        }
    }
}
