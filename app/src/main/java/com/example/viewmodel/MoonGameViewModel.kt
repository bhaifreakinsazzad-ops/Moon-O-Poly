package com.example.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.MoonBoardData
import com.example.data.SettingsRepository
import com.example.data.StoredGameSettings
import com.example.model.BoardTile
import com.example.model.CardEffect
import com.example.model.DeckType
import com.example.model.EventCard
import com.example.model.GameLogEntry
import com.example.model.GameUiState
import com.example.model.Player
import com.example.model.PlayerSetupConfig
import com.example.model.TileType
import com.example.model.TurnPhase
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.random.Random

class MoonGameViewModel(application: Application) : AndroidViewModel(application) {

    private val settingsRepository = SettingsRepository(application.applicationContext)

    val storedSettings: StateFlow<StoredGameSettings> = settingsRepository.settingsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), StoredGameSettings())

    private val _uiState = MutableStateFlow(GameUiState())
    val uiState: StateFlow<GameUiState> = _uiState.asStateFlow()

    private var logSequence = 0L
    private var cosmicDeck = MoonBoardData.cosmicEventDeck.shuffled().toMutableList()
    private var supplyDeck = MoonBoardData.colonySupplyDeck.shuffled().toMutableList()
    private var botJob: Job? = null

    fun startNewGame(
        configs: List<PlayerSetupConfig>,
        startingCredits: Int,
        oasisJackpotEnabled: Boolean
    ) {
        botJob?.cancel()
        cosmicDeck = MoonBoardData.cosmicEventDeck.shuffled().toMutableList()
        supplyDeck = MoonBoardData.colonySupplyDeck.shuffled().toMutableList()

        val players = configs.mapIndexed { idx, cfg ->
            Player(
                id = idx,
                name = cfg.name.trim().ifEmpty { "Player ${idx + 1}" },
                isBot = cfg.isBot,
                token = cfg.token,
                colorValue = cfg.colorValue,
                credits = startingCredits
            )
        }

        viewModelScope.launch {
            settingsRepository.saveMatchRules(startingCredits, oasisJackpotEnabled)
        }

        _uiState.value = GameUiState(
            isGameActive = true,
            players = players,
            activePlayerIndex = 0,
            tiles = MoonBoardData.createInitialBoard(),
            colonyPool = 100,
            oasisJackpotEnabled = oasisJackpotEnabled,
            turnNumber = 1,
            phase = TurnPhase.ReadyToRoll,
            logs = listOf(
                createLog(1, "Mission started! ${players.first().name} leads off at Launchpad.", players.first().colorValue)
            )
        )

        scheduleBotTurnIfNeeded()
    }

    fun exitToLobby() {
        botJob?.cancel()
        _uiState.update { GameUiState() }
    }

    fun inspectTile(index: Int?) {
        _uiState.update { it.copy(inspectedTileIndex = index) }
    }

    fun setShowPortfolioSheet(show: Boolean) {
        _uiState.update { it.copy(showPortfolioSheet = show) }
    }

    fun setShowRulesSheet(show: Boolean) {
        _uiState.update { it.copy(showRulesSheet = show) }
    }

    fun rollDice() {
        val state = _uiState.value
        val player = state.activePlayer ?: return
        if (state.phase != TurnPhase.ReadyToRoll) return

        viewModelScope.launch {
            _uiState.update { it.copy(phase = TurnPhase.Rolling) }

            // Brief tactile dice shuffle animation
            repeat(6) {
                _uiState.update {
                    it.copy(
                        diceOne = Random.nextInt(1, 7),
                        diceTwo = Random.nextInt(1, 7)
                    )
                }
                delay(65)
            }

            val d1 = Random.nextInt(1, 7)
            val d2 = Random.nextInt(1, 7)
            val total = d1 + d2
            val isDoubles = d1 == d2

            _uiState.update { it.copy(diceOne = d1, diceTwo = d2) }

            val current = _uiState.value.activePlayer ?: return@launch
            if (current.inQuarantine) {
                handleQuarantineRoll(current, d1, d2, isDoubles)
                return@launch
            }

            val newStreak = if (isDoubles) current.doublesStreak + 1 else 0
            if (newStreak >= 3) {
                appendLog("${current.name} rolled 3 consecutive doubles ($d1+$d2)! Sent to Crater Quarantine.", current.colorValue)
                sendPlayerToQuarantine(current.id)
                _uiState.update { it.copy(phase = TurnPhase.TurnComplete(bonusRollEarned = false)) }
                return@launch
            }

            updatePlayer(current.id) { it.copy(doublesStreak = newStreak) }
            val doublesText = if (isDoubles) " (DOUBLES!)" else ""
            appendLog("${current.name} rolled $d1 + $d2 = $total$doublesText.", current.colorValue)

            movePlayerStepByStep(
                playerId = current.id,
                steps = total,
                collectLaunchpad = true,
                bonusRollEarned = isDoubles
            )
        }
    }

    private suspend fun handleQuarantineRoll(player: Player, d1: Int, d2: Int, isDoubles: Boolean) {
        val total = d1 + d2
        if (isDoubles) {
            appendLog("${player.name} rolled doubles ($d1+$d2) and broke free from Quarantine!", player.colorValue)
            updatePlayer(player.id) {
                it.copy(inQuarantine = false, quarantineTurns = 0, doublesStreak = 0)
            }
            movePlayerStepByStep(player.id, total, collectLaunchpad = true, bonusRollEarned = false)
        } else {
            val nextTurns = player.quarantineTurns + 1
            if (nextTurns >= 3) {
                appendLog("${player.name} finished 3 Quarantine turns — paying MC 50 release fee and moving $total.", player.colorValue)
                updatePlayer(player.id) {
                    it.copy(inQuarantine = false, quarantineTurns = 0, doublesStreak = 0)
                }
                if (player.credits >= 50) {
                    chargePlayer(player.id, 50, creditorId = null, reason = "Quarantine Release Fee")
                    movePlayerStepByStep(player.id, total, collectLaunchpad = true, bonusRollEarned = false)
                } else {
                    _uiState.update {
                        it.copy(phase = TurnPhase.DebtResolution(50, null, "Quarantine Release Fee"))
                    }
                }
            } else {
                appendLog("${player.name} rolled $d1 + $d2 — still in Quarantine (attempt $nextTurns/3).", player.colorValue)
                updatePlayer(player.id) { it.copy(quarantineTurns = nextTurns) }
                _uiState.update { it.copy(phase = TurnPhase.TurnComplete(bonusRollEarned = false)) }
            }
        }
    }

    fun payQuarantineBail() {
        val state = _uiState.value
        val player = state.activePlayer ?: return
        if (state.phase != TurnPhase.ReadyToRoll || !player.inQuarantine || player.credits < 50) return

        updatePlayer(player.id) {
            it.copy(credits = it.credits - 50, inQuarantine = false, quarantineTurns = 0)
        }
        _uiState.update { it.copy(colonyPool = it.colonyPool + 50) }
        appendLog("${player.name} paid MC 50 bail to exit Crater Quarantine.", player.colorValue)
    }

    fun useEscapePass() {
        val state = _uiState.value
        val player = state.activePlayer ?: return
        if (state.phase != TurnPhase.ReadyToRoll || !player.inQuarantine || player.escapePasses <= 0) return

        updatePlayer(player.id) {
            it.copy(
                escapePasses = it.escapePasses - 1,
                inQuarantine = false,
                quarantineTurns = 0
            )
        }
        appendLog("${player.name} used an Override Pass to exit Crater Quarantine!", player.colorValue)
    }

    private suspend fun movePlayerStepByStep(
        playerId: Int,
        steps: Int,
        collectLaunchpad: Boolean,
        bonusRollEarned: Boolean
    ) {
        _uiState.update { it.copy(phase = TurnPhase.Moving) }
        val boardSize = 24
        val direction = if (steps >= 0) 1 else -1
        val count = kotlin.math.abs(steps)

        repeat(count) {
            delay(130)
            val p = _uiState.value.players.firstOrNull { it.id == playerId } ?: return
            val nextPos = ((p.position + direction) % boardSize + boardSize) % boardSize
            val passedGo = direction > 0 && nextPos == 0 && collectLaunchpad
            updatePlayer(playerId) { current ->
                current.copy(
                    position = nextPos,
                    credits = if (passedGo) current.credits + 200 else current.credits
                )
            }
            if (passedGo) {
                appendLog("${p.name} passed Launchpad! +MC 200.", p.colorValue)
            }
        }

        val landedPlayer = _uiState.value.players.firstOrNull { it.id == playerId } ?: return
        resolveLanding(landedPlayer, bonusRollEarned)
    }

    private fun resolveLanding(player: Player, bonusRollEarned: Boolean) {
        val state = _uiState.value
        val tile = state.tiles.getOrNull(player.position) ?: return

        when (tile.type) {
            TileType.LAUNCHPAD, TileType.QUARANTINE -> {
                _uiState.update { it.copy(phase = TurnPhase.TurnComplete(bonusRollEarned)) }
            }

            TileType.OASIS -> {
                if (state.oasisJackpotEnabled && state.colonyPool > 0) {
                    val jackpot = state.colonyPool
                    updatePlayer(player.id) { it.copy(credits = it.credits + jackpot) }
                    _uiState.update { it.copy(colonyPool = 0) }
                    appendLog("${player.name} docked at Lunar Oasis and claimed the MC $jackpot Colony Jackpot!", player.colorValue)
                } else {
                    appendLog("${player.name} is resting at Lunar Oasis.", player.colorValue)
                }
                _uiState.update { it.copy(phase = TurnPhase.TurnComplete(bonusRollEarned)) }
            }

            TileType.LOCKDOWN -> {
                appendLog("${player.name} triggered Meteor Lockdown! Sent to Crater Quarantine.", player.colorValue)
                sendPlayerToQuarantine(player.id)
                _uiState.update { it.copy(phase = TurnPhase.TurnComplete(bonusRollEarned = false)) }
            }

            TileType.TAX -> {
                val tax = tile.taxAmount
                if (player.credits >= tax) {
                    chargePlayer(player.id, tax, creditorId = null, reason = tile.name)
                    appendLog("${player.name} paid MC $tax for ${tile.name}.", player.colorValue)
                    _uiState.update { it.copy(phase = TurnPhase.TurnComplete(bonusRollEarned)) }
                } else {
                    _uiState.update {
                        it.copy(phase = TurnPhase.DebtResolution(tax, null, tile.name))
                    }
                }
            }

            TileType.COSMIC_EVENT -> {
                val card = drawCard(DeckType.COSMIC_EVENT)
                _uiState.update { it.copy(phase = TurnPhase.AwaitingCard(card)) }
            }

            TileType.COLONY_SUPPLY -> {
                val card = drawCard(DeckType.COLONY_SUPPLY)
                _uiState.update { it.copy(phase = TurnPhase.AwaitingCard(card)) }
            }

            TileType.PROPERTY, TileType.SPACEPORT, TileType.UTILITY -> {
                val ownerId = tile.ownerId
                if (ownerId == null) {
                    _uiState.update { it.copy(phase = TurnPhase.AwaitingPurchase(tile.index)) }
                } else if (ownerId == player.id) {
                    appendLog("${player.name} visited their own sector, ${tile.name}.", player.colorValue)
                    _uiState.update { it.copy(phase = TurnPhase.TurnComplete(bonusRollEarned)) }
                } else if (tile.isMortgaged) {
                    appendLog("${tile.name} is mortgaged — no rent owed.", player.colorValue)
                    _uiState.update { it.copy(phase = TurnPhase.TurnComplete(bonusRollEarned)) }
                } else {
                    val owner = state.players.firstOrNull { it.id == ownerId }
                    if (owner == null || owner.isBankrupt) {
                        _uiState.update { it.copy(phase = TurnPhase.TurnComplete(bonusRollEarned)) }
                        return
                    }
                    val rent = tile.calculateRent(state.tiles, state.diceTotal)
                    if (player.credits >= rent) {
                        chargePlayer(player.id, rent, creditorId = owner.id, reason = "Rent at ${tile.name}")
                        appendLog("${player.name} paid MC $rent rent to ${owner.name} for ${tile.name}.", player.colorValue)
                        _uiState.update { it.copy(phase = TurnPhase.TurnComplete(bonusRollEarned)) }
                    } else {
                        appendLog("${player.name} owes MC $rent rent to ${owner.name} for ${tile.name}!", 0xFFFB7185L)
                        _uiState.update {
                            it.copy(
                                phase = TurnPhase.DebtResolution(
                                    amountOwed = rent,
                                    creditorId = owner.id,
                                    reason = "Rent at ${tile.name} (${owner.name})"
                                )
                            )
                        }
                    }
                }
            }
        }
    }

    fun buyCurrentTile() {
        val state = _uiState.value
        val phase = state.phase as? TurnPhase.AwaitingPurchase ?: return
        val player = state.activePlayer ?: return
        val tile = state.tiles.getOrNull(phase.tileIndex) ?: return

        if (player.credits < tile.price) return

        updatePlayer(player.id) { it.copy(credits = it.credits - tile.price) }
        updateTile(tile.index) { it.copy(ownerId = player.id) }
        appendLog("${player.name} acquired ${tile.name} for MC ${tile.price}!", player.colorValue)

        val bonus = player.doublesStreak > 0
        _uiState.update { it.copy(phase = TurnPhase.TurnComplete(bonusRollEarned = bonus)) }
    }

    fun skipBuyCurrentTile() {
        val state = _uiState.value
        val phase = state.phase as? TurnPhase.AwaitingPurchase ?: return
        val player = state.activePlayer ?: return
        val tile = state.tiles.getOrNull(phase.tileIndex) ?: return

        appendLog("${player.name} passed on buying ${tile.name}.", player.colorValue)
        val bonus = player.doublesStreak > 0
        _uiState.update { it.copy(phase = TurnPhase.TurnComplete(bonusRollEarned = bonus)) }
    }

    fun acknowledgeCard() {
        val state = _uiState.value
        val phase = state.phase as? TurnPhase.AwaitingCard ?: return
        val player = state.activePlayer ?: return
        val card = phase.card
        val bonus = player.doublesStreak > 0

        when (val effect = card.effect) {
            is CardEffect.GainCredits -> {
                updatePlayer(player.id) { it.copy(credits = it.credits + effect.amount) }
                appendLog("${card.title}: ${player.name} gained MC ${effect.amount}.", player.colorValue)
                _uiState.update { it.copy(phase = TurnPhase.TurnComplete(bonus)) }
            }

            is CardEffect.PayCredits -> {
                if (player.credits >= effect.amount) {
                    chargePlayer(player.id, effect.amount, creditorId = null, reason = card.title)
                    appendLog("${card.title}: ${player.name} paid MC ${effect.amount}.", player.colorValue)
                    _uiState.update { it.copy(phase = TurnPhase.TurnComplete(bonus)) }
                } else {
                    _uiState.update {
                        it.copy(phase = TurnPhase.DebtResolution(effect.amount, null, card.title))
                    }
                }
            }

            is CardEffect.GrantEscapePass -> {
                updatePlayer(player.id) { it.copy(escapePasses = it.escapePasses + 1) }
                appendLog("${card.title}: ${player.name} received an Override Pass.", player.colorValue)
                _uiState.update { it.copy(phase = TurnPhase.TurnComplete(bonus)) }
            }

            is CardEffect.GoToQuarantine -> {
                appendLog("${card.title}: ${player.name} sent to Crater Quarantine!", 0xFFFB7185L)
                sendPlayerToQuarantine(player.id)
                _uiState.update { it.copy(phase = TurnPhase.TurnComplete(bonusRollEarned = false)) }
            }

            is CardEffect.CollectFromAll -> {
                var totalCollected = 0
                state.players.filter { it.id != player.id && !it.isBankrupt }.forEach { other ->
                    val transfer = minOf(other.credits, effect.amountEach)
                    updatePlayer(other.id) { it.copy(credits = it.credits - transfer) }
                    totalCollected += transfer
                }
                updatePlayer(player.id) { it.copy(credits = it.credits + totalCollected) }
                appendLog("${card.title}: ${player.name} collected MC $totalCollected from rivals.", player.colorValue)
                _uiState.update { it.copy(phase = TurnPhase.TurnComplete(bonus)) }
            }

            is CardEffect.MaintenanceFee -> {
                val owned = state.tiles.filter { it.ownerId == player.id }
                val outposts = owned.sumOf { if (it.outpostsCount in 1..3) it.outpostsCount else 0 }
                val domes = owned.count { it.outpostsCount >= 4 }
                val fee = outposts * effect.perOutpost + domes * effect.perDome
                if (fee == 0) {
                    appendLog("${card.title}: ${player.name} owns no structures — MC 0 due.", player.colorValue)
                    _uiState.update { it.copy(phase = TurnPhase.TurnComplete(bonus)) }
                } else if (player.credits >= fee) {
                    chargePlayer(player.id, fee, creditorId = null, reason = card.title)
                    appendLog("${card.title}: ${player.name} paid MC $fee for orbital repairs.", player.colorValue)
                    _uiState.update { it.copy(phase = TurnPhase.TurnComplete(bonus)) }
                } else {
                    _uiState.update {
                        it.copy(phase = TurnPhase.DebtResolution(fee, null, card.title))
                    }
                }
            }

            is CardEffect.AdvanceToTile -> {
                val steps = ((effect.tileIndex - player.position) % 24 + 24) % 24
                viewModelScope.launch {
                    appendLog("${card.title}: ${player.name} warps to ${_uiState.value.tiles[effect.tileIndex].name}.", player.colorValue)
                    if (steps == 0) {
                        resolveLanding(player, bonus)
                    } else {
                        movePlayerStepByStep(player.id, steps, effect.collectLaunchpad, bonus)
                    }
                }
            }

            is CardEffect.MoveRelative -> {
                viewModelScope.launch {
                    appendLog("${card.title}: ${player.name} shifts ${effect.steps} sectors.", player.colorValue)
                    movePlayerStepByStep(player.id, effect.steps, collectLaunchpad = false, bonusRollEarned = bonus)
                }
            }
        }
    }

    fun buildOutpost(tileIndex: Int) {
        val state = _uiState.value
        val player = state.activePlayer ?: return
        val tile = state.tiles.getOrNull(tileIndex) ?: return

        if (tile.ownerId != player.id || tile.type != TileType.PROPERTY || tile.isMortgaged) return
        if (!tile.hasMonopoly(state.tiles) || tile.outpostsCount >= 4) return
        if (player.credits < tile.buildCost) return

        // Even building rule across color set
        val group = state.tiles.filter { it.sectorColor == tile.sectorColor && it.type == TileType.PROPERTY }
        if (group.any { it.isMortgaged } || tile.outpostsCount > group.minOf { it.outpostsCount }) return

        updatePlayer(player.id) { it.copy(credits = it.credits - tile.buildCost) }
        updateTile(tileIndex) { it.copy(outpostsCount = it.outpostsCount + 1) }

        val label = if (tile.outpostsCount + 1 == 4) "Grand Bio-Dome" else "Outpost #${tile.outpostsCount + 1}"
        appendLog("${player.name} built $label on ${tile.name} (-MC ${tile.buildCost}).", player.colorValue)
    }

    fun sellOutpost(tileIndex: Int) {
        val state = _uiState.value
        val player = state.activePlayer ?: return
        val tile = state.tiles.getOrNull(tileIndex) ?: return

        if (tile.ownerId != player.id || tile.outpostsCount <= 0) return

        val refund = tile.buildCost / 2
        updatePlayer(player.id) { it.copy(credits = it.credits + refund) }
        updateTile(tileIndex) { it.copy(outpostsCount = it.outpostsCount - 1) }
        appendLog("${player.name} salvaged structure on ${tile.name} (+MC $refund).", player.colorValue)
    }

    fun toggleMortgage(tileIndex: Int) {
        val state = _uiState.value
        val player = state.activePlayer ?: return
        val tile = state.tiles.getOrNull(tileIndex) ?: return
        if (tile.ownerId != player.id || tile.outpostsCount > 0) return

        if (!tile.isMortgaged) {
            updatePlayer(player.id) { it.copy(credits = it.credits + tile.mortgageValue) }
            updateTile(tileIndex) { it.copy(isMortgaged = true) }
            appendLog("${player.name} mortgaged ${tile.name} (+MC ${tile.mortgageValue}).", player.colorValue)
        } else if (player.credits >= tile.unmortgageCost) {
            updatePlayer(player.id) { it.copy(credits = it.credits - tile.unmortgageCost) }
            updateTile(tileIndex) { it.copy(isMortgaged = false) }
            appendLog("${player.name} unmortgaged ${tile.name} (-MC ${tile.unmortgageCost}).", player.colorValue)
        }
    }

    fun resolveDebt() {
        val state = _uiState.value
        val debt = state.phase as? TurnPhase.DebtResolution ?: return
        val player = state.activePlayer ?: return
        if (player.credits < debt.amountOwed) return

        chargePlayer(player.id, debt.amountOwed, debt.creditorId, debt.reason)
        appendLog("${player.name} cleared MC ${debt.amountOwed} debt (${debt.reason}).", player.colorValue)
        val bonus = player.doublesStreak > 0
        _uiState.update { it.copy(phase = TurnPhase.TurnComplete(bonus)) }
    }

    fun declareBankruptcy() {
        val state = _uiState.value
        val debt = state.phase as? TurnPhase.DebtResolution ?: return
        val player = state.activePlayer ?: return

        val remainingCash = player.credits.coerceAtLeast(0)
        if (debt.creditorId != null) {
            updatePlayer(debt.creditorId) { it.copy(credits = it.credits + remainingCash) }
        } else {
            _uiState.update { it.copy(colonyPool = it.colonyPool + remainingCash) }
        }

        // Transfer or release properties
        _uiState.update { current ->
            val updatedTiles = current.tiles.map { tile ->
                if (tile.ownerId == player.id) {
                    tile.copy(
                        ownerId = debt.creditorId,
                        outpostsCount = 0,
                        isMortgaged = if (debt.creditorId == null) false else tile.isMortgaged
                    )
                } else {
                    tile
                }
            }
            current.copy(tiles = updatedTiles)
        }

        updatePlayer(player.id) { it.copy(credits = 0, isBankrupt = true, doublesStreak = 0) }
        appendLog("${player.name} declared bankruptcy!", 0xFFFB7185L)

        val survivors = _uiState.value.players.filter { !it.isBankrupt }
        if (survivors.size <= 1) {
            val winner = survivors.firstOrNull() ?: player
            appendLog("${winner.name} is the undisputed Moon-O-Poly Tycoon!", winner.colorValue)
            _uiState.update { it.copy(phase = TurnPhase.GameOver(winner.id)) }
            viewModelScope.launch {
                settingsRepository.recordMatchWinner(winner.name)
            }
        } else {
            advanceToNextPlayer()
        }
    }

    fun endTurn() {
        val state = _uiState.value
        val phase = state.phase as? TurnPhase.TurnComplete ?: return
        val active = state.activePlayer ?: return

        if (phase.bonusRollEarned && !active.inQuarantine && !active.isBankrupt) {
            appendLog("${active.name} gets a bonus doubles roll!", active.colorValue)
            _uiState.update { it.copy(phase = TurnPhase.ReadyToRoll) }
            scheduleBotTurnIfNeeded()
            return
        }

        advanceToNextPlayer()
    }

    private fun advanceToNextPlayer() {
        val state = _uiState.value
        val players = state.players
        if (players.isEmpty()) return

        // Reset doubles streak for outgoing player
        state.activePlayer?.let { outgoing ->
            updatePlayer(outgoing.id) { it.copy(doublesStreak = 0) }
        }

        var nextIndex = (state.activePlayerIndex + 1) % players.size
        var loopGuard = 0
        while (_uiState.value.players[nextIndex].isBankrupt && loopGuard < players.size) {
            nextIndex = (nextIndex + 1) % players.size
            loopGuard++
        }

        val nextTurn = if (nextIndex <= state.activePlayerIndex) state.turnNumber + 1 else state.turnNumber
        val nextPlayer = _uiState.value.players[nextIndex]

        _uiState.update {
            it.copy(
                activePlayerIndex = nextIndex,
                turnNumber = nextTurn,
                phase = TurnPhase.ReadyToRoll
            )
        }
        appendLog("Turn $nextTurn: ${nextPlayer.name}'s move.", nextPlayer.colorValue)
        scheduleBotTurnIfNeeded()
    }

    private fun scheduleBotTurnIfNeeded() {
        val state = _uiState.value
        val active = state.activePlayer ?: return
        if (!active.isBot || !state.isGameActive || state.phase is TurnPhase.GameOver) return

        botJob?.cancel()
        botJob = viewModelScope.launch {
            delay(650)
            while (true) {
                val current = _uiState.value
                val bot = current.activePlayer ?: break
                if (!bot.isBot || !current.isGameActive || current.phase is TurnPhase.GameOver) break

                when (val phase = current.phase) {
                    is TurnPhase.ReadyToRoll -> {
                        if (bot.inQuarantine) {
                            if (bot.escapePasses > 0) {
                                useEscapePass()
                                delay(350)
                            } else if (bot.credits >= 350) {
                                payQuarantineBail()
                                delay(350)
                            }
                        }
                        rollDice()
                        delay(400)
                    }

                    is TurnPhase.Rolling, is TurnPhase.Moving -> {
                        delay(200)
                    }

                    is TurnPhase.AwaitingPurchase -> {
                        val tile = current.tiles.getOrNull(phase.tileIndex)
                        if (tile != null) {
                            val sameColorOwned = current.tiles.any {
                                it.sectorColor == tile.sectorColor && it.ownerId == bot.id
                            }
                            val safetyReserve = if (sameColorOwned) 40 else 140
                            if (bot.credits >= tile.price + safetyReserve) {
                                buyCurrentTile()
                            } else {
                                skipBuyCurrentTile()
                            }
                        } else {
                            skipBuyCurrentTile()
                        }
                        delay(450)
                    }

                    is TurnPhase.AwaitingCard -> {
                        delay(900)
                        acknowledgeCard()
                        delay(450)
                    }

                    is TurnPhase.DebtResolution -> {
                        liquidateForBot(bot.id, phase.amountOwed)
                        val refreshedBot = _uiState.value.players.firstOrNull { it.id == bot.id }
                        if (refreshedBot != null && refreshedBot.credits >= phase.amountOwed) {
                            resolveDebt()
                        } else {
                            declareBankruptcy()
                            break
                        }
                        delay(450)
                    }

                    is TurnPhase.TurnComplete -> {
                        tryBotUpgrades(bot.id)
                        delay(450)
                        endTurn()
                        if (!phase.bonusRollEarned) break
                        delay(500)
                    }

                    is TurnPhase.GameOver -> break
                }
            }
        }
    }

    private fun tryBotUpgrades(botId: Int) {
        var guard = 0
        while (guard < 4) {
            guard++
            val state = _uiState.value
            val bot = state.players.firstOrNull { it.id == botId } ?: return
            val candidate = state.tiles.firstOrNull { tile ->
                tile.ownerId == botId &&
                    tile.type == TileType.PROPERTY &&
                    !tile.isMortgaged &&
                    tile.hasMonopoly(state.tiles) &&
                    tile.outpostsCount < 4 &&
                    bot.credits >= tile.buildCost + 250 &&
                    state.tiles.filter { it.sectorColor == tile.sectorColor }
                        .all { !it.isMortgaged && tile.outpostsCount <= it.outpostsCount }
            } ?: break
            buildOutpost(candidate.index)
        }
    }

    private fun liquidateForBot(botId: Int, amountNeeded: Int) {
        var guard = 0
        while (guard < 20) {
            guard++
            val state = _uiState.value
            val bot = state.players.firstOrNull { it.id == botId } ?: return
            if (bot.credits >= amountNeeded) return

            val structureTile = state.tiles.filter { it.ownerId == botId && it.outpostsCount > 0 }
                .maxByOrNull { it.buildCost }
            if (structureTile != null) {
                sellOutpost(structureTile.index)
                continue
            }

            val mortgageable = state.tiles.filter { it.ownerId == botId && !it.isMortgaged && it.outpostsCount == 0 }
                .minByOrNull { it.price }
            if (mortgageable != null) {
                toggleMortgage(mortgageable.index)
                continue
            }
            break
        }
    }

    private fun sendPlayerToQuarantine(playerId: Int) {
        updatePlayer(playerId) {
            it.copy(
                position = 6,
                inQuarantine = true,
                quarantineTurns = 0,
                doublesStreak = 0
            )
        }
    }

    private fun chargePlayer(playerId: Int, amount: Int, creditorId: Int?, reason: String) {
        updatePlayer(playerId) { it.copy(credits = it.credits - amount) }
        if (creditorId != null) {
            updatePlayer(creditorId) { it.copy(credits = it.credits + amount) }
        } else {
            _uiState.update { it.copy(colonyPool = it.colonyPool + amount) }
        }
    }

    private fun drawCard(deckType: DeckType): EventCard {
        val deck = if (deckType == DeckType.COSMIC_EVENT) cosmicDeck else supplyDeck
        if (deck.isEmpty()) {
            val fresh = if (deckType == DeckType.COSMIC_EVENT) {
                MoonBoardData.cosmicEventDeck
            } else {
                MoonBoardData.colonySupplyDeck
            }
            deck.addAll(fresh.shuffled())
        }
        return deck.removeAt(0)
    }

    private fun updatePlayer(playerId: Int, transform: (Player) -> Player) {
        _uiState.update { state ->
            state.copy(
                players = state.players.map { if (it.id == playerId) transform(it) else it }
            )
        }
    }

    private fun updateTile(tileIndex: Int, transform: (BoardTile) -> BoardTile) {
        _uiState.update { state ->
            state.copy(
                tiles = state.tiles.map { if (it.index == tileIndex) transform(it) else it }
            )
        }
    }

    private fun appendLog(message: String, accentColorValue: Long) {
        _uiState.update { state ->
            val entry = createLog(state.turnNumber, message, accentColorValue)
            state.copy(logs = (listOf(entry) + state.logs).take(30))
        }
    }

    private fun createLog(turn: Int, message: String, accentColorValue: Long): GameLogEntry {
        logSequence += 1
        return GameLogEntry(
            id = logSequence,
            turnNumber = turn,
            message = message,
            accentColorValue = accentColorValue
        )
    }
}
