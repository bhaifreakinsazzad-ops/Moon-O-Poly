package com.example.model

enum class TokenType(val displayName: String) {
    ROCKET("Starship"),
    ROVER("Lunar Rover"),
    SATELLITE("Orbiter"),
    HELMET("Astro-Helm"),
    LANDER("Moon Lander"),
    COMET("Comet"),
    OBSERVATORY("Deep Dish"),
    CRYSTAL("He-3 Core")
}

enum class TokenStyle(val displayName: String) {
    ORBITAL_RING("Orbital Ring"),
    HEX_SHIELD("Hex Shield"),
    STAR_CREST("Star Crest"),
    SOLAR_DISC("Solar Disc")
}

enum class BoardLayoutStyle(val displayName: String, val description: String) {
    ORBITAL_RING("Orbital Track", "Glowing trajectory rings & celestial pods"),
    TACTICAL_GRID("Command Grid", "Crisp mission-control sector tiles")
}

enum class SectorColor(val colorValue: Long, val label: String) {
    CRATER_DUST(0xFF9A6B4C, "Crater Dust"),
    CYAN_RIDGE(0xFF22D3EE, "Cyan Ridge"),
    NEBULA_PINK(0xFFEC4899, "Nebula Pink"),
    SOLAR_AMBER(0xFFF59E0B, "Solar Amber"),
    EMERALD_CITADEL(0xFF10B981, "Emerald Core"),
    SPACEPORT(0xFF94A3B8, "Spaceport"),
    UTILITY(0xFFA855F7, "Orbital Utility"),
    SPECIAL(0xFF1E293B, "Command")
}

enum class TileType {
    LAUNCHPAD,
    PROPERTY,
    SPACEPORT,
    UTILITY,
    COSMIC_EVENT,
    COLONY_SUPPLY,
    QUARANTINE,
    OASIS,
    LOCKDOWN,
    TAX
}

data class BoardTile(
    val index: Int,
    val name: String,
    val shortName: String,
    val type: TileType,
    val sectorColor: SectorColor,
    val price: Int = 0,
    val baseRent: Int = 0,
    val buildCost: Int = 0,
    val taxAmount: Int = 0,
    val ownerId: Int? = null,
    val outpostsCount: Int = 0, // 0..3 = Outposts, 4 = Grand Bio-Dome
    val isMortgaged: Boolean = false,
    val subtitle: String = "",
    val customColorValue: Long? = null
) {
    val displayColorValue: Long get() = customColorValue ?: sectorColor.colorValue
    val mortgageValue: Int get() = price / 2
    val unmortgageCost: Int get() = (mortgageValue * 11 + 9) / 10
    val outpostSalvageValue: Int get() = buildCost / 2
    val netLiquidationValue: Int
        get() {
            if (ownerId == null) return 0
            val structureValue = outpostsCount * outpostSalvageValue
            val deedValue = if (isMortgaged) 0 else mortgageValue
            return structureValue + deedValue
        }

    val structureLabel: String
        get() = when {
            outpostsCount >= 4 -> "Bio-Dome"
            outpostsCount == 1 -> "1 Oxygen Station"
            outpostsCount in 2..3 -> "$outpostsCount Oxygen Stations"
            else -> "No Structures"
        }

    fun hasMonopoly(allTiles: List<BoardTile>): Boolean {
        if (type != TileType.PROPERTY || ownerId == null) return false
        val group = allTiles.filter { it.sectorColor == sectorColor && it.type == TileType.PROPERTY }
        return group.isNotEmpty() && group.all { it.ownerId == ownerId }
    }

    fun rentForOutpostLevel(level: Int, hasFullSet: Boolean): Int {
        if (type != TileType.PROPERTY) return 0
        return when (level) {
            0 -> if (hasFullSet) baseRent * 2 else baseRent
            1 -> baseRent * 4
            2 -> baseRent * 10
            3 -> baseRent * 20
            else -> baseRent * 34 // Grand Bio-Dome
        }
    }

    fun calculateRent(allTiles: List<BoardTile>, diceTotal: Int): Int {
        if (ownerId == null || isMortgaged) return 0
        return when (type) {
            TileType.PROPERTY -> rentForOutpostLevel(outpostsCount, hasMonopoly(allTiles))
            TileType.SPACEPORT -> {
                val ownedCount = allTiles.count { it.type == TileType.SPACEPORT && it.ownerId == ownerId && !it.isMortgaged }
                when (ownedCount) {
                    1 -> 30
                    2 -> 70
                    3 -> 140
                    else -> 250
                }
            }
            TileType.UTILITY -> {
                val ownedCount = allTiles.count { it.type == TileType.UTILITY && it.ownerId == ownerId && !it.isMortgaged }
                if (ownedCount >= 2) diceTotal * 10 else diceTotal * 4
            }
            else -> 0
        }
    }
}

