package com.rofiq.launcherly.features.app_management.view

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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.StarBorder
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.rofiq.launcherly.common.input.onTvConfirm
import com.rofiq.launcherly.common.input.requestFocusSafely
import com.rofiq.launcherly.common.text_style.TVTypography
import com.rofiq.launcherly.common.widgets.TvOverlayPalette
import com.rofiq.launcherly.common.widgets.tvOverlayPaletteFor
import com.rofiq.launcherly.features.home.model.AppInfoModel
import com.rofiq.launcherly.features.home_layout.model.LauncherThemeStyle
import com.rofiq.launcherly.features.home_layout.model.resolveBottomOverlayStartPaddingDp

private data class AppContextAction(
    val id: String,
    val label: String,
    val subtitle: String,
    val icon: ImageVector,
    val isDestructive: Boolean = false,
    val onTrigger: () -> Unit,
)

/**
 * Bottom floating dock for per-app actions (move order, favorite toggle, hide, app info, uninstall).
 */
@Composable
fun AppContextMenuOverlay(
    app: AppInfoModel,
    isFavorite: Boolean,
    launcherTheme: LauncherThemeStyle,
    onMoveLeft: () -> Unit,
    onMoveRight: () -> Unit,
    onToggleFavorite: () -> Unit,
    onHideApp: () -> Unit,
    onOpenAppInfo: () -> Unit,
    onUninstallApp: () -> Unit,
    onDismiss: () -> Unit,
) {
    BackHandler(onBack = onDismiss)

    val palette = remember(launcherTheme) { tvOverlayPaletteFor(launcherTheme) }
    val firstFocusRequester = remember { FocusRequester() }
    var focusedIndex by remember(app.packageName) { mutableIntStateOf(-1) }

    val actions = remember(app.packageName, isFavorite) {
        listOf(
            AppContextAction(
                id = "move_left",
                label = "Move Left",
                subtitle = "Reorder earlier",
                icon = Icons.AutoMirrored.Filled.ArrowBack,
                onTrigger = onMoveLeft
            ),
            AppContextAction(
                id = "move_right",
                label = "Move Right",
                subtitle = "Reorder later",
                icon = Icons.AutoMirrored.Filled.ArrowForward,
                onTrigger = onMoveRight
            ),
            AppContextAction(
                id = "favorite",
                label = if (isFavorite) "Unpin Favorite" else "Pin Favorite",
                subtitle = if (isFavorite) "Remove from Home" else "Keep on Home",
                icon = if (isFavorite) Icons.Default.Star else Icons.Default.StarBorder,
                onTrigger = onToggleFavorite
            ),
            AppContextAction(
                id = "hide",
                label = "Hide App",
                subtitle = "Move to Hidden",
                icon = Icons.Default.VisibilityOff,
                onTrigger = onHideApp
            ),
            AppContextAction(
                id = "info",
                label = "App Info",
                subtitle = "Permissions & cache",
                icon = Icons.Default.Info,
                onTrigger = onOpenAppInfo
            ),
            AppContextAction(
                id = "uninstall",
                label = "Uninstall",
                subtitle = "Remove app",
                icon = Icons.Default.DeleteOutline,
                isDestructive = true,
                onTrigger = onUninstallApp
            )
        )
    }

    LaunchedEffect(app.packageName) {
        requestFocusSafely(
            focusRequester = firstFocusRequester,
            isAlreadyFocused = { focusedIndex == 0 }
        )
    }

    val categoryLabel = when {
        app.isGame -> "Game"
        app.isSideloaded -> "Mobile App"
        else -> "TV App"
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color.Transparent,
                        Color.Black.copy(alpha = 0.28f),
                        Color.Black.copy(alpha = 0.80f)
                    )
                )
            )
    ) {
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .padding(
                    start = resolveBottomOverlayStartPaddingDp(launcherTheme).dp,
                    end = 48.dp,
                    top = 28.dp,
                    bottom = 28.dp
                )
                .testTag("app_context_menu_overlay")
                .clip(RoundedCornerShape(24.dp))
                .background(palette.surface, RoundedCornerShape(24.dp))
                .border(1.dp, palette.border, RoundedCornerShape(24.dp))
                .padding(horizontal = 24.dp, vertical = 18.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = app.name,
                    style = TVTypography.BodyLarge.copy(
                        color = palette.accent,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.SemiBold
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "·",
                    color = palette.secondaryText,
                    fontSize = 14.sp
                )
                Text(
                    text = "$categoryLabel · ${app.packageName}",
                    style = TVTypography.BodySmall.copy(
                        color = palette.secondaryText,
                        fontSize = 12.sp
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                contentPadding = PaddingValues(horizontal = 4.dp, vertical = 4.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .focusGroup()
                    .focusProperties {
                        onExit = { cancelFocusChange() }
                    }
            ) {
                itemsIndexed(
                    items = actions,
                    key = { _, action -> action.id }
                ) { index, action ->
                    AppContextActionTile(
                        action = action,
                        palette = palette,
                        focusRequester = if (index == 0) firstFocusRequester else null,
                        onFocusChanged = { focused ->
                            if (focused) focusedIndex = index
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun AppContextActionTile(
    action: AppContextAction,
    palette: TvOverlayPalette,
    focusRequester: FocusRequester?,
    onFocusChanged: (Boolean) -> Unit,
) {
    var isFocused by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(
        targetValue = if (isFocused) 1.06f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioNoBouncy,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "AppActionTileScale"
    )

    val containerColor = when {
        isFocused && action.isDestructive -> Color(0xFFEF4444)
        isFocused -> palette.focusedContainer
        action.isDestructive -> Color(0xFFEF4444).copy(alpha = 0.14f)
        else -> palette.cardSurface
    }
    val primaryColor = when {
        isFocused && action.isDestructive -> Color.White
        isFocused -> palette.focusedContent
        action.isDestructive -> Color(0xFFFCA5A5)
        else -> palette.primaryText
    }
    val secondaryColor = when {
        isFocused && action.isDestructive -> Color.White.copy(alpha = 0.85f)
        isFocused -> palette.focusedContent.copy(alpha = 0.72f)
        else -> palette.secondaryText
    }

    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier
            .width(168.dp)
            .height(74.dp)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .then(if (focusRequester != null) Modifier.focusRequester(focusRequester) else Modifier)
            .onFocusChanged {
                isFocused = it.isFocused
                onFocusChanged(it.isFocused)
            }
            .onTvConfirm(onConfirm = action.onTrigger)
            .focusable()
            .clip(RoundedCornerShape(16.dp))
            .background(containerColor, RoundedCornerShape(16.dp))
            .border(
                width = if (isFocused) 2.dp else 1.dp,
                color = when {
                    isFocused && action.isDestructive -> Color.White
                    isFocused -> palette.focusedContainer
                    action.isDestructive -> Color(0xFFEF4444).copy(alpha = 0.35f)
                    else -> palette.border
                },
                shape = RoundedCornerShape(16.dp)
            )
            .padding(horizontal = 12.dp)
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(36.dp)
                .background(
                    color = primaryColor.copy(alpha = 0.14f),
                    shape = CircleShape
                )
        ) {
            Icon(
                imageVector = action.icon,
                contentDescription = action.label,
                tint = primaryColor,
                modifier = Modifier.size(18.dp)
            )
        }

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = action.label,
                style = TVTypography.BodyLarge.copy(
                    color = primaryColor,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = action.subtitle,
                style = TVTypography.BodySmall.copy(
                    color = secondaryColor,
                    fontSize = 11.sp
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
