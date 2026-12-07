package com.example.presentation.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.core.i18n.LocalStrings
import com.example.core.util.ChipFormatter
import com.example.domain.model.PokerVariant
import com.example.domain.model.TournamentItem
import com.example.domain.model.TournamentStatus
import com.example.presentation.components.TagPill
import com.example.ui.theme.AmberRaise
import com.example.ui.theme.BorderNavy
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
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun TournamentsScreen(
  tournaments: List<TournamentItem>,
  onToggleRegister: (String) -> Unit,
  onOpenTournamentTable: (TournamentItem) -> Unit,
  modifier: Modifier = Modifier,
) {
  val strings = LocalStrings.current

  Box(
    modifier = modifier
      .fillMaxSize()
      .background(Brush.verticalGradient(listOf(MidnightNavy, ObsidianBlack))),
    contentAlignment = Alignment.TopCenter,
  ) {
    LazyColumn(
      modifier = Modifier
        .fillMaxSize()
        .widthIn(max = 960.dp),
      contentPadding = PaddingValues(16.dp),
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      item {
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
          Text(
            text = strings.tournamentsTitle,
            style = MaterialTheme.typography.headlineMedium,
            color = TextPrimary,
          )
          Text(
            text = strings.tournamentsSubtitle,
            style = MaterialTheme.typography.bodyMedium,
            color = TextSecondary,
          )
        }
      }

      items(tournaments, key = { it.id }) { item ->
        TournamentCard(
          item = item,
          onToggleRegister = { onToggleRegister(item.id) },
          onEnterTable = { onOpenTournamentTable(item) },
        )
      }
    }
  }
}

@Composable
private fun TournamentCard(
  item: TournamentItem,
  onToggleRegister: () -> Unit,
  onEnterTable: () -> Unit,
) {
  val strings = LocalStrings.current
  val statusLabel = when (item.status) {
    TournamentStatus.REGISTERING -> strings.statusRegistering
    TournamentStatus.LATE_REG -> strings.statusLateReg
    TournamentStatus.RUNNING -> strings.statusRunning
  }
  val statusColor = when (item.status) {
    TournamentStatus.REGISTERING -> EmeraldAction
    TournamentStatus.LATE_REG -> AmberRaise
    TournamentStatus.RUNNING -> GoldPrimary
  }
  val variantText = if (item.variant == PokerVariant.TEXAS_HOLDEM) strings.holdem else strings.omaha

  Surface(
    modifier = Modifier
      .fillMaxWidth()
      .testTag("tournament_card_${item.id}"),
    color = DeepNavyCard,
    shape = RoundedCornerShape(18.dp),
    border = BorderStroke(1.dp, if (item.isUserRegistered) GoldBronze else BorderNavy),
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .background(
          Brush.verticalGradient(
            listOf(ElevatedNavy.copy(alpha = 0.55f), DeepNavyCard),
          ),
        )
        .padding(16.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Row(
          modifier = Modifier.weight(1f),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          Icon(
            imageVector = Icons.Default.EmojiEvents,
            contentDescription = null,
            tint = GoldPrimary,
            modifier = Modifier.size(22.dp),
          )
          Text(
            text = item.name,
            style = MaterialTheme.typography.titleMedium,
            color = TextPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
        }
        TagPill(
          text = statusLabel,
          backgroundColor = statusColor.copy(alpha = 0.16f),
          textColor = statusColor,
        )
      }

      Row(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        TagPill(
          text = variantText,
          backgroundColor = GoldContainer,
          textColor = GoldBright,
        )
        TagPill(
          text = "${item.tableCapacity.seats}${strings.seatsCountSuffix}",
          backgroundColor = ElevatedNavy,
          textColor = TextPrimary,
        )
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
          Icon(
            imageVector = Icons.Default.Schedule,
            contentDescription = null,
            tint = TextSecondary,
            modifier = Modifier.size(14.dp),
          )
          Text(
            text = item.startTimeLabel,
            style = MaterialTheme.typography.bodySmall,
            color = TextSecondary,
          )
        }
      }

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Column {
          Text(
            text = strings.prizePool,
            style = MaterialTheme.typography.bodySmall,
            color = TextSecondary,
          )
          Text(
            text = ChipFormatter.formatFull(item.prizePoolChips),
            fontFamily = JetBrainsMonoFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 16.sp,
            color = GoldBright,
          )
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
          Text(
            text = strings.buyInLabel,
            style = MaterialTheme.typography.bodySmall,
            color = TextSecondary,
          )
          Text(
            text = ChipFormatter.formatFull(item.buyInChips),
            fontFamily = JetBrainsMonoFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 14.sp,
            color = TextPrimary,
          )
        }
        Column(horizontalAlignment = Alignment.End) {
          Text(
            text = strings.entrants,
            style = MaterialTheme.typography.bodySmall,
            color = TextSecondary,
          )
          Text(
            text = "${item.registeredCount}/${item.maxEntrants}",
            fontFamily = JetBrainsMonoFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 14.sp,
            color = EmeraldAction,
          )
        }
      }

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        if (item.status != TournamentStatus.RUNNING) {
          OutlinedButton(
            onClick = onToggleRegister,
            modifier = Modifier
              .weight(1f)
              .minimumInteractiveComponentSize()
              .height(44.dp)
              .testTag("tournament_reg_${item.id}"),
            shape = RoundedCornerShape(12.dp),
            border = BorderStroke(1.dp, if (item.isUserRegistered) EmeraldAction else GoldPrimary),
            colors = ButtonDefaults.outlinedButtonColors(
              contentColor = if (item.isUserRegistered) EmeraldAction else GoldBright,
            ),
          ) {
            Text(
              text = if (item.isUserRegistered) strings.registeredBadge else strings.registerBtn,
              style = MaterialTheme.typography.labelLarge,
            )
          }
        }

        if (item.isUserRegistered || item.status != TournamentStatus.REGISTERING) {
          Button(
            onClick = onEnterTable,
            modifier = Modifier
              .weight(1f)
              .minimumInteractiveComponentSize()
              .height(44.dp)
              .testTag("tournament_enter_${item.id}"),
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(
              containerColor = GoldPrimary,
              contentColor = ObsidianBlack,
            ),
          ) {
            Icon(
              imageVector = Icons.Default.PlayArrow,
              contentDescription = null,
              modifier = Modifier.size(18.dp),
            )
            Spacer(modifier = Modifier.size(4.dp))
            Text(
              text = strings.enterTableBtn,
              style = MaterialTheme.typography.labelLarge,
              maxLines = 1,
            )
          }
        }
      }
    }
  }
}
