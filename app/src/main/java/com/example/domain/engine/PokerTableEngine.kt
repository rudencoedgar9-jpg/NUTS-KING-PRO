package com.example.domain.engine

import com.example.core.util.ChipFormatter
import com.example.domain.model.PlayerActionType
import com.example.domain.model.PlayingCard
import com.example.domain.model.PokerSeatState
import com.example.domain.model.PokerTableSessionState
import com.example.domain.model.PokerTableSummary
import com.example.domain.model.PokerVariant
import com.example.domain.model.Rank
import com.example.domain.model.Street
import com.example.domain.model.Suit
import kotlin.math.max
import kotlin.math.min
import kotlin.random.Random

object PokerTableEngine {

  private data class BotTemplate(val name: String, val country: String, val colorIdx: Int)

  private val botPool = listOf(
    BotTemplate("Viktoria_DE", "DE", 1),
    BotTemplate("Henri_FR", "FR", 2),
    BotTemplate("Aleksei_RU", "RU", 3),
    BotTemplate("Olena_UK", "UK", 4),
    BotTemplate("Mihai_RO", "RO", 5),
    BotTemplate("Arthur_UK", "EN", 6),
    BotTemplate("Sofia_AT", "DE", 7),
    BotTemplate("Mateo_ES", "FR", 8),
  )

  fun createSession(
    table: PokerTableSummary,
    heroName: String,
    heroCountry: String,
    heroBuyIn: Long,
  ): PokerTableSessionState {
    val seatCount = table.capacity.seats
    val defaultStack = (table.minBuyIn + table.maxBuyIn) / 2
    val seats = (0 until seatCount).map { idx ->
      if (idx == 0) {
        PokerSeatState(
          seatIndex = 0,
          playerId = "hero",
          name = heroName,
          countryCode = heroCountry,
          avatarColorIndex = 0,
          stack = heroBuyIn,
          isHero = true,
        )
      } else {
        val bot = botPool[(idx - 1) % botPool.size]
        val botStack = (defaultStack * (0.75 + (idx % 4) * 0.15)).toLong()
          .coerceIn(table.minBuyIn, table.maxBuyIn)
        PokerSeatState(
          seatIndex = idx,
          playerId = "bot_$idx",
          name = bot.name,
          countryCode = bot.country,
          avatarColorIndex = bot.colorIdx,
          stack = botStack,
        )
      }
    }

    val initial = PokerTableSessionState(
      table = table,
      handNumber = 0,
      seats = seats,
      dealerSeatIndex = seatCount - 1,
    )
    return startNewHand(initial)
  }

