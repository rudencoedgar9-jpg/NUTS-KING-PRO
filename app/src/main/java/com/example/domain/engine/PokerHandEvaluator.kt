package com.example.domain.engine

import com.example.domain.model.PlayingCard
import com.example.domain.model.PokerVariant

enum class HandCategory(val rankWeight: Int, val displayName: String) {
  HIGH_CARD(0, "High Card"),
  ONE_PAIR(1, "One Pair"),
  TWO_PAIR(2, "Two Pair"),
  THREE_OF_A_KIND(3, "Three of a Kind"),
  STRAIGHT(4, "Straight"),
  FLUSH(5, "Flush"),
  FULL_HOUSE(6, "Full House"),
  FOUR_OF_A_KIND(7, "Four of a Kind"),
  STRAIGHT_FLUSH(8, "Straight Flush"),
  ROYAL_FLUSH(9, "Royal Flush"),
}

data class EvaluatedHand(
  val category: HandCategory,
  val score: Long,
  val label: String,
) : Comparable<EvaluatedHand> {
  override fun compareTo(other: EvaluatedHand): Int = score.compareTo(other.score)
}

object PokerHandEvaluator {

  fun evaluateBestHand(
    holeCards: List<PlayingCard>,
    communityCards: List<PlayingCard>,
    variant: PokerVariant,
  ): EvaluatedHand {
    if (holeCards.isEmpty()) {
      return EvaluatedHand(HandCategory.HIGH_CARD, 0L, "High Card")
    }

    if (communityCards.size < 3) {
      return evaluatePreFlopHint(holeCards)
    }

    return when (variant) {
      PokerVariant.TEXAS_HOLDEM -> {
        val allCards = holeCards + communityCards
        val combos = combinations(allCards, 5)
        combos.map { evaluateFiveCards(it) }.maxOrNull() ?: evaluatePreFlopHint(holeCards)
      }
      PokerVariant.OMAHA -> {
        if (holeCards.size < 2 || communityCards.size < 3) {
          evaluatePreFlopHint(holeCards)
        } else {
          val holePairs = combinations(holeCards, 2)
          val boardTriples = combinations(communityCards, 3)
          var best: EvaluatedHand? = null
          for (hp in holePairs) {
            for (bt in boardTriples) {
              val candidate = evaluateFiveCards(hp + bt)
              if (best == null || candidate > best) {
                best = candidate
              }
            }
          }
          best ?: evaluatePreFlopHint(holeCards)
        }
      }
    }
  }

  private fun evaluatePreFlopHint(holeCards: List<PlayingCard>): EvaluatedHand {
    val ranks = holeCards.map { it.rank.value }.sortedDescending()
    val counts = ranks.groupingBy { it }.eachCount()
    val maxGroup = counts.maxByOrNull { it.value }
    return if (maxGroup != null && maxGroup.value >= 2) {
      val rLabel = holeCards.first { it.rank.value == maxGroup.key }.rank.label
      EvaluatedHand(
        category = HandCategory.ONE_PAIR,
        score = encodeScore(HandCategory.ONE_PAIR.rankWeight, listOf(maxGroup.key)),
        label = "Pocket $rLabel$rLabel",
      )
    } else {
      val top = ranks.firstOrNull() ?: 2
      val topLabel = holeCards.firstOrNull { it.rank.value == top }?.rank?.label ?: "A"
      EvaluatedHand(
        category = HandCategory.HIGH_CARD,
        score = encodeScore(HandCategory.HIGH_CARD.rankWeight, ranks.take(5)),
        label = "$topLabel High",
      )
    }
  }

