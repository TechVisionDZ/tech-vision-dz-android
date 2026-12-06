package com.techvisiondz.app.core.ui.harmony

import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.TextUnit

/**
 * Harmony text primitive.
 *
 * Draws through [BasicText] (Compose Foundation only) with the active Harmony
 * type ramp as the default style. The parameter surface stays small so screens
 * describe intent (`style = HarmonyTheme.typography.bodyMedium`) and never reach
 * for a Material text implementation.
 */
@Composable
fun HarmonyText(
    text: String,
    modifier: Modifier = Modifier,
    color: Color = Color.Unspecified,
    style: TextStyle = HarmonyTheme.typography.bodyMedium,
    fontSize: TextUnit? = null,
    fontWeight: FontWeight? = null,
    textAlign: TextAlign? = null,
    maxLines: Int = Int.MAX_VALUE,
    overflow: TextOverflow = TextOverflow.Clip,
) {
    HarmonyTextInternal(
        text = AnnotatedString(text),
        modifier = modifier,
        color = color,
        style = style,
        fontSize = fontSize,
        fontWeight = fontWeight,
        textAlign = textAlign,
        maxLines = maxLines,
        overflow = overflow,
    )
}

@Composable
fun HarmonyText(
    text: AnnotatedString,
    modifier: Modifier = Modifier,
    color: Color = Color.Unspecified,
    style: TextStyle = HarmonyTheme.typography.bodyMedium,
    fontSize: TextUnit? = null,
    fontWeight: FontWeight? = null,
    textAlign: TextAlign? = null,
    maxLines: Int = Int.MAX_VALUE,
    overflow: TextOverflow = TextOverflow.Clip,
) {
    HarmonyTextInternal(
        text = text,
        modifier = modifier,
        color = color,
        style = style,
        fontSize = fontSize,
        fontWeight = fontWeight,
        textAlign = textAlign,
        maxLines = maxLines,
        overflow = overflow,
    )
}

@Composable
private fun HarmonyTextInternal(
    text: AnnotatedString,
    modifier: Modifier,
    color: Color,
    style: TextStyle,
    fontSize: TextUnit?,
    fontWeight: FontWeight?,
    textAlign: TextAlign?,
    maxLines: Int,
    overflow: TextOverflow,
) {
    var resolved = style
    if (fontSize != null) resolved = resolved.copy(fontSize = fontSize)
    if (fontWeight != null) resolved = resolved.copy(fontWeight = fontWeight)
    if (textAlign != null) resolved = resolved.copy(textAlign = textAlign)
    if (color != Color.Unspecified) resolved = resolved.copy(color = color)

    BasicText(
        text = text,
        modifier = modifier,
        style = resolved,
        overflow = overflow,
        maxLines = maxLines,
    )
}