  fun startNewHand(previous: PokerTableSessionState): PokerTableSessionState {
    val table = previous.table
    val seatCount = previous.seats.size
    val refreshedSeats = previous.seats.map { seat ->
      val ensuredStack = if (!seat.isHero && seat.stack < table.bigBlind * 5) {
        ((table.minBuyIn + table.maxBuyIn) / 2)
      } else {
        seat.stack
      }
      seat.copy(
        stack = ensuredStack,
        currentBet = 0L,
        totalHandContribution = 0L,
        isDealer = false,
        isSmallBlind = false,
        isBigBlind = false,
        isFolded = ensuredStack <= 0L,
        isAllIn = false,
        isActiveTurn = false,
        hasActedThisRound = false,
        lastActionLabel = null,
        holeCards = emptyList(),
        evaluatedHandTitle = null,
        isWinner = false,
        wonAmount = 0L,
      )
    }

    val activeIndices = refreshedSeats.filter { it.stack > 0L }.map { it.seatIndex }
    if (activeIndices.size < 2) {
      return previous.copy(
        seats = refreshedSeats,
        isHandComplete = true,
        showBuyInDialog = refreshedSeats.first().stack <= 0L,
      )
    }

    val newDealer = nextActiveSeat(refreshedSeats, previous.dealerSeatIndex)
    val sbSeat = nextActiveSeat(refreshedSeats, newDealer)
    val bbSeat = nextActiveSeat(refreshedSeats, sbSeat)

    val holeCount = if (table.variant == PokerVariant.OMAHA) 4 else 2
    val shuffledDeck = fullDeck().shuffled(Random(System.nanoTime())).toMutableList()

    var pot = 0L
    val dealtSeats = refreshedSeats.map { seat ->
      if (seat.isFolded) {
        seat
      } else {
        val cards = List(holeCount) { shuffledDeck.removeAt(0) }
        var stack = seat.stack
        var bet = 0L
        var isAllIn = false
        var label: String? = null
        if (seat.seatIndex == sbSeat) {
          bet = min(table.smallBlind, stack)
          stack -= bet
          pot += bet
          isAllIn = stack == 0L
          label = "SB ${ChipFormatter.formatCompact(bet)}"
        } else if (seat.seatIndex == bbSeat) {
          bet = min(table.bigBlind, stack)
          stack -= bet
          pot += bet
          isAllIn = stack == 0L
          label = "BB ${ChipFormatter.formatCompact(bet)}"
        }
        seat.copy(
          stack = stack,
          currentBet = bet,
          totalHandContribution = bet,
          isDealer = seat.seatIndex == newDealer,
          isSmallBlind = seat.seatIndex == sbSeat,
          isBigBlind = seat.seatIndex == bbSeat,
          isAllIn = isAllIn,
          lastActionLabel = label,
          holeCards = cards,
        )
      }
    }

    val firstActor = nextActionableSeat(dealtSeats, bbSeat)
    val markedSeats = dealtSeats.map {
      it.copy(isActiveTurn = it.seatIndex == firstActor)
    }

    val heroSeat = markedSeats.first { it.isHero }
    val heroHint = PokerHandEvaluator.evaluateBestHand(heroSeat.holeCards, emptyList(), table.variant).label

    val state = PokerTableSessionState(
      table = table,
      handNumber = previous.handNumber + 1,
      street = Street.PRE_FLOP,
      pot = pot,
      communityCards = emptyList(),
      seats = markedSeats,
      dealerSeatIndex = newDealer,
      currentTurnSeatIndex = firstActor,
      currentHighBet = table.bigBlind,
      minRaiseIncrement = table.bigBlind,
      isHandComplete = false,
      winningBannerText = null,
      heroBestHandLabel = heroHint,
      showBuyInDialog = heroSeat.stack <= 0L && heroSeat.isFolded,
      deck = shuffledDeck,
    )

    return if (firstActor == -1) {
      runOutBoardAndShowdown(state)
    } else {
      state
    }
  }

