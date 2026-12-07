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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Casino
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Stars
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.core.i18n.AppLanguage
import com.example.core.i18n.LocalStrings
import com.example.core.util.ChipFormatter
import com.example.domain.model.UserProfile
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
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.RegularChipGold
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun ProfileScreen(
  profile: UserProfile,
  wallet: WalletBalance,
  currentLanguage: AppLanguage,
  onSelectLanguage: (AppLanguage) -> Unit,
  onUpdateDisplayName: (String) -> Unit,
  onClaimDailyBonus: () -> Unit,
  onConvertBonusToRegular: (Long) -> Unit,
  modifier: Modifier = Modifier,
) {
  val strings = LocalStrings.current
  var isEditingName by remember { mutableStateOf(false) }
  var aliasDraft by remember(profile.displayName) { mutableStateOf(profile.displayName) }

  Box(
    modifier = modifier
      .fillMaxSize()
      .background(Brush.verticalGradient(listOf(MidnightNavy, ObsidianBlack))),
    contentAlignment = Alignment.TopCenter,
  ) {
    LazyColumn(
      modifier = Modifier
        .fillMaxSize()
        .widthIn(max = 960.dp)
        .testTag("profile_list"),
      contentPadding = PaddingValues(16.dp),
      verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
      // Header + Editable Alias
      item {
        Surface(
          modifier = Modifier.fillMaxWidth(),
          color = DeepNavyCard,
          shape = RoundedCornerShape(20.dp),
          border = BorderStroke(1.2.dp, GoldBronze),
        ) {
          Column(
            modifier = Modifier
              .fillMaxWidth()
              .background(
                Brush.linearGradient(listOf(ElevatedNavy, DeepNavyCard, ObsidianBlack)),
              )
              .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.SpaceBetween,
            ) {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.weight(1f),
              ) {
                Surface(
                  modifier = Modifier.size(54.dp),
                  shape = CircleShape,
                  color = GoldContainer,
                  border = BorderStroke(2.dp, GoldPrimary),
                ) {
                  Box(contentAlignment = Alignment.Center) {
                    Text(
                      text = profile.displayName.take(1).uppercase(),
                      style = MaterialTheme.typography.headlineSmall,
                      color = GoldBright,
                    )
                  }
                }

                Column(modifier = Modifier.weight(1f)) {
                  if (isEditingName) {
                    OutlinedTextField(
                      value = aliasDraft,
                      onValueChange = { aliasDraft = it.take(18) },
                      label = { Text(strings.playerNameLabel) },
                      singleLine = true,
                      colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = GoldPrimary,
                        unfocusedBorderColor = BorderNavy,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary,
                      ),
                    )
                  } else {
                    Text(
                      text = profile.displayName,
                      style = MaterialTheme.typography.headlineSmall,
                      color = TextPrimary,
                      maxLines = 1,
                      overflow = TextOverflow.Ellipsis,
                    )
                    Row(
                      verticalAlignment = Alignment.CenterVertically,
                      horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                      Icon(
                        imageVector = Icons.Default.WorkspacePremium,
                        contentDescription = null,
                        tint = GoldPrimary,
                        modifier = Modifier.size(16.dp),
                      )
                      Text(
                        text = "${profile.vipTitle} • Lvl ${profile.level}",
                        style = MaterialTheme.typography.bodySmall,
                        color = GoldBright,
                      )
                    }
                  }
                }
              }

              IconButton(
                onClick = {
                  if (isEditingName) {
                    onUpdateDisplayName(aliasDraft)
                    isEditingName = false
                  } else {
                    isEditingName = true
                  }
                },
                modifier = Modifier.testTag("profile_edit_name_btn"),
              ) {
                Icon(
                  imageVector = if (isEditingName) Icons.Default.Check else Icons.Default.Edit,
                  contentDescription = strings.playerNameLabel,
                  tint = GoldPrimary,
                )
              }
            }

            Row(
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
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary,
              )
            }
          }
        }
      }

      // Separate Virtual Chip Wallets + Bonus Redemption
      item {
        Surface(
          modifier = Modifier.fillMaxWidth(),
          color = DeepNavyCard,
          shape = RoundedCornerShape(18.dp),
          border = BorderStroke(1.dp, BorderNavy),
        ) {
          Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            Text(
              text = strings.walletBreakdownTitle,
              style = MaterialTheme.typography.titleMedium,
              color = GoldBright,
            )

            WalletDetailRow(
              title = strings.regularChips,
              amount = wallet.regularChips,
              accent = RegularChipGold,
              icon = Icons.Default.Casino,
            )
            WalletDetailRow(
              title = strings.clubChips,
              amount = wallet.clubChips,
              accent = ClubChipViolet,
              icon = Icons.Default.Groups,
            )
            WalletDetailRow(
              title = strings.bonusChips,
              amount = wallet.bonusChips,
              accent = BonusChipCyan,
              icon = Icons.Default.Stars,
            )

            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
              Button(
                onClick = onClaimDailyBonus,
                enabled = !profile.dailyBonusClaimed,
                modifier = Modifier
                  .weight(1f)
                  .minimumInteractiveComponentSize()
                  .height(44.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                  containerColor = BonusChipCyan,
                  contentColor = ObsidianBlack,
                  disabledContainerColor = ElevatedNavy,
                  disabledContentColor = EmeraldAction,
                ),
              ) {
                Text(
                  text = if (profile.dailyBonusClaimed) strings.bonusClaimed else strings.claimDailyBonus,
                  style = MaterialTheme.typography.labelMedium,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                )
              }

              OutlinedButton(
                onClick = { onConvertBonusToRegular(wallet.bonusChips) },
                enabled = wallet.bonusChips > 0L,
                modifier = Modifier
                  .weight(1f)
                  .minimumInteractiveComponentSize()
                  .height(44.dp)
                  .testTag("redeem_bonus_btn"),
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, GoldPrimary),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = GoldBright),
              ) {
                Icon(
                  imageVector = Icons.Default.SwapHoriz,
                  contentDescription = null,
                  modifier = Modifier.size(16.dp),
                )
                Spacer(modifier = Modifier.size(4.dp))
                Text(
                  text = strings.convertBonusToRegular,
                  style = MaterialTheme.typography.labelSmall,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                )
              }
            }
          }
        }
      }

      // 6-Language Switcher (EN, DE, FR, RU, UK, RO)
      item {
        Surface(
          modifier = Modifier.fillMaxWidth(),
          color = DeepNavyCard,
          shape = RoundedCornerShape(18.dp),
          border = BorderStroke(1.dp, BorderNavy),
        ) {
          Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              Icon(
                imageVector = Icons.Default.Language,
                contentDescription = strings.languageSectionTitle,
                tint = GoldPrimary,
              )
              Text(
                text = strings.languageSectionTitle,
                style = MaterialTheme.typography.titleMedium,
                color = TextPrimary,
              )
            }

            // 2-column grid of all 6 languages
            val rows = AppLanguage.entries.chunked(2)
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
              rows.forEach { pair ->
                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                  pair.forEach { lang ->
                    val selected = lang == currentLanguage
                    Surface(
                      modifier = Modifier
                        .weight(1f)
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(12.dp))
                        .clickable { onSelectLanguage(lang) }
                        .testTag("profile_lang_${lang.code}"),
                      color = if (selected) GoldContainer else ElevatedNavy,
                      shape = RoundedCornerShape(12.dp),
                      border = BorderStroke(1.dp, if (selected) GoldPrimary else BorderNavy),
                    ) {
                      Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                      ) {
                        Row(
                          verticalAlignment = Alignment.CenterVertically,
                          horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                          Text(
                            text = lang.shortCode,
                            style = MaterialTheme.typography.labelLarge,
                            color = GoldPrimary,
                          )
                          Text(
                            text = lang.nativeName,
                            style = MaterialTheme.typography.bodyMedium,
                            color = if (selected) GoldBright else TextPrimary,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                          )
                        }
                        if (selected) {
                          Icon(
                            imageVector = Icons.Default.Check,
                            contentDescription = null,
                            tint = GoldBright,
                            modifier = Modifier.size(16.dp),
                          )
                        }
                      }
                    }
                  }
                }
              }
            }
          }
        }
      }

      // Career Stats Grid
      item {
        Surface(
          modifier = Modifier.fillMaxWidth(),
          color = DeepNavyCard,
          shape = RoundedCornerShape(18.dp),
          border = BorderStroke(1.dp, BorderNavy),
        ) {
          Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            Text(
              text = strings.careerStatsTitle,
              style = MaterialTheme.typography.titleMedium,
              color = TextPrimary,
            )
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
              StatTile(strings.handsPlayed, profile.handsPlayed.toString(), Modifier.weight(1f))
              StatTile(strings.winRate, "${profile.winRatePercent}%", Modifier.weight(1f))
            }
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
              StatTile(strings.tournamentsCashed, profile.tournamentsCashed.toString(), Modifier.weight(1f))
              StatTile(strings.biggestPot, ChipFormatter.formatFull(profile.biggestPotWon), Modifier.weight(1f))
            }
          }
        }
      }
    }
  }
}

