package com.rofiq.launcherly.features.background_settings.view

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.provider.MediaStore
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Error
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.PermMedia
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.navigation.NavController
import com.bumptech.glide.integration.compose.ExperimentalGlideComposeApi
import com.bumptech.glide.integration.compose.GlideImage
import com.rofiq.launcherly.common.color.TVColors
import com.rofiq.launcherly.common.input.onTvConfirm
import com.rofiq.launcherly.common.input.requestFocusSafely
import com.rofiq.launcherly.common.text_style.TVTypography
import com.rofiq.launcherly.common.widgets.CardNotification
import com.rofiq.launcherly.common.widgets.FocusTileProgressIndicator
import com.rofiq.launcherly.common.widgets.TvSettingsScreenShell
import com.rofiq.launcherly.features.background_settings.model.BackgroundType
import com.rofiq.launcherly.features.background_settings.model.MediaItemModel
import com.rofiq.launcherly.features.background_settings.view_model.BackgroundSettingsViewModel
import com.rofiq.launcherly.features.background_settings.view_model.MediaStoreEmpty
import com.rofiq.launcherly.features.background_settings.view_model.MediaStoreError
import com.rofiq.launcherly.features.background_settings.view_model.MediaStoreIdle
import com.rofiq.launcherly.features.background_settings.view_model.MediaStoreLoading
import com.rofiq.launcherly.features.background_settings.view_model.MediaStoreSuccess
import com.rofiq.launcherly.features.home_layout.view_model.HomeWidgetSettingsViewModel
import kotlinx.coroutines.delay

private fun hasAnyMediaPermission(context: Context): Boolean {
    return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        val imagesGranted = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.READ_MEDIA_IMAGES
        ) == PackageManager.PERMISSION_GRANTED
        val videoGranted = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.READ_MEDIA_VIDEO
        ) == PackageManager.PERMISSION_GRANTED
        val selectedGranted = Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE &&
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.READ_MEDIA_VISUAL_USER_SELECTED
            ) == PackageManager.PERMISSION_GRANTED
        imagesGranted || videoGranted || selectedGranted
    } else {
        ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.READ_EXTERNAL_STORAGE
        ) == PackageManager.PERMISSION_GRANTED
    }
}

