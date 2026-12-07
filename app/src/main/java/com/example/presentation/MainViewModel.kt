package com.example.presentation

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.core.i18n.AppLanguage
import com.example.data.preferences.UserPreferencesStore
import com.example.data.repository.LocalPokerPlatformRepository
import com.example.domain.engine.PokerTableEngine
import com.example.domain.model.ClubRole
import com.example.domain.model.PlayerActionType
import com.example.domain.model.PokerClub
import com.example.domain.model.PokerTableSessionState
import com.example.domain.model.PokerTableSummary
import com.example.domain.model.PokerVariant
import com.example.domain.model.TableCapacity
import com.example.domain.model.TournamentItem
import com.example.domain.model.UserProfile
import com.example.domain.model.WalletBalance
import com.example.domain.repository.PokerPlatformRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class MainViewModel(application: Application) : AndroidViewModel(application) {

  private val prefsStore = UserPreferencesStore(application)
  private val repository: PokerPlatformRepository = LocalPokerPlatformRepository(prefsStore)

  val language: StateFlow<AppLanguage> = prefsStore.languageFlow.stateIn(
    scope = viewModelScope,
    started = SharingStarted.Eagerly,
    initialValue = AppLanguage.EN,
  )

  val wallet: StateFlow<WalletBalance> = repository.wallet
  val tables: StateFlow<List<PokerTableSummary>> = repository.tables
  val tournaments: StateFlow<List<TournamentItem>> = repository.tournaments
  val clubs: StateFlow<List<PokerClub>> = repository.clubs
  val profile: StateFlow<UserProfile> = repository.profile

  private val _selectedVariantFilter = MutableStateFlow<PokerVariant?>(null)
  val selectedVariantFilter: StateFlow<PokerVariant?> = _selectedVariantFilter.asStateFlow()

  private val _selectedCapacityFilter = MutableStateFlow<TableCapacity?>(null)
  val selectedCapacityFilter: StateFlow<TableCapacity?> = _selectedCapacityFilter.asStateFlow()

  private val _selectedClubId = MutableStateFlow("club_crown")
  val selectedClubId: StateFlow<String> = _selectedClubId.asStateFlow()

  private val _clubFeedbackMessage = MutableStateFlow<String?>(null)
  val clubFeedbackMessage: StateFlow<String?> = _clubFeedbackMessage.asStateFlow()

  private val _activeTableSession = MutableStateFlow<PokerTableSessionState?>(null)
  val activeTableSession: StateFlow<PokerTableSessionState?> = _activeTableSession.asStateFlow()

  private var botTurnJob: Job? = null

  fun setLanguage(lang: AppLanguage) {
    viewModelScope.launch {
      prefsStore.setLanguage(lang)
    }
  }

  fun setVariantFilter(variant: PokerVariant?) {
    _selectedVariantFilter.value = variant
  }

  fun setCapacityFilter(capacity: TableCapacity?) {
    _selectedCapacityFilter.value = capacity
  }

  fun resetCashFilters() {
    _selectedVariantFilter.value = null
    _selectedCapacityFilter.value = null
  }

  fun selectClub(clubId: String) {
    _selectedClubId.value = clubId
  }

  fun claimDailyBonus() {
    viewModelScope.launch {
      repository.claimDailyBonus()
    }
  }

  fun convertBonusToRegular(amount: Long) {
    viewModelScope.launch {
      repository.convertBonusToRegular(amount)
    }
  }

  fun updateDisplayName(name: String) {
    viewModelScope.launch {
      repository.updateDisplayName(name)
    }
  }

  fun toggleTournamentRegistration(tournamentId: String) {
    repository.toggleTournamentRegistration(tournamentId)
  }

  fun awardClubChips(
    clubId: String,
    memberId: String,
    amount: Long,
    note: String,
    successMsg: String,
    failMsg: String,
  ) {
    val ok = repository.awardClubChips(clubId, memberId, amount, note)
    _clubFeedbackMessage.value = if (ok) successMsg else failMsg
  }

  fun clearClubFeedback() {
    _clubFeedbackMessage.value = null
  }

  fun switchClubDemoRole(clubId: String, role: ClubRole) {
    repository.switchClubDemoRole(clubId, role)
  }

  fun updateMemberRole(clubId: String, memberId: String, newRole: ClubRole) {
    repository.updateMemberRole(clubId, memberId, newRole)
  }

  fun openTable(table: PokerTableSummary) {
    botTurnJob?.cancel()
    val defaultBuyIn = ((table.minBuyIn + table.maxBuyIn) / 2)
    val available = when (table.currency) {
      com.example.domain.model.ChipCurrency.REGULAR -> wallet.value.regularChips
      com.example.domain.model.ChipCurrency.CLUB -> wallet.value.clubChips
      com.example.domain.model.ChipCurrency.BONUS -> wallet.value.bonusChips
    }
    val actualBuyIn = defaultBuyIn.coerceAtMost(available.coerceAtLeast(table.minBuyIn))
    val debited = repository.debitWalletForBuyIn(table.currency, actualBuyIn)
    val startingStack = if (debited) actualBuyIn else table.minBuyIn

    val session = PokerTableEngine.createSession(
      table = table,
      heroName = profile.value.displayName,
      heroCountry = language.value.shortCode,
      heroBuyIn = startingStack,
    )
    _activeTableSession.value = session
    scheduleBotTurnIfNeeded()
  }

  fun openTournamentTable(tournament: TournamentItem) {
    val table = PokerTableSummary(
      id = "tbl_${tournament.id}",
      name = tournament.name,
      variant = tournament.variant,
      capacity = tournament.tableCapacity,
      seatedPlayers = tournament.tableCapacity.seats,
      smallBlind = 100L,
      bigBlind = 200L,
      minBuyIn = 10_000L,
      maxBuyIn = 20_000L,
      currency = com.example.domain.model.ChipCurrency.REGULAR,
    )
    botTurnJob?.cancel()
    val session = PokerTableEngine.createSession(
      table = table,
      heroName = profile.value.displayName,
      heroCountry = language.value.shortCode,
      heroBuyIn = 15_000L,
    )
    _activeTableSession.value = session
    scheduleBotTurnIfNeeded()
  }

  fun leaveTable() {
    botTurnJob?.cancel()
    val current = _activeTableSession.value
    if (current != null) {
      val heroStack = current.seats.firstOrNull { it.isHero }?.stack ?: 0L
      if (heroStack > 0L) {
        repository.creditWalletFromTable(current.table.currency, heroStack)
      }
    }
    _activeTableSession.value = null
  }

  fun performHeroAction(action: PlayerActionType, raiseToAmount: Long = 0L) {
    val current = _activeTableSession.value ?: return
    if (current.currentTurnSeatIndex != 0 || current.isHandComplete) return
    val next = PokerTableEngine.applyPlayerAction(current, 0, action, raiseToAmount)
    handleSessionUpdate(next)
  }

  fun dealNextHand() {
    botTurnJob?.cancel()
    val current = _activeTableSession.value ?: return
    val hero = current.seats.firstOrNull { it.isHero }
    if (hero != null && hero.stack < current.table.bigBlind) {
      _activeTableSession.value = current.copy(showBuyInDialog = true)
      return
    }
    val next = PokerTableEngine.startNewHand(current)
    handleSessionUpdate(next)
  }

  fun showBuyInModal(show: Boolean) {
    val current = _activeTableSession.value ?: return
    _activeTableSession.value = current.copy(showBuyInDialog = show)
  }

  fun topUpHeroStack(amount: Long) {
    val current = _activeTableSession.value ?: return
    val debited = repository.debitWalletForBuyIn(current.table.currency, amount)
    if (!debited) {
      _activeTableSession.value = current.copy(showBuyInDialog = false)
      return
    }
    val updated = PokerTableEngine.topUpHeroStack(current, amount)
    _activeTableSession.value = updated
    if (updated.isHandComplete) {
      val next = PokerTableEngine.startNewHand(updated)
      handleSessionUpdate(next)
    }
  }

  private fun handleSessionUpdate(next: PokerTableSessionState) {
    _activeTableSession.value = next
    if (next.isHandComplete) {
      val hero = next.seats.firstOrNull { it.isHero }
      if (hero != null) {
        repository.recordHandStats(hero.isWinner, hero.wonAmount)
      }
    } else {
      scheduleBotTurnIfNeeded()
    }
  }

  private fun scheduleBotTurnIfNeeded() {
    botTurnJob?.cancel()
    val current = _activeTableSession.value ?: return
    val turnSeat = current.currentTurnSeatIndex
    if (current.isHandComplete || turnSeat <= 0) return

    val heroInactive = current.seats.firstOrNull { it.isHero }?.let { it.isFolded || it.isAllIn } ?: false
    val pacingMs = if (heroInactive) 320L else 650L

    botTurnJob = viewModelScope.launch {
      delay(pacingMs)
      val latest = _activeTableSession.value ?: return@launch
      if (latest.isHandComplete || latest.currentTurnSeatIndex != turnSeat) return@launch
      val (action, amount) = PokerTableEngine.computeBotDecision(latest, turnSeat)
      val next = PokerTableEngine.applyPlayerAction(latest, turnSeat, action, amount)
      handleSessionUpdate(next)
    }
  }
}
