package com.rofiq.launcherly.features.home.service

import android.content.Context
import android.content.Intent
import android.content.pm.ApplicationInfo
import android.net.Uri
import android.provider.Settings
import com.rofiq.launcherly.features.app_management.service.AppPreferencesService
import com.rofiq.launcherly.features.app_management.service.applyCustomOrder
import com.rofiq.launcherly.features.favorite_apps.model.FavoriteAppModel
import com.rofiq.launcherly.features.favorite_apps.service.FavoriteAppsService
import com.rofiq.launcherly.features.home.model.AppInfoModel
import com.rofiq.launcherly.features.parental_controls.service.ParentalControlsService
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class HomeService(
    private val context: Context,
    private val favoriteAppsService: FavoriteAppsService,
    private val appPreferencesService: AppPreferencesService,
    private val parentalControlsService: ParentalControlsService,
) {

    suspend fun fetchAllInstalledAppsIncludingHidden(): List<AppInfoModel> = withContext(Dispatchers.IO) {
        val apps = mutableListOf<AppInfoModel>()
        try {
            val packageManager = context.packageManager
            val resolveInfoList = packageManager.getInstalledPackages(0)

            for (resolveInfo in resolveInfoList) {
                val appInfo = resolveInfo.applicationInfo ?: continue
                val packageName = appInfo.packageName
                if (packageName == context.packageName) continue

                val leanbackIntent = packageManager.getLeanbackLaunchIntentForPackage(packageName)
                val launchIntent = leanbackIntent ?: packageManager.getLaunchIntentForPackage(packageName)
                if (launchIntent != null) {
                    val appName = appInfo.loadLabel(packageManager).toString()
                    val icon = appInfo.loadLogo(packageManager) ?: appInfo.loadIcon(packageManager)
                    val resolvedBanner = packageManager.resolveActivity(launchIntent, 0)
                        ?.activityInfo
                        ?.loadBanner(packageManager)
                        ?: appInfo.loadBanner(packageManager)
                    val isGame = (appInfo.category == ApplicationInfo.CATEGORY_GAME) ||
                        ((appInfo.flags and ApplicationInfo.FLAG_IS_GAME) != 0)
                    val isSideloaded = leanbackIntent == null
                    apps.add(
                        AppInfoModel(
                            name = appName,
                            packageName = packageName,
                            icon = icon,
                            launcherIntent = launchIntent,
                            banner = resolvedBanner,
                            isGame = isGame,
                            isSideloaded = isSideloaded
                        )
                    )
                }
            }
        } catch (e: Exception) {
            throw Exception("Error fetching installed apps", e)
        }
        applyCustomOrder(apps, appPreferencesService.getCustomOrder())
    }

    suspend fun fetchInstalledApps(): List<AppInfoModel> = withContext(Dispatchers.IO) {
        val all = fetchAllInstalledAppsIncludingHidden()
        val hidden = appPreferencesService.getHiddenPackages()
        val parental = parentalControlsService.loadState()
        all.filter { app ->
            app.packageName !in hidden &&
                (!parental.kidsModeEnabled || app.packageName in parental.kidsAllowedPackages)
        }
    }

    suspend fun fetchFavoriteApps(): List<AppInfoModel> = withContext(Dispatchers.IO) {
        val visibleApps = fetchInstalledApps()
        val parental = parentalControlsService.loadState()
        if (parental.kidsModeEnabled) {
            // In Kids Mode, surface every allowed app directly on the Home dock.
            return@withContext visibleApps
        }
        val favoritePackages = favoriteAppsService.getFavoriteApps().map { it.packageName }.toSet()
        visibleApps.filter { it.packageName in favoritePackages }
    }

    suspend fun fetchAllApps(): List<AppInfoModel> = fetchInstalledApps()

    suspend fun fetchHiddenApps(): List<AppInfoModel> = withContext(Dispatchers.IO) {
        val hidden = appPreferencesService.getHiddenPackages()
        if (hidden.isEmpty()) return@withContext emptyList()
        fetchAllInstalledAppsIncludingHidden().filter { it.packageName in hidden }
    }

    fun isFavoriteApp(packageName: String): Boolean =
        favoriteAppsService.isFavoriteApp(packageName)

    fun toggleFavoriteApp(app: AppInfoModel): Boolean {
        return if (favoriteAppsService.isFavoriteApp(app.packageName)) {
            favoriteAppsService.removeFavoriteApp(app.packageName)
            false
        } else {
            favoriteAppsService.addFavoriteApp(
                FavoriteAppModel(name = app.name, packageName = app.packageName)
            )
            true
        }
    }

    fun moveApp(packageName: String, visiblePackageOrder: List<String>, delta: Int) {
        appPreferencesService.moveApp(packageName, visiblePackageOrder, delta)
    }

    fun hideApp(packageName: String) {
        appPreferencesService.hideApp(packageName)
    }

    fun unhideApp(packageName: String) {
        appPreferencesService.unhideApp(packageName)
    }

    fun openAppInfo(packageName: String): Boolean = runCatching {
        val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
            data = Uri.fromParts("package", packageName, null)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(intent)
        true
    }.getOrDefault(false)

    fun uninstallApp(packageName: String): Boolean = runCatching {
        val intent = Intent(Intent.ACTION_DELETE).apply {
            data = Uri.fromParts("package", packageName, null)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(intent)
        true
    }.getOrDefault(false)
}
