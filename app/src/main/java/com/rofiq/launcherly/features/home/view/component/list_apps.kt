package com.rofiq.launcherly.features.home.view.component

import android.graphics.drawable.AdaptiveIconDrawable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.bumptech.glide.integration.compose.ExperimentalGlideComposeApi
import com.bumptech.glide.integration.compose.GlideImage
import com.rofiq.launcherly.common.color.TVColors
import com.rofiq.launcherly.common.input.onTvConfirm
import com.rofiq.launcherly.common.input.onTvConfirmOrLongPress
import com.rofiq.launcherly.common.input.requestFocusSafely
import com.rofiq.launcherly.common.text_style.TVTypography
import com.rofiq.launcherly.common.widgets.FocusTileProgressIndicator
import com.rofiq.launcherly.features.home.model.AppInfoModel
import com.rofiq.launcherly.features.home.view_model.HomeEmptyFetchAppsState
import com.rofiq.launcherly.features.home.view_model.HomeErrorFetchAppsState
import com.rofiq.launcherly.features.home.view_model.HomeInitialState
import com.rofiq.launcherly.features.home.view_model.HomeLoadedFetchAppState
import com.rofiq.launcherly.features.home.view_model.HomeLoadingFetchAppsState
import com.rofiq.launcherly.features.home.view_model.HomeState
import com.rofiq.launcherly.features.home.view_model.HomeViewModel
import com.rofiq.launcherly.features.home_layout.model.MenuRowStyle
import com.rofiq.launcherly.features.launch_app.view_model.LaunchAppLoading
import com.rofiq.launcherly.features.launch_app.view_model.LaunchAppViewModel

@Immutable
private data class TileVisualSpec(
    val tileWidth: Dp,
    val tileHeight: Dp,
    val iconSize: Dp,
    val cornerRadius: Dp,
    val spacing: Dp,
    val focusedBorderWidth: Dp,
    val lift: Dp,
    val drawUnfocusedSurface: Boolean,
    val centeredLabel: Boolean,
    val alwaysShowLabel: Boolean,
    val focusedContainerCorner: Dp?,
    val tizenEmboSurface: Boolean = false,
    val fireTvSurface: Boolean = false,
    val zenMatteSurface: Boolean = false,
)

private fun MenuRowStyle.toSpec(): TileVisualSpec = when (this) {
    MenuRowStyle.GLASS_RECT -> TileVisualSpec(
        tileWidth = 142.dp,
        tileHeight = 90.dp,
        iconSize = 46.dp,
        cornerRadius = 4.dp,
        spacing = 8.dp,
        focusedBorderWidth = 2.dp,
        lift = 4.dp,
        drawUnfocusedSurface = true,
        centeredLabel = false,
        alwaysShowLabel = true,
        focusedContainerCorner = null
    )

    MenuRowStyle.ROUNDED_CARDS -> TileVisualSpec(
        tileWidth = 132.dp,
        tileHeight = 92.dp,
        iconSize = 46.dp,
        cornerRadius = 16.dp,
        spacing = 12.dp,
        focusedBorderWidth = 2.dp,
        lift = 4.dp,
        drawUnfocusedSurface = true,
        centeredLabel = true,
        alwaysShowLabel = true,
        focusedContainerCorner = null
    )

    MenuRowStyle.FLOATING_DOCK -> TileVisualSpec(
        tileWidth = 72.dp,
        tileHeight = 72.dp,
        iconSize = 44.dp,
        cornerRadius = 36.dp,
        spacing = 16.dp,
        focusedBorderWidth = 2.dp,
        lift = 2.dp,
        drawUnfocusedSurface = true,
        centeredLabel = true,
        alwaysShowLabel = false,
        focusedContainerCorner = 28.dp
    )

    MenuRowStyle.MINIMAL_ICONS -> TileVisualSpec(
        tileWidth = 68.dp,
        tileHeight = 68.dp,
        iconSize = 48.dp,
        cornerRadius = 34.dp,
        spacing = 22.dp,
        focusedBorderWidth = 1.5.dp,
        lift = 3.dp,
        drawUnfocusedSurface = false,
        centeredLabel = true,
        alwaysShowLabel = true,
        focusedContainerCorner = null
    )

    MenuRowStyle.TIZEN_SQUIRCLE -> TileVisualSpec(
        tileWidth = 108.dp,
        tileHeight = 108.dp,
        iconSize = 58.dp,
        cornerRadius = 28.dp,
        spacing = 16.dp,
        focusedBorderWidth = 2.5.dp,
        lift = 4.dp,
        drawUnfocusedSurface = true,
        centeredLabel = true,
        alwaysShowLabel = false,
        focusedContainerCorner = null,
        tizenEmboSurface = true
    )

    MenuRowStyle.FIRE_TV_BANNER -> TileVisualSpec(
        tileWidth = 168.dp,
        tileHeight = 94.dp,
        iconSize = 48.dp,
        cornerRadius = 12.dp,
        spacing = 16.dp,
        focusedBorderWidth = 2.5.dp,
        lift = 5.dp,
        drawUnfocusedSurface = true,
        centeredLabel = true,
        alwaysShowLabel = true,
        focusedContainerCorner = null,
        fireTvSurface = true
    )

    MenuRowStyle.ZEN_STONE -> TileVisualSpec(
        tileWidth = 88.dp,
        tileHeight = 88.dp,
        iconSize = 46.dp,
        cornerRadius = 22.dp,
        spacing = 20.dp,
        focusedBorderWidth = 2.dp,
        lift = 5.dp,
        drawUnfocusedSurface = true,
        centeredLabel = true,
        alwaysShowLabel = false,
        focusedContainerCorner = null,
        zenMatteSurface = true
    )
}

