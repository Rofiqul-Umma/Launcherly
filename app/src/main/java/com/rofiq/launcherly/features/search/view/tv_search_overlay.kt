package com.rofiq.launcherly.features.search.view

import android.app.Activity
import android.content.Intent
import android.speech.RecognizerIntent
import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.LiveTv
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Search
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
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.bumptech.glide.integration.compose.ExperimentalGlideComposeApi
import com.bumptech.glide.integration.compose.GlideImage
import com.rofiq.launcherly.common.input.onTvConfirm
import com.rofiq.launcherly.common.input.requestFocusSafely
import com.rofiq.launcherly.common.text_style.TVTypography
import com.rofiq.launcherly.common.widgets.TvOverlayPalette
import com.rofiq.launcherly.common.widgets.tvOverlayPaletteFor
import com.rofiq.launcherly.features.home.model.AppInfoModel
import com.rofiq.launcherly.features.home_layout.model.LauncherThemeStyle
import com.rofiq.launcherly.features.tv_channels.model.TvChannelProgram
import com.rofiq.launcherly.features.tv_channels.model.TvChannelRow

data class TvSearchResults(
    val apps: List<AppInfoModel>,
    val programs: List<TvChannelProgram>,
)

fun filterSearchResults(
    query: String,
    apps: List<AppInfoModel>,
    channels: List<TvChannelRow>,
): TvSearchResults {
    val needle = query.trim().lowercase()
    if (needle.isEmpty()) {
        return TvSearchResults(
            apps = apps.take(12),
            programs = channels.flatMap { it.programs }.take(12)
        )
    }
    val matchingApps = apps.filter { app ->
        app.name.lowercase().contains(needle) ||
            app.packageName.lowercase().contains(needle)
    }
    val matchingPrograms = channels.flatMap { channel ->
        val channelMatches = channel.appName.lowercase().contains(needle) ||
            channel.displayName.lowercase().contains(needle)
        channel.programs.filter { program ->
            channelMatches ||
                program.title.lowercase().contains(needle) ||
                program.description.orEmpty().lowercase().contains(needle)
        }
    }.distinctBy { "${it.packageName}:${it.id}:${it.title}" }

    return TvSearchResults(apps = matchingApps, programs = matchingPrograms)
}

/**
 * Full-screen TV search overlay across installed apps and Home channels, with Voice Assistant trigger.
 */