  fun evaluateFiveCards(cards: List<PlayingCard>): EvaluatedHand {
    require(cards.size == 5)
    val sorted = cards.sortedByDescending { it.rank.value }
    val values = sorted.map { it.rank.value }
    val isFlush = sorted.all { it.suit == sorted[0].suit }
    val straightHigh = detectStraightHigh(values)

    if (isFlush && straightHigh != null) {
      val category = if (straightHigh == 14) HandCategory.ROYAL_FLUSH else HandCategory.STRAIGHT_FLUSH
      return EvaluatedHand(
        category = category,
        score = encodeScore(category.rankWeight, listOf(straightHigh)),
        label = category.displayName,
      )
    }

    val grouped = values.groupingBy { it }.eachCount()
      .entries
      .sortedWith(compareByDescending<Map.Entry<Int, Int>> { it.value }.thenByDescending { it.key })

    val counts = grouped.map { it.value }
    val orderedRanks = grouped.map { it.key }

    return when {
      counts == listOf(4, 1) -> EvaluatedHand(
        HandCategory.FOUR_OF_A_KIND,
        encodeScore(HandCategory.FOUR_OF_A_KIND.rankWeight, orderedRanks),
        HandCategory.FOUR_OF_A_KIND.displayName,
      )
      counts == listOf(3, 2) -> EvaluatedHand(
        HandCategory.FULL_HOUSE,
        encodeScore(HandCategory.FULL_HOUSE.rankWeight, orderedRanks),
        HandCategory.FULL_HOUSE.displayName,
      )
      isFlush -> EvaluatedHand(
        HandCategory.FLUSH,
        encodeScore(HandCategory.FLUSH.rankWeight, values),
        HandCategory.FLUSH.displayName,
      )
      straightHigh != null -> EvaluatedHand(
        HandCategory.STRAIGHT,
        encodeScore(HandCategory.STRAIGHT.rankWeight, listOf(straightHigh)),
        HandCategory.STRAIGHT.displayName,
      )
      counts == listOf(3, 1, 1) -> EvaluatedHand(
        HandCategory.THREE_OF_A_KIND,
        encodeScore(HandCategory.THREE_OF_A_KIND.rankWeight, orderedRanks),
        HandCategory.THREE_OF_A_KIND.displayName,
      )
      counts == listOf(2, 2, 1) -> EvaluatedHand(
        HandCategory.TWO_PAIR,
        encodeScore(HandCategory.TWO_PAIR.rankWeight, orderedRanks),
        HandCategory.TWO_PAIR.displayName,
      )
      counts == listOf(2, 1, 1, 1) -> EvaluatedHand(
        HandCategory.ONE_PAIR,
        encodeScore(HandCategory.ONE_PAIR.rankWeight, orderedRanks),
        HandCategory.ONE_PAIR.displayName,
      )
      else -> EvaluatedHand(
        HandCategory.HIGH_CARD,
        encodeScore(HandCategory.HIGH_CARD.rankWeight, values),
        HandCategory.HIGH_CARD.displayName,
      )
    }
  }

  private fun detectStraightHigh(sortedDescValues: List<Int>): Int? {
    val distinct = sortedDescValues.distinct()
    if (distinct.size != 5) return null
    if (distinct[0] - distinct[4] == 4) return distinct[0]
    // Wheel: A-5-4-3-2
    if (distinct == listOf(14, 5, 4, 3, 2)) return 5
    return null
  }

  private fun encodeScore(categoryRank: Int, kickers: List<Int>): Long {
    var score = categoryRank.toLong()
    for (i in 0 until 5) {
      val kicker = kickers.getOrElse(i) { 0 }
      score = (score shl 4) or kicker.toLong()
    }
    return score
  }

  private fun <T> combinations(items: List<T>, k: Int): List<List<T>> {
    val result = mutableListOf<List<T>>()
    fun backtrack(start: Int, current: MutableList<T>) {
      if (current.size == k) {
        result.add(current.toList())
        return
      }
      for (i in start until items.size) {
        current.add(items[i])
        backtrack(i + 1, current)
        current.removeAt(current.lastIndex)
      }
    }
    backtrack(0, mutableListOf())
    return result
  }
}
