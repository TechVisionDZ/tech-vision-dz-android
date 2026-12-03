package com.techvisiondz.app.core.ui.fluent2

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

/** Fluent 2 icon: a vector painter tinted with the active Fluent color token. */
@Composable
fun FluentIcon(
    imageVector: ImageVector,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    tint: Color = FluentTheme.colors.primary,
) {
    Image(
        painter = rememberVectorPainter(imageVector),
        contentDescription = contentDescription,
        modifier = modifier,
        colorFilter = ColorFilter.tint(tint),
    )
}

/**
 * Fluent icon button: a 32 dp square hit area that reveals a subtle neutral
 * layer on hover/press and the accent focus ring on focus — no ripple.
 */
@Composable
fun FluentIconButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    content: @Composable () -> Unit,
) {
    FluentSurface(
        onClick = if (enabled) onClick else null,
        shape = FluentTheme.shapes.small,
        color = Color.Transparent,
        modifier = modifier.size(FluentTokens.Size.TouchTarget),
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

/** Fluent 2 circular progress indicator (indeterminate). */
@Composable
fun FluentProgressIndicator(
    modifier: Modifier = Modifier,
    color: Color = FluentTheme.colors.primary,
    strokeWidth: Dp = 2.dp,
) {
    val transition = rememberInfiniteTransition(label = "FluentSpinner")
    val rotation by transition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(FluentTokens.Motion.SpinnerPeriod, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "FluentSpinnerRotation",
    )
    val sweep by transition.animateFloat(
        initialValue = 90f,
        targetValue = 300f,
        animationSpec = infiniteRepeatable(
            animation = tween(900, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "FluentSpinnerSweep",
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
 * Fluent 2 top navigation bar: a flat layer with a hairline bottom rule, a
 * 48 dp row, an accent-tinted action cluster and no elevation.
 */
@Composable
fun FluentTopBar(
    title: String,
    modifier: Modifier = Modifier,
    navigationIcon: @Composable (() -> Unit)? = null,
    actions: @Composable (() -> Unit)? = null,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(FluentTokens.Size.TopBar)
            .padding(horizontal = FluentTokens.Spacing.SM),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (navigationIcon != null) {
            navigationIcon()
            Spacer(modifier = Modifier.width(FluentTokens.Spacing.XS))
        }
        BasicText(
            text = title,
            style = FluentTheme.typography.titleLarge.copy(color = FluentTheme.colors.onSurface),
            maxLines = 1,
            modifier = Modifier.weight(1f),
        )
        if (actions != null) {
            Row(verticalAlignment = Alignment.CenterVertically) { actions() }
        }
    }
}

/**
 * Fluent 2 page frame: status-bar inset, top bar + hairline rule, content and a
 * bottom-anchored snackbar region that respects the navigation-bar inset.
 */
@Composable
fun FluentScaffold(
    modifier: Modifier = Modifier,
    topBar: @Composable () -> Unit = {},
    snackbarHost: @Composable () -> Unit = {},
    containerColor: Color = FluentTheme.colors.background,
    content: @Composable (PaddingValues) -> Unit,
) {
    val statusBarPadding = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val navBarPadding = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(containerColor),
    ) {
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
    colors: FluentTextFieldColors,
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

/** Color set for the Fluent text fields, mirroring how Fluent themes controls. */
data class FluentTextFieldColors(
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

/** Default Fluent field colors, derived from the active Fluent theme. */
object FluentOutlinedTextFieldDefaults {
    @Composable
    fun colors(
        focusedBorderColor: Color = FluentTheme.colors.primary,
        unfocusedBorderColor: Color = FluentTheme.colors.outline,
        focusedTextColor: Color = FluentTheme.colors.onSurface,
        unfocusedTextColor: Color = FluentTheme.colors.onSurface,
        cursorColor: Color = FluentTheme.colors.primary,
        focusedPlaceholderColor: Color = FluentTheme.colors.onSurfaceVariant,
        unfocusedPlaceholderColor: Color = FluentTheme.colors.onSurfaceVariant,
        focusedLeadingIconColor: Color = FluentTheme.colors.primary,
        unfocusedLeadingIconColor: Color = FluentTheme.colors.onSurfaceVariant,
        backgroundColor: Color = FluentTheme.colors.surface,
    ): FluentTextFieldColors = FluentTextFieldColors(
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
    fun defaultColors(): FluentTextFieldColors = colors()
}

/**
 * Fluent 2 outlined text field: a 4 px layer with a thin stroke that thickens
 * to a 2 px accent stroke while the field holds focus.
 */
@Composable
fun FluentOutlinedTextField(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    placeholder: @Composable (() -> Unit)? = null,
    label: String? = null,
    leadingIcon: @Composable (() -> Unit)? = null,
    trailingIcon: @Composable (() -> Unit)? = null,
    singleLine: Boolean = true,
    enabled: Boolean = true,
    shape: androidx.compose.ui.graphics.Shape = FluentTheme.shapes.small,
    colors: FluentTextFieldColors = FluentOutlinedTextFieldDefaults.colors(),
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
                style = FluentTheme.typography.labelMedium.copy(color = FluentTheme.colors.onSurfaceVariant),
                modifier = Modifier.padding(bottom = 4.dp, start = 2.dp),
            )
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .fieldDecoration(colors, focused, shape)
                .padding(horizontal = FluentTokens.Spacing.MD, vertical = FluentTokens.Spacing.SM),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (leadingIcon != null) {
                leadingIcon()
                Spacer(modifier = Modifier.width(FluentTokens.Spacing.SM))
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
                    textStyle = FluentTheme.typography.bodyMedium.copy(color = textColor),
                    cursorBrush = SolidColor(colors.cursorColor),
                    modifier = Modifier.fillMaxWidth(),
                )
            }
            if (trailingIcon != null) {
                Spacer(modifier = Modifier.width(FluentTokens.Spacing.SM))
                trailingIcon()
            }
        }
    }
}

/**
 * Fluent 2 text field used by the authentication forms. Label doubles as the
 * placeholder when the field is empty, and the underline thickens on focus.
 */
@Composable
fun FluentTextField(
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
    FluentOutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier.fillMaxWidth(),
        placeholder = {
            BasicText(
                text = label,
                style = FluentTheme.typography.bodyMedium.copy(color = FluentTheme.colors.onSurfaceVariant),
            )
        },
        leadingIcon = leadingIcon,
        trailingIcon = trailingIcon,
        singleLine = singleLine,
        enabled = enabled,
        isPassword = isPassword,
        keyboardOptions = keyboardOptions,
        keyboardActions = keyboardActions,
        shape = FluentTheme.shapes.small,
        colors = FluentOutlinedTextFieldDefaults.colors(),
    )
}

/* ------------------------------------------------------------------------- */
/* Lists                                                                      */
/* ------------------------------------------------------------------------- */

@Composable
fun FluentListItem(
    headline: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    leadingContent: @Composable (() -> Unit)? = null,
    trailingContent: @Composable (() -> Unit)? = null,
    onClick: (() -> Unit)? = null,
) {
    FluentSurface(
        onClick = onClick,
        modifier = modifier.fillMaxWidth(),
        shape = FluentTheme.shapes.medium,
        color = FluentTheme.colors.surface,
        border = BorderStroke(1.dp, FluentTheme.colors.outlineVariant),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = FluentTokens.Spacing.LG, vertical = FluentTokens.Spacing.MD),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(FluentTokens.Spacing.MD),
        ) {
            if (leadingContent != null) leadingContent()
            Column(modifier = Modifier.weight(1f)) {
                BasicText(
                    text = headline,
                    style = FluentTheme.typography.titleSmall.copy(color = FluentTheme.colors.onSurface),
                )
                if (!subtitle.isNullOrBlank()) {
                    Spacer(modifier = Modifier.height(2.dp))
                    BasicText(
                        text = subtitle,
                        style = FluentTheme.typography.bodySmall.copy(color = FluentTheme.colors.onSurfaceVariant),
                    )
                }
            }
            if (trailingContent != null) trailingContent()
        }
    }
}

@Composable
fun FluentSettingsItem(
    title: String,
    subtitle: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    trailingContent: @Composable (() -> Unit)? = null,
) {
    FluentListItem(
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
fun FluentLoadingState(
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.Center,
    ) {
        FluentProgressIndicator(
            modifier = Modifier.size(36.dp),
            color = FluentTheme.colors.primary,
            strokeWidth = 2.dp,
        )
    }
}

@Composable
fun FluentEmptyState(
    message: String,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.Center,
    ) {
        BasicText(
            text = message,
            style = FluentTheme.typography.bodyMedium.copy(
                color = FluentTheme.colors.onSurfaceVariant,
                textAlign = TextAlign.Center,
            ),
            modifier = Modifier.padding(FluentTokens.Spacing.XL),
        )
    }
}

/* ------------------------------------------------------------------------- */
/* Selection controls                                                         */
/* ------------------------------------------------------------------------- */

/**
 * Fluent 2 toggle switch: a pill track that fills with the accent when on and a
 * square-ish thumb that glides between the ends with the Fluent fast curve.
 * Directly maps to `Modifier.toggleable`.
 */
@Composable
fun FluentSwitch(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    val trackColor by animateColorAsState(
        targetValue = when {
            !enabled -> FluentTheme.colors.surfaceContainerHigh
            checked -> FluentTheme.colors.primary
            else -> Color.Transparent
        },
        animationSpec = tween(FluentTokens.Motion.Fast),
        label = "FluentSwitchTrack",
    )
    val thumbOffset by animateDpAsState(
        targetValue = if (checked) 22.dp else 2.dp,
        animationSpec = tween(FluentTokens.Motion.Fast),
        label = "FluentSwitchThumb",
    )

    FluentSurface(
        modifier = modifier
            .size(width = 40.dp, height = 20.dp)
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
                !enabled -> FluentTheme.colors.outlineVariant
                checked -> FluentTheme.colors.primary
                else -> FluentTheme.colors.outline
            },
        ),
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            Box(
                modifier = Modifier
                    .offset(x = thumbOffset, y = 2.dp)
                    .size(16.dp)
                    .clip(CircleShape)
                    .background(
                        when {
                            !enabled -> FluentTheme.colors.onSurfaceVariant
                            checked -> FluentTheme.colors.onPrimary
                            else -> FluentTheme.colors.outline
                        },
                    ),
            )
        }
    }
}

