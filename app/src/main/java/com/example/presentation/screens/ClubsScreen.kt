package com.example.presentation.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.ManageAccounts
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.core.i18n.AppStrings
import com.example.core.i18n.LocalStrings
import com.example.core.util.ChipFormatter
import com.example.domain.model.ClubChipTransfer
import com.example.domain.model.ClubMember
import com.example.domain.model.ClubRole
import com.example.domain.model.PokerClub
import com.example.domain.model.PokerTableSummary
import com.example.presentation.components.PokerTableCard
import com.example.presentation.components.TagPill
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
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun ClubsScreen(
  clubs: List<PokerClub>,
  selectedClubId: String,
  allTables: List<PokerTableSummary>,
  feedbackMessage: String?,
  onSelectClub: (String) -> Unit,
  onSwitchDemoRole: (String, ClubRole) -> Unit,
  onUpdateMemberRole: (String, String, ClubRole) -> Unit,
  onAwardClubChips: (clubId: String, memberId: String, amount: Long, note: String) -> Unit,
  onClearFeedback: () -> Unit,
  onOpenTable: (PokerTableSummary) -> Unit,
  modifier: Modifier = Modifier,
) {
  val strings = LocalStrings.current
  val activeClub = clubs.firstOrNull { it.id == selectedClubId } ?: clubs.firstOrNull() ?: return
  val clubTables = allTables.filter { it.clubId == activeClub.id }
  var showAwardDialog by remember { mutableStateOf(false) }

  Box(
    modifier = modifier
      .fillMaxSize()
      .background(Brush.verticalGradient(listOf(MidnightNavy, ObsidianBlack))),
    contentAlignment = Alignment.TopCenter,
  ) {
    LazyColumn(
      modifier = Modifier
        .fillMaxSize()
        .widthIn(max = 980.dp),
      contentPadding = PaddingValues(16.dp),
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      item {
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
          Text(
            text = strings.clubsTitle,
            style = MaterialTheme.typography.headlineMedium,
            color = TextPrimary,
          )
          Text(
            text = strings.clubsSubtitle,
            style = MaterialTheme.typography.bodyMedium,
            color = TextSecondary,
          )
        }
      }

      // Club Switcher Tabs
      item {
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          clubs.forEach { club ->
            FilterChip(
              selected = club.id == activeClub.id,
              onClick = { onSelectClub(club.id) },
              modifier = Modifier.testTag("club_tab_${club.id}"),
              label = { Text(club.name, style = MaterialTheme.typography.labelMedium) },
              colors = FilterChipDefaults.filterChipColors(
                containerColor = ElevatedNavy,
                labelColor = TextSecondary,
                selectedContainerColor = ClubChipViolet.copy(alpha = 0.22f),
                selectedLabelColor = GoldBright,
              ),
              border = FilterChipDefaults.filterChipBorder(
                enabled = true,
                selected = club.id == activeClub.id,
                borderColor = BorderNavy,
                selectedBorderColor = ClubChipViolet,
              ),
            )
          }
        }
      }

      // Feedback banner
      item {
        AnimatedVisibility(visible = feedbackMessage != null) {
          Surface(
            color = EmeraldAction.copy(alpha = 0.16f),
            shape = RoundedCornerShape(12.dp),
            border = BorderStroke(1.dp, EmeraldAction),
          ) {
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 10.dp),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Text(
                text = feedbackMessage.orEmpty(),
                style = MaterialTheme.typography.labelLarge,
                color = EmeraldAction,
              )
              IconButton(onClick = onClearFeedback, modifier = Modifier.size(28.dp)) {
                Icon(
                  imageVector = Icons.Default.Close,
                  contentDescription = strings.cancel,
                  tint = TextPrimary,
                  modifier = Modifier.size(16.dp),
                )
              }
            }
          }
        }
      }

      // Active Club Hero + Treasury + Owner Award Chips CTA
      item {
        Surface(
          modifier = Modifier.fillMaxWidth(),
          color = DeepNavyCard,
          shape = RoundedCornerShape(20.dp),
          border = BorderStroke(1.2.dp, ClubChipViolet.copy(alpha = 0.7f)),
        ) {
          Column(
            modifier = Modifier
              .fillMaxWidth()
              .background(
                Brush.linearGradient(
                  listOf(ElevatedNavy, DeepNavyCard, ObsidianBlack),
                ),
              )
              .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.weight(1f),
              ) {
                Surface(
                  color = ClubChipViolet.copy(alpha = 0.22f),
                  shape = CircleShape,
                  border = BorderStroke(1.dp, ClubChipViolet),
                ) {
                  Icon(
                    imageVector = Icons.Default.Groups,
                    contentDescription = activeClub.name,
                    tint = ClubChipViolet,
                    modifier = Modifier
                      .padding(10.dp)
                      .size(22.dp),
                  )
                }
                Column {
                  Text(
                    text = activeClub.name,
                    style = MaterialTheme.typography.titleMedium,
                    color = TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                  )
                  Text(
                    text = "ID: ${activeClub.clubCode} • ${roleLabel(activeClub.myRole, strings)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = GoldBright,
                  )
                }
              }

              TagPill(
                text = roleLabel(activeClub.myRole, strings),
                backgroundColor = roleColor(activeClub.myRole).copy(alpha = 0.18f),
                textColor = roleColor(activeClub.myRole),
              )
            }

            Text(
              text = activeClub.description,
              style = MaterialTheme.typography.bodyMedium,
              color = TextSecondary,
            )

            // Club Treasury Display
            Surface(
              color = ObsidianBlack.copy(alpha = 0.7f),
              shape = RoundedCornerShape(14.dp),
              border = BorderStroke(1.dp, BorderNavy),
            ) {
              Row(
                modifier = Modifier
                  .fillMaxWidth()
                  .padding(14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Column {
                  Text(
                    text = strings.clubTreasury,
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary,
                  )
                  Text(
                    text = ChipFormatter.formatFull(activeClub.treasuryClubChips),
                    fontFamily = JetBrainsMonoFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 20.sp,
                    color = ClubChipViolet,
                  )
                }

                Button(
                  onClick = { showAwardDialog = true },
                  enabled = activeClub.myRole.canAwardClubChips,
                  modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .height(46.dp)
                    .testTag("award_club_chips_button"),
                  shape = RoundedCornerShape(12.dp),
                  colors = ButtonDefaults.buttonColors(
                    containerColor = GoldPrimary,
                    contentColor = ObsidianBlack,
                    disabledContainerColor = ElevatedNavy,
                    disabledContentColor = TextSecondary,
                  ),
                ) {
                  Icon(
                    imageVector = Icons.Default.CardGiftcard,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                  )
                  Spacer(modifier = Modifier.size(6.dp))
                  Text(
                    text = strings.awardClubChips,
                    style = MaterialTheme.typography.labelLarge,
                    maxLines = 1,
                  )
                }
              }
            }

            if (!activeClub.myRole.canAwardClubChips) {
              Text(
                text = strings.ownerOnlyNotice,
                style = MaterialTheme.typography.bodySmall,
                color = GoldPrimary,
              )
            }

            // Role Switcher (Owner, Manager, Agent, Player) for demonstrating hierarchy
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
              Text(
                text = strings.previewRoleLabel,
                style = MaterialTheme.typography.labelSmall,
                color = TextSecondary,
              )
              Row(
                modifier = Modifier
                  .fillMaxWidth()
                  .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
              ) {
                ClubRole.entries.forEach { role ->
                  val selected = activeClub.myRole == role
                  Surface(
                    modifier = Modifier
                      .clip(RoundedCornerShape(8.dp))
                      .clickable { onSwitchDemoRole(activeClub.id, role) }
                      .testTag("switch_role_${role.name.lowercase()}"),
                    color = if (selected) roleColor(role).copy(alpha = 0.22f) else ElevatedNavy,
                    shape = RoundedCornerShape(8.dp),
                    border = BorderStroke(
                      1.dp,
                      if (selected) roleColor(role) else BorderNavy,
                    ),
                  ) {
                    Text(
                      text = roleLabel(role, strings),
                      modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                      style = MaterialTheme.typography.labelMedium,
                      color = if (selected) roleColor(role) else TextSecondary,
                    )
                  }
                }
              }
            }
          }
        }
      }

      // Club Tables
      if (clubTables.isNotEmpty()) {
        item {
          Text(
            text = strings.clubTables,
            style = MaterialTheme.typography.titleMedium,
            color = TextPrimary,
          )
        }
        items(clubTables, key = { it.id }) { tbl ->
          PokerTableCard(
            table = tbl,
            onJoinClick = { onOpenTable(tbl) },
          )
        }
      }

      // Club Hierarchy & Members
      item {
        Text(
          text = strings.clubMembers,
          style = MaterialTheme.typography.titleMedium,
          color = TextPrimary,
        )
      }

      items(activeClub.members, key = { it.id }) { member ->
        ClubMemberRow(
          member = member,
          canManageRoles = activeClub.myRole == ClubRole.OWNER && !member.isHero,
          onChangeRole = { newRole -> onUpdateMemberRole(activeClub.id, member.id, newRole) },
        )
      }

      // Recent Club Chip Awards
      if (activeClub.recentTransfers.isNotEmpty()) {
        item {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            modifier = Modifier.padding(top = 4.dp),
          ) {
            Icon(
              imageVector = Icons.Default.History,
              contentDescription = null,
              tint = GoldPrimary,
              modifier = Modifier.size(18.dp),
            )
            Text(
              text = strings.recentChipAwards,
              style = MaterialTheme.typography.titleMedium,
              color = TextPrimary,
            )
          }
        }
        items(activeClub.recentTransfers, key = { it.id }) { tx ->
          TransferHistoryCard(tx = tx)
        }
      }
    }
  }

  if (showAwardDialog) {
    AwardClubChipsDialog(
      club = activeClub,
      onDismiss = { showAwardDialog = false },
      onConfirm = { memberId, amount, note ->
        onAwardClubChips(activeClub.id, memberId, amount, note)
        showAwardDialog = false
      },
    )
  }
}

