package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoGraph
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.RocketLaunch
import androidx.compose.material.icons.rounded.SmartToy
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.MoonBoardData
import com.example.data.StoredGameSettings
import com.example.model.BoardLayoutStyle
import com.example.model.BoardTile
import com.example.model.PlayerSetupConfig
import com.example.model.TileType
import com.example.ui.components.PlayerTokenBadge
import com.example.ui.components.SectorCustomizerSheet
import com.example.ui.components.TokenCustomizerDialog

@Composable
fun LobbyScreen(
    storedSettings: StoredGameSettings,
    onStartGame: (List<PlayerSetupConfig>, Int, Boolean, List<BoardTile>, BoardLayoutStyle) -> Unit
) {
    var playerCount by remember { mutableIntStateOf(3) }
    var startingCredits by remember { mutableIntStateOf(storedSettings.startingCredits) }
    var oasisJackpotEnabled by remember { mutableStateOf(storedSettings.oasisJackpotEnabled) }
    var selectedPreset by remember { mutableStateOf(MoonBoardData.BoardPreset.APOLLO_CLASSIC) }
    var boardLayoutStyle by remember { mutableStateOf(BoardLayoutStyle.ORBITAL_RING) }

    val customTiles = remember {
        mutableStateListOf<BoardTile>().apply {
            addAll(MoonBoardData.createInitialBoard())
        }
    }

    val playerConfigs = remember {
        mutableStateListOf<PlayerSetupConfig>().apply {
            addAll(MoonBoardData.defaultSetupConfigs())
        }
    }

    var editingTokenPlayerIndex by remember { mutableStateOf<Int?>(null) }
    var showSectorCustomizer by remember { mutableStateOf(false) }

    LaunchedEffect(storedSettings) {
        startingCredits = storedSettings.startingCredits
        oasisJackpotEnabled = storedSettings.oasisJackpotEnabled
    }

    Scaffold(
        contentWindowInsets = WindowInsets.safeDrawing,
        containerColor = MaterialTheme.colorScheme.background,
        bottomBar = {
            Surface(
                color = MaterialTheme.colorScheme.background.copy(alpha = 0.96f),
                tonalElevation = 6.dp
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(horizontal = 20.dp, vertical = 12.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Button(
                        onClick = {
                            onStartGame(
                                playerConfigs.take(playerCount).toList(),
                                startingCredits,
                                oasisJackpotEnabled,
                                customTiles.toList(),
                                boardLayoutStyle
                            )
                        },
                        modifier = Modifier
                            .widthIn(max = 600.dp)
                            .fillMaxWidth()
                            .height(54.dp)
                            .testTag("launch_game_button")
                    ) {
                        Icon(Icons.Rounded.RocketLaunch, contentDescription = null)
                        Spacer(modifier = Modifier.width(10.dp))
                        Text("Launch Mission ($playerCount Players)", style = MaterialTheme.typography.titleMedium)
                    }
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 600.dp)
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(18.dp)
            ) {
                // Hero Banner Card
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(190.dp)
                        .clip(RoundedCornerShape(22.dp))
                        .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(22.dp))
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_lunar_colony_banner),
                        contentDescription = stringResource(R.string.cd_moon_colony_banner),
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(
                                        Color.Transparent,
                                        MaterialTheme.colorScheme.background.copy(alpha = 0.7f),
                                        MaterialTheme.colorScheme.background.copy(alpha = 0.95f)
                                    )
                                )
                            )
                            .padding(18.dp),
                        contentAlignment = Alignment.BottomStart
                    ) {
                        Column {
                            Text(
                                text = stringResource(R.string.tagline_game_version),
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.secondary
                            )
                            Text(
                                text = stringResource(R.string.app_name),
                                style = MaterialTheme.typography.displaySmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = "Claim moon sectors, customize your orbital ring, and outlast rivals.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                // Local Match Stats Banner if user has completed matches
                if (storedSettings.gamesCompleted > 0) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(14.dp))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.AutoGraph,
                                contentDescription = "Match History",
                                tint = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = "Missions Completed: ${storedSettings.gamesCompleted}" +
                                    if (storedSettings.lastWinnerName.isNotBlank()) " • Last Tycoon: ${storedSettings.lastWinnerName}" else "",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }

                // Player Count Selection
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Commanders & Tokens", style = MaterialTheme.typography.titleLarge)
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        listOf(2, 3, 4).forEach { count ->
                            FilterChip(
                                selected = playerCount == count,
                                onClick = { playerCount = count },
                                label = { Text("$count Players") },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                    selectedLabelColor = MaterialTheme.colorScheme.primary
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .minimumInteractiveComponentSize()
                                    .testTag("player_count_${count}")
                            )
                        }
                    }
                }

                // Commander Roster Configurator
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    for (idx in 0 until playerCount) {
                        val cfg = playerConfigs[idx]
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.surface,
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(1.dp, Color(cfg.colorValue).copy(alpha = 0.5f), RoundedCornerShape(16.dp))
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                // Tap badge to open Token Customizer (emblem, frame style, color)
                                Box(
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .clip(RoundedCornerShape(12.dp))
                                        .clickable { editingTokenPlayerIndex = idx }
                                        .testTag("customize_token_$idx"),
                                    contentAlignment = Alignment.Center
                                ) {
                                    PlayerTokenBadge(
                                        token = cfg.token,
                                        color = Color(cfg.colorValue),
                                        size = 40.dp,
                                        tokenStyle = cfg.tokenStyle
                                    )
                                }

                                OutlinedTextField(
                                    value = cfg.name,
                                    onValueChange = { newName ->
                                        playerConfigs[idx] = cfg.copy(name = newName.take(14))
                                    },
                                    singleLine = true,
                                    label = { Text("P${idx + 1} • ${cfg.token.displayName}") },
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("player_name_input_$idx")
                                )

                                FilterChip(
                                    selected = cfg.isBot,
                                    onClick = {
                                        playerConfigs[idx] = cfg.copy(isBot = !cfg.isBot)
                                    },
                                    leadingIcon = {
                                        Icon(
                                            imageVector = if (cfg.isBot) Icons.Rounded.SmartToy else Icons.Rounded.Person,
                                            contentDescription = if (cfg.isBot) "AI Bot" else "Human Player",
                                            modifier = Modifier.size(16.dp)
                                        )
                                    },
                                    label = { Text(if (cfg.isBot) "AI" else "Human") },
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .testTag("player_bot_toggle_$idx")
                                )
                            }
                        }
                    }
                    Text(
                        text = "Tip: Tap any player token badge to customize vessel icon, frame style, and color.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                // Orbital Board & Moon Sectors Customization Card
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surface,
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(16.dp))
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Public,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.secondary
                                )
                                Column {
                                    Text("Orbital Board & Sectors", style = MaterialTheme.typography.titleMedium)
                                    Text(
                                        text = "${selectedPreset.title} • ${boardLayoutStyle.displayName}",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                customTiles
                                    .filter { it.type == TileType.PROPERTY }
                                    .distinctBy { it.sectorColor }
                                    .take(5)
                                    .forEach { sample ->
                                        Box(
                                            modifier = Modifier
                                                .size(10.dp)
                                                .clip(CircleShape)
                                                .background(Color(sample.displayColorValue))
                                        )
                                    }
                            }
                        }

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState())
                        ) {
                            MoonBoardData.BoardPreset.entries.forEach { preset ->
                                FilterChip(
                                    selected = selectedPreset == preset,
                                    onClick = {
                                        selectedPreset = preset
                                        customTiles.clear()
                                        customTiles.addAll(MoonBoardData.createBoardForPreset(preset))
                                    },
                                    label = { Text(preset.title, maxLines = 1) },
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .testTag("lobby_preset_${preset.name}")
                                )
                            }
                        }

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            BoardLayoutStyle.entries.forEach { style ->
                                FilterChip(
                                    selected = boardLayoutStyle == style,
                                    onClick = { boardLayoutStyle = style },
                                    label = { Text(style.displayName, maxLines = 1) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = MaterialTheme.colorScheme.secondaryContainer,
                                        selectedLabelColor = MaterialTheme.colorScheme.secondary
                                    ),
                                    modifier = Modifier
                                        .weight(1f)
                                        .minimumInteractiveComponentSize()
                                        .testTag("lobby_layout_${style.name}")
                                )
                            }
                        }

                        OutlinedButton(
                            onClick = { showSectorCustomizer = true },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("open_sector_customizer_button")
                        ) {
                            Icon(Icons.Rounded.Tune, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Customize Moon Sectors & Map")
                        }
                    }
                }

                // Match Rules
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surface,
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(16.dp))
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text("Orbital Rules", style = MaterialTheme.typography.titleMedium)

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            listOf(1200, 1500, 2000).forEach { credits ->
                                FilterChip(
                                    selected = startingCredits == credits,
                                    onClick = { startingCredits = credits },
                                    label = { Text("MC $credits") },
                                    modifier = Modifier
                                        .weight(1f)
                                        .minimumInteractiveComponentSize()
                                )
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Lunar Oasis Jackpot", style = MaterialTheme.typography.titleMedium)
                                Text(
                                    "Taxes fill the Colony Pool claimed at Oasis",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Switch(
                                checked = oasisJackpotEnabled,
                                onCheckedChange = { oasisJackpotEnabled = it },
                                modifier = Modifier.testTag("oasis_jackpot_switch")
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }

    editingTokenPlayerIndex?.let { idx ->
        val cfg = playerConfigs.getOrNull(idx)
        if (cfg != null) {
            TokenCustomizerDialog(
                playerName = cfg.name.ifBlank { "Player ${idx + 1}" },
                initialToken = cfg.token,
                initialColorValue = cfg.colorValue,
                initialStyle = cfg.tokenStyle,
                onDismiss = { editingTokenPlayerIndex = null },
                onApply = { newToken, newColor, newStyle ->
                    playerConfigs[idx] = cfg.copy(
                        token = newToken,
                        colorValue = newColor,
                        tokenStyle = newStyle
                    )
                    editingTokenPlayerIndex = null
                }
            )
        }
    }

    if (showSectorCustomizer) {
        SectorCustomizerSheet(
            tiles = customTiles,
            selectedPreset = selectedPreset,
            boardLayoutStyle = boardLayoutStyle,
            onSelectPreset = { preset ->
                selectedPreset = preset
                customTiles.clear()
                customTiles.addAll(MoonBoardData.createBoardForPreset(preset))
            },
            onSelectLayoutStyle = { boardLayoutStyle = it },
            onUpdateTile = { updated ->
                val idx = customTiles.indexOfFirst { it.index == updated.index }
                if (idx >= 0) {
                    customTiles[idx] = updated
                }
            },
            onApplyColorToGroup = { targetTile, newColor ->
                for (i in customTiles.indices) {
                    val t = customTiles[i]
                    if (t.sectorColor == targetTile.sectorColor && t.type == TileType.PROPERTY) {
                        customTiles[i] = t.copy(customColorValue = newColor)
                    }
                }
            },
            onResetBoard = {
                selectedPreset = MoonBoardData.BoardPreset.APOLLO_CLASSIC
                customTiles.clear()
                customTiles.addAll(MoonBoardData.createInitialBoard())
            },
            onDismiss = { showSectorCustomizer = false }
        )
    }
}
