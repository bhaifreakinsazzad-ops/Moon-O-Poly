package com.example.ui.components

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Diamond
import androidx.compose.material.icons.rounded.DirectionsCar
import androidx.compose.material.icons.rounded.Engineering
import androidx.compose.material.icons.rounded.FlightLand
import androidx.compose.material.icons.rounded.Radar
import androidx.compose.material.icons.rounded.RocketLaunch
import androidx.compose.material.icons.rounded.SatelliteAlt
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.model.TokenStyle
import com.example.model.TokenType
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

fun TokenType.icon(): ImageVector = when (this) {
    TokenType.ROCKET -> Icons.Rounded.RocketLaunch
    TokenType.ROVER -> Icons.Rounded.DirectionsCar
    TokenType.SATELLITE -> Icons.Rounded.SatelliteAlt
    TokenType.HELMET -> Icons.Rounded.Engineering
    TokenType.LANDER -> Icons.Rounded.FlightLand
    TokenType.COMET -> Icons.Rounded.AutoAwesome
    TokenType.OBSERVATORY -> Icons.Rounded.Radar
    TokenType.CRYSTAL -> Icons.Rounded.Diamond
}

@Composable
fun PlayerTokenBadge(
    token: TokenType,
    color: Color,
    size: Dp = 26.dp,
    modifier: Modifier = Modifier,
    tokenStyle: TokenStyle = TokenStyle.ORBITAL_RING,
    isActive: Boolean = false
) {
    val pulseAlpha = if (isActive) {
        val transition = rememberInfiniteTransition(label = "active_token_pulse")
        val alpha by transition.animateFloat(
            initialValue = 0.25f,
            targetValue = 0.75f,
            animationSpec = infiniteRepeatable(
                animation = tween(900),
                repeatMode = RepeatMode.Reverse
            ),
            label = "pulse_alpha"
        )
        alpha
    } else {
        0f
    }

    val darkBg = MaterialTheme.colorScheme.background

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier.size(size)
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = this.size.width
            val h = this.size.height
            val center = Offset(w / 2f, h / 2f)
            val radius = minOf(w, h) / 2f

            if (isActive && pulseAlpha > 0f) {
                drawCircle(
                    color = color.copy(alpha = pulseAlpha * 0.45f),
                    radius = radius * 1.24f,
                    center = center
                )
            }

            when (tokenStyle) {
                TokenStyle.ORBITAL_RING -> {
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(color, color.copy(alpha = 0.85f)),
                            center = center,
                            radius = radius * 0.88f
                        ),
                        radius = radius * 0.84f,
                        center = center
                    )
                    drawCircle(
                        color = Color.White.copy(alpha = 0.88f),
                        radius = radius * 0.84f,
                        center = center,
                        style = Stroke(width = (radius * 0.12f).coerceAtLeast(1.2f))
                    )
                    rotate(degrees = -24f, pivot = center) {
                        drawOval(
                            color = Color.White.copy(alpha = 0.85f),
                            topLeft = Offset(center.x - radius * 1.02f, center.y - radius * 0.32f),
                            size = androidx.compose.ui.geometry.Size(radius * 2.04f, radius * 0.64f),
                            style = Stroke(width = (radius * 0.09f).coerceAtLeast(1f))
                        )
                    }
                }

                TokenStyle.HEX_SHIELD -> {
                    val hexPath = polygonPath(center, radius * 0.94f, sides = 6, rotationDeg = -90f)
                    drawPath(
                        path = hexPath,
                        brush = Brush.linearGradient(listOf(color, color.copy(alpha = 0.78f)))
                    )
                    drawPath(
                        path = hexPath,
                        color = Color.White.copy(alpha = 0.9f),
                        style = Stroke(width = (radius * 0.12f).coerceAtLeast(1.2f))
                    )
                }

                TokenStyle.STAR_CREST -> {
                    val starPath = starPath(center, outerRadius = radius * 0.98f, innerRadius = radius * 0.7f, points = 8)
                    drawPath(
                        path = starPath,
                        color = color
                    )
                    drawPath(
                        path = starPath,
                        color = Color.White.copy(alpha = 0.88f),
                        style = Stroke(width = (radius * 0.1f).coerceAtLeast(1f))
                    )
                }

                TokenStyle.SOLAR_DISC -> {
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(Color.White.copy(alpha = 0.35f), color),
                            center = center,
                            radius = radius * 0.92f
                        ),
                        radius = radius * 0.92f,
                        center = center
                    )
                    drawCircle(
                        color = darkBg.copy(alpha = 0.5f),
                        radius = radius * 0.76f,
                        center = center,
                        style = Stroke(width = (radius * 0.08f).coerceAtLeast(1f))
                    )
                    drawCircle(
                        color = Color.White.copy(alpha = 0.9f),
                        radius = radius * 0.92f,
                        center = center,
                        style = Stroke(width = (radius * 0.12f).coerceAtLeast(1.2f))
                    )
                }
            }
        }

        Icon(
            imageVector = token.icon(),
            contentDescription = token.displayName,
            tint = darkBg,
            modifier = Modifier.size(size * 0.54f)
        )
    }
}

