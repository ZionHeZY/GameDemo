import SwiftUI

struct PixelCoverGlyph: View {
    let kind: PixelGlyphKind
    let accent: Color

    private var pattern: [String] {
        switch kind {
        case .tower:
            return [
                "....2....",
                "...222...",
                "..11111..",
                "...101...",
                "..11111..",
                ".1110111.",
                "..11111..",
                ".1110111.",
                "111000111",
            ]
        case .sword:
            return [
                ".......2.",
                "......21.",
                ".....11..",
                "....11...",
                ".1.11....",
                "..11.....",
                ".11.1....",
                "21.......",
                "2........",
            ]
        case .castle:
            return [
                "....2....",
                "....22...",
                "1.1.1.1.1",
                "111111111",
                ".1111111.",
                ".1100011.",
                ".1100011.",
                "111000111",
                "111000111",
            ]
        case .mountain:
            return [
                "......22.",
                "......22.",
                ".........",
                "...1.....",
                "..111....",
                ".11111.1.",
                "111111111",
                "111111111",
                "111111111",
            ]
        case .book:
            return [
                ".1111111.",
                "110000011",
                "110222011",
                "110000011",
                "110111011",
                "110110011",
                "110000011",
                "111111111",
                ".1111111.",
            ]
        case .crest:
            return [
                "....1....",
                "...111...",
                "..11211..",
                ".1122211.",
                "112202211",
                ".1122211.",
                "..11211..",
                "...111...",
                "....1....",
            ]
        case .spark:
            return [
                "....1....",
                "....1....",
                "..1.1.1..",
                "...121...",
                "111222111",
                "...121...",
                "..1.1.1..",
                "....1....",
                "....1....",
            ]
        }
    }

    var body: some View {
        Canvas { ctx, size in
            let rows = pattern.count
            let cols = pattern[0].count
            let cell = min(size.width / CGFloat(cols), size.height / CGFloat(rows))
            let ox = (size.width - cell * CGFloat(cols)) / 2
            let oy = (size.height - cell * CGFloat(rows)) / 2
            let ivory = Color(red: 0.915, green: 0.892, blue: 0.845)

            for (r, line) in pattern.enumerated() {
                for (c, ch) in line.enumerated() where ch == "1" || ch == "2" {
                    let rect = CGRect(
                        x: ox + CGFloat(c) * cell + 0.8,
                        y: oy + CGFloat(r) * cell + 0.8,
                        width: max(1, cell - 1.6),
                        height: max(1, cell - 1.6)
                    )
                    ctx.fill(Path(rect), with: .color(ch == "2" ? accent : ivory))
                }
            }
        }
    }
}
