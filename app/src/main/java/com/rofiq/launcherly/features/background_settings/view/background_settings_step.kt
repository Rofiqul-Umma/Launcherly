package com.rofiq.launcherly.features.background_settings.view

import android.graphics.Bitmap
import android.graphics.drawable.BitmapDrawable
import android.graphics.drawable.Drawable
import android.util.LruCache
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddToQueue
import androidx.compose.material.icons.filled.Autorenew
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.NightsStay
import androidx.compose.material.icons.filled.VideoLibrary
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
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
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.graphics.scale
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import androidx.palette.graphics.Palette
import com.bumptech.glide.integration.compose.ExperimentalGlideComposeApi
import com.bumptech.glide.integration.compose.GlideImage
import com.bumptech.glide.load.DataSource
import com.bumptech.glide.load.engine.GlideException
import com.bumptech.glide.request.RequestListener
import com.bumptech.glide.request.target.Target
import com.rofiq.launcherly.common.color.TVColors
import com.rofiq.launcherly.common.input.onTvConfirm
import com.rofiq.launcherly.common.input.requestFocusSafely
import com.rofiq.launcherly.common.text_style.TVTypography
import com.rofiq.launcherly.common.widgets.FocusTileProgressIndicator
import com.rofiq.launcherly.common.widgets.TvSettingsScreenShell
import com.rofiq.launcherly.features.background_settings.model.BackgroundSetting
import com.rofiq.launcherly.features.background_settings.model.BackgroundType
import com.rofiq.launcherly.features.background_settings.view_model.BackgroundSettingsLoaded
import com.rofiq.launcherly.features.background_settings.view_model.BackgroundSettingsLoading
import com.rofiq.launcherly.features.background_settings.view_model.BackgroundSettingsViewModel
import com.rofiq.launcherly.features.generate_video_thumbnails.view_model.GenerateVideoThumbnailsViewModel
import com.rofiq.launcherly.features.home_layout.model.LauncherThemeStyle
import com.rofiq.launcherly.features.home_layout.view_model.HomeWidgetSettingsViewModel
import com.rofiq.launcherly.utils.GoogleDriveUtils
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

private const val PREVIEW_WIDTH_PX = 384
private const val PREVIEW_HEIGHT_PX = 216
private const val PALETTE_SAMPLE_SIZE = 32
private const val ADD_LOCAL_KEY = "add_local"

private val bgColorCache = LruCache<String, Int>(64)

