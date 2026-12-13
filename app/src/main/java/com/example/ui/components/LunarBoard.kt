package com.example.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.FlightTakeoff
import androidx.compose.material.icons.rounded.HomeWork
import androidx.compose.material.icons.rounded.Inventory2
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.RocketLaunch
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.MoonBoardData
import com.example.model.BoardTile
import com.example.model.GameUiState
import com.example.model.Player
import com.example.model.TileType
import com.example.model.TurnPhase

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.runtime.getValue
import androidx.compose.ui.draw.scale

@Composable
fun LunarBoard(
    state: GameUiState,
    onTileClick: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    BoxWithConstraints(
        modifier = modifier,
        contentAlignment = Alignment.Center
    ) {
        val boardSize = minOf(maxWidth, maxHeight)
        val cellSize = boardSize / 7f

        Box(
            modifier = Modifier
                .size(boardSize)
                .clip(RoundedCornerShape(18.dp))
                .background(MaterialTheme.colorScheme.background)
                .border(1.5.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(18.dp))
        ) {
            // Central 5x5 Command Hub
            val centerSize = cellSize * 5f
            CentralCommandHub(
                state = state,
                hubSize = centerSize,
                modifier = Modifier
                    .offset(x = cellSize, y = cellSize)
                    .size(centerSize)
            )

            // 24 Perimeter Tiles
            state.tiles.forEach { tile ->
                val (row, col) = MoonBoardData.gridPositionForTile(tile.index)
                val owner = state.players.firstOrNull { it.id == tile.ownerId }
                val isActivePlayerTile = state.activePlayer?.position == tile.index

                BoardTileCell(
                    tile = tile,
                    allTiles = state.tiles,
                    diceTotal = state.diceTotal,
                    owner = owner,
                    isActiveHighlight = isActivePlayerTile,
                    cellSize = cellSize,
                    onClick = { onTileClick(tile.index) },
                    modifier = Modifier
                        .offset(x = cellSize * col, y = cellSize * row)
                        .size(cellSize)
                )
            }

            // Animated Orbital Player Tokens Layer
            val activePlayers = state.players.filter { !it.isBankrupt }
            val tokenSize = if (cellSize < 52.dp) 18.dp else 22.dp
            activePlayers.forEach { player ->
                val sameTileGroup = activePlayers.filter { it.position == player.position }
                val slotIndex = sameTileGroup.indexOfFirst { it.id == player.id }.coerceAtLeast(0)
                val (row, col) = MoonBoardData.gridPositionForTile(player.position)

                val subOffsetX = when (sameTileGroup.size) {
                    1 -> (cellSize - tokenSize) / 2f
                    2 -> if (slotIndex == 0) cellSize * 0.16f else cellSize * 0.52f
                    else -> if (slotIndex % 2 == 0) cellSize * 0.14f else cellSize * 0.54f
                }
                val subOffsetY = when (sameTileGroup.size) {
                    1, 2 -> (cellSize - tokenSize) / 2f
                    else -> if (slotIndex < 2) cellSize * 0.18f else cellSize * 0.54f
                }

                val animX by animateDpAsState(
                    targetValue = cellSize * col + subOffsetX,
                    animationSpec = spring(dampingRatio = 0.72f, stiffness = 360f),
                    label = "token_x_${player.id}"
                )
                val animY by animateDpAsState(
                    targetValue = cellSize * row + subOffsetY,
                    animationSpec = spring(dampingRatio = 0.72f, stiffness = 360f),
                    label = "token_y_${player.id}"
                )
                val isStepping = state.phase == TurnPhase.Moving && state.activePlayer?.id == player.id
                val hopScale by animateFloatAsState(
                    targetValue = if (isStepping) 1.24f else 1f,
                    animationSpec = spring(dampingRatio = 0.55f, stiffness = 420f),
                    label = "token_scale_${player.id}"
                )

                PlayerTokenBadge(
                    token = player.token,
                    color = Color(player.colorValue),
                    size = tokenSize,
                    modifier = Modifier
                        .offset(x = animX, y = animY)
                        .scale(hopScale)
                        .testTag("player_token_${player.id}")
                )
            }
        }
    }
}

