package com.rofiq.launcherly.features.weather.view

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AcUnit
import androidx.compose.material.icons.filled.Cloud
import androidx.compose.material.icons.filled.Grain
import androidx.compose.material.icons.filled.Thunderstorm
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material.icons.filled.WbCloudy
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.rofiq.launcherly.common.color.TVColors
import com.rofiq.launcherly.common.text_style.TVTypography
import com.rofiq.launcherly.features.home.view.component.FireTvSmokedGlass
import com.rofiq.launcherly.features.home.view.component.neutralGlassSurface
import com.rofiq.launcherly.features.home_layout.model.LauncherThemeStyle
import com.rofiq.launcherly.features.weather.model.WeatherData
import com.rofiq.launcherly.features.weather.model.WeatherIconKind
import com.rofiq.launcherly.features.weather.model.WeatherSettings
import com.rofiq.launcherly.features.weather.model.WeatherWidgetStyle
import com.rofiq.launcherly.features.weather.service.formatTemperature

private val WeatherTextShadow = Shadow(
    color = Color.Black.copy(alpha = 0.65f),
    offset = Offset(0f, 1.5f),
    blurRadius = 6f
)

fun WeatherIconKind.toVector(): ImageVector = when (this) {
    WeatherIconKind.CLEAR -> Icons.Default.WbSunny
    WeatherIconKind.PARTLY_CLOUDY -> Icons.Default.WbCloudy
    WeatherIconKind.CLOUDY, WeatherIconKind.FOG -> Icons.Default.Cloud
    WeatherIconKind.DRIZZLE -> Icons.Default.Grain
    WeatherIconKind.RAIN -> Icons.Default.WaterDrop
    WeatherIconKind.SNOW -> Icons.Default.AcUnit
    WeatherIconKind.STORM -> Icons.Default.Thunderstorm
}

private fun Modifier.weatherThemeSurface(
    launcherTheme: LauncherThemeStyle,
    shape: Shape,
): Modifier = when (launcherTheme) {
    LauncherThemeStyle.FIRE_TV -> this
        .clip(shape)
        .background(FireTvSmokedGlass.copy(alpha = 0.84f), shape)
        .border(1.dp, Color.White.copy(alpha = 0.16f), shape)

    LauncherThemeStyle.ZEN_MODE -> this
        .clip(shape)
        .background(TVColors.ZenWarmStone.copy(alpha = 0.78f), shape)
        .border(1.dp, TVColors.ZenWarmIvory.copy(alpha = 0.16f), shape)

    LauncherThemeStyle.GLASSMORPHISM, LauncherThemeStyle.TIZEN_OS ->
        this.neutralGlassSurface(shape)
}

/**
 * Renders the Home weather widget in the user's chosen [WeatherWidgetStyle] and active theme palette.
 */
