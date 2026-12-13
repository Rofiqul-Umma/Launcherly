package com.rofiq.launcherly.features.home.view.component

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.rofiq.launcherly.R

/**
 * Samsung One UI TV continuous superellipse squircle path (1:1 aspect ratio).
 */
fun buildTizenSquirclePath(size: Size, insetPx: Float = 0f): Path {
    val left = insetPx
    val top = insetPx
    val w = (size.width - insetPx * 2f).coerceAtLeast(1f)
    val h = (size.height - insetPx * 2f).coerceAtLeast(1f)
    return Path().apply {
        moveTo(left + 0.5f * w, top)
        cubicTo(left + 0.88f * w, top, left + w, top + 0.12f * h, left + w, top + 0.5f * h)
        cubicTo(left + w, top + 0.88f * h, left + 0.88f * w, top + h, left + 0.5f * w, top + h)
        cubicTo(left + 0.12f * w, top + h, left, top + 0.88f * h, left, top + 0.5f * h)
        cubicTo(left, top + 0.12f * h, left + 0.12f * w, top, left + 0.5f * w, top)
        close()
    }
}

object TizenSquircleShape : Shape {
    override fun createOutline(
        size: Size,
        layoutDirection: LayoutDirection,
        density: Density
    ): Outline = Outline.Generic(buildTizenSquirclePath(size))
}

enum class TizenBrandPreset(@get:DrawableRes val markRes: Int? = null) {
    YOUTUBE(R.drawable.menu_app_youtube),
    YOUTUBE_MUSIC(R.drawable.menu_app_youtube_music),
    SMARTTUBE(R.drawable.menu_app_smarttube),
    NETFLIX(R.drawable.menu_app_netflix),
    SPOTIFY(R.drawable.menu_app_spotify),
    PRIME_VIDEO(R.drawable.menu_app_prime_video),
    DISNEY_PLUS(R.drawable.menu_app_disney_plus),
    MAX(R.drawable.menu_app_hbo_max),
    VIDIO(R.drawable.menu_app_vidio),
    VISION_PLUS(R.drawable.menu_app_vision_plus),
    IQIYI(R.drawable.menu_app_iqiyi),
    PLAY_STORE,
    PLAY_GAMES,
    SETTINGS,
    BROWSER,
}

fun resolveTizenBrandPreset(packageName: String, appName: String): TizenBrandPreset? {
    val pkg = packageName.lowercase().trim()
    val name = appName.lowercase().trim()

    return when {
        pkg == "com.google.android.youtube.tvmusic" || pkg == "com.google.android.apps.youtube.music" ||
            name == "youtube music" ->
            TizenBrandPreset.YOUTUBE_MUSIC

        pkg == "com.google.android.youtube.tv" || pkg == "com.google.android.youtube" || name == "youtube" ->
            TizenBrandPreset.YOUTUBE

        pkg == "org.smarttube.stable" || pkg == "org.smarttube.beta" || pkg == "app.smarttube.fdroid" ||
            pkg == "com.teamsmart.videomanager.tv" || pkg == "com.liskovsoft.smarttubetv.beta" ||
            name == "smarttube" || name == "smarttube beta" || name == "smarttubenext" ->
            TizenBrandPreset.SMARTTUBE

        pkg == "com.netflix.ninja" || pkg == "com.netflix.mediaclient" || name == "netflix" ->
            TizenBrandPreset.NETFLIX

        pkg == "com.spotify.tv.android" || pkg == "com.spotify.music" || name == "spotify" ->
            TizenBrandPreset.SPOTIFY

        pkg == "com.amazon.amazonvideo.livingroom" || pkg == "com.amazon.avod.thirdpartyclient" ||
            name == "prime video" || name == "amazon prime video" ->
            TizenBrandPreset.PRIME_VIDEO

        pkg == "com.disney.disneyplus" || name == "disney+" || name == "disney plus" ->
            TizenBrandPreset.DISNEY_PLUS

        pkg == "com.wbd.stream" || pkg == "com.hbo.hbonow" || name == "max" || name == "hbo max" ->
            TizenBrandPreset.MAX

        pkg == "com.vidio.android.tv" || pkg == "com.vidio.android" || name == "vidio" ->
            TizenBrandPreset.VIDIO

        pkg == "id.visionplus.android.atv" || pkg == "id.visionplus.android" || name == "vision+" ->
            TizenBrandPreset.VISION_PLUS

        pkg == "com.iqiyi.i18n.tv" || pkg == "com.iqiyi.i18n" || name == "iqiyi" ->
            TizenBrandPreset.IQIYI

        pkg.contains("play.games") || name.contains("play games") ->
            TizenBrandPreset.PLAY_GAMES

        pkg == "com.android.vending" || name.contains("play store") ->
            TizenBrandPreset.PLAY_STORE

        pkg.contains("settings") || name == "settings" ->
            TizenBrandPreset.SETTINGS

        pkg.contains("chrome") || pkg.contains("browser") || name.contains("browser") || name == "internet" ->
            TizenBrandPreset.BROWSER

        else -> null
    }
}

