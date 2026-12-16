package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.MoonBoardData
import com.example.model.BoardLayoutStyle
import com.example.model.BoardTile
import com.example.model.TileType
import com.example.model.TokenStyle
import com.example.model.TokenType

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun TokenCustomizerDialog(
    playerName: String,
    initialToken: TokenType,
    initialColorValue: Long,
    initialStyle: TokenStyle,
    onDismiss: () -> Unit,
    onApply: (TokenType, Long, TokenStyle) -> Unit
) {
    var selectedToken by remember { mutableStateOf(initialToken) }
    var selectedColor by remember { mutableLongStateOf(initialColorValue) }
    var selectedStyle by remember { mutableStateOf(initialStyle) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface,
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                PlayerTokenBadge(
                    token = selectedToken,
                    color = Color(selectedColor),
                    size = 48.dp,
                    tokenStyle = selectedStyle,
                    isActive = true
                )
                Column {
                    Text(
                        text = "Customize Token",
                        style = MaterialTheme.typography.headlineSmall
                    )
                    Text(
                        text = "$playerName • ${selectedToken.displayName}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color(selectedColor)
                    )
                }
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Text(
                    text = "Lunar Vessel / Emblem",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    maxItemsInEachRow = 4,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    TokenType.entries.forEach { token ->
                        val isSelected = selectedToken == token
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = if (isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant,
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .border(
                                    width = if (isSelected) 1.5.dp else 1.dp,
                                    color = if (isSelected) Color(selectedColor) else MaterialTheme.colorScheme.outline,
                                    shape = RoundedCornerShape(12.dp)
                                )
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { selectedToken = token }
                                .testTag("token_option_${token.name}")
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(4.dp),
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)
                            ) {
                                Icon(
                                    imageVector = token.icon(),
                                    contentDescription = token.displayName,
                                    tint = if (isSelected) Color(selectedColor) else MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(20.dp)
                                )
                                Text(
                                    text = token.displayName,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (isSelected) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }

                Text(
                    text = "Badge Frame Style",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    TokenStyle.entries.forEach { style ->
                        FilterChip(
                            selected = selectedStyle == style,
                            onClick = { selectedStyle = style },
                            label = { Text(style.displayName, maxLines = 1) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.secondaryContainer,
                                selectedLabelColor = MaterialTheme.colorScheme.secondary
                            ),
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("token_style_${style.name}")
                        )
                    }
                }

                Text(
                    text = "Commander Color",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    MoonBoardData.selectablePlayerColors.forEach { (hex, label) ->
                        val isSelected = selectedColor == hex
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .clickable { selectedColor = hex }
                                .testTag("token_color_${label.replace(" ", "_")}")
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(CircleShape)
                                    .background(Color(hex))
                                    .border(
                                        width = if (isSelected) 2.5.dp else 1.dp,
                                        color = if (isSelected) Color.White else Color.White.copy(alpha = 0.35f),
                                        shape = CircleShape
                                    )
                            ) {
                                if (isSelected) {
                                    Icon(
                                        imageVector = Icons.Rounded.Check,
                                        contentDescription = "Selected $label",
                                        tint = MaterialTheme.colorScheme.background,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onApply(selectedToken, selectedColor, selectedStyle) },
                modifier = Modifier.testTag("apply_token_customizer_button")
            ) {
                Text("Save Token")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SectorCustomizerSheet(
    tiles: List<BoardTile>,
    selectedPreset: MoonBoardData.BoardPreset,
    boardLayoutStyle: BoardLayoutStyle,
    onSelectPreset: (MoonBoardData.BoardPreset) -> Unit,
    onSelectLayoutStyle: (BoardLayoutStyle) -> Unit,
    onUpdateTile: (BoardTile) -> Unit,
    onApplyColorToGroup: (BoardTile, Long) -> Unit,
    onResetBoard: () -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var selectedTileIndex by remember { mutableIntStateOf(1) }
    val selectedTile = tiles.firstOrNull { it.index == selectedTileIndex } ?: tiles.first()

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 18.dp, vertical = 6.dp),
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
                        imageVector = Icons.Rounded.Tune,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Column {
                        Text("Customize Moon Board", style = MaterialTheme.typography.titleLarge)
                        Text(
                            text = "Tap any orbital sector below to edit",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                Row {
                    IconButton(
                        onClick = onResetBoard,
                        modifier = Modifier.testTag("reset_sectors_button")
                    ) {
                        Icon(Icons.Rounded.Refresh, contentDescription = "Reset Sectors")
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Rounded.Close, contentDescription = "Close Sector Customizer")
                    }
                }
            }

            // Board Layout Style
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                BoardLayoutStyle.entries.forEach { style ->
                    FilterChip(
                        selected = boardLayoutStyle == style,
                        onClick = { onSelectLayoutStyle(style) },
                        label = { Text(style.displayName, maxLines = 1) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.secondaryContainer,
                            selectedLabelColor = MaterialTheme.colorScheme.secondary
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .minimumInteractiveComponentSize()
                            .testTag("layout_style_${style.name}")
                    )
                }
            }

            // Preset Packs
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
            ) {
                MoonBoardData.BoardPreset.entries.forEach { preset ->
                    FilterChip(
                        selected = selectedPreset == preset,
                        onClick = { onSelectPreset(preset) },
                        label = { Text(preset.title, maxLines = 1) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                            selectedLabelColor = MaterialTheme.colorScheme.primary
                        ),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("board_preset_${preset.name}")
                    )
                }
            }

            // Interactive 24-Tile Orbital Map Preview
            Box(
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                OrbitalSectorPreviewBoard(
                    tiles = tiles,
                    selectedTileIndex = selectedTile.index,
                    boardLayoutStyle = boardLayoutStyle,
                    onSelectTile = { selectedTileIndex = it },
                    modifier = Modifier.size(270.dp)
                )
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outline)

            // Selected Sector Editor
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surfaceVariant,
                modifier = Modifier
                    .fillMaxWidth()
                    .border(
                        1.dp,
                        Color(selectedTile.displayColorValue).copy(alpha = 0.7f),
                        RoundedCornerShape(16.dp)
                    )
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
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
                            Box(
                                modifier = Modifier
                                    .size(14.dp)
                                    .clip(CircleShape)
                                    .background(Color(selectedTile.displayColorValue))
                            )
                            Text(
                                text = "Sector #${selectedTile.index} • ${selectedTile.sectorColor.label}",
                                style = MaterialTheme.typography.titleMedium,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        if (selectedTile.price > 0) {
                            Text(
                                text = "MC ${selectedTile.price}",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        OutlinedTextField(
                            value = selectedTile.name,
                            onValueChange = { input ->
                                onUpdateTile(selectedTile.copy(name = input.take(28)))
                            },
                            singleLine = true,
                            label = { Text("Sector Name") },
                            modifier = Modifier
                                .weight(1.45f)
                                .testTag("custom_sector_name_input")
                        )
                        OutlinedTextField(
                            value = selectedTile.shortName,
                            onValueChange = { input ->
                                onUpdateTile(selectedTile.copy(shortName = input.take(10)))
                            },
                            singleLine = true,
                            label = { Text("Map Label") },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("custom_sector_short_input")
                        )
                    }

                    OutlinedTextField(
                        value = selectedTile.subtitle,
                        onValueChange = { input ->
                            onUpdateTile(selectedTile.copy(subtitle = input.take(40)))
                        },
                        singleLine = true,
                        label = { Text("Sector Description") },
                        modifier = Modifier.fillMaxWidth()
                    )

                    if (selectedTile.type == TileType.PROPERTY ||
                        selectedTile.type == TileType.SPACEPORT ||
                        selectedTile.type == TileType.UTILITY
                    ) {
                        Text(
                            text = "Sector Color Accent",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState())
                        ) {
                            MoonBoardData.selectableSectorColors.forEach { (hex, label) ->
                                val isColorSelected = selectedTile.displayColorValue == hex
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier
                                        .size(44.dp)
                                        .clip(CircleShape)
                                        .clickable {
                                            if (selectedTile.type == TileType.PROPERTY) {
                                                onApplyColorToGroup(selectedTile, hex)
                                            } else {
                                                onUpdateTile(selectedTile.copy(customColorValue = hex))
                                            }
                                        }
                                        .testTag("sector_color_${label.replace(" ", "_")}")
                                ) {
                                    Box(
                                        contentAlignment = Alignment.Center,
                                        modifier = Modifier
                                            .size(30.dp)
                                            .clip(CircleShape)
                                            .background(Color(hex))
                                            .border(
                                                width = if (isColorSelected) 2.5.dp else 1.dp,
                                                color = if (isColorSelected) Color.White else Color.White.copy(alpha = 0.35f),
                                                shape = CircleShape
                                            )
                                    ) {
                                        if (isColorSelected) {
                                            Icon(
                                                imageVector = Icons.Rounded.Check,
                                                contentDescription = "Selected $label",
                                                tint = MaterialTheme.colorScheme.background,
                                                modifier = Modifier.size(16.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        if (selectedTile.type == TileType.PROPERTY) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Deed Price & Rent",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    OutlinedButton(
                                        onClick = {
                                            val newPrice = (selectedTile.price - 20).coerceAtLeast(40)
                                            val newRent = (newPrice / 10).coerceAtLeast(4)
                                            onUpdateTile(selectedTile.copy(price = newPrice, baseRent = newRent))
                                        },
                                        modifier = Modifier.minimumInteractiveComponentSize()
                                    ) {
                                        Text("-20 MC")
                                    }
                                    OutlinedButton(
                                        onClick = {
                                            val newPrice = (selectedTile.price + 20).coerceAtMost(500)
                                            val newRent = (newPrice / 10).coerceAtLeast(4)
                                            onUpdateTile(selectedTile.copy(price = newPrice, baseRent = newRent))
                                        },
                                        modifier = Modifier.minimumInteractiveComponentSize()
                                    ) {
                                        Text("+20 MC")
                                    }
                                }
                            }
                        }
                    }
                }
            }

            Button(
                onClick = onDismiss,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("done_customizing_sectors_button")
            ) {
                Text("Apply Orbital Board")
            }

            Spacer(modifier = Modifier.height(10.dp))
        }
    }
}