@Composable
fun BackgroundSettingsStep(
    navController: NavController,
    backgroundVM: BackgroundSettingsViewModel = hiltViewModel(),
    homeWidgetSettingsVM: HomeWidgetSettingsViewModel = hiltViewModel(),
) {
    val backgroundState by backgroundVM.backgroundSettingsState.collectAsState()
    val ambienceSettings by backgroundVM.ambienceSettings.collectAsState()
    val widgetSettings by homeWidgetSettingsVM.settings.collectAsState()
    val context = LocalContext.current

    TvSettingsScreenShell(
        title = "Background Settings",
        subtitle = "Choose a curated wallpaper, ambient video, or local file",
        launcherTheme = widgetSettings.launcherTheme,
        trailingHeaderContent = {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                AmbienceHeaderPill(
                    icon = Icons.Default.Autorenew,
                    label = "Rotate: ${ambienceSettings.rotationInterval.label}",
                    onClick = { backgroundVM.cycleRotationInterval() }
                )
                AmbienceHeaderPill(
                    icon = Icons.Default.NightsStay,
                    label = "Night Dim: ${ambienceSettings.nightDimmingMode.label}",
                    onClick = { backgroundVM.cycleNightDimmingMode() }
                )
            }
        }
    ) {
        when (val state = backgroundState) {
            is BackgroundSettingsLoading -> {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    FocusTileProgressIndicator(color = TVColors.OnSurface, size = 35.dp)
                }
            }

            is BackgroundSettingsLoaded -> {
                BackgroundGrid(
                    backgrounds = state.availableBackgrounds,
                    currentBackground = state.currentBackground,
                    launcherTheme = widgetSettings.launcherTheme,
                    onBackgroundSelected = { background ->
                        if (background.resourcePath == ADD_LOCAL_KEY) {
                            navController.navigate("local_file_picker")
                        } else {
                            backgroundVM.setBackground(background, context)
                            navController.popBackStack("home", inclusive = false)
                        }
                    },
                )
            }

            else -> {
                val retryFocusRequester = remember { FocusRequester() }
                var isRetryFocused by remember { mutableStateOf(false) }

                LaunchedEffect(Unit) {
                    requestFocusSafely(
                        focusRequester = retryFocusRequester,
                        isAlreadyFocused = { isRetryFocused }
                    )
                }

                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Text(
                            text = "Unable to load backgrounds",
                            style = TVTypography.BodyLarge.copy(color = TVColors.OnSurface)
                        )
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .height(42.dp)
                                .focusRequester(retryFocusRequester)
                                .onFocusChanged { isRetryFocused = it.isFocused }
                                .onTvConfirm { backgroundVM.reloadBackgroundSettings() }
                                .focusable()
                                .clip(CircleShape)
                                .background(
                                    color = if (isRetryFocused) TVColors.OnSurface else TVColors.SurfaceVariant,
                                    shape = CircleShape
                                )
                                .border(
                                    width = if (isRetryFocused) 2.dp else 1.dp,
                                    color = if (isRetryFocused) Color.White else Color.White.copy(alpha = 0.20f),
                                    shape = CircleShape
                                )
                                .padding(horizontal = 22.dp)
                        ) {
                            Text(
                                text = "Retry",
                                style = TVTypography.BodyRegular.copy(
                                    color = if (isRetryFocused) TVColors.Background else TVColors.OnSurface,
                                    fontWeight = FontWeight.SemiBold
                                )
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AmbienceHeaderPill(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    onClick: () -> Unit,
) {
    var isFocused by remember { mutableStateOf(false) }
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(7.dp),
        modifier = Modifier
            .height(38.dp)
            .onFocusChanged { isFocused = it.isFocused }
            .onTvConfirm(onConfirm = onClick)
            .focusable()
            .clip(CircleShape)
            .background(
                color = if (isFocused) TVColors.OnSurface else TVColors.SurfaceVariant.copy(alpha = 0.85f),
                shape = CircleShape
            )
            .border(
                width = if (isFocused) 2.dp else 1.dp,
                color = if (isFocused) Color.White else Color.White.copy(alpha = 0.16f),
                shape = CircleShape
            )
            .padding(horizontal = 14.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = if (isFocused) TVColors.Background else TVColors.OnSurface,
            modifier = Modifier.size(16.dp)
        )
        Text(
            text = label,
            style = TVTypography.BodySmall.copy(
                color = if (isFocused) TVColors.Background else TVColors.OnSurface,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold
            ),
            maxLines = 1
        )
    }
}

@Composable
fun BackgroundGrid(
    backgrounds: List<BackgroundSetting>,
    currentBackground: BackgroundSetting,
    onBackgroundSelected: (BackgroundSetting) -> Unit,
    launcherTheme: LauncherThemeStyle = LauncherThemeStyle.GLASSMORPHISM,
) {
    // Place Local Background first so TV remote users reach device media immediately.
    val itemsWithLocalFirst = remember(backgrounds) {
        listOf(
            BackgroundSetting(
                type = BackgroundType.IMAGE,
                resourcePath = ADD_LOCAL_KEY,
                name = "Local Background"
            )
        ) + backgrounds
    }
    val firstItemFocusRequester = remember { FocusRequester() }
    var isFirstItemFocused by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        requestFocusSafely(
            focusRequester = firstItemFocusRequester,
            isAlreadyFocused = { isFirstItemFocused }
        )
    }

    LazyVerticalGrid(
        columns = GridCells.Fixed(3),
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 12.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        itemsIndexed(
            items = itemsWithLocalFirst,
            key = { _, background -> background.resourcePath }
        ) { index, background ->
            val requester = if (index == 0) firstItemFocusRequester else null
            val firstFocusCallback: ((Boolean) -> Unit)? =
                if (index == 0) { focused -> isFirstItemFocused = focused } else null
            if (background.resourcePath == ADD_LOCAL_KEY) {
                AddLocalFileCard(
                    focusRequester = requester,
                    launcherTheme = launcherTheme,
                    onFirstFocusChanged = firstFocusCallback,
                    onSelected = { onBackgroundSelected(background) }
                )
            } else {
                BackgroundCard(
                    background = background,
                    isSelected = background.resourcePath == currentBackground.resourcePath,
                    focusRequester = requester,
                    onFirstFocusChanged = firstFocusCallback,
                    onSelected = { onBackgroundSelected(background) },
                )
            }
        }
    }
}

@Composable
fun BackgroundCard(
    background: BackgroundSetting,
    isSelected: Boolean,
    focusRequester: FocusRequester?,
    onFirstFocusChanged: ((Boolean) -> Unit)? = null,
    onSelected: () -> Unit,
) {
    var isFocused by remember { mutableStateOf(false) }
    var dominantColor by remember(background.resourcePath) {
        mutableStateOf(bgColorCache.get(background.resourcePath)?.let { Color(it) })
    }

    val focusScaleState = animateFloatAsState(
        targetValue = if (isFocused) 1.05f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioLowBouncy,
            stiffness = Spring.StiffnessLow
        ),
        label = "focusScale"
    )
    val glowAlphaState = animateFloatAsState(
        targetValue = if (isFocused) 1f else 0f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "cardGlow"
    )

    val glowColor = dominantColor ?: TVColors.OnSurface

    Box(
        modifier = Modifier
            .aspectRatio(16f / 9f)
            .graphicsLayer {
                val scale = focusScaleState.value
                scaleX = scale
                scaleY = scale
            }
            .drawWithCache {
                val glowRadius = size.maxDimension * 0.75f
                val centerOffset = Offset(size.width / 2f, size.height / 2f)
                val brush = Brush.radialGradient(
                    colors = listOf(
                        glowColor.copy(alpha = 0.60f),
                        glowColor.copy(alpha = 0.25f),
                        Color.Transparent
                    ),
                    center = centerOffset,
                    radius = glowRadius
                )
                onDrawBehind {
                    val alpha = glowAlphaState.value
                    if (alpha > 0.01f) {
                        drawCircle(
                            brush = brush,
                            center = centerOffset,
                            radius = glowRadius,
                            alpha = alpha
                        )
                    }
                }
            }
    ) {
        Card(
            modifier = Modifier
                .fillMaxSize()
                .padding(8.dp)
                .then(if (focusRequester != null) Modifier.focusRequester(focusRequester) else Modifier)
                .onFocusChanged {
                    isFocused = it.isFocused
                    onFirstFocusChanged?.invoke(it.isFocused)
                }
                .onTvConfirm(onConfirm = onSelected)
                .focusable()
                .drawWithContent {
                    drawContent()
                    val alpha = glowAlphaState.value
                    if (alpha > 0.01f) {
                        val strokePx = 3.dp.toPx()
                        val radiusPx = 12.dp.toPx()
                        drawRoundRect(
                            color = TVColors.OnSurface.copy(alpha = alpha),
                            cornerRadius = CornerRadius(radiusPx, radiusPx),
                            style = Stroke(width = strokePx)
                        )
                    }
                },
            colors = CardDefaults.cardColors(
                containerColor = TVColors.Surface.copy(alpha = 0.6f)
            ),
            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
            shape = RoundedCornerShape(12.dp)
        ) {
            Box(modifier = Modifier.fillMaxSize()) {
                when (background.type) {
                    BackgroundType.IMAGE -> ImageCardContent(
                        background = background,
                        onDominantColor = { color ->
                            bgColorCache.put(background.resourcePath, color.toArgb())
                            dominantColor = color
                        }
                    )

                    BackgroundType.VIDEO -> VideoCardContent(
                        background = background,
                        onDominantColor = { color ->
                            bgColorCache.put(background.resourcePath, color.toArgb())
                            dominantColor = color
                        }
                    )
                }

                if (isSelected) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(10.dp)
                            .background(Color(0xFF0B0E14).copy(alpha = 0.84f), CircleShape)
                            .border(1.dp, Color(0xFF4ADE80).copy(alpha = 0.65f), CircleShape)
                            .padding(horizontal = 9.dp, vertical = 4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Check,
                            contentDescription = "Active",
                            tint = Color(0xFF4ADE80),
                            modifier = Modifier.size(13.dp)
                        )
                        Text(
                            text = "Active",
                            style = TVTypography.BodySmall.copy(
                                color = Color.White,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        )
                    }
                }

                if (background.type == BackgroundType.VIDEO) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(10.dp)
                            .background(Color(0xFF0B0E14).copy(alpha = 0.82f), CircleShape)
                            .border(1.dp, Color.White.copy(alpha = 0.22f), CircleShape)
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.VideoLibrary,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(12.dp)
                        )
                        Text(
                            text = "VIDEO",
                            style = TVTypography.BodySmall.copy(
                                color = Color.White,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold
                            )
                        )
                    }
                }

                if (isFocused) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .fillMaxWidth()
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.82f))
                                )
                            )
                            .padding(horizontal = 12.dp, vertical = 8.dp)
                    ) {
                        Text(
                            text = background.name,
                            style = TVTypography.BodySmall.copy(
                                color = Color.White,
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
    }
}

@OptIn(ExperimentalGlideComposeApi::class)
@Composable
private fun ImageCardContent(
    background: BackgroundSetting,
    onDominantColor: (Color) -> Unit,
) {
    var isLoaded by remember(background.resourcePath) { mutableStateOf(false) }

    Box(modifier = Modifier.fillMaxSize()) {
        if (!isLoaded) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                FocusTileProgressIndicator(color = TVColors.OnSurface, size = 35.dp)
            }
        }
        GlideImage(
            model = background.directUrl,
            contentDescription = background.name,
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop,
        ) { requestBuilder ->
            requestBuilder
                .override(PREVIEW_WIDTH_PX, PREVIEW_HEIGHT_PX)
                .listener(
                    dominantColorListener(
                        onFinished = { isLoaded = true },
                        onColor = onDominantColor
                    )
                )
        }
    }
}

