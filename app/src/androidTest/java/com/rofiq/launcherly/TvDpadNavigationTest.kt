package com.rofiq.launcherly

import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEvent
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.hasAnyDescendant
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isFocusable
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.performKeyPress
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.rofiq.launcherly.common.input.onTvConfirm
import com.rofiq.launcherly.common.text_style.GoogleSansFlexFontFamily
import com.rofiq.launcherly.common.text_style.OneUiSansFontFamily
import com.rofiq.launcherly.common.text_style.ProvideTvTypography
import com.rofiq.launcherly.common.text_style.TVTypography
import com.rofiq.launcherly.common.widgets.TvConfirmDialog
import com.rofiq.launcherly.features.background_settings.utils.LocalFileUtils
import com.rofiq.launcherly.features.clock_settings.model.ClockSettings
import com.rofiq.launcherly.features.clock_settings.model.ClockStyle
import com.rofiq.launcherly.features.clock_settings.model.DateStyle
import com.rofiq.launcherly.features.favorite_apps.view.FavoriteAppsList
import com.rofiq.launcherly.features.guided_settings.view.GuidedStepLayout
import com.rofiq.launcherly.features.guided_settings.view.SettingsItem
import com.rofiq.launcherly.features.guided_settings.view.TwoPaneSettingsContent
import com.rofiq.launcherly.features.home.model.AppInfoModel
import com.rofiq.launcherly.features.home.view.component.FireTvCommandBar
import com.rofiq.launcherly.features.home.view.component.ListAppsContent
import com.rofiq.launcherly.features.home.view.component.TizenNavigationRail
import com.rofiq.launcherly.features.home.view_model.HomeEmptyFetchAppsState
import com.rofiq.launcherly.features.home.view_model.HomeLoadedFetchAppState
import com.rofiq.launcherly.features.home_layout.model.HomeWidgetSettings
import com.rofiq.launcherly.features.home_layout.model.LauncherThemeStyle
import com.rofiq.launcherly.features.home_layout.model.MenuRowStyle
import com.rofiq.launcherly.features.home_layout.view.HomeWidgetSettingsContent
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@OptIn(ExperimentalTestApi::class)
@RunWith(AndroidJUnit4::class)
class TvDpadNavigationTest {

    @get:Rule
    val composeRule = createComposeRule()

    private fun focusableItemWithText(text: String): SemanticsMatcher =
        isFocusable() and hasAnyDescendant(hasText(text))

    @Test
    fun tvConfirmDialog_defaultsFocusToCancel_andSeparatesCancelFromConfirm() {
        var confirmedCount = 0
        var dismissedCount = 0

        composeRule.setContent {
            TvConfirmDialog(
                title = "Sign out?",
                message = "Confirm action on TV.",
                confirmLabel = "Sign Out",
                isDestructive = true,
                onConfirm = { confirmedCount++ },
                onDismiss = { dismissedCount++ }
            )
        }

        composeRule.onNodeWithTag("tv_confirm_dialog").assertIsDisplayed()
        composeRule.waitUntil(timeoutMillis = 3_000) {
            runCatching {
                composeRule.onNodeWithTag("tv_confirm_dialog_cancel").assertIsFocused()
                true
            }.getOrDefault(false)
        }

        // Pressing Center right away activates Cancel, not the destructive Confirm button.
        composeRule.onRoot().performKeyInput { pressKey(Key.DirectionCenter) }
        composeRule.waitForIdle()
        assertEquals(1, dismissedCount)
        assertEquals(0, confirmedCount)

        // Navigating Right moves focus to Confirm and pressing Center activates it.
        composeRule.onRoot().performKeyInput { pressKey(Key.DirectionRight) }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("tv_confirm_dialog_confirm").assertIsFocused()
        composeRule.onRoot().performKeyInput { pressKey(Key.DirectionCenter) }
        composeRule.waitForIdle()
        assertEquals(1, confirmedCount)
    }

