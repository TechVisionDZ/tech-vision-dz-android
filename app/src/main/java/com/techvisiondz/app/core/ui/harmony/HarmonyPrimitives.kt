package com.techvisiondz.app.core.ui.harmony

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.progressSemantics
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.Velocity
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull
import kotlin.math.roundToInt

/* ------------------------------------------------------------------------- */
/* Icon                                                                       */
/* ------------------------------------------------------------------------- */

/** Harmony icon: a vector painter tinted with the active Harmony color token. */
@Composable
fun HarmonyIcon(
    imageVector: ImageVector,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    tint: Color = HarmonyTheme.colors.primary,
) {
    Image(
        painter = rememberVectorPainter(imageVector),
        contentDescription = contentDescription,
        modifier = modifier,
        colorFilter = ColorFilter.tint(tint),
    )
}

/**
 * Harmony icon button: a 32 dp square hit area that reveals a subtle neutral
 * layer on hover/press and the accent focus ring on focus — no ripple.
 */
@Composable
fun HarmonyIconButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    content: @Composable () -> Unit,
) {
    HarmonySurface(
        onClick = if (enabled) onClick else null,
        shape = HarmonyTheme.shapes.full,
        color = Color.Transparent,
        elevation = HarmonyTokens.Elevation.None,
        sheen = false,
        modifier = modifier.size(HarmonyTokens.Size.TouchTarget),
        role = Role.Button,
    ) {
        Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
            Box(modifier = Modifier.alpha(if (enabled) 1f else 0.4f)) { content() }
        }
    }
}

/* ------------------------------------------------------------------------- */
/* Progress                                                                   */
/* ------------------------------------------------------------------------- */

/** Harmony circular progress indicator (indeterminate). */
@Composable
fun HarmonyProgressIndicator(
    modifier: Modifier = Modifier,
    color: Color = HarmonyTheme.colors.primary,
    strokeWidth: Dp = 2.dp,
) {
    val transition = rememberInfiniteTransition(label = "HarmonySpinner")
    val rotation by transition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(HarmonyTokens.Motion.SpinnerPeriod, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "HarmonySpinnerRotation",
    )
    val sweep by transition.animateFloat(
        initialValue = 90f,
        targetValue = 300f,
        animationSpec = infiniteRepeatable(
            animation = tween(900, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "HarmonySpinnerSweep",
    )

    Canvas(
        modifier = modifier
            .rotate(rotation)
            .progressSemantics(),
    ) {
        drawArc(
            color = color,
            startAngle = 0f,
            sweepAngle = sweep,
            useCenter = false,
            style = Stroke(width = strokeWidth.toPx(), cap = StrokeCap.Round),
        )
    }
}

/* ------------------------------------------------------------------------- */
/* Top bar + scaffold                                                         */
/* ------------------------------------------------------------------------- */

/**
 * Harmony top navigation bar: a flat layer with a hairline bottom rule, a
 * 48 dp row, an accent-tinted action cluster and no elevation.
 */
@Composable
fun HarmonyTopBar(
    title: String,
    modifier: Modifier = Modifier,
    navigationIcon: @Composable (() -> Unit)? = null,
    actions: @Composable (() -> Unit)? = null,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(HarmonyTokens.Size.TopBar)
            .padding(horizontal = HarmonyTokens.Spacing.SM),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (navigationIcon != null) {
            navigationIcon()
            Spacer(modifier = Modifier.width(HarmonyTokens.Spacing.XS))
        }
        BasicText(
            text = title,
            style = HarmonyTheme.typography.headlineSmall.copy(color = HarmonyTheme.colors.onSurface),
            maxLines = 1,
            modifier = Modifier.weight(1f),
        )
        if (actions != null) {
            Row(verticalAlignment = Alignment.CenterVertically) { actions() }
        }
    }
}

/**
 * Harmony page frame: status-bar inset, top bar + hairline rule, content and a
 * bottom-anchored snackbar region that respects the navigation-bar inset.
 */
@Composable
fun HarmonyScaffold(
    modifier: Modifier = Modifier,
    topBar: @Composable () -> Unit = {},
    snackbarHost: @Composable () -> Unit = {},
    containerColor: Color = HarmonyTheme.colors.background,
    content: @Composable (PaddingValues) -> Unit,
) {
    val statusBarPadding = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val navBarPadding = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(containerColor),
    ) {
        HarmonyAmbientBackground(modifier = Modifier.fillMaxSize())
        Column(modifier = Modifier.fillMaxSize()) {
            Spacer(modifier = Modifier.height(statusBarPadding))
            topBar()
            Box(modifier = Modifier.weight(1f)) {
                content(PaddingValues(bottom = navBarPadding))
            }
        }
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = navBarPadding),
        ) {
            snackbarHost()
        }
    }
}

