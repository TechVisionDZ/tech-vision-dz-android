package com.techvisiondz.app.feature.auth

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.techvisiondz.app.core.ui.components.LoadingState
import com.techvisiondz.app.core.ui.harmony.HarmonyTheme

/**
 * Full-screen branded loading state shown while the persisted session is being
 * restored. The app can't decide between the auth flow and the main app until
 * [com.techvisiondz.app.core.data.AuthState] leaves [com.techvisiondz.app.core.data.AuthState.Loading].
 */
@Composable
fun AuthLoadingScreen() {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(HarmonyTheme.colors.background),
    ) {
        LoadingState(modifier = Modifier.fillMaxSize())
    }
}