@Composable
private fun CentralCommandHub(
    state: GameUiState,
    hubSize: Dp,
    modifier: Modifier = Modifier
) {
    val active = state.activePlayer
    val latestLog = state.logs.firstOrNull()
    val isCompactHub = hubSize < 230.dp

    Box(
        modifier = modifier
            .padding(3.dp)
            .clip(RoundedCornerShape(12.dp))
            .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.7f), RoundedCornerShape(12.dp))
    ) {
        Image(
            painter = painterResource(id = R.drawable.img_lunar_colony_banner),
            contentDescription = stringResource(R.string.cd_moon_colony_banner),
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxSize()
                .alpha(0.45f)
        )

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            MaterialTheme.colorScheme.background.copy(alpha = 0.84f),
                            MaterialTheme.colorScheme.surface.copy(alpha = 0.72f),
                            MaterialTheme.colorScheme.background.copy(alpha = 0.92f)
                        )
                    )
                )
                .padding(horizontal = 10.dp, vertical = 8.dp)
        ) {
            Column(
                modifier = Modifier.fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                // Header + Pool
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "MOON-O-POLY",
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontSize = if (isCompactHub) 12.sp else 15.sp,
                            letterSpacing = 1.4.sp
                        ),
                        color = MaterialTheme.colorScheme.primary
                    )
                    if (state.oasisJackpotEnabled) {
                        Text(
                            text = "OASIS POOL: MC ${state.colonyPool}",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontSize = if (isCompactHub) 9.sp else 10.sp
                            ),
                            color = MaterialTheme.colorScheme.secondary
                        )
                    }
                }

                // Dice Pair + Live Roll/Movement Readout
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        val dieSize = if (isCompactHub) 34.dp else 44.dp
                        OrbitalDie(
                            value = state.diceOne,
                            isRolling = state.phase == TurnPhase.Rolling,
                            rollTick = state.diceRollTick,
                            size = dieSize
                        )
                        OrbitalDie(
                            value = state.diceTwo,
                            isRolling = state.phase == TurnPhase.Rolling,
                            rollTick = state.diceRollTick,
                            size = dieSize
                        )
                    }

                    val readoutText = when {
                        state.phase == TurnPhase.Rolling -> "ROLLING ORBITAL DICE..."
                        state.phase == TurnPhase.Moving && state.moveStepTotal > 0 -> {
                            val currentTileName = active?.let { state.tiles.getOrNull(it.position)?.shortName } ?: ""
                            "STEP ${state.moveStepCurrent}/${state.moveStepTotal} • $currentTileName"
                        }
                        state.isDoubles -> "SUM ${state.diceTotal} • DOUBLES!"
                        else -> "DICE TOTAL: ${state.diceTotal}"
                    }

                    Text(
                        text = readoutText,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = if (isCompactHub) 8.5.sp else 10.sp,
                            fontWeight = FontWeight.Bold
                        ),
                        color = if (state.isDoubles && state.phase != TurnPhase.Rolling) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            MaterialTheme.colorScheme.secondary
                        },
                        maxLines = 1
                    )
                }

                // Active Turn Status + Latest Event
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    if (active != null) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(7.dp)
                                    .clip(CircleShape)
                                    .background(Color(active.colorValue))
                            )
                            Text(
                                text = "${active.name}'s Turn",
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontSize = if (isCompactHub) 10.sp else 12.sp
                                ),
                                color = MaterialTheme.colorScheme.onBackground,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    if (latestLog != null) {
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = latestLog.message,
                            style = MaterialTheme.typography.bodyMedium.copy(
                                fontSize = if (isCompactHub) 9.sp else 11.sp,
                                lineHeight = if (isCompactHub) 12.sp else 14.sp
                            ),
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun BoardTileCell(
    tile: BoardTile,
    allTiles: List<BoardTile>,
    diceTotal: Int,
    owner: Player?,
    isActiveHighlight: Boolean,
    cellSize: Dp,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isCorner = tile.index % 6 == 0
    val borderColor = when {
        isActiveHighlight -> MaterialTheme.colorScheme.primary
        owner != null -> Color(owner.colorValue).copy(alpha = 0.75f)
        else -> MaterialTheme.colorScheme.outline.copy(alpha = 0.7f)
    }
    val borderWidth = if (isActiveHighlight) 2.dp else 0.8.dp
    val isSmallTile = cellSize < 52.dp

    Box(
        modifier = modifier
            .padding(1.dp)
            .clip(RoundedCornerShape(6.dp))
            .background(
                if (tile.isMortgaged) {
                    MaterialTheme.colorScheme.surface.copy(alpha = 0.45f)
                } else {
                    MaterialTheme.colorScheme.surface
                }
            )
            .border(borderWidth, borderColor, RoundedCornerShape(6.dp))
            .clickable(onClick = onClick)
            .testTag("board_tile_${tile.index}")
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Color Strip for properties / spaceports / utilities
            if (tile.type == TileType.PROPERTY || tile.type == TileType.SPACEPORT || tile.type == TileType.UTILITY) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(if (isSmallTile) 8.dp else 10.dp)
                        .background(Color(tile.sectorColor.colorValue))
                        .padding(horizontal = 2.dp),
                    contentAlignment = Alignment.Center
                ) {
                    if (tile.outpostsCount > 0) {
                        Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                            if (tile.outpostsCount >= 4) {
                                Box(
                                    modifier = Modifier
                                        .size(6.dp)
                                        .clip(CircleShape)
                                        .background(MaterialTheme.colorScheme.primary)
                                        .border(0.5.dp, Color.Black, CircleShape)
                                )
                            } else {
                                repeat(tile.outpostsCount) {
                                    Box(
                                        modifier = Modifier
                                            .size(4.dp)
                                            .clip(CircleShape)
                                            .background(Color.White)
                                    )
                                }
                            }
                        }
                    }
                }
            } else {
                Spacer(modifier = Modifier.height(2.dp))
            }

            // Center Icon / Short Name
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 2.dp)
            ) {
                val specialIcon = when (tile.type) {
                    TileType.LAUNCHPAD -> Icons.Rounded.RocketLaunch
                    TileType.QUARANTINE -> Icons.Rounded.Lock
                    TileType.OASIS -> Icons.Rounded.Public
                    TileType.LOCKDOWN -> Icons.Rounded.Warning
                    TileType.COSMIC_EVENT -> Icons.Rounded.AutoAwesome
                    TileType.COLONY_SUPPLY -> Icons.Rounded.Inventory2
                    TileType.SPACEPORT -> Icons.Rounded.FlightTakeoff
                    TileType.UTILITY -> Icons.Rounded.Bolt
                    TileType.TAX -> Icons.Rounded.Payments
                    TileType.PROPERTY -> null
                }

                if (specialIcon != null) {
                    val iconTint = when (tile.type) {
                        TileType.LAUNCHPAD -> MaterialTheme.colorScheme.primary
                        TileType.OASIS -> MaterialTheme.colorScheme.secondary
                        TileType.LOCKDOWN, TileType.TAX -> MaterialTheme.colorScheme.error
                        TileType.COSMIC_EVENT -> MaterialTheme.colorScheme.tertiary
                        TileType.COLONY_SUPPLY -> MaterialTheme.colorScheme.secondary
                        else -> MaterialTheme.colorScheme.onSurfaceVariant
                    }
                    Icon(
                        imageVector = specialIcon,
                        contentDescription = tile.name,
                        tint = iconTint,
                        modifier = Modifier.size(if (isCorner) 16.dp else 13.dp)
                    )
                }

                Text(
                    text = tile.shortName,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontSize = if (isSmallTile) 7.5.sp else 9.sp,
                        lineHeight = 9.5.sp,
                        fontWeight = if (isCorner) FontWeight.Bold else FontWeight.Medium,
                        textDecoration = if (tile.isMortgaged) TextDecoration.LineThrough else TextDecoration.None
                    ),
                    color = MaterialTheme.colorScheme.onSurface,
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                if (tile.price > 0) {
                    Text(
                        text = if (owner != null) "R${tile.calculateRent(allTiles, diceTotal)}" else "${tile.price}",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = if (isSmallTile) 7.sp else 8.sp
                        ),
                        color = if (owner != null) Color(owner.colorValue) else MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1
                    )
                }
            }

            // Owner dot at bottom if owned
            if (owner != null) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(3.dp)
                        .background(Color(owner.colorValue))
                )
            }
        }
    }
}