/* ------------------------------------------------------------------------- */
/* Text fields                                                                */
/* ------------------------------------------------------------------------- */

private fun Modifier.fieldDecoration(
    colors: HarmonyTextFieldColors,
    focused: Boolean,
    shape: androidx.compose.ui.graphics.Shape,
): Modifier = this
    .clip(shape)
    .background(colors.backgroundColor, shape)
    .then(
        Modifier.border(
            width = if (focused) 2.dp else 1.dp,
            color = if (focused) colors.focusedBorderColor else colors.unfocusedBorderColor,
            shape = shape,
        ),
    )

/** Color set for the Harmony text fields, mirroring how Harmony themes controls. */
data class HarmonyTextFieldColors(
    val focusedBorderColor: Color,
    val unfocusedBorderColor: Color,
    val focusedTextColor: Color,
    val unfocusedTextColor: Color,
    val cursorColor: Color,
    val focusedPlaceholderColor: Color,
    val unfocusedPlaceholderColor: Color,
    val focusedLeadingIconColor: Color,
    val unfocusedLeadingIconColor: Color,
    val backgroundColor: Color,
)

/** Default Harmony field colors, derived from the active Harmony theme. */
object HarmonyOutlinedTextFieldDefaults {
    @Composable
    fun colors(
        focusedBorderColor: Color = HarmonyTheme.colors.primary,
        unfocusedBorderColor: Color = HarmonyTheme.colors.outline,
        focusedTextColor: Color = HarmonyTheme.colors.onSurface,
        unfocusedTextColor: Color = HarmonyTheme.colors.onSurface,
        cursorColor: Color = HarmonyTheme.colors.primary,
        focusedPlaceholderColor: Color = HarmonyTheme.colors.onSurfaceVariant,
        unfocusedPlaceholderColor: Color = HarmonyTheme.colors.onSurfaceVariant,
        focusedLeadingIconColor: Color = HarmonyTheme.colors.primary,
        unfocusedLeadingIconColor: Color = HarmonyTheme.colors.onSurfaceVariant,
        backgroundColor: Color = HarmonyTheme.colors.surface,
    ): HarmonyTextFieldColors = HarmonyTextFieldColors(
        focusedBorderColor = focusedBorderColor,
        unfocusedBorderColor = unfocusedBorderColor,
        focusedTextColor = focusedTextColor,
        unfocusedTextColor = unfocusedTextColor,
        cursorColor = cursorColor,
        focusedPlaceholderColor = focusedPlaceholderColor,
        unfocusedPlaceholderColor = unfocusedPlaceholderColor,
        focusedLeadingIconColor = focusedLeadingIconColor,
        unfocusedLeadingIconColor = unfocusedLeadingIconColor,
        backgroundColor = backgroundColor,
    )

    @Composable
    fun defaultColors(): HarmonyTextFieldColors = colors()
}

/**
 * Harmony outlined text field: a 4 px layer with a thin stroke that thickens
 * to a 2 px accent stroke while the field holds focus.
 */