    @Test
    fun twoPaneSettings_dpadMovesThroughAllRowsAndUpdatesPreview() {
        var lastActivated = ""
        val items = listOf(
            SettingsItem("System Settings", "Open system network & TV settings", Icons.Default.Settings) {
                lastActivated = "System Settings"
            },
            SettingsItem("Background Settings", "Image • Current", Icons.Default.Settings) {
                lastActivated = "Background Settings"
            },
            SettingsItem("Clock Format", "12-Hour", Icons.Default.Settings) {
                lastActivated = "Clock Format"
            },
            SettingsItem("Show Clock & Date", "Visible", Icons.Default.Settings) {
                lastActivated = "Show Clock & Date"
            }
        )

        composeRule.setContent {
            TwoPaneSettingsContent(settingsItems = items, showClockAndDate = true)
        }

        composeRule.waitUntil(timeoutMillis = 3_000) {
            runCatching {
                composeRule.onNode(focusableItemWithText("System Settings")).assertIsFocused()
                true
            }.getOrDefault(false)
        }
        composeRule.onNodeWithText(
            "Configure Android TV network, display, accounts, and system preferences."
        ).assertIsDisplayed()

        composeRule.onRoot().performKeyInput { pressKey(Key.DirectionDown) }
        composeRule.waitForIdle()
        composeRule.onNode(focusableItemWithText("Background Settings")).assertIsFocused()
        composeRule.onNodeWithText(
            "Pick a curated image, video wallpaper, or local media file for your Home screen."
        ).assertIsDisplayed()

        repeat(2) {
            composeRule.onRoot().performKeyInput { pressKey(Key.DirectionDown) }
            composeRule.waitForIdle()
        }

        composeRule.onNode(focusableItemWithText("Show Clock & Date")).assertIsFocused()
        composeRule.onNode(focusableItemWithText("Show Clock & Date")).performKeyInput {
            pressKey(Key.DirectionCenter)
        }
        composeRule.waitForIdle()
        assertEquals("Show Clock & Date", lastActivated)
    }

    @Test
    fun favoriteAppsList_dpadThrough15Items_noCrash_rightDoesNotStealFocus_centerToggles() {
        val apps = List(15) { idx ->
            AppInfoModel(
                name = "TV App ${idx + 1} with a long title",
                packageName = "com.example.app${idx + 1}",
                icon = null,
                launcherIntent = null
            )
        }

        var toggledLastApp = false
        composeRule.setContent {
            var favorites by remember { mutableStateOf(setOf("com.example.app1")) }
            GuidedStepLayout(title = "Favorites", description = "Test") {
                FavoriteAppsList(
                    apps = apps,
                    favoritePackages = favorites,
                    onToggleFavorite = { pkg ->
                        if (pkg == "com.example.app15") toggledLastApp = true
                        favorites = if (pkg in favorites) favorites - pkg else favorites + pkg
                    }
                )
            }
        }

        composeRule.waitUntil(timeoutMillis = 3_000) {
            runCatching {
                composeRule.onNode(focusableItemWithText("TV App 1 with a long title")).assertIsFocused()
                true
            }.getOrDefault(false)
        }

        // D-pad Right must not move focus to a nested star icon inside the card.
        composeRule.onRoot().performKeyInput { pressKey(Key.DirectionRight) }
        composeRule.waitForIdle()
        composeRule.onNode(focusableItemWithText("TV App 1 with a long title")).assertIsFocused()

        // Navigate down past off-screen items to item 15 without crashing.
        repeat(14) {
            composeRule.onRoot().performKeyInput { pressKey(Key.DirectionDown) }
            composeRule.waitForIdle()
        }

        composeRule.onNode(focusableItemWithText("TV App 15 with a long title")).assertIsFocused()
        composeRule.onNode(focusableItemWithText("TV App 15 with a long title")).performKeyInput {
            pressKey(Key.DirectionCenter)
        }
        composeRule.waitForIdle()
        assertTrue(toggledLastApp)
    }

