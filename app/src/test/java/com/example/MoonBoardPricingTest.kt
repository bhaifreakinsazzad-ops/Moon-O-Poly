package com.example

import com.example.data.MoonBoardData
import com.example.model.SectorColor
import com.example.model.TileType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class MoonBoardPricingTest {

    @Test
    fun orbitalBoard_has24UniquePerimeterCoordinates() {
        val board = MoonBoardData.createInitialBoard()
        assertEquals(24, board.size)

        val coords = board.map { MoonBoardData.gridPositionForTile(it.index) }.toSet()
        assertEquals(24, coords.size)

        // All coordinates must lie on the outer 7x7 perimeter (row == 0/6 or col == 0/6)
        assertTrue(coords.all { (r, c) -> r in 0..6 && c in 0..6 && (r == 0 || r == 6 || c == 0 || c == 6) })
    }

    @Test
    fun propertyPricing_doublesOnFullSetAndScalesWithOutpostsAndBioDome() {
        val board = MoonBoardData.createInitialBoard().toMutableList()

        // Single Crater Dust tile owned -> base rent
        val apolloIndex = board.indexOfFirst { it.index == 1 }
        board[apolloIndex] = board[apolloIndex].copy(ownerId = 0)
        assertFalse(board[apolloIndex].hasMonopoly(board))
        assertEquals(6, board[apolloIndex].calculateRent(board, diceTotal = 7))

        // Own both Crater Dust sectors -> monopoly doubles base rent
        val tranquilIndex = board.indexOfFirst { it.index == 3 }
        board[tranquilIndex] = board[tranquilIndex].copy(ownerId = 0)
        assertTrue(board[apolloIndex].hasMonopoly(board))
        assertEquals(12, board[apolloIndex].calculateRent(board, diceTotal = 7))

        // Upgrade Apollo Crater through Outposts 1..3 and Bio-Dome (4)
        board[apolloIndex] = board[apolloIndex].copy(outpostsCount = 1)
        assertEquals(24, board[apolloIndex].calculateRent(board, diceTotal = 7))

        board[apolloIndex] = board[apolloIndex].copy(outpostsCount = 3)
        assertEquals(120, board[apolloIndex].calculateRent(board, diceTotal = 7))

        board[apolloIndex] = board[apolloIndex].copy(outpostsCount = 4)
        assertEquals(204, board[apolloIndex].calculateRent(board, diceTotal = 7))

        // Mortgaged property collects 0 rent
        board[apolloIndex] = board[apolloIndex].copy(isMortgaged = true)
        assertEquals(0, board[apolloIndex].calculateRent(board, diceTotal = 7))
    }

    @Test
    fun spaceportAndUtilityPricing_scalesWithOwnedCountAndDiceTotal() {
        val board = MoonBoardData.createInitialBoard().toMutableList()
        val shuttles = board.indices.filter { board[it].type == TileType.SPACEPORT }
        assertEquals(3, shuttles.size)

        board[shuttles[0]] = board[shuttles[0]].copy(ownerId = 1)
        assertEquals(30, board[shuttles[0]].calculateRent(board, diceTotal = 8))

        board[shuttles[1]] = board[shuttles[1]].copy(ownerId = 1)
        assertEquals(70, board[shuttles[0]].calculateRent(board, diceTotal = 8))

        board[shuttles[2]] = board[shuttles[2]].copy(ownerId = 1)
        assertEquals(140, board[shuttles[0]].calculateRent(board, diceTotal = 8))

        val utilities = board.indices.filter { board[it].type == TileType.UTILITY }
        assertEquals(2, utilities.size)

        board[utilities[0]] = board[utilities[0]].copy(ownerId = 2)
        assertEquals(36, board[utilities[0]].calculateRent(board, diceTotal = 9))

        board[utilities[1]] = board[utilities[1]].copy(ownerId = 2)
        assertEquals(90, board[utilities[0]].calculateRent(board, diceTotal = 9))
    }

    @Test
    fun mortgageAndUnmortgagePricing_calculatesExactValues() {
        val artemis = MoonBoardData.createInitialBoard().first { it.sectorColor == SectorColor.EMERALD_CITADEL && it.price == 400 }
        assertEquals(200, artemis.mortgageValue)
        assertEquals(220, artemis.unmortgageCost)
    }

    @Test
    fun economyNetWorthAndLiquidation_reflectsOxygenStationsBioDomesAndMortgages() {
        val board = MoonBoardData.createInitialBoard().toMutableList()
        val apolloIdx = board.indexOfFirst { it.index == 1 }
        val tranquilIdx = board.indexOfFirst { it.index == 3 }

        // Apollo: price 60, buildCost 50, 2 Oxygen Stations -> asset value = 60 + 100 = 160, liquidation = 30 + 50 = 80
        board[apolloIdx] = board[apolloIdx].copy(ownerId = 0, outpostsCount = 2)
        assertEquals("2 Oxygen Stations", board[apolloIdx].structureLabel)

        // Tranquil: price 80, buildCost 50, Bio-Dome (4) -> asset value = 80 + 200 = 280, liquidation = 40 + 100 = 140
        board[tranquilIdx] = board[tranquilIdx].copy(ownerId = 0, outpostsCount = 4)
        assertEquals("Bio-Dome", board[tranquilIdx].structureLabel)

        val player = com.example.model.Player(
            id = 0,
            name = "Commander",
            isBot = false,
            token = com.example.model.TokenType.ROCKET,
            colorValue = 0xFFF5C542L,
            credits = 500
        )
        val state = com.example.model.GameUiState(
            players = listOf(player),
            tiles = board
        )

        assertEquals(500 + 160 + 280, state.netWorthFor(0))
        assertEquals(80 + 140, state.liquidationPotentialFor(0))
    }

    @Test
    fun presetBoards_preserve24PerimeterTilesAndCustomColors() {
        MoonBoardData.BoardPreset.entries.forEach { preset ->
            val board = MoonBoardData.createBoardForPreset(preset)
            assertEquals(24, board.size)
            val coords = board.map { MoonBoardData.gridPositionForTile(it.index) }.toSet()
            assertEquals(24, coords.size)
        }

        val customTile = MoonBoardData.createInitialBoard()[1].copy(
            name = "Buzz Aldrin Basin",
            shortName = "Aldrin",
            customColorValue = 0xFFA78BFAL
        )
        assertEquals(0xFFA78BFAL, customTile.displayColorValue)
        assertEquals(SectorColor.CRATER_DUST, customTile.sectorColor)
    }
}
