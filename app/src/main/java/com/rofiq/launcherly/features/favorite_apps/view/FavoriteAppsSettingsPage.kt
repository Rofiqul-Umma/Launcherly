package com.rofiq.launcherly.features.favorite_apps.view

import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.StarBorder
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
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
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.bumptech.glide.integration.compose.ExperimentalGlideComposeApi
import com.bumptech.glide.integration.compose.GlideImage
import com.rofiq.launcherly.common.color.TVColors
import com.rofiq.launcherly.common.input.onTvConfirm
import com.rofiq.launcherly.common.input.requestFocusSafely
import com.rofiq.launcherly.common.text_style.TVTypography
import com.rofiq.launcherly.common.widgets.FocusTileProgressIndicator
import com.rofiq.launcherly.features.favorite_apps.view_model.AllAppsErrorState
import com.rofiq.launcherly.features.favorite_apps.view_model.AllAppsLoadedState
import com.rofiq.launcherly.features.favorite_apps.view_model.FavoriteAppsLoadedState
import com.rofiq.launcherly.features.favorite_apps.view_model.FavoriteAppsViewModel
import com.rofiq.launcherly.features.guided_settings.view.GuidedStepLayout
import com.rofiq.launcherly.features.home.model.AppInfoModel

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun FavoriteAppsSettingsPage(
    navController: NavController,
    favoriteAppsVM: FavoriteAppsViewModel = hiltViewModel()
) {
    val favoriteAppsState by favoriteAppsVM.favoriteAppsState.collectAsState()
    val allAppsState by favoriteAppsVM.allAppsState.collectAsState()

    LaunchedEffect(Unit) {
        favoriteAppsVM.fetchFavoriteApps()
        favoriteAppsVM.fetchAllApps()
    }

    GuidedStepLayout(
        title = "Favorite Apps",
        description = "Select apps to display on home screen"
    ) {
        when (val state = allAppsState) {
            is AllAppsLoadedState -> {
                val apps = state.apps
                if (apps.isEmpty()) {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "No apps found",
                            style = TVTypography.BodyLarge.copy(color = TVColors.OnSurface),
                            textAlign = TextAlign.Center
                        )
                    }
                } else {
                    val favoritePackages =
                        if (favoriteAppsState is FavoriteAppsLoadedState) {
                            (favoriteAppsState as FavoriteAppsLoadedState).apps
                                .map { it.packageName }
                                .toSet()
                        } else {
                            emptySet()
                        }

                    FavoriteAppsList(
                        apps = apps,
                        favoritePackages = favoritePackages,
                        onToggleFavorite = { packageName ->
                            val appToAdd = apps.find { it.packageName == packageName }
                            if (appToAdd != null) {
                                if (packageName in favoritePackages) {
                                    favoriteAppsVM.removeFavoriteApp(packageName)
                                } else {
                                    favoriteAppsVM.addFavoriteApp(appToAdd)
                                }
                            }
                        }
                    )
                }
            }

            is AllAppsErrorState -> {
                Text(
                    text = state.message,
                    style = TVTypography.BodyLarge.copy(color = TVColors.OnSurface),
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            else -> {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    FocusTileProgressIndicator(color = TVColors.OnSurface, size = 35.dp)
                }
            }
        }
    }
}

@Composable
fun FavoriteAppsList(
    apps: List<AppInfoModel>,
    favoritePackages: Set<String>,
    onToggleFavorite: (String) -> Unit
) {
    val firstItemFocusRequester = remember { FocusRequester() }
    var hasRequestedInitialFocus by remember { mutableStateOf(false) }
    var isFirstItemFocused by remember { mutableStateOf(false) }

    LaunchedEffect(apps.size) {
        if (apps.isNotEmpty() && !hasRequestedInitialFocus) {
            requestFocusSafely(
                focusRequester = firstItemFocusRequester,
                isAlreadyFocused = { isFirstItemFocused }
            )
            if (isFirstItemFocused) {
                hasRequestedInitialFocus = true
            }
        }
    }

    LazyColumn(
        verticalArrangement = Arrangement.spacedBy(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.fillMaxWidth()
    ) {
        itemsIndexed(
            items = apps,
            key = { _, app -> app.packageName }
        ) { index, app ->
            val isFavorite = app.packageName in favoritePackages

            FavoriteAppItem(
                app = app,
                isFavorite = isFavorite,
                focusRequester = if (index == 0) firstItemFocusRequester else null,
                onFirstFocusChanged = if (index == 0) { focused -> isFirstItemFocused = focused } else null,
                onToggleFavorite = { onToggleFavorite(app.packageName) }
            )
        }
    }
}

@OptIn(ExperimentalGlideComposeApi::class)
@Composable
fun FavoriteAppItem(
    app: AppInfoModel,
    isFavorite: Boolean,
    focusRequester: FocusRequester? = null,
    onFirstFocusChanged: ((Boolean) -> Unit)? = null,
    onToggleFavorite: () -> Unit,
) {
    var isFocused by remember { mutableStateOf(false) }

    Card(
        modifier = Modifier
            .fillMaxWidth(0.8f)
            .height(80.dp)
            .then(if (focusRequester != null) Modifier.focusRequester(focusRequester) else Modifier)
            .onFocusChanged {
                isFocused = it.isFocused
                onFirstFocusChanged?.invoke(it.isFocused)
            }
            .onTvConfirm(onConfirm = onToggleFavorite)
            .focusable(),
        colors = CardDefaults.cardColors(
            containerColor = if (isFocused)
                TVColors.OnSurfaceSecondary.copy(alpha = 0.3f)
            else
                TVColors.Surface.copy(alpha = 0.6f)
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        shape = RoundedCornerShape(12.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .weight(1f)
                    .padding(end = 12.dp)
            ) {
                GlideImage(
                    model = app.icon,
                    contentDescription = app.name,
                    modifier = Modifier.size(40.dp)
                ) { requestBuilder ->
                    requestBuilder.override(80, 80)
                }

                Spacer(modifier = Modifier.width(16.dp))

                Text(
                    text = app.name,
                    style = TVTypography.BodyLarge.copy(color = TVColors.OnSurface),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Icon(
                imageVector = if (isFavorite) Icons.Default.Star else Icons.Default.StarBorder,
                contentDescription = if (isFavorite) "Remove from favorites" else "Add to favorites",
                tint = if (isFavorite) TVColors.OnSurface else TVColors.OnSurfaceVariant,
                modifier = Modifier.size(24.dp)
            )
        }
    }
}