    @Test
    fun listAppsContent_emptyAndLoadedStates_safeFocusAndConfirmLaunch() {
        var launchedPackage: String? = null
        val apps = List(4) { idx ->
            AppInfoModel(
                name = "App ${idx + 1}",
                packageName = "com.tv.app${idx + 1}",
                icon = null,
                launcherIntent = null
            )
        }

        composeRule.setContent {
            var state by remember { mutableStateOf<com.rofiq.launcherly.features.home.view_model.HomeState>(HomeEmptyFetchAppsState) }
            Box {
                ListAppsContent(
                    homeState = state,
                    allowInitialFocus = true,
                    onLaunchApp = { launchedPackage = it }
                )
                androidx.compose.runtime.LaunchedEffect(Unit) {
                    state = HomeLoadedFetchAppState(apps)
                }
            }
        }

        composeRule.waitUntil(timeoutMillis = 3_000) {
            runCatching {
                composeRule.onNodeWithText("App 1", useUnmergedTree = true).assertExists()
                true
            }.getOrDefault(false)
        }

        composeRule.onRoot().performKeyInput { pressKey(Key.DirectionRight) }
        composeRule.waitForIdle()
        composeRule.onRoot().performKeyInput { pressKey(Key.DirectionCenter) }
        composeRule.waitForIdle()
        assertEquals("com.tv.app2", launchedPackage)
    }

    @Test
    fun onTvConfirm_ignoresStrayKeyUp_andTriggersOnceOnKeyDownPlusKeyUp() {
        var confirmCount by mutableIntStateOf(0)
        val requester = FocusRequester()

        composeRule.setContent {
            Box(
                modifier = Modifier
                    .size(100.dp)
                    .testTag("confirm_box")
                    .focusRequester(requester)
                    .onTvConfirm { confirmCount++ }
                    .focusable()
            ) {
                Text("Confirm")
            }
            androidx.compose.runtime.LaunchedEffect(Unit) {
                requester.requestFocus()
            }
        }

        composeRule.onNodeWithTag("confirm_box").assertIsFocused()

        // Stray KeyUp (simulating key release from previous screen) must NOT fire onConfirm.
        composeRule.onNodeWithTag("confirm_box").performKeyPress(
            KeyEvent(
                android.view.KeyEvent(
                    android.view.KeyEvent.ACTION_UP,
                    android.view.KeyEvent.KEYCODE_DPAD_CENTER
                )
            )
        )
        composeRule.waitForIdle()
        assertEquals(0, confirmCount)

        // Full KeyDown + KeyUp fires exactly once.
        composeRule.onNodeWithTag("confirm_box").performKeyInput {
            pressKey(Key.DirectionCenter)
        }
        composeRule.waitForIdle()
        assertEquals(1, confirmCount)
    }

    @Test
    fun localFileUtils_toFileUri_encodesSpacesAndSpecialChars() {
        val uri = LocalFileUtils.toFileUri("/data/user/0/com.rofiq.launcherly/files/backgrounds/my wall #1.mp4")
        assertEquals("file", uri.scheme)
        assertTrue(uri.toString().contains("my%20wall%20%231.mp4"))
    }

