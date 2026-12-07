package com.example.presentation.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.FilterListOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.core.i18n.LocalStrings
import com.example.domain.model.PokerTableSummary
import com.example.domain.model.PokerVariant
import com.example.domain.model.TableCapacity
import com.example.presentation.components.PokerTableCard
import com.example.ui.theme.BorderNavy
import com.example.ui.theme.DeepNavyCard
import com.example.ui.theme.ElevatedNavy
import com.example.ui.theme.GoldBright
import com.example.ui.theme.GoldContainer
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.MidnightNavy
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun CashGameScreen(
  tables: List<PokerTableSummary>,
  selectedVariant: PokerVariant?,
  selectedCapacity: TableCapacity?,
  isWideScreen: Boolean,
  onSelectVariant: (PokerVariant?) -> Unit,
  onSelectCapacity: (TableCapacity?) -> Unit,
  onResetFilters: () -> Unit,
  onOpenTable: (PokerTableSummary) -> Unit,
  modifier: Modifier = Modifier,
) {
  val strings = LocalStrings.current
  val filtered = tables.filter { tbl ->
    (selectedVariant == null || tbl.variant == selectedVariant) &&
      (selectedCapacity == null || tbl.capacity == selectedCapacity)
  }

  Box(
    modifier = modifier
      .fillMaxSize()
      .background(Brush.verticalGradient(listOf(MidnightNavy, ObsidianBlack))),
    contentAlignment = Alignment.TopCenter,
  ) {
    Column(
      modifier = Modifier
        .fillMaxSize()
        .widthIn(max = 1040.dp)
        .padding(horizontal = 16.dp),
    ) {
      Column(
        modifier = Modifier.padding(top = 16.dp, bottom = 8.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
      ) {
        Text(
          text = strings.activeTables,
          style = MaterialTheme.typography.headlineMedium,
          color = TextPrimary,
        )
        Text(
          text = strings.cashGameSubtitle,
          style = MaterialTheme.typography.bodyMedium,
          color = TextSecondary,
        )
      }

      // Game Variant Filter Row
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        PokerFilterPill(
          selected = selectedVariant == null,
          label = strings.allVariants,
          onClick = { onSelectVariant(null) },
          tag = "filter_variant_all",
        )
        PokerFilterPill(
          selected = selectedVariant == PokerVariant.TEXAS_HOLDEM,
          label = strings.holdem,
          onClick = { onSelectVariant(PokerVariant.TEXAS_HOLDEM) },
          tag = "filter_variant_holdem",
        )
        PokerFilterPill(
          selected = selectedVariant == PokerVariant.OMAHA,
          label = strings.omaha,
          onClick = { onSelectVariant(PokerVariant.OMAHA) },
          tag = "filter_variant_omaha",
        )
      }

      // Seat Capacity Filter Row (6, 7, 8, 9 players)
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .horizontalScroll(rememberScrollState())
          .padding(bottom = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        PokerFilterPill(
          selected = selectedCapacity == null,
          label = strings.allSeats,
          onClick = { onSelectCapacity(null) },
          tag = "filter_seats_all",
        )
        TableCapacity.entries.forEach { cap ->
          PokerFilterPill(
            selected = selectedCapacity == cap,
            label = "${cap.seats}${strings.seatsCountSuffix}",
            onClick = { onSelectCapacity(cap) },
            tag = "filter_seats_${cap.seats}",
          )
        }
      }

      if (filtered.isEmpty()) {
        Surface(
          modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 24.dp),
          color = DeepNavyCard,
          shape = RoundedCornerShape(18.dp),
          border = BorderStroke(1.dp, BorderNavy),
        ) {
          Column(
            modifier = Modifier.padding(28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            Icon(
              imageVector = Icons.Default.FilterListOff,
              contentDescription = null,
              tint = GoldPrimary,
              modifier = Modifier.size(38.dp),
            )
            Text(
              text = strings.noTablesMatch,
              style = MaterialTheme.typography.titleMedium,
              color = TextPrimary,
            )
            Button(
              onClick = onResetFilters,
              colors = ButtonDefaults.buttonColors(
                containerColor = GoldPrimary,
                contentColor = ObsidianBlack,
              ),
            ) {
              Text(text = strings.resetFilters, style = MaterialTheme.typography.labelLarge)
            }
          }
        }
      } else if (isWideScreen) {
        LazyVerticalGrid(
          columns = GridCells.Adaptive(minSize = 360.dp),
          contentPadding = PaddingValues(bottom = 16.dp),
          verticalArrangement = Arrangement.spacedBy(12.dp),
          horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          items(filtered, key = { it.id }) { table ->
            PokerTableCard(
              table = table,
              onJoinClick = { onOpenTable(table) },
            )
          }
        }
      } else {
        LazyColumn(
          contentPadding = PaddingValues(bottom = 16.dp),
          verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          items(filtered, key = { it.id }) { table ->
            PokerTableCard(
              table = table,
              onJoinClick = { onOpenTable(table) },
            )
          }
        }
      }
    }
  }
}

@Composable
private fun PokerFilterPill(
  selected: Boolean,
  label: String,
  onClick: () -> Unit,
  tag: String,
) {
  FilterChip(
    selected = selected,
    onClick = onClick,
    modifier = Modifier.testTag(tag),
    label = {
      Text(
        text = label,
        style = MaterialTheme.typography.labelMedium,
      )
    },
    colors = FilterChipDefaults.filterChipColors(
      containerColor = ElevatedNavy,
      labelColor = TextSecondary,
      selectedContainerColor = GoldContainer,
      selectedLabelColor = GoldBright,
    ),
    border = FilterChipDefaults.filterChipBorder(
      enabled = true,
      selected = selected,
      borderColor = BorderNavy,
      selectedBorderColor = GoldPrimary,
    ),
  )
}
