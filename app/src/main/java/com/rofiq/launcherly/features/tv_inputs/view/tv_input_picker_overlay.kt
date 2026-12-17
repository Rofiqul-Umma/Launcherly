package com.rofiq.launcherly.features.tv_inputs.view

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
import androidx.compose.material.icons.automirrored.filled.Input
import androidx.compose.material.icons.filled.Cable
import androidx.compose.material.icons.filled.LiveTv
import androidx.compose.material.icons.filled.SettingsInputComponent
import androidx.compose.material.icons.filled.SettingsInputHdmi
import androidx.compose.material.icons.filled.Tv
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
import com.rofiq.launcherly.common.color.TVColors
import com.rofiq.launcherly.common.input.onTvConfirm
import com.rofiq.launcherly.common.input.requestFocusSafely
import com.rofiq.launcherly.common.text_style.TVTypography
import com.rofiq.launcherly.features.home.view.component.FireTvObsidian
import com.rofiq.launcherly.features.home.view.component.FireTvSmokedGlass
import com.rofiq.launcherly.features.home_layout.model.LauncherThemeStyle
import com.rofiq.launcherly.features.home_layout.model.resolveBottomOverlayStartPaddingDp
import com.rofiq.launcherly.features.tv_inputs.model.TvInputConnectionState
import com.rofiq.launcherly.features.tv_inputs.model.TvInputItem
import com.rofiq.launcherly.features.tv_inputs.model.TvInputType
import com.rofiq.launcherly.features.tv_inputs.model.TvInputsUiState

private data class InputPickerPalette(
    val surface: Color,
    val cardSurface: Color,
    val border: Color,
    val focusedContainer: Color,
    val focusedContent: Color,
    val primaryText: Color,
    val secondaryText: Color,
    val accent: Color,
)

private fun paletteForTheme(theme: LauncherThemeStyle): InputPickerPalette = when (theme) {
    LauncherThemeStyle.FIRE_TV -> InputPickerPalette(
        surface = FireTvSmokedGlass.copy(alpha = 0.94f),
        cardSurface = FireTvObsidian.copy(alpha = 0.78f),
        border = Color.White.copy(alpha = 0.16f),
        focusedContainer = Color.White,
        focusedContent = FireTvObsidian,
        primaryText = Color.White,
        secondaryText = Color.White.copy(alpha = 0.70f),
        accent = Color(0xFF60A5FA)
    )

    LauncherThemeStyle.TIZEN_OS -> InputPickerPalette(
        surface = Color(0xFF141820).copy(alpha = 0.94f),
        cardSurface = Color(0xFF1E2430).copy(alpha = 0.85f),
        border = Color.White.copy(alpha = 0.16f),
        focusedContainer = Color(0xFFF4F6FA),
        focusedContent = Color(0xFF121418),
        primaryText = TVColors.OnSurface,
        secondaryText = TVColors.OnSurfaceVariant,
        accent = Color(0xFF93C5FD)
    )

    LauncherThemeStyle.ZEN_MODE -> InputPickerPalette(
        surface = TVColors.ZenWarmStone.copy(alpha = 0.95f),
        cardSurface = TVColors.ZenSumiInk.copy(alpha = 0.72f),
        border = TVColors.ZenWarmIvory.copy(alpha = 0.18f),
        focusedContainer = TVColors.ZenWarmIvory,
        focusedContent = TVColors.ZenSumiInk,
        primaryText = TVColors.ZenWarmIvory,
        secondaryText = TVColors.ZenMutedText,
        accent = TVColors.ZenSoftSage
    )

    LauncherThemeStyle.GLASSMORPHISM -> InputPickerPalette(
        surface = Color(0xFF121620).copy(alpha = 0.90f),
        cardSurface = Color(0xFF1D2330).copy(alpha = 0.78f),
        border = Color.White.copy(alpha = 0.20f),
        focusedContainer = Color.White,
        focusedContent = Color(0xFF0E1117),
        primaryText = TVColors.OnSurface,
        secondaryText = TVColors.OnSurfaceVariant,
        accent = TVColors.AccentBlue
    )
}

/**
 * Floating bottom TV input dock overlay displaying hardware HDMI, tuner, and external video ports.
 */
