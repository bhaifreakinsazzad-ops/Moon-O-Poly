package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalance
import androidx.compose.material.icons.rounded.AddHomeWork
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Sell
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.model.BankTransaction
import com.example.model.BoardTile
import com.example.model.GameUiState
import com.example.model.Player
import com.example.model.TileType
import com.example.model.TurnPhase

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BankingDashboardSheet(
    state: GameUiState,
    onDismiss: () -> Unit,
    onBuildStructure: (Int) -> Unit,
    onSellStructure: (Int) -> Unit,
    onToggleMortgage: (Int) -> Unit,
    onInspectTile: (Int) -> Unit,
    onBuyCurrentTile: () -> Unit,
    onSkipCurrentTile: () -> Unit,
    onResolveDebt: () -> Unit,
    onDeclareBankruptcy: () -> Unit
) {
    val active = state.activePlayer ?: return
    val isHumanActive = !active.isBot
    var selectedTab by remember { mutableIntStateOf(0) }
    var showBankruptConfirm by remember { mutableStateOf(false) }

    val ownedTiles = state.tiles.filter { it.ownerId == active.id }
    val marketTiles = state.tiles.filter {
        it.type == TileType.PROPERTY || it.type == TileType.SPACEPORT || it.type == TileType.UTILITY
    }
    val netWorth = state.netWorthFor(active.id)
    val raiseableCash = state.liquidationPotentialFor(active.id)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 18.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.AccountBalance,
                        contentDescription = "Lunar Bank",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(26.dp)
                    )
                    Column {
                        Text("Lunar Bank & Economy", style = MaterialTheme.typography.titleLarge)
                        Text(
                            text = "${active.name} • ${ownedTiles.size} sectors owned",
                            style = MaterialTheme.typography.labelMedium,
                            color = Color(active.colorValue)
                        )
                    }
                }
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Rounded.Close, contentDescription = "Close banking dashboard")
                }
            }

            // MC Treasury Summary Strip
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                TreasuryMetricBox(
                    label = "Liquid MC",
                    value = "MC ${active.credits}",
                    valueColor = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.weight(1f)
                )
                TreasuryMetricBox(
                    label = "Net Worth",
                    value = "MC $netWorth",
                    valueColor = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier.weight(1f)
                )
                TreasuryMetricBox(
                    label = "Liquidation",
                    value = "+MC $raiseableCash",
                    valueColor = MaterialTheme.colorScheme.tertiary,
                    modifier = Modifier.weight(1f)
                )
            }

            // Active Debt Banner inside Bank
            val debtPhase = state.phase as? TurnPhase.DebtResolution
            if (debtPhase != null && isHumanActive) {
                val isSolvent = active.credits >= debtPhase.amountOwed
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = if (isSolvent) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.errorContainer,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Due: MC ${debtPhase.amountOwed}",
                                style = MaterialTheme.typography.titleMedium,
                                color = if (isSolvent) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.error
                            )
                            Text(
                                text = if (isSolvent) "Funds ready — clear debt to continue" else "Raise MC ${debtPhase.amountOwed - active.credits} more",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        if (isSolvent) {
                            Button(
                                onClick = onResolveDebt,
                                modifier = Modifier.testTag("bank_pay_debt_button")
                            ) {
                                Text("Pay Debt")
                            }
                        } else {
                            OutlinedButton(
                                onClick = { showBankruptConfirm = true },
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error)
                            ) {
                                Text("Bankrupt")
                            }
                        }
                    }
                }
            }

            // Active Purchase Offer Banner inside Bank
            val purchasePhase = state.phase as? TurnPhase.AwaitingPurchase
            if (purchasePhase != null && isHumanActive) {
                val offerTile = state.tiles.getOrNull(purchasePhase.tileIndex)
                if (offerTile != null) {
                    val canAfford = active.credits >= offerTile.price
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.primaryContainer,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Offer: ${offerTile.name}",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Text(
                                    text = "Price MC ${offerTile.price} • Base Rent MC ${offerTile.baseRent}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                TextButton(onClick = onSkipCurrentTile) {
                                    Text("Pass")
                                }
                                Button(
                                    onClick = onBuyCurrentTile,
                                    enabled = canAfford
                                ) {
                                    Text("Buy")
                                }
                            }
                        }
                    }
                }
            }

            // Tabs
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf("My Sectors", "Market", "MC Ledger").forEachIndexed { idx, title ->
                    FilterChip(
                        selected = selectedTab == idx,
                        onClick = { selectedTab = idx },
                        label = { Text(title, maxLines = 1) },
                        modifier = Modifier
                            .weight(1f)
                            .minimumInteractiveComponentSize()
                            .testTag("bank_tab_$idx")
                    )
                }
            }

            // Tab Content
            when (selectedTab) {
                0 -> OwnedSectorsTab(
                    ownedTiles = ownedTiles,
                    state = state,
                    active = active,
                    isHumanActive = isHumanActive,
                    onBuildStructure = onBuildStructure,
                    onSellStructure = onSellStructure,
                    onToggleMortgage = onToggleMortgage,
                    onRequestBankruptcy = { showBankruptConfirm = true }
                )

                1 -> MarketDirectoryTab(
                    marketTiles = marketTiles,
                    state = state,
                    onInspectTile = onInspectTile
                )

                else -> EconomyLedgerTab(
                    state = state
                )
            }

            Spacer(modifier = Modifier.height(10.dp))
        }
    }

    if (showBankruptConfirm) {
        AlertDialog(
            onDismissRequest = { showBankruptConfirm = false },
            containerColor = MaterialTheme.colorScheme.surface,
            icon = {
                Icon(
                    imageVector = Icons.Rounded.Warning,
                    contentDescription = "Bankruptcy Warning",
                    tint = MaterialTheme.colorScheme.error
                )
            },
            title = { Text("Declare Bankruptcy?") },
            text = {
                Text(
                    "All remaining Moon-Credits and lunar sectors owned by ${active.name} will be liquidated, eliminating ${active.name} from the match."
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showBankruptConfirm = false
                        onDeclareBankruptcy()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                    modifier = Modifier.testTag("confirm_bankruptcy_button")
                ) {
                    Text("Confirm Bankruptcy")
                }
            },
            dismissButton = {
                TextButton(onClick = { showBankruptConfirm = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}

@Composable
private fun TreasuryMetricBox(
    label: String,
    value: String,
    valueColor: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surfaceVariant,
        modifier = modifier.border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(12.dp))
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1
            )
            Text(
                text = value,
                style = MaterialTheme.typography.labelLarge,
                color = valueColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun OwnedSectorsTab(
    ownedTiles: List<BoardTile>,
    state: GameUiState,
    active: Player,
    isHumanActive: Boolean,
    onBuildStructure: (Int) -> Unit,
    onSellStructure: (Int) -> Unit,
    onToggleMortgage: (Int) -> Unit,
    onRequestBankruptcy: () -> Unit
) {
    if (ownedTiles.isEmpty()) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surfaceVariant,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp)
            ) {
                Text(
                    text = "No lunar deeds acquired yet. Roll the orbital dice and purchase sectors to collect rent and construct Oxygen Stations & Bio-Domes.",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(20.dp)
                )
            }
            if (isHumanActive) {
                OutlinedButton(
                    onClick = onRequestBankruptcy,
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Declare Bankruptcy & Exit Match")
                }
            }
        }
        return
    }

    LazyColumn(
        verticalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier.height(330.dp)
    ) {
        items(ownedTiles, key = { it.index }) { tile ->
            val hasSet = tile.hasMonopoly(state.tiles)
            val group = state.tiles.filter { it.sectorColor == tile.sectorColor && it.type == TileType.PROPERTY }
            val canBuild = isHumanActive &&
                tile.type == TileType.PROPERTY &&
                hasSet &&
                !tile.isMortgaged &&
                tile.outpostsCount < 4 &&
                active.credits >= tile.buildCost &&
                group.all { !it.isMortgaged && tile.outpostsCount <= it.outpostsCount }

            val currentRent = tile.calculateRent(state.tiles, state.diceTotal)
            val nextRent = if (tile.type == TileType.PROPERTY && tile.outpostsCount < 4) {
                tile.rentForOutpostLevel(tile.outpostsCount + 1, hasSet)
            } else {
                currentRent
            }

            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surfaceVariant,
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(14.dp))
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(12.dp)
                                    .clip(CircleShape)
                                    .background(Color(tile.displayColorValue))
                            )
                            Column {
                                Text(
                                    text = tile.name,
                                    style = MaterialTheme.typography.titleMedium,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = buildString {
                                        append(tile.sectorColor.label)
                                        if (hasSet) append(" • FULL SET")
                                        if (tile.outpostsCount > 0) append(" • ${tile.structureLabel}")
                                    },
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (hasSet) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        Text(
                            text = if (tile.isMortgaged) "MORTGAGED" else "Rent MC $currentRent",
                            style = MaterialTheme.typography.labelMedium,
                            color = if (tile.isMortgaged) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.secondary
                        )
                    }

                    if (tile.type == TileType.PROPERTY && !hasSet) {
                        Text(
                            text = "Own all ${tile.sectorColor.label} sectors to build Oxygen Stations & Bio-Domes.",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    if (isHumanActive) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            if (tile.type == TileType.PROPERTY && hasSet) {
                                Button(
                                    onClick = { onBuildStructure(tile.index) },
                                    enabled = canBuild,
                                    modifier = Modifier
                                        .weight(1.25f)
                                        .testTag("build_structure_${tile.index}")
                                ) {
                                    Icon(Icons.Rounded.AddHomeWork, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(5.dp))
                                    Text(
                                        text = when {
                                            tile.outpostsCount >= 4 -> "Max Bio-Dome"
                                            tile.outpostsCount == 3 -> "Bio-Dome (${tile.buildCost}) → MC $nextRent"
                                            else -> "+O₂ Station (${tile.buildCost}) → MC $nextRent"
                                        },
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }

                            if (tile.outpostsCount > 0) {
                                OutlinedButton(
                                    onClick = { onSellStructure(tile.index) },
                                    modifier = Modifier
                                        .weight(0.85f)
                                        .testTag("sell_structure_${tile.index}")
                                ) {
                                    Icon(Icons.Rounded.Sell, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text("Salvage (+${tile.outpostSalvageValue})", maxLines = 1)
                                }
                            } else {
                                OutlinedButton(
                                    onClick = { onToggleMortgage(tile.index) },
                                    enabled = !tile.isMortgaged || active.credits >= tile.unmortgageCost,
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("mortgage_tile_${tile.index}")
                                ) {
                                    Text(
                                        text = if (tile.isMortgaged) {
                                            "Unmortgage (${tile.unmortgageCost})"
                                        } else {
                                            "Mortgage (+${tile.mortgageValue})"
                                        },
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        if (isHumanActive) {
            item {
                OutlinedButton(
                    onClick = onRequestBankruptcy,
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp)
                        .testTag("bank_declare_bankruptcy_button")
                ) {
                    Text("Declare Bankruptcy & Liquidate Assets")
                }
            }
        }
    }
}

@Composable
private fun MarketDirectoryTab(
    marketTiles: List<BoardTile>,
    state: GameUiState,
    onInspectTile: (Int) -> Unit
) {
    LazyColumn(
        verticalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.height(330.dp)
    ) {
        items(marketTiles, key = { it.index }) { tile ->
            val owner = state.players.firstOrNull { it.id == tile.ownerId }
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.surfaceVariant,
                modifier = Modifier
                    .fillMaxWidth()
                    .border(
                        1.dp,
                        if (owner != null) Color(owner.colorValue).copy(alpha = 0.55f) else MaterialTheme.colorScheme.outline,
                        RoundedCornerShape(12.dp)
                    )
                    .clickable { onInspectTile(tile.index) }
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(14.dp)
                                .clip(CircleShape)
                                .background(Color(tile.displayColorValue))
                        )
                        Column {
                            Text(tile.name, style = MaterialTheme.typography.titleMedium)
                            Text(
                                text = buildString {
                                    append("Price MC ${tile.price}")
                                    if (tile.outpostsCount > 0) append(" • ${tile.structureLabel}")
                                    if (tile.isMortgaged) append(" • MORTGAGED")
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    if (owner != null) {
                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                text = owner.name,
                                style = MaterialTheme.typography.labelMedium,
                                color = Color(owner.colorValue)
                            )
                            Text(
                                text = "Rent MC ${tile.calculateRent(state.tiles, state.diceTotal)}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.secondary
                            )
                        }
                    } else {
                        Text(
                            text = "AVAILABLE",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun EconomyLedgerTab(state: GameUiState) {
    val rankedPlayers = state.players.sortedByDescending {
        if (it.isBankrupt) -1 else state.netWorthFor(it.id)
    }

    LazyColumn(
        verticalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.height(330.dp)
    ) {
        item {
            Text(
                text = "Net Worth Standings",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary
            )
        }

        items(rankedPlayers, key = { "standing_${it.id}" }) { player ->
            val worth = state.netWorthFor(player.id)
            val deeds = state.tiles.count { it.ownerId == player.id }
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.surfaceVariant,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        PlayerTokenBadge(player.token, Color(player.colorValue), size = 24.dp, tokenStyle = player.tokenStyle)
                        Column {
                            Text(player.name, style = MaterialTheme.typography.titleMedium)
                            Text(
                                text = if (player.isBankrupt) "Bankrupt" else "$deeds deeds • Liquid MC ${player.credits}",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (player.isBankrupt) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    Text(
                        text = if (player.isBankrupt) "OUT" else "MC $worth",
                        style = MaterialTheme.typography.labelLarge,
                        color = if (player.isBankrupt) MaterialTheme.colorScheme.error else Color(player.colorValue)
                    )
                }
            }
        }

        item {
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Recent Bank Transactions",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.secondary
            )
        }

        if (state.transactions.isEmpty()) {
            item {
                Text(
                    text = "No transactions recorded yet.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        } else {
            items(state.transactions, key = { "tx_${it.id}" }) { tx ->
                TransactionRow(tx)
            }
        }
    }
}

@Composable
private fun TransactionRow(tx: BankTransaction) {
    val deltaColor = if (tx.amountDelta >= 0) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.error
    val deltaPrefix = if (tx.amountDelta >= 0) "+MC " else "-MC "
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = MaterialTheme.colorScheme.background.copy(alpha = 0.6f),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.weight(1f)
            ) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(Color(tx.playerColorValue))
                )
                Column {
                    Text(
                        text = tx.title,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "T${tx.turnNumber} • ${tx.playerName}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            Text(
                text = "$deltaPrefix${kotlin.math.abs(tx.amountDelta)}",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = deltaColor
            )
        }
    }
}
