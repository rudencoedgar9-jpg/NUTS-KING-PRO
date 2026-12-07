package com.example.presentation.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AddCircleOutline
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.core.i18n.LocalStrings
import com.example.core.util.ChipFormatter
import com.example.domain.model.ChipCurrency
import com.example.domain.model.PlayerActionType
import com.example.domain.model.PokerSeatState
import com.example.domain.model.PokerTableSessionState
import com.example.domain.model.PokerVariant
import com.example.domain.model.Street
import com.example.domain.model.WalletBalance
import com.example.presentation.components.EmptyCardSlot
import com.example.presentation.components.PokerCardView
import com.example.presentation.components.TagPill
import com.example.ui.theme.AmberRaise
import com.example.ui.theme.BonusChipCyan
import com.example.ui.theme.BorderNavy
import com.example.ui.theme.ClubChipViolet
import com.example.ui.theme.CrimsonAction
import com.example.ui.theme.DeepNavyCard
import com.example.ui.theme.ElevatedNavy
import com.example.ui.theme.EmeraldAction
import com.example.ui.theme.EmeraldFeltDark
import com.example.ui.theme.EmeraldFeltLight
import com.example.ui.theme.GoldBright
import com.example.ui.theme.GoldBronze
import com.example.ui.theme.GoldContainer
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.MidnightNavy
import com.example.ui.theme.MontserratFamily
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.TableRailDark
import com.example.ui.theme.TableRailLight
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.math.sin

private val avatarPalette = listOf(
  GoldPrimary,
  Color(0xFF42A5F5),
  Color(0xFFAB47BC),
  Color(0xFFEF5350),
  Color(0xFF26A69A),
  Color(0xFFFFA726),
  Color(0xFF5C6BC0),
  Color(0xFFEC407A),
  Color(0xFF66BB6A),
)