    @Test
    fun homeWidgetSettings_dpadNavigatesAllRowsAndCyclesSettings() {
        composeRule.setContent {
            var current by remember { mutableStateOf(HomeWidgetSettings()) }
            var clockSettings by remember {
                mutableStateOf(ClockSettings(ClockStyle.TWELVE_HOUR, DateStyle.FULL, false))
            }
            HomeWidgetSettingsContent(
                settings = current,
                clockSettings = clockSettings,
                onCycleLauncherTheme = {
                    val nextTheme = current.launcherTheme.next()
                    current = current.copy(
                        launcherTheme = nextTheme,
                        menuRowStyle = when (nextTheme) {
                            LauncherThemeStyle.TIZEN_OS -> MenuRowStyle.TIZEN_SQUIRCLE
                            LauncherThemeStyle.FIRE_TV -> MenuRowStyle.FIRE_TV_BANNER
                            LauncherThemeStyle.ZEN_MODE -> MenuRowStyle.ZEN_STONE
                            LauncherThemeStyle.GLASSMORPHISM -> MenuRowStyle.GLASS_RECT
                        }
                    )
                },
                onPreviousLauncherTheme = {
                    val prevTheme = current.launcherTheme.prev()
                    current = current.copy(
                        launcherTheme = prevTheme,
                        menuRowStyle = when (prevTheme) {
                            LauncherThemeStyle.TIZEN_OS -> MenuRowStyle.TIZEN_SQUIRCLE
                            LauncherThemeStyle.FIRE_TV -> MenuRowStyle.FIRE_TV_BANNER
                            LauncherThemeStyle.ZEN_MODE -> MenuRowStyle.ZEN_STONE
                            LauncherThemeStyle.GLASSMORPHISM -> MenuRowStyle.GLASS_RECT
                        }
                    )
                },
                onToggleShowClockAndDate = {
                    clockSettings = clockSettings.copy(hideDateTime = !clockSettings.hideDateTime)
                },
                onCycleClockFormat = {
                    clockSettings = clockSettings.copy(clockStyle = clockSettings.clockStyle.next())
                },
                onPreviousClockFormat = {
                    clockSettings = clockSettings.copy(clockStyle = clockSettings.clockStyle.prev())
                },
                onCycleDateFormat = {
                    clockSettings = clockSettings.copy(dateStyle = clockSettings.dateStyle.next())
                },
                onPreviousDateFormat = {
                    clockSettings = clockSettings.copy(dateStyle = clockSettings.dateStyle.prev())
                },
                onCycleClockStyle = { current = current.copy(clockWidgetStyle = current.clockWidgetStyle.next()) },
                onPreviousClockStyle = { current = current.copy(clockWidgetStyle = current.clockWidgetStyle.prev()) },
                onCycleDateStyle = { current = current.copy(dateWidgetStyle = current.dateWidgetStyle.next()) },
                onPreviousDateStyle = { current = current.copy(dateWidgetStyle = current.dateWidgetStyle.prev()) },
                onCycleClockPosition = { current = current.copy(clockPosition = current.clockPosition.next()) },
                onPreviousClockPosition = { current = current.copy(clockPosition = current.clockPosition.prev()) },
                onCycleMenuRowStyle = { current = current.copy(menuRowStyle = current.menuRowStyle.next()) },
                onPreviousMenuRowStyle = { current = current.copy(menuRowStyle = current.menuRowStyle.prev()) },
                onCycleMenuRowPosition = { current = current.copy(menuRowPosition = current.menuRowPosition.next()) },
                onPreviousMenuRowPosition = { current = current.copy(menuRowPosition = current.menuRowPosition.prev()) },
                onResetDefaults = { current = HomeWidgetSettings() }
            )
        }

        composeRule.onNodeWithTag("widget_live_preview").assertIsDisplayed()
        composeRule.waitUntil(timeoutMillis = 3_000) {
            runCatching {
                composeRule.onNode(focusableItemWithText("Design Theme")).assertIsFocused()
                true
            }.getOrDefault(false)
        }

        // Cycle Design Theme forward to Tizen TV OS, then step back with DirectionLeft.
        composeRule.onRoot().performKeyInput { pressKey(Key.DirectionCenter) }
        composeRule.waitForIdle()
        composeRule.onNode(focusableItemWithText("Tizen TV OS · Samsung One UI TV rail & squircles")).assertExists()

        composeRule.onRoot().performKeyInput { pressKey(Key.DirectionLeft) }
        composeRule.waitForIdle()
        composeRule.onNode(focusableItemWithText("Glassmorphism · Neutral frosted glass Android TV")).assertExists()

        composeRule.onRoot().performKeyInput { pressKey(Key.DirectionRight) }
        composeRule.waitForIdle()
        composeRule.onNode(focusableItemWithText("Tizen TV OS · Samsung One UI TV rail & squircles")).assertExists()

        // Navigate down past Show Clock & Date, Clock Format, Date Format -> Clock Style (index 4).
        repeat(4) {
            composeRule.onRoot().performKeyInput { pressKey(Key.DirectionDown) }
            composeRule.waitForIdle()
        }
        composeRule.onNode(focusableItemWithText("Clock Style")).assertIsFocused()
        composeRule.onRoot().performKeyInput { pressKey(Key.DirectionCenter) }
        composeRule.waitForIdle()
        composeRule.onNode(focusableItemWithText("Glass Card · Frosted glass clock card")).assertExists()

        // Navigate down past Date Style & Clock Position -> App Row Style (index 7).
        repeat(3) {
            composeRule.onRoot().performKeyInput { pressKey(Key.DirectionDown) }
            composeRule.waitForIdle()
        }
        composeRule.onNode(focusableItemWithText("App Row Style")).assertIsFocused()
        composeRule.onRoot().performKeyInput { pressKey(Key.DirectionCenter) }
        composeRule.waitForIdle()
        composeRule.onNode(focusableItemWithText("Fire TV Tiles · Wide 16:9 full-bleed cinema tiles")).assertExists()

        composeRule.onRoot().performKeyInput { pressKey(Key.DirectionCenter) }
        composeRule.waitForIdle()
        composeRule.onNode(focusableItemWithText("Zen Matte · Quiet warm-stone matte tiles")).assertExists()

        composeRule.onRoot().performKeyInput { pressKey(Key.DirectionCenter) }
        composeRule.waitForIdle()
        composeRule.onNode(focusableItemWithText("Glass Tiles · Sharp frosted rectangular tiles")).assertExists()

        // Navigate down past App Row Position -> Reset Layout (index 9).
        repeat(2) {
            composeRule.onRoot().performKeyInput { pressKey(Key.DirectionDown) }
            composeRule.waitForIdle()
        }
        composeRule.onNode(focusableItemWithText("Reset Layout")).assertIsFocused()
        composeRule.onRoot().performKeyInput { pressKey(Key.DirectionCenter) }
        composeRule.waitForIdle()

        // Confirm dialog appears with Cancel focused; move Right to Confirm ("Reset") and activate.
        composeRule.onNodeWithTag("tv_confirm_dialog").assertIsDisplayed()
        composeRule.onRoot().performKeyInput { pressKey(Key.DirectionRight) }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("tv_confirm_dialog_confirm").assertIsFocused()
        composeRule.onRoot().performKeyInput { pressKey(Key.DirectionCenter) }
        composeRule.waitForIdle()
        composeRule.onNodeWithText("Glassmorphism · Neutral frosted glass Android TV").assertExists()
    }

