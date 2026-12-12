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

@Composable
fun TizenCustomAppArtwork(
    preset: TizenBrandPreset,
    modifier: Modifier = Modifier,
) {
    val bgBrush = when (preset) {
        TizenBrandPreset.YOUTUBE -> Brush.verticalGradient(
            listOf(Color(0xFF500F20), Color(0xFF1C080E))
        )

        TizenBrandPreset.YOUTUBE_MUSIC -> Brush.verticalGradient(
            listOf(Color(0xFF51253A), Color(0xFF1C0D18))
        )

        TizenBrandPreset.NETFLIX -> Brush.verticalGradient(
            listOf(Color(0xFF282226), Color(0xFF0F0D11))
        )

        TizenBrandPreset.SPOTIFY -> Brush.verticalGradient(
            listOf(Color(0xFF11452F), Color(0xFF092217))
        )

        TizenBrandPreset.PRIME_VIDEO -> Brush.verticalGradient(
            listOf(Color(0xFF1A365E), Color(0xFF0A1428))
        )

        TizenBrandPreset.DISNEY_PLUS -> Brush.verticalGradient(
            listOf(Color(0xFF11515E), Color(0xFF091B2A))
        )

        TizenBrandPreset.MAX -> Brush.verticalGradient(
            listOf(Color(0xFF363340), Color(0xFF14131B))
        )

        TizenBrandPreset.VIDIO -> Brush.verticalGradient(
            listOf(Color(0xFF591D37), Color(0xFF270A1A))
        )

        TizenBrandPreset.VISION_PLUS -> Brush.verticalGradient(
            listOf(Color(0xFF163F4D), Color(0xFF0C1B26))
        )

        TizenBrandPreset.IQIYI -> Brush.verticalGradient(
            listOf(Color(0xFF184734), Color(0xFF0A201B))
        )

        TizenBrandPreset.PLAY_STORE -> Brush.verticalGradient(
            listOf(Color(0xFFFFFFFF), Color(0xFFE8EEF6))
        )

        TizenBrandPreset.PLAY_GAMES -> Brush.verticalGradient(
            listOf(Color(0xFF00C853), Color(0xFF008B3C))
        )

        TizenBrandPreset.SETTINGS -> Brush.verticalGradient(
            listOf(Color(0xFF4B6382), Color(0xFF263447))
        )

        TizenBrandPreset.BROWSER -> Brush.verticalGradient(
            listOf(Color(0xFF6335FF), Color(0xFF441EE0))
        )
    }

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
private fun PlayStoreLogoOnly() {
    Canvas(modifier = Modifier.size(58.dp)) {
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
private fun PlayGamesLogoOnly() {
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .size(64.dp)
            .background(Color.White.copy(alpha = 0.22f), CircleShape)
    ) {
        Icon(
            imageVector = Icons.Default.SportsEsports,
            contentDescription = null,
            tint = Color.White,
            modifier = Modifier.size(40.dp)
        )
    }
}

@Composable
private fun SettingsLogoOnly() {
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .size(62.dp)
            .background(Color.White.copy(alpha = 0.16f), RoundedCornerShape(20.dp))
    ) {
        Icon(
            imageVector = Icons.Default.Settings,
            contentDescription = null,
            tint = Color.White,
            modifier = Modifier.size(38.dp)
        )
    }
}

@Composable
private fun BrowserInternetLogoOnly() {
    Canvas(modifier = Modifier.size(66.dp)) {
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
