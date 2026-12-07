package com.example.presentation.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Casino
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Stars
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.core.i18n.AppLanguage
import com.example.core.i18n.LocalStrings
import com.example.core.util.ChipFormatter
import com.example.domain.model.ChipCurrency
import com.example.domain.model.PokerTableSummary
import com.example.domain.model.PokerVariant
import com.example.domain.model.WalletBalance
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
import com.example.ui.theme.MontserratFamily
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.RegularChipGold
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun NutsKingEmblem(
  modifier: Modifier = Modifier,
  size: Dp = 44.dp,
) {
  Box(
    modifier = modifier
      .size(size)
      .clip(CircleShape)
      .background(
        Brush.radialGradient(
          colors = listOf(ElevatedNavy, ObsidianBlack),
        ),
      )
      .border(1.5.dp, Brush.linearGradient(listOf(GoldBright, GoldBronze)), CircleShape),
    contentAlignment = Alignment.Center,
  ) {
    Canvas(modifier = Modifier.size(size * 0.68f)) {
      val w = this.size.width
      val h = this.size.height
      val goldBrush = Brush.linearGradient(
        colors = listOf(GoldBright, GoldPrimary, GoldBronze),
        start = Offset(0f, 0f),
        end = Offset(w, h),
      )
      // Crown
      val crown = Path().apply {
        moveTo(w * 0.18f, h * 0.38f)
        lineTo(w * 0.24f, h * 0.14f)
        lineTo(w * 0.39f, h * 0.27f)
        lineTo(w * 0.50f, h * 0.08f)
        lineTo(w * 0.61f, h * 0.27f)
        lineTo(w * 0.76f, h * 0.14f)
        lineTo(w * 0.82f, h * 0.38f)
        close()
      }
      drawPath(crown, brush = goldBrush)

      // Spade
      val spade = Path().apply {
        moveTo(w * 0.50f, h * 0.44f)
        cubicTo(w * 0.34f, h * 0.58f, w * 0.18f, h * 0.68f, w * 0.18f, h * 0.79f)
        cubicTo(w * 0.18f, h * 0.88f, w * 0.28f, h * 0.93f, w * 0.38f, h * 0.91f)
        cubicTo(w * 0.43f, h * 0.90f, w * 0.46f, h * 0.87f, w * 0.48f, h * 0.84f)
        lineTo(w * 0.43f, h * 0.97f)
        lineTo(w * 0.57f, h * 0.97f)
        lineTo(w * 0.52f, h * 0.84f)
        cubicTo(w * 0.54f, h * 0.87f, w * 0.57f, h * 0.90f, w * 0.62f, h * 0.91f)
        cubicTo(w * 0.72f, h * 0.93f, w * 0.82f, h * 0.88f, w * 0.82f, h * 0.79f)
        cubicTo(w * 0.82f, h * 0.68f, w * 0.66f, h * 0.58f, w * 0.50f, h * 0.44f)
        close()
      }
      drawPath(spade, brush = goldBrush)
    }
  }
}

@Composable
fun NutsKingWordmark(
  modifier: Modifier = Modifier,
  showSubtitle: Boolean = false,
) {
  val strings = LocalStrings.current
  Row(
    modifier = modifier,
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(10.dp),
  ) {
    NutsKingEmblem(size = if (showSubtitle) 46.dp else 36.dp)
    Column {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
      ) {
        Text(
          text = "NUTS_KING",
          fontFamily = MontserratFamily,
          fontWeight = FontWeight.ExtraBold,
          fontSize = if (showSubtitle) 20.sp else 16.sp,
          letterSpacing = 1.sp,
          color = GoldBright,
          maxLines = 1,
        )
        Surface(
          color = GoldPrimary,
          shape = RoundedCornerShape(6.dp),
        ) {
          Text(
            text = "PRO",
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
            fontFamily = MontserratFamily,
            fontWeight = FontWeight.ExtraBold,
            fontSize = 10.sp,
            color = ObsidianBlack,
          )
        }
      }
      if (showSubtitle) {
        Text(
          text = strings.brandTagline,
          style = MaterialTheme.typography.bodySmall,
          color = TextSecondary,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      }
    }
  }
}

