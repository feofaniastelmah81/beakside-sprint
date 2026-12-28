package com.medpuba6.gupmol.presentation.rules

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.medpuba6.gupmol.R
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
import com.medpuba6.gupmol.data.sample.SampleData

@Composable
fun RulesPanel(onBack: () -> Unit) {
    val overlay = Brush.verticalGradient(
        listOf(
            VoidBlack.copy(alpha = 0.88f),
            SurfaceDeep.copy(alpha = 0.88f),
            RailTint.copy(alpha = 0.92f)
        )
    )

    ScreenBackground(overlay = overlay) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .padding(horizontal = 20.dp, vertical = 18.dp)
        ) {
            Text(
                text = stringResource(R.string.rules_title),
                style = MaterialTheme.typography.headlineMedium,
                color = TextPrimary
            )

            Spacer(modifier = Modifier.height(16.dp))

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                SampleData.ruleCards.forEachIndexed { index, card ->
                    val accent = if (index % 2 == 0) NeonMagenta else NeonCyan
                    BracketSurface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        accent = accent,
                        armLength = 18.dp
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Image(
                                painter = painterResource(card.spriteRes),
                                contentDescription = null,
                                contentScale = ContentScale.Fit,
                                modifier = Modifier.size(46.dp)
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        painter = painterResource(card.iconRes),
                                        contentDescription = null,
                                        tint = accent,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = stringResource(card.titleRes),
                                        style = MaterialTheme.typography.titleMedium,
                                        color = accent
                                    )
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = stringResource(card.bodyRes),
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = TextSecondary
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            SecondaryButton(
                text = stringResource(R.string.btn_back),
                onClick = onBack,
                iconRes = R.drawable.ic_back,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}
