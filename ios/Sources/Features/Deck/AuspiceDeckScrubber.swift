import SwiftUI

struct AuspiceDeckScrubber: View {
    let count: Int
    let position: CGFloat
    let palette: AuspicePalette
    let onScrub: (Int) -> Void

    private var progress: CGFloat {
        guard count > 1 else { return 0 }
        return min(1, max(0, position / CGFloat(count - 1)))
    }

    var body: some View {
        VStack(spacing: 5) {
            GeometryReader { geo in
                let width = max(1, geo.size.width)
                let tickCount = 31
                let thumbX = progress * width

                ZStack(alignment: .leading) {
                    HStack(spacing: 0) {
                        ForEach(0..<tickCount, id: \.self) { i in
                            let major = i.isMultiple(of: 5)
                            Rectangle()
                                .fill(major ? palette.inkMuted.opacity(0.75) : palette.hairline)
                                .frame(width: 1, height: major ? 9 : 5)
                            if i < tickCount - 1 {
                                Spacer(minLength: 0)
                            }
                        }
                    }
                    .frame(height: 22)

                    Capsule()
                        .fill(palette.vermilion)
                        .frame(width: 2.5, height: 15)
                        .offset(x: max(0, min(width - 2.5, thumbX - 1.25)))
                }
                .contentShape(Rectangle())
                .gesture(
                    DragGesture(minimumDistance: 0)
                        .onChanged { value in
                            let ratio = min(1, max(0, value.location.x / width))
                            onScrub(Int(round(ratio * CGFloat(count - 1))))
                        }
                )
            }
            .frame(height: 24)

            Text("\(min(count, max(1, Int(round(position)) + 1))) / \(count)")
                .font(.system(size: 10, weight: .medium, design: .monospaced))
                .foregroundStyle(palette.inkMuted)
        }
    }
}