    @Test
    fun tizenNavigationRail_dpadNavigatesVerticalItemsAndActivates() {
        var lastAction = ""
        var showAllApps by mutableStateOf(false)
        composeRule.setContent {
            val requester = remember { FocusRequester() }
            androidx.compose.runtime.LaunchedEffect(Unit) {
                requester.requestFocus()
            }
            TizenNavigationRail(
                showAllApps = showAllApps,
                isConnected = true,
                toggleAppsFocusRequester = requester,
                onItemFocusChanged = { _, _ -> },
                onToggleShowAllApps = {
                    showAllApps = !showAllApps
                    lastAction = "toggle"
                },
                onOpenSettings = { lastAction = "settings" },
                onOpenNetwork = { lastAction = "network" }
            )
        }

        composeRule.waitUntil(timeoutMillis = 3_000) {
            runCatching {
                composeRule.onNode(focusableItemWithText("All Apps")).assertIsFocused()
                true
            }.getOrDefault(false)
        }

        // Up on first item must stay on the mode-toggle button (non-looping per Tizen guidelines).
        composeRule.onRoot().performKeyInput { pressKey(Key.DirectionUp) }
        composeRule.waitForIdle()
        composeRule.onNode(focusableItemWithText("All Apps")).assertIsFocused()

        composeRule.onRoot().performKeyInput { pressKey(Key.DirectionCenter) }
        composeRule.waitForIdle()
        assertEquals("toggle", lastAction)
        assertTrue(showAllApps)
        composeRule.onNode(focusableItemWithText("Favorites")).assertIsFocused()

        composeRule.onRoot().performKeyInput { pressKey(Key.DirectionDown) }
        composeRule.waitForIdle()
        composeRule.onNode(focusableItemWithText("Settings")).assertIsFocused()
        composeRule.onRoot().performKeyInput { pressKey(Key.DirectionCenter) }
        composeRule.waitForIdle()
        assertEquals("settings", lastAction)

        composeRule.onRoot().performKeyInput { pressKey(Key.DirectionDown) }
        composeRule.waitForIdle()
        composeRule.onNode(focusableItemWithText("Online")).assertIsFocused()
        composeRule.onRoot().performKeyInput { pressKey(Key.DirectionCenter) }
        composeRule.waitForIdle()
        assertEquals("network", lastAction)
    }

