package com.medpuba6.gupmol.presentation.game

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.medpuba6.gupmol.R
import com.medpuba6.gupmol.core.config.GameConfig
import com.medpuba6.gupmol.core.theme.DangerRed
import com.medpuba6.gupmol.core.theme.FlagGold
import com.medpuba6.gupmol.core.theme.NeonCyan
import com.medpuba6.gupmol.core.theme.NeonMagenta
import com.medpuba6.gupmol.core.theme.RailTint
import com.medpuba6.gupmol.core.theme.SurfaceRaised
import com.medpuba6.gupmol.domain.model.ObjectKind
import kotlin.math.floor

@Composable
fun SprintTrack(
    state: State<GameUiState>,
    modifier: Modifier = Modifier
) {
    val birdArt = painterResource(R.drawable.sprite_1)
    val flagArt = painterResource(R.drawable.sprite_2)
    val barrierArt = painterResource(R.drawable.sprite_3)
    val gateArt = painterResource(R.drawable.sprite_4)
    val cellArt = painterResource(R.drawable.sprite_5)

    Canvas(modifier = modifier) {
        val current = state.value
        val frame = (GameConfig.TRACK_PAD_DP + GameConfig.TRACK_BORDER_DP).dp.toPx()
        val maxWidth = minOf(size.width - 32.dp.toPx(), GameConfig.TRACK_MAX_WIDTH_DP.dp.toPx())
        val laneWidth = floor((maxWidth - 2f * frame) / 2f)
        val trackWidth = laneWidth * 2f + 2f * frame
        val left = (size.width - trackWidth) / 2f
        val trackHeight = size.height
        val birdY = trackHeight * GameConfig.BIRD_REST_FRACTION
        val radius = CornerRadius(8.dp.toPx(), 8.dp.toPx())

        drawRoundRect(
            brush = Brush.verticalGradient(
                listOf(RailTint.copy(alpha = 0.62f), SurfaceRaised.copy(alpha = 0.42f))
            ),
            topLeft = Offset(left, 0f),
            size = Size(trackWidth, trackHeight),
            cornerRadius = radius
        )
        drawRoundRect(
            color = NeonCyan.copy(alpha = 0.3f),
            topLeft = Offset(left, 0f),
            size = Size(trackWidth, trackHeight),
            cornerRadius = radius,
            style = Stroke(width = GameConfig.TRACK_BORDER_DP.dp.toPx())
        )

        val chevronStep = 72.dp.toPx()
        val scroll = (current.parallaxDp.dp.toPx()) % chevronStep
        var chevronY = -chevronStep + scroll
        while (chevronY < trackHeight) {
            for (laneIndex in 0 until 2) {
                val cx = left + frame + laneWidth * (laneIndex + 0.5f)
                drawLine(
                    color = NeonCyan.copy(alpha = 0.10f),
                    start = Offset(cx - laneWidth * 0.26f, chevronY),
                    end = Offset(cx, chevronY + 10.dp.toPx()),
                    strokeWidth = 2.dp.toPx(),
                    cap = StrokeCap.Round
                )
                drawLine(
                    color = NeonCyan.copy(alpha = 0.10f),
                    start = Offset(cx, chevronY + 10.dp.toPx()),
                    end = Offset(cx + laneWidth * 0.26f, chevronY),
                    strokeWidth = 2.dp.toPx(),
                    cap = StrokeCap.Round
                )
            }
            chevronY += chevronStep
        }

        val centreX = left + frame + laneWidth
        var dashY = 0f
        val dashLength = 14.dp.toPx()
        while (dashY < trackHeight) {
            drawLine(
                color = NeonCyan.copy(alpha = 0.25f),
                start = Offset(centreX, dashY),
                end = Offset(centreX, dashY + dashLength),
                strokeWidth = 2.dp.toPx(),
                cap = StrokeCap.Round
            )
            dashY += dashLength * 2f
        }

        current.items.forEach { item ->
            val y = birdY - item.aheadDp.dp.toPx()
            when (item.kind) {
                ObjectKind.FLAG -> {
                    val cx = laneCentre(left, frame, laneWidth, item.laneIndex)
                    drawCircle(
                        color = FlagGold.copy(alpha = 0.18f),
                        radius = 30.dp.toPx(),
                        center = Offset(cx, y)
                    )
                    drawSprite(flagArt, cx, y, 44.dp.toPx())
                }

                ObjectKind.DASH_CELL -> {
                    val cx = laneCentre(left, frame, laneWidth, item.laneIndex)
                    drawCircle(
                        color = NeonCyan.copy(alpha = 0.2f),
                        radius = 28.dp.toPx(),
                        center = Offset(cx, y)
                    )
                    drawSprite(cellArt, cx, y, 40.dp.toPx())
                }

                ObjectKind.BARRIER -> {
                    val cx = laneCentre(left, frame, laneWidth, item.laneIndex)
                    drawRoundRect(
                        color = DangerRed.copy(alpha = 0.26f),
                        topLeft = Offset(cx - laneWidth * 0.42f, y - 28.dp.toPx()),
                        size = Size(laneWidth * 0.84f, 56.dp.toPx()),
                        cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx())
                    )
                    drawRoundRect(
                        color = DangerRed,
                        topLeft = Offset(cx - laneWidth * 0.42f, y - 28.dp.toPx()),
                        size = Size(laneWidth * 0.84f, 56.dp.toPx()),
                        cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx()),
                        style = Stroke(width = 2.dp.toPx())
                    )
                    drawSprite(barrierArt, cx, y, 52.dp.toPx())
                }

                ObjectKind.GATE -> {
                    val cx = left + frame + laneWidth
                    val width = laneWidth * 2f - 8.dp.toPx()
                    drawRoundRect(
                        color = NeonCyan.copy(alpha = 0.16f),
                        topLeft = Offset(cx - width / 2f, y - 32.dp.toPx()),
                        size = Size(width, 64.dp.toPx()),
                        cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx())
                    )
                    drawRoundRect(
                        color = NeonCyan,
                        topLeft = Offset(cx - width / 2f, y - 32.dp.toPx()),
                        size = Size(width, 64.dp.toPx()),
                        cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx()),
                        style = Stroke(width = 2.dp.toPx())
                    )
                    drawSprite(gateArt, cx, y, 64.dp.toPx())
                }

                ObjectKind.BEACON -> {
                    if (current.laneHints) {
                        val cx = laneCentre(left, frame, laneWidth, item.laneIndex)
                        for (step in 0 until item.clusterSize) {
                            val oy = y + step * 10.dp.toPx()
                            drawLine(
                                color = NeonMagenta.copy(alpha = 0.7f),
                                start = Offset(cx - 12.dp.toPx(), oy),
                                end = Offset(cx, oy - 8.dp.toPx()),
                                strokeWidth = 2.5f * 1.dp.toPx(),
                                cap = StrokeCap.Round
                            )
                            drawLine(
                                color = NeonMagenta.copy(alpha = 0.7f),
                                start = Offset(cx, oy - 8.dp.toPx()),
                                end = Offset(cx + 12.dp.toPx(), oy),
                                strokeWidth = 2.5f * 1.dp.toPx(),
                                cap = StrokeCap.Round
                            )
                        }
                    }
                }
            }
        }

        val birdX = left + frame + laneWidth * (current.birdLane + 0.5f)
        if (current.dashing) {
            drawRoundRect(
                brush = Brush.verticalGradient(
                    listOf(NeonCyan.copy(alpha = 0f), NeonMagenta.copy(alpha = 0.45f))
                ),
                topLeft = Offset(birdX - 18.dp.toPx(), birdY - 150.dp.toPx()),
                size = Size(36.dp.toPx(), 150.dp.toPx()),
                cornerRadius = CornerRadius(18.dp.toPx(), 18.dp.toPx())
            )
        }
        if (current.laneHints) {
            val trailAlpha = listOf(0.3f, 0.18f, 0.08f)
            trailAlpha.forEachIndexed { index, alpha ->
                drawSprite(
                    birdArt,
                    birdX,
                    birdY + (index + 1) * 16.dp.toPx(),
                    72.dp.toPx(),
                    alpha
                )
            }
        }
        val birdAlpha = if (current.stunned) 0.4f else 1f
        drawSprite(birdArt, birdX, birdY, 72.dp.toPx(), birdAlpha)
        if (current.stunned) {
            drawCircle(
                color = DangerRed.copy(alpha = 0.3f),
                radius = 46.dp.toPx(),
                center = Offset(birdX, birdY),
                style = Stroke(width = 2.dp.toPx())
            )
        }
    }
}

private fun laneCentre(left: Float, frame: Float, laneWidth: Float, laneIndex: Int): Float {
    val safeIndex = if (laneIndex < 0) 0 else laneIndex
    return left + frame + laneWidth * (safeIndex + 0.5f)
}

private fun DrawScope.drawSprite(
    painter: Painter,
    centreX: Float,
    centreY: Float,
    target: Float,
    alpha: Float = 1f
) {
    val intrinsic = painter.intrinsicSize
    val ratio = if (intrinsic.width > 0f && intrinsic.height > 0f) {
        intrinsic.height / intrinsic.width
    } else {
        1f
    }
    val width = target
    val height = target * ratio
    translate(left = centreX - width / 2f, top = centreY - height / 2f) {
        with(painter) {
            draw(size = Size(width, height), alpha = alpha)
        }
    }
}
