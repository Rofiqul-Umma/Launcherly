package com.rofiq.launcherly.features.favorite_apps.view

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.StarBorder
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.bumptech.glide.integration.compose.ExperimentalGlideComposeApi
import com.bumptech.glide.integration.compose.GlideImage
import com.rofiq.launcherly.common.color.TVColors
import com.rofiq.launcherly.common.input.onTvConfirm
import com.rofiq.launcherly.common.input.requestFocusSafely
import com.rofiq.launcherly.common.text_style.TVTypography
import com.rofiq.launcherly.common.widgets.FocusTileProgressIndicator
import com.rofiq.launcherly.common.widgets.TvSettingsScreenShell
import com.rofiq.launcherly.common.widgets.TvSettingsToggleBadge
import com.rofiq.launcherly.features.favorite_apps.view_model.AllAppsErrorState
import com.rofiq.launcherly.features.favorite_apps.view_model.AllAppsLoadedState
import com.rofiq.launcherly.features.favorite_apps.view_model.FavoriteAppsLoadedState
import com.rofiq.launcherly.features.favorite_apps.view_model.FavoriteAppsViewModel
import com.rofiq.launcherly.features.home.model.AppInfoModel
import com.rofiq.launcherly.features.home_layout.model.LauncherThemeStyle
import com.rofiq.launcherly.features.home_layout.view_model.HomeWidgetSettingsViewModel

@Composable
fun FavoriteAppsSettingsPage(
    @Suppress("UNUSED_PARAMETER") navController: NavController,
    favoriteAppsVM: FavoriteAppsViewModel = hiltViewModel(),
    homeWidgetSettingsVM: HomeWidgetSettingsViewModel = hiltViewModel(),
) {
    val favoriteAppsState by favoriteAppsVM.favoriteAppsState.collectAsState()
    val allAppsState by favoriteAppsVM.allAppsState.collectAsState()
    val widgetSettings by homeWidgetSettingsVM.settings.collectAsState()

    LaunchedEffect(Unit) {
        favoriteAppsVM.fetchFavoriteApps()
        favoriteAppsVM.fetchAllApps()
    }

    val favoritePackages =
        if (favoriteAppsState is FavoriteAppsLoadedState) {
            (favoriteAppsState as FavoriteAppsLoadedState).apps
                .map { it.packageName }
                .toSet()
        } else {
            emptySet()
        }

    TvSettingsScreenShell(
        title = "Favorite Apps",
        subtitle = "Pin apps to display on your Home screen dock",
        launcherTheme = widgetSettings.launcherTheme,
        trailingHeaderContent = {
            if (allAppsState is AllAppsLoadedState) {
                Box(
                    modifier = Modifier
                        .background(TVColors.SurfaceVariant, CircleShape)
                        .border(1.dp, Color.White.copy(alpha = 0.14f), CircleShape)
                        .padding(horizontal = 14.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = "${favoritePackages.size} pinned",
                        style = TVTypography.BodySmall.copy(
                            color = TVColors.OnSurface,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    )
                }
            }
        }
    ) {
        when (val state = allAppsState) {
            is AllAppsLoadedState -> {
                val apps = state.apps
                if (apps.isEmpty()) {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "No apps found",
                            style = TVTypography.BodyLarge.copy(color = TVColors.OnSurface),
                            textAlign = TextAlign.Center
                        )
                    }
                } else {
                    FavoriteAppsList(
                        apps = apps,
                        favoritePackages = favoritePackages,
                        launcherTheme = widgetSettings.launcherTheme,
                        onToggleFavorite = { packageName ->
                            val appToAdd = apps.find { it.packageName == packageName }
                            if (appToAdd != null) {
                                if (packageName in favoritePackages) {
                                    favoriteAppsVM.removeFavoriteApp(packageName)
                                } else {
                                    favoriteAppsVM.addFavoriteApp(appToAdd)
                                }
                            }
                        }
                    )
                }
            }

            is AllAppsErrorState -> {
                Text(
                    text = state.message,
                    style = TVTypography.BodyLarge.copy(color = TVColors.OnSurface),
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            else -> {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    FocusTileProgressIndicator(color = TVColors.OnSurface, size = 35.dp)
                }
            }
        }
    }
}

@Composable
fun FavoriteAppsList(
    apps: List<AppInfoModel>,
    favoritePackages: Set<String>,
    onToggleFavorite: (String) -> Unit,
    launcherTheme: LauncherThemeStyle = LauncherThemeStyle.GLASSMORPHISM,
) {
    val firstItemFocusRequester = remember { FocusRequester() }
    var hasRequestedInitialFocus by remember { mutableStateOf(false) }
    var isFirstItemFocused by remember { mutableStateOf(false) }

    LaunchedEffect(apps.size) {
        if (apps.isNotEmpty() && !hasRequestedInitialFocus) {
            requestFocusSafely(
                focusRequester = firstItemFocusRequester,
                isAlreadyFocused = { isFirstItemFocused }
            )
            if (isFirstItemFocused) {
                hasRequestedInitialFocus = true
            }
        }
    }

    LazyColumn(
        verticalArrangement = Arrangement.spacedBy(10.dp),
        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.fillMaxWidth()
    ) {
        itemsIndexed(
            items = apps,
            key = { _, app -> app.packageName }
        ) { index, app ->
            val isFavorite = app.packageName in favoritePackages

            FavoriteAppItem(
                app = app,
                isFavorite = isFavorite,
                launcherTheme = launcherTheme,
                focusRequester = if (index == 0) firstItemFocusRequester else null,
                onFirstFocusChanged = if (index == 0) { focused -> isFirstItemFocused = focused } else null,
                onToggleFavorite = { onToggleFavorite(app.packageName) }
            )
        }
    }
}