data class PlayerSetupConfig(
    val id: Int,
    val name: String,
    val isBot: Boolean,
    val token: TokenType,
    val colorValue: Long,
    val tokenStyle: TokenStyle = TokenStyle.ORBITAL_RING
)

data class Player(
    val id: Int,
    val name: String,
    val isBot: Boolean,
    val token: TokenType,
    val colorValue: Long,
    val credits: Int,
    val position: Int = 0,
    val inQuarantine: Boolean = false,
    val quarantineTurns: Int = 0,
    val escapePasses: Int = 0,
    val isBankrupt: Boolean = false,
    val doublesStreak: Int = 0,
    val orbitsCompleted: Int = 0,
    val tokenStyle: TokenStyle = TokenStyle.ORBITAL_RING
)

enum class DeckType(val label: String) {
    COSMIC_EVENT("Cosmic Event"),
    COLONY_SUPPLY("Colony Supply")
}

sealed interface CardEffect {
    data class GainCredits(val amount: Int) : CardEffect
    data class PayCredits(val amount: Int) : CardEffect
    data class AdvanceToTile(val tileIndex: Int, val collectLaunchpad: Boolean = true) : CardEffect
    data class MoveRelative(val steps: Int) : CardEffect
    data object GoToQuarantine : CardEffect
    data object GrantEscapePass : CardEffect
    data class CollectFromAll(val amountEach: Int) : CardEffect
    data class MaintenanceFee(val perOutpost: Int, val perDome: Int) : CardEffect
}

data class EventCard(
    val id: String,
    val deckType: DeckType,
    val title: String,
    val description: String,
    val effect: CardEffect
)

sealed interface TurnPhase {
    data object ReadyToRoll : TurnPhase
    data object Rolling : TurnPhase
    data object Moving : TurnPhase
    data class AwaitingPurchase(val tileIndex: Int) : TurnPhase
    data class AwaitingCard(val card: EventCard) : TurnPhase
    data class DebtResolution(
        val amountOwed: Int,
        val creditorId: Int?, // null = Colony Pool
        val reason: String
    ) : TurnPhase
    data class TurnComplete(val bonusRollEarned: Boolean) : TurnPhase
    data class GameOver(val winnerId: Int) : TurnPhase
}

enum class BankTransactionType {
    PURCHASE,
    RENT,
    LAUNCHPAD,
    CONSTRUCTION,
    MORTGAGE,
    TAX_OR_CARD,
    BANKRUPTCY
}

data class BankTransaction(
    val id: Long,
    val turnNumber: Int,
    val playerId: Int,
    val playerName: String,
    val playerColorValue: Long,
    val title: String,
    val amountDelta: Int,
    val type: BankTransactionType
)

data class GameLogEntry(
    val id: Long,
    val turnNumber: Int,
    val message: String,
    val accentColorValue: Long
)

data class GameUiState(
    val isGameActive: Boolean = false,
    val players: List<Player> = emptyList(),
    val activePlayerIndex: Int = 0,
    val tiles: List<BoardTile> = emptyList(),
    val diceOne: Int = 3,
    val diceTwo: Int = 4,
    val diceRollTick: Int = 0,
    val moveStepCurrent: Int = 0,
    val moveStepTotal: Int = 0,
    val colonyPool: Int = 100,
    val oasisJackpotEnabled: Boolean = true,
    val turnNumber: Int = 1,
    val phase: TurnPhase = TurnPhase.ReadyToRoll,
    val logs: List<GameLogEntry> = emptyList(),
    val transactions: List<BankTransaction> = emptyList(),
    val inspectedTileIndex: Int? = null,
    val showPortfolioSheet: Boolean = false,
    val showRulesSheet: Boolean = false,
    val boardLayoutStyle: BoardLayoutStyle = BoardLayoutStyle.ORBITAL_RING
) {
    val activePlayer: Player?
        get() = players.getOrNull(activePlayerIndex)

    val diceTotal: Int
        get() = diceOne + diceTwo

    val isDoubles: Boolean
        get() = diceOne == diceTwo

    fun netWorthFor(playerId: Int): Int {
        val player = players.firstOrNull { it.id == playerId } ?: return 0
        if (player.isBankrupt) return 0
        val owned = tiles.filter { it.ownerId == playerId }
        val deedAssets = owned.sumOf { if (it.isMortgaged) it.mortgageValue else it.price }
        val structureAssets = owned.sumOf { it.outpostsCount * it.buildCost }
        return player.credits + deedAssets + structureAssets
    }

    fun liquidationPotentialFor(playerId: Int): Int {
        return tiles.filter { it.ownerId == playerId }.sumOf { it.netLiquidationValue }
    }
}