@Composable
fun PokerTableScreen(
  session: PokerTableSessionState,
  wallet: WalletBalance,
  onLeaveTable: () -> Unit,
  onHeroAction: (PlayerActionType, Long) -> Unit,
  onDealNextHand: () -> Unit,
  onShowBuyInModal: (Boolean) -> Unit,
  onTopUpStack: (Long) -> Unit,
  modifier: Modifier = Modifier,
) {
  BackHandler(onBack = onLeaveTable)

  val strings = LocalStrings.current
  val heroSeat = session.seats.firstOrNull { it.isHero }
  val isHeroTurn = session.currentTurnSeatIndex == 0 && !session.isHandComplete
  val streetTitle = when (session.street) {
    Street.PRE_FLOP -> strings.preFlop
    Street.FLOP -> strings.flop
    Street.TURN -> strings.turn
    Street.RIVER -> strings.river
    Street.SHOWDOWN -> strings.showdown
  }

  Column(
    modifier = modifier
      .fillMaxSize()
      .background(
        Brush.verticalGradient(listOf(ObsidianBlack, MidnightNavy, ObsidianBlack)),
      ),
  ) {
    // Top Table Header
    Surface(
      modifier = Modifier.fillMaxWidth(),
      color = ObsidianBlack.copy(alpha = 0.85f),
      border = BorderStroke(1.dp, BorderNavy.copy(alpha = 0.5f)),
    ) {
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(8.dp),
          modifier = Modifier.weight(1f),
        ) {
          Surface(
            modifier = Modifier
              .minimumInteractiveComponentSize()
              .clip(RoundedCornerShape(10.dp))
              .clickable(onClick = onLeaveTable)
              .testTag("table_leave_button"),
            color = ElevatedNavy,
            shape = RoundedCornerShape(10.dp),
            border = BorderStroke(1.dp, BorderNavy),
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
              Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = strings.tableBack,
                tint = TextPrimary,
                modifier = Modifier.size(16.dp),
              )
              Text(
                text = strings.tableBack,
                style = MaterialTheme.typography.labelMedium,
                color = TextPrimary,
              )
            }
          }

          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = session.table.name,
              style = MaterialTheme.typography.titleSmall,
              color = GoldBright,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
            Text(
              text = "${if (session.table.variant == PokerVariant.OMAHA) strings.omaha else strings.holdem} • ${session.table.capacity.seats}${strings.seatsCountSuffix} • ${ChipFormatter.formatCompact(session.table.smallBlind)}/${ChipFormatter.formatCompact(session.table.bigBlind)} • #${session.handNumber}",
              style = MaterialTheme.typography.bodySmall,
              color = TextSecondary,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
          }
        }

        IconButton(
          onClick = { onShowBuyInModal(true) },
          modifier = Modifier.testTag("table_topup_button"),
        ) {
          Icon(
            imageVector = Icons.Default.AddCircleOutline,
            contentDescription = strings.rebuyChips,
            tint = GoldPrimary,
          )
        }
      }
    }

    // Center Oval Poker Felt + 6/7/8/9 Seats
    BoxWithConstraints(
      modifier = Modifier
        .weight(1f)
        .fillMaxWidth()
        .padding(horizontal = 8.dp, vertical = 6.dp),
    ) {
      val boxW = constraints.maxWidth.toFloat()
      val boxH = constraints.maxHeight.toFloat()
      val isWide = maxWidth >= 600.dp
      val density = LocalDensity.current

      // Oval table canvas
      Canvas(
        modifier = Modifier
          .fillMaxSize()
          .padding(
            horizontal = if (isWide) 64.dp else 32.dp,
            vertical = if (isWide) 46.dp else 54.dp,
          ),
      ) {
        val outerCorner = min(size.width, size.height) * 0.48f
        // Outer wood/leather rail
        drawRoundRect(
          brush = Brush.linearGradient(listOf(TableRailLight, TableRailDark, TableRailLight)),
          topLeft = Offset.Zero,
          size = size,
          cornerRadius = CornerRadius(outerCorner, outerCorner),
        )
        // Outer gold trim
        drawRoundRect(
          color = GoldBronze.copy(alpha = 0.85f),
          topLeft = Offset(2f, 2f),
          size = Size(size.width - 4f, size.height - 4f),
          cornerRadius = CornerRadius(outerCorner, outerCorner),
          style = Stroke(width = 3f),
        )
        // Inner felt
        val inset = 22f
        val feltSize = Size(size.width - inset * 2, size.height - inset * 2)
        val innerCorner = max(12f, outerCorner - inset)
        drawRoundRect(
          brush = Brush.radialGradient(
            colors = listOf(EmeraldFeltLight, EmeraldFeltDark),
            center = Offset(size.width / 2f, size.height / 2f),
            radius = max(size.width, size.height) * 0.6f,
          ),
          topLeft = Offset(inset, inset),
          size = feltSize,
          cornerRadius = CornerRadius(innerCorner, innerCorner),
        )
        // Subtle gold inner felt ring
        val innerInset = inset + 14f
        drawRoundRect(
          color = GoldPrimary.copy(alpha = 0.25f),
          topLeft = Offset(innerInset, innerInset),
          size = Size(size.width - innerInset * 2, size.height - innerInset * 2),
          cornerRadius = CornerRadius(max(8f, innerCorner - 12f), max(8f, innerCorner - 12f)),
          style = Stroke(width = 2f),
        )
      }

      // Center Pot & Community Cards
      Column(
        modifier = Modifier
          .align(Alignment.Center)
          .padding(bottom = if (isWide) 12.dp else 20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        Text(
          text = "NUTS_KING PRO • $streetTitle",
          fontFamily = MontserratFamily,
          fontWeight = FontWeight.Bold,
          fontSize = 10.sp,
          letterSpacing = 1.2.sp,
          color = GoldBright.copy(alpha = 0.65f),
        )

        Surface(
          color = ObsidianBlack.copy(alpha = 0.72f),
          shape = RoundedCornerShape(50),
          border = BorderStroke(1.dp, GoldPrimary.copy(alpha = 0.75f)),
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            Text(
              text = strings.potLabel,
              style = MaterialTheme.typography.labelSmall,
              color = GoldPrimary,
            )
            Text(
              text = ChipFormatter.formatFull(session.pot),
              fontFamily = JetBrainsMonoFamily,
              fontWeight = FontWeight.Bold,
              fontSize = 14.sp,
              color = TextPrimary,
            )
          }
        }

        // Community cards (5 slots)
        val cardW = if (isWide) 52.dp else 38.dp
        val cardH = if (isWide) 74.dp else 54.dp
        Row(
          horizontalArrangement = Arrangement.spacedBy(5.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          for (i in 0 until 5) {
            val c = session.communityCards.getOrNull(i)
            if (c != null) {
              PokerCardView(card = c, faceUp = true, width = cardW, height = cardH)
            } else {
              EmptyCardSlot(width = cardW, height = cardH)
            }
          }
        }

        AnimatedVisibility(visible = session.winningBannerText != null) {
          Surface(
            color = GoldContainer.copy(alpha = 0.95f),
            shape = RoundedCornerShape(10.dp),
            border = BorderStroke(1.dp, GoldPrimary),
          ) {
            Text(
              text = session.winningBannerText.orEmpty(),
              modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
              style = MaterialTheme.typography.labelMedium,
              color = GoldBright,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
          }
        }
      }

      // Seats positioned mathematically around the ellipse for 6, 7, 8, or 9 players
      val n = session.seats.size
      val seatPillW = with(density) { (if (isWide) 114.dp else 88.dp).toPx() }
      val seatPillH = with(density) { (if (isWide) 82.dp else 72.dp).toPx() }

      session.seats.forEachIndexed { idx, seat ->
        if (seat.isHero) {
          // Hero anchored bottom center with larger hole cards
          HeroSeatOverlay(
            seat = seat,
            variant = session.table.variant,
            showdown = session.street == Street.SHOWDOWN,
            handStrength = session.heroBestHandLabel,
            modifier = Modifier
              .align(Alignment.BottomCenter)
              .padding(bottom = 2.dp),
          )
        } else {
          // Clockwise starting past bottom center (angle = 90 deg is bottom)
          val angleDeg = 90.0 + (idx.toDouble() / n.toDouble()) * 360.0
          val rad = angleDeg * PI / 180.0
          val rx = boxW * (if (isWide) 0.41f else 0.40f)
          val ry = boxH * (if (isWide) 0.39f else 0.38f)
          val cx = boxW * 0.5f + (rx * cos(rad)).toFloat()
          val cy = boxH * 0.47f + (ry * sin(rad)).toFloat()
          val clampedX = (cx - seatPillW / 2f).coerceIn(4f, max(4f, boxW - seatPillW - 4f))
          val clampedY = (cy - seatPillH / 2f).coerceIn(4f, max(4f, boxH - seatPillH - 4f))

          OpponentSeatNode(
            seat = seat,
            revealCards = session.street == Street.SHOWDOWN && !seat.isFolded,
            modifier = Modifier.offset {
              IntOffset(
                x = clampedX.roundToInt(),
                y = clampedY.roundToInt(),
              )
            },
          )
        }
      }
    }

    // Bottom Betting Controls / Hand Complete Controls
    TableActionBar(
      session = session,
      heroSeat = heroSeat,
      isHeroTurn = isHeroTurn,
      onHeroAction = onHeroAction,
      onDealNextHand = onDealNextHand,
      onOpenTopUp = { onShowBuyInModal(true) },
    )
  }

  if (session.showBuyInDialog) {
    BuyInModalDialog(
      table = session.table,
      wallet = wallet,
      onDismiss = { onShowBuyInModal(false) },
      onConfirmBuyIn = onTopUpStack,
    )
  }
}

