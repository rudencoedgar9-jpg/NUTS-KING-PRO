package com.example

import com.example.core.i18n.AppLanguage
import com.example.core.i18n.stringsFor
import com.example.domain.engine.HandCategory
import com.example.domain.engine.PokerHandEvaluator
import com.example.domain.engine.PokerTableEngine
import com.example.domain.model.ChipCurrency
import com.example.domain.model.PlayerActionType
import com.example.domain.model.PlayingCard
import com.example.domain.model.PokerTableSummary
import com.example.domain.model.PokerVariant
import com.example.domain.model.Rank
import com.example.domain.model.Street
import com.example.domain.model.Suit
import com.example.domain.model.TableCapacity
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {

  @Test
  fun holdem_evaluates_royal_flush() {
    val hole = listOf(
      PlayingCard(Rank.ACE, Suit.SPADES),
      PlayingCard(Rank.KING, Suit.SPADES),
    )
    val board = listOf(
      PlayingCard(Rank.QUEEN, Suit.SPADES),
      PlayingCard(Rank.JACK, Suit.SPADES),
      PlayingCard(Rank.TEN, Suit.SPADES),
      PlayingCard(Rank.TWO, Suit.HEARTS),
      PlayingCard(Rank.SEVEN, Suit.CLUBS),
    )
    val eval = PokerHandEvaluator.evaluateBestHand(hole, board, PokerVariant.TEXAS_HOLDEM)
    assertEquals(HandCategory.ROYAL_FLUSH, eval.category)
  }

  @Test
  fun omaha_enforces_exact_two_hole_and_three_board_cards() {
    val hole = listOf(
      PlayingCard(Rank.ACE, Suit.SPADES),
      PlayingCard(Rank.KING, Suit.SPADES),
      PlayingCard(Rank.QUEEN, Suit.SPADES),
      PlayingCard(Rank.JACK, Suit.SPADES),
    )
    val board = listOf(
      PlayingCard(Rank.NINE, Suit.SPADES),
      PlayingCard(Rank.NINE, Suit.HEARTS),
      PlayingCard(Rank.FOUR, Suit.DIAMONDS),
      PlayingCard(Rank.THREE, Suit.CLUBS),
      PlayingCard(Rank.TWO, Suit.HEARTS),
    )
    val eval = PokerHandEvaluator.evaluateBestHand(hole, board, PokerVariant.OMAHA)
    assertTrue(eval.category != HandCategory.FLUSH)
    assertEquals(HandCategory.ONE_PAIR, eval.category)
  }

  @Test
  fun six_player_holdem_complete_hand_all_streets_and_chip_conservation() {
    val table = PokerTableSummary(
      id = "holdem_6_test",
      name = "WPT Royal Sovereign",
      variant = PokerVariant.TEXAS_HOLDEM,
      capacity = TableCapacity.SIX_MAX,
      seatedPlayers = 6,
      smallBlind = 100L,
      bigBlind = 200L,
      minBuyIn = 5_000L,
      maxBuyIn = 25_000L,
      currency = ChipCurrency.REGULAR,
    )
    var session = PokerTableEngine.createSession(table, "RoyalAce_Pro", "EN", 15_000L)
    assertEquals(6, session.seats.size)
    assertEquals(Street.PRE_FLOP, session.street)
    assertEquals(300L, session.pot)
    assertEquals(1, session.seats.count { it.isDealer })
    assertEquals(1, session.seats.count { it.isSmallBlind })
    assertEquals(1, session.seats.count { it.isBigBlind })
    session.seats.forEach { seat ->
      assertEquals(2, seat.holeCards.size)
    }

    val initialTotalChips = session.seats.sumOf { it.stack } + session.pot
    var sawFlop = false
    var sawTurn = false
    var sawRiver = false

    // Drive a complete hand through Flop, Turn, River, and Showdown
    // First seat acts with Raise, second calls, third folds, remaining call/check
    var step = 0
    while (!session.isHandComplete && step < 120) {
      val actorIdx = session.currentTurnSeatIndex
      assertTrue(actorIdx in 0 until 6)
      val seat = session.seats[actorIdx]
      val toCall = (session.currentHighBet - seat.currentBet).coerceAtLeast(0L)

      session = when {
        session.street == Street.PRE_FLOP && step == 0 -> {
          PokerTableEngine.applyPlayerAction(session, actorIdx, PlayerActionType.RAISE, 600L)
        }
        session.street == Street.PRE_FLOP && step == 1 -> {
          PokerTableEngine.applyPlayerAction(session, actorIdx, PlayerActionType.FOLD)
        }
        session.street == Street.FLOP && toCall == 0L && seat.currentBet == 0L && step % 5 == 0 -> {
          PokerTableEngine.applyPlayerAction(session, actorIdx, PlayerActionType.BET, 400L)
        }
        toCall == 0L -> {
          PokerTableEngine.applyPlayerAction(session, actorIdx, PlayerActionType.CHECK)
        }
        else -> {
          PokerTableEngine.applyPlayerAction(session, actorIdx, PlayerActionType.CALL)
        }
      }

      if (session.street == Street.FLOP) {
        sawFlop = true
        assertEquals(3, session.communityCards.size)
      } else if (session.street == Street.TURN) {
        sawTurn = true
        assertEquals(4, session.communityCards.size)
      } else if (session.street == Street.RIVER) {
        sawRiver = true
        assertEquals(5, session.communityCards.size)
      }
      step++
    }

    assertTrue(session.isHandComplete)
    assertTrue(sawFlop && sawTurn && sawRiver)
    assertEquals(5, session.communityCards.size)
    assertTrue(session.seats.any { it.isWinner && it.wonAmount > 0L })

    // Verify 100% chip conservation after pot payout
    val finalTotalChips = session.seats.sumOf { it.stack }
    assertEquals(initialTotalChips, finalTotalChips)
  }

  @Test
  fun table_engine_supports_6_7_8_9_seats_for_holdem_and_omaha() {
    TableCapacity.entries.forEach { capacity ->
      val table = PokerTableSummary(
        id = "test_${capacity.seats}",
        name = "Test ${capacity.seats}",
        variant = PokerVariant.OMAHA,
        capacity = capacity,
        seatedPlayers = capacity.seats,
        smallBlind = 100L,
        bigBlind = 200L,
        minBuyIn = 5_000L,
        maxBuyIn = 20_000L,
        currency = ChipCurrency.REGULAR,
      )
      val session = PokerTableEngine.createSession(table, "Hero", "EN", 10_000L)
      assertEquals(capacity.seats, session.seats.size)
      assertEquals(4, session.seats.first().holeCards.size)
    }
  }

  @Test
  fun all_six_languages_have_non_empty_strings() {
    assertEquals(6, AppLanguage.entries.size)
    AppLanguage.entries.forEach { lang ->
      val s = stringsFor(lang)
      assertEquals("NUTS_KING PRO", s.brandTitle)
      assertTrue(s.awardClubChips.isNotBlank())
    }
  }
}