  fun applyPlayerAction(
    state: PokerTableSessionState,
    seatIndex: Int,
    action: PlayerActionType,
    raiseToAmount: Long = 0L,
  ): PokerTableSessionState {
    if (state.isHandComplete || state.currentTurnSeatIndex != seatIndex) return state
    val seat = state.seats.getOrNull(seatIndex) ?: return state
    if (seat.isFolded || seat.isAllIn) return state

    var newHighBet = state.currentHighBet
    var newMinRaise = state.minRaiseIncrement
    var potDelta = 0L
    var resetOthersActed = false

    val updatedSeat = when (action) {
      PlayerActionType.FOLD -> seat.copy(
        isFolded = true,
        isActiveTurn = false,
        hasActedThisRound = true,
        lastActionLabel = "Fold",
      )
      PlayerActionType.CHECK -> seat.copy(
        isActiveTurn = false,
        hasActedThisRound = true,
        lastActionLabel = "Check",
      )
      PlayerActionType.CALL -> {
        val toCall = max(0L, state.currentHighBet - seat.currentBet)
        val paid = min(toCall, seat.stack)
        potDelta = paid
        val newStack = seat.stack - paid
        val isAllIn = newStack == 0L
        seat.copy(
          stack = newStack,
          currentBet = seat.currentBet + paid,
          totalHandContribution = seat.totalHandContribution + paid,
          isAllIn = isAllIn,
          isActiveTurn = false,
          hasActedThisRound = true,
          lastActionLabel = if (isAllIn) "All-In" else "Call ${ChipFormatter.formatCompact(seat.currentBet + paid)}",
        )
      }
      PlayerActionType.BET, PlayerActionType.RAISE -> {
        val targetTotal = max(
          raiseToAmount,
          if (state.currentHighBet == 0L) state.table.bigBlind else state.currentHighBet + state.minRaiseIncrement,
        )
        val maxPossibleTotal = seat.currentBet + seat.stack
        val finalTotal = min(targetTotal, maxPossibleTotal)
        val needed = max(0L, finalTotal - seat.currentBet)
        potDelta = needed
        val newStack = seat.stack - needed
        val isAllIn = newStack == 0L
        if (finalTotal > state.currentHighBet) {
          newMinRaise = max(state.table.bigBlind, finalTotal - state.currentHighBet)
          newHighBet = finalTotal
          resetOthersActed = true
        }
        seat.copy(
          stack = newStack,
          currentBet = finalTotal,
          totalHandContribution = seat.totalHandContribution + needed,
          isAllIn = isAllIn,
          isActiveTurn = false,
          hasActedThisRound = true,
          lastActionLabel = if (isAllIn) "All-In ${ChipFormatter.formatCompact(finalTotal)}"
          else "${if (state.currentHighBet == 0L) "Bet" else "Raise"} ${ChipFormatter.formatCompact(finalTotal)}",
        )
      }
      PlayerActionType.ALL_IN -> {
        val needed = seat.stack
        val finalTotal = seat.currentBet + needed
        potDelta = needed
        if (finalTotal > state.currentHighBet) {
          newMinRaise = max(state.table.bigBlind, finalTotal - state.currentHighBet)
          newHighBet = finalTotal
          resetOthersActed = true
        }
        seat.copy(
          stack = 0L,
          currentBet = finalTotal,
          totalHandContribution = seat.totalHandContribution + needed,
          isAllIn = true,
          isActiveTurn = false,
          hasActedThisRound = true,
          lastActionLabel = "All-In ${ChipFormatter.formatCompact(finalTotal)}",
        )
      }
    }

    val updatedSeats = state.seats.map { s ->
      when {
        s.seatIndex == seatIndex -> updatedSeat
        resetOthersActed && !s.isFolded && !s.isAllIn -> s.copy(hasActedThisRound = false, isActiveTurn = false)
        else -> s.copy(isActiveTurn = false)
      }
    }

    val midState = state.copy(
      seats = updatedSeats,
      pot = state.pot + potDelta,
      currentHighBet = newHighBet,
      minRaiseIncrement = newMinRaise,
    )

    // Check if everyone else folded
    val remaining = midState.seats.filter { !it.isFolded }
    if (remaining.size == 1) {
      return awardByFold(midState, remaining.first())
    }

    // Check if betting round is complete
    val needToAct = midState.seats.filter {
      !it.isFolded && !it.isAllIn && (!it.hasActedThisRound || it.currentBet < midState.currentHighBet)
    }

    if (needToAct.isEmpty()) {
      return advanceStreet(midState)
    }

    val nextActor = nextActionableSeatNeedingAction(midState.seats, seatIndex, midState.currentHighBet)
    if (nextActor == -1) {
      return advanceStreet(midState)
    }

    val finalSeats = midState.seats.map { it.copy(isActiveTurn = it.seatIndex == nextActor) }
    return midState.copy(seats = finalSeats, currentTurnSeatIndex = nextActor)
  }

  fun computeBotDecision(state: PokerTableSessionState, seatIndex: Int): Pair<PlayerActionType, Long> {
    val seat = state.seats[seatIndex]
    val toCall = max(0L, state.currentHighBet - seat.currentBet)
    val eval = PokerHandEvaluator.evaluateBestHand(seat.holeCards, state.communityCards, state.table.variant)
    val strength = eval.category.rankWeight
    val roll = Random.nextInt(100)

    return when {
      toCall == 0L -> {
        if ((strength >= 2 && roll < 55) || (strength >= 1 && roll < 28) || roll < 10) {
          val betSize = min(
            seat.stack,
            max(state.table.bigBlind, (state.pot * 0.5).toLong() / state.table.bigBlind * state.table.bigBlind),
          )
          if (betSize >= seat.stack) {
            PlayerActionType.ALL_IN to (seat.currentBet + seat.stack)
          } else {
            PlayerActionType.BET to betSize
          }
        } else {
          PlayerActionType.CHECK to 0L
        }
      }
      toCall >= seat.stack -> {
        if (strength >= 2 || (strength == 1 && roll < 40) || roll < 8) {
          PlayerActionType.ALL_IN to (seat.currentBet + seat.stack)
        } else {
          PlayerActionType.FOLD to 0L
        }
      }
      toCall > state.table.bigBlind * 6 && strength == 0 && roll > 18 -> {
        PlayerActionType.FOLD to 0L
      }
      strength >= 3 && roll < 45 -> {
        val raiseTo = state.currentHighBet + max(state.minRaiseIncrement, state.table.bigBlind * 2)
        if (raiseTo >= seat.currentBet + seat.stack) {
          PlayerActionType.ALL_IN to (seat.currentBet + seat.stack)
        } else {
          PlayerActionType.RAISE to raiseTo
        }
      }
      strength >= 1 || toCall <= state.table.bigBlind * 2 || roll < 38 -> {
        PlayerActionType.CALL to 0L
      }
      else -> PlayerActionType.FOLD to 0L
    }
  }