    @Test
    fun listAppsContent_rendersAllMenuRowStylesAndNavigatesWithDpad() {
        var activeStyle by mutableStateOf(MenuRowStyle.GLASS_RECT)
        var launchedPkg by mutableStateOf<String?>(null)
        val apps = List(4) { idx ->
            AppInfoModel(
                name = "Tile ${idx + 1}",
                packageName = "com.tv.tile${idx + 1}",
                icon = null,
                launcherIntent = null
            )
        }

        composeRule.setContent {
            ListAppsContent(
                homeState = HomeLoadedFetchAppState(apps),
                allowInitialFocus = true,
                menuRowStyle = activeStyle,
                centered = activeStyle == MenuRowStyle.FLOATING_DOCK,
                onLaunchApp = { launchedPkg = it }
            )
        }

        MenuRowStyle.entries.forEach { style ->
            activeStyle = style
            composeRule.waitForIdle()
            composeRule.onNodeWithTag("home_app_dock").assertIsDisplayed()
            composeRule.onNodeWithText("Tile 1", useUnmergedTree = true).assertExists()
        }

        composeRule.onRoot().performKeyInput { pressKey(Key.DirectionRight) }
        composeRule.waitForIdle()
        composeRule.onRoot().performKeyInput { pressKey(Key.DirectionCenter) }
        composeRule.waitForIdle()
        assertEquals("com.tv.tile2", launchedPkg)
    }

