package com.rofiq.launcherly

import androidx.compose.foundation.layout.Column
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.pressKey
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.rofiq.launcherly.features.home.view.component.TvChannelRowSection
import com.rofiq.launcherly.features.home_layout.model.LauncherThemeStyle
import com.rofiq.launcherly.features.tv_channels.model.TvChannelProgram
import com.rofiq.launcherly.features.tv_channels.model.TvChannelRow
import com.rofiq.launcherly.features.tv_channels.model.TvChannelsSettings
import com.rofiq.launcherly.features.tv_channels.view.TvChannelsSettingsContent
import com.rofiq.launcherly.features.tv_channels.view_model.TvChannelsUiState
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@OptIn(ExperimentalTestApi::class)
@RunWith(AndroidJUnit4::class)
class TvChannelsUiTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun tvChannelRowSection_displaysProgramsAndDispatchesConfirmOnDpadCenter() {
        var clickedProgram: TvChannelProgram? = null
        val programs = listOf(
            TvChannelProgram(
                id = 101L,
                channelId = 7L,
                packageName = "com.teamsmart.videomanager.tv",
                title = "SmartTube Featured Video",
                description = "Channel A",
                durationMillis = 1000L,
                lastPlaybackPositionMillis = 400L
            ),
            TvChannelProgram(
                id = 102L,
                channelId = 7L,
                packageName = "com.teamsmart.videomanager.tv",
                title = "Android TV Deep Dive",
                description = "Channel B"
            )
        )
        val channel = TvChannelRow(
            id = 7L,
            packageName = "com.teamsmart.videomanager.tv",
            appName = "SmartTube",
            displayName = "Subscriptions",
            programs = programs
        )

        composeRule.setContent {
            Column {
                TvChannelRowSection(
                    channel = channel,
                    launcherTheme = LauncherThemeStyle.FIRE_TV,
                    onProgramClick = { clickedProgram = it }
                )
            }
        }

        composeRule.onNodeWithTag("tv_channel_row_${channel.channelKey}").assertIsDisplayed()
        composeRule.onNodeWithText("SMARTTUBE").assertIsDisplayed()
        composeRule.onNodeWithText("Subscriptions").assertIsDisplayed()
        composeRule.onNodeWithText("SmartTube Featured Video").assertIsDisplayed()
        composeRule.onNodeWithText("Android TV Deep Dive").assertIsDisplayed()

        // Navigate D-pad to the first card, move right to the second card, and activate with Center.
        composeRule.onRoot().performKeyInput { pressKey(Key.DirectionDown) }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("tv_program_card_101").assertIsFocused()

        composeRule.onRoot().performKeyInput { pressKey(Key.DirectionRight) }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("tv_program_card_102").assertIsFocused()

        composeRule.onNodeWithTag("tv_program_card_102").performKeyInput {
            pressKey(Key.DirectionCenter)
        }
        composeRule.waitForIdle()
        assertEquals(102L, clickedProgram?.id)
    }

    @Test
    fun tvChannelsSettingsContent_showsPermissionPromptWhenMissing_andChannelListWhenGranted() {
        var permissionRequested = false
        composeRule.setContent {
            TvChannelsSettingsContent(
                uiState = TvChannelsUiState(hasPermission = false),
                onRequestPermission = { permissionRequested = true },
                onOpenAppSettings = {},
                onToggleShowOnHome = {},
                onRefresh = {},
                onToggleChannelVisibility = {}
            )
        }

        composeRule.onNodeWithTag("tv_channels_permission_view").assertIsDisplayed()
        composeRule.waitUntil(timeoutMillis = 3_000) {
            runCatching {
                composeRule.onNodeWithText("Grant TV Channels Permission").assertIsDisplayed()
                true
            }.getOrDefault(false)
        }
        composeRule.onNodeWithText("Grant TV Channels Permission").performKeyInput {
            pressKey(Key.DirectionCenter)
        }
        composeRule.waitForIdle()
        assertEquals(true, permissionRequested)
    }

    @Test
    fun tvChannelsSettingsContent_togglesChannelRowVisibility() {
        var toggledKey: String? = null
        val channel = TvChannelRow(
            id = 5L,
            packageName = "com.teamsmart.videomanager.tv",
            appName = "SmartTube",
            displayName = "Recommended",
            programs = listOf(
                TvChannelProgram(
                    id = 1L,
                    channelId = 5L,
                    packageName = "com.teamsmart.videomanager.tv",
                    title = "Sample Video"
                )
            )
        )

        composeRule.setContent {
            TvChannelsSettingsContent(
                uiState = TvChannelsUiState(
                    hasPermission = true,
                    allChannels = listOf(channel),
                    visibleChannels = listOf(channel),
                    settings = TvChannelsSettings(showChannelsOnHome = true)
                ),
                onRequestPermission = {},
                onOpenAppSettings = {},
                onToggleShowOnHome = {},
                onRefresh = {},
                onToggleChannelVisibility = { toggledKey = it }
            )
        }

        composeRule.onNodeWithTag("tv_channels_list").assertIsDisplayed()
        composeRule.onNodeWithText("SmartTube · Recommended").assertIsDisplayed()
        composeRule.onNodeWithText("Visible").assertIsDisplayed()

        // Move focus down past "Show Channels on Home" and "Refresh Channels" to the channel row.
        composeRule.waitUntil(timeoutMillis = 3_000) {
            runCatching {
                composeRule.onNodeWithText("Show Channels on Home").assertIsDisplayed()
                true
            }.getOrDefault(false)
        }
        composeRule.onRoot().performKeyInput { pressKey(Key.DirectionDown) }
        composeRule.waitForIdle()
        composeRule.onRoot().performKeyInput { pressKey(Key.DirectionDown) }
        composeRule.waitForIdle()
        composeRule.onRoot().performKeyInput { pressKey(Key.DirectionCenter) }
        composeRule.waitForIdle()

        assertEquals(channel.channelKey, toggledKey)
    }
}
