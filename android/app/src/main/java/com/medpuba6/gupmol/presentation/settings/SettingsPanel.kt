package com.medpuba6.gupmol.presentation.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.medpuba6.gupmol.R
import com.medpuba6.gupmol.core.di.AppViewModelFactory
import com.medpuba6.gupmol.core.theme.NeonCyan
import com.medpuba6.gupmol.core.theme.NeonMagenta
import com.medpuba6.gupmol.core.theme.OutlineDim
import com.medpuba6.gupmol.core.theme.RailTint
import com.medpuba6.gupmol.core.theme.SurfaceDeep
import com.medpuba6.gupmol.core.theme.SurfaceRaised
import com.medpuba6.gupmol.core.theme.TextMuted
import com.medpuba6.gupmol.core.theme.TextPrimary
import com.medpuba6.gupmol.core.theme.TextSecondary
import com.medpuba6.gupmol.core.theme.VoidBlack
import com.medpuba6.gupmol.core.ui.BracketSurface
import com.medpuba6.gupmol.core.ui.ScreenBackground
import com.medpuba6.gupmol.core.ui.SecondaryButton
import com.medpuba6.gupmol.domain.model.ControlScheme
import com.medpuba6.gupmol.domain.model.Pace

@Composable
fun SettingsPanel(onBack: () -> Unit) {
    val settingsViewModel: SettingsViewModel = viewModel(factory = AppViewModelFactory)
    val state by settingsViewModel.state.collectAsStateWithLifecycle()

    val overlay = Brush.verticalGradient(
        listOf(
            VoidBlack.copy(alpha = 0.9f),
            SurfaceRaised.copy(alpha = 0.88f),
            RailTint.copy(alpha = 0.92f)
        )
    )
    val selectedLabel = stringResource(R.string.state_option_selected)
    val idleLabel = stringResource(R.string.state_option_idle)

    ScreenBackground(overlay = overlay) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .padding(horizontal = 20.dp, vertical = 18.dp)
        ) {
            Text(
                text = stringResource(R.string.settings_title),
                style = MaterialTheme.typography.headlineMedium,
                color = TextPrimary
            )

            Spacer(modifier = Modifier.height(16.dp))

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                BracketSurface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    accent = NeonMagenta,
                    armLength = 18.dp
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = stringResource(R.string.settings_control),
                            style = MaterialTheme.typography.titleMedium,
                            color = NeonMagenta
                        )
                        Text(
                            text = stringResource(R.string.settings_control_body),
                            style = MaterialTheme.typography.bodyLarge,
                            color = TextSecondary
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            OptionChip(
                                text = stringResource(R.string.settings_control_track),
                                selected = state.control == ControlScheme.TRACK_TOUCH,
                                selectedLabel = selectedLabel,
                                idleLabel = idleLabel,
                                accent = NeonMagenta,
                                onClick = { settingsViewModel.selectControl(ControlScheme.TRACK_TOUCH) }
                            )
                            OptionChip(
                                text = stringResource(R.string.settings_control_pads),
                                selected = state.control == ControlScheme.TWIN_PADS,
                                selectedLabel = selectedLabel,
                                idleLabel = idleLabel,
                                accent = NeonMagenta,
                                onClick = { settingsViewModel.selectControl(ControlScheme.TWIN_PADS) }
                            )
                        }
                    }
                }

                BracketSurface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    accent = NeonCyan,
                    armLength = 18.dp
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = stringResource(R.string.settings_pace),
                            style = MaterialTheme.typography.titleMedium,
                            color = NeonCyan
                        )
                        Text(
                            text = stringResource(R.string.settings_pace_body),
                            style = MaterialTheme.typography.bodyLarge,
                            color = TextSecondary
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            OptionChip(
                                text = stringResource(R.string.settings_pace_steady),
                                selected = state.pace == Pace.STEADY,
                                selectedLabel = selectedLabel,
                                idleLabel = idleLabel,
                                accent = NeonCyan,
                                onClick = { settingsViewModel.selectPace(Pace.STEADY) }
                            )
                            OptionChip(
                                text = stringResource(R.string.settings_pace_swift),
                                selected = state.pace == Pace.SWIFT,
                                selectedLabel = selectedLabel,
                                idleLabel = idleLabel,
                                accent = NeonCyan,
                                onClick = { settingsViewModel.selectPace(Pace.SWIFT) }
                            )
                        }
                    }
                }

                BracketSurface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    accent = NeonMagenta,
                    armLength = 18.dp
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = stringResource(R.string.settings_hints),
                                style = MaterialTheme.typography.titleMedium,
                                color = NeonMagenta
                            )
                            Text(
                                text = stringResource(R.string.settings_hints_body),
                                style = MaterialTheme.typography.bodyLarge,
                                color = TextSecondary
                            )
                        }
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Switch(
                                checked = state.laneHints,
                                onCheckedChange = { settingsViewModel.toggleLaneHints(it) },
                                colors = SwitchDefaults.colors(
                                    checkedThumbColor = VoidBlack,
                                    checkedTrackColor = NeonCyan,
                                    uncheckedThumbColor = TextMuted,
                                    uncheckedTrackColor = SurfaceDeep
                                )
                            )
                            Text(
                                text = if (state.laneHints) {
                                    stringResource(R.string.settings_on)
                                } else {
                                    stringResource(R.string.settings_off)
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = TextSecondary
                            )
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

@Composable
private fun RowScope.OptionChip(
    text: String,
    selected: Boolean,
    selectedLabel: String,
    idleLabel: String,
    accent: Color,
    onClick: () -> Unit
) {
    val shape = RoundedCornerShape(6.dp)
    Box(
        modifier = Modifier
            .weight(1f)
            .height(48.dp)
            .background(
                if (selected) accent.copy(alpha = 0.22f) else SurfaceDeep.copy(alpha = 0.7f),
                shape
            )
            .border(1.dp, if (selected) accent else OutlineDim, shape)
            .clickable(onClick = onClick)
            .semantics { stateDescription = if (selected) selectedLabel else idleLabel },
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            color = if (selected) TextPrimary else TextSecondary,
            textAlign = TextAlign.Center
        )
    }
}
