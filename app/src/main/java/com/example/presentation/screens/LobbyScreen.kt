package com.example.presentation.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.Casino
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Stars
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.core.i18n.LocalStrings
import com.example.core.util.ChipFormatter
import com.example.domain.model.PokerTableSummary
import com.example.domain.model.PokerVariant
import com.example.domain.model.TableCapacity
import com.example.domain.model.UserProfile
import com.example.domain.model.WalletBalance
import com.example.presentation.components.NutsKingWordmark
import com.example.presentation.components.PokerTableCard
import com.example.ui.theme.BonusChipCyan
import com.example.ui.theme.BorderNavy
import com.example.ui.theme.ClubChipViolet
import com.example.ui.theme.DeepNavyCard
import com.example.ui.theme.ElevatedNavy
import com.example.ui.theme.EmeraldAction
import com.example.ui.theme.GoldBright
import com.example.ui.theme.GoldBronze
import com.example.ui.theme.GoldContainer
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.MidnightNavy
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.RegularChipGold
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun LobbyScreen(
  wallet: WalletBalance,
  profile: UserProfile,
  tables: List<PokerTableSummary>,
  isWideScreen: Boolean,
  onClaimDailyBonus: () -> Unit,
  onOpenTable: (PokerTableSummary) -> Unit,
  onNavigateToCashGame: () -> Unit,
  onNavigateToTournaments: () -> Unit,
  onNavigateToClubs: () -> Unit,
  onNavigateToProfile: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val strings = LocalStrings.current
  val featuredTables = tables.filter { it.isFeatured }.ifEmpty { tables.take(4) }

  Box(
    modifier = modifier
      .fillMaxSize()
      .background(
        Brush.verticalGradient(
          colors = listOf(MidnightNavy, ObsidianBlack),
        ),
      ),
    contentAlignment = Alignment.TopCenter,
  ) {
    LazyColumn(
      modifier = Modifier
        .fillMaxSize()
        .widthIn(max = 960.dp),
      contentPadding = PaddingValues(16.dp),
      verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
      // Hero Banner with NUTS_KING PRO Logo
      item {
        Surface(
          modifier = Modifier.fillMaxWidth(),
          shape = RoundedCornerShape(22.dp),
          border = BorderStroke(1.2.dp, Brush.linearGradient(listOf(GoldBright, GoldBronze))),
          color = DeepNavyCard,
        ) {
          Column(
            modifier = Modifier
              .fillMaxWidth()
              .background(
                Brush.linearGradient(
                  colors = listOf(
                    ElevatedNavy,
                    DeepNavyCard,
                    ObsidianBlack,
                  ),
                ),
              )
              .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
          ) {
            NutsKingWordmark(showSubtitle = true)

            // Virtual Chips Only Safety Badge
            Surface(
              color = EmeraldAction.copy(alpha = 0.14f),
              shape = RoundedCornerShape(8.dp),
              border = BorderStroke(1.dp, EmeraldAction.copy(alpha = 0.4f)),
            ) {
              Row(
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
              ) {
                Icon(
                  imageVector = Icons.Default.Shield,
                  contentDescription = null,
                  tint = EmeraldAction,
                  modifier = Modifier.size(15.dp),
                )
                Text(
                  text = strings.virtualChipsOnlyNotice,
                  style = MaterialTheme.typography.labelMedium,
                  color = TextPrimary,
                )
              }
            }

            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(10.dp),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Button(
                onClick = {
                  val holdemSixMax = tables.firstOrNull {
                    it.variant == PokerVariant.TEXAS_HOLDEM && it.capacity == TableCapacity.SIX_MAX
                  } ?: tables.firstOrNull()
                  holdemSixMax?.let(onOpenTable)
                },
                modifier = Modifier
                  .weight(1f)
                  .minimumInteractiveComponentSize()
                  .height(48.dp)
                  .testTag("lobby_play_now_button"),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                  containerColor = GoldPrimary,
                  contentColor = ObsidianBlack,
                ),
              ) {
                Icon(
                  imageVector = Icons.Default.PlayArrow,
                  contentDescription = null,
                  modifier = Modifier.size(20.dp),
                )
                Spacer(modifier = Modifier.size(6.dp))
                Text(
                  text = strings.playNow,
                  style = MaterialTheme.typography.labelLarge,
                  maxLines = 1,
                )
              }

              Button(
                onClick = onClaimDailyBonus,
                enabled = !profile.dailyBonusClaimed,
                modifier = Modifier
                  .weight(1f)
                  .minimumInteractiveComponentSize()
                  .height(48.dp)
                  .testTag("lobby_daily_bonus_button"),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                  containerColor = ElevatedNavy,
                  contentColor = BonusChipCyan,
                  disabledContainerColor = DeepNavyCard,
                  disabledContentColor = EmeraldAction,
                ),
                border = BorderStroke(
                  1.dp,
                  if (profile.dailyBonusClaimed) EmeraldAction.copy(alpha = 0.5f)
                  else BonusChipCyan.copy(alpha = 0.6f),
                ),
              ) {
                Icon(
                  imageVector = if (profile.dailyBonusClaimed) Icons.Default.CheckCircle else Icons.Default.CardGiftcard,
                  contentDescription = null,
                  modifier = Modifier.size(18.dp),
                )
                Spacer(modifier = Modifier.size(6.dp))
                Text(
                  text = if (profile.dailyBonusClaimed) strings.bonusClaimed else strings.claimDailyBonus,
                  style = MaterialTheme.typography.labelMedium,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                )
              }
            }
          }
        }
      }

      // Separate Virtual Chip Balances
      item {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
          Text(
            text = strings.walletBreakdownTitle,
            style = MaterialTheme.typography.titleMedium,
            color = GoldBright,
          )
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            WalletMetricCard(
              title = strings.regularChips,
              amount = wallet.regularChips,
              accent = RegularChipGold,
              icon = Icons.Default.Casino,
              onClick = onNavigateToCashGame,
              testTag = "lobby_wallet_regular",
              modifier = Modifier.weight(1f),
            )
            WalletMetricCard(
              title = strings.clubChips,
              amount = wallet.clubChips,
              accent = ClubChipViolet,
              icon = Icons.Default.Groups,
              onClick = onNavigateToClubs,
              testTag = "lobby_wallet_club",
              modifier = Modifier.weight(1f),
            )
            WalletMetricCard(
              title = strings.bonusChips,
              amount = wallet.bonusChips,
              accent = BonusChipCyan,
              icon = Icons.Default.Stars,
              onClick = onNavigateToProfile,
              testTag = "lobby_wallet_bonus",
              modifier = Modifier.weight(1f),
            )
          }
        }
      }

      // Quick Seat Arena (Hold'em / Omaha / 6-9 seats / Clubs / Tournaments)
      item {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
          Text(
            text = strings.quickPlayTitle,
            style = MaterialTheme.typography.titleMedium,
            color = TextPrimary,
          )
          val holdem6 = tables.firstOrNull { it.variant == PokerVariant.TEXAS_HOLDEM && it.capacity == TableCapacity.SIX_MAX } ?: tables.first()
          val omaha6 = tables.firstOrNull { it.variant == PokerVariant.OMAHA } ?: tables.first()
          val holdem9 = tables.firstOrNull { it.capacity == TableCapacity.NINE_MAX } ?: tables.last()

          if (isWideScreen) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
              QuickSeatTile(
                title = strings.holdem,
                subtitle = "6${strings.seatsCountSuffix}",
                accent = GoldPrimary,
                icon = Icons.Default.Casino,
                onClick = { onOpenTable(holdem6) },
                modifier = Modifier.weight(1f),
              )
              QuickSeatTile(
                title = strings.omaha,
                subtitle = "6${strings.seatsCountSuffix} • PLO",
                accent = EmeraldAction,
                icon = Icons.Default.Stars,
                onClick = { onOpenTable(omaha6) },
                modifier = Modifier.weight(1f),
              )
              QuickSeatTile(
                title = strings.navTournaments,
                subtitle = "MTT & SnG",
                accent = BonusChipCyan,
                icon = Icons.Default.EmojiEvents,
                onClick = onNavigateToTournaments,
                modifier = Modifier.weight(1f),
              )
              QuickSeatTile(
                title = strings.navClubs,
                subtitle = strings.clubChips,
                accent = ClubChipViolet,
                icon = Icons.Default.Groups,
                onClick = onNavigateToClubs,
                modifier = Modifier.weight(1f),
              )
            }
          } else {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
              ) {
                QuickSeatTile(
                  title = strings.holdem,
                  subtitle = "6${strings.seatsCountSuffix} • ${ChipFormatter.formatCompact(holdem6.smallBlind)}/${ChipFormatter.formatCompact(holdem6.bigBlind)}",
                  accent = GoldPrimary,
                  icon = Icons.Default.Casino,
                  onClick = { onOpenTable(holdem6) },
                  modifier = Modifier.weight(1f),
                )
                QuickSeatTile(
                  title = strings.omaha,
                  subtitle = "6${strings.seatsCountSuffix} • ${ChipFormatter.formatCompact(omaha6.smallBlind)}/${ChipFormatter.formatCompact(omaha6.bigBlind)}",
                  accent = EmeraldAction,
                  icon = Icons.Default.Stars,
                  onClick = { onOpenTable(omaha6) },
                  modifier = Modifier.weight(1f),
                )
              }
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
              ) {
                QuickSeatTile(
                  title = "${strings.holdem} 9",
                  subtitle = "9${strings.seatsCountSuffix} • ${ChipFormatter.formatCompact(holdem9.smallBlind)}/${ChipFormatter.formatCompact(holdem9.bigBlind)}",
                  accent = BonusChipCyan,
                  icon = Icons.Default.EmojiEvents,
                  onClick = { onOpenTable(holdem9) },
                  modifier = Modifier.weight(1f),
                )
                QuickSeatTile(
                  title = strings.navClubs,
                  subtitle = strings.clubsTitle,
                  accent = ClubChipViolet,
                  icon = Icons.Default.Groups,
                  onClick = onNavigateToClubs,
                  modifier = Modifier.weight(1f),
                )
              }
            }
          }
        }
      }

      // Featured Tables Header
      item {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Text(
            text = strings.featuredTables,
            style = MaterialTheme.typography.titleMedium,
            color = TextPrimary,
          )
          Text(
            text = strings.navCashGame,
            style = MaterialTheme.typography.labelLarge,
            color = GoldPrimary,
            modifier = Modifier
              .clip(RoundedCornerShape(8.dp))
              .clickable { onNavigateToCashGame() }
              .padding(horizontal = 8.dp, vertical = 4.dp),
          )
        }
      }

      items(featuredTables, key = { it.id }) { table ->
        PokerTableCard(
          table = table,
          onJoinClick = { onOpenTable(table) },
        )
      }
    }
  }
}