private fun polygonPath(center: Offset, radius: Float, sides: Int, rotationDeg: Float): Path {
    val path = Path()
    for (i in 0 until sides) {
        val angleRad = (rotationDeg + i * (360f / sides)) * (PI / 180.0)
        val x = center.x + (radius * cos(angleRad)).toFloat()
        val y = center.y + (radius * sin(angleRad)).toFloat()
        if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
    }
    path.close()
    return path
}

private fun starPath(center: Offset, outerRadius: Float, innerRadius: Float, points: Int): Path {
    val path = Path()
    val totalVertices = points * 2
    for (i in 0 until totalVertices) {
        val r = if (i % 2 == 0) outerRadius else innerRadius
        val angleRad = (-90f + i * (360f / totalVertices)) * (PI / 180.0)
        val x = center.x + (r * cos(angleRad)).toFloat()
        val y = center.y + (r * sin(angleRad)).toFloat()
        if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
    }
    path.close()
    return path
}

@Composable
fun OrbitalDie(
    value: Int,
    isRolling: Boolean,
    rollTick: Int = 0,
    size: Dp = 44.dp,
    modifier: Modifier = Modifier
) {
    val targetRotation = if (isRolling) {
        if (rollTick % 2 == 0) -16f else 16f
    } else {
        0f
    }
    val rotation by animateFloatAsState(
        targetValue = targetRotation,
        animationSpec = spring(dampingRatio = 0.45f, stiffness = 500f),
        label = "die_rotation"
    )
    val scale by animateFloatAsState(
        targetValue = if (isRolling) 1.1f else 1f,
        animationSpec = spring(dampingRatio = 0.5f, stiffness = 450f),
        label = "die_scale"
    )

    Box(
        modifier = modifier
            .size(size * scale)
            .rotate(rotation)
            .shadow(if (isRolling) 10.dp else 6.dp, RoundedCornerShape(10.dp))
            .clip(RoundedCornerShape(10.dp))
            .background(MaterialTheme.colorScheme.onBackground)
            .border(
                width = if (isRolling) 2.5.dp else 1.5.dp,
                color = if (isRolling) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.primary.copy(alpha = 0.7f),
                shape = RoundedCornerShape(10.dp)
            )
            .padding(6.dp)
    ) {
        val pipColor = MaterialTheme.colorScheme.background
        val pipSize = size * 0.16f

        val positions: List<Pair<Int, Int>> = when (value.coerceIn(1, 6)) {
            1 -> listOf(1 to 1)
            2 -> listOf(0 to 0, 2 to 2)
            3 -> listOf(0 to 0, 1 to 1, 2 to 2)
            4 -> listOf(0 to 0, 0 to 2, 2 to 0, 2 to 2)
            5 -> listOf(0 to 0, 0 to 2, 1 to 1, 2 to 0, 2 to 2)
            else -> listOf(0 to 0, 0 to 2, 1 to 0, 1 to 2, 2 to 0, 2 to 2)
        }

        Column(
            modifier = Modifier.matchParentSize(),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            for (r in 0..2) {
                Row(
                    modifier = Modifier.weight(1f),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    for (c in 0..2) {
                        Box(
                            modifier = Modifier.weight(1f),
                            contentAlignment = Alignment.Center
                        ) {
                            if (positions.contains(r to c)) {
                                Box(
                                    modifier = Modifier
                                        .size(pipSize)
                                        .clip(CircleShape)
                                        .background(pipColor)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