@OptIn(ExperimentalGlideComposeApi::class)
@Composable
private fun VideoCardContent(
    background: BackgroundSetting,
    onDominantColor: (Color) -> Unit,
) {
    val generateVideoThumbVM: GenerateVideoThumbnailsViewModel = hiltViewModel(
        key = background.resourcePath
    )
    LaunchedEffect(background) {
        generateVideoThumbVM.generateThumbnailForVideo(background.resourcePath)
    }
    DisposableEffect(Unit) {
        onDispose { generateVideoThumbVM.clearThumbnail() }
    }
    val generateThumbState = generateVideoThumbVM.generateVideoThumbState.collectAsState()

    LaunchedEffect(generateThumbState.value) {
        val thumb = generateThumbState.value ?: return@LaunchedEffect
        val color = withContext(Dispatchers.Default) {
            runCatching {
                Color(Palette.from(thumb).generate().getDominantColor(TVColors.OnSurface.toArgb()))
            }.getOrDefault(TVColors.OnSurface)
        }
        onDominantColor(color)
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(TVColors.Surface),
        contentAlignment = Alignment.Center
    ) {
        val thumbnail = generateThumbState.value
        if (thumbnail != null) {
            Image(
                bitmap = thumbnail.asImageBitmap(),
                contentDescription = background.name,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )
        } else {
            val thumbnailUrl =
                if (background.resourcePath.contains("drive.google.com")) {
                    GoogleDriveUtils.createThumbnailUrl(background.resourcePath)
                } else {
                    null
                }
            if (thumbnailUrl != null) {
                GlideImage(
                    model = thumbnailUrl,
                    contentDescription = background.name,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop,
                ) { requestBuilder ->
                    requestBuilder
                        .override(PREVIEW_WIDTH_PX, PREVIEW_HEIGHT_PX)
                        .listener(
                            dominantColorListener(
                                onFinished = {},
                                onColor = onDominantColor
                            )
                        )
                }
            } else {
                Icon(
                    imageVector = Icons.Default.VideoLibrary,
                    contentDescription = "Video",
                    tint = TVColors.OnSurface,
                    modifier = Modifier.size(32.dp)
                )
            }
        }
    }
}

