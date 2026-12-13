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
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddToQueue
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.VideoLibrary
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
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
import com.rofiq.launcherly.features.background_settings.model.BackgroundSetting
import com.rofiq.launcherly.features.background_settings.model.BackgroundType
import com.rofiq.launcherly.features.background_settings.view_model.BackgroundSettingsLoaded
import com.rofiq.launcherly.features.background_settings.view_model.BackgroundSettingsLoading
import com.rofiq.launcherly.features.background_settings.view_model.BackgroundSettingsViewModel
import com.rofiq.launcherly.features.generate_video_thumbnails.view_model.GenerateVideoThumbnailsViewModel
import com.rofiq.launcherly.features.guided_settings.view.GuidedStepLayout
import com.rofiq.launcherly.utils.GoogleDriveUtils
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

// Grid previews are small 16:9 cards, so decode Drive images down to this size
// instead of their full resolution. A full-res decode per visible card is what
// OOMs low-RAM TV boxes; ~512x288 is plenty for a preview thumbnail.
private const val PREVIEW_WIDTH_PX = 384
private const val PREVIEW_HEIGHT_PX = 216
private const val PALETTE_SAMPLE_SIZE = 32

private val bgColorCache = LruCache<String, Int>(64)

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun BackgroundSettingsStep(
    navController: NavController,
    backgroundVM: BackgroundSettingsViewModel = hiltViewModel()
) {
    val backgroundState by backgroundVM.backgroundSettingsState.collectAsState()
    val context = LocalContext.current

    GuidedStepLayout(
        title = "Background Settings",
        description = "Choose your home screen background",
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
                    onBackgroundSelected = { background ->
                        if (background.name == "Add Local File") {
                            navController.navigate("local_file_picker")
                        } else {
                            backgroundVM.setBackground(background, context)
                            navController.popBackStack("home", inclusive = false)
                        }
                    },
                )
            }

            else -> {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Error loading backgrounds",
                        style = TVTypography.BodyLarge.copy(color = TVColors.OnSurface)
                    )
                }
            }
        }
    }
}

@Composable
fun BackgroundGrid(
    backgrounds: List<BackgroundSetting>,
    currentBackground: BackgroundSetting,
    onBackgroundSelected: (BackgroundSetting) -> Unit,
) {
    val backgroundsPlusAdd = remember(backgrounds) {
        backgrounds + BackgroundSetting(
            type = BackgroundType.IMAGE,
            resourcePath = "add_local",
            name = "Add Local File"
        )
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
        contentPadding = PaddingValues(vertical = 8.dp),
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 32.dp)
    ) {
        itemsIndexed(
            items = backgroundsPlusAdd,
            key = { _, background -> background.resourcePath }
        ) { index, background ->
            val requester = if (index == 0) firstItemFocusRequester else null
            val firstFocusCallback: ((Boolean) -> Unit)? =
                if (index == 0) { focused -> isFirstItemFocused = focused } else null
            if (background.name == "Add Local File") {
                AddLocalFileCard(
                    focusRequester = requester,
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

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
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
                .padding(10.dp)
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
                containerColor = when {
                    isSelected -> TVColors.OnSurfaceSecondary.copy(alpha = 0.2f)
                    else -> TVColors.Surface.copy(alpha = 0.6f)
                }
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
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(TVColors.OnSurfaceSecondary.copy(alpha = 0.3f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Check,
                            contentDescription = "Selected",
                            tint = TVColors.OnSurface,
                            modifier = Modifier.size(48.dp)
                        )
                    }
                }

                Box(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .background(TVColors.Surface.copy(alpha = 0.8f))
                        .padding(8.dp)
                ) {
                    Text(
                        text = background.name,
                        style = TVTypography.BodySmall.copy(color = TVColors.OnSurface),
                        textAlign = TextAlign.Center,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalGlideComposeApi::class, ExperimentalMaterial3ExpressiveApi::class)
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

// Copies a tiny 32x32 sample bitmap synchronously while Glide still holds the resource,
// avoiding any race if Glide recycles the pooled bitmap during fast scrolling.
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
                .padding(10.dp)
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
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(16.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.AddToQueue,
                        contentDescription = "Add Local File",
                        tint = TVColors.OnSurface,
                        modifier = Modifier.size(32.dp)
                    )
                    Text(
                        text = "Local Background",
                        style = TVTypography.BodyRegular.copy(color = TVColors.OnSurface),
                        modifier = Modifier.padding(start = 8.dp)
                    )
                }
            }
        }
    }
}
