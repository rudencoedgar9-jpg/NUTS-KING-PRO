package com.example.data.repository

import com.example.data.preferences.UserPreferencesStore
import com.example.domain.model.ChipCurrency
import com.example.domain.model.ClubChipTransfer
import com.example.domain.model.ClubMember
import com.example.domain.model.ClubRole
import com.example.domain.model.PokerClub
import com.example.domain.model.PokerTableSummary
import com.example.domain.model.PokerVariant
import com.example.domain.model.TableCapacity
import com.example.domain.model.TournamentItem
import com.example.domain.model.TournamentStatus
import com.example.domain.model.UserProfile
import com.example.domain.model.WalletBalance
import com.example.domain.repository.PokerPlatformRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class LocalPokerPlatformRepository(
  private val prefsStore: UserPreferencesStore,
) : PokerPlatformRepository {

  private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

  private val _wallet = MutableStateFlow(
    WalletBalance(
      regularChips = 250_000L,
      clubChips = 85_000L,
      bonusChips = 30_000L,
    ),
  )
  override val wallet: StateFlow<WalletBalance> = _wallet.asStateFlow()

  private val _tables = MutableStateFlow(initialTables())
  override val tables: StateFlow<List<PokerTableSummary>> = _tables.asStateFlow()

  private val _tournaments = MutableStateFlow(initialTournaments())
  override val tournaments: StateFlow<List<TournamentItem>> = _tournaments.asStateFlow()

  private val _clubs = MutableStateFlow(initialClubs())
  override val clubs: StateFlow<List<PokerClub>> = _clubs.asStateFlow()

  private val _profile = MutableStateFlow(
    UserProfile(
      id = "hero_01",
      displayName = "RoyalAce_Pro",
      vipTitle = "Crown Sovereign",
      countryCode = "EN",
      level = 18,
      handsPlayed = 428,
      handsWon = 114,
      tournamentsCashed = 9,
      biggestPotWon = 96_500L,
      dailyBonusClaimed = false,
    ),
  )
  override val profile: StateFlow<UserProfile> = _profile.asStateFlow()

  init {
    scope.launch {
      prefsStore.playerAliasFlow.collect { alias ->
        _profile.update { it.copy(displayName = alias) }
        _clubs.update { list ->
          list.map { club ->
            club.copy(
              ownerName = if (club.id == "club_crown") alias else club.ownerName,
              members = club.members.map { m ->
                if (m.isHero) m.copy(displayName = alias) else m
              },
            )
          }
        }
      }
    }
    scope.launch {
      prefsStore.dailyBonusClaimedFlow.collect { claimed ->
        _profile.update { it.copy(dailyBonusClaimed = claimed) }
      }
    }
  }

  override suspend fun claimDailyBonus() {
    if (_profile.value.dailyBonusClaimed) return
    val bonus = _profile.value.dailyBonusAmount
    _wallet.update { it.copy(bonusChips = it.bonusChips + bonus) }
    _profile.update { it.copy(dailyBonusClaimed = true) }
    prefsStore.setDailyBonusClaimed(true)
  }

  override suspend fun convertBonusToRegular(amount: Long) {
    val available = _wallet.value.bonusChips
    val toConvert = amount.coerceIn(0L, available)
    if (toConvert <= 0L) return
    _wallet.update {
      it.copy(
        bonusChips = it.bonusChips - toConvert,
        regularChips = it.regularChips + toConvert,
      )
    }
  }

  override suspend fun updateDisplayName(newName: String) {
    prefsStore.setPlayerAlias(newName)
  }

  override fun toggleTournamentRegistration(tournamentId: String) {
    _tournaments.update { list ->
      list.map { item ->
        if (item.id != tournamentId) {
          item
        } else if (item.isUserRegistered) {
          _wallet.update { it.copy(regularChips = it.regularChips + item.buyInChips) }
          item.copy(
            isUserRegistered = false,
            registeredCount = (item.registeredCount - 1).coerceAtLeast(0),
            prizePoolChips = (item.prizePoolChips - item.buyInChips).coerceAtLeast(0L),
          )
        } else if (_wallet.value.regularChips >= item.buyInChips) {
          _wallet.update { it.copy(regularChips = it.regularChips - item.buyInChips) }
          item.copy(
            isUserRegistered = true,
            registeredCount = item.registeredCount + 1,
            prizePoolChips = item.prizePoolChips + item.buyInChips,
          )
        } else {
          item
        }
      }
    }
  }

  override fun awardClubChips(
    clubId: String,
    memberId: String,
    amount: Long,
    note: String,
  ): Boolean {
    if (amount <= 0L) return false
    val club = _clubs.value.firstOrNull { it.id == clubId } ?: return false
    if (!club.myRole.canAwardClubChips) return false
    if (club.treasuryClubChips < amount) return false
    val targetMember = club.members.firstOrNull { it.id == memberId } ?: return false

    _clubs.update { list ->
      list.map { c ->
        if (c.id != clubId) {
          c
        } else {
          val updatedMembers = c.members.map { m ->
            if (m.id == memberId) m.copy(clubChipBalance = m.clubChipBalance + amount) else m
          }
          val transfer = ClubChipTransfer(
            id = "tx_${System.currentTimeMillis()}",
            recipientId = targetMember.id,
            recipientName = targetMember.displayName,
            amount = amount,
            awardedBy = _profile.value.displayName,
            note = note.ifBlank { "Club Owner Virtual Award" },
            timestampLabel = "Just now",
          )
          c.copy(
            treasuryClubChips = c.treasuryClubChips - amount,
            members = updatedMembers,
            recentTransfers = listOf(transfer) + c.recentTransfers,
          )
        }
      }
    }

    if (targetMember.isHero) {
      _wallet.update { it.copy(clubChips = it.clubChips + amount) }
    }
    return true
  }

  override fun switchClubDemoRole(clubId: String, role: ClubRole) {
    _clubs.update { list ->
      list.map { c ->
        if (c.id != clubId) c
        else c.copy(
          myRole = role,
          members = c.members.map { m -> if (m.isHero) m.copy(role = role) else m },
        )
      }
    }
  }

  override fun updateMemberRole(clubId: String, memberId: String, newRole: ClubRole) {
    _clubs.update { list ->
      list.map { c ->
        if (c.id != clubId || c.myRole != ClubRole.OWNER) c
        else c.copy(
          members = c.members.map { m ->
            if (m.id == memberId && !m.isHero) m.copy(role = newRole) else m
          },
        )
      }
    }
  }

  override fun debitWalletForBuyIn(currency: ChipCurrency, amount: Long): Boolean {
    if (amount <= 0L) return false
    val current = _wallet.value
    return when (currency) {
      ChipCurrency.REGULAR -> if (current.regularChips >= amount) {
        _wallet.value = current.copy(regularChips = current.regularChips - amount)
        true
      } else false
      ChipCurrency.CLUB -> if (current.clubChips >= amount) {
        _wallet.value = current.copy(clubChips = current.clubChips - amount)
        true
      } else false
      ChipCurrency.BONUS -> if (current.bonusChips >= amount) {
        _wallet.value = current.copy(bonusChips = current.bonusChips - amount)
        true
      } else false
    }
  }

  override fun creditWalletFromTable(currency: ChipCurrency, amount: Long) {
    if (amount <= 0L) return
    _wallet.update { current ->
      when (currency) {
        ChipCurrency.REGULAR -> current.copy(regularChips = current.regularChips + amount)
        ChipCurrency.CLUB -> current.copy(clubChips = current.clubChips + amount)
        ChipCurrency.BONUS -> current.copy(bonusChips = current.bonusChips + amount)
      }
    }
  }

  override fun recordHandStats(won: Boolean, potWon: Long) {
    _profile.update { current ->
      current.copy(
        handsPlayed = current.handsPlayed + 1,
        handsWon = if (won) current.handsWon + 1 else current.handsWon,
        biggestPotWon = if (won && potWon > current.biggestPotWon) potWon else current.biggestPotWon,
      )
    }
  }

  private fun initialTables(): List<PokerTableSummary> = listOf(
    PokerTableSummary(
      id = "tbl_wpt_royal_6",
      name = "WPT Royal Sovereign",
      variant = PokerVariant.TEXAS_HOLDEM,
      capacity = TableCapacity.SIX_MAX,
      seatedPlayers = 5,
      smallBlind = 100L,
      bigBlind = 200L,
      minBuyIn = 5_000L,
      maxBuyIn = 25_000L,
      currency = ChipCurrency.REGULAR,
      isFeatured = true,
    ),
    PokerTableSummary(
      id = "tbl_omaha_imperial_6",
      name = "Imperial PLO Arena",
      variant = PokerVariant.OMAHA,
      capacity = TableCapacity.SIX_MAX,
      seatedPlayers = 4,
      smallBlind = 250L,
      bigBlind = 500L,
      minBuyIn = 10_000L,
      maxBuyIn = 50_000L,
      currency = ChipCurrency.REGULAR,
      isFeatured = true,
    ),
    PokerTableSummary(
      id = "tbl_euro_7",
      name = "Vienna Velvet 7-Max",
      variant = PokerVariant.TEXAS_HOLDEM,
      capacity = TableCapacity.SEVEN_MAX,
      seatedPlayers = 6,
      smallBlind = 50L,
      bigBlind = 100L,
      minBuyIn = 2_000L,
      maxBuyIn = 10_000L,
      currency = ChipCurrency.REGULAR,
      isFeatured = false,
    ),
    PokerTableSummary(
      id = "tbl_omaha_8",
      name = "Monte Carlo Omaha 8",
      variant = PokerVariant.OMAHA,
      capacity = TableCapacity.EIGHT_MAX,
      seatedPlayers = 7,
      smallBlind = 100L,
      bigBlind = 200L,
      minBuyIn = 4_000L,
      maxBuyIn = 20_000L,
      currency = ChipCurrency.REGULAR,
      isFeatured = false,
    ),
    PokerTableSummary(
      id = "tbl_grand_9",
      name = "Grand Championship 9",
      variant = PokerVariant.TEXAS_HOLDEM,
      capacity = TableCapacity.NINE_MAX,
      seatedPlayers = 8,
      smallBlind = 500L,
      bigBlind = 1_000L,
      minBuyIn = 20_000L,
      maxBuyIn = 100_000L,
      currency = ChipCurrency.REGULAR,
      isFeatured = true,
    ),
    PokerTableSummary(
      id = "tbl_club_crown_8",
      name = "Crown Club Private",
      variant = PokerVariant.TEXAS_HOLDEM,
      capacity = TableCapacity.EIGHT_MAX,
      seatedPlayers = 6,
      smallBlind = 200L,
      bigBlind = 400L,
      minBuyIn = 8_000L,
      maxBuyIn = 40_000L,
      currency = ChipCurrency.CLUB,
      clubId = "club_crown",
      clubName = "NUTS_KING Crown Club",
      isFeatured = true,
    ),
    PokerTableSummary(
      id = "tbl_club_omaha_7",
      name = "Crown Club PLO 7",
      variant = PokerVariant.OMAHA,
      capacity = TableCapacity.SEVEN_MAX,
      seatedPlayers = 5,
      smallBlind = 150L,
      bigBlind = 300L,
      minBuyIn = 6_000L,
      maxBuyIn = 30_000L,
      currency = ChipCurrency.CLUB,
      clubId = "club_crown",
      clubName = "NUTS_KING Crown Club",
      isFeatured = false,
    ),
    PokerTableSummary(
      id = "tbl_club_berlin_9",
      name = "Berlin High Lounge 9",
      variant = PokerVariant.TEXAS_HOLDEM,
      capacity = TableCapacity.NINE_MAX,
      seatedPlayers = 7,
      smallBlind = 100L,
      bigBlind = 200L,
      minBuyIn = 5_000L,
      maxBuyIn = 25_000L,
      currency = ChipCurrency.CLUB,
      clubId = "club_berlin",
      clubName = "Berlin Aces Union",
      isFeatured = false,
    ),
  )

  private fun initialTournaments(): List<TournamentItem> = listOf(
    TournamentItem(
      id = "trn_crown_main",
      name = "NUTS_KING Crown Main Event",
      variant = PokerVariant.TEXAS_HOLDEM,
      tableCapacity = TableCapacity.NINE_MAX,
      registeredCount = 148,
      maxEntrants = 200,
      buyInChips = 10_000L,
      prizePoolChips = 1_480_000L,
      startTimeLabel = "15 min",
      blindLevelMinutes = 8,
      status = TournamentStatus.REGISTERING,
      isUserRegistered = false,
    ),
    TournamentItem(
      id = "trn_omaha_masters",
      name = "International Omaha Masters",
      variant = PokerVariant.OMAHA,
      tableCapacity = TableCapacity.SIX_MAX,
      registeredCount = 84,
      maxEntrants = 120,
      buyInChips = 5_000L,
      prizePoolChips = 420_000L,
      startTimeLabel = "Late Reg 12m",
      blindLevelMinutes = 6,
      status = TournamentStatus.LATE_REG,
      isUserRegistered = true,
    ),
    TournamentItem(
      id = "trn_danube_7",
      name = "Danube Royal 7-Max Bounty",
      variant = PokerVariant.TEXAS_HOLDEM,
      tableCapacity = TableCapacity.SEVEN_MAX,
      registeredCount = 63,
      maxEntrants = 90,
      buyInChips = 2_500L,
      prizePoolChips = 157_500L,
      startTimeLabel = "45 min",
      blindLevelMinutes = 5,
      status = TournamentStatus.REGISTERING,
      isUserRegistered = false,
    ),
    TournamentItem(
      id = "trn_sovereign_8",
      name = "Sovereign 8-Max Deepstack",
      variant = PokerVariant.TEXAS_HOLDEM,
      tableCapacity = TableCapacity.EIGHT_MAX,
      registeredCount = 96,
      maxEntrants = 96,
      buyInChips = 15_000L,
      prizePoolChips = 1_440_000L,
      startTimeLabel = "Lvl 7 • 400/800",
      blindLevelMinutes = 10,
      status = TournamentStatus.RUNNING,
      isUserRegistered = true,
    ),
  )

  private fun initialClubs(): List<PokerClub> = listOf(
    PokerClub(
      id = "club_crown",
      name = "NUTS_KING Crown Club",
      clubCode = "NK-8840",
      description = "Flagship international club with private Hold'em & Omaha tables and weekly virtual chip awards.",
      ownerName = "RoyalAce_Pro",
      treasuryClubChips = 1_250_000L,
      myRole = ClubRole.OWNER,
      members = listOf(
        ClubMember("hero_01", "RoyalAce_Pro", "EN", ClubRole.OWNER, 85_000L, 412, isHero = true),
        ClubMember("mem_de_1", "Lukas_Berlin", "DE", ClubRole.MANAGER, 64_500L, 285),
        ClubMember("mem_fr_1", "Claire_Paris", "FR", ClubRole.AGENT, 42_000L, 196, agentName = "Lukas_Berlin"),
        ClubMember("mem_ro_1", "Andrei_Cluj", "RO", ClubRole.AGENT, 38_200L, 174, agentName = "Lukas_Berlin"),
        ClubMember("mem_uk_1", "Taras_Kyiv", "UK", ClubRole.PLAYER, 29_500L, 148, agentName = "Claire_Paris"),
        ClubMember("mem_ru_1", "Dmitry_Pro", "RU", ClubRole.PLAYER, 22_000L, 112, agentName = "Andrei_Cluj"),
        ClubMember("mem_en_2", "Evelyn_LDN", "EN", ClubRole.PLAYER, 18_400L, 95, agentName = "Claire_Paris"),
      ),
      recentTransfers = listOf(
        ClubChipTransfer(
          id = "tx_1",
          recipientId = "mem_uk_1",
          recipientName = "Taras_Kyiv",
          amount = 10_000L,
          awardedBy = "RoyalAce_Pro",
          note = "Weekly Omaha leaderboard reward",
          timestampLabel = "2h ago",
        ),
        ClubChipTransfer(
          id = "tx_2",
          recipientId = "mem_de_1",
          recipientName = "Lukas_Berlin",
          amount = 25_000L,
          awardedBy = "RoyalAce_Pro",
          note = "Manager tournament allocation",
          timestampLabel = "Yesterday",
        ),
      ),
    ),
    PokerClub(
      id = "club_berlin",
      name = "Berlin Aces Union",
      clubCode = "BA-4092",
      description = "European 7-Max & 9-Max evening club league.",
      ownerName = "Maximilian_DE",
      treasuryClubChips = 640_000L,
      myRole = ClubRole.MANAGER,
      members = listOf(
        ClubMember("mem_owner_b", "Maximilian_DE", "DE", ClubRole.OWNER, 190_000L, 320),
        ClubMember("hero_01", "RoyalAce_Pro", "EN", ClubRole.MANAGER, 85_000L, 165, isHero = true),
        ClubMember("mem_fr_b", "Julien_Lyon", "FR", ClubRole.AGENT, 31_000L, 130),
        ClubMember("mem_ro_b", "Elena_Bucuresti", "RO", ClubRole.PLAYER, 19_500L, 88, agentName = "Julien_Lyon"),
      ),
      recentTransfers = listOf(
        ClubChipTransfer(
          id = "tx_b1",
          recipientId = "mem_ro_b",
          recipientName = "Elena_Bucuresti",
          amount = 5_000L,
          awardedBy = "Maximilian_DE",
          note = "Welcome club chips",
          timestampLabel = "3d ago",
        ),
      ),
    ),
  )
}
