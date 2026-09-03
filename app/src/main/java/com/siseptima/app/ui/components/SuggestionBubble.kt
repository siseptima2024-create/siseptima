package com.siseptima.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.siseptima.app.ui.theme.BubbleBorder
import com.siseptima.app.ui.theme.BubbleBottom
import com.siseptima.app.ui.theme.BubbleTextStyle
import com.siseptima.app.ui.theme.BubbleTop
import com.siseptima.app.ui.theme.ListeningGreen
import com.siseptima.app.ui.theme.ProgressFillEnd
import com.siseptima.app.ui.theme.ProgressFillStart
import com.siseptima.app.ui.theme.ProgressTrack

@Composable
fun SuggestionBubble(
    text: String,
    progress: Float,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    isSpeaking: Boolean = false
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(28.dp))
            .background(Brush.verticalGradient(listOf(BubbleTop, BubbleBottom)))
            .border(1.dp, if (isSpeaking) ListeningGreen else BubbleBorder, RoundedCornerShape(28.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 22.dp, vertical = 20.dp)
    ) {
        Text(
            text = "“$text”",
            style = BubbleTextStyle,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )
        Box(
            modifier = Modifier
                .padding(top = 16.dp)
                .fillMaxWidth()
                .height(6.dp)
                .clip(RoundedCornerShape(50))
                .background(ProgressTrack)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(fraction = progress.coerceIn(0f, 1f))
                    .height(6.dp)
                    .clip(RoundedCornerShape(50))
                    .background(Brush.horizontalGradient(listOf(ProgressFillStart, ProgressFillEnd)))
            )
        }
    }
}