@Composable
fun TVFilePicker(
    navController: NavController,
    backgroundVM: BackgroundSettingsViewModel = hiltViewModel(),
    homeWidgetSettingsVM: HomeWidgetSettingsViewModel = hiltViewModel(),
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val widgetSettings by homeWidgetSettingsVM.settings.collectAsState()
    var permissionsGranted by remember { mutableStateOf(hasAnyMediaPermission(context)) }
    var isSaving by remember { mutableStateOf(false) }
    var saveError by remember { mutableStateOf<String?>(null) }
    var saveErrorEventId by remember { mutableLongStateOf(0L) }

    val mediaStoreState by backgroundVM.mediaStoreState.collectAsState()

    val permissionsToRequest = remember {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            arrayOf(
                Manifest.permission.READ_MEDIA_IMAGES,
                Manifest.permission.READ_MEDIA_VIDEO
            )
        } else {
            arrayOf(Manifest.permission.READ_EXTERNAL_STORAGE)
        }
    }

    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions(),
        onResult = { permissions ->
            permissionsGranted =
                permissions.values.any { it } || hasAnyMediaPermission(context)
        }
    )

    // Re-check permissions when returning from Android System App Settings.
    DisposableEffect(lifecycleOwner, context) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                val grantedNow = hasAnyMediaPermission(context)
                if (grantedNow && !permissionsGranted) {
                    permissionsGranted = true
                }
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    LaunchedEffect(Unit) {
        if (!permissionsGranted) {
            launcher.launch(permissionsToRequest)
        }
    }

    LaunchedEffect(permissionsGranted) {
        if (permissionsGranted) {
            backgroundVM.loadMediaFromMediaStore()
        }
    }

    LaunchedEffect(saveError, saveErrorEventId) {
        if (saveError != null) {
            delay(3_500L)
            saveError = null
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        TvSettingsScreenShell(
            title = "Select Local Media",
            subtitle = "Choose an image or video from device storage",
            launcherTheme = widgetSettings.launcherTheme,
            modifier = Modifier.focusGroup()
        ) {
            if (permissionsGranted) {
                when (val state = mediaStoreState) {
                    is MediaStoreIdle, is MediaStoreLoading -> {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier.fillMaxSize()
                        ) {
                            FocusTileProgressIndicator(color = TVColors.OnSurface, size = 35.dp)
                        }
                    }

                    is MediaStoreEmpty -> {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier.fillMaxSize()
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.PermMedia,
                                    contentDescription = "No Media",
                                    tint = TVColors.OnSurfaceVariant,
                                    modifier = Modifier.size(48.dp)
                                )
                                Text(
                                    text = "No images or videos found on this device",
                                    style = TVTypography.BodyLarge.copy(
                                        fontSize = 16.sp,
                                        textAlign = TextAlign.Center
                                    ),
                                    color = TVColors.OnSurface,
                                )
                                Text(
                                    text = "Connect USB storage or copy wallpapers to Pictures or Movies.",
                                    style = TVTypography.BodyRegular.copy(
                                        color = TVColors.OnSurfaceVariant,
                                        textAlign = TextAlign.Center
                                    )
                                )
                            }
                        }
                    }

                    is MediaStoreError -> {
                        val retryFocusRequester = remember { FocusRequester() }
                        var isRetryFocused by remember { mutableStateOf(false) }

                        LaunchedEffect(Unit) {
                            requestFocusSafely(
                                focusRequester = retryFocusRequester,
                                isAlreadyFocused = { isRetryFocused }
                            )
                        }

                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier.fillMaxSize()
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(14.dp)
                            ) {
                                Text(
                                    text = state.message,
                                    style = TVTypography.BodyLarge.copy(textAlign = TextAlign.Center),
                                    color = TVColors.OnSurface
                                )
                                PickerActionPill(
                                    label = "Retry",
                                    focusRequester = retryFocusRequester,
                                    onFocusChanged = { isRetryFocused = it },
                                    onConfirm = { backgroundVM.loadMediaFromMediaStore() }
                                )
                            }
                        }
                    }

                    is MediaStoreSuccess -> {
                        TVFileGrid(
                            mediaFiles = state.data,
                            enabled = !isSaving,
                            onMediaSelected = { mediaItem ->
                                if (isSaving) return@TVFileGrid
                                isSaving = true
                                saveError = null
                                val backgroundType =
                                    if (mediaItem.mediaType == MediaStore.Files.FileColumns.MEDIA_TYPE_IMAGE) {
                                        BackgroundType.IMAGE
                                    } else {
                                        BackgroundType.VIDEO
                                    }
                                backgroundVM.setLocalBackground(
                                    context,
                                    mediaItem.uri,
                                    backgroundType
                                ) { success ->
                                    isSaving = false
                                    if (success) {
                                        navController.popBackStack("home", inclusive = false)
                                    } else {
                                        saveErrorEventId++
                                        saveError = "Failed to save selected media file."
                                    }
                                }
                            }
                        )
                    }
                }
            } else {
                val retryFocusRequester = remember { FocusRequester() }
                var retryFocused by remember { mutableStateOf(false) }

                LaunchedEffect(Unit) {
                    requestFocusSafely(
                        focusRequester = retryFocusRequester,
                        isAlreadyFocused = { retryFocused }
                    )
                }

                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(18.dp)
                    ) {
                        Text(
                            text = "Storage permission is required to browse local wallpapers and videos.",
                            style = TVTypography.BodyLarge,
                            color = TVColors.OnSurface,
                            textAlign = TextAlign.Center
                        )

                        Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                            PickerActionPill(
                                label = "Grant Permission",
                                focusRequester = retryFocusRequester,
                                onFocusChanged = { retryFocused = it },
                                onConfirm = { launcher.launch(permissionsToRequest) }
                            )

                            PickerActionPill(
                                label = "App Settings",
                                onConfirm = {
                                    val intent = Intent(
                                        Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                                        Uri.fromParts("package", context.packageName, null)
                                    ).apply {
                                        flags = Intent.FLAG_ACTIVITY_NEW_TASK
                                    }
                                    runCatching { context.startActivity(intent) }
                                }
                            )
                        }
                    }
                }
            }
        }

        if (isSaving) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(TVColors.BackgroundOverlay.copy(alpha = 0.72f)),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    FocusTileProgressIndicator(color = TVColors.OnSurface, size = 35.dp)
                    Text(
                        text = "Applying background...",
                        style = TVTypography.BodyLarge,
                        color = TVColors.OnSurface
                    )
                }
            }
        }

        saveError?.let { errorMsg ->
            CardNotification(
                message = errorMsg,
                icon = Icons.Default.Error,
                eventId = saveErrorEventId,
                durationMillis = 3_500L,
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(horizontal = 48.dp, vertical = 28.dp)
            )
        }
    }
}

