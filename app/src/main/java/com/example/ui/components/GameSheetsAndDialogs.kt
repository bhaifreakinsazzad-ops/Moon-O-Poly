package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.material.icons.rounded.AddHomeWork
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Inventory2
import androidx.compose.material.icons.rounded.Sell
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.model.BoardTile
import com.example.model.DeckType
import com.example.model.EventCard
import com.example.model.GameUiState
import com.example.model.Player
import com.example.model.TileType
import com.example.model.TurnPhase

@Composable
fun PurchaseTileDialog(
    tile: BoardTile,
    player: Player,
    onBuy: () -> Unit,
    onPass: () -> Unit
) {
    val canAfford = player.credits >= tile.price
    AlertDialog(
        onDismissRequest = {},
        containerColor = MaterialTheme.colorScheme.surface,
        titleContentColor = MaterialTheme.colorScheme.onSurface,
        title = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(10.dp)
                        .clip(RoundedCornerShape(6.dp))
                        .background(Color(tile.sectorColor.colorValue))
                )
                Text(
                    text = tile.name,
                    style = MaterialTheme.typography.headlineSmall
                )
                Text(
                    text = "${tile.sectorColor.label} • ${tile.subtitle}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                StatRow("Purchase Price", "MC ${tile.price}", MaterialTheme.colorScheme.primary)
                if (tile.type == TileType.PROPERTY) {
                    StatRow("Base Rent", "MC ${tile.baseRent}")
                    StatRow("Full Set Rent", "MC ${tile.baseRent * 2}")
                    StatRow("Outpost Build Cost", "MC ${tile.buildCost}")
                    StatRow("Bio-Dome Rent", "MC ${tile.baseRent * 34}", MaterialTheme.colorScheme.secondary)
                } else if (tile.type == TileType.SPACEPORT) {
                    StatRow("1 / 2 / 3 Spaceports", "MC 30 / 70 / 140")
                } else if (tile.type == TileType.UTILITY) {
                    StatRow("1 / 2 Utilities", "4x / 10x Dice Roll")
                }
                HorizontalDivider(color = MaterialTheme.colorScheme.outline)
                StatRow(
                    "Your Balance",
                    "MC ${player.credits}",
                    if (canAfford) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.error
                )
            }
        },
        confirmButton = {
            Button(
                onClick = onBuy,
                enabled = canAfford,
                modifier = Modifier.testTag("buy_tile_button")
            ) {
                Text(if (canAfford) "Acquire (MC ${tile.price})" else "Insufficient MC")
            }
        },
        dismissButton = {
            OutlinedButton(
                onClick = onPass,
                modifier = Modifier.testTag("skip_tile_button")
            ) {
                Text("Pass")
            }
        }
    )
}

@Composable
fun EventCardDialog(
    card: EventCard,
    onAcknowledge: () -> Unit
) {
    val isCosmic = card.deckType == DeckType.COSMIC_EVENT
    val accent = if (isCosmic) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.secondary
    AlertDialog(
        onDismissRequest = {},
        containerColor = MaterialTheme.colorScheme.surface,
        icon = {
            Icon(
                imageVector = if (isCosmic) Icons.Rounded.AutoAwesome else Icons.Rounded.Inventory2,
                contentDescription = card.deckType.label,
                tint = accent,
                modifier = Modifier.size(36.dp)
            )
        },
        title = {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = card.deckType.label.uppercase(),
                    style = MaterialTheme.typography.labelMedium,
                    color = accent
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = card.title,
                    style = MaterialTheme.typography.headlineSmall,
                    textAlign = TextAlign.Center
                )
            }
        },
        text = {
            Text(
                text = card.description,
                style = MaterialTheme.typography.bodyLarge,
                textAlign = TextAlign.Center,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        },
        confirmButton = {
            Button(
                onClick = onAcknowledge,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("acknowledge_card_button")
            ) {
                Text("Confirm Order")
            }
        }
    )
}

