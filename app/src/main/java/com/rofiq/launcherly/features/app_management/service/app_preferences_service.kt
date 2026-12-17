package com.rofiq.launcherly.features.app_management.service

import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.rofiq.launcherly.core.shared_prefs_helper.SharedPrefsHelper
import com.rofiq.launcherly.features.home.model.AppInfoModel

/**
 * Applies a saved [customOrder] to [apps]: packages present in [customOrder] appear first in that
 * exact order, followed by any remaining apps sorted alphabetically by display name.
 */
fun applyCustomOrder(
    apps: List<AppInfoModel>,
    customOrder: List<String>,
): List<AppInfoModel> {
    if (customOrder.isEmpty()) {
        return apps.sortedBy { it.name.lowercase() }
    }
    val rank = HashMap<String, Int>(customOrder.size)
    customOrder.forEachIndexed { index, pkg ->
        if (!rank.containsKey(pkg)) {
            rank[pkg] = index
        }
    }
    return apps.sortedWith(
        compareBy<AppInfoModel>(
            { rank[it.packageName] ?: Int.MAX_VALUE },
            { it.name.lowercase() }
        )
    )
}

/**
 * Shifts [packageName] by [delta] (-1 = left, +1 = right) inside [currentOrder], clamped to valid bounds.
 */
fun reorderPackage(
    currentOrder: List<String>,
    packageName: String,
    delta: Int,
): List<String> {
    val mutable = currentOrder.toMutableList()
    val currentIndex = mutable.indexOf(packageName)
    if (currentIndex < 0 || delta == 0) return mutable
    val targetIndex = (currentIndex + delta).coerceIn(0, mutable.lastIndex)
    if (targetIndex == currentIndex) return mutable
    val item = mutable.removeAt(currentIndex)
    mutable.add(targetIndex, item)
    return mutable
}

/**
 * Persists user-defined app ordering and hidden app package names.
 */
class AppPreferencesService(
    private val sharedPrefs: SharedPrefsHelper,
) {
    private val gson = Gson()
    private val listType = object : TypeToken<List<String>>() {}.type

    fun getCustomOrder(): List<String> {
        val raw = sharedPrefs.getString(KEY_CUSTOM_APP_ORDER, "[]")
        return runCatching {
            gson.fromJson<List<String>>(raw, listType).orEmpty()
        }.getOrDefault(emptyList())
    }

    fun saveCustomOrder(order: List<String>) {
        sharedPrefs.saveString(KEY_CUSTOM_APP_ORDER, gson.toJson(order.distinct()))
    }

    fun moveApp(
        packageName: String,
        visiblePackageOrder: List<String>,
        delta: Int,
    ): List<String> {
        val merged = (getCustomOrder() + visiblePackageOrder).distinct()
        val reordered = reorderPackage(merged, packageName, delta)
        saveCustomOrder(reordered)
        return reordered
    }

    fun getHiddenPackages(): Set<String> {
        val raw = sharedPrefs.getString(KEY_HIDDEN_APPS, "[]")
        return runCatching {
            gson.fromJson<List<String>>(raw, listType).orEmpty().toSet()
        }.getOrDefault(emptySet())
    }

    fun setHiddenPackages(packages: Set<String>) {
        sharedPrefs.saveString(KEY_HIDDEN_APPS, gson.toJson(packages.sorted()))
    }

    fun hideApp(packageName: String) {
        val updated = getHiddenPackages().toMutableSet().apply { add(packageName) }
        setHiddenPackages(updated)
    }

    fun unhideApp(packageName: String) {
        val updated = getHiddenPackages().toMutableSet().apply { remove(packageName) }
        setHiddenPackages(updated)
    }

    companion object {
        private const val KEY_CUSTOM_APP_ORDER = "app_custom_order_list"
        private const val KEY_HIDDEN_APPS = "app_hidden_packages"
    }
}
