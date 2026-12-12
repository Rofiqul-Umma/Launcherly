package com.rofiq.launcherly.features.home.service

import android.content.Context
import com.rofiq.launcherly.features.favorite_apps.service.FavoriteAppsService
import com.rofiq.launcherly.features.home.model.AppInfoModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class HomeService(private val context: Context, private val favoriteAppsService: FavoriteAppsService) {

    suspend fun fetchInstalledApps(): List<AppInfoModel> = withContext(Dispatchers.IO) {
        val apps = mutableListOf<AppInfoModel>()
        try {
            val packageManager = context.packageManager
            val resolveInfoList = packageManager.getInstalledPackages(0)

            for (resolveInfo in resolveInfoList) {
                val appInfo = resolveInfo.applicationInfo ?: continue
                val packageName = appInfo.packageName
                if (packageName == context.packageName) continue

                val launchIntent =
                    packageManager.getLeanbackLaunchIntentForPackage(packageName)
                        ?: packageManager.getLaunchIntentForPackage(packageName)
                if (launchIntent != null) {
                    val appName = appInfo.loadLabel(packageManager).toString()
                    val icon = appInfo.loadLogo(packageManager) ?: appInfo.loadIcon(packageManager)
                    val resolvedBanner = packageManager.resolveActivity(launchIntent, 0)
                        ?.activityInfo
                        ?.loadBanner(packageManager)
                        ?: appInfo.loadBanner(packageManager)
                    apps.add(AppInfoModel(appName, packageName, icon, launchIntent, resolvedBanner))
                }
            }
        } catch (e: Exception) {
            throw Exception("Error fetching installed apps", e)
        }
        apps.sortedBy { it.name.lowercase() }
    }

    suspend fun fetchFavoriteApps(): List<AppInfoModel> = withContext(Dispatchers.IO) {
        val allApps = fetchInstalledApps()
        val favoritePackages = favoriteAppsService.getFavoriteApps().map { it.packageName }.toSet()
        allApps.filter { it.packageName in favoritePackages }
    }

    suspend fun fetchAllApps(): List<AppInfoModel> {
        return fetchInstalledApps()
    }
}