package com.disinidev.nyambung.core.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.sp
import com.disinidev.nyambung.R

val urbanistFontFamily =
    FontFamily(
        Font(R.font.urbanist_regular, FontWeight.Normal),
        Font(R.font.urbanist_medium, FontWeight.Medium),
        Font(R.font.urbanist_semibold, FontWeight.SemiBold),
        Font(R.font.urbanist_bold, FontWeight.Bold),
        Font(R.font.urbanist_extrabold, FontWeight.ExtraBold),
    )

private val materialDefaultTypography = Typography()

private fun TextStyle.inUrbanist(): TextStyle = copy(fontFamily = urbanistFontFamily)

private fun TextStyle.inUrbanist(
    fontSize: TextUnit,
    lineHeight: TextUnit,
    fontWeight: FontWeight,
): TextStyle =
    copy(
        fontFamily = urbanistFontFamily,
        fontSize = fontSize,
        lineHeight = lineHeight,
        fontWeight = fontWeight,
        letterSpacing = 0.sp,
    )

internal val nyambungTypography =
    with(materialDefaultTypography) {
        Typography(
            displayLarge = displayLarge.inUrbanist(),
            displayMedium = displayMedium.inUrbanist(45.sp, 52.sp, FontWeight.ExtraBold),
            displaySmall = displaySmall.inUrbanist(),
            headlineLarge = headlineLarge.inUrbanist(),
            headlineMedium = headlineMedium.inUrbanist(28.sp, 36.sp, FontWeight.ExtraBold),
            headlineSmall = headlineSmall.inUrbanist(24.sp, 32.sp, FontWeight.Bold),
            titleLarge = titleLarge.inUrbanist(22.sp, 28.sp, FontWeight.Bold),
            titleMedium = titleMedium.inUrbanist(18.sp, 24.sp, FontWeight.SemiBold),
            titleSmall = titleSmall.inUrbanist(),
            bodyLarge = bodyLarge.inUrbanist(16.sp, 24.sp, FontWeight.Normal),
            bodyMedium = bodyMedium.inUrbanist(14.sp, 20.sp, FontWeight.Normal),
            bodySmall = bodySmall.inUrbanist(14.sp, 20.sp, FontWeight.Normal),
            labelLarge = labelLarge.inUrbanist(16.sp, 20.sp, FontWeight.Bold),
            labelMedium = labelMedium.inUrbanist(14.sp, 18.sp, FontWeight.SemiBold),
            labelSmall = labelSmall.inUrbanist(14.sp, 18.sp, FontWeight.SemiBold),
        )
    }
