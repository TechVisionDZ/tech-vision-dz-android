package com.techvisiondz.app.feature.auth

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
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
import com.techvisiondz.app.core.ui.harmony.HarmonyButton
import com.techvisiondz.app.core.ui.harmony.HarmonyProgressIndicator
import com.techvisiondz.app.core.ui.harmony.HarmonySurface
import com.techvisiondz.app.core.ui.harmony.HarmonyTextField
import com.techvisiondz.app.core.ui.harmony.HarmonyTheme
import com.techvisiondz.app.core.ui.harmony.HarmonyTokens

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
            .background(HarmonyTheme.colors.background),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = HarmonyTokens.Spacing.LG)
                .padding(vertical = HarmonyTokens.Spacing.XL),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(HarmonyTokens.Spacing.MD),
        ) {
            BrandMark(size = 44.dp, contentDescription = stringResource(R.string.app_name))
            Spacer(modifier = Modifier.height(4.dp))
            BasicText(
                text = title,
                style = HarmonyTheme.typography.displaySmall.copy(
                    fontWeight = FontWeight.Bold,
                    color = HarmonyTheme.colors.onBackground,
                    textAlign = TextAlign.Center,
                ),
            )
            BasicText(
                text = subtitle,
                style = HarmonyTheme.typography.bodyMedium.copy(
                    color = HarmonyTheme.colors.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                ),
            )
            Spacer(modifier = Modifier.height(HarmonyTokens.Spacing.SM))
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
        HarmonyTextField(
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
                style = HarmonyTheme.typography.bodySmall.copy(color = HarmonyTheme.colors.error),
                modifier = Modifier.padding(start = HarmonyTokens.Spacing.SM),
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
                    brush = HarmonyTheme.colors.brandGradient(),
                    shape = HarmonyTheme.shapes.medium,
                )
                .padding(horizontal = HarmonyTokens.Spacing.XL, vertical = HarmonyTokens.Spacing.MD),
            contentAlignment = Alignment.Center,
        ) {
            HarmonyProgressIndicator(
                modifier = Modifier
                    .size(24.dp)
                    .semantics { contentDescription = loadingContentDescription },
                color = BrandOnGradient,
                strokeWidth = 2.dp,
            )
        }
    } else {
        HarmonyButton(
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
    HarmonySurface(
        modifier = modifier.fillMaxWidth(),
        shape = HarmonyTheme.shapes.medium,
        color = HarmonyTheme.colors.errorContainer,
    ) {
        BasicText(
            text = stringResource(error.messageRes),
            style = HarmonyTheme.typography.bodyMedium.copy(color = HarmonyTheme.colors.onErrorContainer),
            modifier = Modifier.padding(HarmonyTokens.Spacing.MD),
        )
    }
}

/**
 * Quiet separator between the email/password form and an alternative sign-in
 * method, with the localized "or" label centered on a traced hairline.
 */
@Composable
fun AuthDivider(
    label: String,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = HarmonyTokens.Spacing.XS),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(HarmonyTokens.Spacing.MD),
    ) {
        Box(
            modifier = Modifier
                .weight(1f)
                .height(1.dp)
                .background(HarmonyTheme.colors.outlineVariant),
        )
        BasicText(
            text = label,
            style = HarmonyTheme.typography.bodySmall.copy(
                color = HarmonyTheme.colors.onSurfaceVariant,
            ),
        )
        Box(
            modifier = Modifier
                .weight(1f)
                .height(1.dp)
                .background(HarmonyTheme.colors.outlineVariant),
        )
    }
}

/**
 * Outlined alternative sign-in action (for example Google). While [isLoading]
 * it disables itself and shows the brand spinner beside its label so the user
 * can tell the system picker / token exchange is still running.
 */
@Composable
fun AuthSecondaryButton(
    text: String,
    onClick: () -> Unit,
    loadingContentDescription: String,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    isLoading: Boolean = false,
) {
    val isEnabled = enabled && !isLoading
    HarmonySurface(
        onClick = if (isEnabled) onClick else null,
        shape = HarmonyTheme.shapes.full,
        color = HarmonyTheme.colors.glassFill,
        border = BorderStroke(
            1.dp,
            if (isEnabled) HarmonyTheme.colors.glassStroke else HarmonyTheme.colors.outlineVariant,
        ),
        modifier = modifier
            .fillMaxWidth()
            .height(HarmonyTokens.Size.Control),
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = HarmonyTokens.Spacing.XL),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (isLoading) {
                HarmonyProgressIndicator(
                    modifier = Modifier
                        .size(18.dp)
                        .semantics { contentDescription = loadingContentDescription },
                    color = HarmonyTheme.colors.primary,
                    strokeWidth = 2.dp,
                )
                Spacer(modifier = Modifier.width(HarmonyTokens.Spacing.SM))
            }
            BasicText(
                text = text,
                style = HarmonyTheme.typography.labelLarge.copy(
                    color = if (isEnabled) {
                        HarmonyTheme.colors.primary
                    } else {
                        HarmonyTheme.colors.onSurfaceVariant
                    },
                ),
            )
        }
    }
}

/** Secondary text action used to switch between the auth destinations. */@Composable
fun AuthLinkAction(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    HarmonySurface(
        onClick = onClick,
        shape = HarmonyTheme.shapes.medium,
        color = Color.Transparent,
        modifier = modifier.fillMaxWidth(),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = HarmonyTokens.Spacing.MD),
            contentAlignment = Alignment.Center,
        ) {
            BasicText(
                text = label,
                style = HarmonyTheme.typography.labelLarge.copy(color = HarmonyTheme.colors.primary),
            )
        }
    }
}

/**
 * Clickable form field for selecting a date (e.g. date of birth), opening a native
 * date picker dialog when tapped.
 */
@Composable
fun AuthDateField(
    value: String,
    onClick: () -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    errorMessage: FieldError? = null,
) {
    Column(modifier = modifier.fillMaxWidth()) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(onClick = onClick),
        ) {
            HarmonyTextField(
                value = value,
                onValueChange = {},
                label = label,
                enabled = false,
                modifier = Modifier.fillMaxWidth(),
            )
        }
        errorMessage?.let { error ->
            Spacer(modifier = Modifier.height(4.dp))
            BasicText(
                text = stringResource(error.messageRes),
                style = HarmonyTheme.typography.bodySmall.copy(color = HarmonyTheme.colors.error),
                modifier = Modifier.padding(start = HarmonyTokens.Spacing.SM),
            )
        }
    }
}