@Composable
fun TopPlatformBar(
  currentLanguage: AppLanguage,
  wallet: WalletBalance,
  onSelectLanguage: (AppLanguage) -> Unit,
  modifier: Modifier = Modifier,
) {
  val strings = LocalStrings.current
  var langMenuOpen by remember { mutableStateOf(false) }

  Surface(
    modifier = modifier.fillMaxWidth(),
    color = ObsidianBlack.copy(alpha = 0.92f),
    border = BorderStroke(1.dp, BorderNavy.copy(alpha = 0.65f)),
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 16.dp, vertical = 10.dp),
      verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        NutsKingWordmark(showSubtitle = false)

        Box {
          Surface(
            modifier = Modifier
              .minimumInteractiveComponentSize()
              .clip(RoundedCornerShape(10.dp))
              .clickable { langMenuOpen = true }
              .testTag("top_language_selector"),
            color = ElevatedNavy,
            shape = RoundedCornerShape(10.dp),
            border = BorderStroke(1.dp, GoldBronze.copy(alpha = 0.6f)),
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(5.dp),
            ) {
              Icon(
                imageVector = Icons.Default.Language,
                contentDescription = strings.languageSectionTitle,
                tint = GoldPrimary,
                modifier = Modifier.size(16.dp),
              )
              Text(
                text = currentLanguage.shortCode,
                style = MaterialTheme.typography.labelMedium,
                color = GoldBright,
              )
            }
          }

          DropdownMenu(
            expanded = langMenuOpen,
            onDismissRequest = { langMenuOpen = false },
            containerColor = DeepNavyCard,
          ) {
            AppLanguage.entries.forEach { lang ->
              DropdownMenuItem(
                text = {
                  Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                  ) {
                    Text(
                      text = lang.shortCode,
                      color = GoldPrimary,
                      fontWeight = FontWeight.Bold,
                    )
                    Text(
                      text = lang.nativeName,
                      color = if (lang == currentLanguage) GoldBright else TextPrimary,
                    )
                  }
                },
                onClick = {
                  onSelectLanguage(lang)
                  langMenuOpen = false
                },
              )
            }
          }
        }
      }

      // 3 distinct virtual balances strip
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        CompactChipBadge(
          label = strings.regularChips,
          amount = wallet.regularChips,
          accent = RegularChipGold,
          icon = Icons.Default.Casino,
          modifier = Modifier.weight(1f),
        )
        CompactChipBadge(
          label = strings.clubChips,
          amount = wallet.clubChips,
          accent = ClubChipViolet,
          icon = Icons.Default.Groups,
          modifier = Modifier.weight(1f),
        )
        CompactChipBadge(
          label = strings.bonusChips,
          amount = wallet.bonusChips,
          accent = BonusChipCyan,
          icon = Icons.Default.Stars,
          modifier = Modifier.weight(1f),
        )
      }
    }
  }
}

