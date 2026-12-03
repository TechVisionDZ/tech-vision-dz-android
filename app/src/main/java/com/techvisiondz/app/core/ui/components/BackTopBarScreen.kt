package com.techvisiondz.app.core.ui.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.techvisiondz.app.R
import com.techvisiondz.app.core.ui.fluent2.FluentDivider
import com.techvisiondz.app.core.ui.fluent2.FluentIcon
import com.techvisiondz.app.core.ui.fluent2.FluentIconButton
import com.techvisiondz.app.core.ui.fluent2.FluentScaffold
import com.techvisiondz.app.core.ui.fluent2.FluentTheme
import com.techvisiondz.app.core.ui.fluent2.FluentTopBar

/**
 * Fluent 2 page frame with a back-navigation top bar.
 *
 * Uses [FluentScaffold] for the status-bar / navigation-bar insets, a flat
 * [FluentTopBar] with a hairline [FluentDivider] underneath (the Fluent
 * "command bar" pattern) and a back chevron rendered as a [FluentIconButton].
 * Used by the discovery sections (categories / authors / tags and their article
 * lists), search, account and every settings sub-page so all secondary screens
 * share the same chrome. [snackbarHost] lets screens surface transient messages
 * without nesting a second frame.
 */
@Composable
fun BackTopBarScreen(
    title: String,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    snackbarHost: @Composable () -> Unit = {},
    content: @Composable (PaddingValues) -> Unit,
) {
    FluentScaffold(
        modifier = modifier,
        topBar = {
            Column {
                FluentTopBar(
                    title = title,
                    navigationIcon = {
                        FluentIconButton(onClick = onBack) {
                            FluentIcon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = stringResource(R.string.back),
                                tint = FluentTheme.colors.primary,
                                modifier = Modifier.size(20.dp),
                            )
                        }
                    },
                )
                FluentDivider()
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