@Composable
private fun PickerActionPill(
    label: String,
    focusRequester: FocusRequester? = null,
    onFocusChanged: ((Boolean) -> Unit)? = null,
    onConfirm: () -> Unit,
) {
    var isFocused by remember { mutableStateOf(false) }
    val scaleState = animateFloatAsState(
        targetValue = if (isFocused) 1.05f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioNoBouncy,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "PickerPillScale"
    )

    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .height(44.dp)
            .graphicsLayer {
                val s = scaleState.value
                scaleX = s
                scaleY = s
            }
            .then(if (focusRequester != null) Modifier.focusRequester(focusRequester) else Modifier)
            .onFocusChanged {
                isFocused = it.isFocused
                onFocusChanged?.invoke(it.isFocused)
            }
            .onTvConfirm(onConfirm = onConfirm)
            .focusable()
            .clip(CircleShape)
            .background(
                color = if (isFocused) TVColors.OnSurface else TVColors.SurfaceVariant,
                shape = CircleShape
            )
            .border(
                width = if (isFocused) 2.dp else 1.dp,
                color = if (isFocused) Color.White else Color.White.copy(alpha = 0.20f),
                shape = CircleShape
            )
            .padding(horizontal = 22.dp)
    ) {
        Text(
            text = label,
            style = TVTypography.BodyRegular.copy(
                color = if (isFocused) TVColors.Background else TVColors.OnSurface,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold
            )
        )
    }
}

@OptIn(ExperimentalGlideComposeApi::class)
@Composable
fun TVFileGrid(
    mediaFiles: List<MediaItemModel>,
    enabled: Boolean = true,
    onMediaSelected: (MediaItemModel) -> Unit,
) {
    val firstItemFocusRequester = remember { FocusRequester() }
    var isFirstItemFocused by remember { mutableStateOf(false) }

    LaunchedEffect(mediaFiles.size) {
        if (mediaFiles.isNotEmpty()) {
            requestFocusSafely(
                focusRequester = firstItemFocusRequester,
                isAlreadyFocused = { isFirstItemFocused }
            )
        }
    }

    LazyVerticalGrid(
        columns = GridCells.Fixed(4),
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        itemsIndexed(
            items = mediaFiles,
            key = { _, item -> item.uri.toString() }
        ) { index, mediaItem ->
            var isFocused by remember { mutableStateOf(false) }
            val isVideo = mediaItem.mediaType == MediaStore.Files.FileColumns.MEDIA_TYPE_VIDEO
            val scaleState = animateFloatAsState(
                targetValue = if (isFocused) 1.04f else 1f,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioNoBouncy,
                    stiffness = Spring.StiffnessMediumLow
                ),
                label = "FilePickerItemScale"
            )

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(16f / 9f)
                    .graphicsLayer {
                        val s = scaleState.value
                        scaleX = s
                        scaleY = s
                    }
                    .clip(RoundedCornerShape(10.dp))
                    .background(TVColors.Surface.copy(alpha = 0.85f))
                    .border(
                        width = if (isFocused) 2.5.dp else 1.dp,
                        color = if (isFocused) TVColors.OnSurface else Color.White.copy(alpha = 0.12f),
                        shape = RoundedCornerShape(10.dp)
                    )
                    .then(if (index == 0) Modifier.focusRequester(firstItemFocusRequester) else Modifier)
                    .onFocusChanged {
                        isFocused = it.isFocused
                        if (index == 0) isFirstItemFocused = it.isFocused
                    }
                    .onTvConfirm(enabled = enabled) {
                        onMediaSelected(mediaItem)
                    }
                    .focusable()
            ) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (isVideo) Icons.Default.Videocam else Icons.Default.Image,
                        contentDescription = if (isVideo) "Video" else "Image",
                        tint = TVColors.OnSurfaceVariant,
                        modifier = Modifier.size(36.dp)
                    )
                }

                GlideImage(
                    model = mediaItem.uri,
                    contentDescription = mediaItem.displayName.ifBlank { if (isVideo) "Local video" else "Local image" },
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop,
                ) { requestBuilder ->
                    requestBuilder.override(256)
                }

                if (isVideo) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(8.dp)
                            .background(Color(0xFF0B0E14).copy(alpha = 0.82f), CircleShape)
                            .border(1.dp, Color.White.copy(alpha = 0.22f), CircleShape)
                            .padding(horizontal = 7.dp, vertical = 3.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Videocam,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(11.dp)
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

                if (isFocused && mediaItem.displayName.isNotBlank()) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .fillMaxWidth()
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.82f))
                                )
                            )
                            .padding(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = mediaItem.displayName,
                            style = TVTypography.BodySmall.copy(
                                color = Color.White,
                                fontSize = 12.sp,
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
