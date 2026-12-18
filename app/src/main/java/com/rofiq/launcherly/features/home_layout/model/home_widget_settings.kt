package com.rofiq.launcherly.features.home_layout.model

import androidx.compose.runtime.Immutable

enum class LauncherThemeStyle(val label: String, val subtitle: String) {
    GLASSMORPHISM("Glassmorphism", "Neutral frosted glass Android TV"),
    TIZEN_OS("Tizen TV OS", "Samsung One UI TV rail & squircles"),
    FIRE_TV("Fire TV", "Amazon Fire OS dark cinema UI"),
    ZEN_MODE("Zen Mode", "Calm ambient canvas & quiet focus");

    fun next(): LauncherThemeStyle = entries[(ordinal + 1) % entries.size]
    fun prev(): LauncherThemeStyle = entries[(ordinal - 1 + entries.size) % entries.size]
}

enum class CombinedHeroStyle(val label: String, val subtitle: String) {
    SEPARATE("Separate Widgets", "Customize Clock, Date & Weather independently"),
    UNIFIED_GLASS_HUB("Unified Glass Hub", "Single frosted card with vertical divider"),
    EDITORIAL_HORIZON("Editorial Horizon", "Borderless cinema time & accent rule"),
    BENTO_DUO("Stacked Bento Duo", "Matched Time & Weather Bento cards"),
    CAPSULE_RIBBON("Floating Capsule Ribbon", "Ultra-slim top pill for open wallpaper"),
    ZEN_MONOLITH("Zen Vertical Monolith", "Airy clock, soft-sage rule & warm pill"),
    FORECAST_PANORAMA("Forecast Panorama Card", "Clock, weather, 3-hour outlook & humidity");

    fun next(): CombinedHeroStyle = entries[(ordinal + 1) % entries.size]
    fun prev(): CombinedHeroStyle = entries[(ordinal - 1 + entries.size) % entries.size]
}

enum class ClockWidgetStyle(val label: String, val subtitle: String) {
    MINIMAL("Minimal", "Clean thin typography"),
    GLASS_CARD("Glass Card", "Frosted glass clock card"),
    BOLD_HERO("Bold Display", "Large editorial timepiece"),
    COMPACT_PILL("Compact Pill", "Single-line frosted badge"),
    AMBIENT_ACCENT("Ambient Bar", "Vertical glow bar & tabular time"),
    ZEN_SERENE("Zen Serene", "Airy extra-light timepiece & hairline"),
    INLINE_HORIZON("Inline Horizon", "Time & date aligned on one row"),
    SPLIT_FLIP_TILES("Split Flip Tiles", "Dual frosted hour & minute tiles");

    fun next(): ClockWidgetStyle = entries[(ordinal + 1) % entries.size]
    fun prev(): ClockWidgetStyle = entries[(ordinal - 1 + entries.size) % entries.size]
}

enum class DateWidgetStyle(val label: String, val subtitle: String) {
    SUBTITLE("Below Clock", "Subtle text under time"),
    GLASS_CHIP("Glass Chip", "Frosted badge under time"),
    INLINE("Inline", "Next to clock on one row"),
    HIDDEN("Hidden", "Show clock only");

    fun next(): DateWidgetStyle = entries[(ordinal + 1) % entries.size]
    fun prev(): DateWidgetStyle = entries[(ordinal - 1 + entries.size) % entries.size]
}

enum class ClockWidgetPosition(val label: String) {
    TOP_LEFT("Top Left"),
    TOP_CENTER("Top Center"),
    TOP_RIGHT("Top Right"),
    CENTER("Center Hero");

    fun next(): ClockWidgetPosition = entries[(ordinal + 1) % entries.size]
    fun prev(): ClockWidgetPosition = entries[(ordinal - 1 + entries.size) % entries.size]
}

enum class MenuRowStyle(val label: String, val subtitle: String) {
    GLASS_RECT("Glass Tiles", "Sharp frosted rectangular tiles"),
    ROUNDED_CARDS("Rounded Cards", "Soft 16dp frosted glass cards"),
    FLOATING_DOCK("Floating Dock", "Compact frosted pill dock"),
    MINIMAL_ICONS("Minimal Icons", "Borderless floating icons"),
    TIZEN_SQUIRCLE("Tizen Squircle", "One UI squircle tiles with embo rim"),
    FIRE_TV_BANNER("Fire TV Tiles", "Wide 16:9 full-bleed cinema tiles"),
    ZEN_STONE("Zen Matte", "Quiet warm-stone matte tiles");

    fun next(): MenuRowStyle = entries[(ordinal + 1) % entries.size]
    fun prev(): MenuRowStyle = entries[(ordinal - 1 + entries.size) % entries.size]
}

enum class MenuRowPosition(val label: String) {
    BOTTOM_LEFT("Bottom Start"),
    BOTTOM_CENTER("Bottom Center"),
    CENTER_BAND("Center"),
    TOP_BELOW_BAR("Top");

    fun next(): MenuRowPosition = entries[(ordinal + 1) % entries.size]
    fun prev(): MenuRowPosition = entries[(ordinal - 1 + entries.size) % entries.size]
}

@Immutable
data class HomeWidgetSettings(
    val launcherTheme: LauncherThemeStyle = LauncherThemeStyle.GLASSMORPHISM,
    val combinedHeroStyle: CombinedHeroStyle = CombinedHeroStyle.SEPARATE,
    val clockWidgetStyle: ClockWidgetStyle = ClockWidgetStyle.MINIMAL,
    val dateWidgetStyle: DateWidgetStyle = DateWidgetStyle.SUBTITLE,
    val clockPosition: ClockWidgetPosition = ClockWidgetPosition.TOP_LEFT,
    val menuRowStyle: MenuRowStyle = MenuRowStyle.GLASS_RECT,
    val menuRowPosition: MenuRowPosition = MenuRowPosition.BOTTOM_LEFT
)

/**
 * Ensures missing enum fields deserialized from older backup JSON payloads default safely.
 */
@Suppress("USELESS_CAST")
fun HomeWidgetSettings.sanitized(): HomeWidgetSettings = copy(
    launcherTheme = (launcherTheme as LauncherThemeStyle?) ?: LauncherThemeStyle.GLASSMORPHISM,
    combinedHeroStyle = (combinedHeroStyle as CombinedHeroStyle?) ?: CombinedHeroStyle.SEPARATE,
    clockWidgetStyle = (clockWidgetStyle as ClockWidgetStyle?) ?: ClockWidgetStyle.MINIMAL,
    dateWidgetStyle = (dateWidgetStyle as DateWidgetStyle?) ?: DateWidgetStyle.SUBTITLE,
    clockPosition = (clockPosition as ClockWidgetPosition?) ?: ClockWidgetPosition.TOP_LEFT,
    menuRowStyle = (menuRowStyle as MenuRowStyle?) ?: MenuRowStyle.GLASS_RECT,
    menuRowPosition = (menuRowPosition as MenuRowPosition?) ?: MenuRowPosition.BOTTOM_LEFT
)