  fun topUpHeroStack(state: PokerTableSessionState, addedChips: Long): PokerTableSessionState {
    val updated = state.seats.map {
      if (it.isHero) it.copy(stack = it.stack + addedChips, isFolded = if (state.isHandComplete) false else it.isFolded)
      else it
    }
    return state.copy(seats = updated, showBuyInDialog = false)
  }

  private fun advanceStreet(state: PokerTableSessionState): PokerTableSessionState {
    val resetSeats = state.seats.map {
      it.copy(
        currentBet = 0L,
        hasActedThisRound = false,
        isActiveTurn = false,
        lastActionLabel = if (it.isFolded || it.isAllIn) it.lastActionLabel else null,
      )
    }

    val deck = state.deck.toMutableList()
    val nextStreet: Street
    val newCommunity: List<PlayingCard>

    when (state.street) {
      Street.PRE_FLOP -> {
        nextStreet = Street.FLOP
        newCommunity = state.communityCards + List(3) { deck.removeAt(0) }
      }
      Street.FLOP -> {
        nextStreet = Street.TURN
        newCommunity = state.communityCards + deck.removeAt(0)
      }
      Street.TURN -> {
        nextStreet = Street.RIVER
        newCommunity = state.communityCards + deck.removeAt(0)
      }
      Street.RIVER, Street.SHOWDOWN -> {
        return resolveShowdown(state.copy(seats = resetSeats))
      }
    }

    val hero = resetSeats.first { it.isHero }
    val heroHand = if (!hero.isFolded) {
      PokerHandEvaluator.evaluateBestHand(hero.holeCards, newCommunity, state.table.variant).label
    } else {
      state.heroBestHandLabel
    }

    val actionableCount = resetSeats.count { !it.isFolded && !it.isAllIn }
    val advanced = state.copy(
      street = nextStreet,
      communityCards = newCommunity,
      seats = resetSeats,
      currentHighBet = 0L,
      minRaiseIncrement = state.table.bigBlind,
      heroBestHandLabel = heroHand,
      deck = deck,
    )

    if (actionableCount < 2) {
      return runOutBoardAndShowdown(advanced)
    }

    val firstActor = nextActionableSeat(resetSeats, state.dealerSeatIndex)
    val marked = resetSeats.map { it.copy(isActiveTurn = it.seatIndex == firstActor) }
    return advanced.copy(seats = marked, currentTurnSeatIndex = firstActor)
  }

  private fun runOutBoardAndShowdown(state: PokerTableSessionState): PokerTableSessionState {
    val deck = state.deck.toMutableList()
    val board = state.communityCards.toMutableList()
    while (board.size < 5 && deck.isNotEmpty()) {
      board.add(deck.removeAt(0))
    }
    return resolveShowdown(
      state.copy(
        communityCards = board,
        deck = deck,
        street = Street.SHOWDOWN,
      ),
    )
  }

  private fun awardByFold(state: PokerTableSessionState, winner: PokerSeatState): PokerTableSessionState {
    val finalSeats = state.seats.map {
      if (it.seatIndex == winner.seatIndex) {
        it.copy(
          stack = it.stack + state.pot,
          isActiveTurn = false,
          isWinner = true,
          wonAmount = state.pot,
        )
      } else {
        it.copy(isActiveTurn = false)
      }
    }
    return state.copy(
      seats = finalSeats,
      currentTurnSeatIndex = -1,
      isHandComplete = true,
      winningBannerText = "${winner.name} +${ChipFormatter.formatFull(state.pot)}",
    )
  }

