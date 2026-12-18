import SwiftUI

struct CompactKeyboardView: View {
    let palette: AuspicePalette
    let onKey: (BBKKey) -> Void

    private static let rows: [[(String, BBKKey)]] = [
        [("1", .num1), ("2", .num2), ("3", .num3), ("4", .num4), ("5", .num5), ("6", .num6), ("7", .num7), ("8", .num8), ("9", .num9), ("0", .num0)],
        [("Q", .q), ("W", .w), ("E", .e), ("R", .r), ("T", .t), ("Y", .y), ("U", .u), ("I", .i), ("O", .o), ("P", .p)],
        [("A", .a), ("S", .s), ("D", .d), ("F", .f), ("G", .g), ("H", .h), ("J", .j), ("K", .k), ("L", .l)],
        [("中英", .zy), ("Z", .z), ("X", .x), ("C", .c), ("V", .v), ("B", .b), ("N", .n), ("M", .m), ("删", .del)],
        [("跳出", .exit), ("上页", .pgUp), ("↑", .up), ("↓", .down), ("←", .left), ("→", .right), ("空格", .space), ("输入", .enter)]
    ]

    var body: some View {
        VStack(spacing: 5) {
            ForEach(0..<Self.rows.count, id: \.self) { rowIdx in
                HStack(spacing: 4) {
                    ForEach(0..<Self.rows[rowIdx].count, id: \.self) { colIdx in
                        let item = Self.rows[rowIdx][colIdx]
                        PhysicalPillKey(
                            label: item.0,
                            palette: palette,
                            height: 38,
                            isAccent: item.1 == .enter
                        ) {
                            onKey(item.1)
                        }
                    }
                }
            }
        }
        .padding(10)
        .background(palette.surface, in: RoundedRectangle(cornerRadius: 18, style: .continuous))
        .overlay(
            RoundedRectangle(cornerRadius: 18, style: .continuous)
                .strokeBorder(palette.hairline, lineWidth: 0.5)
        )
    }
}
