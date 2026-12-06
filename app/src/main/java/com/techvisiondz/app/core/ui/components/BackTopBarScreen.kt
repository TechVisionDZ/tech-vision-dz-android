package com.techvisiondz.app.core.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.techvisiondz.app.R
import com.techvisiondz.app.core.ui.harmony.HarmonyAmbientBackground
import com.techvisiondz.app.core.ui.harmony.HarmonyIcon
import com.techvisiondz.app.core.ui.harmony.HarmonyIconButton
import com.techvisiondz.app.core.ui.harmony.HarmonyScaffold
import com.techvisiondz.app.core.ui.harmony.HarmonySurface
import com.techvisiondz.app.core.ui.harmony.HarmonyTheme
import com.techvisiondz.app.core.ui.harmony.HarmonyTopBar
import com.techvisiondz.app.core.ui.harmony.HarmonyTokens

/**
 * Page frame used by every secondary screen.
 *
 * The top bar floats on the ambient backdrop without a divider: the back arrow
 * sits in a small glass circle and the title carries the hierarchy. [snackbarHost]
 * lets screens surface transient messages without nesting a second frame.
 */
@Composable
fun BackTopBarScreen(
    title: String,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    snackbarHost: @Composable () -> Unit = {},
    content: @Composable (PaddingValues) -> Unit,
) {
    HarmonyScaffold(
        modifier = modifier,
        topBar = {
            Column {
                Box(modifier = Modifier.fillMaxWidth()) {
                    HarmonyAmbientBackground(modifier = Modifier.fillMaxSize())
                    HarmonyTopBar(
                        title = title,
                        navigationIcon = {
                            HarmonySurface(
                                onClick = onBack,
                                shape = HarmonyTheme.shapes.full,
                                color = HarmonyTheme.colors.glassFill,
                                border = androidx.compose.foundation.BorderStroke(
                                    1.dp,
                                    HarmonyTheme.colors.glassStroke,
                                ),
                                elevation = HarmonyTokens.Elevation.None,
                                modifier = Modifier.size(HarmonyTokens.Size.TouchTarget - 4.dp),
                            ) {
                                Box(
                                    modifier = Modifier.fillMaxSize(),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    HarmonyIcon(
                                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                        contentDescription = stringResource(R.string.back),
                                        tint = HarmonyTheme.colors.onSurface,
                                        modifier = Modifier.size(19.dp),
                                    )
                                }
                            }
                        },
                    )
                }
            }
        },
        snackbarHost = {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.BottomCenter) {
                snackbarHost()
            }
        },
    ) { innerPadding ->
        content(innerPadding)
    }
}
