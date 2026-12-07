package com.rotato.app.ui.screens

import androidx.compose.foundation.background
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Autorenew
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.rotato.app.ui.components.RotatoButton
import com.rotato.app.ui.components.RotatoCard
import com.rotato.app.ui.components.RotatoOutlinedButton
import com.rotato.app.ui.theme.RotatoRadii
import com.rotato.app.ui.theme.RotatoSpacing
import com.rotato.app.ui.theme.RotatoTheme
import com.rotato.app.ui.theme.ThemeMode

/**
 * Fresh Meadow onboarding & authentication screen.
 * Preserves Email/Password, Guest sign-in, and one-tap Interactive Demo entry.
 */
@Composable
fun AuthScreen(
    isBusy: Boolean,
    hasRealFirebaseConfig: Boolean,
    onSignIn: (String, String) -> Unit,
    onSignUp: (String, String, String) -> Unit,
    onGuestSignIn: (String) -> Unit,
    onLaunchDemo: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var isSignUp by remember { mutableStateOf(false) }
    var displayName by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = RotatoSpacing.ScreenHorizontal, vertical = 28.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier
                .size(72.dp)
                .clip(RotatoRadii.Pill)
                .background(RotatoTheme.colors.mintContainer),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.Autorenew,
                contentDescription = "Rotato emblem",
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(38.dp)
            )
        }

        Spacer(Modifier.height(14.dp))
        Text(
            text = "Rotato",
            style = MaterialTheme.typography.headlineLarge,
            color = MaterialTheme.colorScheme.onBackground
        )
        Text(
            text = "Calm, fair household chore rotation with transparent weighted draws.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(top = 6.dp, bottom = 22.dp)
        )

        if (!hasRealFirebaseConfig) {
            RotatoCard(
                containerColor = RotatoTheme.colors.mintContainer,
                shape = RotatoRadii.Card,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp)
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "Interactive demo ready",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "Explore fair shuffling, recurrence, insights, and light/dark themes offline — no Firebase setup needed.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    RotatoButton(
                        text = "Launch interactive demo",
                        icon = Icons.Default.PlayArrow,
                        enabled = !isBusy,
                        onClick = { onLaunchDemo(displayName.ifBlank { "Alex Rivera" }) },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }

        RotatoCard(
            containerColor = MaterialTheme.colorScheme.surface,
            shape = RotatoRadii.Card,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = if (isSignUp) "Create account" else "Sign in",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )

                if (isSignUp) {
                    OutlinedTextField(
                        value = displayName,
                        onValueChange = { displayName = it },
                        label = { Text("Display name") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it },
                    label = { Text("Email") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = password,
                    onValueChange = { password = it },
                    label = { Text("Password") },
                    visualTransformation = PasswordVisualTransformation(),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                if (isBusy) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center
                    ) {
                        CircularProgressIndicator(modifier = Modifier.size(24.dp), strokeWidth = 2.5.dp)
                    }
                } else {
                    RotatoButton(
                        text = if (isSignUp) "Create account" else "Sign in",
                        enabled = email.isNotBlank() && password.length >= 6,
                        onClick = {
                            if (isSignUp) onSignUp(displayName, email, password)
                            else onSignIn(email, password)
                        },
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(onClick = { isSignUp = !isSignUp }) {
                        Text(if (isSignUp) "Have an account? Sign in" else "New here? Sign up")
                    }
                    RotatoOutlinedButton(
                        text = "Guest",
                        enabled = !isBusy,
                        onClick = { onGuestSignIn(displayName.ifBlank { "Guest" }) }
                    )
                }
            }
        }

        if (hasRealFirebaseConfig) {
            Spacer(Modifier.height(16.dp))
            RotatoOutlinedButton(
                text = "Preview offline demo mode",
                onClick = { onLaunchDemo("Alex Rivera") },
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Preview(showBackground = true, name = "Auth Light")
@Composable
private fun AuthLightPreview() {
    RotatoTheme(themeMode = ThemeMode.LIGHT) {
        AuthScreen(
            isBusy = false,
            hasRealFirebaseConfig = false,
            onSignIn = { _, _ -> },
            onSignUp = { _, _, _ -> },
            onGuestSignIn = {},
            onLaunchDemo = {}
        )
    }
}

@Preview(showBackground = true, name = "Auth Dark")
@Composable
private fun AuthDarkPreview() {
    RotatoTheme(themeMode = ThemeMode.DARK) {
        AuthScreen(
            isBusy = false,
            hasRealFirebaseConfig = false,
            onSignIn = { _, _ -> },
            onSignUp = { _, _, _ -> },
            onGuestSignIn = {},
            onLaunchDemo = {}
        )
    }
}
