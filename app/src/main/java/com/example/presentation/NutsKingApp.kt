package com.example.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Casino
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.outlined.Casino
import androidx.compose.material.icons.outlined.EmojiEvents
import androidx.compose.material.icons.outlined.Groups
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.core.i18n.LocalStrings
import com.example.core.i18n.stringsFor
import com.example.presentation.components.NutsKingEmblem
import com.example.presentation.components.TopPlatformBar
import com.example.presentation.screens.CashGameScreen
import com.example.presentation.screens.ClubsScreen
import com.example.presentation.screens.LobbyScreen
import com.example.presentation.screens.PokerTableScreen
import com.example.presentation.screens.ProfileScreen
import com.example.presentation.screens.TournamentsScreen
import com.example.ui.theme.ElevatedNavy
import com.example.ui.theme.GoldBright
import com.example.ui.theme.GoldContainer
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.MidnightNavy
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.TextSecondary

object Routes {
  const val LOBBY = "lobby"
  const val CASH_GAME = "cash_game"
  const val TOURNAMENTS = "tournaments"
  const val CLUBS = "clubs"
  const val PROFILE = "profile"
}

private data class NavDestinationItem(
  val route: String,
  val label: String,
  val selectedIcon: ImageVector,
  val unselectedIcon: ImageVector,
  val testTag: String,
)