/** Fluent 2 radio button: a 20 dp ring with an accent core when selected. */
@Composable
fun FluentRadioButton(
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    FluentSurface(
        onClick = onClick,
        shape = CircleShape,
        color = Color.Transparent,
        border = BorderStroke(
            width = if (selected) 1.dp else 1.dp,
            color = if (selected) FluentTheme.colors.primary else FluentTheme.colors.outline,
        ),
        modifier = modifier.size(20.dp),
        role = Role.RadioButton,
    ) {
        if (selected) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(4.dp)
                    .background(FluentTheme.colors.primary, CircleShape),
            )
        }
    }
}

/* ------------------------------------------------------------------------- */
/* Snackbar                                                                   */
/* ------------------------------------------------------------------------- */

/**
 * Fluent 2 snackbar state. Hosts a single transient message, the way Fluent's
 * "message bar" behaves: showing a new message replaces the current one.
 */
class FluentSnackbarHostState {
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
 * Fluent 2 snackbar host: a floating layer at the bottom of the frame with a
 * hairline stroke and a low, wide shadow.
 */
@Composable
fun FluentSnackbarHost(
    hostState: FluentSnackbarHostState,
    modifier: Modifier = Modifier,
) {
    val message = hostState.currentMessage ?: return
    FluentSurface(
        modifier = modifier
            .padding(FluentTokens.Spacing.LG)
            .fillMaxWidth(),
        shape = FluentTheme.shapes.small,
        color = FluentTheme.colors.surfaceContainerHigh,
        border = BorderStroke(1.dp, FluentTheme.colors.outlineVariant),
        elevation = FluentTokens.Elevation.Popover,
    ) {
        BasicText(
            text = message,
            style = FluentTheme.typography.bodyMedium.copy(color = FluentTheme.colors.onSurface),
            modifier = Modifier.padding(
                horizontal = FluentTokens.Spacing.LG,
                vertical = FluentTokens.Spacing.MD,
            ),
        )
    }
}

/* ------------------------------------------------------------------------- */
/* Dialogs                                                                    */
/* ------------------------------------------------------------------------- */

/** Fluent 2 dialog frame: dimmed scrim, elevated layer, 12 dp radius. */
@Composable
fun FluentDialog(
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    androidx.compose.ui.window.Dialog(onDismissRequest = onDismiss) {
        FluentSurface(
            modifier = modifier.padding(FluentTokens.Spacing.XL),
            shape = FluentTheme.shapes.large,
            color = FluentTheme.colors.surface,
            border = BorderStroke(1.dp, FluentTheme.colors.outlineVariant),
            elevation = FluentTokens.Elevation.Modal,
        ) {
            content()
        }
    }
}

/**
 * Fluent 2 dialog: title, body copy, an accent primary action and a quiet
 * dismiss action laid out end-aligned.
 */
@Composable
fun FluentAlertDialog(
    title: String,
    message: String,
    onDismiss: () -> Unit,
    confirmLabel: String,
    onConfirm: () -> Unit,
    modifier: Modifier = Modifier,
    dismissLabel: String? = null,
) {
    FluentDialog(onDismiss = onDismiss, modifier = modifier) {
        Column(
            modifier = Modifier.padding(FluentTokens.Spacing.XL),
            verticalArrangement = Arrangement.spacedBy(FluentTokens.Spacing.MD),
        ) {
            BasicText(
                text = title,
                style = FluentTheme.typography.titleMedium.copy(color = FluentTheme.colors.onSurface),
            )
            BasicText(
                text = message,
                style = FluentTheme.typography.bodyMedium.copy(color = FluentTheme.colors.onSurfaceVariant),
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(
                    FluentTokens.Spacing.SM,
                    Alignment.End,
                ),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (dismissLabel != null) {
                    FluentTextButton(text = dismissLabel, onClick = onDismiss)
                }
                FluentButton(text = confirmLabel, onClick = onConfirm)
            }
        }
    }
}

/** Fluent 2 "subtle" button: no fill, no stroke, accent label. */
@Composable
fun FluentTextButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    FluentSurface(
        onClick = if (enabled) onClick else null,
        shape = FluentTheme.shapes.small,
        color = Color.Transparent,
        modifier = modifier,
    ) {
        Box(
            modifier = Modifier.padding(
                horizontal = FluentTokens.Spacing.MD,
                vertical = FluentTokens.Spacing.SM,
            ),
            contentAlignment = Alignment.Center,
        ) {
            BasicText(
                text = text,
                style = FluentTheme.typography.labelLarge.copy(
                    color = if (enabled) FluentTheme.colors.primary else FluentTheme.colors.onSurfaceVariant,
                ),
            )
        }
    }
}

/* ------------------------------------------------------------------------- */
/* Pull to refresh                                                            */
/* ------------------------------------------------------------------------- */

/**
 * Fluent 2 pull-to-refresh.
 *
 * Compose Foundation has no refresh container, so this is built from
 * `nestedScroll`: overscroll at the top of the child is absorbed, dragging the
 * content down and revealing a Fluent spinner in the top gutter. Releasing past
 * the threshold fires [onRefresh]; the indicator stays pinned while
 * [isRefreshing] is true and the content settles back when it completes.
 */
@Composable
fun FluentPullToRefresh(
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
                    .padding(top = FluentTokens.Spacing.SM),
                contentAlignment = Alignment.Center,
            ) {
                FluentProgressIndicator(
                    modifier = Modifier
                        .size(22.dp)
                        .alpha((offset.value / threshold).coerceIn(0f, 1f)),
                    color = FluentTheme.colors.primary,
                    strokeWidth = 2.dp,
                )
            }
        }
    }
}