@Composable
private fun WalletDetailRow(
  title: String,
  amount: Long,
  accent: Color,
  icon: ImageVector,
) {
  Surface(
    color = ElevatedNavy.copy(alpha = 0.65f),
    shape = RoundedCornerShape(12.dp),
    border = BorderStroke(1.dp, accent.copy(alpha = 0.3f)),
  ) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 12.dp, vertical = 10.dp),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        Icon(imageVector = icon, contentDescription = title, tint = accent, modifier = Modifier.size(20.dp))
        Text(text = title, style = MaterialTheme.typography.bodyLarge, color = TextPrimary)
      }
      Text(
        text = ChipFormatter.formatFull(amount),
        fontFamily = JetBrainsMonoFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 15.sp,
        color = accent,
      )
    }
  }
}

@Composable
private fun StatTile(
  label: String,
  value: String,
  modifier: Modifier = Modifier,
) {
  Surface(
    modifier = modifier,
    color = ElevatedNavy.copy(alpha = 0.65f),
    shape = RoundedCornerShape(12.dp),
    border = BorderStroke(1.dp, BorderNavy),
  ) {
    Column(
      modifier = Modifier.padding(12.dp),
      verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
      Text(text = label, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
      Text(
        text = value,
        fontFamily = JetBrainsMonoFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 16.sp,
        color = GoldBright,
      )
    }
  }
}
