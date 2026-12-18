import SwiftUI
import UIKit

/// Hardware-feel tactile pill key with 0ms touch-down trigger and physical press travel.
struct PhysicalPillKey: View {
    let label: String
    let palette: AuspicePalette
    let height: CGFloat
    let isAccent: Bool
    let onPress: () -> Void

    @State private var isDown = false
    private let downHaptic = UIImpactFeedbackGenerator(style: .light)

    init(
        label: String,
        palette: AuspicePalette,
        height: CGFloat = 38,
        isAccent: Bool = false,
        onPress: @escaping () -> Void
    ) {
        self.label = label
        self.palette = palette
        self.height = height
        self.isAccent = isAccent
        self.onPress = onPress
    }

    var body: some View {
        let travel: CGFloat = isDown ? 2.2 : 0
        let wall: CGFloat = isDown ? 0.4 : 2.5

        ZStack {
            RoundedRectangle(cornerRadius: 11, style: .continuous)
                .fill(
                    isAccent
                        ? Color(red: 0.50, green: 0.14, blue: 0.09)
                        : (palette.isDark ? Color.black.opacity(0.65) : Color(red: 0.77, green: 0.74, blue: 0.68))
                )
                .frame(height: height)
                .offset(y: wall)

            RoundedRectangle(cornerRadius: 11, style: .continuous)
                .fill(
                    LinearGradient(
                        colors: isAccent
                            ? [palette.vermilion, palette.vermilion.opacity(0.84)]
                            : (palette.isDark
                                ? [Color(red: 0.19, green: 0.184, blue: 0.17), Color(red: 0.135, green: 0.130, blue: 0.12)]
                                : [Color(red: 0.99, green: 0.98, blue: 0.955), Color(red: 0.92, green: 0.895, blue: 0.85)]),
                        startPoint: .top,
                        endPoint: .bottom
                    )
                )
                .frame(height: height)
                .overlay(
                    RoundedRectangle(cornerRadius: 11, style: .continuous)
                        .strokeBorder(
                            LinearGradient(
                                colors: [
                                    Color.white.opacity(isDown ? 0.06 : (palette.isDark ? 0.12 : 0.75)),
                                    Color.black.opacity(0.10)
                                ],
                                startPoint: .top,
                                endPoint: .bottom
                            ),
                            lineWidth: 0.8
                        )
                )
                .overlay(
                    Text(label)
                        .font(.system(size: 12, weight: isAccent ? .semibold : .medium))
                        .foregroundStyle(isAccent ? .white : palette.inkSecondary)
                )
                .shadow(color: palette.shadowColor.opacity(isDown ? 0.2 : 0.75), radius: isDown ? 1 : 4, y: isDown ? 0.5 : 2.5)
                .offset(y: travel)
        }
        .frame(maxWidth: .infinity)
        .frame(height: height + 4)
        .contentShape(Rectangle())
        .gesture(
            DragGesture(minimumDistance: 0)
                .onChanged { _ in
                    if !isDown {
                        isDown = true
                        downHaptic.impactOccurred(intensity: 0.75)
                        onPress()
                    }
                }
                .onEnded { _ in
                    isDown = false
                }
        )
        .animation(.interactiveSpring(response: 0.12, dampingFraction: 0.75), value: isDown)
    }
}
