package com.rofiq.launcherly.features.all_apps.view

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.focusGroup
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.bumptech.glide.integration.compose.ExperimentalGlideComposeApi
import com.bumptech.glide.integration.compose.GlideImage
import com.rofiq.launcherly.common.input.onTvConfirm
import com.rofiq.launcherly.common.input.onTvConfirmOrLongPress
import com.rofiq.launcherly.common.input.requestFocusSafely
import com.rofiq.launcherly.common.text_style.TVTypography
import com.rofiq.launcherly.common.widgets.TvOverlayPalette
import com.rofiq.launcherly.common.widgets.tvOverlayPaletteFor
import com.rofiq.launcherly.features.home.model.AppInfoModel
import com.rofiq.launcherly.features.home_layout.model.LauncherThemeStyle

enum class AppCategoryFilter(val label: String) {
    ALL("All"),
    TV_APPS("TV Apps"),
    GAMES("Games"),
    SIDELOADED("Sideloaded"),
}

fun filterAppsByCategory(
    apps: List<AppInfoModel>,
    filter: AppCategoryFilter,
): List<AppInfoModel> = when (filter) {
    AppCategoryFilter.ALL -> apps
    AppCategoryFilter.TV_APPS -> apps.filter { !it.isGame && !it.isSideloaded }
    AppCategoryFilter.GAMES -> apps.filter { it.isGame }
    AppCategoryFilter.SIDELOADED -> apps.filter { it.isSideloaded && !it.isGame }
}

/**
 * Full-screen 5-column All Apps grid drawer with category filter chips and long-press actions.
 */