@Composable
private fun ClubMemberRow(
  member: ClubMember,
  canManageRoles: Boolean,
  onChangeRole: (ClubRole) -> Unit,
) {
  val strings = LocalStrings.current
  val rColor = roleColor(member.role)
  var roleMenuExpanded by remember { mutableStateOf(false) }

  Surface(
    modifier = Modifier.fillMaxWidth(),
    color = DeepNavyCard,
    shape = RoundedCornerShape(14.dp),
    border = BorderStroke(1.dp, if (member.isHero) GoldBronze.copy(alpha = 0.7f) else BorderNavy),
  ) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(12.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween,
    ) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier.weight(1f),
      ) {
        Box(
          modifier = Modifier
            .size(38.dp)
            .clip(CircleShape)
            .background(rColor.copy(alpha = 0.16f)),
          contentAlignment = Alignment.Center,
        ) {
          Text(
            text = member.displayName.take(1).uppercase(),
            fontWeight = FontWeight.Bold,
            color = rColor,
          )
        }

        Column {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            Text(
              text = member.displayName,
              style = MaterialTheme.typography.titleSmall,
              color = TextPrimary,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
            TagPill(
              text = roleLabel(member.role, strings),
              backgroundColor = rColor.copy(alpha = 0.16f),
              textColor = rColor,
            )
          }
          Text(
            text = buildString {
              append("${member.weeklyHands} hands")
              if (member.agentName != null) append(" • Agent: ${member.agentName}")
            },
            style = MaterialTheme.typography.bodySmall,
            color = TextSecondary,
          )
        }
      }

      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
      ) {
        Column(horizontalAlignment = Alignment.End) {
          Text(
            text = ChipFormatter.formatFull(member.clubChipBalance),
            fontFamily = JetBrainsMonoFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 13.sp,
            color = ClubChipViolet,
          )
          Text(
            text = strings.clubChips,
            style = MaterialTheme.typography.bodySmall,
            fontSize = 10.sp,
            color = TextSecondary,
          )
        }

        if (canManageRoles) {
          Box {
            IconButton(onClick = { roleMenuExpanded = true }) {
              Icon(
                imageVector = Icons.Default.ManageAccounts,
                contentDescription = strings.changeRole,
                tint = GoldPrimary,
              )
            }
            DropdownMenu(
              expanded = roleMenuExpanded,
              onDismissRequest = { roleMenuExpanded = false },
              containerColor = ElevatedNavy,
            ) {
              listOf(ClubRole.MANAGER, ClubRole.AGENT, ClubRole.PLAYER).forEach { role ->
                DropdownMenuItem(
                  text = { Text(roleLabel(role, strings), color = TextPrimary) },
                  onClick = {
                    onChangeRole(role)
                    roleMenuExpanded = false
                  },
                )
              }
            }
          }
        }
      }
    }
  }
}