@Composable
fun ListApps(
    homeVM: HomeViewModel = hiltViewModel(),
    launchAppVM: LaunchAppViewModel = hiltViewModel(),
    allowInitialFocus: Boolean = true,
    menuRowStyle: MenuRowStyle = MenuRowStyle.GLASS_RECT,
    centered: Boolean = false,
    allowLeftExit: Boolean = false,
    startContentPadding: Dp = 14.dp,
    endContentPadding: Dp = 14.dp,
    firstItemFocusRequester: FocusRequester? = null,
    loadingColor: Color = TVColors.AccentBlue,
    showAllApps: Boolean = false,
    kidsModeEnabled: Boolean = false,
    onOpenFavoritesSettings: (() -> Unit)? = null,
    onSwitchToAllApps: (() -> Unit)? = null,
    onRetry: (() -> Unit)? = null,
    onAppLongPress: ((AppInfoModel) -> Unit)? = null,
) {
    val homeState by homeVM.homeState.collectAsState()
    val launchAppState by launchAppVM.launchAppState.collectAsState()
    val lifecycle = LocalLifecycleOwner.current.lifecycle

    LifecycleResumeEffect(launchAppVM) {
        onPauseOrDispose { launchAppVM.cancelPendingLaunch() }
    }

    ListAppsContent(
        homeState = homeState,
        allowInitialFocus = allowInitialFocus,
        menuRowStyle = menuRowStyle,
        centered = centered,
        allowLeftExit = allowLeftExit,
        startContentPadding = startContentPadding,
        endContentPadding = endContentPadding,
        firstItemFocusRequester = firstItemFocusRequester,
        loadingColor = loadingColor,
        launchingPackageName = (launchAppState as? LaunchAppLoading)?.packageName,
        showAllApps = showAllApps,
        kidsModeEnabled = kidsModeEnabled,
        onOpenFavoritesSettings = onOpenFavoritesSettings,
        onSwitchToAllApps = onSwitchToAllApps,
        onRetry = onRetry,
        onAppLongPress = onAppLongPress,
        onLaunchApp = { packageName ->
            if (lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED)) {
                launchAppVM.launchApp(packageName)
            }
        }
    )
}