@Composable
fun HarmonyOutlinedTextField(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    placeholder: @Composable (() -> Unit)? = null,
    label: String? = null,
    leadingIcon: @Composable (() -> Unit)? = null,
    trailingIcon: @Composable (() -> Unit)? = null,
    singleLine: Boolean = true,
    enabled: Boolean = true,
    shape: androidx.compose.ui.graphics.Shape = HarmonyTheme.shapes.small,
    colors: HarmonyTextFieldColors = HarmonyOutlinedTextFieldDefaults.colors(),
    isPassword: Boolean = false,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    keyboardActions: KeyboardActions = KeyboardActions.Default,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val focused by interactionSource.collectIsFocusedAsState()
    val textColor = if (focused) colors.focusedTextColor else colors.unfocusedTextColor

    Column(modifier = modifier) {
        if (label != null) {
            BasicText(
                text = label,
                style = HarmonyTheme.typography.labelMedium.copy(color = HarmonyTheme.colors.onSurfaceVariant),
                modifier = Modifier.padding(bottom = 4.dp, start = 2.dp),
            )
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .fieldDecoration(colors, focused, shape)
                .padding(horizontal = HarmonyTokens.Spacing.MD, vertical = HarmonyTokens.Spacing.SM),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (leadingIcon != null) {
                leadingIcon()
                Spacer(modifier = Modifier.width(HarmonyTokens.Spacing.SM))
            }
            Box(modifier = Modifier.weight(1f)) {
                if (value.isEmpty() && placeholder != null) {
                    placeholder()
                }
                BasicTextField(
                    value = value,
                    onValueChange = onValueChange,
                    enabled = enabled,
                    singleLine = singleLine,
                    interactionSource = interactionSource,
                    visualTransformation = if (isPassword) {
                        PasswordVisualTransformation()
                    } else {
                        VisualTransformation.None
                    },
                    keyboardOptions = keyboardOptions,
                    keyboardActions = keyboardActions,
                    textStyle = HarmonyTheme.typography.bodyMedium.copy(color = textColor),
                    cursorBrush = SolidColor(colors.cursorColor),
                    modifier = Modifier.fillMaxWidth(),
                )
            }
            if (trailingIcon != null) {
                Spacer(modifier = Modifier.width(HarmonyTokens.Spacing.SM))
                trailingIcon()
            }
        }
    }
}

/**
 * Harmony text field used by the authentication forms. Label doubles as the
 * placeholder when the field is empty, and the underline thickens on focus.
 */
@Composable
fun HarmonyTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    isPassword: Boolean = false,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    keyboardActions: KeyboardActions = KeyboardActions.Default,
    enabled: Boolean = true,
    singleLine: Boolean = true,
    leadingIcon: @Composable (() -> Unit)? = null,
    trailingIcon: @Composable (() -> Unit)? = null,
) {
    HarmonyOutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier.fillMaxWidth(),
        placeholder = {
            BasicText(
                text = label,
                style = HarmonyTheme.typography.bodyMedium.copy(color = HarmonyTheme.colors.onSurfaceVariant),
            )
        },
        leadingIcon = leadingIcon,
        trailingIcon = trailingIcon,
        singleLine = singleLine,
        enabled = enabled,
        isPassword = isPassword,
        keyboardOptions = keyboardOptions,
        keyboardActions = keyboardActions,
        shape = HarmonyTheme.shapes.small,
        colors = HarmonyOutlinedTextFieldDefaults.colors(),
    )
}

/* ------------------------------------------------------------------------- */
/* Lists                                                                      */
/* ------------------------------------------------------------------------- */

