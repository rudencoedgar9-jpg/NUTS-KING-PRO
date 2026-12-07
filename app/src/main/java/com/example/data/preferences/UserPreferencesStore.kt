package com.example.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.core.i18n.AppLanguage
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "nuts_king_prefs")

class UserPreferencesStore(private val context: Context) {

  private object Keys {
    val LANGUAGE_CODE = stringPreferencesKey("language_code")
    val PLAYER_ALIAS = stringPreferencesKey("player_alias")
    val DAILY_BONUS_CLAIMED = booleanPreferencesKey("daily_bonus_claimed")
  }

  val languageFlow: Flow<AppLanguage> = context.dataStore.data.map { prefs ->
    AppLanguage.fromCode(prefs[Keys.LANGUAGE_CODE])
  }

  val playerAliasFlow: Flow<String> = context.dataStore.data.map { prefs ->
    prefs[Keys.PLAYER_ALIAS] ?: "RoyalAce_Pro"
  }

  val dailyBonusClaimedFlow: Flow<Boolean> = context.dataStore.data.map { prefs ->
    prefs[Keys.DAILY_BONUS_CLAIMED] ?: false
  }

  suspend fun setLanguage(language: AppLanguage) {
    context.dataStore.edit { prefs ->
      prefs[Keys.LANGUAGE_CODE] = language.code
    }
  }

  suspend fun setPlayerAlias(alias: String) {
    val trimmed = alias.trim().take(18)
    if (trimmed.isNotEmpty()) {
      context.dataStore.edit { prefs ->
        prefs[Keys.PLAYER_ALIAS] = trimmed
      }
    }
  }

  suspend fun setDailyBonusClaimed(claimed: Boolean) {
    context.dataStore.edit { prefs ->
      prefs[Keys.DAILY_BONUS_CLAIMED] = claimed
    }
  }
}
