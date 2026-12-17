package com.rofiq.launcherly.features.app_management.view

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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Visibility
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
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.bumptech.glide.integration.compose.ExperimentalGlideComposeApi
import com.bumptech.glide.integration.compose.GlideImage
import com.rofiq.launcherly.common.color.TVColors
import com.rofiq.launcherly.common.input.onTvConfirm
import com.rofiq.launcherly.common.input.requestFocusSafely
import com.rofiq.launcherly.common.text_style.TVTypography
import com.rofiq.launcherly.common.widgets.TvSettingsScreenShell
import com.rofiq.launcherly.common.widgets.TvSettingsToggleBadge
import com.rofiq.launcherly.features.home.model.AppInfoModel
import com.rofiq.launcherly.features.home.view_model.HomeViewModel
import com.rofiq.launcherly.features.home_layout.view_model.HomeWidgetSettingsViewModel

@Composable
fun HiddenAppsSettingsPage(
    @Suppress("UNUSED_PARAMETER") navController: NavController,
    homeVM: HomeViewModel = hiltViewModel(),
    homeWidgetSettingsVM: HomeWidgetSettingsViewModel = hiltViewModel(),
) {
    val hiddenApps by homeVM.hiddenApps.collectAsState()
    val widgetSettings by homeWidgetSettingsVM.settings.collectAsState()
    val firstFocusRequester = remember { FocusRequester() }
    var firstFocused by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        homeVM.refreshApps()
    }

    LaunchedEffect(hiddenApps.size) {
        if (hiddenApps.isNotEmpty()) {
            requestFocusSafely(
                focusRequester = firstFocusRequester,
                isAlreadyFocused = { firstFocused }
            )
        }
    }

    TvSettingsScreenShell(
        title = "Hidden Apps",
        subtitle = "Restore apps hidden from your Home dock and All Apps drawer",
        launcherTheme = widgetSettings.launcherTheme
    ) {
        if (hiddenApps.isEmpty()) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier.fillMaxSize()
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        imageVector = Icons.Default.Visibility,
                        contentDescription = null,
                        tint = TVColors.OnSurfaceVariant,
                        modifier = Modifier.size(38.dp)
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "No apps are currently hidden",
                        style = TVTypography.BodyLarge.copy(color = TVColors.OnSurface)
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Long-press OK or press Menu on any app tile to hide it.",
                        style = TVTypography.BodySmall.copy(color = TVColors.OnSurfaceVariant)
                    )
                }
            }
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = PaddingValues(vertical = 8.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                itemsIndexed(
                    items = hiddenApps,
                    key = { _, app -> app.packageName }
                ) { index, app ->
                    HiddenAppRow(
                        app = app,
                        focusRequester = if (index == 0) firstFocusRequester else null,
                        onFocusChanged = { focused ->
                            if (index == 0) firstFocused = focused
                        },
                        onUnhide = { homeVM.unhideApp(app.packageName) }
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalGlideComposeApi::class)
@Composable
private fun HiddenAppRow(
    app: AppInfoModel,
    focusRequester: FocusRequester?,
    onFocusChanged: (Boolean) -> Unit,
    onUnhide: () -> Unit,
) {
    var isFocused by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(
        targetValue = if (isFocused) 1.02f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioNoBouncy,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "HiddenAppRowScale"
    )

    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
        modifier = Modifier
            .fillMaxWidth()
            .height(68.dp)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .then(if (focusRequester != null) Modifier.focusRequester(focusRequester) else Modifier)
            .onFocusChanged {
                isFocused = it.isFocused
                onFocusChanged(it.isFocused)
            }
            .onTvConfirm(onConfirm = onUnhide)
            .focusable()
            .clip(RoundedCornerShape(16.dp))
            .background(
                color = if (isFocused) Color(0xFFF4F6FA) else TVColors.Surface.copy(alpha = 0.80f),
                shape = RoundedCornerShape(16.dp)
            )
            .border(
                width = if (isFocused) 2.dp else 1.dp,
                color = if (isFocused) Color.White else Color.White.copy(alpha = 0.12f),
                shape = RoundedCornerShape(16.dp)
            )
            .padding(horizontal = 18.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.weight(1f)
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.10f))
            ) {
                if (app.icon != null) {
                    GlideImage(
                        model = app.icon,
                        contentDescription = app.name,
                        contentScale = ContentScale.Fit,
                        modifier = Modifier.size(30.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.width(14.dp))
            Column {
                Text(
                    text = app.name,
                    style = TVTypography.BodyLarge.copy(
                        color = if (isFocused) Color(0xFF0E1117) else TVColors.OnSurface,
                        fontWeight = FontWeight.Medium
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = app.packageName,
                    style = TVTypography.BodySmall.copy(
                        color = if (isFocused) Color(0xFF474E5A) else TVColors.OnSurfaceVariant,
                        fontSize = 12.sp
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        TvSettingsToggleBadge(
            text = "Unhide",
            isActive = true,
            isOnLightSurface = isFocused
        )
    }
}