@Composable
fun ListAppsContent(
    homeState: HomeState,
    allowInitialFocus: Boolean = true,
    menuRowStyle: MenuRowStyle = MenuRowStyle.GLASS_RECT,
    centered: Boolean = false,
    allowLeftExit: Boolean = false,
    startContentPadding: Dp = 14.dp,
    endContentPadding: Dp = 14.dp,
    firstItemFocusRequester: FocusRequester? = null,
    loadingColor: Color = TVColors.AccentBlue,
    launchingPackageName: String? = null,
    showAllApps: Boolean = false,
    kidsModeEnabled: Boolean = false,
    onOpenFavoritesSettings: (() -> Unit)? = null,
    onSwitchToAllApps: (() -> Unit)? = null,
    onRetry: (() -> Unit)? = null,
    onAppLongPress: ((AppInfoModel) -> Unit)? = null,
    onLaunchApp: (String) -> Unit,
) {
    val firstAppFocusRequester = remember(firstItemFocusRequester) {
        firstItemFocusRequester ?: FocusRequester()
    }
    var hasFocusedList by remember { mutableStateOf(false) }
    var isFirstItemFocused by remember { mutableStateOf(false) }

    LaunchedEffect(homeState, allowInitialFocus) {
        val loaded = homeState as? HomeLoadedFetchAppState ?: return@LaunchedEffect
        if (loaded.apps.isNotEmpty() && !hasFocusedList && allowInitialFocus) {
            requestFocusSafely(
                focusRequester = firstAppFocusRequester,
                isAlreadyFocused = { isFirstItemFocused || !allowInitialFocus }
            )
            if (isFirstItemFocused) {
                hasFocusedList = true
            }
        }
    }

    val spec = remember(menuRowStyle) { menuRowStyle.toSpec() }
    val isLoaded = homeState is HomeLoadedFetchAppState
    val isDocked = spec.focusedContainerCorner != null
    val shouldCenter = centered || isDocked

    Box(
        contentAlignment = when {
            !isLoaded -> Alignment.Center
            shouldCenter -> Alignment.Center
            else -> Alignment.CenterStart
        },
        modifier = Modifier
            .fillMaxWidth()
            .then(if (isLoaded) Modifier else Modifier.height(128.dp))
            .testTag("home_app_dock")
    ) {
        when (homeState) {
            is HomeInitialState, is HomeLoadingFetchAppsState -> {
                FocusTileProgressIndicator(color = loadingColor, size = 35.dp)
            }

            is HomeLoadedFetchAppState -> {
                val apps = homeState.apps
                val capsuleCorner = spec.focusedContainerCorner
                val rowContainerModifier = if (capsuleCorner != null) {
                    Modifier
                        .padding(horizontal = 24.dp)
                        .wrapContentWidth()
                        .clip(RoundedCornerShape(capsuleCorner))
                        .drawWithCache {
                            val corner = CornerRadius(capsuleCorner.toPx(), capsuleCorner.toPx())
                            val fillBrush = Brush.linearGradient(
                                colors = listOf(
                                    Color.White.copy(alpha = 0.14f),
                                    Color(0xFF141820).copy(alpha = 0.62f)
                                )
                            )
                            val borderBrush = Brush.linearGradient(
                                colors = listOf(
                                    Color.White.copy(alpha = 0.28f),
                                    Color.White.copy(alpha = 0.08f)
                                )
                            )
                            val borderStroke = Stroke(width = 1.dp.toPx())
                            onDrawBehind {
                                drawRoundRect(brush = fillBrush, cornerRadius = corner)
                                drawRoundRect(
                                    brush = borderBrush,
                                    cornerRadius = corner,
                                    style = borderStroke
                                )
                            }
                        }
                        .padding(horizontal = 20.dp, vertical = 8.dp)
                } else {
                    Modifier.fillMaxWidth()
                }

                Box(modifier = rowContainerModifier) {
                    LazyRow(
                        modifier = if (isDocked) Modifier.wrapContentWidth() else Modifier.fillMaxWidth(),
                        contentPadding = if (isDocked) {
                            PaddingValues(horizontal = 14.dp, vertical = 14.dp)
                        } else {
                            PaddingValues(
                                start = startContentPadding,
                                end = endContentPadding,
                                top = 16.dp,
                                bottom = 16.dp
                            )
                        },
                        horizontalArrangement = if (shouldCenter) {
                            Arrangement.spacedBy(spec.spacing, Alignment.CenterHorizontally)
                        } else {
                            Arrangement.spacedBy(spec.spacing)
                        },
                        verticalAlignment = Alignment.Top
                    ) {
                        itemsIndexed(
                            apps,
                            key = { _, app -> app.packageName }
                        ) { index, app ->
                            AppDockItem(
                                app = app,
                                spec = spec,
                                isFirst = index == 0,
                                isLast = index == apps.lastIndex,
                                allowLeftExit = allowLeftExit,
                                launchEnabled = launchingPackageName == null,
                                isLaunching = launchingPackageName == app.packageName,
                                loadingColor = loadingColor,
                                focusRequester = if (index == 0) firstAppFocusRequester else null,
                                onFirstFocusChanged = if (index == 0) {
                                    { focused -> isFirstItemFocused = focused }
                                } else {
                                    null
                                },
                                onLaunchApp = { onLaunchApp(app.packageName) },
                                onLongPress = onAppLongPress?.let { callback -> { callback(app) } }
                            )
                        }
                    }
                }
            }

            is HomeErrorFetchAppsState -> {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.padding(16.dp)
                ) {
                    Text(
                        text = homeState.message,
                        style = TVTypography.BodyLarge.copy(
                            color = TVColors.OnSurface,
                            textAlign = TextAlign.Center
                        )
                    )
                    if (onRetry != null) {
                        DockActionPill(label = "Retry", onClick = onRetry)
                    }
                }
            }

            is HomeEmptyFetchAppsState -> {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.padding(16.dp)
                ) {
                    Text(
                        text = when {
                            kidsModeEnabled -> "No apps allowed in Kids Mode yet"
                            showAllApps -> "No apps found"
                            else -> "No favorite apps selected yet"
                        },
                        style = TVTypography.BodyLarge.copy(
                            color = TVColors.OnSurface,
                            textAlign = TextAlign.Center
                        )
                    )
                    if (kidsModeEnabled) {
                        if (onOpenFavoritesSettings != null) {
                            DockActionPill(
                                label = "Configure Kids Mode",
                                onClick = onOpenFavoritesSettings
                            )
                        }
                    } else if (!showAllApps && (onOpenFavoritesSettings != null || onSwitchToAllApps != null)) {
                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            if (onOpenFavoritesSettings != null) {
                                DockActionPill(
                                    label = "Pick Favorite Apps",
                                    onClick = onOpenFavoritesSettings
                                )
                            }
                            if (onSwitchToAllApps != null) {
                                DockActionPill(
                                    label = "Show All Apps",
                                    onClick = onSwitchToAllApps
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DockActionPill(
    label: String,
    onClick: () -> Unit,
) {
    var isFocused by remember { mutableStateOf(false) }
    val scaleState = animateFloatAsState(
        targetValue = if (isFocused) 1.05f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioNoBouncy,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "DockActionPillScale"
    )
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .height(40.dp)
            .graphicsLayer {
                val s = scaleState.value
                scaleX = s
                scaleY = s
            }
            .onFocusChanged { isFocused = it.isFocused }
            .onTvConfirm(onConfirm = onClick)
            .focusable()
            .clip(CircleShape)
            .background(
                color = if (isFocused) TVColors.OnSurface else Color(0xFF141820).copy(alpha = 0.72f),
                shape = CircleShape
            )
            .border(
                width = if (isFocused) 2.dp else 1.dp,
                color = if (isFocused) TVColors.OnSurface else Color.White.copy(alpha = 0.28f),
                shape = CircleShape
            )
            .padding(horizontal = 18.dp)
    ) {
        Text(
            text = label,
            style = TVTypography.BodyRegular.copy(
                color = if (isFocused) TVColors.Background else TVColors.OnSurface,
                fontWeight = FontWeight.SemiBold,
                fontSize = 14.sp
            )
        )
    }
}

@OptIn(ExperimentalGlideComposeApi::class)
@Composable
private fun AppDockItem(
    app: AppInfoModel,
    spec: TileVisualSpec,
    isFirst: Boolean,
    isLast: Boolean,
    allowLeftExit: Boolean,
    launchEnabled: Boolean,
    isLaunching: Boolean,
    loadingColor: Color,
    focusRequester: FocusRequester?,
    onFirstFocusChanged: ((Boolean) -> Unit)? = null,
    onLaunchApp: () -> Unit,
    onLongPress: (() -> Unit)? = null,
) {
    var isFocused by remember { mutableStateOf(false) }

    // Draw-phase-only animation state so focus transitions never recompose or re-layout the LazyRow.
    val focusProgressState = animateFloatAsState(
        targetValue = if (isFocused) 1f else 0f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioNoBouncy,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "TileFocusProgress"
    )

    val itemWidth = maxOf(spec.tileWidth, 88.dp)
    val brandPreset = remember(app.packageName, app.name) {
        resolveTizenBrandPreset(app.packageName, app.name)
    }
    val brandMarkRes = brandPreset?.markRes
    val tizenBrandPreset = brandPreset.takeIf { spec.tizenEmboSurface }
    val fireTvBrandPreset = brandPreset.takeIf { spec.fireTvSurface }
    val hasFullBleedArtwork = tizenBrandPreset != null ||
        fireTvBrandPreset != null ||
        (spec.fireTvSurface && app.banner != null)
    val ambientGlowColor = remember(brandPreset) {
        brandPreset?.ambientGlowColor() ?: Color.White
    }

    Column(
        horizontalAlignment = if (spec.centeredLabel) Alignment.CenterHorizontally else Alignment.Start,
        modifier = Modifier
            .zIndex(if (isFocused) 1f else 0f)
            .width(itemWidth)
            .then(if (focusRequester != null) Modifier.focusRequester(focusRequester) else Modifier)
            .onFocusChanged {
                isFocused = it.isFocused
                onFirstFocusChanged?.invoke(it.isFocused)
            }
            .onTvConfirmOrLongPress(
                enabled = launchEnabled,
                onConfirm = onLaunchApp,
                onLongPress = { onLongPress?.invoke() }
            )
            .onKeyEvent { keyEvent ->
                if (keyEvent.type == KeyEventType.KeyDown &&
                    ((keyEvent.key == Key.DirectionLeft && isFirst && !allowLeftExit) ||
                        (keyEvent.key == Key.DirectionRight && isLast))
                ) {
                    true
                } else {
                    false
                }
            }
            .focusable()
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .width(spec.tileWidth)
                .height(spec.tileHeight)
                .graphicsLayer {
                    val p = focusProgressState.value
                    if (!spec.zenMatteSurface) {
                        val s = 1f + (if (spec.tizenEmboSurface) 0.10f else 0.08f) * p
                        scaleX = s
                        scaleY = s
                    }
                    translationY = -spec.lift.toPx() * p
                }
                .then(
                    if (spec.fireTvSurface) {
                        Modifier.drawWithCache {
                            val glowRadius = size.maxDimension * 0.72f
                            val centerOffset = Offset(size.width / 2f, size.height * 0.56f)
                            val haloBrush = Brush.radialGradient(
                                colors = listOf(
                                    ambientGlowColor.copy(alpha = 0.34f),
                                    ambientGlowColor.copy(alpha = 0.10f),
                                    Color.Transparent
                                ),
                                center = centerOffset,
                                radius = glowRadius
                            )
                            onDrawBehind {
                                val p = focusProgressState.value
                                if (p > 0.01f) {
                                    drawCircle(
                                        brush = haloBrush,
                                        center = centerOffset,
                                        radius = glowRadius,
                                        alpha = p
                                    )
                                }
                            }
                        }
                    } else {
                        Modifier
                    }
                )
        ) {
            val cardSurfaceModifier = Modifier
                .clip(if (spec.tizenEmboSurface) TizenSquircleShape else RoundedCornerShape(spec.cornerRadius))
                    .drawWithCache {
                        val corner = CornerRadius(spec.cornerRadius.toPx(), spec.cornerRadius.toPx())
                        val squirclePath = if (spec.tizenEmboSurface) buildTizenSquirclePath(size) else null
                        val squircleUnfocusedBorderPath = if (spec.tizenEmboSurface) {
                            buildTizenSquirclePath(size, 0.5.dp.toPx())
                        } else {
                            null
                        }
                        val squircleFocusedBorderPath = if (spec.tizenEmboSurface) {
                            buildTizenSquirclePath(size, spec.focusedBorderWidth.toPx() * 0.5f)
                        } else {
                            null
                        }
                        val unfocusedFill = when {
                            spec.tizenEmboSurface -> Brush.verticalGradient(
                                colors = listOf(
                                    Color(0xFF282D37).copy(alpha = 0.90f),
                                    Color(0xFF1A1D24).copy(alpha = 0.92f)
                                )
                            )

                            spec.fireTvSurface -> Brush.linearGradient(
                                colors = listOf(
                                    Color(0xFF171E2B).copy(alpha = 0.94f),
                                    Color(0xFF0C1018).copy(alpha = 0.96f)
                                ),
                                start = Offset.Zero,
                                end = Offset(size.width, size.height)
                            )

                            spec.zenMatteSurface -> Brush.verticalGradient(
                                colors = listOf(
                                    TVColors.ZenWarmStone.copy(alpha = 0.84f),
                                    TVColors.ZenWarmStone.copy(alpha = 0.84f)
                                )
                            )

                            else -> Brush.linearGradient(
                                colors = listOf(
                                    Color.White.copy(alpha = 0.14f),
                                    Color(0xFF141820).copy(alpha = 0.56f),
                                    Color(0xFF0E1117).copy(alpha = 0.64f)
                                ),
                                start = Offset.Zero,
                                end = Offset(size.width, size.height)
                            )
                        }
                        val unfocusedBorder = when {
                            spec.tizenEmboSurface -> Brush.verticalGradient(
                                colors = listOf(
                                    Color.White.copy(alpha = 0.28f),
                                    Color.White.copy(alpha = 0.08f)
                                )
                            )

                            spec.fireTvSurface -> Brush.verticalGradient(
                                colors = listOf(
                                    Color.White.copy(alpha = 0.16f),
                                    Color.White.copy(alpha = 0.05f)
                                )
                            )

                            spec.zenMatteSurface -> Brush.verticalGradient(
                                colors = listOf(
                                    TVColors.ZenWarmIvory.copy(alpha = 0.14f),
                                    TVColors.ZenWarmIvory.copy(alpha = 0.08f)
                                )
                            )

                            else -> Brush.linearGradient(
                                colors = listOf(
                                    Color.White.copy(alpha = 0.30f),
                                    Color.White.copy(alpha = 0.08f)
                                ),
                                start = Offset.Zero,
                                end = Offset(size.width, size.height)
                            )
                        }
                        val unfocusedBorderStroke = Stroke(width = 1.dp.toPx())

                        // Embo / specular rim for Tizen or neutral frosted glass
                        val emboHighlightBand = Brush.verticalGradient(
                            colors = listOf(
                                Color.White.copy(alpha = if (spec.tizenEmboSurface) 0.20f else 0.38f),
                                Color.Transparent
                            ),
                            startY = 0f,
                            endY = size.height * 0.34f
                        )

                        val focusedFill = when {
                            spec.tizenEmboSurface -> Brush.verticalGradient(
                                colors = listOf(
                                    Color(0xFF3A4150).copy(alpha = 0.95f),
                                    Color(0xFF232833).copy(alpha = 0.96f)
                                )
                            )

                            spec.fireTvSurface -> Brush.linearGradient(
                                colors = listOf(
                                    Color(0xFF222B3B).copy(alpha = 0.96f),
                                    Color(0xFF111722).copy(alpha = 0.96f)
                                ),
                                start = Offset.Zero,
                                end = Offset(size.width, size.height)
                            )

                            spec.zenMatteSurface -> Brush.verticalGradient(
                                colors = listOf(
                                    Color(0xFF24211D).copy(alpha = 0.96f),
                                    Color(0xFF1E1C18).copy(alpha = 0.96f)
                                )
                            )

                            else -> Brush.linearGradient(
                                colors = listOf(
                                    Color.White.copy(alpha = 0.36f),
                                    Color.White.copy(alpha = 0.20f),
                                    Color.White.copy(alpha = 0.14f)
                                ),
                                start = Offset.Zero,
                                end = Offset(size.width, size.height)
                            )
                        }
                        val focusedBorder = when {
                            spec.tizenEmboSurface -> Brush.verticalGradient(
                                colors = listOf(
                                    Color.White,
                                    Color.White.copy(alpha = 0.85f)
                                )
                            )

                            spec.fireTvSurface -> Brush.verticalGradient(
                                colors = listOf(
                                    Color.White,
                                    Color.White.copy(alpha = 0.94f)
                                )
                            )

                            spec.zenMatteSurface -> Brush.verticalGradient(
                                colors = listOf(
                                    TVColors.ZenWarmIvory,
                                    TVColors.ZenWarmIvory
                                )
                            )

                            else -> Brush.linearGradient(
                                colors = listOf(
                                    Color.White.copy(alpha = 0.92f),
                                    Color.White.copy(alpha = 0.50f)
                                ),
                                start = Offset.Zero,
                                end = Offset(size.width, size.height)
                            )
                        }
                        val focusedBorderWidthPx = spec.focusedBorderWidth.toPx()
                        val focusedBorderStroke = Stroke(width = focusedBorderWidthPx)
                        val fireTvInnerSepStroke = Stroke(width = 1.dp.toPx())
                        val fireTvInnerTopLeft = Offset(focusedBorderWidthPx, focusedBorderWidthPx)
                        val fireTvInnerSize = Size(
                            (size.width - focusedBorderWidthPx * 2f).coerceAtLeast(1f),
                            (size.height - focusedBorderWidthPx * 2f).coerceAtLeast(1f)
                        )
                        val fireTvInnerCorner = CornerRadius(
                            (corner.x - focusedBorderWidthPx).coerceAtLeast(0f),
                            (corner.y - focusedBorderWidthPx).coerceAtLeast(0f)
                        )

                        onDrawWithContent {
                            val p = focusProgressState.value
                            if (!hasFullBleedArtwork && spec.drawUnfocusedSurface) {
                                if (squirclePath != null) {
                                    drawPath(path = squirclePath, brush = unfocusedFill)
                                } else {
                                    drawRoundRect(brush = unfocusedFill, cornerRadius = corner)
                                }
                            }
                            if (!hasFullBleedArtwork && p > 0.01f) {
                                if (squirclePath != null) {
                                    drawPath(path = squirclePath, brush = focusedFill, alpha = p)
                                } else {
                                    drawRoundRect(brush = focusedFill, cornerRadius = corner, alpha = p)
                                }
                            }

                            drawContent()

                            if (spec.tizenEmboSurface || (!spec.fireTvSurface && !spec.zenMatteSurface && !hasFullBleedArtwork && p > 0.01f)) {
                                val sheenAlpha = if (spec.tizenEmboSurface) 0.45f + 0.55f * p else p
                                drawRect(
                                    brush = emboHighlightBand,
                                    topLeft = Offset.Zero,
                                    size = Size(size.width, size.height * 0.34f),
                                    alpha = sheenAlpha
                                )
                            }
                            if (spec.drawUnfocusedSurface) {
                                if (squircleUnfocusedBorderPath != null) {
                                    drawPath(
                                        path = squircleUnfocusedBorderPath,
                                        brush = unfocusedBorder,
                                        style = unfocusedBorderStroke
                                    )
                                } else {
                                    drawRoundRect(
                                        brush = unfocusedBorder,
                                        cornerRadius = corner,
                                        style = unfocusedBorderStroke
                                    )
                                }
                            }
                            if (p > 0.01f) {
                                if (squircleFocusedBorderPath != null) {
                                    drawPath(
                                        path = squircleFocusedBorderPath,
                                        brush = focusedBorder,
                                        style = focusedBorderStroke,
                                        alpha = p
                                    )
                                } else {
                                    if (spec.fireTvSurface) {
                                        drawRoundRect(
                                            color = Color(0xFF0B0E14),
                                            topLeft = fireTvInnerTopLeft,
                                            size = fireTvInnerSize,
                                            cornerRadius = fireTvInnerCorner,
                                            style = fireTvInnerSepStroke,
                                            alpha = 0.55f * p
                                        )
                                    }
                                    drawRoundRect(
                                        brush = focusedBorder,
                                        cornerRadius = corner,
                                        style = focusedBorderStroke,
                                        alpha = p
                                    )
                                }
                            }
                        }
                    }

            if (spec.zenMatteSurface) {
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .graphicsLayer {
                            val s = 1f + 0.08f * focusProgressState.value
                            scaleX = s
                            scaleY = s
                        }
                        .then(cardSurfaceModifier)
                )
                if (brandPreset != null && brandMarkRes != null) {
                    MenuAppMark(
                        markRes = brandMarkRes,
                        modifier = Modifier
                            .testTag("menu_app_art_${brandPreset.name.lowercase()}")
                            .size(
                                width = minOf(spec.tileWidth - 14.dp, 84.dp),
                                height = spec.iconSize
                            )
                    )
                } else {
                    GlideImage(
                        model = app.icon,
                        contentDescription = app.name,
                        modifier = Modifier.size(spec.iconSize)
                    ) { requestBuilder ->
                        requestBuilder.override(160, 160)
                    }
                }
                if (isLaunching) {
                    Box(
                        modifier = Modifier
                            .matchParentSize()
                            .graphicsLayer {
                                val s = 1f + 0.08f * focusProgressState.value
                                scaleX = s
                                scaleY = s
                            }
                            .clip(RoundedCornerShape(spec.cornerRadius))
                            .background(Color.Black.copy(alpha = 0.76f))
                            .testTag("app_launch_progress")
                    )
                    FocusTileProgressIndicator(color = loadingColor, size = 35.dp)
                }
            } else {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .fillMaxSize()
                        .then(cardSurfaceModifier)
                ) {
                    when {
                    tizenBrandPreset != null -> {
                        TizenCustomAppArtwork(
                            preset = tizenBrandPreset,
                            modifier = Modifier
                                .fillMaxSize()
                                .graphicsLayer {
                                    val s = 1f + 0.05f * focusProgressState.value
                                    scaleX = s
                                    scaleY = s
                                }
                        )
                    }

                    fireTvBrandPreset != null -> {
                        FireTvCustomBannerArtwork(
                            preset = fireTvBrandPreset,
                            modifier = Modifier
                                .fillMaxSize()
                                .graphicsLayer {
                                    val s = 1f + 0.04f * focusProgressState.value
                                    scaleX = s
                                    scaleY = s
                                }
                        )
                    }

                    brandPreset != null && brandMarkRes != null -> {
                        MenuAppMark(
                            markRes = brandMarkRes,
                            modifier = Modifier
                                .testTag("menu_app_art_${brandPreset.name.lowercase()}")
                                .size(
                                    width = minOf(spec.tileWidth - 14.dp, 84.dp),
                                    height = spec.iconSize
                                )
                                .graphicsLayer {
                                    val s = 1f + 0.06f * focusProgressState.value
                                    scaleX = s
                                    scaleY = s
                                }
                        )
                    }

                    (spec.tizenEmboSurface || spec.fireTvSurface) && app.banner != null -> {
                        GlideImage(
                            model = app.banner,
                            contentDescription = app.name,
                            contentScale = if (spec.fireTvSurface) ContentScale.Crop else ContentScale.Fit,
                            modifier = Modifier
                                .fillMaxSize()
                                .then(if (spec.fireTvSurface) Modifier else Modifier.padding(8.dp))
                                .graphicsLayer {
                                    val s = 1f + 0.05f * focusProgressState.value
                                    scaleX = s
                                    scaleY = s
                                }
                        ) { requestBuilder ->
                            requestBuilder.override(320, 180)
                        }
                    }

                    spec.tizenEmboSurface && app.icon is AdaptiveIconDrawable -> {
                        GlideImage(
                            model = app.icon,
                            contentDescription = app.name,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxSize()
                                .graphicsLayer {
                                    val s = 1.32f + 0.05f * focusProgressState.value
                                    scaleX = s
                                    scaleY = s
                                }
                        ) { requestBuilder ->
                            requestBuilder.override(220, 220)
                        }
                    }

                    else -> {
                        GlideImage(
                            model = app.icon,
                            contentDescription = app.name,
                            modifier = Modifier
                                .size(spec.iconSize)
                                .graphicsLayer {
                                    val s = 1f + 0.06f * focusProgressState.value
                                    scaleX = s
                                    scaleY = s
                                }
                        ) { requestBuilder ->
                            requestBuilder.override(160, 160)
                        }
                    }
                }
                if (isLaunching) {
                    Box(
                        modifier = Modifier
                            .matchParentSize()
                            .background(Color.Black.copy(alpha = 0.76f))
                            .testTag("app_launch_progress"),
                        contentAlignment = Alignment.Center
                    ) {
                        FocusTileProgressIndicator(color = loadingColor, size = 35.dp)
                    }
                }
            }
            }
        }

        // Fixed-height slot avoids LazyRow re-layout during focus transitions (>= 50 FPS).
        Box(
            contentAlignment = if (spec.centeredLabel) Alignment.Center else Alignment.CenterStart,
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 8.dp)
                .height(20.dp)
        ) {
            Text(
                text = app.name,
                style = TVTypography.BodySmall.copy(
                    color = if (spec.zenMatteSurface) TVColors.ZenWarmIvory else Color.White,
                    fontSize = 13.sp,
                    fontWeight = when {
                        isFocused && spec.fireTvSurface -> FontWeight.SemiBold
                        isFocused -> FontWeight.Medium
                        else -> FontWeight.Normal
                    },
                    textAlign = if (spec.centeredLabel) TextAlign.Center else TextAlign.Start
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.graphicsLayer {
                    val p = focusProgressState.value
                    alpha = if (spec.alwaysShowLabel) {
                        0.65f + 0.35f * p
                    } else {
                        p
                    }
                }
            )
        }
    }
}