@Composable
fun AllAppsDrawerOverlay(
    apps: List<AppInfoModel>,
    launcherTheme: LauncherThemeStyle,
    initialCategory: AppCategoryFilter = AppCategoryFilter.ALL,
    kidsModeEnabled: Boolean = false,
    onLaunchApp: (AppInfoModel) -> Unit,
    onLongPressApp: (AppInfoModel) -> Unit,
    onDismiss: () -> Unit,
) {
    BackHandler(onBack = onDismiss)

    val palette = remember(launcherTheme) { tvOverlayPaletteFor(launcherTheme) }
    var selectedCategory by remember(initialCategory) { mutableStateOf(initialCategory) }
    val filteredApps = remember(apps, selectedCategory) {
        filterAppsByCategory(apps, selectedCategory)
    }

    val firstAppFocusRequester = remember { FocusRequester() }
    val firstChipFocusRequester = remember { FocusRequester() }
    var hasInitialFocus by remember { mutableStateOf(false) }

    LaunchedEffect(filteredApps.size) {
        if (!hasInitialFocus) {
            val target = if (filteredApps.isNotEmpty()) firstAppFocusRequester else firstChipFocusRequester
            requestFocusSafely(
                focusRequester = target,
                isAlreadyFocused = { hasInitialFocus }
            )
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.84f))
            .padding(horizontal = 48.dp, vertical = 28.dp)
            .testTag("all_apps_drawer_overlay")
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .focusGroup()
                .focusProperties {
                    onExit = { cancelFocusChange() }
                }
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column {
                    Text(
                        text = "All Apps",
                        style = TVTypography.HeaderLarge.copy(
                            color = palette.primaryText,
                            fontSize = 30.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    )
                    Text(
                        text = if (kidsModeEnabled) {
                            "${filteredApps.size} apps · Kids Mode active"
                        } else {
                            "${filteredApps.size} apps · Long-press OK or press Menu for options"
                        },
                        style = TVTypography.BodySmall.copy(
                            color = palette.secondaryText,
                            fontSize = 13.sp
                        )
                    )
                }

                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    contentPadding = PaddingValues(horizontal = 4.dp, vertical = 4.dp)
                ) {
                    itemsIndexed(
                        items = AppCategoryFilter.entries,
                        key = { _, filter -> filter.name }
                    ) { index, filter ->
                        val count = remember(apps, filter) {
                            filterAppsByCategory(apps, filter).size
                        }
                        CategoryFilterPill(
                            label = "${filter.label} ($count)",
                            isSelected = filter == selectedCategory,
                            palette = palette,
                            focusRequester = if (index == 0) firstChipFocusRequester else null,
                            onFocusChanged = { if (it) hasInitialFocus = true },
                            onSelect = { selectedCategory = filter }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            if (filteredApps.isEmpty()) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = Icons.Default.Apps,
                            contentDescription = null,
                            tint = palette.secondaryText,
                            modifier = Modifier.size(36.dp)
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = "No apps in ${selectedCategory.label}",
                            style = TVTypography.BodyLarge.copy(color = palette.secondaryText)
                        )
                    }
                }
            } else {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(5),
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                    contentPadding = PaddingValues(horizontal = 6.dp, vertical = 8.dp),
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                ) {
                    itemsIndexed(
                        items = filteredApps,
                        key = { _, app -> app.packageName }
                    ) { index, app ->
                        AllAppsGridTile(
                            app = app,
                            palette = palette,
                            focusRequester = if (index == 0) firstAppFocusRequester else null,
                            onFocusChanged = { if (it) hasInitialFocus = true },
                            onLaunch = { onLaunchApp(app) },
                            onLongPress = if (kidsModeEnabled) null else {
                                { onLongPressApp(app) }
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CategoryFilterPill(
    label: String,
    isSelected: Boolean,
    palette: TvOverlayPalette,
    focusRequester: FocusRequester?,
    onFocusChanged: (Boolean) -> Unit,
    onSelect: () -> Unit,
) {
    var isFocused by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(
        targetValue = if (isFocused) 1.05f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioNoBouncy,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "CategoryPillScale"
    )

    val containerColor = when {
        isFocused -> palette.focusedContainer
        isSelected -> palette.accent.copy(alpha = 0.22f)
        else -> palette.cardSurface
    }
    val textColor = when {
        isFocused -> palette.focusedContent
        isSelected -> palette.primaryText
        else -> palette.secondaryText
    }

    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .height(38.dp)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .then(if (focusRequester != null) Modifier.focusRequester(focusRequester) else Modifier)
            .onFocusChanged {
                isFocused = it.isFocused
                onFocusChanged(it.isFocused)
            }
            .onTvConfirm(onConfirm = onSelect)
            .focusable()
            .clip(CircleShape)
            .background(containerColor, CircleShape)
            .border(
                width = if (isFocused || isSelected) 1.5.dp else 1.dp,
                color = when {
                    isFocused -> palette.focusedContainer
                    isSelected -> palette.accent
                    else -> palette.border
                },
                shape = CircleShape
            )
            .padding(horizontal = 16.dp)
    ) {
        Text(
            text = label,
            style = TVTypography.BodySmall.copy(
                color = textColor,
                fontSize = 13.sp,
                fontWeight = if (isFocused || isSelected) FontWeight.SemiBold else FontWeight.Medium
            )
        )
    }
}

@OptIn(ExperimentalGlideComposeApi::class)
@Composable
private fun AllAppsGridTile(
    app: AppInfoModel,
    palette: TvOverlayPalette,
    focusRequester: FocusRequester?,
    onFocusChanged: (Boolean) -> Unit,
    onLaunch: () -> Unit,
    onLongPress: (() -> Unit)?,
) {
    var isFocused by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(
        targetValue = if (isFocused) 1.06f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioNoBouncy,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "AllAppsTileScale"
    )

    val containerColor = if (isFocused) palette.focusedContainer else palette.cardSurface
    val textColor = if (isFocused) palette.focusedContent else palette.primaryText

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        modifier = Modifier
            .height(126.dp)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .then(if (focusRequester != null) Modifier.focusRequester(focusRequester) else Modifier)
            .onFocusChanged {
                isFocused = it.isFocused
                onFocusChanged(it.isFocused)
            }
            .then(
                if (onLongPress != null) {
                    Modifier.onTvConfirmOrLongPress(
                        onConfirm = onLaunch,
                        onLongPress = onLongPress
                    )
                } else {
                    Modifier.onTvConfirm(onConfirm = onLaunch)
                }
            )
            .focusable()
            .clip(RoundedCornerShape(18.dp))
            .background(containerColor, RoundedCornerShape(18.dp))
            .border(
                width = if (isFocused) 2.dp else 1.dp,
                color = if (isFocused) palette.focusedContainer else palette.border,
                shape = RoundedCornerShape(18.dp)
            )
            .padding(horizontal = 12.dp, vertical = 12.dp)
    ) {
        val model = app.banner ?: app.icon
        if (model != null) {
            GlideImage(
                model = model,
                contentDescription = app.name,
                contentScale = if (app.banner != null) ContentScale.Crop else ContentScale.Fit,
                modifier = Modifier
                    .size(width = if (app.banner != null) 112.dp else 52.dp, height = 52.dp)
                    .clip(RoundedCornerShape(12.dp))
            )
        }
        Spacer(modifier = Modifier.height(10.dp))
        Text(
            text = app.name,
            style = TVTypography.BodySmall.copy(
                color = textColor,
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium
            ),
            textAlign = TextAlign.Center,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}