    @Test
    fun menuRowStyles_renderCustomEssentialAppArtworkAndNavigate() {
        var launchedPkg by mutableStateOf<String?>(null)
        var activeStyle by mutableStateOf(MenuRowStyle.TIZEN_SQUIRCLE)
        val apps = listOf(
            AppInfoModel(
                name = "YouTube",
                packageName = "com.google.android.youtube.tv",
                icon = null,
                launcherIntent = null,
                banner = null
            ),
            AppInfoModel(
                name = "YouTube Music",
                packageName = "com.google.android.youtube.tvmusic",
                icon = null,
                launcherIntent = null,
                banner = null
            ),
            AppInfoModel(
                name = "iQIYI",
                packageName = "com.iqiyi.i18n.tv",
                icon = null,
                launcherIntent = null
            ),
            AppInfoModel(
                name = "SmartTube",
                packageName = "org.smarttube.stable",
                icon = null,
                launcherIntent = null
            ),
            AppInfoModel(
                name = "Settings",
                packageName = "com.android.tv.settings",
                icon = null,
                launcherIntent = null,
                banner = null
            )
        )

        composeRule.setContent {
            ListAppsContent(
                homeState = HomeLoadedFetchAppState(apps),
                allowInitialFocus = true,
                menuRowStyle = activeStyle,
                centered = false,
                onLaunchApp = { launchedPkg = it }
            )
        }

        composeRule.waitUntil(timeoutMillis = 3_000) {
            runCatching {
                composeRule.onNodeWithTag("tizen_custom_art_youtube", useUnmergedTree = true).assertIsDisplayed()
                true
            }.getOrDefault(false)
        }
        composeRule.onNodeWithTag("tizen_custom_art_youtube_music", useUnmergedTree = true).assertIsDisplayed()
        composeRule.onNodeWithTag("tizen_custom_art_iqiyi", useUnmergedTree = true).assertIsDisplayed()
        composeRule.onNodeWithTag("tizen_custom_art_smarttube", useUnmergedTree = true).assertIsDisplayed()
        composeRule.onNodeWithTag("tizen_custom_art_settings", useUnmergedTree = true).assertIsDisplayed()

        repeat(2) {
            composeRule.onRoot().performKeyInput { pressKey(Key.DirectionRight) }
            composeRule.waitForIdle()
        }
        composeRule.onRoot().performKeyInput { pressKey(Key.DirectionCenter) }
        composeRule.waitForIdle()
        assertEquals("com.iqiyi.i18n.tv", launchedPkg)

        composeRule.onRoot().performKeyInput { pressKey(Key.DirectionRight) }
        composeRule.waitForIdle()
        composeRule.onRoot().performKeyInput { pressKey(Key.DirectionCenter) }
        composeRule.waitForIdle()
        assertEquals("org.smarttube.stable", launchedPkg)

        activeStyle = MenuRowStyle.FIRE_TV_BANNER
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("fire_tv_custom_art_youtube", useUnmergedTree = true).assertIsDisplayed()
        composeRule.onNodeWithTag("fire_tv_custom_art_youtube_music", useUnmergedTree = true).assertIsDisplayed()
        composeRule.onNodeWithTag("fire_tv_custom_art_iqiyi", useUnmergedTree = true).assertIsDisplayed()
        composeRule.onNodeWithTag("fire_tv_custom_art_smarttube", useUnmergedTree = true).assertIsDisplayed()
        composeRule.onNodeWithTag("fire_tv_custom_art_settings", useUnmergedTree = true).assertIsDisplayed()

        MenuRowStyle.entries
            .filterNot { it == MenuRowStyle.TIZEN_SQUIRCLE || it == MenuRowStyle.FIRE_TV_BANNER }
            .forEach { style ->
                activeStyle = style
                composeRule.onNodeWithTag("menu_app_art_youtube", useUnmergedTree = true).assertIsDisplayed()
                composeRule.onNodeWithTag("menu_app_art_youtube_music", useUnmergedTree = true).assertIsDisplayed()
                composeRule.onNodeWithTag("menu_app_art_iqiyi", useUnmergedTree = true).assertIsDisplayed()
                composeRule.onNodeWithTag("menu_app_art_smarttube", useUnmergedTree = true).assertIsDisplayed()
            }
    }

    @Test
    fun fireTvLayout_dpadNavigatesBetweenCommandBarAndBannerRow() {
        var launchedPkg by mutableStateOf<String?>(null)
        var isBarFocused by mutableStateOf(false)
        val apps = listOf(
            AppInfoModel("Disney+", "com.disney.disneyplus", null, null),
            AppInfoModel("Spotify", "com.spotify.tv.android", null, null),
            AppInfoModel("YouTube", "com.google.android.youtube.tv", null, null),
        )

        composeRule.setContent {
            val requester = remember { FocusRequester() }
            Column(modifier = Modifier.fillMaxSize()) {
                FireTvCommandBar(
                    showAllApps = false,
                    isConnected = true,
                    toggleAppsFocusRequester = requester,
                    onItemFocusChanged = { _, focused -> isBarFocused = focused },
                    onToggleShowAllApps = {},
                    onOpenSettings = {},
                    onOpenNetwork = {}
                )
                Box(modifier = Modifier.weight(1f)) {
                    ListAppsContent(
                        homeState = HomeLoadedFetchAppState(apps),
                        allowInitialFocus = !isBarFocused,
                        menuRowStyle = MenuRowStyle.FIRE_TV_BANNER,
                        centered = false,
                        onLaunchApp = { launchedPkg = it }
                    )
                }
            }
        }

        composeRule.waitUntil(timeoutMillis = 3_000) {
            runCatching {
                composeRule.onNode(focusableItemWithText("Disney+")).assertIsFocused()
                true
            }.getOrDefault(false)
        }

        composeRule.onRoot().performKeyInput { pressKey(Key.DirectionRight) }
        composeRule.waitForIdle()
        composeRule.onNode(focusableItemWithText("Spotify")).assertIsFocused()
        assertEquals(null, launchedPkg)

        composeRule.onRoot().performKeyInput { pressKey(Key.DirectionUp) }
        composeRule.waitForIdle()
        assertTrue(isBarFocused)
        assertEquals(null, launchedPkg)

        composeRule.onRoot().performKeyInput { pressKey(Key.DirectionDown) }
        composeRule.waitForIdle()
        composeRule.onRoot().performKeyInput { pressKey(Key.DirectionCenter) }
        composeRule.waitForIdle()
        assertTrue(launchedPkg != null)
    }