fun TizenBrandPreset.ambientGlowColor(): Color = when (this) {
    TizenBrandPreset.YOUTUBE -> Color(0xFFFF3B5C)
    TizenBrandPreset.YOUTUBE_MUSIC -> Color(0xFFFF4D79)
    TizenBrandPreset.SMARTTUBE -> Color(0xFF22B8CC)
    TizenBrandPreset.NETFLIX -> Color(0xFFE50914)
    TizenBrandPreset.SPOTIFY -> Color(0xFF1ED760)
    TizenBrandPreset.PRIME_VIDEO -> Color(0xFF00A8E1)
    TizenBrandPreset.DISNEY_PLUS -> Color(0xFF22D3EE)
    TizenBrandPreset.MAX -> Color(0xFFA78BFA)
    TizenBrandPreset.VIDIO -> Color(0xFFF43F5E)
    TizenBrandPreset.VISION_PLUS -> Color(0xFF38BDF8)
    TizenBrandPreset.IQIYI -> Color(0xFF22C55E)
    TizenBrandPreset.PLAY_STORE -> Color(0xFF60A5FA)
    TizenBrandPreset.PLAY_GAMES -> Color(0xFF34D399)
    TizenBrandPreset.SETTINGS -> Color(0xFF94A3B8)
    TizenBrandPreset.BROWSER -> Color(0xFF818CF8)
}

private fun TizenBrandPreset.bannerGradientColors(): List<Color> = when (this) {
    TizenBrandPreset.YOUTUBE -> listOf(Color(0xFF561224), Color(0xFF1D080F))
    TizenBrandPreset.YOUTUBE_MUSIC -> listOf(Color(0xFF54253E), Color(0xFF1C0C18))
    TizenBrandPreset.SMARTTUBE -> listOf(Color(0xFF194356), Color(0xFF0A1725))
    TizenBrandPreset.NETFLIX -> listOf(Color(0xFF2E1E24), Color(0xFF0E0C10))
    TizenBrandPreset.SPOTIFY -> listOf(Color(0xFF104931), Color(0xFF071E14))
    TizenBrandPreset.PRIME_VIDEO -> listOf(Color(0xFF173A66), Color(0xFF091426))
    TizenBrandPreset.DISNEY_PLUS -> listOf(Color(0xFF105463), Color(0xFF081A28))
    TizenBrandPreset.MAX -> listOf(Color(0xFF353242), Color(0xFF12111A))
    TizenBrandPreset.VIDIO -> listOf(Color(0xFF5C1B37), Color(0xFF240917))
    TizenBrandPreset.VISION_PLUS -> listOf(Color(0xFF164354), Color(0xFF0B1A26))
    TizenBrandPreset.IQIYI -> listOf(Color(0xFF174A36), Color(0xFF091E19))
    TizenBrandPreset.PLAY_STORE -> listOf(Color(0xFFF8FAFC), Color(0xFFE2E8F0))
    TizenBrandPreset.PLAY_GAMES -> listOf(Color(0xFF00B853), Color(0xFF007A36))
    TizenBrandPreset.SETTINGS -> listOf(Color(0xFF425874), Color(0xFF1F2B3B))
    TizenBrandPreset.BROWSER -> listOf(Color(0xFF5B35F5), Color(0xFF381AC7))
}

@Composable
fun FireTvCustomBannerArtwork(
    preset: TizenBrandPreset,
    modifier: Modifier = Modifier,
) {
    val bgColors = preset.bannerGradientColors()
    val glowHighlight = if (preset == TizenBrandPreset.PLAY_STORE) {
        Color.White.copy(alpha = 0.65f)
    } else {
        preset.ambientGlowColor().copy(alpha = 0.18f)
    }

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .fillMaxSize()
            .testTag("fire_tv_custom_art_${preset.name.lowercase()}")
            .background(
                Brush.linearGradient(
                    colors = bgColors,
                    start = Offset.Zero,
                    end = Offset(Float.POSITIVE_INFINITY, Float.POSITIVE_INFINITY)
                )
            )
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.radialGradient(
                        colors = listOf(glowHighlight, Color.Transparent),
                        center = Offset(0f, 0f),
                        radius = 420f
                    )
                )
        )
        val markRes = preset.markRes
        if (markRes != null) {
            Image(
                painter = painterResource(R.drawable.menu_app_squircle_texture),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                alpha = 0.22f,
                modifier = Modifier.fillMaxSize()
            )
            MenuAppMark(markRes, Modifier.size(width = 96.dp, height = 52.dp))
        } else {
            when (preset) {
                TizenBrandPreset.PLAY_STORE -> PlayStoreLogoOnly(Modifier.size(48.dp))
                TizenBrandPreset.PLAY_GAMES -> PlayGamesLogoOnly(containerSize = 54.dp, iconSize = 32.dp)
                TizenBrandPreset.SETTINGS -> SettingsLogoOnly(containerSize = 52.dp, iconSize = 30.dp)
                TizenBrandPreset.BROWSER -> BrowserInternetLogoOnly(Modifier.size(54.dp))
                else -> Unit
            }
        }
    }
}

