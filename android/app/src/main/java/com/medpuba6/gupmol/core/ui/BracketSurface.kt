package com.medpuba6.gupmol.core.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.medpuba6.gupmol.core.theme.SurfaceDeep

@Composable
fun BracketSurface(
    modifier: Modifier = Modifier,
    accent: Color,
    fill: Color = SurfaceDeep.copy(alpha = 0.88f),
    cornerRadius: Dp = 8.dp,
    armLength: Dp = 22.dp,
    borderAlpha: Float = 0.45f,
    content: @Composable BoxScope.() -> Unit
) {
    val shape = RoundedCornerShape(cornerRadius)
    Box(
        modifier = modifier
            .background(fill, shape)
            .border(1.dp, accent.copy(alpha = borderAlpha), shape)
            .drawBehind {
                val arm = armLength.toPx()
                val inset = 6.dp.toPx()
                val stroke = 2.dp.toPx()
                val w = size.width
                val h = size.height
                val corners = listOf(
                    Triple(Offset(inset, inset), Offset(inset + arm, inset), Offset(inset, inset + arm)),
                    Triple(Offset(w - inset, inset), Offset(w - inset - arm, inset), Offset(w - inset, inset + arm)),
                    Triple(Offset(inset, h - inset), Offset(inset + arm, h - inset), Offset(inset, h - inset - arm)),
                    Triple(
                        Offset(w - inset, h - inset),
                        Offset(w - inset - arm, h - inset),
                        Offset(w - inset, h - inset - arm)
                    )
                )
                corners.forEach { corner ->
                    drawLine(accent, corner.first, corner.second, stroke, StrokeCap.Round)
                    drawLine(accent, corner.first, corner.third, stroke, StrokeCap.Round)
                }
            },
        content = content
    )
}
