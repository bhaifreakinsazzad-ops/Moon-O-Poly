package com.example.data

import com.example.model.BoardTile
import com.example.model.CardEffect
import com.example.model.DeckType
import com.example.model.EventCard
import com.example.model.PlayerSetupConfig
import com.example.model.SectorColor
import com.example.model.TileType
import com.example.model.TokenType

object MoonBoardData {

    val defaultPlayerColors = listOf(
        0xFFF5C542L, // Moon Gold
        0xFF2DD4BFL, // Crater Teal
        0xFFFB7185L, // Nebula Coral
        0xFF60A5FAL  // Comet Blue
    )

    fun defaultSetupConfigs(): List<PlayerSetupConfig> = listOf(
        PlayerSetupConfig(
            id = 0,
            name = "Commander",
            isBot = false,
            token = TokenType.ROCKET,
            colorValue = defaultPlayerColors[0]
        ),
        PlayerSetupConfig(
            id = 1,
            name = "Luna Bot",
            isBot = true,
            token = TokenType.ROVER,
            colorValue = defaultPlayerColors[1]
        ),
        PlayerSetupConfig(
            id = 2,
            name = "Orbit AI",
            isBot = true,
            token = TokenType.SATELLITE,
            colorValue = defaultPlayerColors[2]
        ),
        PlayerSetupConfig(
            id = 3,
            name = "Nova",
            isBot = false,
            token = TokenType.HELMET,
            colorValue = defaultPlayerColors[3]
        )
    )

    /**
     * 24-tile square orbital board arranged clockwise around a 7x7 perimeter.
     * Index 0 is bottom-right (Launchpad), progressing left -> up -> right -> down.
     */
    fun createInitialBoard(): List<BoardTile> = listOf(
        BoardTile(0, "Launchpad", "GO", TileType.LAUNCHPAD, SectorColor.SPECIAL, subtitle = "Collect MC 200"),
        BoardTile(1, "Apollo Crater", "Apollo", TileType.PROPERTY, SectorColor.CRATER_DUST, price = 60, baseRent = 6, buildCost = 50, subtitle = "Historic landing site"),
        BoardTile(2, "Cosmic Event", "Cosmic", TileType.COSMIC_EVENT, SectorColor.SPECIAL, subtitle = "Draw orbital event"),
        BoardTile(3, "Mare Tranquillitatis", "Tranquil", TileType.PROPERTY, SectorColor.CRATER_DUST, price = 80, baseRent = 8, buildCost = 50, subtitle = "Basalt sea basin"),
        BoardTile(4, "Solar Wind Tax", "Tax", TileType.TAX, SectorColor.SPECIAL, taxAmount = 100, subtitle = "Pay MC 100"),
        BoardTile(5, "Orbit Shuttle Alpha", "Shuttle α", TileType.SPACEPORT, SectorColor.SPACEPORT, price = 200, baseRent = 30, subtitle = "Transit hub"),

        BoardTile(6, "Crater Quarantine", "Quarantine", TileType.QUARANTINE, SectorColor.SPECIAL, subtitle = "Orbit hold / Visit"),
        BoardTile(7, "Tycho Rim", "Tycho", TileType.PROPERTY, SectorColor.CYAN_RIDGE, price = 110, baseRent = 10, buildCost = 75, subtitle = "Bright ray crater"),
        BoardTile(8, "Helium-3 Extractor", "He-3", TileType.UTILITY, SectorColor.UTILITY, price = 150, subtitle = "4x / 10x dice rent"),
        BoardTile(9, "Copernicus Ridge", "Copernicus", TileType.PROPERTY, SectorColor.CYAN_RIDGE, price = 130, baseRent = 12, buildCost = 75, subtitle = "Central peak outpost"),
        BoardTile(10, "Colony Supply", "Supply", TileType.COLONY_SUPPLY, SectorColor.SPECIAL, subtitle = "Draw supply crate"),
        BoardTile(11, "Orbit Shuttle Beta", "Shuttle β", TileType.SPACEPORT, SectorColor.SPACEPORT, price = 200, baseRent = 30, subtitle = "Transit hub"),

        BoardTile(12, "Lunar Oasis", "Oasis", TileType.OASIS, SectorColor.SPECIAL, subtitle = "Colony jackpot pool"),
        BoardTile(13, "Kepler Observatory", "Kepler", TileType.PROPERTY, SectorColor.NEBULA_PINK, price = 160, baseRent = 16, buildCost = 100, subtitle = "Deep-space array"),
        BoardTile(14, "Cosmic Event", "Cosmic", TileType.COSMIC_EVENT, SectorColor.SPECIAL, subtitle = "Draw orbital event"),
        BoardTile(15, "Aristarchus Plateau", "Aristarchus", TileType.PROPERTY, SectorColor.NEBULA_PINK, price = 180, baseRent = 18, buildCost = 100, subtitle = "Luminous volcanic ridge"),
        BoardTile(16, "Shackleton Ice Mine", "Shackleton", TileType.PROPERTY, SectorColor.SOLAR_AMBER, price = 220, baseRent = 22, buildCost = 125, subtitle = "South pole water reserve"),
        BoardTile(17, "Orbit Shuttle Gamma", "Shuttle γ", TileType.SPACEPORT, SectorColor.SPACEPORT, price = 200, baseRent = 30, subtitle = "Transit hub"),

        BoardTile(18, "Meteor Lockdown", "Lockdown", TileType.LOCKDOWN, SectorColor.SPECIAL, subtitle = "Move to Quarantine"),
        BoardTile(19, "Vallis Schröteri", "Vallis", TileType.PROPERTY, SectorColor.SOLAR_AMBER, price = 240, baseRent = 24, buildCost = 125, subtitle = "Sinuous rille canyon"),
        BoardTile(20, "Fusion Reactor", "Reactor", TileType.UTILITY, SectorColor.UTILITY, price = 150, subtitle = "4x / 10x dice rent"),
        BoardTile(21, "Colony Supply", "Supply", TileType.COLONY_SUPPLY, SectorColor.SPECIAL, subtitle = "Draw supply crate"),
        BoardTile(22, "Mare Imbrium Spire", "Imbrium", TileType.PROPERTY, SectorColor.EMERALD_CITADEL, price = 320, baseRent = 32, buildCost = 175, subtitle = "High-orbit luxury spire"),
        BoardTile(23, "Artemis Citadel", "Artemis", TileType.PROPERTY, SectorColor.EMERALD_CITADEL, price = 400, baseRent = 45, buildCost = 200, subtitle = "Crown jewel of the Moon")
    )

