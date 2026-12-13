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

enum class ClockWidgetStyle(val label: String, val subtitle: String) {
    MINIMAL("Minimal", "Clean thin typography"),
    GLASS_CARD("Glass Card", "Frosted glass clock card"),
    BOLD_HERO("Bold Display", "Large editorial timepiece"),
    COMPACT_PILL("Compact Pill", "Single-line frosted badge"),
    AMBIENT_ACCENT("Ambient Bar", "Vertical glow bar & tabular time"),
    ZEN_SERENE("Zen Serene", "Airy extra-light timepiece & hairline");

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
    val clockWidgetStyle: ClockWidgetStyle = ClockWidgetStyle.MINIMAL,
    val dateWidgetStyle: DateWidgetStyle = DateWidgetStyle.SUBTITLE,
    val clockPosition: ClockWidgetPosition = ClockWidgetPosition.TOP_LEFT,
    val menuRowStyle: MenuRowStyle = MenuRowStyle.GLASS_RECT,
    val menuRowPosition: MenuRowPosition = MenuRowPosition.BOTTOM_LEFT
)
