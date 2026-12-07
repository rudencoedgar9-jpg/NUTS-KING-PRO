package com.example.domain.model

enum class PokerVariant {
  TEXAS_HOLDEM,
  OMAHA,
}

enum class TableCapacity(val seats: Int) {
  SIX_MAX(6),
  SEVEN_MAX(7),
  EIGHT_MAX(8),
  NINE_MAX(9),
}

enum class ChipCurrency {
  REGULAR,
  CLUB,
  BONUS,
}

data class WalletBalance(
  val regularChips: Long,
  val clubChips: Long,
  val bonusChips: Long,
) {
  val totalChips: Long
    get() = regularChips + clubChips + bonusChips
}

data class PokerTableSummary(
  val id: String,
  val name: String,
  val variant: PokerVariant,
  val capacity: TableCapacity,
  val seatedPlayers: Int,
  val smallBlind: Long,
  val bigBlind: Long,
  val minBuyIn: Long,
  val maxBuyIn: Long,
  val currency: ChipCurrency,
  val clubId: String? = null,
  val clubName: String? = null,
  val isFeatured: Boolean = false,
)

enum class TournamentStatus {
  REGISTERING,
  LATE_REG,
  RUNNING,
}

data class TournamentItem(
  val id: String,
  val name: String,
  val variant: PokerVariant,
  val tableCapacity: TableCapacity,
  val registeredCount: Int,
  val maxEntrants: Int,
  val buyInChips: Long,
  val prizePoolChips: Long,
  val startTimeLabel: String,
  val blindLevelMinutes: Int,
  val status: TournamentStatus,
  val isUserRegistered: Boolean = false,
)

enum class Suit(val symbol: String, val isRed: Boolean) {
  SPADES("♠", false),
  HEARTS("♥", true),
  DIAMONDS("♦", true),
  CLUBS("♣", false),
}

enum class Rank(val value: Int, val label: String) {
  TWO(2, "2"),
  THREE(3, "3"),
  FOUR(4, "4"),
  FIVE(5, "5"),
  SIX(6, "6"),
  SEVEN(7, "7"),
  EIGHT(8, "8"),
  NINE(9, "9"),
  TEN(10, "10"),
  JACK(11, "J"),
  QUEEN(12, "Q"),
  KING(13, "K"),
  ACE(14, "A"),
}

data class PlayingCard(
  val rank: Rank,
  val suit: Suit,
)

enum class Street {
  PRE_FLOP,
  FLOP,
  TURN,
  RIVER,
  SHOWDOWN,
}

enum class PlayerActionType {
  FOLD,
  CHECK,
  CALL,
  BET,
  RAISE,
  ALL_IN,
}

data class PokerSeatState(
  val seatIndex: Int,
  val playerId: String,
  val name: String,
  val countryCode: String,
  val avatarColorIndex: Int,
  val stack: Long,
  val currentBet: Long = 0L,
  val totalHandContribution: Long = 0L,
  val isHero: Boolean = false,
  val isDealer: Boolean = false,
  val isSmallBlind: Boolean = false,
  val isBigBlind: Boolean = false,
  val isFolded: Boolean = false,
  val isAllIn: Boolean = false,
  val isActiveTurn: Boolean = false,
  val hasActedThisRound: Boolean = false,
  val lastActionLabel: String? = null,
  val holeCards: List<PlayingCard> = emptyList(),
  val evaluatedHandTitle: String? = null,
  val isWinner: Boolean = false,
  val wonAmount: Long = 0L,
)

data class PokerTableSessionState(
  val table: PokerTableSummary,
  val handNumber: Int = 1,
  val street: Street = Street.PRE_FLOP,
  val pot: Long = 0L,
  val communityCards: List<PlayingCard> = emptyList(),
  val seats: List<PokerSeatState> = emptyList(),
  val dealerSeatIndex: Int = 0,
  val currentTurnSeatIndex: Int = -1,
  val currentHighBet: Long = 0L,
  val minRaiseIncrement: Long = 0L,
  val isHandComplete: Boolean = false,
  val winningBannerText: String? = null,
  val heroBestHandLabel: String? = null,
  val showBuyInDialog: Boolean = false,
  val deck: List<PlayingCard> = emptyList(),
)
