package com.rofiq.launcherly.features.home.view.component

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
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Tv
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import com.bumptech.glide.integration.compose.ExperimentalGlideComposeApi
import com.bumptech.glide.integration.compose.GlideImage
import com.rofiq.launcherly.common.color.TVColors
import com.rofiq.launcherly.common.input.onTvConfirm
import com.rofiq.launcherly.common.text_style.TVTypography
import com.rofiq.launcherly.features.home_layout.model.LauncherThemeStyle
import com.rofiq.launcherly.features.tv_channels.model.TvChannelProgram
import com.rofiq.launcherly.features.tv_channels.model.TvChannelRow

private val ChannelSurfaceObsidian = Color(0xFF141820)
private val ChannelsBackdropColor = Color(0xFF080B10)

@Composable
fun TvChannelsHintPill(
    channelCount: Int,
    launcherTheme: LauncherThemeStyle,
    modifier: Modifier = Modifier,
) {
    if (channelCount <= 0) return

    val bgColor = when (launcherTheme) {
        LauncherThemeStyle.FIRE_TV -> FireTvSmokedGlass.copy(alpha = 0.78f)
        LauncherThemeStyle.TIZEN_OS -> Color(0xFF101318).copy(alpha = 0.76f)
        LauncherThemeStyle.ZEN_MODE -> TVColors.ZenWarmStone.copy(alpha = 0.78f)
        LauncherThemeStyle.GLASSMORPHISM -> Color(0xFF141820).copy(alpha = 0.64f)
    }

    Box(
        modifier = modifier
            .background(bgColor, CircleShape)
            .border(1.dp, Color.White.copy(alpha = 0.16f), CircleShape)
            .padding(horizontal = 14.dp, vertical = 5.dp)
            .testTag("tv_channels_hint_pill")
    ) {
        Text(
            text = "↓ Channels",
            style = TVTypography.BodySmall.copy(
                color = Color.White.copy(alpha = 0.86f),
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium,
                letterSpacing = 0.3.sp
            )
        )
    }
}

fun LazyListScope.tvChannelItems(
    visibleChannels: List<TvChannelRow>,
    launcherTheme: LauncherThemeStyle,
    startPadding: Dp,
    endPadding: Dp,
    onProgramClick: (TvChannelProgram) -> Unit,
    onCardFocusChanged: (Boolean) -> Unit,
) {
    if (visibleChannels.isEmpty()) return

    item(key = "tv_channels_top_divider") {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(28.dp)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color.Transparent,
                            ChannelsBackdropColor.copy(alpha = 0.84f)
                        )
                    )
                )
        )
    }

    itemsIndexed(
        items = visibleChannels,
        key = { _, row -> row.channelKey }
    ) { index, channel ->
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(ChannelsBackdropColor.copy(alpha = 0.84f))
                .padding(
                    top = if (index == 0) 4.dp else 14.dp,
                    bottom = if (index == visibleChannels.lastIndex) 44.dp else 10.dp
                )
        ) {
            TvChannelRowSection(
                channel = channel,
                launcherTheme = launcherTheme,
                startPadding = startPadding,
                endPadding = endPadding,
                onProgramClick = onProgramClick,
                onCardFocusChanged = onCardFocusChanged
            )
        }
    }
}