@Composable
fun HarmonyListItem(
    headline: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    leadingContent: @Composable (() -> Unit)? = null,
    trailingContent: @Composable (() -> Unit)? = null,
    onClick: (() -> Unit)? = null,
) {
    HarmonySurface(
        onClick = onClick,
        modifier = modifier.fillMaxWidth(),
        shape = HarmonyTheme.shapes.medium,
        color = HarmonyTheme.colors.surface,
        border = BorderStroke(1.dp, HarmonyTheme.colors.outlineVariant),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = HarmonyTokens.Spacing.LG, vertical = HarmonyTokens.Spacing.MD),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(HarmonyTokens.Spacing.MD),
        ) {
            if (leadingContent != null) leadingContent()
            Column(modifier = Modifier.weight(1f)) {
                BasicText(
                    text = headline,
                    style = HarmonyTheme.typography.titleSmall.copy(color = HarmonyTheme.colors.onSurface),
                )
                if (!subtitle.isNullOrBlank()) {
                    Spacer(modifier = Modifier.height(2.dp))
                    BasicText(
                        text = subtitle,
                        style = HarmonyTheme.typography.bodySmall.copy(color = HarmonyTheme.colors.onSurfaceVariant),
                    )
                }
            }
            if (trailingContent != null) trailingContent()
        }
    }
}

@Composable
fun HarmonySettingsItem(
    title: String,
    subtitle: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    trailingContent: @Composable (() -> Unit)? = null,
) {
    HarmonyListItem(
        headline = title,
        subtitle = subtitle,
        trailingContent = trailingContent,
        onClick = onClick,
        modifier = modifier,
    )
}

/* ------------------------------------------------------------------------- */
/* States                                                                     */
/* ------------------------------------------------------------------------- */

@Composable
fun HarmonyLoadingState(
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.Center,
    ) {
        HarmonyProgressIndicator(
            modifier = Modifier.size(36.dp),
            color = HarmonyTheme.colors.primary,
            strokeWidth = 2.dp,
        )
    }
}

@Composable
fun HarmonyEmptyState(
    message: String,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.Center,
    ) {
        BasicText(
            text = message,
            style = HarmonyTheme.typography.bodyMedium.copy(
                color = HarmonyTheme.colors.onSurfaceVariant,
                textAlign = TextAlign.Center,
            ),
            modifier = Modifier.padding(HarmonyTokens.Spacing.XL),
        )
    }
}

/* ------------------------------------------------------------------------- */
/* Selection controls                                                         */
/* ------------------------------------------------------------------------- */

/**
 * Harmony toggle switch: a pill track that fills with the accent when on and a
 * square-ish thumb that glides between the ends with the Harmony fast curve.
 * Directly maps to `Modifier.toggleable`.
 */
@Composable
fun HarmonySwitch(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    val trackColor by animateColorAsState(
        targetValue = when {
            !enabled -> HarmonyTheme.colors.surfaceContainerHigh
            checked -> HarmonyTheme.colors.primary
            else -> Color.Transparent
        },
        animationSpec = tween(HarmonyTokens.Motion.Fast),
        label = "HarmonySwitchTrack",
    )
    val thumbOffset by animateDpAsState(
        targetValue = if (checked) 22.dp else 3.dp,
        animationSpec = tween(HarmonyTokens.Motion.Fast),
        label = "HarmonySwitchThumb",
    )

    HarmonySurface(
        modifier = modifier
            .size(width = 46.dp, height = 26.dp)
            .toggleable(
                value = checked,
                enabled = enabled,
                role = Role.Switch,
                onValueChange = onCheckedChange,
            ),
        onClick = null,
        shape = CircleShape,
        color = trackColor,
        border = BorderStroke(
            1.dp,
            when {
                !enabled -> HarmonyTheme.colors.outlineVariant
                checked -> HarmonyTheme.colors.primary
                else -> HarmonyTheme.colors.outline
            },
        ),
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            Box(
                modifier = Modifier
                    .offset(x = thumbOffset, y = 3.dp)
                    .size(20.dp)
                    .clip(CircleShape)
                    .background(
                        when {
                            !enabled -> HarmonyTheme.colors.onSurfaceVariant
                            checked -> HarmonyTheme.colors.onPrimary
                            else -> HarmonyTheme.colors.outline
                        },
                    ),
            )
        }
    }
}