@OptIn(ExperimentalGlideComposeApi::class)
@Composable
fun FavoriteAppItem(
    app: AppInfoModel,
    isFavorite: Boolean,
    focusRequester: FocusRequester? = null,
    onFirstFocusChanged: ((Boolean) -> Unit)? = null,
    onToggleFavorite: () -> Unit,
    launcherTheme: LauncherThemeStyle = LauncherThemeStyle.GLASSMORPHISM,
) {
    var isFocused by remember { mutableStateOf(false) }
    val scaleState = animateFloatAsState(
        targetValue = if (isFocused) 1.025f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioNoBouncy,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "FavoriteItemScale"
    )
    val borderAlphaState = animateFloatAsState(
        targetValue = if (isFocused) 1f else 0f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioNoBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "FavoriteItemBorder"
    )

    val isTizenTheme = launcherTheme == LauncherThemeStyle.TIZEN_OS
    val isFireTvTheme = launcherTheme == LauncherThemeStyle.FIRE_TV
    val isZenTheme = launcherTheme == LauncherThemeStyle.ZEN_MODE
    val isOnLightSurface = (isTizenTheme || isFireTvTheme || isZenTheme) && isFocused

    val containerColor = when {
        isZenTheme && isFocused -> TVColors.ZenWarmIvory
        isOnLightSurface -> Color(0xFFF8FAFC)
        isZenTheme -> TVColors.ZenWarmStone.copy(alpha = 0.90f)
        isTizenTheme -> Color(0xFF1A1E26).copy(alpha = 0.88f)
        isFireTvTheme -> Color(0xFF141922).copy(alpha = 0.90f)
        isFocused -> TVColors.SurfaceVariant
        else -> TVColors.Surface.copy(alpha = 0.72f)
    }
    val textColor = when {
        isZenTheme && isFocused -> TVColors.ZenSumiInk
        isOnLightSurface -> Color(0xFF0B0E14)
        else -> TVColors.OnSurface
    }
    val starTint = when {
        isFavorite && isOnLightSurface -> Color(0xFFCA8A04)
        isFavorite -> Color(0xFFFACC15)
        isOnLightSurface -> Color(0xFF64748B)
        else -> TVColors.OnSurfaceVariant
    }

    Card(
        modifier = Modifier
            .fillMaxWidth(0.85f)
            .height(68.dp)
            .graphicsLayer {
                val s = scaleState.value
                scaleX = s
                scaleY = s
            }
            .then(if (focusRequester != null) Modifier.focusRequester(focusRequester) else Modifier)
            .onFocusChanged {
                isFocused = it.isFocused
                onFirstFocusChanged?.invoke(it.isFocused)
            }
            .onTvConfirm(onConfirm = onToggleFavorite)
            .focusable()
            .drawWithContent {
                drawContent()
                val alpha = borderAlphaState.value
                if (alpha > 0.01f && !isTizenTheme && !isFireTvTheme && !isZenTheme) {
                    val cornerPx = 14.dp.toPx()
                    drawRoundRect(
                        color = TVColors.OnSurface.copy(alpha = alpha),
                        cornerRadius = CornerRadius(cornerPx, cornerPx),
                        style = Stroke(width = 2.dp.toPx())
                    )
                }
            },
        colors = CardDefaults.cardColors(containerColor = containerColor),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        shape = RoundedCornerShape(14.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 18.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .weight(1f)
                    .padding(end = 12.dp)
            ) {
                GlideImage(
                    model = app.icon,
                    contentDescription = app.name,
                    modifier = Modifier.size(38.dp)
                ) { requestBuilder ->
                    requestBuilder.override(80, 80)
                }

                Spacer(modifier = Modifier.width(16.dp))

                Text(
                    text = app.name,
                    style = TVTypography.BodyLarge.copy(
                        color = textColor,
                        fontWeight = if (isFocused) FontWeight.SemiBold else FontWeight.Medium
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                TvSettingsToggleBadge(
                    text = if (isFavorite) "Pinned" else "Add",
                    isActive = isFavorite,
                    isOnLightSurface = isOnLightSurface
                )
                Icon(
                    imageVector = if (isFavorite) Icons.Default.Star else Icons.Default.StarBorder,
                    contentDescription = if (isFavorite) "Remove from favorites" else "Add to favorites",
                    tint = starTint,
                    modifier = Modifier.size(22.dp)
                )
            }
        }
    }
}
