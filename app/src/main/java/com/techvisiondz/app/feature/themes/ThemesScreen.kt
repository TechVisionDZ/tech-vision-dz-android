package com.techvisiondz.app.feature.themes

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.techvisiondz.app.R
import com.techvisiondz.app.core.theme.SeasonalColorSchemes
import com.techvisiondz.app.core.theme.ThemeCatalog
import com.techvisiondz.app.core.theme.ThemeCategory
import com.techvisiondz.app.core.theme.ThemeDefinition
import com.techvisiondz.app.core.theme.ThemeId
import com.techvisiondz.app.core.theme.ThemeSchedule
import com.techvisiondz.app.core.theme.rememberActiveSeasonalTheme
import com.techvisiondz.app.core.ui.components.BackTopBarScreen
import com.techvisiondz.app.core.ui.components.SectionHeader
import com.techvisiondz.app.core.ui.fluent2.FluentButton
import com.techvisiondz.app.core.ui.fluent2.FluentChip
import com.techvisiondz.app.core.ui.fluent2.FluentSnackbarHost
import com.techvisiondz.app.core.ui.fluent2.FluentSnackbarHostState
import com.techvisiondz.app.core.ui.fluent2.FluentSurface
import com.techvisiondz.app.core.ui.fluent2.FluentSwitch
import com.techvisiondz.app.core.ui.fluent2.FluentText
import com.techvisiondz.app.core.ui.fluent2.FluentTheme
import com.techvisiondz.app.feature.settings.SettingsViewModel
import com.techvisiondz.app.ui.theme.TechVisionSpacing
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import kotlinx.coroutines.launch

/**
 * Themes Center: gallery + live preview + manual/automatic control.
 *
 * The screen reads the shared [SettingsViewModel] used by the root theme, so
 * applying a theme recolors the app immediately (including this screen) with no
 * app restart. Scheduling itself lives in the pure
 * [com.techvisiondz.app.core.theme.ThemeSchedule] / [ThemeActivation] layer.
 */