/** Harmony radio button: a 20 dp ring with an accent core when selected. */
@Composable
fun HarmonyRadioButton(
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    HarmonySurface(
        onClick = onClick,
        shape = CircleShape,
        color = Color.Transparent,
        border = BorderStroke(
            width = if (selected) 1.dp else 1.dp,
            color = if (selected) HarmonyTheme.colors.primary else HarmonyTheme.colors.outline,
        ),
        modifier = modifier.size(20.dp),
        role = Role.RadioButton,
    ) {
        if (selected) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(4.dp)
                    .background(HarmonyTheme.colors.primary, CircleShape),
            )
        }
    }
}

/* ------------------------------------------------------------------------- */
/* Snackbar                                                                   */
/* ------------------------------------------------------------------------- */

/**
 * Harmony snackbar state. Hosts a single transient message, the way Harmony's
 * "message bar" behaves: showing a new message replaces the current one.
 */
class HarmonySnackbarHostState {
    var currentMessage: String? by mutableStateOf(null)
        private set

    private var pendingDismiss: CompletableDeferred<Unit>? = null

    suspend fun showSnackbar(message: String, durationMillis: Long = 4000L) {
        pendingDismiss?.complete(Unit)
        currentMessage = message
        val dismiss = CompletableDeferred<Unit>()
        pendingDismiss = dismiss
        withTimeoutOrNull(durationMillis) { dismiss.await() }
        if (pendingDismiss === dismiss) {
            currentMessage = null
            pendingDismiss = null
        }
    }

    fun dismiss() {
        pendingDismiss?.complete(Unit)
        pendingDismiss = null
        currentMessage = null
    }
}

/**
 * Harmony snackbar host: a floating layer at the bottom of the frame with a
 * hairline stroke and a low, wide shadow.
 */
@Composable
fun HarmonySnackbarHost(
    hostState: HarmonySnackbarHostState,
    modifier: Modifier = Modifier,
) {
    val message = hostState.currentMessage ?: return
    HarmonySurface(
        modifier = modifier
            .padding(HarmonyTokens.Spacing.LG)
            .fillMaxWidth(),
        shape = HarmonyTheme.shapes.small,
        color = HarmonyTheme.colors.surfaceContainerHigh,
        border = BorderStroke(1.dp, HarmonyTheme.colors.outlineVariant),
        elevation = HarmonyTokens.Elevation.Popover,
    ) {
        BasicText(
            text = message,
            style = HarmonyTheme.typography.bodyMedium.copy(color = HarmonyTheme.colors.onSurface),
            modifier = Modifier.padding(
                horizontal = HarmonyTokens.Spacing.LG,
                vertical = HarmonyTokens.Spacing.MD,
            ),
        )
    }
}

/* ------------------------------------------------------------------------- */
/* Dialogs                                                                    */
/* ------------------------------------------------------------------------- */

/** Harmony dialog frame: dimmed scrim, elevated layer, 12 dp radius. */
@Composable
fun HarmonyDialog(
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    androidx.compose.ui.window.Dialog(onDismissRequest = onDismiss) {
        HarmonySurface(
            modifier = modifier.padding(HarmonyTokens.Spacing.XL),
            shape = HarmonyTheme.shapes.large,
            color = HarmonyTheme.colors.surface,
            border = BorderStroke(1.dp, HarmonyTheme.colors.outlineVariant),
            elevation = HarmonyTokens.Elevation.Modal,
        ) {
            content()
        }
    }
}

/**
 * Harmony dialog: title, body copy, an accent primary action and a quiet
 * dismiss action laid out end-aligned.
 */
@Composable
fun HarmonyAlertDialog(
    title: String,
    message: String,
    onDismiss: () -> Unit,
    confirmLabel: String,
    onConfirm: () -> Unit,
    modifier: Modifier = Modifier,
    dismissLabel: String? = null,
) {
    HarmonyDialog(onDismiss = onDismiss, modifier = modifier) {
        Column(
            modifier = Modifier.padding(HarmonyTokens.Spacing.XL),
            verticalArrangement = Arrangement.spacedBy(HarmonyTokens.Spacing.MD),
        ) {
            BasicText(
                text = title,
                style = HarmonyTheme.typography.titleMedium.copy(color = HarmonyTheme.colors.onSurface),
            )
            BasicText(
                text = message,
                style = HarmonyTheme.typography.bodyMedium.copy(color = HarmonyTheme.colors.onSurfaceVariant),
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(
                    HarmonyTokens.Spacing.SM,
                    Alignment.End,
                ),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (dismissLabel != null) {
                    HarmonyTextButton(text = dismissLabel, onClick = onDismiss)
                }
                HarmonyButton(text = confirmLabel, onClick = onConfirm)
            }
        }
    }
}

