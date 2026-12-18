package com.rofiq.launcherly.features.home.view.component

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.rofiq.launcherly.common.color.TVColors
import com.rofiq.launcherly.common.text_style.TVTypography
import com.rofiq.launcherly.features.home_layout.model.CombinedHeroStyle
import com.rofiq.launcherly.features.home_layout.model.DateWidgetStyle
import com.rofiq.launcherly.features.home_layout.model.LauncherThemeStyle
import com.rofiq.launcherly.features.weather.model.WeatherData
import com.rofiq.launcherly.features.weather.model.WeatherSettings
import com.rofiq.launcherly.features.weather.service.formatShortTemperature
import com.rofiq.launcherly.features.weather.service.formatTemperature
import com.rofiq.launcherly.features.weather.view.toVector
import com.rofiq.launcherly.features.weather.view.weatherThemeSurface

private val HeroTextShadow = Shadow(
    color = Color.Black.copy(alpha = 0.65f),
    offset = Offset(0f, 2f),
    blurRadius = 8f
)

/**
 * Splits a formatted time string such as `"10:42 pm"`, `"22:42"`, or `"10:42:09 pm"` into
 * `(hour, minute, meridiem)`.
 */
fun splitTimeForFlipTiles(timeText: String): Triple<String, String, String> {
    val trimmed = timeText.trim()
    val spaceParts = trimmed.split(" ", limit = 2)
    val mainPart = spaceParts.firstOrNull().orEmpty()
    val meridiem = spaceParts.getOrNull(1).orEmpty().lowercase()
    val colonParts = mainPart.split(":")
    val hour = colonParts.getOrNull(0)?.ifBlank { "12" } ?: "12"
    val minute = colonParts.getOrNull(1)?.ifBlank { "00" } ?: "00"
    return Triple(hour, minute, meridiem)
}

