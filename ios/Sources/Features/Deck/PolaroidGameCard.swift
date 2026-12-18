import SwiftUI

struct PolaroidGameCard: View {
    let game: BBKGameItem
    let index: Int
    let palette: AuspicePalette
    let hasDot: Bool
    let isFocused: Bool

    private var glyphKind: PixelGlyphKind {
        game.glyphKind(fallbackIndex: index)
    }

    private var paperTop: Color {
        palette.isDark
            ? Color(red: 0.960, green: 0.942, blue: 0.905)
            : Color(red: 0.996, green: 0.988, blue: 0.968)
    }

    private var paperBottom: Color {
        palette.isDark
            ? Color(red: 0.915, green: 0.892, blue: 0.848)
            : Color(red: 0.962, green: 0.948, blue: 0.918)
    }

    private var paperInk: Color {
        Color(red: 0.125, green: 0.114, blue: 0.098)
    }

    private var artBackground: Color {
        switch glyphKind {
        case .tower:    return Color(red: 0.118, green: 0.114, blue: 0.106)
        case .sword:    return Color(red: 0.135, green: 0.122, blue: 0.118)
        case .castle:   return Color(red: 0.115, green: 0.130, blue: 0.126)
        case .mountain: return Color(red: 0.118, green: 0.126, blue: 0.145)
        case .book:     return Color(red: 0.140, green: 0.135, blue: 0.120)
        case .crest:    return Color(red: 0.124, green: 0.120, blue: 0.114)
        case .spark:    return Color(red: 0.120, green: 0.128, blue: 0.122)
        }
    }

    var body: some View {
        VStack(alignment: .leading, spacing: 0) {
            ZStack {
                RoundedRectangle(cornerRadius: 6, style: .continuous)
                    .fill(artBackground)

                PixelCoverGlyph(kind: glyphKind, accent: palette.vermilion)
                    .padding(18)

                LinearGradient(
                    colors: [Color.white.opacity(0.09), Color.clear, Color.black.opacity(0.16)],
                    startPoint: .topLeading,
                    endPoint: .bottomTrailing
                )
                .clipShape(RoundedRectangle(cornerRadius: 6, style: .continuous))
            }
            .aspectRatio(1.0, contentMode: .fit)
            .overlay(
                RoundedRectangle(cornerRadius: 6, style: .continuous)
                    .strokeBorder(Color.black.opacity(0.14), lineWidth: 0.5)
            )
            .padding(.top, 9)
            .padding(.horizontal, 9)

            Spacer(minLength: 8)

            HStack(alignment: .center, spacing: 6) {
                Text(game.name)
                    .font(.system(size: 14, weight: .semibold, design: .serif))
                    .foregroundStyle(paperInk)
                    .lineLimit(1)
                    .minimumScaleFactor(0.75)

                Spacer(minLength: 4)

                Circle()
                    .fill(hasDot ? palette.vermilion : paperInk.opacity(0.15))
                    .frame(width: 6, height: 6)
            }
            .padding(.horizontal, 12)
            .padding(.bottom, 13)
        }
        .background(
            RoundedRectangle(cornerRadius: 12, style: .continuous)
                .fill(LinearGradient(colors: [paperTop, paperBottom], startPoint: .top, endPoint: .bottom))
        )
        .overlay(
            RoundedRectangle(cornerRadius: 12, style: .continuous)
                .strokeBorder(Color.white.opacity(0.65), lineWidth: 0.6)
        )
        .shadow(
            color: Color.black.opacity(palette.isDark ? (isFocused ? 0.62 : 0.40) : (isFocused ? 0.22 : 0.12)),
            radius: isFocused ? 18 : 9,
            x: 0,
            y: isFocused ? 11 : 5
        )
    }
}
