import SwiftUI
import UIKit

/// Hardware-feel circular keycap: 0ms touch-down trigger, physical travel,
/// recessed socket well, specular rim and shadow collapse.
struct PhysicalCircleKey: View {
    let title: String
    let diameter: CGFloat
    let isPrimary: Bool
    let palette: AuspicePalette
    let onPress: () -> Void

    @State private var isDown = false
    private let downHaptic = UIImpactFeedbackGenerator(style: .rigid)
    private let upHaptic = UIImpactFeedbackGenerator(style: .soft)

    private var capTop: Color {
        if isPrimary {
            return palette.isDark
                ? Color(red: 0.90, green: 0.37, blue: 0.25)
                : Color(red: 0.84, green: 0.29, blue: 0.22)
        }
        return palette.isDark
            ? Color(red: 0.215, green: 0.208, blue: 0.192)
            : Color(red: 0.992, green: 0.984, blue: 0.962)
    }

    private var capBottom: Color {
        if isPrimary {
            return palette.isDark
                ? Color(red: 0.70, green: 0.22, blue: 0.14)
                : Color(red: 0.66, green: 0.17, blue: 0.12)
        }
        return palette.isDark
            ? Color(red: 0.135, green: 0.130, blue: 0.118)
            : Color(red: 0.905, green: 0.882, blue: 0.838)
    }

    private var skirtColor: Color {
        if isPrimary { return Color(red: 0.48, green: 0.12, blue: 0.08) }
        return palette.isDark
            ? Color(red: 0.075, green: 0.072, blue: 0.065)
            : Color(red: 0.76, green: 0.725, blue: 0.665)
    }

    private var wellColor: Color {
        palette.isDark ? Color.black.opacity(0.62) : Color(red: 0.78, green: 0.745, blue: 0.685).opacity(0.65)
    }

    var body: some View {
        let travel: CGFloat = isDown ? 3.5 : 0.0
        let skirtDepth: CGFloat = isDown ? 0.5 : 4.0

        ZStack {
            Circle()
                .fill(wellColor)
                .frame(width: diameter + 6, height: diameter + 6)
                .overlay(
                    Circle()
                        .strokeBorder(
                            LinearGradient(
                                colors: [Color.black.opacity(0.28), Color.white.opacity(palette.isDark ? 0.08 : 0.55)],
                                startPoint: .top,
                                endPoint: .bottom
                            ),
                            lineWidth: 1
                        )
                )

            Circle()
                .fill(skirtColor)
                .frame(width: diameter, height: diameter)
                .offset(y: skirtDepth)
                .shadow(
                    color: isPrimary
                        ? palette.vermilion.opacity(isDown ? 0.10 : (palette.isDark ? 0.36 : 0.28))
                        : Color.black.opacity(isDown ? 0.12 : (palette.isDark ? 0.55 : 0.18)),
                    radius: isDown ? 2 : 10,
                    y: isDown ? 1 : 6
                )

            Circle()
                .fill(
                    LinearGradient(
                        colors: isDown ? [capBottom, capTop] : [capTop, capBottom],
                        startPoint: .top,
                        endPoint: .bottom
                    )
                )
                .frame(width: diameter, height: diameter)
                .overlay(
                    Circle()
                        .strokeBorder(
                            LinearGradient(
                                colors: [
                                    Color.white.opacity(isDown ? 0.08 : (isPrimary ? 0.34 : (palette.isDark ? 0.16 : 0.85))),
                                    Color.black.opacity(isDown ? 0.25 : 0.12)
                                ],
                                startPoint: .top,
                                endPoint: .bottom
                            ),
                            lineWidth: 1.1
                        )
                )
                .overlay(
                    Text(title)
                        .font(.system(size: isPrimary ? 17 : 15, weight: isPrimary ? .semibold : .medium, design: .serif))
                        .foregroundStyle(isPrimary ? Color.white : palette.ink)
                        .opacity(isDown ? 0.88 : 1.0)
                )
                .offset(y: travel)
        }
        .frame(width: diameter + 8, height: diameter + 10)
        .contentShape(Circle())
        .gesture(
            DragGesture(minimumDistance: 0)
                .onChanged { _ in
                    if !isDown {
                        isDown = true
                        downHaptic.impactOccurred(intensity: isPrimary ? 0.95 : 0.78)
                        onPress()
                    }
                }
                .onEnded { _ in
                    if isDown {
                        isDown = false
                        upHaptic.impactOccurred(intensity: 0.38)
                    }
                }
        )
        .animation(.interactiveSpring(response: 0.14, dampingFraction: 0.72), value: isDown)
        .onAppear {
            downHaptic.prepare()
            upHaptic.prepare()
        }
    }
}