@Composable
private fun WalletMetricCard(
  title: String,
  amount: Long,
  accent: Color,
  icon: ImageVector,
  onClick: () -> Unit,
  testTag: String,
  modifier: Modifier = Modifier,
) {
  Surface(
    modifier = modifier
      .minimumInteractiveComponentSize()
      .clip(RoundedCornerShape(14.dp))
      .clickable(onClick = onClick)
      .testTag(testTag),
    color = DeepNavyCard,
    shape = RoundedCornerShape(14.dp),
    border = BorderStroke(1.dp, accent.copy(alpha = 0.4f)),
  ) {
    Column(
      modifier = Modifier.padding(12.dp),
      verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
      Icon(
        imageVector = icon,
        contentDescription = title,
        tint = accent,
        modifier = Modifier.size(18.dp),
      )
      Text(
        text = title,
        style = MaterialTheme.typography.bodySmall,
        color = TextSecondary,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
      Text(
        text = ChipFormatter.formatFull(amount),
        fontFamily = JetBrainsMonoFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 14.sp,
        color = TextPrimary,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
    }
  }
}

@Composable
private fun QuickSeatTile(
  title: String,
  subtitle: String,
  accent: Color,
  icon: ImageVector,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Surface(
    modifier = modifier
      .minimumInteractiveComponentSize()
      .clip(RoundedCornerShape(16.dp))
      .clickable(onClick = onClick),
    color = ElevatedNavy,
    shape = RoundedCornerShape(16.dp),
    border = BorderStroke(1.dp, accent.copy(alpha = 0.45f)),
  ) {
    Row(
      modifier = Modifier.padding(14.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Surface(
        color = accent.copy(alpha = 0.16f),
        shape = RoundedCornerShape(10.dp),
      ) {
        Icon(
          imageVector = icon,
          contentDescription = title,
          tint = accent,
          modifier = Modifier
            .padding(8.dp)
            .size(20.dp),
        )
      }
      Column(modifier = Modifier.weight(1f)) {
        Text(
          text = title,
          style = MaterialTheme.typography.titleSmall,
          color = TextPrimary,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
        Text(
          text = subtitle,
          style = MaterialTheme.typography.bodySmall,
          color = GoldBright,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      }
    }
  }
}
