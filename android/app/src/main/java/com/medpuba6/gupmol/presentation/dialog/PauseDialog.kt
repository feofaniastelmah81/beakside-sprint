package com.medpuba6.gupmol.presentation.dialog

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.medpuba6.gupmol.R
import com.medpuba6.gupmol.core.theme.HudNumberStyle
import com.medpuba6.gupmol.core.theme.NeonCyan
import com.medpuba6.gupmol.core.theme.TextPrimary
import com.medpuba6.gupmol.core.theme.TextSecondary
import com.medpuba6.gupmol.core.ui.BracketSurface
import com.medpuba6.gupmol.core.ui.SecondaryButton
import com.medpuba6.gupmol.core.ui.formatScore

@Composable
fun PauseDialog(
    score: Int,
    onResume: () -> Unit,
    onMenu: () -> Unit
) {
    Dialog(onDismissRequest = onResume) {
        BracketSurface(
            modifier = Modifier.fillMaxWidth(),
            accent = NeonCyan,
            armLength = 24.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 22.dp, vertical = 26.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = stringResource(R.string.pause_title),
                    style = MaterialTheme.typography.headlineMedium,
                    color = TextPrimary,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = stringResource(R.string.hud_score),
                    style = MaterialTheme.typography.labelSmall,
                    color = TextSecondary
                )
                Text(
                    text = formatScore(score),
                    style = HudNumberStyle,
                    color = NeonCyan
                )
                Spacer(modifier = Modifier.height(22.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    SecondaryButton(
                        text = stringResource(R.string.btn_resume),
                        onClick = onResume,
                        modifier = Modifier.weight(1f)
                    )
                    SecondaryButton(
                        text = stringResource(R.string.btn_menu),
                        onClick = onMenu,
                        iconRes = R.drawable.icon_home,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}
