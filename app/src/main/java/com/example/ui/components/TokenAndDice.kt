package com.example.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.DirectionsCar
import androidx.compose.material.icons.rounded.Engineering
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.model.TokenType

fun TokenType.icon(): ImageVector = when (this) {
    TokenType.ROCKET -> Icons.Rounded.RocketLaunch
    TokenType.ROVER -> Icons.Rounded.DirectionsCar
    TokenType.SATELLITE -> Icons.Rounded.SatelliteAlt
    TokenType.HELMET -> Icons.Rounded.Engineering
}

@Composable
fun PlayerTokenBadge(
    token: TokenType,
    color: Color,
    size: Dp = 26.dp,
    modifier: Modifier = Modifier
) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .size(size)
            .shadow(4.dp, CircleShape)
            .clip(CircleShape)
            .background(color)
            .border(1.5.dp, Color.White.copy(alpha = 0.85f), CircleShape)
    ) {
        Icon(
            imageVector = token.icon(),
            contentDescription = token.displayName,
            tint = MaterialTheme.colorScheme.background,
            modifier = Modifier.size(size * 0.62f)
        )
    }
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
