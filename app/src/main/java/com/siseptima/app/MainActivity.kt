package com.siseptima.app

import android.Manifest
import android.content.pm.PackageManager
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.core.content.ContextCompat
import com.siseptima.app.ui.screens.MainScreen
import com.siseptima.app.ui.screens.SettingsScreen
import com.siseptima.app.ui.theme.SiseptimaTheme

class MainActivity : ComponentActivity() {

    private val viewModel: MainViewModel by viewModels()

    private val requestMicPermission = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) viewModel.onMicPermissionGranted()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            SiseptimaTheme {
                var showSettings by remember { mutableStateOf(false) }
                val state by viewModel.uiState.collectAsState()

                if (showSettings) {
                    SettingsScreen(
                        secureStore = (application as SiseptimaApplication).secureStore,
                        onBack = {
                            showSettings = false
                            viewModel.refreshHasApiKey()
                        }
                    )
                } else {
                    MainScreen(
                        state = state,
                        onLoopClick = viewModel::regenerateSuggestions,
                        onMuteClick = viewModel::toggleMute,
                        onSuggestionClick = viewModel::speakSuggestion,
                        onKeyboardClick = viewModel::enterKeyboardMode,
                        onBackClick = viewModel::exitKeyboardMode,
                        onTypedTextChange = viewModel::onTypedTextChange,
                        onSendTyped = viewModel::speakTypedText,
                        onOpenSettings = { showSettings = true },
                        onDismissError = viewModel::dismissError
                    )
                }
            }
        }

        ensureMicPermission()
    }

    private fun ensureMicPermission() {
        val granted = ContextCompat.checkSelfPermission(
            this,
            Manifest.permission.RECORD_AUDIO
        ) == PackageManager.PERMISSION_GRANTED

        if (granted) {
            viewModel.onMicPermissionGranted()
        } else {
            requestMicPermission.launch(Manifest.permission.RECORD_AUDIO)
        }
    }
}
