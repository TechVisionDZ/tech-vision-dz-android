package com.techvisiondz.app.core.ui.fluent2

import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import com.techvisiondz.app.R

/**
 * Brand typeface: IBM Plex Sans Arabic, the same family the production website
 * renders. Fluent 2 is distributed with Segoe UI, but the app keeps its brand
 * family and applies the Fluent 2 type ramp on top of it so Arabic and Latin
 * text share one shape while the metrics (caption → display) are Fluent's.
 */
val FluentFontFamily = FontFamily(
    Font(R.font.ibm_plex_sans_arabic_regular, FontWeight.Normal),
    Font(R.font.ibm_plex_sans_arabic_medium, FontWeight.Medium),
    Font(R.font.ibm_plex_sans_arabic_semibold, FontWeight.SemiBold),
    Font(R.font.ibm_plex_sans_arabic_bold, FontWeight.Bold),
)
