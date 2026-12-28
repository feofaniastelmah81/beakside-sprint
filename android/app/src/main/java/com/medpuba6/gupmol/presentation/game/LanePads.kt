package com.medpuba6.gupmol.presentation.game

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.medpuba6.gupmol.R
import com.medpuba6.gupmol.core.theme.NeonCyan
import com.medpuba6.gupmol.core.theme.SurfaceDeep

@Composable
fun LanePads(
    onLeft: () -> Unit,
    onRight: () -> Unit,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(8.dp)
    Box(modifier = modifier.fillMaxSize()) {
        Box(
            modifier = Modifier
                .align(Alignment.CenterStart)
                .width(96.dp)
                .fillMaxHeight(0.8f)
                .background(SurfaceDeep.copy(alpha = 0.35f), shape)
                .border(1.dp, NeonCyan.copy(alpha = 0.3f), shape)
                .clickable(onClick = onLeft),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                painter = painterResource(R.drawable.ic_lane_left),
                contentDescription = stringResource(R.string.cd_lane_left),
                tint = NeonCyan,
                modifier = Modifier.size(32.dp)
            )
        }
        Box(
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .width(96.dp)
                .fillMaxHeight(0.8f)
                .background(SurfaceDeep.copy(alpha = 0.35f), shape)
                .border(1.dp, NeonCyan.copy(alpha = 0.3f), shape)
                .clickable(onClick = onRight),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                painter = painterResource(R.drawable.ic_lane_right),
                contentDescription = stringResource(R.string.cd_lane_right),
                tint = NeonCyan,
                modifier = Modifier.size(32.dp)
            )
        }
    }
}