@Composable
private fun TransferHistoryCard(tx: ClubChipTransfer) {
  Surface(
    modifier = Modifier.fillMaxWidth(),
    color = ElevatedNavy.copy(alpha = 0.6f),
    shape = RoundedCornerShape(12.dp),
    border = BorderStroke(1.dp, BorderNavy),
  ) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(12.dp),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Column(modifier = Modifier.weight(1f)) {
        Text(
          text = "${tx.awardedBy} -> ${tx.recipientName}",
          style = MaterialTheme.typography.titleSmall,
          color = TextPrimary,
        )
        Text(
          text = "${tx.note} • ${tx.timestampLabel}",
          style = MaterialTheme.typography.bodySmall,
          color = TextSecondary,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      }
      Text(
        text = "+${ChipFormatter.formatFull(tx.amount)}",
        fontFamily = JetBrainsMonoFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 14.sp,
        color = EmeraldAction,
      )
    }
  }
}

@Composable
private fun AwardClubChipsDialog(
  club: PokerClub,
  onDismiss: () -> Unit,
  onConfirm: (memberId: String, amount: Long, note: String) -> Unit,
) {
  val strings = LocalStrings.current
  val defaultMember = club.members.firstOrNull { !it.isHero } ?: club.members.first()
  var selectedMemberId by remember { mutableStateOf(defaultMember.id) }
  var amountInput by remember { mutableStateOf("10000") }
  var noteInput by remember { mutableStateOf("") }

  val parsedAmount = amountInput.filter { it.isDigit() }.toLongOrNull() ?: 0L

  Dialog(onDismissRequest = onDismiss) {
    Surface(
      modifier = Modifier
        .fillMaxWidth()
        .widthIn(max = 460.dp),
      color = DeepNavyCard,
      shape = RoundedCornerShape(22.dp),
      border = BorderStroke(1.2.dp, GoldPrimary),
    ) {
      Column(
        modifier = Modifier.padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Icon(
              imageVector = Icons.Default.VerifiedUser,
              contentDescription = null,
              tint = GoldPrimary,
            )
            Text(
              text = strings.awardClubChips,
              style = MaterialTheme.typography.titleMedium,
              color = GoldBright,
            )
          }
          IconButton(onClick = onDismiss) {
            Icon(
              imageVector = Icons.Default.Close,
              contentDescription = strings.cancel,
              tint = TextSecondary,
            )
          }
        }

        Text(
          text = strings.awardChipsDesc,
          style = MaterialTheme.typography.bodySmall,
          color = TextSecondary,
        )

        Text(
          text = strings.selectPlayer,
          style = MaterialTheme.typography.labelMedium,
          color = TextPrimary,
        )

        Row(
          modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          club.members.forEach { member ->
            val selected = member.id == selectedMemberId
            Surface(
              modifier = Modifier
                .clip(RoundedCornerShape(10.dp))
                .clickable { selectedMemberId = member.id }
                .testTag("award_select_member_${member.id}"),
              color = if (selected) GoldContainer else ElevatedNavy,
              shape = RoundedCornerShape(10.dp),
              border = BorderStroke(1.dp, if (selected) GoldPrimary else BorderNavy),
            ) {
              Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)) {
                Text(
                  text = member.displayName,
                  style = MaterialTheme.typography.labelMedium,
                  color = if (selected) GoldBright else TextPrimary,
                )
                Text(
                  text = "${roleLabel(member.role, strings)} • ${ChipFormatter.formatCompact(member.clubChipBalance)}",
                  style = MaterialTheme.typography.bodySmall,
                  fontSize = 10.sp,
                  color = TextSecondary,
                )
              }
            }
          }
        }

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          listOf(1_000L, 5_000L, 10_000L, 25_000L).forEach { preset ->
            Surface(
              modifier = Modifier
                .weight(1f)
                .clip(RoundedCornerShape(8.dp))
                .clickable { amountInput = preset.toString() },
              color = ElevatedNavy,
              shape = RoundedCornerShape(8.dp),
              border = BorderStroke(1.dp, BorderNavy),
            ) {
              Text(
                text = "+${ChipFormatter.formatCompact(preset)}",
                modifier = Modifier.padding(vertical = 8.dp),
                textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                style = MaterialTheme.typography.labelSmall,
                color = GoldBright,
              )
            }
          }
        }

        OutlinedTextField(
          value = amountInput,
          onValueChange = { amountInput = it.filter { ch -> ch.isDigit() }.take(9) },
          label = { Text(strings.chipAmount) },
          keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
          singleLine = true,
          modifier = Modifier
            .fillMaxWidth()
            .testTag("award_chip_amount_input"),
          colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = GoldPrimary,
            unfocusedBorderColor = BorderNavy,
            focusedTextColor = TextPrimary,
            unfocusedTextColor = TextPrimary,
            focusedLabelColor = GoldPrimary,
            unfocusedLabelColor = TextSecondary,
          ),
        )

        OutlinedTextField(
          value = noteInput,
          onValueChange = { noteInput = it.take(60) },
          label = { Text(strings.awardNoteHint) },
          singleLine = true,
          modifier = Modifier.fillMaxWidth(),
          colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = GoldPrimary,
            unfocusedBorderColor = BorderNavy,
            focusedTextColor = TextPrimary,
            unfocusedTextColor = TextPrimary,
            focusedLabelColor = GoldPrimary,
            unfocusedLabelColor = TextSecondary,
          ),
        )

        Button(
          onClick = { onConfirm(selectedMemberId, parsedAmount, noteInput) },
          enabled = parsedAmount > 0L && parsedAmount <= club.treasuryClubChips,
          modifier = Modifier
            .fillMaxWidth()
            .minimumInteractiveComponentSize()
            .height(48.dp)
            .testTag("confirm_award_club_chips_btn"),
          shape = RoundedCornerShape(12.dp),
          colors = ButtonDefaults.buttonColors(
            containerColor = GoldPrimary,
            contentColor = ObsidianBlack,
          ),
        ) {
          Text(
            text = "${strings.confirmAward} (${ChipFormatter.formatCompact(parsedAmount)})",
            style = MaterialTheme.typography.labelLarge,
          )
        }
      }
    }
  }
}

private fun roleLabel(role: ClubRole, strings: AppStrings): String = when (role) {
  ClubRole.OWNER -> strings.roleOwner
  ClubRole.MANAGER -> strings.roleManager
  ClubRole.AGENT -> strings.roleAgent
  ClubRole.PLAYER -> strings.rolePlayer
}

private fun roleColor(role: ClubRole): Color = when (role) {
  ClubRole.OWNER -> GoldPrimary
  ClubRole.MANAGER -> BonusChipCyan
  ClubRole.AGENT -> EmeraldAction
  ClubRole.PLAYER -> ClubChipViolet
}
