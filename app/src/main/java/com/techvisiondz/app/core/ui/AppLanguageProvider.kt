package com.techvisiondz.app.core.ui

import android.annotation.SuppressLint
import android.content.res.Configuration
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.unit.LayoutDirection
import com.techvisiondz.app.core.settings.AppLanguage
import java.util.Locale

/**
 * Applies the selected UI language to the whole subtree **without** recreating
 * the activity or the navigation stack.
 *
 * [LocalContext] is deliberately left untouched: it must stay the Activity so
 * Activity-dependent APIs (`rememberLauncherForActivityResult`,
 * `startActivity`, share choosers, …) keep working. Localisation is provided
 * through [LocalConfiguration] and [LocalResources] instead — Compose 1.12's
 * `stringResource` resolves through `LocalResources`, so every string below
 * sees the selected language.
 *
 * The layout direction follows the language (RTL for Arabic, LTR for English)
 * via [LocalLayoutDirection], so Arabic stays right-to-left and English
 * left-to-right even when the device locale differs.
 *
 * All three locals are pure composition data: no activity finish/start, no
 * saved state loss, and existing ViewModels / navigation survive the switch.
 */
@SuppressLint("AppBundleLocaleChanges")
@Composable
fun ProvideAppLanguage(
    language: AppLanguage,
    content: @Composable () -> Unit,
) {
    val context = LocalContext.current
    val baseConfiguration = LocalConfiguration.current
    val localizedContext = remember(context, baseConfiguration, language) {
        context.createConfigurationContext(
            Configuration(baseConfiguration).apply {
                setLocale(Locale.forLanguageTag(language.code))
            },
        )
    }

    CompositionLocalProvider(
        LocalConfiguration provides localizedContext.resources.configuration,
        LocalResources provides localizedContext.resources,
        LocalLayoutDirection provides
            if (language.isRtl) LayoutDirection.Rtl else LayoutDirection.Ltr,
        content = content,
    )
}
