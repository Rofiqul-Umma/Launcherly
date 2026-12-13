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
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Error
import androidx.compose.material.icons.filled.VideoLibrary
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.bumptech.glide.integration.compose.ExperimentalGlideComposeApi
import com.bumptech.glide.integration.compose.GlideImage
import com.rofiq.launcherly.common.color.TVColors
import com.rofiq.launcherly.common.input.onTvConfirm
import com.rofiq.launcherly.common.input.requestFocusSafely
import com.rofiq.launcherly.common.text_style.TVTypography
import com.rofiq.launcherly.common.widgets.FocusTileProgressIndicator
import com.rofiq.launcherly.features.background_settings.model.BackgroundType
import com.rofiq.launcherly.features.background_settings.model.MediaItemModel
import com.rofiq.launcherly.features.background_settings.view_model.BackgroundSettingsViewModel
import com.rofiq.launcherly.features.background_settings.view_model.MediaStoreEmpty
import com.rofiq.launcherly.features.background_settings.view_model.MediaStoreError
import com.rofiq.launcherly.features.background_settings.view_model.MediaStoreIdle
import com.rofiq.launcherly.features.background_settings.view_model.MediaStoreLoading
import com.rofiq.launcherly.features.background_settings.view_model.MediaStoreSuccess
import kotlinx.coroutines.delay
import kotlin.time.Duration.Companion.milliseconds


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

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun TVFilePicker(
    navController: NavController,
    backgroundVM: BackgroundSettingsViewModel = hiltViewModel()
) {
    val context = LocalContext.current
    var permissionsGranted by remember { mutableStateOf(hasAnyMediaPermission(context)) }
    var isSaving by remember { mutableStateOf(false) }
    var saveError by remember { mutableStateOf<String?>(null) }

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

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(TVColors.Background)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(32.dp)
                .focusGroup()
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Select Media",
                    style = TVTypography.HeaderLarge.copy(
                        color = TVColors.OnSurface,
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .padding(start = 16.dp)
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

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
                                verticalArrangement = Arrangement.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Error,
                                    contentDescription = "No Media",
                                    tint = TVColors.OnSurface,
                                    modifier = Modifier.size(50.dp)
                                )
                                Spacer(modifier = Modifier.height(16.dp))
                                Text(
                                    text = "There are no media files in your storage.",
                                    style = TVTypography.BodyLarge.copy(
                                        fontSize = 18.sp,
                                        textAlign = TextAlign.Center
                                    ),
                                    color = TVColors.OnSurface,
                                )
                            }
                        }
                    }

                    is MediaStoreError -> {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier.fillMaxSize()
                        ) {
                            Text(
                                text = state.message,
                                style = TVTypography.BodyLarge.copy(textAlign = TextAlign.Center),
                                color = TVColors.OnSurface
                            )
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
                var settingsFocused by remember { mutableStateOf(false) }

                LaunchedEffect(Unit) {
                    repeat(10) {
                        val focused = runCatching { retryFocusRequester.requestFocus() }.isSuccess
                        if (focused) return@LaunchedEffect
                        delay(50.milliseconds)
                    }
                }

                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Text(
                            text = "Storage permission is required to select a background. Please grant the permission.",
                            style = TVTypography.BodyLarge,
                            color = TVColors.OnSurface,
                            textAlign = TextAlign.Center
                        )

                        Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                            Button(
                                onClick = { launcher.launch(permissionsToRequest) },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (retryFocused) TVColors.OnSurface else TVColors.SurfaceVariant,
                                    contentColor = if (retryFocused) TVColors.Background else TVColors.OnSurface
                                ),
                                modifier = Modifier
                                    .focusRequester(retryFocusRequester)
                                    .onFocusChanged { retryFocused = it.isFocused }
                                    .onTvConfirm { launcher.launch(permissionsToRequest) }
                            ) {
                                Text("Grant Permission")
                            }

                            Button(
                                onClick = {
                                    val intent = Intent(
                                        Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                                        Uri.fromParts("package", context.packageName, null)
                                    ).apply {
                                        flags = Intent.FLAG_ACTIVITY_NEW_TASK
                                    }
                                    runCatching { context.startActivity(intent) }
                                },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (settingsFocused) TVColors.OnSurface else TVColors.SurfaceVariant,
                                    contentColor = if (settingsFocused) TVColors.Background else TVColors.OnSurface
                                ),
                                modifier = Modifier
                                    .onFocusChanged { settingsFocused = it.isFocused }
                                    .onTvConfirm {
                                        val intent = Intent(
                                            Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                                            Uri.fromParts("package", context.packageName, null)
                                        ).apply {
                                            flags = Intent.FLAG_ACTIVITY_NEW_TASK
                                        }
                                        runCatching { context.startActivity(intent) }
                                    }
                            ) {
                                Text("App Settings")
                            }
                        }
                    }
                }
            }
        }

        if (isSaving) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(TVColors.BackgroundOverlay.copy(alpha = 0.7f)),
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
            Text(
                text = errorMsg,
                style = TVTypography.BodyRegular,
                color = TVColors.OnSurface,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(16.dp)
                    .background(TVColors.Surface, RoundedCornerShape(8.dp))
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            )
        }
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
        contentPadding = PaddingValues(8.dp),
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        itemsIndexed(
            items = mediaFiles,
            key = { _, item -> item.uri.toString() }
        ) { index, mediaItem ->
            var isFocused by remember { mutableStateOf(false) }

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .height(120.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(
                        if (isFocused) TVColors.OnSurface.copy(alpha = 0.3f)
                        else TVColors.Surface.copy(alpha = 0.8f)
                    )
                    .border(
                        width = 3.dp,
                        color = if (isFocused) TVColors.OnSurface else Color.Transparent,
                        shape = RoundedCornerShape(8.dp)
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
                        imageVector = Icons.Default.VideoLibrary,
                        contentDescription = "Media",
                        tint = TVColors.OnSurface,
                        modifier = Modifier.size(48.dp)
                    )
                }
                GlideImage(
                    model = mediaItem.uri,
                    contentDescription = null,
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(RoundedCornerShape(8.dp)),
                    contentScale = ContentScale.Crop,
                ) { requestBuilder ->
                    requestBuilder.override(256)
                }
            }
        }
    }
}