@Composable
private fun OpponentSeatNode(
  seat: PokerSeatState,
  revealCards: Boolean,
  modifier: Modifier = Modifier,
) {
  val accent = avatarPalette[seat.avatarColorIndex % avatarPalette.size]
  val borderColor = when {
    seat.isWinner -> GoldBright
    seat.isActiveTurn -> GoldPrimary
    else -> BorderNavy
  }

  Column(
    modifier = modifier
      .width(88.dp)
      .alpha(if (seat.isFolded) 0.45f else 1f),
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.spacedBy(2.dp),
  ) {
    // Cards row above or beside avatar
    if (seat.holeCards.isNotEmpty() && !seat.isFolded) {
      Row(horizontalArrangement = Arrangement.spacedBy((-8).dp)) {
        seat.holeCards.forEach { card ->
          PokerCardView(
            card = card,
            faceUp = revealCards,
            width = if (seat.holeCards.size > 2) 22.dp else 26.dp,
            height = if (seat.holeCards.size > 2) 32.dp else 36.dp,
            isHighlighted = seat.isWinner,
          )
        }
      }
    }

    Box(contentAlignment = Alignment.Center) {
      Surface(
        color = DeepNavyCard.copy(alpha = 0.94f),
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(if (seat.isActiveTurn || seat.isWinner) 1.6.dp else 1.dp, borderColor),
        shadowElevation = 4.dp,
      ) {
        Row(
          modifier = Modifier.padding(horizontal = 6.dp, vertical = 4.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(5.dp),
        ) {
          Box(
            modifier = Modifier
              .size(22.dp)
              .clip(CircleShape)
              .background(accent.copy(alpha = 0.22f))
              .border(1.dp, accent, CircleShape),
            contentAlignment = Alignment.Center,
          ) {
            Text(
              text = seat.name.take(1).uppercase(),
              fontSize = 10.sp,
              fontWeight = FontWeight.Bold,
              color = accent,
            )
          }
          Column(modifier = Modifier.weight(1f, fill = false)) {
            Text(
              text = seat.name,
              fontSize = 9.sp,
              fontWeight = FontWeight.SemiBold,
              color = TextPrimary,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
            Text(
              text = ChipFormatter.formatCompact(seat.stack),
              fontFamily = JetBrainsMonoFamily,
              fontSize = 10.sp,
              fontWeight = FontWeight.Bold,
              color = GoldBright,
              maxLines = 1,
            )
          }
        }
      }

      if (seat.isDealer) {
        DealerButtonChip(
          modifier = Modifier
            .align(Alignment.TopEnd)
            .offset(x = 6.dp, y = (-6).dp),
        )
      } else if (seat.isSmallBlind || seat.isBigBlind) {
        BlindBadgeChip(
          label = if (seat.isSmallBlind) "SB" else "BB",
          modifier = Modifier
            .align(Alignment.TopEnd)
            .offset(x = 6.dp, y = (-6).dp),
        )
      }
    }

    if (seat.isWinner && seat.wonAmount > 0L) {
      TagPill(
        text = "+${ChipFormatter.formatCompact(seat.wonAmount)}",
        backgroundColor = GoldPrimary,
        textColor = ObsidianBlack,
      )
    } else if (revealCards && seat.evaluatedHandTitle != null) {
      Text(
        text = seat.evaluatedHandTitle,
        fontSize = 9.sp,
        fontWeight = FontWeight.SemiBold,
        color = GoldBright,
        maxLines = 1,
      )
    } else if (seat.currentBet > 0L) {
      Surface(
        color = ObsidianBlack.copy(alpha = 0.85f),
        shape = RoundedCornerShape(50),
        border = BorderStroke(1.dp, GoldBronze),
      ) {
        Text(
          text = ChipFormatter.formatCompact(seat.currentBet),
          modifier = Modifier.padding(horizontal = 7.dp, vertical = 1.dp),
          fontFamily = JetBrainsMonoFamily,
          fontSize = 9.sp,
          color = GoldBright,
        )
      }
    } else if (seat.lastActionLabel != null) {
      Text(
        text = seat.lastActionLabel,
        fontSize = 9.sp,
        fontWeight = FontWeight.SemiBold,
        color = TextSecondary,
        maxLines = 1,
      )
    }
  }
}

@Composable
private fun HeroSeatOverlay(
  seat: PokerSeatState,
  variant: PokerVariant,
  showdown: Boolean,
  handStrength: String?,
  modifier: Modifier = Modifier,
) {
  val strings = LocalStrings.current
  Column(
    modifier = modifier.alpha(if (seat.isFolded) 0.5f else 1f),
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.spacedBy(4.dp),
  ) {
    if (seat.currentBet > 0L) {
      Surface(
        color = ObsidianBlack.copy(alpha = 0.85f),
        shape = RoundedCornerShape(50),
        border = BorderStroke(1.dp, GoldPrimary),
      ) {
        Text(
          text = ChipFormatter.formatCompact(seat.currentBet),
          modifier = Modifier.padding(horizontal = 10.dp, vertical = 2.dp),
          fontFamily = JetBrainsMonoFamily,
          fontSize = 11.sp,
          color = GoldBright,
        )
      }
    }

    if (seat.holeCards.isNotEmpty()) {
      Row(
        horizontalArrangement = Arrangement.spacedBy(if (variant == PokerVariant.OMAHA) (-6).dp else 4.dp),
        verticalAlignment = Alignment.Bottom,
      ) {
        seat.holeCards.forEach { card ->
          PokerCardView(
            card = card,
            faceUp = true,
            width = if (variant == PokerVariant.OMAHA) 40.dp else 48.dp,
            height = if (variant == PokerVariant.OMAHA) 56.dp else 66.dp,
            isHighlighted = seat.isWinner || showdown,
          )
        }
      }
    }

    Box {
      Surface(
        color = ElevatedNavy,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(
          width = if (seat.isActiveTurn || seat.isWinner) 1.8.dp else 1.2.dp,
          color = if (seat.isActiveTurn || seat.isWinner) GoldPrimary else GoldBronze,
        ),
        shadowElevation = 6.dp,
      ) {
        Row(
          modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          Column {
            Text(
              text = seat.name,
              style = MaterialTheme.typography.labelLarge,
              color = TextPrimary,
            )
            if (handStrength != null) {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
              ) {
                Icon(
                  imageVector = Icons.Default.AutoAwesome,
                  contentDescription = strings.yourBestHand,
                  tint = EmeraldAction,
                  modifier = Modifier.size(12.dp),
                )
                Text(
                  text = handStrength,
                  style = MaterialTheme.typography.bodySmall,
                  color = EmeraldAction,
                  fontWeight = FontWeight.SemiBold,
                )
              }
            }
          }

          Text(
            text = ChipFormatter.formatFull(seat.stack),
            fontFamily = JetBrainsMonoFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 15.sp,
            color = GoldBright,
          )
        }
      }

      if (seat.isDealer) {
        DealerButtonChip(
          modifier = Modifier
            .align(Alignment.TopEnd)
            .offset(x = 8.dp, y = (-8).dp),
        )
      }
    }
  }
}

@Composable
private fun DealerButtonChip(modifier: Modifier = Modifier) {
  val strings = LocalStrings.current
  Surface(
    modifier = modifier.size(20.dp),
    shape = CircleShape,
    color = GoldBright,
    border = BorderStroke(1.5.dp, ObsidianBlack),
    shadowElevation = 3.dp,
  ) {
    Box(contentAlignment = Alignment.Center) {
      Text(
        text = strings.dealerShort,
        fontFamily = MontserratFamily,
        fontWeight = FontWeight.ExtraBold,
        fontSize = 10.sp,
        color = ObsidianBlack,
      )
    }
  }
}

@Composable
private fun BlindBadgeChip(label: String, modifier: Modifier = Modifier) {
  Surface(
    modifier = modifier,
    shape = RoundedCornerShape(50),
    color = ElevatedNavy,
    border = BorderStroke(1.dp, GoldBronze),
    shadowElevation = 2.dp,
  ) {
    Text(
      text = label,
      modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp),
      fontFamily = MontserratFamily,
      fontWeight = FontWeight.Bold,
      fontSize = 8.sp,
      color = GoldBright,
    )
  }
}

