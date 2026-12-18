package com.gamedemo.bbk4980.ui.theme

import androidx.compose.ui.graphics.Color

data class AuspicePalette(val isDark: Boolean) {
    val canvas = if (isDark) Color(0xFF131311) else Color(0xFFEAE4D8)
    val surface = if (isDark) Color(0xFF1D1C19) else Color(0xFFF6F2E9)
    val well = if (isDark) Color(0xFF272623) else Color(0xFFE2DBCE)
    val keyCap = if (isDark) Color(0xFF2A2925) else Color(0xFFFAF7F0)
    val ink = if (isDark) Color(0xFFEFEAE0) else Color(0xFF201D19)
    val inkSecondary = if (isDark) Color(0xFF8F887D) else Color(0xFF7C7569)
    val inkMuted = if (isDark) Color(0xFF5C5850) else Color(0xFFA8A193)
    val vermilion = if (isDark) Color(0xFFD54E32) else Color(0xFFC33C2C)
    val vermilionSoft = vermilion.copy(alpha = if (isDark) 0.18f else 0.11f)
    val hairline = if (isDark) Color(0xFFFFF5E0).copy(alpha = 0.085f) else Color.Black.copy(alpha = 0.07f)
    val lcdBezel = if (isDark) Color(0xFF10100F) else Color(0xFFDAD3C6)
}
