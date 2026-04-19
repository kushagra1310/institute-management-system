package com.ims.app.ui.theme

import androidx.compose.ui.graphics.Color

// Brand palette
val Primary       = Color(0xFF5C6BC0)
val PrimaryDark   = Color(0xFF3949AB)
val Accent        = Color(0xFF26C6DA)
val Background    = Color(0xFFF0F2F8)
val SurfaceColor  = Color(0xFFFFFFFF)
val ErrorColor    = Color(0xFFEF5350)
val SuccessColor  = Color(0xFF66BB6A)
val WarningColor  = Color(0xFFFFA726)
val TextPrimary   = Color(0xFF1A1D2E)
val TextSecondary = Color(0xFF6B7280)
val DividerColor  = Color(0xFFE5E7EB)

// Subject colors (consistent across timetable + attendance + report)
val SubjectColors = listOf(
    Color(0xFF5C6BC0), // Math    — indigo
    Color(0xFF26C6DA), // Physics — cyan
    Color(0xFFAB47BC), // Chem    — purple
    Color(0xFF26A69A), // English — teal
    Color(0xFFFFA726), // History — orange
    Color(0xFFEF5350)  // CS      — red
)

fun subjectColor(index: Int): Color = SubjectColors[index % SubjectColors.size]
