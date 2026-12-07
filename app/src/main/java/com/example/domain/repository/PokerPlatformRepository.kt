package com.example.domain.repository

import com.example.domain.model.ChipCurrency
import com.example.domain.model.ClubRole
import com.example.domain.model.PokerClub
import com.example.domain.model.PokerTableSummary
import com.example.domain.model.TournamentItem
import com.example.domain.model.UserProfile
import com.example.domain.model.WalletBalance
import kotlinx.coroutines.flow.StateFlow

/**
 * Clean repository contract for NUTS_KING PRO.
 * Currently backed by [com.example.data.repository.LocalPokerPlatformRepository] for local demo play,
 * and structured for seamless future replacement with a remote multiplayer WebSocket/API implementation.
 */
interface PokerPlatformRepository {
  val wallet: StateFlow<WalletBalance>
  val tables: StateFlow<List<PokerTableSummary>>
  val tournaments: StateFlow<List<TournamentItem>>
  val clubs: StateFlow<List<PokerClub>>
  val profile: StateFlow<UserProfile>

  suspend fun claimDailyBonus()
  suspend fun convertBonusToRegular(amount: Long)
  suspend fun updateDisplayName(newName: String)
  fun toggleTournamentRegistration(tournamentId: String)
  fun awardClubChips(clubId: String, memberId: String, amount: Long, note: String): Boolean
  fun switchClubDemoRole(clubId: String, role: ClubRole)
  fun updateMemberRole(clubId: String, memberId: String, newRole: ClubRole)
  fun debitWalletForBuyIn(currency: ChipCurrency, amount: Long): Boolean
  fun creditWalletFromTable(currency: ChipCurrency, amount: Long)
  fun recordHandStats(won: Boolean, potWon: Long)
}