@Composable
private fun TableActionBar(
  session: PokerTableSessionState,
  heroSeat: PokerSeatState?,
  isHeroTurn: Boolean,
  onHeroAction: (PlayerActionType, Long) -> Unit,
  onDealNextHand: () -> Unit,
  onOpenTopUp: () -> Unit,
) {
  val strings = LocalStrings.current
  val toCall = if (heroSeat != null) max(0L, session.currentHighBet - heroSeat.currentBet) else 0L
  val minRaiseTotal = max(
    session.table.bigBlind,
    session.currentHighBet + session.minRaiseIncrement,
  )
  val maxHeroTotal = (heroSeat?.currentBet ?: 0L) + (heroSeat?.stack ?: 0L)
  val sliderMin = min(minRaiseTotal, maxHeroTotal).toFloat()
  val sliderMax = max(sliderMin + 1f, maxHeroTotal.toFloat())
  var selectedRaiseTotal by remember(session.handNumber, session.street, session.currentHighBet) {
    mutableFloatStateOf(sliderMin)
  }

  Surface(
    modifier = Modifier.fillMaxWidth(),
    color = ObsidianBlack.copy(alpha = 0.96f),
    border = BorderStroke(1.dp, BorderNavy),
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 12.dp, vertical = 10.dp),
      verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      if (session.isHandComplete) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          Button(
            onClick = onOpenTopUp,
            modifier = Modifier
              .weight(1f)
              .minimumInteractiveComponentSize()
              .height(48.dp)
              .testTag("table_rebuy_btn"),
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(
              containerColor = ElevatedNavy,
              contentColor = GoldBright,
            ),
            border = BorderStroke(1.dp, GoldBronze),
          ) {
            Text(text = strings.rebuyChips, style = MaterialTheme.typography.labelLarge)
          }

          Button(
            onClick = onDealNextHand,
            modifier = Modifier
              .weight(1.4f)
              .minimumInteractiveComponentSize()
              .height(48.dp)
              .testTag("table_next_hand_btn"),
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(
              containerColor = GoldPrimary,
              contentColor = ObsidianBlack,
            ),
          ) {
            Text(text = strings.newHand, style = MaterialTheme.typography.labelLarge)
          }
        }
      } else if (isHeroTurn && heroSeat != null) {
        // Quick Bet Presets + Slider
        if (heroSeat.stack > toCall) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            val halfPot = (heroSeat.currentBet + toCall + session.pot / 2).coerceIn(sliderMin.toLong(), maxHeroTotal)
            val fullPot = (heroSeat.currentBet + toCall + session.pot).coerceIn(sliderMin.toLong(), maxHeroTotal)
            PresetChipButton("Min") { selectedRaiseTotal = sliderMin }
            PresetChipButton("1/2 Pot") { selectedRaiseTotal = halfPot.toFloat() }
            PresetChipButton("Pot") { selectedRaiseTotal = fullPot.toFloat() }
            PresetChipButton(strings.allIn) { selectedRaiseTotal = maxHeroTotal.toFloat() }
          }

          Slider(
            value = selectedRaiseTotal.coerceIn(sliderMin, sliderMax),
            onValueChange = { selectedRaiseTotal = it },
            valueRange = sliderMin..sliderMax,
            colors = SliderDefaults.colors(
              thumbColor = GoldBright,
              activeTrackColor = GoldPrimary,
              inactiveTrackColor = ElevatedNavy,
            ),
            modifier = Modifier
              .fillMaxWidth()
              .height(28.dp),
          )
        }

        // Primary Fold / Check-Call / Raise Row
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          Button(
            onClick = { onHeroAction(PlayerActionType.FOLD, 0L) },
            modifier = Modifier
              .weight(1f)
              .minimumInteractiveComponentSize()
              .height(48.dp)
              .testTag("action_fold_button"),
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(
              containerColor = CrimsonAction,
              contentColor = TextPrimary,
            ),
          ) {
            Text(text = strings.fold, style = MaterialTheme.typography.labelLarge, maxLines = 1)
          }

          val callLabel = when {
            toCall == 0L -> strings.check
            toCall >= heroSeat.stack -> "${strings.allIn} ${ChipFormatter.formatCompact(heroSeat.stack)}"
            else -> "${strings.call} ${ChipFormatter.formatCompact(toCall)}"
          }
          Button(
            onClick = {
              if (toCall == 0L) onHeroAction(PlayerActionType.CHECK, 0L)
              else onHeroAction(PlayerActionType.CALL, 0L)
            },
            modifier = Modifier
              .weight(1.2f)
              .minimumInteractiveComponentSize()
              .height(48.dp)
              .testTag("action_call_check_button"),
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(
              containerColor = EmeraldAction,
              contentColor = ObsidianBlack,
            ),
          ) {
            Text(
              text = callLabel,
              style = MaterialTheme.typography.labelLarge,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
          }

          if (heroSeat.stack > toCall) {
            val targetAmount = selectedRaiseTotal.toLong().coerceIn(sliderMin.toLong(), maxHeroTotal)
            val isAllInBet = targetAmount >= maxHeroTotal
            val verb = when {
              isAllInBet -> strings.allIn
              session.currentHighBet == 0L -> strings.bet
              else -> strings.raise
            }
            Button(
              onClick = {
                if (isAllInBet) {
                  onHeroAction(PlayerActionType.ALL_IN, maxHeroTotal)
                } else {
                  val type = if (session.currentHighBet == 0L) PlayerActionType.BET else PlayerActionType.RAISE
                  onHeroAction(type, targetAmount)
                }
              },
              modifier = Modifier
                .weight(1.25f)
                .minimumInteractiveComponentSize()
                .height(48.dp)
                .testTag("action_raise_button"),
              shape = RoundedCornerShape(12.dp),
              colors = ButtonDefaults.buttonColors(
                containerColor = if (isAllInBet) AmberRaise else GoldPrimary,
                contentColor = ObsidianBlack,
              ),
            ) {
              Text(
                text = "$verb ${ChipFormatter.formatCompact(targetAmount)}",
                style = MaterialTheme.typography.labelLarge,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
            }
          }
        }
      } else {
        Box(
          modifier = Modifier
            .fillMaxWidth()
            .height(48.dp),
          contentAlignment = Alignment.Center,
        ) {
          Text(
            text = "${strings.waitingForPlayers}...",
            style = MaterialTheme.typography.bodyMedium,
            color = TextSecondary,
          )
        }
      }
    }
  }
}

