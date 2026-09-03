package com.siseptima.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.siseptima.app.R
import com.siseptima.app.data.SecureStore
import com.siseptima.app.ui.theme.Background
import com.siseptima.app.ui.theme.Copper
import com.siseptima.app.ui.theme.TextMuted
import com.siseptima.app.ui.theme.TextPrimary

@Composable
fun SettingsScreen(secureStore: SecureStore, onBack: () -> Unit) {
    var apiKey by remember { mutableStateOf(secureStore.apiKey) }
    var profile by remember { mutableStateOf(secureStore.userProfile) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Background)
            .verticalScroll(rememberScrollState())
            .padding(20.dp)
    ) {
        Row {
            IconButton(onClick = onBack) {
                Icon(imageVector = Icons.Filled.ArrowBack, contentDescription = stringResource(R.string.cd_back), tint = TextPrimary)
            }
        }

        Text(
            text = stringResource(R.string.settings_title),
            color = TextPrimary,
            style = androidx.compose.material3.MaterialTheme.typography.headlineSmall
        )

        Spacer(modifier = Modifier.height(24.dp))

        Text(text = stringResource(R.string.settings_api_key_label), color = TextMuted)
        Spacer(modifier = Modifier.height(8.dp))
        OutlinedTextField(
            value = apiKey,
            onValueChange = { apiKey = it },
            placeholder = { Text(stringResource(R.string.settings_api_key_hint)) },
            singleLine = true,
            visualTransformation = PasswordVisualTransformation(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
            colors = fieldColors(),
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(24.dp))

        Text(text = stringResource(R.string.settings_profile_label), color = TextMuted)
        Spacer(modifier = Modifier.height(8.dp))
        OutlinedTextField(
            value = profile,
            onValueChange = { profile = it },
            placeholder = { Text(stringResource(R.string.settings_profile_hint)) },
            minLines = 5,
            colors = fieldColors(),
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(32.dp))

        Button(
            onClick = {
                secureStore.apiKey = apiKey.trim()
                secureStore.userProfile = profile.trim()
                onBack()
            },
            colors = ButtonDefaults.buttonColors(containerColor = Copper),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(stringResource(R.string.settings_save))
        }
    }
}

@Composable
private fun fieldColors() = OutlinedTextFieldDefaults.colors(
    focusedTextColor = TextPrimary,
    unfocusedTextColor = TextPrimary,
    focusedBorderColor = Copper,
    unfocusedBorderColor = TextMuted,
    cursorColor = Copper
)
