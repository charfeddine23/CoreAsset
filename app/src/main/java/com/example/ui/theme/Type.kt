package com.example.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.example.R

val CairoFontFamily = FontFamily(
    Font(R.font.cairo, FontWeight.Normal),
    Font(R.font.cairo, FontWeight.Medium),
    Font(R.font.cairo, FontWeight.SemiBold),
    Font(R.font.cairo, FontWeight.Bold)
)

val PlusJakartaFontFamily = FontFamily(
    Font(R.font.plus_jakarta_sans, FontWeight.Normal),
    Font(R.font.plus_jakarta_sans, FontWeight.Medium),
    Font(R.font.plus_jakarta_sans, FontWeight.SemiBold),
    Font(R.font.plus_jakarta_sans, FontWeight.Bold)
)

@Composable
fun rememberAdaptiveTypography(): Typography {
    val displaySize = spResource(R.dimen.text_display_small)
    val displayLine = spResource(R.dimen.text_display_small_line)
    val headlineMedSize = spResource(R.dimen.text_headline_medium)
    val headlineMedLine = spResource(R.dimen.text_headline_medium_line)
    val headlineSmallSize = spResource(R.dimen.text_headline_small)
    val headlineSmallLine = spResource(R.dimen.text_headline_small_line)
    val titleLargeSize = spResource(R.dimen.text_title_large)
    val titleLargeLine = spResource(R.dimen.text_title_large_line)
    val titleMedSize = spResource(R.dimen.text_title_medium)
    val titleMedLine = spResource(R.dimen.text_title_medium_line)
    val titleSmallSize = spResource(R.dimen.text_title_small)
    val titleSmallLine = spResource(R.dimen.text_title_small_line)
    val bodyLargeSize = spResource(R.dimen.text_body_large)
    val bodyLargeLine = spResource(R.dimen.text_body_large_line)
    val bodyMedSize = spResource(R.dimen.text_body_medium)
    val bodyMedLine = spResource(R.dimen.text_body_medium_line)
    val bodySmallSize = spResource(R.dimen.text_body_small)
    val bodySmallLine = spResource(R.dimen.text_body_small_line)
    val labelLargeSize = spResource(R.dimen.text_label_large)
    val labelLargeLine = spResource(R.dimen.text_label_large_line)
    val labelMedSize = spResource(R.dimen.text_label_medium)
    val labelMedLine = spResource(R.dimen.text_label_medium_line)
    val labelSmallSize = spResource(R.dimen.text_label_small)
    val labelSmallLine = spResource(R.dimen.text_label_small_line)

    return remember(
        displaySize,
        headlineMedSize,
        headlineSmallSize,
        titleLargeSize,
        bodyMedSize
    ) {
        Typography(
            displaySmall = TextStyle(
                fontFamily = PlusJakartaFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = displaySize,
                lineHeight = displayLine,
                letterSpacing = (-0.5).sp
            ),
            headlineMedium = TextStyle(
                fontFamily = CairoFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = headlineMedSize,
                lineHeight = headlineMedLine,
                letterSpacing = (-0.25).sp
            ),
            headlineSmall = TextStyle(
                fontFamily = CairoFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = headlineSmallSize,
                lineHeight = headlineSmallLine
            ),
            titleLarge = TextStyle(
                fontFamily = CairoFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = titleLargeSize,
                lineHeight = titleLargeLine
            ),
            titleMedium = TextStyle(
                fontFamily = CairoFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = titleMedSize,
                lineHeight = titleMedLine
            ),
            titleSmall = TextStyle(
                fontFamily = CairoFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = titleSmallSize,
                lineHeight = titleSmallLine
            ),
            bodyLarge = TextStyle(
                fontFamily = CairoFontFamily,
                fontWeight = FontWeight.Normal,
                fontSize = bodyLargeSize,
                lineHeight = bodyLargeLine
            ),
            bodyMedium = TextStyle(
                fontFamily = CairoFontFamily,
                fontWeight = FontWeight.Normal,
                fontSize = bodyMedSize,
                lineHeight = bodyMedLine
            ),
            bodySmall = TextStyle(
                fontFamily = CairoFontFamily,
                fontWeight = FontWeight.Normal,
                fontSize = bodySmallSize,
                lineHeight = bodySmallLine
            ),
            labelLarge = TextStyle(
                fontFamily = CairoFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = labelLargeSize,
                lineHeight = labelLargeLine
            ),
            labelMedium = TextStyle(
                fontFamily = CairoFontFamily,
                fontWeight = FontWeight.Medium,
                fontSize = labelMedSize,
                lineHeight = labelMedLine
            ),
            labelSmall = TextStyle(
                fontFamily = CairoFontFamily,
                fontWeight = FontWeight.Medium,
                fontSize = labelSmallSize,
                lineHeight = labelSmallLine
            )
        )
    }
}