/** Harmony "subtle" button: no fill, no stroke, accent label. */
@Composable
fun HarmonyTextButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    HarmonySurface(
        onClick = if (enabled) onClick else null,
        shape = HarmonyTheme.shapes.small,
        color = Color.Transparent,
        modifier = modifier,
    ) {
        Box(
            modifier = Modifier.padding(
                horizontal = HarmonyTokens.Spacing.MD,
                vertical = HarmonyTokens.Spacing.SM,
            ),
            contentAlignment = Alignment.Center,
        ) {
            BasicText(
                text = text,
                style = HarmonyTheme.typography.labelLarge.copy(
                    color = if (enabled) HarmonyTheme.colors.primary else HarmonyTheme.colors.onSurfaceVariant,
                ),
            )
        }
    }
}

/* ------------------------------------------------------------------------- */
/* Pull to refresh                                                            */
/* ------------------------------------------------------------------------- */

/**
 * Harmony pull-to-refresh.
 *
 * Compose Foundation has no refresh container, so this is built from
 * `nestedScroll`: overscroll at the top of the child is absorbed, dragging the
 * content down and revealing a Harmony spinner in the top gutter. Releasing past
 * the threshold fires [onRefresh]; the indicator stays pinned while
 * [isRefreshing] is true and the content settles back when it completes.
 */
@Composable
fun HarmonyPullToRefresh(
    isRefreshing: Boolean,
    onRefresh: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit,
) {
    val density = LocalDensity.current
    val indicatorHeight = with(density) { 48.dp.toPx() }
    val threshold = with(density) { 64.dp.toPx() }
    val offset = remember { Animatable(0f) }
    val scope = rememberCoroutineScope()

    val connection = remember(threshold, onRefresh, isRefreshing) {
        object : NestedScrollConnection {
            override fun onPostScroll(
                consumed: Offset,
                available: Offset,
                source: NestedScrollSource,
            ): Offset {
                if (!isRefreshing && available.y > 0f && offset.value >= 0f) {
                    // UNDISPATCHED keeps the drag update immediate, so consecutive
                    // nested-scroll events accumulate instead of racing.
                    scope.launch(start = CoroutineStart.UNDISPATCHED) {
                        offset.snapTo((offset.value + available.y * 0.5f).coerceAtMost(threshold * 1.6f))
                    }
                    return Offset(0f, available.y)
                }
                return Offset.Zero
            }

            override suspend fun onPreFling(available: Velocity): Velocity {
                if (isRefreshing) return Velocity.Zero
                if (offset.value > threshold) {
                    onRefresh()
                    offset.animateTo(indicatorHeight)
                } else {
                    offset.animateTo(0f)
                }
                return Velocity.Zero
            }
        }
    }

    LaunchedEffect(isRefreshing) {
        if (isRefreshing) {
            offset.animateTo(indicatorHeight)
        } else {
            offset.animateTo(0f)
        }
    }

    Box(modifier = modifier.nestedScroll(connection)) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .offset { IntOffset(0, (offset.value / 3f).roundToInt()) },
        ) {
            content()
        }
        if (offset.value > 0f) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = HarmonyTokens.Spacing.SM),
                contentAlignment = Alignment.Center,
            ) {
                HarmonyProgressIndicator(
                    modifier = Modifier
                        .size(22.dp)
                        .alpha((offset.value / threshold).coerceIn(0f, 1f)),
                    color = HarmonyTheme.colors.primary,
                    strokeWidth = 2.dp,
                )
            }
        }
    }
}