@Composable
private fun PresetChipButton(
  label: String,
  onClick: () -> Unit,
) {
  Surface(
    modifier = Modifier
      .clip(RoundedCornerShape(8.dp))
      .clickable(onClick = onClick),
    color = ElevatedNavy,
    shape = RoundedCornerShape(8.dp),
    border = BorderStroke(1.dp, BorderNavy),
  ) {
    Text(
      text = label,
      modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
      style = MaterialTheme.typography.labelSmall,
      color = GoldBright,
    )
  }
}

@Composable
private fun BuyInModalDialog(
  table: com.example.domain.model.PokerTableSummary,
  wallet: WalletBalance,
  onDismiss: () -> Unit,
  onConfirmBuyIn: (Long) -> Unit,
) {
  val strings = LocalStrings.current
  val available = when (table.currency) {
    ChipCurrency.REGULAR -> wallet.regularChips
    ChipCurrency.CLUB -> wallet.clubChips
    ChipCurrency.BONUS -> wallet.bonusChips
  }
  val currencyColor = when (table.currency) {
    ChipCurrency.REGULAR -> GoldPrimary
    ChipCurrency.CLUB -> ClubChipViolet
    ChipCurrency.BONUS -> BonusChipCyan
  }
  val minBuy = table.minBuyIn.toFloat()
  val maxBuy = max(minBuy + 100f, min(table.maxBuyIn, available.coerceAtLeast(table.minBuyIn)).toFloat())
  var selectedBuyIn by remember { mutableFloatStateOf((minBuy + maxBuy) / 2f) }

  Dialog(onDismissRequest = onDismiss) {
    Surface(
      modifier = Modifier
        .fillMaxWidth()
        .widthIn(max = 420.dp),
      color = DeepNavyCard,
      shape = RoundedCornerShape(20.dp),
      border = BorderStroke(1.2.dp, GoldBronze),
    ) {
      Column(
        modifier = Modifier.padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Text(
            text = strings.buyInModalTitle,
            style = MaterialTheme.typography.headlineSmall,
            color = TextPrimary,
          )
          IconButton(onClick = onDismiss) {
            Icon(
              imageVector = Icons.Default.Close,
              contentDescription = strings.cancel,
              tint = TextSecondary,
            )
          }
        }

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
        ) {
          Text(
            text = strings.availableBalance,
            style = MaterialTheme.typography.bodyMedium,
            color = TextSecondary,
          )
          Text(
            text = ChipFormatter.formatFull(available),
            fontFamily = JetBrainsMonoFamily,
            fontWeight = FontWeight.Bold,
            color = currencyColor,
          )
        }

        Surface(
          color = ObsidianBlack,
          shape = RoundedCornerShape(12.dp),
          border = BorderStroke(1.dp, BorderNavy),
        ) {
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .padding(horizontal = 14.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Text(text = strings.buyInLabel, style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
            Text(
              text = ChipFormatter.formatFull(selectedBuyIn.toLong()),
              fontFamily = JetBrainsMonoFamily,
              fontWeight = FontWeight.Bold,
              fontSize = 18.sp,
              color = GoldBright,
            )
          }
        }

        Slider(
          value = selectedBuyIn.coerceIn(minBuy, maxBuy),
          onValueChange = { selectedBuyIn = it },
          valueRange = minBuy..maxBuy,
          colors = SliderDefaults.colors(
            thumbColor = GoldBright,
            activeTrackColor = GoldPrimary,
            inactiveTrackColor = ElevatedNavy,
          ),
        )

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          Button(
            onClick = { selectedBuyIn = minBuy },
            modifier = Modifier.weight(1f),
            colors = ButtonDefaults.buttonColors(containerColor = ElevatedNavy, contentColor = TextPrimary),
            shape = RoundedCornerShape(10.dp),
          ) {
            Text("${strings.minLabel} (${ChipFormatter.formatCompact(minBuy.toLong())})")
          }
          Button(
            onClick = { selectedBuyIn = maxBuy },
            modifier = Modifier.weight(1f),
            colors = ButtonDefaults.buttonColors(containerColor = ElevatedNavy, contentColor = TextPrimary),
            shape = RoundedCornerShape(10.dp),
          ) {
            Text("${strings.maxLabel} (${ChipFormatter.formatCompact(maxBuy.toLong())})")
          }
        }

        Button(
          onClick = { onConfirmBuyIn(selectedBuyIn.toLong()) },
          modifier = Modifier
            .fillMaxWidth()
            .minimumInteractiveComponentSize()
            .height(48.dp)
            .testTag("confirm_buyin_button"),
          shape = RoundedCornerShape(12.dp),
          colors = ButtonDefaults.buttonColors(
            containerColor = EmeraldAction,
            contentColor = ObsidianBlack,
          ),
        ) {
          Text(
            text = "${strings.confirmBuyIn} (${ChipFormatter.formatFull(selectedBuyIn.toLong())})",
            style = MaterialTheme.typography.labelLarge,
          )
        }
      }
    }
  }
}
