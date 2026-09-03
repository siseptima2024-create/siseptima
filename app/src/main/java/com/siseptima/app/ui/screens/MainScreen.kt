package com.siseptima.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.siseptima.app.MainUiState
import com.siseptima.app.R
import com.siseptima.app.ui.components.CopperCircleButton
import com.siseptima.app.ui.components.CopperPillButton
import com.siseptima.app.ui.components.MuteSquareButton
import com.siseptima.app.ui.components.SuggestionBubble
import com.siseptima.app.ui.theme.Background
import com.siseptima.app.ui.theme.BackgroundGradientEnd
import com.siseptima.app.ui.theme.TextMuted
import com.siseptima.app.ui.theme.TextPrimary
import com.siseptima.app.ui.theme.TextSecondary

@Composable
fun MainScreen(
    state: MainUiState,
    onLoopClick: () -> Unit,
    onMuteClick: () -> Unit,
    onSuggestionClick: (Int) -> Unit,
    onKeyboardClick: () -> Unit,
    onBackClick: () -> Unit,
    onTypedTextChange: (String) -> Unit,
    onSendTyped: () -> Unit,
    onOpenSettings: () -> Unit,
    onDismissError: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(Background, BackgroundGradientEnd)))
    ) {
        if (state.showKeyboardMode) {
            KeyboardModeContent(
                state = state,
                onBackClick = onBackClick,
                onTypedTextChange = onTypedTextChange,
                onSendTyped = onSendTyped
            )
        } else {
            ListeningModeContent(
                state = state,
                onLoopClick = onLoopClick,
                onMuteClick = onMuteClick,
                onSuggestionClick = onSuggestionClick,
                onKeyboardClick = onKeyboardClick
            )
        }

        IconButton(
            onClick = onOpenSettings,
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(12.dp)
        ) {
            Icon(
                imageVector = Icons.Filled.Settings,
                contentDescription = stringResource(R.string.cd_settings),
                tint = TextMuted
            )
        }

        state.errorMessage?.let { message ->
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(16.dp)
                    .background(Background, RoundedCornerShape(16.dp))
                    .border(1.dp, TextMuted, RoundedCornerShape(16.dp))
                    .clickable(onClick = onDismissError)
                    .padding(horizontal = 16.dp, vertical = 10.dp)
            ) {
                Text(text = message, color = TextSecondary, fontSize = 13.sp)
            }
        }
    }
}

@Composable
private fun ListeningModeContent(
    state: MainUiState,
    onLoopClick: () -> Unit,
    onMuteClick: () -> Unit,
    onSuggestionClick: (Int) -> Unit,
    onKeyboardClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxSize()
            .padding(top = 64.dp, start = 24.dp, end = 24.dp, bottom = 24.dp)
    ) {
        Column(modifier = Modifier.weight(1f)) {
            if (state.suggestions.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = when {
                            !state.hasApiKey -> stringResource(R.string.settings_missing_key)
                            state.isLoadingSuggestions -> stringResource(R.string.listening_placeholder)
                            else -> stringResource(R.string.no_suggestions_yet)
                        },
                        color = TextSecondary,
                        fontSize = 14.sp
                    )
                }
            } else {
                state.suggestions.forEachIndexed { index, suggestion ->
                    SuggestionBubble(
                        text = suggestion.option.text,
                        progress = suggestion.progress,
                        onClick = { onSuggestionClick(index) },
                        isSpeaking = suggestion.isSpeaking
                    )
                    if (index != state.suggestions.lastIndex) {
                        Spacer(modifier = Modifier.height(20.dp))
                    }
                }
            }

            Spacer(modifier = Modifier.weight(1f))

            CopperPillButton(
                icon = painterResource(R.drawable.ic_keyboard),
                contentDescription = stringResource(R.string.cd_keyboard),
                onClick = onKeyboardClick
            )
        }

        Spacer(modifier = Modifier.width(24.dp))

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            CopperCircleButton(
                icon = painterResource(R.drawable.ic_loop),
                contentDescription = stringResource(R.string.cd_loop),
                onClick = onLoopClick
            )
            MuteSquareButton(
                isMuted = state.isMuted,
                isListening = state.isListening,
                contentDescription = stringResource(
                    if (state.isMuted) R.string.cd_unmute else R.string.cd_mute
                ),
                onClick = onMuteClick
            )
        }
    }
}

@Composable
private fun KeyboardModeContent(
    state: MainUiState,
    onBackClick: () -> Unit,
    onTypedTextChange: (String) -> Unit,
    onSendTyped: () -> Unit
) {
    val focusRequester = remember { FocusRequester() }
    val keyboardController = LocalSoftwareKeyboardController.current

    LaunchedEffect(Unit) {
        focusRequester.requestFocus()
        keyboardController?.show()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(top = 64.dp, start = 24.dp, end = 24.dp, bottom = 16.dp)
    ) {
        Row(verticalAlignment = Alignment.Top) {
            SuggestionBubble(
                text = state.typedText.ifBlank { state.heardText.ifBlank { " " } },
                progress = 0f,
                onClick = {},
                modifier = Modifier.weight(1f)
            )
            Spacer(modifier = Modifier.width(16.dp))
            Box(
                modifier = Modifier
                    .size(width = 150.dp, height = 108.dp)
                    .border(2.dp, com.siseptima.app.ui.theme.Copper, RoundedCornerShape(50)),
                contentAlignment = Alignment.Center
            ) {
                IconButton(onClick = onBackClick) {
                    Icon(
                        painter = painterResource(R.drawable.ic_back),
                        contentDescription = stringResource(R.string.cd_back),
                        tint = com.siseptima.app.ui.theme.Copper,
                        modifier = Modifier.size(40.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.weight(1f))

        BasicTextField(
            value = state.typedText,
            onValueChange = onTypedTextChange,
            textStyle = TextStyle(color = TextPrimary, fontSize = 16.sp),
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
            keyboardActions = KeyboardActions(onSend = { onSendTyped() }),
            modifier = Modifier
                .fillMaxWidth()
                .focusRequester(focusRequester)
                .background(com.siseptima.app.ui.theme.BubbleTop, RoundedCornerShape(16.dp))
                .padding(16.dp),
            decorationBox = { innerTextField ->
                if (state.typedText.isEmpty()) {
                    Text(
                        text = stringResource(R.string.typed_input_placeholder),
                        color = TextMuted,
                        fontSize = 16.sp
                    )
                }
                innerTextField()
            }
        )
    }
}