@Composable
fun TvChannelRowSection(
    channel: TvChannelRow,
    launcherTheme: LauncherThemeStyle,
    startPadding: Dp = 48.dp,
    endPadding: Dp = 48.dp,
    onProgramClick: (TvChannelProgram) -> Unit,
    onCardFocusChanged: (Boolean) -> Unit = {},
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("tv_channel_row_${channel.channelKey}")
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.padding(start = startPadding, end = endPadding, bottom = 10.dp)
        ) {
            Box(
                modifier = Modifier
                    .background(
                        color = Color.White.copy(alpha = 0.12f),
                        shape = CircleShape
                    )
                    .border(
                        width = 1.dp,
                        color = Color.White.copy(alpha = 0.16f),
                        shape = CircleShape
                    )
                    .padding(horizontal = 10.dp, vertical = 3.dp)
            ) {
                Text(
                    text = channel.appName.uppercase(),
                    style = TVTypography.BodySmall.copy(
                        color = Color.White.copy(alpha = 0.88f),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        letterSpacing = 0.6.sp
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Text(
                text = channel.displayName,
                style = TVTypography.HeaderLarge.copy(
                    color = TVColors.OnSurface,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.SemiBold
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        LazyRow(
            contentPadding = PaddingValues(
                start = startPadding,
                end = endPadding,
                top = 8.dp,
                bottom = 8.dp
            ),
            horizontalArrangement = Arrangement.spacedBy(18.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            itemsIndexed(
                items = channel.programs,
                key = { idx, program -> "${channel.channelKey}_${program.id}_$idx" }
            ) { _, program ->
                TvChannelProgramCard(
                    program = program,
                    launcherTheme = launcherTheme,
                    onClick = { onProgramClick(program) },
                    onFocusChanged = onCardFocusChanged
                )
            }
        }
    }
}

@OptIn(ExperimentalGlideComposeApi::class)
@Composable
fun TvChannelProgramCard(
    program: TvChannelProgram,
    launcherTheme: LauncherThemeStyle,
    onClick: () -> Unit,
    onFocusChanged: (Boolean) -> Unit = {},
) {
    var isFocused by remember { mutableStateOf(false) }
    val focusProgressState = animateFloatAsState(
        targetValue = if (isFocused) 1f else 0f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioNoBouncy,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "ChannelCardFocus"
    )

    val (cardWidth, cardHeight) = remember(program.posterAspectRatio) {
        when {
            program.posterAspectRatio >= 1.2f -> 240.dp to 135.dp
            program.posterAspectRatio < 0.9f -> 136.dp to 192.dp
            else -> 152.dp to 152.dp
        }
    }

    val cornerRadius = when (launcherTheme) {
        LauncherThemeStyle.TIZEN_OS, LauncherThemeStyle.ZEN_MODE -> 16.dp
        LauncherThemeStyle.FIRE_TV, LauncherThemeStyle.GLASSMORPHISM -> 12.dp
    }
    val shape = RoundedCornerShape(cornerRadius)
    val isFireTv = launcherTheme == LauncherThemeStyle.FIRE_TV
    val focusRingColor = if (launcherTheme == LauncherThemeStyle.ZEN_MODE) TVColors.ZenWarmIvory else Color.White

    Column(
        modifier = Modifier
            .width(cardWidth)
            .zIndex(if (isFocused) 1f else 0f)
    ) {
        Box(
            modifier = Modifier
                .width(cardWidth)
                .height(cardHeight)
                .testTag("tv_program_card_${program.id}")
                .graphicsLayer {
                    val p = focusProgressState.value
                    val s = 1f + 0.06f * p
                    scaleX = s
                    scaleY = s
                }
                .onFocusChanged {
                    isFocused = it.isFocused
                    onFocusChanged(it.isFocused)
                }
                .onTvConfirm(onConfirm = onClick)
                .focusable()
                .clip(shape)
                .background(ChannelSurfaceObsidian, shape)
                .drawWithContent {
                    drawContent()
                    val p = focusProgressState.value
                    val cornerPx = cornerRadius.toPx()
                    if (p > 0.01f) {
                        if (isFireTv) {
                            drawRoundRect(
                                color = Color(0xFF0B0E14).copy(alpha = 0.9f * p),
                                cornerRadius = CornerRadius(cornerPx, cornerPx),
                                style = Stroke(width = 4.dp.toPx())
                            )
                        }
                        drawRoundRect(
                            color = focusRingColor.copy(alpha = p),
                            cornerRadius = CornerRadius(cornerPx, cornerPx),
                            style = Stroke(width = 2.dp.toPx())
                        )
                    } else {
                        drawRoundRect(
                            color = Color.White.copy(alpha = 0.12f),
                            cornerRadius = CornerRadius(cornerPx, cornerPx),
                            style = Stroke(width = 1.dp.toPx())
                        )
                    }
                }
        ) {
            if (!program.posterArtUri.isNullOrBlank()) {
                GlideImage(
                    model = program.posterArtUri,
                    contentDescription = program.title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            } else {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.fillMaxSize()
                ) {
                    Icon(
                        imageVector = Icons.Default.Tv,
                        contentDescription = program.title,
                        tint = Color.White.copy(alpha = 0.35f),
                        modifier = Modifier.size(36.dp)
                    )
                }
            }

            // Bottom subtle vignette + watch progress indicator
            val progress = program.watchProgressFraction
            if (progress != null) {
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .height(24.dp)
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.65f))
                            )
                        )
                )
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .fillMaxWidth()
                        .height(3.dp)
                        .background(Color.White.copy(alpha = 0.25f))
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(progress)
                            .height(3.dp)
                            .background(Color.White)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = program.title,
            style = TVTypography.BodyRegular.copy(
                color = if (isFocused) Color.White else Color.White.copy(alpha = 0.78f),
                fontSize = 13.sp,
                fontWeight = if (isFocused) FontWeight.SemiBold else FontWeight.Normal,
                lineHeight = 17.sp
            ),
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )

        if (!program.description.isNullOrBlank()) {
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = program.description,
                style = TVTypography.BodySmall.copy(
                    color = TVColors.OnSurfaceVariant.copy(alpha = if (isFocused) 0.92f else 0.75f),
                    fontSize = 12.5.sp
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
