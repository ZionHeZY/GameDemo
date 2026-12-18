import SwiftUI

/// Auspice-inspired warm paper (light) & obsidian ink (dark) design tokens.
struct AuspicePalette {
    let isDark: Bool

    var canvas: Color {
        isDark ? Color(red: 0.075, green: 0.073, blue: 0.067) : Color(red: 0.918, green: 0.894, blue: 0.847)
    }

    var surface: Color {
        isDark ? Color(red: 0.114, green: 0.110, blue: 0.100) : Color(red: 0.965, green: 0.949, blue: 0.914)
    }

    var well: Color {
        isDark ? Color(red: 0.155, green: 0.150, blue: 0.137) : Color(red: 0.886, green: 0.859, blue: 0.808)
    }

    var keyCap: Color {
        isDark ? Color(red: 0.165, green: 0.160, blue: 0.146) : Color(red: 0.980, green: 0.968, blue: 0.942)
    }

    var ink: Color {
        isDark ? Color(red: 0.935, green: 0.918, blue: 0.878) : Color(red: 0.125, green: 0.114, blue: 0.098)
    }

    var inkSecondary: Color {
        isDark ? Color(red: 0.560, green: 0.535, blue: 0.490) : Color(red: 0.485, green: 0.458, blue: 0.412)
    }

    var inkMuted: Color {
        isDark ? Color(red: 0.360, green: 0.345, blue: 0.315) : Color(red: 0.660, green: 0.630, blue: 0.578)
    }

    var vermilion: Color {
        isDark ? Color(red: 0.835, green: 0.305, blue: 0.196) : Color(red: 0.765, green: 0.235, blue: 0.173)
    }

    var vermilionSoft: Color {
        vermilion.opacity(isDark ? 0.18 : 0.11)
    }

    var hairline: Color {
        isDark ? Color(red: 1.0, green: 0.96, blue: 0.88).opacity(0.085) : Color.black.opacity(0.07)
    }

    var shadowColor: Color {
        isDark ? Color.black.opacity(0.55) : Color(red: 0.32, green: 0.27, blue: 0.18).opacity(0.11)
    }

    var lcdBezel: Color {
        isDark ? Color(red: 0.065, green: 0.063, blue: 0.058) : Color(red: 0.855, green: 0.828, blue: 0.776)
    }
}
