package com.rofiq.launcherly

import com.rofiq.launcherly.features.all_apps.view.AppCategoryFilter
import com.rofiq.launcherly.features.all_apps.view.filterAppsByCategory
import com.rofiq.launcherly.features.app_management.service.applyCustomOrder
import com.rofiq.launcherly.features.app_management.service.reorderPackage
import com.rofiq.launcherly.features.home.model.AppInfoModel
import org.junit.Assert.assertEquals
import org.junit.Test

class AppPreferencesServiceTest {

    private fun app(name: String, pkg: String, isGame: Boolean = false, isSideloaded: Boolean = false) =
        AppInfoModel(
            name = name,
            packageName = pkg,
            icon = null,
            launcherIntent = null,
            isGame = isGame,
            isSideloaded = isSideloaded
        )

    @Test
    fun `applyCustomOrder prioritizes saved package order then alphabetical`() {
        val apps = listOf(
            app("YouTube", "com.yt"),
            app("Disney+", "com.disney"),
            app("Amazon", "com.amazon"),
            app("Netflix", "com.netflix")
        )
        val sorted = applyCustomOrder(apps, listOf("com.netflix", "com.disney"))
        assertEquals(
            listOf("com.netflix", "com.disney", "com.amazon", "com.yt"),
            sorted.map { it.packageName }
        )
    }

    @Test
    fun `reorderPackage shifts left and right and clamps to bounds`() {
        val initial = listOf("a", "b", "c")
        assertEquals(listOf("b", "a", "c"), reorderPackage(initial, "b", -1))
        assertEquals(listOf("a", "b", "c"), reorderPackage(initial, "a", -1))
        assertEquals(listOf("a", "c", "b"), reorderPackage(initial, "b", +1))
        assertEquals(listOf("a", "b", "c"), reorderPackage(initial, "c", +1))
    }

    @Test
    fun `filterAppsByCategory separates TV apps, games, and sideloaded mobile apps`() {
        val apps = listOf(
            app("Netflix", "com.netflix"),
            app("Asphalt", "com.game", isGame = true),
            app("Chrome Mobile", "com.chrome", isSideloaded = true),
            app("Mobile Game", "com.mobgame", isGame = true, isSideloaded = true)
        )

        assertEquals(4, filterAppsByCategory(apps, AppCategoryFilter.ALL).size)
        assertEquals(listOf("com.netflix"), filterAppsByCategory(apps, AppCategoryFilter.TV_APPS).map { it.packageName })
        assertEquals(listOf("com.game", "com.mobgame"), filterAppsByCategory(apps, AppCategoryFilter.GAMES).map { it.packageName })
        assertEquals(listOf("com.chrome"), filterAppsByCategory(apps, AppCategoryFilter.SIDELOADED).map { it.packageName })
    }
}
