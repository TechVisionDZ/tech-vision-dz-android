package com.techvisiondz.app.feature.auth

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.techvisiondz.app.R
import com.techvisiondz.app.core.ui.components.BrandMark
import com.techvisiondz.app.core.ui.fluent2.FluentButton
import com.techvisiondz.app.core.ui.fluent2.FluentProgressIndicator
import com.techvisiondz.app.core.ui.fluent2.FluentSurface
import com.techvisiondz.app.core.ui.fluent2.FluentTextField
import com.techvisiondz.app.core.ui.fluent2.FluentTheme
import com.techvisiondz.app.core.ui.fluent2.FluentTokens

// Same deep-navy label used by the brand gradient CTAs so WCAG contrast is kept.
private val BrandOnGradient = Color(0xFF06121F)

/**
 * Shared authentication screen chrome for the TECH VISION DZ identity: a
 * scrollable, RTL-friendly column with the brand mark, an editorial title and
 * subtitle, then the screen's own fields and actions.
 */
@Composable
fun AuthScreen(
    title: String,
    subtitle: String,
    content: @Composable ColumnScope.() -> Unit,
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(FluentTheme.colors.background),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = FluentTokens.Spacing.LG)
                .padding(vertical = FluentTokens.Spacing.XL),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(FluentTokens.Spacing.MD),
        ) {
            BrandMark(size = 44.dp, contentDescription = stringResource(R.string.app_name))
            Spacer(modifier = Modifier.height(4.dp))
            BasicText(
                text = title,
                style = FluentTheme.typography.displaySmall.copy(
                    fontWeight = FontWeight.Bold,
                    color = FluentTheme.colors.onBackground,
                    textAlign = TextAlign.Center,
                ),
            )
            BasicText(
                text = subtitle,
                style = FluentTheme.typography.bodyMedium.copy(
                    color = FluentTheme.colors.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                ),
            )
            Spacer(modifier = Modifier.height(FluentTokens.Spacing.SM))
            content()
        }
    }
}

/**
 * Branded form input used across the authentication screens. Field-level
 * validation is rendered as supporting text with the error container styling.
 */
@Composable
fun AuthField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    errorMessage: FieldError? = null,
    keyboardType: KeyboardType = KeyboardType.Text,
    imeAction: ImeAction = ImeAction.Next,
    onImeAction: (() -> Unit)? = null,
    isPassword: Boolean = false,
) {
    Column(modifier = modifier.fillMaxWidth()) {
        FluentTextField(
            value = value,
            onValueChange = onValueChange,
            label = label,
            isPassword = isPassword,
            keyboardOptions = KeyboardOptions(
                keyboardType = keyboardType,
                imeAction = imeAction,
            ),
            keyboardActions = KeyboardActions(
                onAny = { onImeAction?.invoke() },
            ),
            modifier = Modifier.fillMaxWidth(),
        )
        errorMessage?.let { error ->
            Spacer(modifier = Modifier.height(4.dp))
            BasicText(
                text = stringResource(error.messageRes),
                style = FluentTheme.typography.bodySmall.copy(color = FluentTheme.colors.error),
                modifier = Modifier.padding(start = FluentTokens.Spacing.SM),
            )
        }
    }
}

/**
 * The primary gradient CTA for authentication forms. While [isLoading] the
 * button disables itself and swaps its label for the brand-toned spinner.
 */
@Composable
fun AuthPrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    isLoading: Boolean = false,
    loadingContentDescription: String,
) {
    if (isLoading) {
        Box(
            modifier = modifier
                .fillMaxWidth()
                .background(
                    brush = FluentTheme.colors.brandGradient(),
                    shape = FluentTheme.shapes.medium,
                )
                .padding(horizontal = FluentTokens.Spacing.XL, vertical = FluentTokens.Spacing.MD),
            contentAlignment = Alignment.Center,
        ) {
            FluentProgressIndicator(
                modifier = Modifier
                    .size(24.dp)
                    .semantics { contentDescription = loadingContentDescription },
                color = BrandOnGradient,
                strokeWidth = 2.dp,
            )
        }
    } else {
        FluentButton(
            text = text,
            onClick = onClick,
            modifier = modifier.fillMaxWidth(),
            isGradient = true,
        )
    }
}

/** Surface that shows a single authentication failure in the error container tone. */
@Composable
fun AuthFormError(
    error: AuthError?,
    modifier: Modifier = Modifier,
) {
    if (error == null) return
    FluentSurface(
        modifier = modifier.fillMaxWidth(),
        shape = FluentTheme.shapes.medium,
        color = FluentTheme.colors.errorContainer,
    ) {
        BasicText(
            text = stringResource(error.messageRes),
            style = FluentTheme.typography.bodyMedium.copy(color = FluentTheme.colors.onErrorContainer),
            modifier = Modifier.padding(FluentTokens.Spacing.MD),
        )
    }
}

/** Secondary text action used to switch between the auth destinations. */
@Composable
fun AuthLinkAction(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    FluentSurface(
        onClick = onClick,
        shape = FluentTheme.shapes.medium,
        color = Color.Transparent,
        modifier = modifier.fillMaxWidth(),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = FluentTokens.Spacing.MD),
            contentAlignment = Alignment.Center,
        ) {
            BasicText(
                text = label,
                style = FluentTheme.typography.labelLarge.copy(color = FluentTheme.colors.primary),
            )
        }
    }
}