@Composable
fun DebtResolutionDialog(
    debt: TurnPhase.DebtResolution,
    player: Player,
    onOpenPortfolio: () -> Unit,
    onPayDebt: () -> Unit,
    onDeclareBankruptcy: () -> Unit
) {
    val isSolvent = player.credits >= debt.amountOwed
    AlertDialog(
        onDismissRequest = {},
        containerColor = MaterialTheme.colorScheme.surface,
        icon = {
            Icon(
                imageVector = Icons.Rounded.Warning,
                contentDescription = "Debt Warning",
                tint = MaterialTheme.colorScheme.error,
                modifier = Modifier.size(36.dp)
            )
        },
        title = {
            Text(
                text = "Shortfall Alert",
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.error
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = debt.reason,
                    style = MaterialTheme.typography.titleMedium
                )
                StatRow("Amount Due", "MC ${debt.amountOwed}", MaterialTheme.colorScheme.error)
                StatRow(
                    "Available Credits",
                    "MC ${player.credits}",
                    if (isSolvent) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.error
                )
                if (!isSolvent) {
                    Text(
                        text = "Mortgage sectors or sell outposts to raise MC ${debt.amountOwed - player.credits} more.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        },
        confirmButton = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (isSolvent) {
                    Button(
                        onClick = onPayDebt,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("pay_debt_button")
                    ) {
                        Text("Pay MC ${debt.amountOwed}")
                    }
                } else {
                    Button(
                        onClick = onOpenPortfolio,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("raise_funds_button")
                    ) {
                        Text("Manage Sectors to Raise Funds")
                    }
                    OutlinedButton(
                        onClick = onDeclareBankruptcy,
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("declare_bankruptcy_button")
                    ) {
                        Text("Declare Bankruptcy")
                    }
                }
            }
        }
    )
}

@Composable
fun VictoryDialog(
    winner: Player,
    onPlayAgain: () -> Unit,
    onReturnLobby: () -> Unit
) {
    AlertDialog(
        onDismissRequest = {},
        containerColor = MaterialTheme.colorScheme.surface,
        icon = {
            Icon(
                imageVector = Icons.Rounded.EmojiEvents,
                contentDescription = "Winner Trophy",
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(44.dp)
            )
        },
        title = {
            Text(
                text = "Lunar Monopoly!",
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.primary
            )
        },
        text = {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                PlayerTokenBadge(
                    token = winner.token,
                    color = Color(winner.colorValue),
                    size = 48.dp
                )
                Text(
                    text = "${winner.name} wins Moon-O-Poly!",
                    style = MaterialTheme.typography.titleLarge,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = "Final Treasury: MC ${winner.credits}",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.secondary
                )
            }
        },
        confirmButton = {
            Button(
                onClick = onPlayAgain,
                modifier = Modifier.testTag("play_again_button")
            ) {
                Text("Play Again")
            }
        },
        dismissButton = {
            TextButton(
                onClick = onReturnLobby,
                modifier = Modifier.testTag("return_lobby_button")
            ) {
                Text("Lobby")
            }
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TileInspectorSheet(
    tile: BoardTile,
    state: GameUiState,
    onDismiss: () -> Unit,
    onBuildOutpost: (Int) -> Unit,
    onSellOutpost: (Int) -> Unit,
    onToggleMortgage: (Int) -> Unit
) {
    val owner = state.players.firstOrNull { it.id == tile.ownerId }
    val active = state.activePlayer
    val canManage = active != null && !active.isBot && owner?.id == active.id

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(10.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .background(Color(tile.sectorColor.colorValue))
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(tile.name, style = MaterialTheme.typography.headlineSmall)
                    Text(
                        text = "${tile.sectorColor.label} • ${tile.subtitle}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Rounded.Close, contentDescription = "Close inspector")
                }
            }

            if (owner != null) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                        .padding(12.dp)
                ) {
                    PlayerTokenBadge(owner.token, Color(owner.colorValue), size = 28.dp)
                    Text(
                        text = "Owned by ${owner.name}" + if (tile.isMortgaged) " (MORTGAGED)" else "",
                        style = MaterialTheme.typography.titleMedium,
                        color = Color(owner.colorValue)
                    )
                }
            }

            if (tile.price > 0) {
                StatRow("Deed Price", "MC ${tile.price}")
                StatRow("Current Rent", "MC ${tile.calculateRent(state.tiles, state.diceTotal)}", MaterialTheme.colorScheme.primary)
                if (tile.type == TileType.PROPERTY) {
                    StatRow("Outposts / Bio-Dome", if (tile.outpostsCount >= 4) "Grand Bio-Dome" else "${tile.outpostsCount} / 3 Outposts")
                    StatRow("1 / 2 / 3 / Dome Rent", "${tile.baseRent * 4} / ${tile.baseRent * 10} / ${tile.baseRent * 20} / ${tile.baseRent * 34}")
                }
                StatRow("Mortgage Value", "MC ${tile.mortgageValue}")
            }

            if (canManage && tile.price > 0) {
                val hasSet = tile.hasMonopoly(state.tiles)
                val group = state.tiles.filter { it.sectorColor == tile.sectorColor && it.type == TileType.PROPERTY }
                val canBuild = tile.type == TileType.PROPERTY &&
                    hasSet &&
                    !tile.isMortgaged &&
                    tile.outpostsCount < 4 &&
                    active!!.credits >= tile.buildCost &&
                    group.all { !it.isMortgaged && tile.outpostsCount <= it.outpostsCount }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (tile.type == TileType.PROPERTY) {
                        Button(
                            onClick = { onBuildOutpost(tile.index) },
                            enabled = canBuild,
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Rounded.AddHomeWork, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(if (tile.outpostsCount == 3) "Bio-Dome (${tile.buildCost})" else "Outpost (${tile.buildCost})")
                        }
                    }

                    if (tile.outpostsCount > 0) {
                        OutlinedButton(
                            onClick = { onSellOutpost(tile.index) },
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Rounded.Sell, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Sell (+${tile.buildCost / 2})")
                        }
                    } else {
                        val canUnmortgage = !tile.isMortgaged || active!!.credits >= tile.unmortgageCost
                        OutlinedButton(
                            onClick = { onToggleMortgage(tile.index) },
                            enabled = canUnmortgage,
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(if (tile.isMortgaged) "Unmortgage (${tile.unmortgageCost})" else "Mortgage (+${tile.mortgageValue})")
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PortfolioManagerSheet(
    state: GameUiState,
    onDismiss: () -> Unit,
    onBuildOutpost: (Int) -> Unit,
    onSellOutpost: (Int) -> Unit,
    onToggleMortgage: (Int) -> Unit
) {
    val active = state.activePlayer ?: return
    val ownedTiles = state.tiles.filter { it.ownerId == active.id }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("${active.name}'s Sectors", style = MaterialTheme.typography.headlineSmall)
                    Text(
                        "Balance: MC ${active.credits} • ${ownedTiles.size} deeds",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Rounded.Close, contentDescription = "Close portfolio")
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            if (ownedTiles.isEmpty()) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 16.dp)
                ) {
                    Text(
                        text = "No lunar deeds acquired yet. Roll the dice and claim an unowned sector!",
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(24.dp)
                    )
                }
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.height(340.dp)
                ) {
                    items(ownedTiles, key = { it.index }) { tile ->
                        val hasSet = tile.hasMonopoly(state.tiles)
                        val group = state.tiles.filter { it.sectorColor == tile.sectorColor && it.type == TileType.PROPERTY }
                        val canBuild = tile.type == TileType.PROPERTY &&
                            hasSet &&
                            !tile.isMortgaged &&
                            tile.outpostsCount < 4 &&
                            active.credits >= tile.buildCost &&
                            group.all { !it.isMortgaged && tile.outpostsCount <= it.outpostsCount }

                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(14.dp))
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(12.dp)
                                                .clip(CircleShape)
                                                .background(Color(tile.sectorColor.colorValue))
                                        )
                                        Text(tile.name, style = MaterialTheme.typography.titleMedium)
                                    }
                                    Text(
                                        text = if (tile.isMortgaged) "MORTGAGED" else "Rent MC ${tile.calculateRent(state.tiles, state.diceTotal)}",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = if (tile.isMortgaged) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.secondary
                                    )
                                }

                                Spacer(modifier = Modifier.height(8.dp))

                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    if (tile.type == TileType.PROPERTY && hasSet) {
                                        Button(
                                            onClick = { onBuildOutpost(tile.index) },
                                            enabled = canBuild,
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            Text(
                                                if (tile.outpostsCount >= 4) "Max Dome"
                                                else if (tile.outpostsCount == 3) "Dome (${tile.buildCost})"
                                                else "+Outpost (${tile.buildCost})"
                                            )
                                        }
                                    }
                                    if (tile.outpostsCount > 0) {
                                        OutlinedButton(
                                            onClick = { onSellOutpost(tile.index) },
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            Text("Sell (+${tile.buildCost / 2})")
                                        }
                                    } else {
                                        OutlinedButton(
                                            onClick = { onToggleMortgage(tile.index) },
                                            enabled = !tile.isMortgaged || active.credits >= tile.unmortgageCost,
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            Text(if (tile.isMortgaged) "Unmortgage (${tile.unmortgageCost})" else "Mortgage (+${tile.mortgageValue})")
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GameRulesSheet(onDismiss: () -> Unit) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Moon-O-Poly Flight Manual", style = MaterialTheme.typography.headlineSmall)
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Rounded.Close, contentDescription = "Close manual")
                }
            }
            RuleBullet("1. Orbital Loop", "Roll 2 dice to orbit the 24-sector lunar ring. Collect MC 200 each time you pass Launchpad.")
            RuleBullet("2. Claim & Upgrade", "Acquire unowned Sectors, Spaceports, and Utilities. Own every sector in a color group to double base rent and build Outposts & Bio-Domes.")
            RuleBullet("3. Doubles & Quarantine", "Roll doubles for a bonus roll! Three doubles in a row—or landing on Meteor Lockdown—sends you to Crater Quarantine.")
            RuleBullet("4. Lunar Oasis Pool", "Taxes and penalties fill the Colony Pool. Land on Lunar Oasis (if enabled) to claim the entire jackpot.")
            RuleBullet("5. Victory", "Tap any tile anytime to inspect its deed or manage mortgages. Outlast rival commanders to win!")
            Spacer(modifier = Modifier.height(14.dp))
        }
    }
}

@Composable
private fun RuleBullet(title: String, body: String) {
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(title, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
        Text(body, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun StatRow(
    label: String,
    value: String,
    valueColor: Color = MaterialTheme.colorScheme.onSurface
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, style = MaterialTheme.typography.labelLarge, color = valueColor)
    }
}
