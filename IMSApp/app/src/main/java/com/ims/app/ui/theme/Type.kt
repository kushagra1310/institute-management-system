package com.ims.app.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

// Inter is bundled via downloadable fonts — fallback to system sans-serif
val InterFamily = FontFamily.Default

val IMSTypography = Typography(
    headlineLarge  = TextStyle(fontFamily = InterFamily, fontWeight = FontWeight.Bold,   fontSize = 24.sp, color = TextPrimary),
    headlineMedium = TextStyle(fontFamily = InterFamily, fontWeight = FontWeight.SemiBold, fontSize = 20.sp, color = TextPrimary),
    titleMedium    = TextStyle(fontFamily = InterFamily, fontWeight = FontWeight.SemiBold, fontSize = 16.sp, color = TextPrimary),
    bodyLarge      = TextStyle(fontFamily = InterFamily, fontWeight = FontWeight.Normal,  fontSize = 16.sp, color = TextPrimary),
    bodyMedium     = TextStyle(fontFamily = InterFamily, fontWeight = FontWeight.Normal,  fontSize = 14.sp, color = TextSecondary),
    labelMedium    = TextStyle(fontFamily = InterFamily, fontWeight = FontWeight.Medium,  fontSize = 12.sp),
    labelSmall     = TextStyle(fontFamily = InterFamily, fontWeight = FontWeight.Normal,  fontSize = 11.sp, color = TextSecondary),
)
