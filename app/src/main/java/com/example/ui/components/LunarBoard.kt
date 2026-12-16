package com.example.ui.components

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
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
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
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
import com.example.model.BoardLayoutStyle
import com.example.model.BoardTile
import com.example.model.GameUiState
import com.example.model.Player
import com.example.model.TileType
import com.example.model.TurnPhase

private val StarfieldCoords = listOf(
    0.08f to 0.12f, 0.19f to 0.28f, 0.34f to 0.09f, 0.52f to 0.15f,
    0.71f to 0.11f, 0.88f to 0.22f, 0.14f to 0.49f, 0.85f to 0.53f,
    0.11f to 0.78f, 0.29f to 0.89f, 0.48f to 0.84f, 0.67f to 0.91f,
    0.89f to 0.79f, 0.41f to 0.44f, 0.63f to 0.39f, 0.57f to 0.66f
)

@Composable
fun LunarBoard(
    state: GameUiState,
    onTileClick: (Int) -> Unit,
    modifier: Modifier = Modifier,
    selectedTileIndex: Int? = null
) {
    BoxWithConstraints(
        modifier = modifier,
        contentAlignment = Alignment.Center
    ) {
        val boardSize = minOf(maxWidth, maxHeight)
        val cellSize = boardSize / 7f
        val isOrbitalMode = state.boardLayoutStyle == BoardLayoutStyle.ORBITAL_RING

        val boardShape = RoundedCornerShape(if (isOrbitalMode) 22.dp else 16.dp)
        val primaryGlow = MaterialTheme.colorScheme.primary
        val secondaryGlow = MaterialTheme.colorScheme.secondary
        val outlineColor = MaterialTheme.colorScheme.outline
        val bgColor = MaterialTheme.colorScheme.background

        Box(
            modifier = Modifier
                .size(boardSize)
                .clip(boardShape)
                .background(bgColor)
                .border(1.5.dp, outlineColor, boardShape)
        ) {
            // Deep-Space Starfield & Orbital Trajectory Rings
            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = size.width
                val h = size.height
                val center = Offset(w / 2f, h / 2f)
                val cellPx = w / 7f

                drawRect(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            secondaryGlow.copy(alpha = if (isOrbitalMode) 0.14f else 0.08f),
                            primaryGlow.copy(alpha = 0.05f),
                            Color.Transparent
                        ),
                        center = center,
                        radius = w * 0.62f
                    )
                )

                // Twinkling starfield dots
                StarfieldCoords.forEachIndexed { idx, (sx, sy) ->
                    val r = if (idx % 3 == 0) 2.2f else 1.4f
                    drawCircle(
                        color = Color.White.copy(alpha = if (idx % 2 == 0) 0.35f else 0.18f),
                        radius = r,
                        center = Offset(w * sx, h * sy)
                    )
                }

                if (isOrbitalMode) {
                    // Concentric orbital guidance rings
                    drawCircle(
                        color = secondaryGlow.copy(alpha = 0.14f),
                        radius = w * 0.43f,
                        center = center,
                        style = Stroke(
                            width = 1.5f,
                            pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 8f), 0f)
                        )
                    )
                    drawCircle(
                        color = primaryGlow.copy(alpha = 0.10f),
                        radius = w * 0.35f,
                        center = center,
                        style = Stroke(width = 1f)
                    )

                    // Perimeter orbital flight track linking tile centers 0 -> 23 -> 0
                    for (i in 0 until 24) {
                        val (r1, c1) = MoonBoardData.gridPositionForTile(i)
                        val (r2, c2) = MoonBoardData.gridPositionForTile((i + 1) % 24)
                        val p1 = Offset((c1 + 0.5f) * cellPx, (r1 + 0.5f) * cellPx)
                        val p2 = Offset((c2 + 0.5f) * cellPx, (r2 + 0.5f) * cellPx)
                        val isActiveSegment = state.activePlayer?.position == i
                        drawLine(
                            color = if (isActiveSegment) primaryGlow.copy(alpha = 0.75f) else outlineColor.copy(alpha = 0.55f),
                            start = p1,
                            end = p2,
                            strokeWidth = if (isActiveSegment) 3.2f else 2f
                        )
                    }
                }
            }

            // Central 5x5 Command Hub
            val centerSize = cellSize * 5f
            CentralCommandHub(
                state = state,
                hubSize = centerSize,
                isOrbitalMode = isOrbitalMode,
                modifier = Modifier
                    .offset(x = cellSize, y = cellSize)
                    .size(centerSize)
            )

            // 24 Perimeter Tiles
            state.tiles.forEach { tile ->
                val (row, col) = MoonBoardData.gridPositionForTile(tile.index)
                val owner = state.players.firstOrNull { it.id == tile.ownerId }
                val isActivePlayerTile = state.activePlayer?.position == tile.index
                val isSelectedTile = selectedTileIndex == tile.index

                BoardTileCell(
                    tile = tile,
                    allTiles = state.tiles,
                    diceTotal = state.diceTotal,
                    colonyPool = state.colonyPool,
                    oasisJackpotEnabled = state.oasisJackpotEnabled,
                    owner = owner,
                    isActiveHighlight = isActivePlayerTile || isSelectedTile,
                    isOrbitalMode = isOrbitalMode,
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
                val isCurrentTurn = state.activePlayer?.id == player.id
                val isStepping = state.phase == TurnPhase.Moving && isCurrentTurn
                val hopScale by animateFloatAsState(
                    targetValue = if (isStepping) 1.24f else 1f,
                    animationSpec = spring(dampingRatio = 0.55f, stiffness = 420f),
                    label = "token_scale_${player.id}"
                )

                PlayerTokenBadge(
                    token = player.token,
                    color = Color(player.colorValue),
                    size = tokenSize,
                    tokenStyle = player.tokenStyle,
                    isActive = isCurrentTurn && state.isGameActive,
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
fun OrbitalSectorPreviewBoard(
    tiles: List<BoardTile>,
    selectedTileIndex: Int,
    boardLayoutStyle: BoardLayoutStyle,
    onSelectTile: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val previewState = GameUiState(
        isGameActive = false,
        tiles = tiles,
        boardLayoutStyle = boardLayoutStyle
    )
    LunarBoard(
        state = previewState,
        onTileClick = onSelectTile,
        selectedTileIndex = selectedTileIndex,
        modifier = modifier
    )
}

@Composable
private fun CentralCommandHub(
    state: GameUiState,
    hubSize: Dp,
    isOrbitalMode: Boolean,
    modifier: Modifier = Modifier
) {
    val active = state.activePlayer
    val latestLog = state.logs.firstOrNull()
    val isCompactHub = hubSize < 230.dp
    val hubShape = RoundedCornerShape(if (isOrbitalMode) 18.dp else 12.dp)
    val primaryColor = MaterialTheme.colorScheme.primary
    val secondaryColor = MaterialTheme.colorScheme.secondary

    Box(
        modifier = modifier
            .padding(if (isOrbitalMode) 4.dp else 3.dp)
            .clip(hubShape)
            .border(
                1.dp,
                if (isOrbitalMode) secondaryColor.copy(alpha = 0.4f) else MaterialTheme.colorScheme.outline.copy(alpha = 0.7f),
                hubShape
            )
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
                            MaterialTheme.colorScheme.surface.copy(alpha = 0.70f),
                            MaterialTheme.colorScheme.background.copy(alpha = 0.92f)
                        )
                    )
                )
        )

        if (isOrbitalMode) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val center = Offset(size.width / 2f, size.height / 2f)
                val r = minOf(size.width, size.height) * 0.36f
                drawCircle(
                    color = primaryColor.copy(alpha = 0.14f),
                    radius = r,
                    center = center,
                    style = Stroke(width = 1.5f)
                )
                drawCircle(
                    color = secondaryColor.copy(alpha = 0.16f),
                    radius = r * 0.72f,
                    center = center,
                    style = Stroke(
                        width = 1.2f,
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 6f), 0f)
                    )
                )
            }
        }

        Box(
            modifier = Modifier
                .fillMaxSize()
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
                if (state.players.isEmpty()) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = "ORBITAL SECTOR MAP",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.secondary
                        )
                        Text(
                            text = "Tap any perimeter sector to customize its name, color & tier",
                            style = MaterialTheme.typography.bodyMedium.copy(
                                fontSize = if (isCompactHub) 9.5.sp else 11.sp
                            ),
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )
                    }
                } else {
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
    colonyPool: Int,
    oasisJackpotEnabled: Boolean,
    owner: Player?,
    isActiveHighlight: Boolean,
    isOrbitalMode: Boolean,
    cellSize: Dp,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isCorner = tile.index % 6 == 0
    val sectorColor = Color(tile.displayColorValue)
    val borderColor = when {
        isActiveHighlight -> MaterialTheme.colorScheme.primary
        owner != null -> Color(owner.colorValue).copy(alpha = 0.8f)
        isCorner -> when (tile.type) {
            TileType.LAUNCHPAD -> MaterialTheme.colorScheme.primary.copy(alpha = 0.6f)
            TileType.OASIS -> MaterialTheme.colorScheme.secondary.copy(alpha = 0.6f)
            TileType.LOCKDOWN -> MaterialTheme.colorScheme.error.copy(alpha = 0.6f)
            else -> MaterialTheme.colorScheme.outline.copy(alpha = 0.75f)
        }
        else -> MaterialTheme.colorScheme.outline.copy(alpha = 0.7f)
    }
    val borderWidth = if (isActiveHighlight) 2.dp else if (isCorner) 1.2.dp else 0.8.dp
    val isSmallTile = cellSize < 52.dp
    val tileShape = RoundedCornerShape(
        when {
            isCorner && isOrbitalMode -> 12.dp
            isOrbitalMode -> 9.dp
            else -> 6.dp
        }
    )

    Box(
        modifier = modifier
            .padding(if (isOrbitalMode) 1.5.dp else 1.dp)
            .clip(tileShape)
            .background(
                when {
                    tile.isMortgaged -> MaterialTheme.colorScheme.surface.copy(alpha = 0.45f)
                    isCorner && isOrbitalMode -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.92f)
                    else -> MaterialTheme.colorScheme.surface.copy(alpha = 0.96f)
                }
            )
            .border(borderWidth, borderColor, tileShape)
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
                        .background(sectorColor)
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
                } else if (tile.type == TileType.OASIS && oasisJackpotEnabled && colonyPool > 0) {
                    Text(
                        text = "${colonyPool}",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = if (isSmallTile) 6.5.sp else 7.5.sp
                        ),
                        color = MaterialTheme.colorScheme.secondary,
                        maxLines = 1
                    )
                }
            }

            // Owner bar at bottom if owned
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
