package com.example.launcher.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.example.R

/**
 * Barrita inferior blanca (Home Bar) estilo iPadOS / iPhone en la parte inferior central.
 * Al tocarla regresa suavemente al escritorio principal.
 */
@Composable
fun HomeIndicatorBar(
    onHomeClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val cd = stringResource(R.string.cd_home_bar)
    val interactionSource = remember { MutableInteractionSource() }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(26.dp)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                role = Role.Button,
                onClick = onHomeClick,
            )
            .semantics { contentDescription = cd }
            .testTag("home_indicator_bar"),
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier = Modifier
                .padding(bottom = 2.dp)
                .width(142.dp)
                .height(5.dp)
                .shadow(elevation = 4.dp, shape = CircleShape)
                .clip(CircleShape)
                .background(Color.White.copy(alpha = 0.92f))
        )
    }
}
