import SwiftUI
import UIKit

struct PolaroidDeckView: View {
    let games: [BBKGameItem]
    let palette: AuspicePalette
    let hasProgress: (BBKGameItem) -> Bool
    let onInsert: (BBKGameItem) -> Void

    @State private var currentIndex: Int = 0
    @State private var dragCards: CGFloat = 0
    @State private var liftY: CGFloat = 0
    @State private var dragAxis: DragAxis = .none
    @State private var insertingID: String?
    @State private var lastTickIndex: Int = 0

    private let selectHaptic = UISelectionFeedbackGenerator()
    private let insertHaptic = UIImpactFeedbackGenerator(style: .rigid)

    private enum DragAxis {
        case none, horizontal, verticalUp
    }

    private let cardWidth: CGFloat = 152
    private let cardHeight: CGFloat = 208
    private let cardStep: CGFloat = 116

    private var safeIndex: Int {
        guard !games.isEmpty else { return 0 }
        return min(max(0, currentIndex), games.count - 1)
    }

    private var continuousPosition: CGFloat {
        guard !games.isEmpty else { return 0 }
        let raw = CGFloat(safeIndex) + dragCards
        let maxPos = CGFloat(games.count - 1)
        if raw < 0 { return raw * 0.28 }
        if raw > maxPos { return maxPos + (raw - maxPos) * 0.28 }
        return raw
    }

    private var visibleIndices: [Int] {
        guard !games.isEmpty else { return [] }
        let center = Int(round(continuousPosition))
        return Array(max(0, center - 4)...min(games.count - 1, center + 4))
    }

    var body: some View {
        VStack(spacing: 10) {
            ZStack {
                if games.isEmpty {
                    Text("没有匹配的游戏卡")
                        .font(.system(size: 13, design: .serif))
                        .foregroundStyle(palette.inkMuted)
                } else {
                    ForEach(visibleIndices, id: \.self) { idx in
                        cardLayer(at: idx)
                    }
                }
            }
            .frame(maxWidth: .infinity)
            .frame(height: 248)
            .contentShape(Rectangle())
            .gesture(deckDragGesture)

            if games.count > 1 {
                AuspiceDeckScrubber(
                    count: games.count,
                    position: continuousPosition,
                    palette: palette
                ) { newIdx in
                    let clamped = min(max(0, newIdx), games.count - 1)
                    if clamped != currentIndex {
                        selectHaptic.selectionChanged()
                        currentIndex = clamped
                        lastTickIndex = clamped
                        dragCards = 0
                    }
                }
                .padding(.horizontal, 26)
            }
        }
        .onAppear {
            selectHaptic.prepare()
            insertHaptic.prepare()
        }
        .onChange(of: games.count) { _, newCount in
            if currentIndex >= newCount {
                currentIndex = max(0, newCount - 1)
                lastTickIndex = currentIndex
            }
            dragCards = 0
            liftY = 0
        }
    }

    private func cardLayer(at idx: Int) -> some View {
        let game = games[idx]
        let rel = CGFloat(idx) - continuousPosition
        let absRel = abs(rel)
        let isCenter = idx == safeIndex && dragAxis != .horizontal
        let isInserting = insertingID == game.id

        let xOffset = rel * cardStep
        let arcY = absRel * absRel * 6.5
        let liftOffset = isCenter ? min(0, liftY) : 0
        let finalY = isInserting ? -175 : (arcY + liftOffset)
        let angle = Double(rel) * 5.4
        let scale = isInserting ? 0.72 : max(0.80, 1.03 - absRel * 0.11)
        let alpha = isInserting ? 0.0 : Double(max(0, 1 - max(0, absRel - 2.6) * 0.85))

        return PolaroidGameCard(
            game: game,
            index: idx,
            palette: palette,
            hasDot: hasProgress(game),
            isFocused: absRel < 0.45
        )
        .frame(width: cardWidth, height: cardHeight)
        .scaleEffect(scale)
        .rotationEffect(.degrees(angle))
        .offset(x: xOffset, y: finalY)
        .opacity(alpha)
        .zIndex(100 - Double(absRel) * 10 + (isCenter && liftY < 0 ? 50 : 0))
        .onTapGesture {
            if idx == safeIndex {
                triggerInsert(game)
            } else {
                selectHaptic.selectionChanged()
                withAnimation(.spring(response: 0.34, dampingFraction: 0.84)) {
                    currentIndex = idx
                    lastTickIndex = idx
                }
            }
        }
    }

    private var deckDragGesture: some Gesture {
        DragGesture(minimumDistance: 6)
            .onChanged { value in
                guard !games.isEmpty, insertingID == nil else { return }

                if dragAxis == .none {
                    let dx = abs(value.translation.width)
                    let dy = abs(value.translation.height)
                    if dy > dx * 1.15 && value.translation.height < -6 {
                        dragAxis = .verticalUp
                    } else if dx >= 6 {
                        dragAxis = .horizontal
                    }
                }

                switch dragAxis {
                case .horizontal:
                    dragCards = -value.translation.width / cardStep
                    let nearest = min(max(0, Int(round(continuousPosition))), games.count - 1)
                    if nearest != lastTickIndex {
                        lastTickIndex = nearest
                        selectHaptic.selectionChanged()
                    }
                case .verticalUp:
                    let rawY = value.translation.height
                    liftY = rawY < 0 ? max(-130, rawY) : rawY * 0.15
                case .none:
                    break
                }
            }
            .onEnded { value in
                guard !games.isEmpty else {
                    dragAxis = .none
                    return
                }

                switch dragAxis {
                case .horizontal:
                    let predicted = -value.predictedEndTranslation.width / cardStep
                    let shift = max(-10, min(10, predicted))
                    let target = min(max(0, Int(round(CGFloat(safeIndex) + shift))), games.count - 1)
                    withAnimation(.spring(response: 0.36, dampingFraction: 0.84)) {
                        currentIndex = target
                        lastTickIndex = target
                        dragCards = 0
                    }
                case .verticalUp:
                    let shouldInsert = value.translation.height < -44 || value.predictedEndTranslation.height < -110
                    if shouldInsert {
                        let game = games[safeIndex]
                        liftY = 0
                        triggerInsert(game)
                    } else {
                        withAnimation(.spring(response: 0.32, dampingFraction: 0.80)) {
                            liftY = 0
                        }
                    }
                case .none:
                    break
                }
                dragAxis = .none
            }
    }

    private func triggerInsert(_ game: BBKGameItem) {
        guard insertingID == nil else { return }
        insertHaptic.impactOccurred(intensity: 0.9)
        withAnimation(.spring(response: 0.34, dampingFraction: 0.82)) {
            insertingID = game.id
        }
        DispatchQueue.main.asyncAfter(deadline: .now() + 0.18) {
            onInsert(game)
            insertingID = nil
        }
    }
}