@Composable
fun TizenCustomAppArtwork(
    preset: TizenBrandPreset,
    modifier: Modifier = Modifier,
) {
    val bgBrush = Brush.verticalGradient(preset.bannerGradientColors())

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .fillMaxSize()
            .testTag("tizen_custom_art_${preset.name.lowercase()}")
            .background(bgBrush)
    ) {
        val markRes = preset.markRes
        if (markRes != null) {
            Image(
                painter = painterResource(R.drawable.menu_app_squircle_texture),
                contentDescription = null,
                contentScale = ContentScale.FillBounds,
                alpha = 0.26f,
                modifier = Modifier.fillMaxSize()
            )
            MenuAppMark(markRes, Modifier.size(width = 78.dp, height = 60.dp))
        } else {
            when (preset) {
                TizenBrandPreset.PLAY_STORE -> PlayStoreLogoOnly()
                TizenBrandPreset.PLAY_GAMES -> PlayGamesLogoOnly()
                TizenBrandPreset.SETTINGS -> SettingsLogoOnly()
                TizenBrandPreset.BROWSER -> BrowserInternetLogoOnly()
                else -> Unit
            }
        }
    }
}

@Composable
internal fun MenuAppMark(@DrawableRes markRes: Int, modifier: Modifier = Modifier) {
    Image(
        painter = painterResource(markRes),
        contentDescription = null,
        contentScale = ContentScale.Fit,
        modifier = modifier
    )
}

@Composable
private fun PlayStoreLogoOnly(modifier: Modifier = Modifier.size(58.dp)) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val cy = h / 2f
        val apexX = w * 0.90f
        val midX = w * 0.54f
        drawPath(
            path = Path().apply {
                moveTo(w * 0.12f, h * 0.10f)
                lineTo(midX, cy)
                lineTo(w * 0.12f, h * 0.90f)
                close()
            },
            color = Color(0xFF00B8FF)
        )
        drawPath(
            path = Path().apply {
                moveTo(w * 0.12f, h * 0.10f)
                lineTo(apexX, cy)
                lineTo(midX, cy)
                close()
            },
            color = Color(0xFF00D864)
        )
        drawPath(
            path = Path().apply {
                moveTo(midX, cy)
                lineTo(apexX, cy)
                lineTo(w * 0.12f, h * 0.90f)
                close()
            },
            color = Color(0xFFFF334B)
        )
        drawPath(
            path = Path().apply {
                moveTo(midX, cy * 0.72f)
                lineTo(apexX, cy)
                lineTo(midX, cy * 1.28f)
                close()
            },
            color = Color(0xFFFFC400)
        )
    }
}

@Composable
private fun PlayGamesLogoOnly(
    containerSize: androidx.compose.ui.unit.Dp = 64.dp,
    iconSize: androidx.compose.ui.unit.Dp = 40.dp,
) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .size(containerSize)
            .background(Color.White.copy(alpha = 0.22f), CircleShape)
    ) {
        Icon(
            imageVector = Icons.Default.SportsEsports,
            contentDescription = null,
            tint = Color.White,
            modifier = Modifier.size(iconSize)
        )
    }
}

@Composable
private fun SettingsLogoOnly(
    containerSize: androidx.compose.ui.unit.Dp = 62.dp,
    iconSize: androidx.compose.ui.unit.Dp = 38.dp,
) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .size(containerSize)
            .background(Color.White.copy(alpha = 0.16f), RoundedCornerShape(18.dp))
    ) {
        Icon(
            imageVector = Icons.Default.Settings,
            contentDescription = null,
            tint = Color.White,
            modifier = Modifier.size(iconSize)
        )
    }
}

@Composable
private fun BrowserInternetLogoOnly(modifier: Modifier = Modifier.size(66.dp)) {
    Canvas(modifier = modifier) {
        val sphereRadius = size.minDimension * 0.34f
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color.White, Color(0xFFDAD7FF)),
                center = Offset(center.x - sphereRadius * 0.25f, center.y - sphereRadius * 0.25f),
                radius = sphereRadius * 1.4f
            ),
            radius = sphereRadius
        )
        rotate(degrees = -34f, pivot = center) {
            drawArc(
                brush = Brush.linearGradient(
                    listOf(Color(0xFF7B9CFF), Color(0xFF47E6FF))
                ),
                startAngle = -20f,
                sweepAngle = 220f,
                useCenter = false,
                topLeft = Offset(center.x - size.width * 0.44f, center.y - size.height * 0.14f),
                size = Size(size.width * 0.88f, size.height * 0.28f),
                style = Stroke(width = 5.2.dp.toPx(), cap = StrokeCap.Round)
            )
        }
    }
}
