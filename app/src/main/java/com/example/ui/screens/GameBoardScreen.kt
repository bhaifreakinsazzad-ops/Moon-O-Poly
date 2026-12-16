package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ExitToApp
import androidx.compose.material.icons.automirrored.rounded.HelpOutline
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.Casino
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Key
import androidx.compose.material.icons.rounded.LockOpen
import androidx.compose.material.icons.rounded.SmartToy
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.clickable
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.TrackChanges
import com.example.R
import com.example.model.BoardLayoutStyle
import com.example.model.GameUiState
import com.example.model.Player
import com.example.model.TurnPhase
import com.example.ui.components.BankingDashboardSheet
import com.example.ui.components.DebtResolutionDialog
import com.example.ui.components.EventCardDialog
import com.example.ui.components.GameRulesSheet
import com.example.ui.components.LunarBoard
import com.example.ui.components.PlayerTokenBadge
import com.example.ui.components.PurchaseTileDialog
import com.example.ui.components.TileInspectorSheet
import com.example.ui.components.TokenCustomizerDialog
import com.example.ui.components.VictoryDialog
import com.example.viewmodel.MoonGameViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GameBoardScreen(
    state: GameUiState,
    viewModel: MoonGameViewModel,
    onExitToLobby: () -> Unit,
    onPlayAgain: () -> Unit
) {
    var showExitConfirm by remember { mutableStateOf(false) }
    var customizingPlayerId by remember { mutableStateOf<Int?>(null) }

    BackHandler {
        showExitConfirm = true
    }

    Scaffold(
        contentWindowInsets = WindowInsets.safeDrawing,
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                ),
                title = {
                    Column {
                        Text(
                            text = stringResource(R.string.app_name),
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = "Turn ${state.turnNumber}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                actions = {
                    IconButton(
                        onClick = {
                            val nextStyle = if (state.boardLayoutStyle == BoardLayoutStyle.ORBITAL_RING) {
                                BoardLayoutStyle.TACTICAL_GRID
                            } else {
                                BoardLayoutStyle.ORBITAL_RING
                            }
                            viewModel.setBoardLayoutStyle(nextStyle)
                        },
                        modifier = Modifier.testTag("toggle_board_layout_button")
                    ) {
                        Icon(
                            imageVector = if (state.boardLayoutStyle == BoardLayoutStyle.ORBITAL_RING) {
                                Icons.Rounded.TrackChanges
                            } else {
                                Icons.Rounded.GridView
                            },
                            contentDescription = "Switch Board Layout (${state.boardLayoutStyle.displayName})",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                    IconButton(
                        onClick = { viewModel.setShowPortfolioSheet(true) },
                        modifier = Modifier.testTag("open_portfolio_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AccountBalanceWallet,
                            contentDescription = stringResource(R.string.cd_open_portfolio),
                            tint = MaterialTheme.colorScheme.secondary
                        )
                    }
                    IconButton(
                        onClick = { viewModel.setShowRulesSheet(true) },
                        modifier = Modifier.testTag("open_rules_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.HelpOutline,
                            contentDescription = stringResource(R.string.cd_open_rules)
                        )
                    }
                    IconButton(
                        onClick = { showExitConfirm = true },
                        modifier = Modifier.testTag("exit_game_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ExitToApp,
                            contentDescription = "Exit to Lobby"
                        )
                    }
                }
            )
        }
    ) { innerPadding ->
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 10.dp)
        ) {
            val isWideScreen = maxWidth >= 700.dp

            if (isWideScreen) {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .navigationBarsPadding(),
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    LunarBoard(
                        state = state,
                        onTileClick = { viewModel.inspectTile(it) },
                        modifier = Modifier
                            .weight(1.15f)
                            .fillMaxHeight()
                            .padding(vertical = 8.dp)
                    )

                    Column(
                        modifier = Modifier
                            .weight(0.85f)
                            .fillMaxHeight()
                            .padding(vertical = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        PlayerRosterStrip(
                            state = state,
                            isVertical = false,
                            onCustomizePlayer = { customizingPlayerId = it }
                        )
                        TurnControlBar(state = state, viewModel = viewModel)
                        ActivityLogPanel(state = state, modifier = Modifier.weight(1f))
                    }
                }
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .navigationBarsPadding(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    PlayerRosterStrip(
                        state = state,
                        isVertical = false,
                        onCustomizePlayer = { customizingPlayerId = it }
                    )

                    LunarBoard(
                        state = state,
                        onTileClick = { viewModel.inspectTile(it) },
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                    )

                    TurnControlBar(state = state, viewModel = viewModel)
                    Spacer(modifier = Modifier.height(4.dp))
                }
            }
        }
    }

    // Active Turn Overlays & Sheets
    val activePlayer = state.activePlayer
    if (activePlayer != null && !activePlayer.isBot && !state.showPortfolioSheet) {
        when (val phase = state.phase) {
            is TurnPhase.AwaitingPurchase -> {
                val tile = state.tiles.getOrNull(phase.tileIndex)
                if (tile != null) {
                    PurchaseTileDialog(
                        tile = tile,
                        player = activePlayer,
                        onBuy = { viewModel.buyCurrentTile() },
                        onPass = { viewModel.skipBuyCurrentTile() },
                        onOpenBank = { viewModel.setShowPortfolioSheet(true) }
                    )
                }
            }

            is TurnPhase.DebtResolution -> {
                DebtResolutionDialog(
                    debt = phase,
                    player = activePlayer,
                    onOpenPortfolio = { viewModel.setShowPortfolioSheet(true) },
                    onPayDebt = { viewModel.resolveDebt() },
                    onDeclareBankruptcy = { viewModel.declareBankruptcy() }
                )
            }

            else -> Unit
        }
    }

    // Show Event Card for human turns
    val cardPhase = state.phase as? TurnPhase.AwaitingCard
    if (cardPhase != null && activePlayer != null && !activePlayer.isBot) {
        EventCardDialog(
            card = cardPhase.card,
            onAcknowledge = { viewModel.acknowledgeCard() }
        )
    }

    val gameOverPhase = state.phase as? TurnPhase.GameOver
    if (gameOverPhase != null) {
        val winner = state.players.firstOrNull { it.id == gameOverPhase.winnerId }
        if (winner != null) {
            VictoryDialog(
                winner = winner,
                onPlayAgain = onPlayAgain,
                onReturnLobby = onExitToLobby
            )
        }
    }

    state.inspectedTileIndex?.let { index ->
        state.tiles.getOrNull(index)?.let { tile ->
            TileInspectorSheet(
                tile = tile,
                state = state,
                onDismiss = { viewModel.inspectTile(null) },
                onBuildOutpost = { viewModel.buildOutpost(it) },
                onSellOutpost = { viewModel.sellOutpost(it) },
                onToggleMortgage = { viewModel.toggleMortgage(it) }
            )
        }
    }

    if (state.showPortfolioSheet) {
        BankingDashboardSheet(
            state = state,
            onDismiss = { viewModel.setShowPortfolioSheet(false) },
            onBuildStructure = { viewModel.buildOutpost(it) },
            onSellStructure = { viewModel.sellOutpost(it) },
            onToggleMortgage = { viewModel.toggleMortgage(it) },
            onInspectTile = {
                viewModel.setShowPortfolioSheet(false)
                viewModel.inspectTile(it)
            },
            onBuyCurrentTile = { viewModel.buyCurrentTile() },
            onSkipCurrentTile = { viewModel.skipBuyCurrentTile() },
            onResolveDebt = { viewModel.resolveDebt() },
            onDeclareBankruptcy = { viewModel.declareBankruptcy() }
        )
    }

    if (state.showRulesSheet) {
        GameRulesSheet(onDismiss = { viewModel.setShowRulesSheet(false) })
    }

    customizingPlayerId?.let { targetId ->
        val player = state.players.firstOrNull { it.id == targetId && !it.isBankrupt }
        if (player != null) {
            TokenCustomizerDialog(
                playerName = player.name,
                initialToken = player.token,
                initialColorValue = player.colorValue,
                initialStyle = player.tokenStyle,
                onDismiss = { customizingPlayerId = null },
                onApply = { newToken, newColor, newStyle ->
                    viewModel.customizePlayerToken(player.id, newToken, newColor, newStyle)
                    customizingPlayerId = null
                }
            )
        }
    }

    if (showExitConfirm) {
        AlertDialog(
            onDismissRequest = { showExitConfirm = false },
            containerColor = MaterialTheme.colorScheme.surface,
            title = { Text("Abandon Mission?") },
            text = { Text("Return to the lobby? Current orbital progress will be reset.") },
            confirmButton = {
                Button(
                    onClick = {
                        showExitConfirm = false
                        onExitToLobby()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) {
                    Text("Return to Lobby")
                }
            },
            dismissButton = {
                TextButton(onClick = { showExitConfirm = false }) {
                    Text("Keep Playing")
                }
            }
        )
    }
}