@Composable
fun TvInputPickerOverlay(
    uiState: TvInputsUiState,
    launcherTheme: LauncherThemeStyle,
    onSelectInput: (TvInputItem) -> Unit,
    onDismiss: () -> Unit,
) {
    BackHandler(onBack = onDismiss)

    val palette = remember(launcherTheme) { paletteForTheme(launcherTheme) }
    val firstItemFocusRequester = remember { FocusRequester() }
    var focusedIndex by remember(uiState.inputs.size) { mutableIntStateOf(-1) }

    LaunchedEffect(uiState.inputs.size) {
        if (uiState.inputs.isNotEmpty()) {
            requestFocusSafely(
                focusRequester = firstItemFocusRequester,
                isAlreadyFocused = { focusedIndex == 0 }
            )
        }
    }

    val connectedCount = uiState.inputs.count {
        it.state == TvInputConnectionState.CONNECTED ||
            it.state == TvInputConnectionState.CONNECTED_STANDBY
    }
    val focusedItem = uiState.inputs.getOrNull(focusedIndex) ?: uiState.inputs.firstOrNull()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color.Transparent,
                        Color.Black.copy(alpha = 0.25f),
                        Color.Black.copy(alpha = 0.78f)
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
                .testTag("tv_input_picker_surface")
                .clip(RoundedCornerShape(24.dp))
                .background(palette.surface, RoundedCornerShape(24.dp))
                .border(1.dp, palette.border, RoundedCornerShape(24.dp))
                .padding(horizontal = 24.dp, vertical = 18.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = "TV Inputs",
                        style = TVTypography.BodySmall.copy(
                            color = palette.accent,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    )
                    Text(
                        text = "·",
                        color = palette.secondaryText,
                        fontSize = 14.sp
                    )
                    Text(
                        text = "$connectedCount active",
                        style = TVTypography.BodySmall.copy(
                            color = palette.secondaryText,
                            fontSize = 13.sp
                        )
                    )
                    if (focusedItem != null) {
                        Text(
                            text = "·",
                            color = palette.secondaryText,
                            fontSize = 14.sp
                        )
                        val deviceSuffix = focusedItem.deviceName?.let { " · $it" }.orEmpty()
                        Text(
                            text = "${focusedItem.label}$deviceSuffix — ${focusedItem.state.labelText()}",
                            style = TVTypography.BodySmall.copy(
                                color = palette.primaryText,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Medium
                            ),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                if (uiState.isDemoMode) {
                    PreviewBadge(palette = palette)
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            if (uiState.inputs.isEmpty()) {
                EmptyInputsState(
                    palette = palette,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(76.dp)
                )
            } else {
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
                        items = uiState.inputs,
                        key = { _, item -> item.id }
                    ) { index, item ->
                        BottomDockInputTile(
                            item = item,
                            palette = palette,
                            focusRequester = if (index == 0) firstItemFocusRequester else null,
                            onFocusChanged = { focused ->
                                if (focused) focusedIndex = index
                            },
                            onConfirm = { onSelectInput(item) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun BottomDockInputTile(
    item: TvInputItem,
    palette: InputPickerPalette,
    focusRequester: FocusRequester?,
    onFocusChanged: (Boolean) -> Unit,
    onConfirm: () -> Unit,
) {
    var isFocused by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(
        targetValue = if (isFocused) 1.06f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioNoBouncy,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "BottomDockTileScale"
    )

    val containerColor = if (isFocused) palette.focusedContainer else palette.cardSurface
    val primaryColor = if (isFocused) palette.focusedContent else palette.primaryText
    val secondaryColor = if (isFocused) palette.focusedContent.copy(alpha = 0.72f) else palette.secondaryText

    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier
            .width(156.dp)
            .height(76.dp)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .then(if (focusRequester != null) Modifier.focusRequester(focusRequester) else Modifier)
            .onFocusChanged {
                isFocused = it.isFocused
                onFocusChanged(it.isFocused)
            }
            .onTvConfirm(onConfirm = onConfirm)
            .focusable()
            .clip(RoundedCornerShape(16.dp))
            .background(containerColor, RoundedCornerShape(16.dp))
            .border(
                width = if (isFocused) 2.dp else 1.dp,
                color = if (isFocused) palette.focusedContainer else palette.border,
                shape = RoundedCornerShape(16.dp)
            )
            .padding(horizontal = 12.dp)
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(36.dp)
                .background(
                    color = if (isFocused) {
                        palette.focusedContent.copy(alpha = 0.12f)
                    } else {
                        Color.White.copy(alpha = 0.10f)
                    },
                    shape = CircleShape
                )
        ) {
            Icon(
                imageVector = item.type.toIcon(),
                contentDescription = item.label,
                tint = primaryColor,
                modifier = Modifier.size(18.dp)
            )
        }

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = item.label,
                style = TVTypography.BodyLarge.copy(
                    color = primaryColor,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = item.deviceName ?: item.state.labelText(),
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

@Composable
private fun PreviewBadge(palette: InputPickerPalette) {
    Box(
        modifier = Modifier
            .background(palette.accent.copy(alpha = 0.16f), CircleShape)
            .padding(horizontal = 10.dp, vertical = 4.dp)
    ) {
        Text(
            text = "Preview",
            style = TVTypography.BodySmall.copy(
                color = palette.accent,
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold
            )
        )
    }
}

@Composable
private fun EmptyInputsState(
    palette: InputPickerPalette,
    modifier: Modifier = Modifier,
) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier.fillMaxWidth()
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.Input,
                contentDescription = null,
                tint = palette.secondaryText,
                modifier = Modifier.size(32.dp)
            )
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = "No TV inputs detected on this device",
                style = TVTypography.BodyRegular.copy(
                    color = palette.secondaryText,
                    fontSize = 14.sp
                )
            )
        }
    }
}

private fun TvInputType.toIcon(): ImageVector = when (this) {
    TvInputType.HDMI -> Icons.Default.SettingsInputHdmi
    TvInputType.TUNER -> Icons.Default.LiveTv
    TvInputType.COMPOSITE, TvInputType.COMPONENT, TvInputType.SVIDEO -> Icons.Default.SettingsInputComponent
    TvInputType.VGA, TvInputType.DISPLAY_PORT, TvInputType.DVI, TvInputType.SCART -> Icons.Default.Cable
    TvInputType.OTHER -> Icons.Default.Tv
}

private fun TvInputConnectionState.labelText(): String = when (this) {
    TvInputConnectionState.CONNECTED -> "Connected"
    TvInputConnectionState.CONNECTED_STANDBY -> "Standby"
    TvInputConnectionState.DISCONNECTED -> "No Signal"
    TvInputConnectionState.UNKNOWN -> "Available"
}
