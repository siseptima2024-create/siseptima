package com.siseptima.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.HearingDisabled
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.unit.dp
import com.siseptima.app.ui.theme.Copper
import com.siseptima.app.ui.theme.ListeningGreen
import com.siseptima.app.ui.theme.MuteRed
import com.siseptima.app.ui.theme.MuteRedDim
import com.siseptima.app.ui.theme.TextPrimary

@Composable
fun CopperCircleButton(
    icon: Painter,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    size: androidx.compose.ui.unit.Dp = 120.dp
) {
    Box(
        modifier = modifier
            .size(size)
            .border(2.dp, Copper, CircleShape),
        contentAlignment = Alignment.Center
    ) {
        IconButton(onClick = onClick) {
            Icon(
                painter = icon,
                contentDescription = contentDescription,
                tint = Copper,
                modifier = Modifier.size(size * 0.4f)
            )
        }
    }
}

@Composable
fun MuteSquareButton(
    isMuted: Boolean,
    isListening: Boolean,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    size: androidx.compose.ui.unit.Dp = 120.dp
) {
    val tint = when {
        isMuted -> MuteRed
        isListening -> ListeningGreen
        else -> TextPrimary
    }
    Box(
        modifier = modifier
            .size(size)
            .background(if (isMuted) MuteRedDim.copy(alpha = 0.25f) else Color(0xFF262E38), RoundedCornerShape(28.dp)),
        contentAlignment = Alignment.Center
    ) {
        IconButton(onClick = onClick) {
            Icon(
                imageVector = Icons.Filled.HearingDisabled,
                contentDescription = contentDescription,
                tint = tint,
                modifier = Modifier.size(size * 0.42f)
            )
        }
    }
}

@Composable
fun CopperPillButton(
    icon: Painter,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(72.dp)
            .border(2.dp, Copper, RoundedCornerShape(50)),
        contentAlignment = Alignment.Center
    ) {
        IconButton(onClick = onClick) {
            Icon(
                painter = icon,
                contentDescription = contentDescription,
                tint = Copper,
                modifier = Modifier.size(30.dp)
            )
        }
    }
}