@Composable
private fun PlayerRosterStrip(
    state: GameUiState,
    isVertical: Boolean,
    onCustomizePlayer: (Int) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        state.players.forEach { player ->
            val isActive = state.activePlayer?.id == player.id && !player.isBankrupt
            val ownedCount = state.tiles.count { it.ownerId == player.id }
            val currentSector = state.tiles.getOrNull(player.position)?.shortName ?: "GO"
            PlayerHudCard(
                player = player,
                ownedCount = ownedCount,
                currentSector = currentSector,
                isActive = isActive,
                onClick = { if (!player.isBankrupt) onCustomizePlayer(player.id) },
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun PlayerHudCard(
    player: Player,
    ownedCount: Int,
    currentSector: String,
    isActive: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val playerColor = Color(player.colorValue)
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = if (isActive) MaterialTheme.colorScheme.surfaceVariant else MaterialTheme.colorScheme.surface,
        modifier = modifier
            .alpha(if (player.isBankrupt) 0.4f else 1f)
            .clip(RoundedCornerShape(12.dp))
            .border(
                width = if (isActive) 1.5.dp else 1.dp,
                color = if (isActive) playerColor else MaterialTheme.colorScheme.outline,
                shape = RoundedCornerShape(12.dp)
            )
            .clickable(enabled = !player.isBankrupt, onClick = onClick)
            .testTag("player_hud_card_${player.id}")
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                PlayerTokenBadge(
                    token = player.token,
                    color = playerColor,
                    size = 18.dp,
                    tokenStyle = player.tokenStyle,
                    isActive = isActive
                )
                Text(
                    text = player.name,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                if (player.isBot) {
                    Icon(
                        imageVector = Icons.Rounded.SmartToy,
                        contentDescription = "AI Bot",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(12.dp)
                    )
                }
            }
            Text(
                text = if (player.isBankrupt) "OUT" else "MC ${player.credits}",
                style = MaterialTheme.typography.labelLarge,
                color = if (player.isBankrupt) MaterialTheme.colorScheme.error else playerColor,
                maxLines = 1
            )
            Text(
                text = buildString {
                    append("@$currentSector • $ownedCount")
                    if (player.inQuarantine) append(" • HOLD")
                },
                style = MaterialTheme.typography.labelSmall,
                color = if (player.inQuarantine) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun TurnControlBar(
    state: GameUiState,
    viewModel: MoonGameViewModel
) {
    val active = state.activePlayer ?: return
    val isHumanTurn = !active.isBot

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(16.dp))
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            if (!isHumanTurn) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.SmartToy,
                        contentDescription = "AI Thinking",
                        tint = Color(active.colorValue)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = "${active.name} is executing orbital maneuver...",
                        style = MaterialTheme.typography.titleMedium,
                        color = Color(active.colorValue)
                    )
                }
            } else {
                when (val phase = state.phase) {
                    is TurnPhase.ReadyToRoll -> {
                        if (active.inQuarantine) {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                if (active.escapePasses > 0) {
                                    OutlinedButton(
                                        onClick = { viewModel.useEscapePass() },
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(48.dp)
                                            .testTag("use_escape_pass_button")
                                    ) {
                                        Icon(Icons.Rounded.Key, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text("Pass")
                                    }
                                } else {
                                    OutlinedButton(
                                        onClick = { viewModel.payQuarantineBail() },
                                        enabled = active.credits >= 50,
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(48.dp)
                                            .testTag("pay_bail_button")
                                    ) {
                                        Icon(Icons.Rounded.LockOpen, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text("Bail 50")
                                    }
                                }
                                Button(
                                    onClick = { viewModel.rollDice() },
                                    modifier = Modifier
                                        .weight(1.4f)
                                        .height(48.dp)
                                        .testTag("roll_dice_button")
                                ) {
                                    Icon(Icons.Rounded.Casino, contentDescription = stringResource(R.string.cd_roll_dice))
                                    Spacer(Modifier.width(6.dp))
                                    Text("Roll Doubles")
                                }
                            }
                        } else {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                OutlinedButton(
                                    onClick = { viewModel.setShowPortfolioSheet(true) },
                                    modifier = Modifier
                                        .weight(0.75f)
                                        .height(50.dp)
                                        .testTag("open_bank_action_button")
                                ) {
                                    Text("Bank")
                                }
                                Button(
                                    onClick = { viewModel.rollDice() },
                                    modifier = Modifier
                                        .weight(1.65f)
                                        .height(50.dp)
                                        .testTag("roll_dice_button")
                                ) {
                                    Icon(Icons.Rounded.Casino, contentDescription = stringResource(R.string.cd_roll_dice))
                                    Spacer(Modifier.width(8.dp))
                                    Text("Roll Orbital Dice", style = MaterialTheme.typography.titleMedium)
                                }
                            }
                        }
                    }

                    is TurnPhase.Rolling, is TurnPhase.Moving -> {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = if (phase == TurnPhase.Rolling) "Rolling orbital dice..." else "Navigating lunar orbit...",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }

                    is TurnPhase.TurnComplete -> {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            OutlinedButton(
                                onClick = { viewModel.setShowPortfolioSheet(true) },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("manage_sectors_button")
                            ) {
                                Text("Lunar Bank")
                            }
                            Button(
                                onClick = { viewModel.endTurn() },
                                modifier = Modifier
                                    .weight(1.5f)
                                    .height(48.dp)
                                    .testTag("end_turn_button")
                            ) {
                                Icon(Icons.Rounded.CheckCircle, contentDescription = stringResource(R.string.cd_end_turn))
                                Spacer(Modifier.width(6.dp))
                                Text(if (phase.bonusRollEarned) "Roll Again (Doubles!)" else "End Turn")
                            }
                        }
                    }

                    else -> {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "Resolve active decision...",
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ActivityLogPanel(
    state: GameUiState,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        modifier = modifier
            .fillMaxWidth()
            .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(16.dp))
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(
                text = "Orbital Comms Log",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.height(6.dp))
            LazyColumn(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                items(state.logs, key = { it.id }) { entry ->
                    Row(
                        verticalAlignment = Alignment.Top,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .padding(top = 6.dp)
                                .size(7.dp)
                                .clip(CircleShape)
                                .background(Color(entry.accentColorValue))
                        )
                        Text(
                            text = entry.message,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}
