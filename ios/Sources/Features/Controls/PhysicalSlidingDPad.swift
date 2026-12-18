import SwiftUI
import UIKit

/// 3D tilting physical rocker D-Pad with seamless slide-to-turn walking.
struct PhysicalSlidingDPad: View {
    let palette: AuspicePalette
    let onDirectionChange: (BBKKey?) -> Void

    @State private var activeKey: BBKKey?
    private let size: CGFloat = 172
    private let tiltHaptic = UIImpactFeedbackGenerator(style: .rigid)
    private let releaseHaptic = UIImpactFeedbackGenerator(style: .soft)

    private var tiltAxes: (x: CGFloat, y: CGFloat, angle: Double, shadowX: CGFloat, shadowY: CGFloat) {
        switch activeKey {
        case .up:    return (1, 0, 11, 0, 10)
        case .down:  return (-1, 0, 11, 0, 2)
        case .left:  return (0, -1, 11, 5, 6)
        case .right: return (0, 1, 11, -5, 6)
        default:     return (0, 0, 0, 0, 6)
        }
    }

    private var wellColor: Color {
        palette.isDark ? Color.black.opacity(0.65) : Color(red: 0.79, green: 0.758, blue: 0.702).opacity(0.70)
    }

    private var discTop: Color {
        palette.isDark ? Color(red: 0.20, green: 0.194, blue: 0.180) : Color(red: 0.985, green: 0.975, blue: 0.950)
    }

    private var discBottom: Color {
        palette.isDark ? Color(red: 0.125, green: 0.120, blue: 0.110) : Color(red: 0.895, green: 0.870, blue: 0.822)
    }

    var body: some View {
        let tilt = tiltAxes

        ZStack {
            Circle()
                .fill(wellColor)
                .frame(width: size + 8, height: size + 8)
                .overlay(
                    Circle()
                        .strokeBorder(
                            LinearGradient(
                                colors: [Color.black.opacity(0.30), Color.white.opacity(palette.isDark ? 0.08 : 0.60)],
                                startPoint: .top,
                                endPoint: .bottom
                            ),
                            lineWidth: 1
                        )
                )

            ZStack {
                Circle()
                    .fill(LinearGradient(colors: [discTop, discBottom], startPoint: .top, endPoint: .bottom))
                    .frame(width: size, height: size)
                    .overlay(
                        Circle()
                            .strokeBorder(
                                LinearGradient(
                                    colors: [Color.white.opacity(palette.isDark ? 0.16 : 0.85), Color.black.opacity(0.14)],
                                    startPoint: .top,
                                    endPoint: .bottom
                                ),
                                lineWidth: 1.0
                            )
                    )
                    .shadow(
                        color: Color.black.opacity(palette.isDark ? 0.58 : 0.18),
                        radius: activeKey == nil ? 11 : 7,
                        x: tilt.shadowX,
                        y: tilt.shadowY
                    )

                Group {
                    RoundedRectangle(cornerRadius: 12, style: .continuous)
                        .fill(palette.well.opacity(palette.isDark ? 0.72 : 0.62))
                        .frame(width: 44, height: size - 32)
                    RoundedRectangle(cornerRadius: 12, style: .continuous)
                        .fill(palette.well.opacity(palette.isDark ? 0.72 : 0.62))
                        .frame(width: size - 32, height: 44)
                }

                directionGlyph("chevron.up", key: .up, offset: CGSize(width: 0, height: -54))
                directionGlyph("chevron.down", key: .down, offset: CGSize(width: 0, height: 54))
                directionGlyph("chevron.left", key: .left, offset: CGSize(width: -54, height: 0))
                directionGlyph("chevron.right", key: .right, offset: CGSize(width: 54, height: 0))

                Circle()
                    .fill(
                        LinearGradient(
                            colors: [Color.black.opacity(palette.isDark ? 0.32 : 0.10), Color.white.opacity(palette.isDark ? 0.06 : 0.65)],
                            startPoint: .top,
                            endPoint: .bottom
                        )
                    )
                    .frame(width: 24, height: 24)
            }
            .rotation3DEffect(
                .degrees(tilt.angle),
                axis: (x: tilt.x, y: tilt.y, z: 0),
                perspective: 0.45
            )
            .scaleEffect(activeKey == nil ? 1.0 : 0.985)
            .animation(.interactiveSpring(response: 0.16, dampingFraction: 0.72), value: activeKey)
        }
        .frame(width: size + 10, height: size + 10)
        .contentShape(Circle())
        .gesture(
            DragGesture(minimumDistance: 0)
                .onChanged { value in
                    let dir = resolveDirection(at: value.location)
                    if dir != activeKey {
                        activeKey = dir
                        if dir != nil {
                            tiltHaptic.impactOccurred(intensity: 0.80)
                        }
                        onDirectionChange(dir)
                    }
                }
                .onEnded { _ in
                    if activeKey != nil {
                        activeKey = nil
                        releaseHaptic.impactOccurred(intensity: 0.35)
                        onDirectionChange(nil)
                    }
                }
        )
        .onAppear {
            tiltHaptic.prepare()
            releaseHaptic.prepare()
        }
    }

    private func directionGlyph(_ systemName: String, key: BBKKey, offset: CGSize) -> some View {
        let isActive = activeKey == key
        return Image(systemName: systemName)
            .font(.system(size: 16, weight: .bold))
            .foregroundStyle(isActive ? palette.vermilion : palette.inkSecondary)
            .scaleEffect(isActive ? 1.12 : 1.0)
            .offset(offset)
    }

    private func resolveDirection(at point: CGPoint) -> BBKKey? {
        let center = (size + 10) / 2
        let dx = point.x - center
        let dy = point.y - center
        guard hypot(dx, dy) > 12 else { return nil }
        return abs(dx) > abs(dy) ? (dx > 0 ? .right : .left) : (dy > 0 ? .down : .up)
    }
}