@Composable
fun CompactChipBadge(
  label: String,
  amount: Long,
  accent: Color,
  icon: ImageVector,
  modifier: Modifier = Modifier,
) {
  Surface(
    modifier = modifier,
    color = DeepNavyCard,
    shape = RoundedCornerShape(10.dp),
    border = BorderStroke(1.dp, accent.copy(alpha = 0.35f)),
  ) {
    Row(
      modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
      Icon(
        imageVector = icon,
        contentDescription = label,
        tint = accent,
        modifier = Modifier.size(14.dp),
      )
      Column(modifier = Modifier.weight(1f)) {
        Text(
          text = label,
          style = MaterialTheme.typography.bodySmall,
          fontSize = 9.sp,
          color = TextSecondary,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
        Text(
          text = ChipFormatter.formatCompact(amount),
          fontFamily = JetBrainsMonoFamily,
          fontWeight = FontWeight.Bold,
          fontSize = 12.sp,
          color = TextPrimary,
          maxLines = 1,
        )
      }
    }
  }
}

@Composable
fun PokerTableCard(
  table: PokerTableSummary,
  onJoinClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val strings = LocalStrings.current
  val variantText = when (table.variant) {
    PokerVariant.TEXAS_HOLDEM -> strings.holdem
    PokerVariant.OMAHA -> strings.omaha
  }
  val isClub = table.currency == ChipCurrency.CLUB
  val accentColor = if (isClub) ClubChipViolet else GoldPrimary

  Surface(
    modifier = modifier
      .fillMaxWidth()
      .clip(RoundedCornerShape(16.dp))
      .clickable(onClick = onJoinClick)
      .testTag("table_card_${table.id}"),
    color = DeepNavyCard,
    shape = RoundedCornerShape(16.dp),
    border = BorderStroke(
      width = if (table.isFeatured) 1.2.dp else 1.dp,
      color = if (table.isFeatured) GoldBronze.copy(alpha = 0.8f) else BorderNavy,
    ),
    tonalElevation = 2.dp,
  ) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .background(
          Brush.horizontalGradient(
            colors = listOf(
              ElevatedNavy.copy(alpha = 0.55f),
              DeepNavyCard,
            ),
          ),
        )
        .padding(14.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween,
    ) {
      Column(
        modifier = Modifier.weight(1f),
        verticalArrangement = Arrangement.spacedBy(6.dp),
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          if (table.isFeatured) {
            Icon(
              imageVector = Icons.Default.WorkspacePremium,
              contentDescription = null,
              tint = GoldPrimary,
              modifier = Modifier.size(16.dp),
            )
          }
          Text(
            text = table.name,
            style = MaterialTheme.typography.titleMedium,
            color = TextPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
        }

        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          TagPill(
            text = variantText,
            backgroundColor = GoldContainer,
            textColor = GoldBright,
          )
          TagPill(
            text = "${table.capacity.seats}${strings.seatsCountSuffix}",
            backgroundColor = ElevatedNavy,
            textColor = TextPrimary,
          )
          if (isClub) {
            TagPill(
              text = strings.clubTableTag,
              backgroundColor = ClubChipViolet.copy(alpha = 0.2f),
              textColor = ClubChipViolet,
            )
          }
        }

        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          Text(
            text = "${strings.blindsLabel}: ${ChipFormatter.formatCompact(table.smallBlind)}/${ChipFormatter.formatCompact(table.bigBlind)}",
            fontFamily = JetBrainsMonoFamily,
            fontSize = 12.sp,
            color = GoldPrimary,
          )
          Text(
            text = "${strings.spectatorsOrSeats}: ${table.seatedPlayers}/${table.capacity.seats}",
            style = MaterialTheme.typography.bodySmall,
            color = EmeraldAction,
            fontWeight = FontWeight.SemiBold,
          )
        }
      }

      Spacer(modifier = Modifier.width(10.dp))

      Button(
        onClick = onJoinClick,
        modifier = Modifier
          .minimumInteractiveComponentSize()
          .height(44.dp)
          .testTag("join_table_${table.id}"),
        shape = RoundedCornerShape(12.dp),
        colors = ButtonDefaults.buttonColors(
          containerColor = accentColor,
          contentColor = ObsidianBlack,
        ),
      ) {
        Text(
          text = strings.joinTable,
          style = MaterialTheme.typography.labelLarge,
          maxLines = 1,
        )
      }
    }
  }
}

@Composable
fun TagPill(
  text: String,
  backgroundColor: Color,
  textColor: Color,
  modifier: Modifier = Modifier,
) {
  Surface(
    modifier = modifier,
    color = backgroundColor,
    shape = RoundedCornerShape(6.dp),
  ) {
    Text(
      text = text,
      modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
      style = MaterialTheme.typography.labelSmall,
      color = textColor,
      maxLines = 1,
    )
  }
}