@Composable
fun NutsKingApp(viewModel: MainViewModel) {
  val language by viewModel.language.collectAsStateWithLifecycle()
  val wallet by viewModel.wallet.collectAsStateWithLifecycle()
  val tables by viewModel.tables.collectAsStateWithLifecycle()
  val tournaments by viewModel.tournaments.collectAsStateWithLifecycle()
  val clubs by viewModel.clubs.collectAsStateWithLifecycle()
  val profile by viewModel.profile.collectAsStateWithLifecycle()
  val variantFilter by viewModel.selectedVariantFilter.collectAsStateWithLifecycle()
  val capacityFilter by viewModel.selectedCapacityFilter.collectAsStateWithLifecycle()
  val selectedClubId by viewModel.selectedClubId.collectAsStateWithLifecycle()
  val clubFeedback by viewModel.clubFeedbackMessage.collectAsStateWithLifecycle()
  val activeSession by viewModel.activeTableSession.collectAsStateWithLifecycle()

  val strings = stringsFor(language)

  CompositionLocalProvider(LocalStrings provides strings) {
    if (activeSession != null) {
      PokerTableScreen(
        session = activeSession!!,
        wallet = wallet,
        onLeaveTable = viewModel::leaveTable,
        onHeroAction = viewModel::performHeroAction,
        onDealNextHand = viewModel::dealNextHand,
        onShowBuyInModal = viewModel::showBuyInModal,
        onTopUpStack = viewModel::topUpHeroStack,
        modifier = Modifier
          .fillMaxSize()
          .background(ObsidianBlack)
          .windowInsetsPadding(WindowInsets.safeDrawing),
      )
      return@CompositionLocalProvider
    }

    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route ?: Routes.LOBBY

    val navItems = listOf(
      NavDestinationItem(Routes.LOBBY, strings.navLobby, Icons.Filled.Home, Icons.Outlined.Home, "nav_lobby"),
      NavDestinationItem(Routes.CASH_GAME, strings.navCashGame, Icons.Filled.Casino, Icons.Outlined.Casino, "nav_cash_game"),
      NavDestinationItem(Routes.TOURNAMENTS, strings.navTournaments, Icons.Filled.EmojiEvents, Icons.Outlined.EmojiEvents, "nav_tournaments"),
      NavDestinationItem(Routes.CLUBS, strings.navClubs, Icons.Filled.Groups, Icons.Outlined.Groups, "nav_clubs"),
      NavDestinationItem(Routes.PROFILE, strings.navProfile, Icons.Filled.Person, Icons.Outlined.Person, "nav_profile"),
    )

    fun navigateTo(route: String) {
      navController.navigate(route) {
        popUpTo(navController.graph.findStartDestination().id) {
          saveState = true
        }
        launchSingleTop = true
        restoreState = true
      }
    }

    BoxWithConstraints(
      modifier = Modifier
        .fillMaxSize()
        .background(MidnightNavy),
    ) {
      val isWideScreen = maxWidth >= 600.dp

      Scaffold(
        containerColor = MidnightNavy,
        contentWindowInsets = WindowInsets.safeDrawing,
        topBar = {
          TopPlatformBar(
            currentLanguage = language,
            wallet = wallet,
            onSelectLanguage = viewModel::setLanguage,
            modifier = Modifier.windowInsetsPadding(WindowInsets.safeDrawing.onlyTop()),
          )
        },
        bottomBar = {
          if (!isWideScreen) {
            NavigationBar(
              containerColor = ObsidianBlack,
              tonalElevation = 0.dp,
            ) {
              navItems.forEach { item ->
                val selected = currentRoute == item.route
                NavigationBarItem(
                  selected = selected,
                  onClick = { navigateTo(item.route) },
                  modifier = Modifier.testTag(item.testTag),
                  icon = {
                    Icon(
                      imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                      contentDescription = item.label,
                    )
                  },
                  label = {
                    Text(
                      text = item.label,
                      maxLines = 1,
                      overflow = TextOverflow.Ellipsis,
                    )
                  },
                  colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = GoldBright,
                    selectedTextColor = GoldBright,
                    indicatorColor = GoldContainer,
                    unselectedIconColor = TextSecondary,
                    unselectedTextColor = TextSecondary,
                  ),
                )
              }
            }
          }
        },
      ) { innerPadding ->
        Row(
          modifier = Modifier
            .fillMaxSize()
            .padding(innerPadding),
        ) {
          if (isWideScreen) {
            NavigationRail(
              modifier = Modifier.fillMaxHeight(),
              containerColor = ObsidianBlack,
              header = {
                NutsKingEmblem(
                  size = 40.dp,
                  modifier = Modifier.padding(vertical = 8.dp),
                )
              },
            ) {
              navItems.forEach { item ->
                val selected = currentRoute == item.route
                NavigationRailItem(
                  selected = selected,
                  onClick = { navigateTo(item.route) },
                  modifier = Modifier.testTag(item.testTag),
                  icon = {
                    Icon(
                      imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                      contentDescription = item.label,
                    )
                  },
                  label = {
                    Text(
                      text = item.label,
                      maxLines = 1,
                      overflow = TextOverflow.Ellipsis,
                    )
                  },
                  colors = NavigationRailItemDefaults.colors(
                    selectedIconColor = GoldBright,
                    selectedTextColor = GoldBright,
                    indicatorColor = GoldContainer,
                    unselectedIconColor = TextSecondary,
                    unselectedTextColor = TextSecondary,
                  ),
                )
              }
            }
          }

          Box(modifier = Modifier.weight(1f).fillMaxSize()) {
            NavHost(
              navController = navController,
              startDestination = Routes.LOBBY,
            ) {
              composable(Routes.LOBBY) {
                LobbyScreen(
                  wallet = wallet,
                  profile = profile,
                  tables = tables,
                  isWideScreen = isWideScreen,
                  onClaimDailyBonus = viewModel::claimDailyBonus,
                  onOpenTable = viewModel::openTable,
                  onNavigateToCashGame = { navigateTo(Routes.CASH_GAME) },
                  onNavigateToTournaments = { navigateTo(Routes.TOURNAMENTS) },
                  onNavigateToClubs = { navigateTo(Routes.CLUBS) },
                  onNavigateToProfile = { navigateTo(Routes.PROFILE) },
                )
              }
              composable(Routes.CASH_GAME) {
                CashGameScreen(
                  tables = tables,
                  selectedVariant = variantFilter,
                  selectedCapacity = capacityFilter,
                  isWideScreen = isWideScreen,
                  onSelectVariant = viewModel::setVariantFilter,
                  onSelectCapacity = viewModel::setCapacityFilter,
                  onResetFilters = viewModel::resetCashFilters,
                  onOpenTable = viewModel::openTable,
                )
              }
              composable(Routes.TOURNAMENTS) {
                TournamentsScreen(
                  tournaments = tournaments,
                  onToggleRegister = viewModel::toggleTournamentRegistration,
                  onOpenTournamentTable = viewModel::openTournamentTable,
                )
              }
              composable(Routes.CLUBS) {
                ClubsScreen(
                  clubs = clubs,
                  selectedClubId = selectedClubId,
                  allTables = tables,
                  feedbackMessage = clubFeedback,
                  onSelectClub = viewModel::selectClub,
                  onSwitchDemoRole = viewModel::switchClubDemoRole,
                  onUpdateMemberRole = viewModel::updateMemberRole,
                  onAwardClubChips = { clubId, memberId, amount, note ->
                    viewModel.awardClubChips(
                      clubId = clubId,
                      memberId = memberId,
                      amount = amount,
                      note = note,
                      successMsg = strings.chipAwardSuccess,
                      failMsg = strings.insufficientTreasury,
                    )
                  },
                  onClearFeedback = viewModel::clearClubFeedback,
                  onOpenTable = viewModel::openTable,
                )
              }
              composable(Routes.PROFILE) {
                ProfileScreen(
                  profile = profile,
                  wallet = wallet,
                  currentLanguage = language,
                  onSelectLanguage = viewModel::setLanguage,
                  onUpdateDisplayName = viewModel::updateDisplayName,
                  onClaimDailyBonus = viewModel::claimDailyBonus,
                  onConvertBonusToRegular = viewModel::convertBonusToRegular,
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
private fun WindowInsets.onlyTop(): WindowInsets {
  return this.only(WindowInsetsSides.Top + WindowInsetsSides.Horizontal)
}