@Composable
fun TvSearchOverlay(
    apps: List<AppInfoModel>,
    channels: List<TvChannelRow>,
    launcherTheme: LauncherThemeStyle,
    onLaunchApp: (AppInfoModel) -> Unit,
    onOpenProgram: (TvChannelProgram) -> Unit,
    onDismiss: () -> Unit,
) {
    BackHandler(onBack = onDismiss)

    val context = LocalContext.current
    val keyboardController = LocalSoftwareKeyboardController.current
    val palette = remember(launcherTheme) { tvOverlayPaletteFor(launcherTheme) }
    var query by remember { mutableStateOf("") }
    var voiceStatus by remember { mutableStateOf<String?>(null) }
    val searchBoxFocusRequester = remember { FocusRequester() }
    val searchInputFocusRequester = remember { FocusRequester() }
    var isBoxFocused by remember { mutableStateOf(false) }
    var isEditingQuery by remember { mutableStateOf(false) }

    val voiceLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val spoken = result.data
                ?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
                ?.firstOrNull()
                ?.trim()
            if (!spoken.isNullOrEmpty()) {
                query = spoken
                voiceStatus = null
            }
        }
    }

    val results = remember(query, apps, channels) {
        filterSearchResults(query, apps, channels)
    }

    LaunchedEffect(Unit) {
        requestFocusSafely(
            focusRequester = searchBoxFocusRequester,
            isAlreadyFocused = { isBoxFocused }
        )
    }

    LaunchedEffect(isEditingQuery) {
        if (isEditingQuery) {
            requestFocusSafely(
                focusRequester = searchInputFocusRequester,
                isAlreadyFocused = { false }
            )
            keyboardController?.show()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.85f))
            .padding(horizontal = 48.dp, vertical = 28.dp)
            .testTag("tv_search_overlay")
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .focusGroup()
                .focusProperties {
                    onExit = { cancelFocusChange() }
                }
        ) {
            Text(
                text = "Search Apps & Channels",
                style = TVTypography.HeaderLarge.copy(
                    color = palette.primaryText,
                    fontSize = 28.sp,
                    fontWeight = FontWeight.SemiBold
                )
            )
            Spacer(modifier = Modifier.height(14.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .weight(1f)
                        .height(54.dp)
                        .focusRequester(searchBoxFocusRequester)
                        .onFocusChanged { isBoxFocused = it.isFocused }
                        .onTvConfirm { isEditingQuery = true }
                        .focusable()
                        .clip(RoundedCornerShape(16.dp))
                        .background(palette.surface, RoundedCornerShape(16.dp))
                        .border(
                            width = if (isBoxFocused || isEditingQuery) 2.dp else 1.dp,
                            color = if (isBoxFocused || isEditingQuery) palette.accent else palette.border,
                            shape = RoundedCornerShape(16.dp)
                        )
                        .padding(horizontal = 16.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Search,
                        contentDescription = null,
                        tint = palette.secondaryText,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Box(modifier = Modifier.weight(1f)) {
                        if (query.isEmpty()) {
                            Text(
                                text = "Press OK to type, or use Voice...",
                                style = TVTypography.BodyRegular.copy(
                                    color = palette.secondaryText,
                                    fontSize = 15.sp
                                )
                            )
                        }
                        if (isEditingQuery || query.isNotEmpty()) {
                            BasicTextField(
                                value = query,
                                onValueChange = { query = it },
                                singleLine = true,
                                enabled = isEditingQuery,
                                textStyle = TVTypography.BodyRegular.copy(
                                    color = palette.primaryText,
                                    fontSize = 16.sp
                                ),
                                cursorBrush = SolidColor(palette.accent),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .focusRequester(searchInputFocusRequester)
                                    .onFocusChanged {
                                        if (!it.isFocused && isEditingQuery) {
                                            isEditingQuery = false
                                        }
                                    }
                            )
                        }
                    }
                }

                if (query.isNotEmpty()) {
                    SearchActionButton(
                        icon = Icons.Default.Clear,
                        label = "Clear",
                        palette = palette,
                        onClick = { query = "" }
                    )
                }

                SearchActionButton(
                    icon = Icons.Default.Mic,
                    label = "Voice",
                    palette = palette,
                    onClick = {
                        val speechIntent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                            putExtra(
                                RecognizerIntent.EXTRA_LANGUAGE_MODEL,
                                RecognizerIntent.LANGUAGE_MODEL_FREE_FORM
                            )
                            putExtra(RecognizerIntent.EXTRA_PROMPT, "Search apps and TV content")
                        }
                        val launched = runCatching {
                            voiceLauncher.launch(speechIntent)
                        }.isSuccess
                        if (!launched) {
                            val assistLaunched = runCatching {
                                val assistIntent = Intent(Intent.ACTION_ASSIST).apply {
                                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                }
                                context.startActivity(assistIntent)
                            }.isSuccess
                            if (!assistLaunched) {
                                voiceStatus = "Voice assistant is not available on this device"
                            }
                        }
                    }
                )
            }

            if (voiceStatus != null) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = voiceStatus.orEmpty(),
                    style = TVTypography.BodySmall.copy(
                        color = palette.accent,
                        fontSize = 13.sp
                    )
                )
            }

            Spacer(modifier = Modifier.height(22.dp))

            Text(
                text = if (query.isBlank()) "Suggested Apps" else "Apps (${results.apps.size})",
                style = TVTypography.BodyLarge.copy(
                    color = palette.primaryText,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold
                )
            )
            Spacer(modifier = Modifier.height(10.dp))

            if (results.apps.isEmpty()) {
                Text(
                    text = "No matching apps found",
                    style = TVTypography.BodySmall.copy(color = palette.secondaryText)
                )
            } else {
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    contentPadding = PaddingValues(horizontal = 4.dp, vertical = 4.dp)
                ) {
                    items(
                        items = results.apps,
                        key = { it.packageName }
                    ) { app ->
                        SearchAppResultCard(
                            app = app,
                            palette = palette,
                            onClick = { onLaunchApp(app) }
                        )
                    }
                }
            }

            if (results.programs.isNotEmpty()) {
                Spacer(modifier = Modifier.height(22.dp))
                Text(
                    text = "Channels & Programs (${results.programs.size})",
                    style = TVTypography.BodyLarge.copy(
                        color = palette.primaryText,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                )
                Spacer(modifier = Modifier.height(10.dp))
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    contentPadding = PaddingValues(horizontal = 4.dp, vertical = 4.dp)
                ) {
                    items(
                        items = results.programs,
                        key = { "${it.packageName}:${it.id}:${it.title}" }
                    ) { program ->
                        SearchProgramResultCard(
                            program = program,
                            palette = palette,
                            onClick = { onOpenProgram(program) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SearchActionButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    palette: TvOverlayPalette,
    onClick: () -> Unit,
) {
    var isFocused by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(
        targetValue = if (isFocused) 1.05f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioNoBouncy,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "SearchBtnScale"
    )
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier
            .height(54.dp)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .onFocusChanged { isFocused = it.isFocused }
            .onTvConfirm(onConfirm = onClick)
            .focusable()
            .clip(RoundedCornerShape(16.dp))
            .background(
                color = if (isFocused) palette.focusedContainer else palette.cardSurface,
                shape = RoundedCornerShape(16.dp)
            )
            .border(
                width = if (isFocused) 2.dp else 1.dp,
                color = if (isFocused) palette.focusedContainer else palette.border,
                shape = RoundedCornerShape(16.dp)
            )
            .padding(horizontal = 18.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = if (isFocused) palette.focusedContent else palette.primaryText,
            modifier = Modifier.size(18.dp)
        )
        Text(
            text = label,
            style = TVTypography.BodyLarge.copy(
                color = if (isFocused) palette.focusedContent else palette.primaryText,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold
            )
        )
    }
}

@OptIn(ExperimentalGlideComposeApi::class)
@Composable
private fun SearchAppResultCard(
    app: AppInfoModel,
    palette: TvOverlayPalette,
    onClick: () -> Unit,
) {
    var isFocused by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(
        targetValue = if (isFocused) 1.06f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioNoBouncy,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "SearchAppCardScale"
    )

    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier
            .width(210.dp)
            .height(74.dp)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .onFocusChanged { isFocused = it.isFocused }
            .onTvConfirm(onConfirm = onClick)
            .focusable()
            .clip(RoundedCornerShape(16.dp))
            .background(
                color = if (isFocused) palette.focusedContainer else palette.cardSurface,
                shape = RoundedCornerShape(16.dp)
            )
            .border(
                width = if (isFocused) 2.dp else 1.dp,
                color = if (isFocused) palette.focusedContainer else palette.border,
                shape = RoundedCornerShape(16.dp)
            )
            .padding(horizontal = 14.dp)
    ) {
        if (app.icon != null) {
            GlideImage(
                model = app.icon,
                contentDescription = app.name,
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .size(38.dp)
                    .clip(RoundedCornerShape(10.dp))
            )
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = app.name,
                style = TVTypography.BodyLarge.copy(
                    color = if (isFocused) palette.focusedContent else palette.primaryText,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = if (app.isGame) "Game" else if (app.isSideloaded) "Mobile App" else "TV App",
                style = TVTypography.BodySmall.copy(
                    color = if (isFocused) palette.focusedContent.copy(alpha = 0.72f) else palette.secondaryText,
                    fontSize = 11.sp
                )
            )
        }
    }
}

@OptIn(ExperimentalGlideComposeApi::class)
@Composable
private fun SearchProgramResultCard(
    program: TvChannelProgram,
    palette: TvOverlayPalette,
    onClick: () -> Unit,
) {
    var isFocused by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(
        targetValue = if (isFocused) 1.05f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioNoBouncy,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "SearchProgramCardScale"
    )

    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier
            .width(260.dp)
            .height(82.dp)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .onFocusChanged { isFocused = it.isFocused }
            .onTvConfirm(onConfirm = onClick)
            .focusable()
            .clip(RoundedCornerShape(16.dp))
            .background(
                color = if (isFocused) palette.focusedContainer else palette.cardSurface,
                shape = RoundedCornerShape(16.dp)
            )
            .border(
                width = if (isFocused) 2.dp else 1.dp,
                color = if (isFocused) palette.focusedContainer else palette.border,
                shape = RoundedCornerShape(16.dp)
            )
            .padding(horizontal = 12.dp)
    ) {
        if (program.posterArtUri != null) {
            GlideImage(
                model = program.posterArtUri,
                contentDescription = program.title,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(width = 80.dp, height = 54.dp)
                    .clip(RoundedCornerShape(10.dp))
            )
        } else {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(44.dp)
                    .background(palette.primaryText.copy(alpha = 0.10f), CircleShape)
            ) {
                Icon(
                    imageVector = Icons.Default.LiveTv,
                    contentDescription = null,
                    tint = if (isFocused) palette.focusedContent else palette.primaryText,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = program.title,
                style = TVTypography.BodyLarge.copy(
                    color = if (isFocused) palette.focusedContent else palette.primaryText,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = program.description ?: program.packageName,
                style = TVTypography.BodySmall.copy(
                    color = if (isFocused) palette.focusedContent.copy(alpha = 0.72f) else palette.secondaryText,
                    fontSize = 11.sp
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