    fun gridPositionForTile(index: Int): Pair<Int, Int> = when (index) {
        in 0..6 -> 6 to (6 - index)
        in 7..12 -> (12 - index) to 0
        in 13..18 -> 0 to (index - 12)
        in 19..23 -> (index - 18) to 6
        else -> 6 to 6
    }

    val cosmicEventDeck: List<EventCard> = listOf(
        EventCard(
            id = "ce_1",
            deckType = DeckType.COSMIC_EVENT,
            title = "Gravity Slingshot",
            description = "Thrusters align cleanly! Advance directly to Launchpad and collect MC 200.",
            effect = CardEffect.AdvanceToTile(0, collectLaunchpad = true)
        ),
        EventCard(
            id = "ce_2",
            deckType = DeckType.COSMIC_EVENT,
            title = "Solar Flare Surge",
            description = "Shielding maintenance required. Pay MC 40 per Outpost and MC 100 per Bio-Dome.",
            effect = CardEffect.MaintenanceFee(perOutpost = 40, perDome = 100)
        ),
        EventCard(
            id = "ce_3",
            deckType = DeckType.COSMIC_EVENT,
            title = "Micrometeor Shower",
            description = "Emergency orbit hold! Proceed directly to Crater Quarantine.",
            effect = CardEffect.GoToQuarantine
        ),
        EventCard(
            id = "ce_4",
            deckType = DeckType.COSMIC_EVENT,
            title = "Rare Isotope Vein",
            description = "Your rover uncovers pure Titanium-44! Collect MC 150 from Orbital Bank.",
            effect = CardEffect.GainCredits(150)
        ),
        EventCard(
            id = "ce_5",
            deckType = DeckType.COSMIC_EVENT,
            title = "Artemis Charter Flight",
            description = "VIP tour boost! Advance to Artemis Citadel (collect MC 200 if passing Launchpad).",
            effect = CardEffect.AdvanceToTile(23, collectLaunchpad = true)
        ),
        EventCard(
            id = "ce_6",
            deckType = DeckType.COSMIC_EVENT,
            title = "Thruster Misfire",
            description = "Drift backward 3 sectors along your orbital path.",
            effect = CardEffect.MoveRelative(-3)
        ),
        EventCard(
            id = "ce_7",
            deckType = DeckType.COSMIC_EVENT,
            title = "Priority Clearance",
            description = "Keep this encrypted override pass to exit Crater Quarantine free at any time.",
            effect = CardEffect.GrantEscapePass
        )
    )

    val colonySupplyDeck: List<EventCard> = listOf(
        EventCard(
            id = "cs_1",
            deckType = DeckType.COLONY_SUPPLY,
            title = "Earth Cargo Dividend",
            description = "Quarterly supply rockets arrive ahead of schedule. Collect MC 200.",
            effect = CardEffect.GainCredits(200)
        ),
        EventCard(
            id = "cs_2",
            deckType = DeckType.COLONY_SUPPLY,
            title = "Lunar Summit Hosting",
            description = "Every rival commander pays you MC 50 for orbital docking rights.",
            effect = CardEffect.CollectFromAll(50)
        ),
        EventCard(
            id = "cs_3",
            deckType = DeckType.COLONY_SUPPLY,
            title = "Oxygen Scrubber Levy",
            description = "Mandatory life-support contribution. Deposit MC 75 into the Colony Pool.",
            effect = CardEffect.PayCredits(75)
        ),
        EventCard(
            id = "cs_4",
            deckType = DeckType.COLONY_SUPPLY,
            title = "Helium-3 Royalty",
            description = "Export bonus clears Earth customs! Collect MC 120.",
            effect = CardEffect.GainCredits(120)
        ),
        EventCard(
            id = "cs_5",
            deckType = DeckType.COLONY_SUPPLY,
            title = "Shuttle Express",
            description = "Jump directly to Orbit Shuttle Alpha (collect MC 200 if passing Launchpad).",
            effect = CardEffect.AdvanceToTile(5, collectLaunchpad = true)
        ),
        EventCard(
            id = "cs_6",
            deckType = DeckType.COLONY_SUPPLY,
            title = "Emergency Override Key",
            description = "Keep this pass to bypass Crater Quarantine without paying bail.",
            effect = CardEffect.GrantEscapePass
        ),
        EventCard(
            id = "cs_7",
            deckType = DeckType.COLONY_SUPPLY,
            title = "Dome Glass Repair",
            description = "Reinforce colony seals. Pay MC 50 to the Colony Pool.",
            effect = CardEffect.PayCredits(50)
        )
    )
}
