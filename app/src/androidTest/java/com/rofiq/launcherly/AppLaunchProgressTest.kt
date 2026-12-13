package com.rofiq.launcherly

import android.content.ContextWrapper
import android.content.Intent
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.pressKey
import androidx.test.platform.app.InstrumentationRegistry
import com.rofiq.launcherly.features.home.model.AppInfoModel
import com.rofiq.launcherly.features.home.view.component.ListAppsContent
import com.rofiq.launcherly.features.home.view_model.HomeLoadedFetchAppState
import com.rofiq.launcherly.features.launch_app.service.LaunchAppService
import com.rofiq.launcherly.features.launch_app.view_model.LaunchAppError
import com.rofiq.launcherly.features.launch_app.view_model.LaunchAppInitial
import com.rofiq.launcherly.features.launch_app.view_model.LaunchAppLoading
import com.rofiq.launcherly.features.launch_app.view_model.LaunchAppSuccess
import com.rofiq.launcherly.features.launch_app.view_model.LaunchAppViewModel
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalTestApi::class)
class AppLaunchProgressTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun confirmShowsOneProgressRingAndIgnoresAnotherConfirmWhilePending() {
        var pending by mutableStateOf<String?>(null)
        var confirmCount = 0
        val apps = HomeLoadedFetchAppState(
            listOf(
                AppInfoModel("YouTube", "com.google.android.youtube.tv", null, null),
                AppInfoModel("Netflix", "com.netflix.ninja", null, null)
            )
        )

        composeRule.setContent {
            ListAppsContent(
                homeState = apps,
                launchingPackageName = pending,
                onLaunchApp = { packageName ->
                    pending = packageName
                    confirmCount++
                }
            )
        }

        composeRule.waitForIdle()
        composeRule.onRoot().performKeyInput { pressKey(Key.DirectionCenter) }
        composeRule.onNodeWithTag("app_launch_progress", useUnmergedTree = true).assertIsDisplayed()
        composeRule.runOnIdle { assertEquals("com.google.android.youtube.tv", pending) }

        composeRule.onRoot().performKeyInput {
            pressKey(Key.DirectionRight)
            pressKey(Key.DirectionCenter)
        }
        composeRule.onAllNodes(
            hasTestTag("app_launch_progress"),
            useUnmergedTree = true
        ).assertCountEquals(1)
        composeRule.runOnIdle {
            assertEquals(1, confirmCount)
            pending = null
        }
        composeRule.onNodeWithTag("app_launch_progress", useUnmergedTree = true).assertDoesNotExist()
        composeRule.onRoot().performKeyInput { pressKey(Key.DirectionCenter) }
        composeRule.runOnIdle { assertEquals("com.netflix.ninja", pending) }
    }

    @Test
    fun launchRequestClearsOnCancellationFailureAndSuccess() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val sentPackages = mutableListOf<String?>()
        val launchContext = object : ContextWrapper(context) {
            override fun startActivity(intent: Intent) {
                sentPackages += intent.component?.packageName
            }
        }
        val launcher = LaunchAppViewModel(LaunchAppService(launchContext))
        val missingPackage = "com.rofiq.launcherly.test.missing"

        composeRule.runOnIdle {
            launcher.launchApp(context.packageName)
            launcher.launchApp(missingPackage)
            assertEquals(LaunchAppLoading(context.packageName), launcher.launchAppState.value)
            assertEquals(emptyList<String?>(), sentPackages)
            launcher.cancelPendingLaunch()
            assertEquals(LaunchAppInitial, launcher.launchAppState.value)
            launcher.launchApp(missingPackage)
        }
        composeRule.waitUntil { launcher.launchAppState.value is LaunchAppError }
        composeRule.runOnIdle {
            assertEquals(emptyList<String?>(), sentPackages)
            launcher.launchApp(context.packageName)
        }
        composeRule.waitUntil { launcher.launchAppState.value == LaunchAppSuccess }
        composeRule.runOnIdle { assertEquals(listOf(context.packageName), sentPackages) }
    }
}
