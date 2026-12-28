package com.medpuba6.gupmol.core.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.medpuba6.gupmol.core.theme.SurfaceDeep
import com.medpuba6.gupmol.core.theme.TextPrimary
import com.medpuba6.gupmol.core.theme.TextSecondary

@Composable
fun TelemetryChip(
    label: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier,
    iconRes: Int? = null,
    iconDescription: String? = null
) {
    val shape = RoundedCornerShape(6.dp)
    Row(
        modifier = modifier
            .defaultMinSize(minHeight = 32.dp)
            .background(SurfaceDeep.copy(alpha = 0.82f), shape)
            .border(1.dp, accent.copy(alpha = 0.4f), shape)
            .padding(horizontal = 10.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        if (iconRes != null) {
            Icon(
                painter = painterResource(iconRes),
                contentDescription = iconDescription,
                tint = accent,
                modifier = Modifier.size(16.dp)
            )
        }
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = TextSecondary,
            modifier = Modifier.padding(start = if (iconRes != null) 6.dp else 0.dp)
        )
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium,
            color = TextPrimary,
            modifier = Modifier.padding(start = 8.dp)
        )
    }
}