@Composable
fun SplitFlipTilesClockWidget(
    timeText: String,
    dateText: String,
    dateStyle: DateWidgetStyle,
    accentColor: Color,
    horizontalAlignment: Alignment.Horizontal,
    modifier: Modifier = Modifier,
) {
    val (hour, minute, meridiem) = remember(timeText) { splitTimeForFlipTiles(timeText) }
    val showDate = dateStyle != DateWidgetStyle.HIDDEN

    Column(
        horizontalAlignment = horizontalAlignment,
        verticalArrangement = Arrangement.spacedBy(8.dp),
        modifier = modifier
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FlipTileDigitBox(value = hour)
            Text(
                text = ":",
                style = TVTypography.HeaderLarge.copy(
                    color = accentColor,
                    fontSize = 30.sp,
                    fontWeight = FontWeight.Bold,
                    shadow = HeroTextShadow
                )
            )
            FlipTileDigitBox(value = minute)
        }

        val subtitle = when {
            showDate && meridiem.isNotEmpty() -> "$dateText · $meridiem"
            showDate -> dateText
            meridiem.isNotEmpty() -> meridiem
            else -> ""
        }
        if (subtitle.isNotEmpty()) {
            if (dateStyle == DateWidgetStyle.GLASS_CHIP && showDate) {
                Box(
                    modifier = Modifier
                        .neutralGlassSurface(CircleShape)
                        .padding(horizontal = 12.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = subtitle,
                        style = TVTypography.BodySmall.copy(
                            color = Color.White.copy(alpha = 0.92f),
                            fontSize = 13.sp
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            } else {
                Text(
                    text = subtitle,
                    style = TVTypography.BodySmall.copy(
                        color = TVColors.OnSurface.copy(alpha = 0.84f),
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium,
                        shadow = HeroTextShadow
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun FlipTileDigitBox(value: String) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .size(width = 58.dp, height = 62.dp)
            .neutralGlassSurface(RoundedCornerShape(14.dp))
    ) {
        Text(
            text = value,
            style = TVTypography.HeaderLarge.copy(
                color = TVColors.OnSurface,
                fontSize = 32.sp,
                fontWeight = FontWeight.SemiBold,
                fontFeatureSettings = "tnum"
            ),
            maxLines = 1
        )
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(1.dp)
                .background(Color.Black.copy(alpha = 0.35f))
        )
    }
}

@Composable
fun CombinedHeroWidget(
    style: CombinedHeroStyle,
    timeText: String,
    dateText: String,
    dateStyle: DateWidgetStyle,
    weatherData: WeatherData?,
    weatherSettings: WeatherSettings,
    launcherTheme: LauncherThemeStyle,
    accentColor: Color,
    horizontalAlignment: Alignment.Horizontal,
    modifier: Modifier = Modifier,
) {
    val showDate = dateStyle != DateWidgetStyle.HIDDEN
    val activeWeather = weatherData?.takeIf { weatherSettings.enabled }
    val showWeather = activeWeather != null
    val primaryColor = if (launcherTheme == LauncherThemeStyle.ZEN_MODE || style == CombinedHeroStyle.ZEN_MONOLITH) {
        TVColors.ZenWarmIvory
    } else {
        TVColors.OnSurface
    }
    val secondaryColor = if (launcherTheme == LauncherThemeStyle.ZEN_MODE || style == CombinedHeroStyle.ZEN_MONOLITH) {
        TVColors.ZenMutedText
    } else {
        TVColors.OnSurface.copy(alpha = 0.78f)
    }
    val iconTint = when {
        style == CombinedHeroStyle.ZEN_MONOLITH || launcherTheme == LauncherThemeStyle.ZEN_MODE -> TVColors.ZenSoftSage
        launcherTheme == LauncherThemeStyle.FIRE_TV -> Color(0xFF93C5FD)
        launcherTheme == LauncherThemeStyle.TIZEN_OS -> Color(0xFFBFDBFE)
        else -> TVColors.OnSurface
    }

    when (style) {
        CombinedHeroStyle.SEPARATE -> Unit

        CombinedHeroStyle.UNIFIED_GLASS_HUB -> {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(18.dp),
                modifier = modifier
                    .weatherThemeSurface(launcherTheme, RoundedCornerShape(20.dp))
                    .padding(horizontal = 22.dp, vertical = 14.dp)
            ) {
                Column(horizontalAlignment = Alignment.Start) {
                    Text(
                        text = timeText,
                        style = TVTypography.HeaderLarge.copy(
                            color = primaryColor,
                            fontSize = 34.sp,
                            fontWeight = FontWeight.Medium,
                            fontFeatureSettings = "tnum"
                        ),
                        maxLines = 1
                    )
                    if (showDate) {
                        Text(
                            text = dateText,
                            style = TVTypography.BodySmall.copy(
                                color = secondaryColor,
                                fontSize = 13.5.sp
                            ),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                if (activeWeather != null) {
                    Box(
                        modifier = Modifier
                            .width(1.dp)
                            .height(48.dp)
                            .background(Color.White.copy(alpha = 0.20f))
                    )
                    Column(horizontalAlignment = Alignment.Start) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = activeWeather.iconKind.toVector(),
                                contentDescription = activeWeather.conditionLabel,
                                tint = iconTint,
                                modifier = Modifier.size(24.dp)
                            )
                            Text(
                                text = formatTemperature(activeWeather.temperatureC, weatherSettings.useFahrenheit),
                                style = TVTypography.HeaderLarge.copy(
                                    color = primaryColor,
                                    fontSize = 26.sp,
                                    fontWeight = FontWeight.SemiBold
                                ),
                                maxLines = 1
                            )
                        }
                        Text(
                            text = "${activeWeather.conditionLabel} · ${activeWeather.cityName}",
                            style = TVTypography.BodySmall.copy(
                                color = secondaryColor,
                                fontSize = 13.sp
                            ),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }

        CombinedHeroStyle.EDITORIAL_HORIZON -> {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                modifier = modifier
            ) {
                Text(
                    text = timeText,
                    style = TVTypography.HeaderLarge.copy(
                        color = primaryColor,
                        fontSize = 54.sp,
                        fontWeight = FontWeight.Thin,
                        letterSpacing = (-1.0).sp,
                        fontFeatureSettings = "tnum",
                        shadow = HeroTextShadow
                    ),
                    maxLines = 1
                )
                if (showDate || showWeather) {
                    Box(
                        modifier = Modifier
                            .width(3.dp)
                            .height(46.dp)
                            .background(accentColor.copy(alpha = 0.92f), CircleShape)
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        if (showDate) {
                            Text(
                                text = dateText,
                                style = TVTypography.BodyLarge.copy(
                                    color = primaryColor,
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Medium,
                                    shadow = HeroTextShadow
                                ),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        if (activeWeather != null) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = activeWeather.iconKind.toVector(),
                                    contentDescription = activeWeather.conditionLabel,
                                    tint = iconTint,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = "${formatTemperature(activeWeather.temperatureC, weatherSettings.useFahrenheit)} · ${activeWeather.conditionLabel} · ${activeWeather.cityName}",
                                    style = TVTypography.BodySmall.copy(
                                        color = secondaryColor,
                                        fontSize = 14.sp,
                                        shadow = HeroTextShadow
                                    ),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }
        }

        CombinedHeroStyle.BENTO_DUO -> {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = modifier
            ) {
                Column(
                    horizontalAlignment = Alignment.Start,
                    modifier = Modifier
                        .weatherThemeSurface(launcherTheme, RoundedCornerShape(18.dp))
                        .padding(horizontal = 18.dp, vertical = 12.dp)
                ) {
                    Text(
                        text = timeText,
                        style = TVTypography.HeaderLarge.copy(
                            color = primaryColor,
                            fontSize = 28.sp,
                            fontWeight = FontWeight.SemiBold,
                            fontFeatureSettings = "tnum"
                        ),
                        maxLines = 1
                    )
                    if (showDate) {
                        Text(
                            text = dateText,
                            style = TVTypography.BodySmall.copy(
                                color = secondaryColor,
                                fontSize = 12.5.sp
                            ),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                if (activeWeather != null) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier
                            .weatherThemeSurface(launcherTheme, RoundedCornerShape(18.dp))
                            .padding(horizontal = 16.dp, vertical = 11.dp)
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(38.dp)
                                .background(iconTint.copy(alpha = 0.16f), CircleShape)
                        ) {
                            Icon(
                                imageVector = activeWeather.iconKind.toVector(),
                                contentDescription = activeWeather.conditionLabel,
                                tint = iconTint,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                        Column(horizontalAlignment = Alignment.Start) {
                            Text(
                                text = formatTemperature(activeWeather.temperatureC, weatherSettings.useFahrenheit),
                                style = TVTypography.HeaderLarge.copy(
                                    color = primaryColor,
                                    fontSize = 22.sp,
                                    fontWeight = FontWeight.SemiBold
                                ),
                                maxLines = 1
                            )
                            val feels = activeWeather.apparentTempC?.let {
                                " · Feels ${formatShortTemperature(it, weatherSettings.useFahrenheit)}"
                            }.orEmpty()
                            Text(
                                text = "${activeWeather.conditionLabel} · ${activeWeather.cityName}$feels",
                                style = TVTypography.BodySmall.copy(
                                    color = secondaryColor,
                                    fontSize = 11.5.sp
                                ),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }

        CombinedHeroStyle.CAPSULE_RIBBON -> {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = modifier
                    .weatherThemeSurface(launcherTheme, CircleShape)
                    .padding(horizontal = 18.dp, vertical = 9.dp)
            ) {
                Text(
                    text = timeText,
                    style = TVTypography.BodyLarge.copy(
                        color = primaryColor,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.SemiBold,
                        fontFeatureSettings = "tnum"
                    ),
                    maxLines = 1
                )
                if (showDate) {
                    Box(
                        modifier = Modifier
                            .width(1.dp)
                            .height(16.dp)
                            .background(Color.White.copy(alpha = 0.22f))
                    )
                    Text(
                        text = dateText,
                        style = TVTypography.BodySmall.copy(
                            color = secondaryColor,
                            fontSize = 13.5.sp,
                            fontWeight = FontWeight.Medium
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                if (activeWeather != null) {
                    Box(
                        modifier = Modifier
                            .width(1.dp)
                            .height(16.dp)
                            .background(Color.White.copy(alpha = 0.22f))
                    )
                    Icon(
                        imageVector = activeWeather.iconKind.toVector(),
                        contentDescription = activeWeather.conditionLabel,
                        tint = iconTint,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = "${formatTemperature(activeWeather.temperatureC, weatherSettings.useFahrenheit)} · ${activeWeather.conditionLabel}",
                        style = TVTypography.BodySmall.copy(
                            color = primaryColor,
                            fontSize = 13.5.sp,
                            fontWeight = FontWeight.Medium
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }

        CombinedHeroStyle.ZEN_MONOLITH -> {
            Column(
                horizontalAlignment = horizontalAlignment,
                verticalArrangement = Arrangement.spacedBy(7.dp),
                modifier = modifier
            ) {
                Text(
                    text = timeText,
                    style = TVTypography.HeaderLarge.copy(
                        color = TVColors.ZenWarmIvory,
                        fontSize = 54.sp,
                        fontWeight = FontWeight.ExtraLight,
                        fontFeatureSettings = "tnum",
                        shadow = HeroTextShadow
                    ),
                    maxLines = 1
                )
                Box(
                    modifier = Modifier
                        .width(34.dp)
                        .height(1.5.dp)
                        .background(TVColors.ZenSoftSage.copy(alpha = 0.90f), CircleShape)
                )
                if (showDate) {
                    Text(
                        text = dateText,
                        style = TVTypography.BodySmall.copy(
                            color = TVColors.ZenMutedText,
                            fontSize = 14.sp,
                            shadow = HeroTextShadow
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                if (activeWeather != null) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(7.dp),
                        modifier = Modifier
                            .background(TVColors.ZenWarmStone.copy(alpha = 0.78f), CircleShape)
                            .border(1.dp, TVColors.ZenWarmIvory.copy(alpha = 0.16f), CircleShape)
                            .padding(horizontal = 14.dp, vertical = 6.dp)
                    ) {
                        Icon(
                            imageVector = activeWeather.iconKind.toVector(),
                            contentDescription = activeWeather.conditionLabel,
                            tint = TVColors.ZenSoftSage,
                            modifier = Modifier.size(15.dp)
                        )
                        Text(
                            text = "${formatTemperature(activeWeather.temperatureC, weatherSettings.useFahrenheit)} · ${activeWeather.conditionLabel} · ${activeWeather.cityName}",
                            style = TVTypography.BodySmall.copy(
                                color = TVColors.ZenWarmIvory,
                                fontSize = 12.5.sp,
                                fontWeight = FontWeight.Medium
                            ),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }

        CombinedHeroStyle.FORECAST_PANORAMA -> {
            Column(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = modifier
                    .widthIn(min = 340.dp, max = 460.dp)
                    .weatherThemeSurface(launcherTheme, RoundedCornerShape(20.dp))
                    .padding(horizontal = 20.dp, vertical = 14.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.Top,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(horizontalAlignment = Alignment.Start) {
                        Text(
                            text = timeText,
                            style = TVTypography.HeaderLarge.copy(
                                color = primaryColor,
                                fontSize = 30.sp,
                                fontWeight = FontWeight.Medium,
                                fontFeatureSettings = "tnum"
                            ),
                            maxLines = 1
                        )
                        if (showDate) {
                            Text(
                                text = dateText,
                                style = TVTypography.BodySmall.copy(
                                    color = secondaryColor,
                                    fontSize = 13.sp
                                ),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    if (activeWeather != null) {
                        Column(horizontalAlignment = Alignment.End) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = activeWeather.iconKind.toVector(),
                                    contentDescription = activeWeather.conditionLabel,
                                    tint = iconTint,
                                    modifier = Modifier.size(22.dp)
                                )
                                Text(
                                    text = formatTemperature(activeWeather.temperatureC, weatherSettings.useFahrenheit),
                                    style = TVTypography.HeaderLarge.copy(
                                        color = primaryColor,
                                        fontSize = 24.sp,
                                        fontWeight = FontWeight.SemiBold
                                    ),
                                    maxLines = 1
                                )
                            }
                            Text(
                                text = "${activeWeather.conditionLabel} · ${activeWeather.cityName}",
                                style = TVTypography.BodySmall.copy(
                                    color = secondaryColor,
                                    fontSize = 12.sp
                                ),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }

                if (activeWeather != null &&
                    (activeWeather.hourlyForecast.isNotEmpty() || activeWeather.humidityPercent != null)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(1.dp)
                            .background(Color.White.copy(alpha = 0.14f))
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            activeWeather.hourlyForecast.take(3).forEach { slot ->
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Text(
                                        text = slot.timeLabel,
                                        style = TVTypography.BodySmall.copy(
                                            color = secondaryColor,
                                            fontSize = 11.5.sp
                                        )
                                    )
                                    Icon(
                                        imageVector = slot.iconKind.toVector(),
                                        contentDescription = null,
                                        tint = iconTint,
                                        modifier = Modifier.size(13.dp)
                                    )
                                    Text(
                                        text = formatShortTemperature(slot.temperatureC, weatherSettings.useFahrenheit),
                                        style = TVTypography.BodySmall.copy(
                                            color = primaryColor,
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                    )
                                }
                            }
                        }
                        activeWeather.humidityPercent?.let { hum ->
                            Text(
                                text = "Humidity $hum%",
                                style = TVTypography.BodySmall.copy(
                                    color = iconTint,
                                    fontSize = 11.5.sp,
                                    fontWeight = FontWeight.Medium
                                ),
                                maxLines = 1
                            )
                        }
                    }
                }
            }
        }
    }
}