@Composable
fun ThemesScreen(
    viewModel: SettingsViewModel,
    onBack: () -> Unit,
) {
    val state by viewModel.uiState.collectAsState()
    val activeTheme = rememberActiveSeasonalTheme(
        automaticEnabled = state.automaticThemeEnabled,
        selectedTheme = state.selectedSeasonalTheme,
    )
    val snackbarHostState = remember { FluentSnackbarHostState() }
    val scope = rememberCoroutineScope()
    val resources = LocalResources.current

    val activeName = stringResource(ThemeCatalog.definition(activeTheme).nameRes)
    val automaticOnMessage = stringResource(R.string.themes_auto_enabled_snackbar)
    val defaultRestoredMessage = stringResource(R.string.themes_default_restored_snackbar)

    val applyTheme: (ThemeId) -> Unit = { id ->
        viewModel.selectSeasonalTheme(id.takeIf { it != ThemeId.DEFAULT })
        val name = resources.getString(ThemeCatalog.definition(id).nameRes)
        val message = resources.getString(R.string.themes_applied_snackbar, name)
        scope.launch { snackbarHostState.showSnackbar(message) }
    }

    BackTopBarScreen(
        title = stringResource(R.string.themes_title),
        onBack = onBack,
        snackbarHost = { FluentSnackbarHost(hostState = snackbarHostState) },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = TechVisionSpacing.Lg)
                .padding(top = TechVisionSpacing.Xl, bottom = TechVisionSpacing.Xl),
        ) {
            FluentText(
                text = stringResource(R.string.themes_subtitle),
                style = FluentTheme.typography.bodyMedium,
                color = FluentTheme.colors.onSurfaceVariant,
            )

            Spacer(modifier = Modifier.height(TechVisionSpacing.Xl))

            AutomaticCard(
                automaticEnabled = state.automaticThemeEnabled,
                activeTheme = activeTheme,
                onToggle = { enabled ->
                    if (enabled) {
                        viewModel.useAutomaticThemes()
                        scope.launch { snackbarHostState.showSnackbar(automaticOnMessage) }
                    } else {
                        // Keep the current look by turning it into a manual pick.
                        viewModel.selectSeasonalTheme(
                            activeTheme.takeIf { it != ThemeId.DEFAULT },
                        )
                    }
                },
            )

            Spacer(modifier = Modifier.height(TechVisionSpacing.Xl))

            SectionHeader(title = stringResource(R.string.themes_preview))
            Spacer(modifier = Modifier.height(TechVisionSpacing.Md))
            LivePreview(
                activeName = activeName,
                activeTheme = activeTheme,
            )

            Spacer(modifier = Modifier.height(TechVisionSpacing.Xl))

            SectionHeader(title = stringResource(R.string.themes_manual_section))
            Spacer(modifier = Modifier.height(TechVisionSpacing.Sm))
            FluentText(
                text = stringResource(R.string.themes_manual_hint),
                style = FluentTheme.typography.bodySmall,
                color = FluentTheme.colors.onSurfaceVariant,
            )
            Spacer(modifier = Modifier.height(TechVisionSpacing.Md))
            ThemeGallery(
                activeTheme = activeTheme,
                automaticEnabled = state.automaticThemeEnabled,
                onSelect = applyTheme,
            )

            Spacer(modifier = Modifier.height(TechVisionSpacing.Lg))

            FluentButton(
                text = stringResource(R.string.themes_restore_default),
                onClick = {
                    viewModel.restoreDefaultTheme()
                    scope.launch { snackbarHostState.showSnackbar(defaultRestoredMessage) }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("themes_restore_default"),
                isGradient = false,
            )

            Spacer(modifier = Modifier.height(TechVisionSpacing.Md))

            FluentText(
                text = stringResource(R.string.themes_pack_note),
                style = FluentTheme.typography.bodySmall,
                color = FluentTheme.colors.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun AutomaticCard(
    automaticEnabled: Boolean,
    activeTheme: ThemeId,
    onToggle: (Boolean) -> Unit,
) {
    val zone = java.time.ZoneId.systemDefault()
    val transition = remember(automaticEnabled, activeTheme) {
        ThemeSchedule.nextTransition(LocalDate.now(zone))
    }
    val locale = LocalConfiguration.current.locales[0]
    val formatter = remember(locale) {
        DateTimeFormatter.ofLocalizedDate(FormatStyle.MEDIUM).withLocale(locale)
    }
    val activeName = stringResource(ThemeCatalog.definition(activeTheme).nameRes)

    FluentSurface(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("themes_automatic_card"),
        shape = FluentTheme.shapes.medium,
        color = FluentTheme.colors.surfaceContainerLow,
        border = BorderStroke(1.dp, FluentTheme.colors.outlineVariant),
    ) {
        Column(modifier = Modifier.padding(TechVisionSpacing.Lg)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    FluentText(
                        text = stringResource(R.string.themes_automatic_title),
                        style = FluentTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                    )
                    Spacer(modifier = Modifier.height(TechVisionSpacing.Xs))
                    FluentText(
                        text = stringResource(R.string.themes_automatic_subtitle),
                        style = FluentTheme.typography.bodySmall,
                        color = FluentTheme.colors.onSurfaceVariant,
                    )
                }
                Spacer(modifier = Modifier.width(TechVisionSpacing.Md))
                FluentSwitch(
                    checked = automaticEnabled,
                    onCheckedChange = onToggle,
                    modifier = Modifier.testTag("themes_automatic_switch"),
                )
            }

            Spacer(modifier = Modifier.height(TechVisionSpacing.Md))

            FluentText(
                text = stringResource(R.string.themes_active_now, activeName),
                style = FluentTheme.typography.bodyMedium,
                fontWeight = FontWeight.Bold,
                color = FluentTheme.colors.primary,
            )

            Spacer(modifier = Modifier.height(TechVisionSpacing.Xs))

            FluentText(
                text = if (transition == null) {
                    stringResource(R.string.themes_no_upcoming)
                } else {
                    stringResource(
                        R.string.themes_next_change,
                        formatter.format(transition.date),
                        stringResource(ThemeCatalog.definition(transition.themeId).nameRes),
                    )
                },
                style = FluentTheme.typography.bodySmall,
                color = FluentTheme.colors.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun LivePreview(
    activeName: String,
    activeTheme: ThemeId,
) {
    val dark = FluentTheme.colors.isDark
    val scheme = SeasonalColorSchemes.schemeFor(activeTheme, dark)

    FluentSurface(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("themes_preview_card"),
        shape = FluentTheme.shapes.medium,
        color = FluentTheme.colors.surfaceContainerLow,
        border = BorderStroke(1.dp, FluentTheme.colors.outlineVariant),
    ) {
        Column(modifier = Modifier.padding(TechVisionSpacing.Lg)) {
            FluentText(
                text = stringResource(R.string.themes_preview_body),
                style = FluentTheme.typography.bodySmall,
                color = FluentTheme.colors.onSurfaceVariant,
            )
            Spacer(modifier = Modifier.height(TechVisionSpacing.Md))
            Row(horizontalArrangement = Arrangement.spacedBy(TechVisionSpacing.Sm)) {
                SchemeSwatch(scheme.primary)
                SchemeSwatch(scheme.secondary)
                SchemeSwatch(scheme.tertiary)
            }
            Spacer(modifier = Modifier.height(TechVisionSpacing.Md))
            Row(
                horizontalArrangement = Arrangement.spacedBy(TechVisionSpacing.Md),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                FluentButton(
                    text = stringResource(R.string.themes_preview_action),
                    onClick = {},
                    modifier = Modifier.weight(1f),
                    isGradient = true,
                )
                FluentChip(
                    label = activeName,
                    selected = true,
                    onClick = {},
                )
            }
        }
    }
}

@Composable
private fun SchemeSwatch(color: androidx.compose.ui.graphics.Color) {
    Box(
        modifier = Modifier
            .size(28.dp)
            .clip(CircleShape)
            .background(color),
    )
}

@Composable
private fun ThemeGallery(
    activeTheme: ThemeId,
    automaticEnabled: Boolean,
    onSelect: (ThemeId) -> Unit,
) {
    val currentDark = FluentTheme.colors.isDark
    var selectedCategory by androidx.compose.runtime.remember {
        androidx.compose.runtime.mutableStateOf<ThemeCategory?>(null)
    }

    Column {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(TechVisionSpacing.Sm),
        ) {
            ThemeCategory.entries.forEach { category ->
                FluentChip(
                    label = stringResource(category.nameRes()),
                    selected = selectedCategory == category,
                    onClick = {
                        selectedCategory = if (selectedCategory == category) null else category
                    },
                )
            }
        }

        Spacer(modifier = Modifier.height(TechVisionSpacing.Md))

        ThemeRow(
            definition = ThemeCatalog.defaultTheme,
            active = activeTheme == ThemeId.DEFAULT,
            automaticEnabled = automaticEnabled,
            currentDark = currentDark,
            onSelect = { onSelect(ThemeId.DEFAULT) },
        )

        ThemeCatalog.themes
            .filter { selectedCategory == null || it.category == selectedCategory }
            .forEach { definition ->
                Spacer(modifier = Modifier.height(TechVisionSpacing.Sm))
                ThemeRow(
                    definition = definition,
                    active = activeTheme == definition.id,
                    automaticEnabled = automaticEnabled,
                    currentDark = currentDark,
                    onSelect = { onSelect(definition.id) },
                )
            }
    }
}

@Composable
private fun ThemeRow(
    definition: ThemeDefinition,
    active: Boolean,
    automaticEnabled: Boolean,
    currentDark: Boolean,
    onSelect: () -> Unit,
) {
    val scheme = SeasonalColorSchemes.schemeFor(definition.id, currentDark)

    FluentSurface(
        onClick = onSelect,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("theme_row_${definition.id.storageKey}"),
        shape = FluentTheme.shapes.medium,
        color = if (active) {
            FluentTheme.colors.primaryContainer
        } else {
            FluentTheme.colors.surfaceContainerLow
        },
        border = BorderStroke(
            1.dp,
            if (active) FluentTheme.colors.primary else FluentTheme.colors.outlineVariant,
        ),
    ) {
        Row(
            modifier = Modifier.padding(TechVisionSpacing.Md),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(scheme.primaryContainer),
                contentAlignment = Alignment.Center,
            ) {
                FluentText(
                    text = definition.glyph,
                    style = FluentTheme.typography.titleMedium,
                    color = scheme.onPrimaryContainer,
                    fontSize = 22.sp,
                )
            }

            Spacer(modifier = Modifier.width(TechVisionSpacing.Md))

            Column(modifier = Modifier.weight(1f)) {
                FluentText(
                    text = stringResource(definition.nameRes),
                    style = FluentTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = if (active) {
                        FluentTheme.colors.onPrimaryContainer
                    } else {
                        FluentTheme.colors.onSurface
                    },
                )
                Spacer(modifier = Modifier.height(TechVisionSpacing.Xs))
                FluentText(
                    text = stringResource(definition.descriptionRes),
                    style = FluentTheme.typography.bodySmall,
                    color = if (active) {
                        FluentTheme.colors.onPrimaryContainer.copy(alpha = 0.8f)
                    } else {
                        FluentTheme.colors.onSurfaceVariant
                    },
                    maxLines = 2,
                )
            }

            if (active) {
                Spacer(modifier = Modifier.width(TechVisionSpacing.Sm))
                FluentChip(
                    label = stringResource(R.string.themes_active),
                    selected = true,
                    onClick = {},
                )
            }
        }
    }
}

private fun ThemeCategory.nameRes(): Int = when (this) {
    ThemeCategory.NATIONAL -> R.string.themes_category_national
    ThemeCategory.RELIGIOUS -> R.string.themes_category_religious
    ThemeCategory.INTERNATIONAL -> R.string.themes_category_international
    ThemeCategory.SEASONAL -> R.string.themes_category_seasonal
    ThemeCategory.TECHNOLOGY -> R.string.themes_category_technology
}
