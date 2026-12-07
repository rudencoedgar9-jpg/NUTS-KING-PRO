package com.example.presentation.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.domain.model.PlayingCard
import com.example.ui.theme.CrimsonSuit
import com.example.ui.theme.DeepNavyCard
import com.example.ui.theme.ElevatedNavy
import com.example.ui.theme.GoldBronze
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.MontserratFamily
import com.example.ui.theme.ObsidianBlack

@Composable
fun PokerCardView(
  card: PlayingCard?,
  faceUp: Boolean,
  width: Dp = 44.dp,
  height: Dp = 62.dp,
  isHighlighted: Boolean = false,
  modifier: Modifier = Modifier,
) {
  val cornerRadius = (width.value * 0.16f).dp
  val rankFontSize = (width.value * 0.30f).sp
  val suitCenterSize = (width.value * 0.44f).sp

  if (!faceUp || card == null) {
    Surface(
      modifier = modifier.size(width = width, height = height),
      shape = RoundedCornerShape(cornerRadius),
      color = DeepNavyCard,
      border = BorderStroke(1.2.dp, GoldBronze.copy(alpha = 0.85f)),
      shadowElevation = 4.dp,
    ) {
      Box(
        modifier = Modifier
          .fillMaxSize()
          .padding(3.dp)
          .background(
            Brush.linearGradient(listOf(ElevatedNavy, ObsidianBlack)),
            RoundedCornerShape(cornerRadius * 0.7f),
          ),
        contentAlignment = Alignment.Center,
      ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
          val step = size.width / 4f
          var x = step
          while (x < size.width) {
            drawLine(
              color = GoldPrimary.copy(alpha = 0.22f),
              start = Offset(x, 0f),
              end = Offset(0f, x),
              strokeWidth = 1f,
            )
            drawLine(
              color = GoldPrimary.copy(alpha = 0.22f),
              start = Offset(x, size.height),
              end = Offset(size.width, x),
              strokeWidth = 1f,
            )
            x += step
          }
        }
        Text(
          text = "♠",
          fontSize = (width.value * 0.34f).sp,
          color = GoldPrimary.copy(alpha = 0.75f),
        )
      }
    }
    return
  }

  val inkColor = if (card.suit.isRed) CrimsonSuit else Color(0xFF141B29)

  Surface(
    modifier = modifier.size(width = width, height = height),
    shape = RoundedCornerShape(cornerRadius),
    color = Color(0xFFFDFBF6),
    border = BorderStroke(
      width = if (isHighlighted) 1.8.dp else 1.dp,
      color = if (isHighlighted) GoldPrimary else Color(0xFFD6D1C4),
    ),
    shadowElevation = 6.dp,
  ) {
    Box(
      modifier = Modifier
        .fillMaxSize()
        .padding(horizontal = 4.dp, vertical = 3.dp),
    ) {
      Column(
        modifier = Modifier.align(Alignment.TopStart),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy((-3).dp),
      ) {
        Text(
          text = card.rank.label,
          fontFamily = MontserratFamily,
          fontWeight = FontWeight.ExtraBold,
          fontSize = rankFontSize,
          color = inkColor,
          lineHeight = rankFontSize,
        )
        Text(
          text = card.suit.symbol,
          fontSize = (width.value * 0.22f).sp,
          color = inkColor,
        )
      }

      Text(
        text = card.suit.symbol,
        fontSize = suitCenterSize,
        color = inkColor,
        modifier = Modifier.align(Alignment.Center).padding(top = 6.dp),
      )
    }
  }
}

@Composable
fun EmptyCardSlot(
  width: Dp = 44.dp,
  height: Dp = 62.dp,
  modifier: Modifier = Modifier,
) {
  Surface(
    modifier = modifier.size(width = width, height = height),
    shape = RoundedCornerShape((width.value * 0.16f).dp),
    color = ObsidianBlack.copy(alpha = 0.25f),
    border = BorderStroke(1.dp, GoldPrimary.copy(alpha = 0.18f)),
  ) {}
}