  private fun resolveShowdown(state: PokerTableSessionState): PokerTableSessionState {
    val contenders = state.seats.filter { !it.isFolded }
    val evalMap = contenders.associate { seat ->
      seat.seatIndex to PokerHandEvaluator.evaluateBestHand(
        seat.holeCards,
        state.communityCards,
        state.table.variant,
      )
    }

    // Exact side-pot distribution across contribution levels
    val payouts = mutableMapOf<Int, Long>()
    val remainingContrib = state.seats.associate { it.seatIndex to it.totalHandContribution }.toMutableMap()
    val levels = state.seats
      .filter { !it.isFolded && it.totalHandContribution > 0L }
      .map { it.totalHandContribution }
      .distinct()
      .sorted()

    var prevLevel = 0L
    if (levels.isEmpty()) {
      // Fallback if pot came from legacy state without contributions
      val maxScore = evalMap.values.maxOfOrNull { it.score } ?: 0L
      val winners = evalMap.filterValues { it.score == maxScore }.keys
      val share = if (winners.isNotEmpty()) state.pot / winners.size else state.pot
      winners.forEach { payouts[it] = share }
    } else {
      for (level in levels) {
        val slice = level - prevLevel
        if (slice <= 0L) continue
        var subPot = 0L
        for (seat in state.seats) {
          val contrib = remainingContrib[seat.seatIndex] ?: 0L
          val taken = min(contrib, slice)
          if (taken > 0L) {
            subPot += taken
            remainingContrib[seat.seatIndex] = contrib - taken
          }
        }
        if (subPot > 0L) {
          val eligible = contenders.filter { it.totalHandContribution >= level }
          val bestScore = eligible.maxOfOrNull { evalMap[it.seatIndex]?.score ?: 0L } ?: 0L
          val subWinners = eligible.filter { (evalMap[it.seatIndex]?.score ?: 0L) == bestScore }
          if (subWinners.isNotEmpty()) {
            val share = subPot / subWinners.size
            val rem = subPot % subWinners.size
            subWinners.forEachIndexed { i, w ->
              payouts[w.seatIndex] = (payouts[w.seatIndex] ?: 0L) + share + if (i == 0) rem else 0L
            }
          }
        }
        prevLevel = level
      }
      // Return any leftover uncalled chips above max contender level
      remainingContrib.forEach { (idx, leftover) ->
        if (leftover > 0L) {
          payouts[idx] = (payouts[idx] ?: 0L) + leftover
        }
      }
    }

    val finalSeats = state.seats.map { seat ->
      val eval = evalMap[seat.seatIndex]
      val won = payouts[seat.seatIndex] ?: 0L
      seat.copy(
        stack = seat.stack + won,
        currentBet = 0L,
        isActiveTurn = false,
        evaluatedHandTitle = eval?.label,
        isWinner = won > 0L && eval != null,
        wonAmount = won,
      )
    }

    val primaryWinners = finalSeats.filter { it.isWinner }
    val winnerNames = primaryWinners.joinToString(", ") { it.name }
    val topWon = primaryWinners.maxOfOrNull { it.wonAmount } ?: 0L
    val winHand = primaryWinners.firstOrNull()?.evaluatedHandTitle.orEmpty()
    val heroSeat = finalSeats.first { it.isHero }

    return state.copy(
      street = Street.SHOWDOWN,
      seats = finalSeats,
      currentTurnSeatIndex = -1,
      isHandComplete = true,
      heroBestHandLabel = evalMap[heroSeat.seatIndex]?.label ?: state.heroBestHandLabel,
      winningBannerText = "$winnerNames • $winHand (+${ChipFormatter.formatFull(topWon)})",
    )
  }

  private fun nextActiveSeat(seats: List<PokerSeatState>, afterSeat: Int): Int {
    val n = seats.size
    for (offset in 1..n) {
      val idx = (afterSeat + offset) % n
      if (!seats[idx].isFolded && seats[idx].stack > 0L) return idx
    }
    return -1
  }

  private fun nextActionableSeat(seats: List<PokerSeatState>, afterSeat: Int): Int {
    val n = seats.size
    for (offset in 1..n) {
      val idx = (afterSeat + offset) % n
      if (!seats[idx].isFolded && !seats[idx].isAllIn) return idx
    }
    return -1
  }

  private fun nextActionableSeatNeedingAction(
    seats: List<PokerSeatState>,
    afterSeat: Int,
    highBet: Long,
  ): Int {
    val n = seats.size
    for (offset in 1..n) {
      val idx = (afterSeat + offset) % n
      val s = seats[idx]
      if (!s.isFolded && !s.isAllIn && (!s.hasActedThisRound || s.currentBet < highBet)) {
        return idx
      }
    }
    return -1
  }

  private fun fullDeck(): List<PlayingCard> = buildList(52) {
    for (suit in Suit.entries) {
      for (rank in Rank.entries) {
        add(PlayingCard(rank, suit))
      }
    }
  }
}
