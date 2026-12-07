package com.example

import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToNode
import androidx.test.core.app.ApplicationProvider
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class ExampleRobolectricTest {

  @get:Rule
  val composeTestRule = createAndroidComposeRule<MainActivity>()

  @Test
  fun readStringFromContext() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val appName = context.getString(R.string.app_name)
    assertEquals("NUTS_KING PRO", appName)
  }

  @Test
  fun mainActivityLaunchesAndNavigatesAllScreensAndPokerTable() {
    // Lobby screen loads with Play Now and Daily Bonus buttons
    composeTestRule.onNodeWithTag("lobby_play_now_button").assertIsDisplayed()
    composeTestRule.onNodeWithTag("lobby_daily_bonus_button").assertIsDisplayed()

    // Navigate across all 5 main tabs
    composeTestRule.onNodeWithTag("nav_cash_game").performClick()
    composeTestRule.onNodeWithTag("filter_seats_6").assertIsDisplayed()

    composeTestRule.onNodeWithTag("nav_tournaments").performClick()
    composeTestRule.onNodeWithTag("tournament_card_trn_crown_main").assertIsDisplayed()

    composeTestRule.onNodeWithTag("nav_clubs").performClick()
    composeTestRule.onNodeWithTag("club_tab_club_crown").assertIsDisplayed()
    composeTestRule.onNodeWithTag("award_club_chips_button").performScrollTo().assertIsDisplayed()

    composeTestRule.onNodeWithTag("nav_profile").performClick()
    composeTestRule.onNodeWithTag("profile_list").performScrollToNode(hasTestTag("profile_lang_ro"))
    composeTestRule.onNodeWithTag("profile_lang_ro").assertIsDisplayed()
    composeTestRule.onNodeWithTag("profile_lang_ro").performClick()

    // Return to Lobby and launch Play Now 6-player Texas Hold'em table
    composeTestRule.onNodeWithTag("nav_lobby").performClick()
    composeTestRule.onNodeWithTag("lobby_play_now_button").performClick()

    // Verify table screen opens and Leave button works cleanly
    composeTestRule.onNodeWithTag("table_leave_button").assertIsDisplayed()
    composeTestRule.onNodeWithTag("table_leave_button").performClick()
    composeTestRule.onNodeWithTag("lobby_play_now_button").assertIsDisplayed()
  }
}