    @Test
    fun tizenTheme_switchesTypographyToOneUiSans_andGlassmorphismUsesGoogleSansFlex() {
        var activeTheme by mutableStateOf(LauncherThemeStyle.GLASSMORPHISM)
        var capturedHeaderFamily: FontFamily? = null
        var capturedBodyRegularFamily: FontFamily? = null
        var capturedMaterialBodyFamily: FontFamily? = null

        composeRule.setContent {
            ProvideTvTypography(themeStyle = activeTheme) {
                capturedHeaderFamily = TVTypography.HeaderLarge.fontFamily
                capturedBodyRegularFamily = TVTypography.BodyRegular.fontFamily
                capturedMaterialBodyFamily = MaterialTheme.typography.bodyLarge.fontFamily

                Column {
                    Text(
                        text = "One UI Header 200",
                        style = TVTypography.HeaderLarge.copy(fontWeight = FontWeight.ExtraLight)
                    )
                    Text(
                        text = "One UI Light 300",
                        style = TVTypography.BodyLarge.copy(fontWeight = FontWeight.Light)
                    )
                    Text(
                        text = "One UI Regular 400",
                        style = TVTypography.BodyRegular.copy(fontWeight = FontWeight.Normal)
                    )
                    Text(
                        text = "One UI SemiBold 600",
                        style = TVTypography.BodySmall.copy(fontWeight = FontWeight.SemiBold)
                    )
                    Text(
                        text = "One UI Bold 700",
                        style = TVTypography.BodyLarge.copy(fontWeight = FontWeight.Bold)
                    )
                    Text(text = "Material Default Body")
                }
            }
        }

        composeRule.waitForIdle()
        assertEquals(GoogleSansFlexFontFamily, capturedHeaderFamily)
        assertEquals(GoogleSansFlexFontFamily, capturedBodyRegularFamily)
        assertEquals(GoogleSansFlexFontFamily, capturedMaterialBodyFamily)
        composeRule.onNodeWithText("One UI Header 200").assertIsDisplayed()
        composeRule.onNodeWithText("Material Default Body").assertIsDisplayed()

        activeTheme = LauncherThemeStyle.TIZEN_OS
        composeRule.waitForIdle()
        assertEquals(OneUiSansFontFamily, capturedHeaderFamily)
        assertEquals(OneUiSansFontFamily, capturedBodyRegularFamily)
        assertEquals(OneUiSansFontFamily, capturedMaterialBodyFamily)
        composeRule.onNodeWithText("One UI Light 300").assertIsDisplayed()
        composeRule.onNodeWithText("One UI SemiBold 600").assertIsDisplayed()
        composeRule.onNodeWithText("One UI Bold 700").assertIsDisplayed()

        activeTheme = LauncherThemeStyle.GLASSMORPHISM
        composeRule.waitForIdle()
        assertEquals(GoogleSansFlexFontFamily, capturedHeaderFamily)
        assertEquals(GoogleSansFlexFontFamily, capturedBodyRegularFamily)
        assertEquals(GoogleSansFlexFontFamily, capturedMaterialBodyFamily)
    }
}
