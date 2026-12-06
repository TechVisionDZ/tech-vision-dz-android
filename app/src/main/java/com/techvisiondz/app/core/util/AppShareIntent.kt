package com.techvisiondz.app.core.util

import android.content.Context
import android.content.Intent

/**
 * Builds the Share App payload: the app name followed by its official web
 * destination. Kept pure so the copy is unit-testable and can never leak
 * internal identifiers.
 */
fun appShareText(appName: String, url: String): String = buildString {
    append(appName.trim())
    append('\n')
    append(url.trim())
}

/**
 * Creates the standard Android `ACTION_SEND` intent (text/plain) used by the
 * native sharesheet. No extra permission is required.
 */
fun createAppShareIntent(appName: String, url: String): Intent =
    Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_TEXT, appShareText(appName, url))
        putExtra(Intent.EXTRA_TITLE, appName.trim())
    }

/**
 * Opens the Android sharesheet so the user can send the official download
 * destination (website / releases page) to any installed app.
 */
fun launchAppShareChooser(
    context: Context,
    appName: String,
    url: String,
    chooserTitle: String? = null,
) {
    val chooser = Intent.createChooser(createAppShareIntent(appName, url), chooserTitle)
    context.startActivity(chooser)
}