private fun dominantColorListener(
    onFinished: () -> Unit,
    onColor: (Color) -> Unit,
): RequestListener<Drawable> = object : RequestListener<Drawable> {
    override fun onLoadFailed(
        e: GlideException?,
        model: Any?,
        target: Target<Drawable>?,
        isFirstResource: Boolean,
    ): Boolean {
        onFinished()
        return false
    }

    override fun onResourceReady(
        resource: Drawable,
        model: Any,
        target: Target<Drawable>?,
        dataSource: DataSource,
        isFirstResource: Boolean,
    ): Boolean {
        onFinished()
        val bmp = (resource as? BitmapDrawable)?.bitmap
        if (bmp != null && !bmp.isRecycled) {
            val sample: Bitmap = runCatching {
                bmp.scale(PALETTE_SAMPLE_SIZE, PALETTE_SAMPLE_SIZE, filter = false)
            }.getOrNull() ?: return false
            Palette.from(sample).generate { palette ->
                palette?.let {
                    onColor(Color(it.getDominantColor(TVColors.OnSurface.toArgb())))
                }
                if (sample !== bmp && !sample.isRecycled) {
                    sample.recycle()
                }
            }
        }
        return false
    }
}

@Composable
fun AddLocalFileCard(
    focusRequester: FocusRequester?,
    onFirstFocusChanged: ((Boolean) -> Unit)? = null,
    onSelected: () -> Unit,
    launcherTheme: LauncherThemeStyle = LauncherThemeStyle.GLASSMORPHISM,
) {
    var isFocused by remember { mutableStateOf(false) }

    val focusScaleState = animateFloatAsState(
        targetValue = if (isFocused) 1.05f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioLowBouncy,
            stiffness = Spring.StiffnessLow
        ),
        label = "focusScale"
    )
    val glowAlphaState = animateFloatAsState(
        targetValue = if (isFocused) 1f else 0f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "addCardGlow"
    )

    val containerBg = when {
        launcherTheme == LauncherThemeStyle.TIZEN_OS -> Color(0xFF1A1E26).copy(alpha = 0.90f)
        launcherTheme == LauncherThemeStyle.FIRE_TV -> Color(0xFF141922).copy(alpha = 0.92f)
        launcherTheme == LauncherThemeStyle.ZEN_MODE -> TVColors.ZenWarmStone.copy(alpha = 0.92f)
        else -> TVColors.Surface.copy(alpha = 0.72f)
    }

    Box(
        modifier = Modifier
            .aspectRatio(16f / 9f)
            .graphicsLayer {
                val scale = focusScaleState.value
                scaleX = scale
                scaleY = scale
            }
            .drawWithCache {
                val glowRadius = size.maxDimension * 0.75f
                val centerOffset = Offset(size.width / 2f, size.height / 2f)
                val brush = Brush.radialGradient(
                    colors = listOf(
                        TVColors.OnSurface.copy(alpha = 0.60f),
                        TVColors.OnSurface.copy(alpha = 0.25f),
                        Color.Transparent
                    ),
                    center = centerOffset,
                    radius = glowRadius
                )
                onDrawBehind {
                    val alpha = glowAlphaState.value
                    if (alpha > 0.01f) {
                        drawCircle(
                            brush = brush,
                            center = centerOffset,
                            radius = glowRadius,
                            alpha = alpha
                        )
                    }
                }
            }
    ) {
        Card(
            modifier = Modifier
                .fillMaxSize()
                .padding(8.dp)
                .then(if (focusRequester != null) Modifier.focusRequester(focusRequester) else Modifier)
                .onFocusChanged {
                    isFocused = it.isFocused
                    onFirstFocusChanged?.invoke(it.isFocused)
                }
                .onTvConfirm(onConfirm = onSelected)
                .focusable()
                .border(
                    width = 1.dp,
                    color = Color.White.copy(alpha = 0.14f),
                    shape = RoundedCornerShape(12.dp)
                )
                .drawWithContent {
                    drawContent()
                    val alpha = glowAlphaState.value
                    if (alpha > 0.01f) {
                        val strokePx = 3.dp.toPx()
                        val radiusPx = 12.dp.toPx()
                        drawRoundRect(
                            color = TVColors.OnSurface.copy(alpha = alpha),
                            cornerRadius = CornerRadius(radiusPx, radiusPx),
                            style = Stroke(width = strokePx)
                        )
                    }
                },
            colors = CardDefaults.cardColors(containerColor = containerBg),
            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
            shape = RoundedCornerShape(12.dp)
        ) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.padding(16.dp)
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(44.dp)
                            .background(TVColors.SurfaceVariant, CircleShape)
                    ) {
                        Icon(
                            imageVector = Icons.Default.AddToQueue,
                            contentDescription = "Local Background",
                            tint = TVColors.OnSurface,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                    Text(
                        text = "Local Background",
                        style = TVTypography.BodyRegular.copy(
                            color = TVColors.OnSurface,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    )
                }
            }
        }
    }
}
