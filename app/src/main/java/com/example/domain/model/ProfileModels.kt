package com.example.domain.model

data class UserProfile(
  val id: String,
  val displayName: String,
  val vipTitle: String,
  val countryCode: String,
  val level: Int,
  val handsPlayed: Int,
  val handsWon: Int,
  val tournamentsCashed: Int,
  val biggestPotWon: Long,
  val dailyBonusClaimed: Boolean,
  val dailyBonusAmount: Long = 15_000L,
) {
  val winRatePercent: Int
    get() = if (handsPlayed == 0) 0 else ((handsWon * 100.0) / handsPlayed).toInt()
}
