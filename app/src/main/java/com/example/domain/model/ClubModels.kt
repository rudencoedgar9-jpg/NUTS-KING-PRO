package com.example.domain.model

enum class ClubRole(val hierarchyRank: Int) {
  OWNER(4),
  MANAGER(3),
  AGENT(2),
  PLAYER(1);

  val canAwardClubChips: Boolean
    get() = this == OWNER
}

data class ClubMember(
  val id: String,
  val displayName: String,
  val countryCode: String,
  val role: ClubRole,
  val clubChipBalance: Long,
  val weeklyHands: Int,
  val agentName: String? = null,
  val isHero: Boolean = false,
)

data class ClubChipTransfer(
  val id: String,
  val recipientId: String,
  val recipientName: String,
  val amount: Long,
  val awardedBy: String,
  val note: String,
  val timestampLabel: String,
)

data class PokerClub(
  val id: String,
  val name: String,
  val clubCode: String,
  val description: String,
  val ownerName: String,
  val treasuryClubChips: Long,
  val myRole: ClubRole,
  val members: List<ClubMember>,
  val recentTransfers: List<ClubChipTransfer>,
)
