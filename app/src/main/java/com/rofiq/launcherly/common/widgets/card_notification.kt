package com.rofiq.launcherly.common.widgets

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import com.rofiq.launcherly.common.color.TVColors
import com.rofiq.launcherly.common.text_style.TVTypography
import kotlinx.coroutines.delay

@Composable
fun CardNotification(
    message: String,
    icon: ImageVector,
    durationMillis: Long = 3000,
    eventId: Long = 0L,
    iconContentDescription: String? = null,
    modifier: Modifier = Modifier,
) {
    var visible by remember(message, eventId) { mutableStateOf(true) }

    LaunchedEffect(message, eventId) {
        visible = true
        delay(durationMillis)
        visible = false
    }

    AnimatedVisibility(visible = visible, modifier = modifier) {
        Card(
            colors = CardDefaults.cardColors(containerColor = TVColors.Surface),
            modifier = Modifier
                .widthIn(min = 240.dp, max = 380.dp)
                .heightIn(min = 64.dp)
                .border(
                    width = 1.dp,
                    color = Color.White.copy(alpha = 0.16f),
                    shape = RoundedCornerShape(14.dp)
                ),
            shape = RoundedCornerShape(14.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Start
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = iconContentDescription,
                    tint = TVColors.OnSurface,
                    modifier = Modifier.size(24.dp)
                )

                Spacer(Modifier.width(12.dp))

                Text(
                    text = message,
                    style = TVTypography.BodyRegular,
                    color = TVColors.OnSurface,
                    maxLines = 3,
                )
            }
        }
    }
}