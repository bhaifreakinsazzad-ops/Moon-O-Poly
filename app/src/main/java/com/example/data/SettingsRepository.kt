package com.example.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.moonSettingsDataStore by preferencesDataStore(name = "moonopoly_prefs")

data class StoredGameSettings(
    val startingCredits: Int = 1500,
    val oasisJackpotEnabled: Boolean = true,
    val gamesCompleted: Int = 0,
    val lastWinnerName: String = ""
)

class SettingsRepository(private val context: Context) {

    private object Keys {
        val STARTING_CREDITS = intPreferencesKey("starting_credits")
        val OASIS_JACKPOT = booleanPreferencesKey("oasis_jackpot")
        val GAMES_COMPLETED = intPreferencesKey("games_completed")
        val LAST_WINNER_NAME = stringPreferencesKey("last_winner_name")
    }

    val settingsFlow: Flow<StoredGameSettings> = context.moonSettingsDataStore.data.map { prefs ->
        StoredGameSettings(
            startingCredits = prefs[Keys.STARTING_CREDITS] ?: 1500,
            oasisJackpotEnabled = prefs[Keys.OASIS_JACKPOT] ?: true,
            gamesCompleted = prefs[Keys.GAMES_COMPLETED] ?: 0,
            lastWinnerName = prefs[Keys.LAST_WINNER_NAME] ?: ""
        )
    }

    suspend fun saveMatchRules(startingCredits: Int, oasisJackpotEnabled: Boolean) {
        context.moonSettingsDataStore.edit { prefs ->
            prefs[Keys.STARTING_CREDITS] = startingCredits
            prefs[Keys.OASIS_JACKPOT] = oasisJackpotEnabled
        }
    }

    suspend fun recordMatchWinner(winnerName: String) {
        context.moonSettingsDataStore.edit { prefs ->
            val count = prefs[Keys.GAMES_COMPLETED] ?: 0
            prefs[Keys.GAMES_COMPLETED] = count + 1
            prefs[Keys.LAST_WINNER_NAME] = winnerName
        }
    }
}