@Composable
fun HomeWeatherWidget(
    weatherData: WeatherData,
    settings: WeatherSettings,
    launcherTheme: LauncherThemeStyle,
    horizontalAlignment: Alignment.Horizontal = Alignment.Start,
    modifier: Modifier = Modifier,
) {
    val temperatureText = remember(weatherData.temperatureC, settings.useFahrenheit) {
        formatTemperature(weatherData.temperatureC, settings.useFahrenheit)
    }
    val icon = weatherData.iconKind.toVector()
    val primaryColor = if (launcherTheme == LauncherThemeStyle.ZEN_MODE) {
        TVColors.ZenWarmIvory
    } else {
        TVColors.OnSurface
    }
    val secondaryColor = if (launcherTheme == LauncherThemeStyle.ZEN_MODE) {
        TVColors.ZenMutedText
    } else {
        TVColors.OnSurface.copy(alpha = 0.78f)
    }
    val iconTint = when (launcherTheme) {
        LauncherThemeStyle.ZEN_MODE -> TVColors.ZenSoftSage
        LauncherThemeStyle.FIRE_TV -> Color(0xFF93C5FD)
        LauncherThemeStyle.TIZEN_OS -> Color(0xFFBFDBFE)
        LauncherThemeStyle.GLASSMORPHISM -> TVColors.OnSurface
    }

    val containerMod = modifier
        .testTag("home_weather_badge")
        .widthIn(max = 300.dp)

    when (settings.widgetStyle) {
        WeatherWidgetStyle.COMPACT_PILL -> {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(7.dp),
                modifier = containerMod
                    .weatherThemeSurface(launcherTheme, CircleShape)
                    .padding(horizontal = 12.dp, vertical = 5.dp)
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = weatherData.conditionLabel,
                    tint = iconTint,
                    modifier = Modifier.size(14.dp)
                )
                Text(
                    text = "$temperatureText · ${weatherData.conditionLabel} · ${weatherData.cityName}",
                    style = TVTypography.BodySmall.copy(
                        color = primaryColor.copy(alpha = 0.94f),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        WeatherWidgetStyle.MINIMAL_TEXT -> {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(7.dp),
                modifier = containerMod.padding(vertical = 2.dp)
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = weatherData.conditionLabel,
                    tint = iconTint,
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = "$temperatureText · ${weatherData.conditionLabel}",
                    style = TVTypography.BodySmall.copy(
                        color = primaryColor,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium,
                        shadow = WeatherTextShadow
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = weatherData.cityName,
                    style = TVTypography.BodySmall.copy(
                        color = secondaryColor,
                        fontSize = 12.sp,
                        shadow = WeatherTextShadow
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        WeatherWidgetStyle.GLASS_CARD -> {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = containerMod
                    .weatherThemeSurface(launcherTheme, RoundedCornerShape(16.dp))
                    .padding(horizontal = 16.dp, vertical = 10.dp)
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = weatherData.conditionLabel,
                    tint = iconTint,
                    modifier = Modifier.size(24.dp)
                )
                Text(
                    text = temperatureText,
                    style = TVTypography.HeaderLarge.copy(
                        color = primaryColor,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.SemiBold
                    ),
                    maxLines = 1
                )
                Column(horizontalAlignment = horizontalAlignment) {
                    Text(
                        text = weatherData.conditionLabel,
                        style = TVTypography.BodySmall.copy(
                            color = primaryColor,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = weatherData.cityName,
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

        WeatherWidgetStyle.TEMP_ONLY -> {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = containerMod
                    .weatherThemeSurface(launcherTheme, CircleShape)
                    .padding(horizontal = 12.dp, vertical = 5.dp)
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = weatherData.conditionLabel,
                    tint = iconTint,
                    modifier = Modifier.size(15.dp)
                )
                Text(
                    text = temperatureText,
                    style = TVTypography.BodySmall.copy(
                        color = primaryColor,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold
                    ),
                    maxLines = 1
                )
            }
        }

        WeatherWidgetStyle.DETAILED_BAR -> {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = containerMod
                    .weatherThemeSurface(launcherTheme, RoundedCornerShape(14.dp))
                    .padding(horizontal = 12.dp, vertical = 7.dp)
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(26.dp)
                        .background(iconTint.copy(alpha = 0.16f), CircleShape)
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = weatherData.conditionLabel,
                        tint = iconTint,
                        modifier = Modifier.size(15.dp)
                    )
                }
                Text(
                    text = temperatureText,
                    style = TVTypography.BodyLarge.copy(
                        color = primaryColor,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.SemiBold
                    ),
                    maxLines = 1
                )
                Box(
                    modifier = Modifier
                        .width(1.dp)
                        .height(18.dp)
                        .background(Color.White.copy(alpha = 0.18f))
                )
                Text(
                    text = "${weatherData.conditionLabel} · ${weatherData.cityName}",
                    style = TVTypography.BodySmall.copy(
                        color = secondaryColor,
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
