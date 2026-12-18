import SwiftUI
import UniformTypeIdentifiers
import UIKit

struct ConsoleView: View {
    @State private var engine = BBKEmulatorEngine()
    @State private var showFullKeyboard = false
    @State private var showSearch = false
    @State private var showImporter = false
    @State private var searchQuery = ""
    @AppStorage("auspice_dark_mode") private var isDarkMode = true
    @Environment(\.scenePhase) private var scenePhase
    @FocusState private var searchFocused: Bool

    private let impactLight = UIImpactFeedbackGenerator(style: .light)
    private let impactMedium = UIImpactFeedbackGenerator(style: .medium)

    private var palette: AuspicePalette { AuspicePalette(isDark: isDarkMode) }
    private var isPlaying: Bool { engine.currentGame != nil }

    private var deckGames: [BBKGameItem] {
        let q = searchQuery.trimmingCharacters(in: .whitespacesAndNewlines)
        guard !q.isEmpty else { return engine.games }
        return engine.games.filter { $0.name.localizedCaseInsensitiveContains(q) }
    }

    var body: some View {
        ZStack {
            palette.canvas.ignoresSafeArea()

            VStack(spacing: 0) {
                headerBar
                    .padding(.horizontal, 16)
                    .padding(.top, 6)
                    .padding(.bottom, 10)

                gameStage
                    .padding(.horizontal, 8)

                if !isPlaying {
                    Capsule()
                        .fill(palette.inkMuted.opacity(isDarkMode ? 0.30 : 0.35))
                        .frame(width: 68, height: 3.5)
                        .padding(.top, 14)
                }

                Spacer(minLength: 8)

                if isPlaying {
                    playingBottomSection
                        .padding(.bottom, 12)
                } else {
                    deckBottomSection
                        .padding(.bottom, 8)
                }
            }
        }
        .preferredColorScheme(isDarkMode ? .dark : .light)
        .fileImporter(
            isPresented: $showImporter,
            allowedContentTypes: [.data, .item],
            allowsMultipleSelection: true
        ) { result in
            if case let .success(urls) = result {
                engine.importFiles(urls)
            }
        }
        .onAppear {
            impactLight.prepare()
            impactMedium.prepare()
            applyLaunchArgumentsIfPresent()
            syncDefaultLCDTheme()
        }
        .onChange(of: scenePhase) { _, newPhase in
            if newPhase == .background || newPhase == .inactive {
                engine.pauseForBackground()
            } else if newPhase == .active {
                engine.resumeFromBackground()
            }
        }
    }

    // MARK: - Minimal Header

    private var headerBar: some View {
        HStack(spacing: 12) {
            if let game = engine.currentGame {
                Button {
                    impactMedium.impactOccurred()
                    withAnimation(.spring(response: 0.38, dampingFraction: 0.85)) {
                        showFullKeyboard = false
                        engine.ejectGame()
                    }
                } label: {
                    HStack(spacing: 7) {
                        Image(systemName: "eject.fill")
                            .font(.system(size: 11, weight: .semibold))
                            .foregroundStyle(palette.vermilion)
                        Text(game.name)
                            .font(.system(size: 15, weight: .semibold, design: .serif))
                            .foregroundStyle(palette.ink)
                            .lineLimit(1)
                    }
                    .padding(.vertical, 4)
                    .contentShape(Rectangle())
                }
                .buttonStyle(.plain)
            } else {
                Text("GameDemo")
                    .font(.system(size: 17, weight: .semibold, design: .serif))
                    .foregroundStyle(palette.ink)
            }

            Spacer()

            if isPlaying {
                playingTrailingActions
            } else {
                deckTrailingActions
            }
        }
        .frame(height: 30)
    }

    @ViewBuilder
    private var playingTrailingActions: some View {
        if showFullKeyboard {
            Button {
                impactLight.impactOccurred()
                withAnimation(.easeInOut(duration: 0.18)) {
                    showFullKeyboard = false
                }
            } label: {
                Text("手柄")
                    .font(.system(size: 13, weight: .medium))
                    .foregroundStyle(palette.vermilion)
                    .padding(.horizontal, 8)
                    .padding(.vertical, 4)
            }
            .buttonStyle(.plain)
        }

        Menu {
            Button {
                impactMedium.impactOccurred()
                engine.saveQuickState()
            } label: {
                Label("存档", systemImage: "square.and.arrow.down")
            }

            Button {
                impactMedium.impactOccurred()
                engine.loadQuickState()
            } label: {
                Label("读档", systemImage: "square.and.arrow.up")
            }
            .disabled(!engine.hasQuickSave)

            Divider()

            Button {
                impactLight.impactOccurred()
                withAnimation(.easeInOut(duration: 0.18)) {
                    showFullKeyboard.toggle()
                }
            } label: {
                Label(showFullKeyboard ? "切回手柄" : "展开键盘", systemImage: showFullKeyboard ? "gamecontroller" : "keyboard")
            }

            Button { engine.sendKey(.homeMenu) } label: {
                Label("词典目录", systemImage: "house")
            }

            Button {
                impactLight.impactOccurred()
                engine.cycleSpeed()
            } label: {
                Label("速度 \(Int(engine.speed))×", systemImage: "forward")
            }

            Menu("墨色") {
                ForEach(BBKLCDTheme.allCases) { item in
                    Button {
                        engine.theme = item
                    } label: {
                        HStack {
                            Text(item.title)
                            if engine.theme == item { Image(systemName: "checkmark") }
                        }
                    }
                }
            }

            Button { toggleAppearance() } label: {
                Label(isDarkMode ? "浅色宣纸" : "深色玄墨", systemImage: isDarkMode ? "sun.max" : "moon")
            }

            Divider()

            Button {
                impactMedium.impactOccurred()
                engine.restartCurrentGame()
            } label: {
                Label("重开", systemImage: "arrow.counterclockwise")
            }
        } label: {
            Image(systemName: "ellipsis")
                .font(.system(size: 16, weight: .medium))
                .foregroundStyle(palette.inkSecondary)
                .frame(width: 32, height: 28, alignment: .trailing)
                .contentShape(Rectangle())
        }
    }

    @ViewBuilder
    private var deckTrailingActions: some View {
        Button {
            impactLight.impactOccurred()
            showImporter = true
        } label: {
            Image(systemName: "plus")
                .font(.system(size: 14, weight: .medium))
                .foregroundStyle(palette.inkSecondary)
                .frame(width: 28, height: 28)
                .contentShape(Rectangle())
        }
        .buttonStyle(.plain)

        Button {
            impactLight.impactOccurred()
            withAnimation(.easeInOut(duration: 0.2)) {
                showSearch.toggle()
                if !showSearch {
                    searchQuery = ""
                    searchFocused = false
                } else {
                    searchFocused = true
                }
            }
        } label: {
            Image(systemName: showSearch ? "xmark" : "magnifyingglass")
                .font(.system(size: 14, weight: .medium))
                .foregroundStyle(showSearch ? palette.vermilion : palette.inkSecondary)
                .frame(width: 28, height: 28)
                .contentShape(Rectangle())
        }
        .buttonStyle(.plain)

        Button { toggleAppearance() } label: {
            Image(systemName: isDarkMode ? "sun.max" : "moon")
                .font(.system(size: 14, weight: .medium))
                .foregroundStyle(palette.inkSecondary)
                .frame(width: 28, height: 28)
                .contentShape(Rectangle())
        }
        .buttonStyle(.plain)
    }

    // MARK: - Maximized Game Stage

    private var gameStage: some View {
        ZStack(alignment: .bottom) {
            RoundedRectangle(cornerRadius: 14, style: .continuous)
                .fill(isPlaying ? palette.lcdBezel : palette.surface)
                .shadow(color: palette.shadowColor, radius: 14, y: 6)

            if isPlaying, let cgImage = engine.screenImage {
                Image(decorative: cgImage, scale: 1.0, orientation: .up)
                    .interpolation(.none)
                    .resizable()
                    .aspectRatio(CGFloat(BBK_LCD_WIDTH) / CGFloat(BBK_LCD_HEIGHT), contentMode: .fit)
                    .clipShape(RoundedRectangle(cornerRadius: 10, style: .continuous))
                    .padding(4)
            } else if isPlaying {
                ProgressView()
                    .tint(palette.inkSecondary)
            } else {
                standbyDotScreen
                    .clipShape(RoundedRectangle(cornerRadius: 10, style: .continuous))
                    .padding(4)
            }

            if let banner = engine.statusBanner {
                Text(banner)
                    .font(.system(size: 11, weight: .medium))
                    .foregroundStyle(palette.ink)
                    .padding(.horizontal, 12)
                    .padding(.vertical, 5)
                    .background(palette.surface.opacity(0.92), in: Capsule())
                    .overlay(Capsule().strokeBorder(palette.hairline, lineWidth: 0.5))
                    .padding(.bottom, 10)
                    .transition(.opacity)
            }
        }
        .aspectRatio(CGFloat(BBK_LCD_WIDTH) / CGFloat(BBK_LCD_HEIGHT), contentMode: .fit)
        .overlay(
            RoundedRectangle(cornerRadius: 14, style: .continuous)
                .strokeBorder(palette.hairline, lineWidth: 0.6)
        )
    }

    private var standbyDotScreen: some View {
        ZStack {
            palette.lcdBezel

            Canvas { ctx, size in
                let step: CGFloat = 10
                let dotColor = palette.inkMuted.opacity(isDarkMode ? 0.16 : 0.22)
                var y: CGFloat = step / 2
                while y < size.height {
                    var x: CGFloat = step / 2
                    while x < size.width {
                        ctx.fill(Path(CGRect(x: x, y: y, width: 1.2, height: 1.2)), with: .color(dotColor))
                        x += step
                    }
                    y += step
                }
            }

            if engine.hasBIOS {
                Circle()
                    .fill(palette.vermilion.opacity(0.65))
                    .frame(width: 7, height: 7)
            } else {
                Button {
                    showImporter = true
                } label: {
                    HStack(spacing: 6) {
                        Image(systemName: "plus.circle.fill")
                            .foregroundStyle(palette.vermilion)
                        Text("导入 8.BIN / E.BIN 与 .gam")
                            .font(.system(size: 13, weight: .medium, design: .serif))
                            .foregroundStyle(palette.ink)
                    }
                    .padding(.horizontal, 14)
                    .padding(.vertical, 8)
                    .background(palette.surface.opacity(0.92), in: Capsule())
                    .overlay(Capsule().strokeBorder(palette.hairline, lineWidth: 0.5))
                }
                .buttonStyle(.plain)
            }
        }
    }

    // MARK: - Bottom Sections

    private var deckBottomSection: some View {
        VStack(spacing: 8) {
            if showSearch {
                HStack(spacing: 8) {
                    TextField("找一张卡...", text: $searchQuery)
                        .font(.system(size: 14))
                        .foregroundStyle(palette.ink)
                        .autocorrectionDisabled()
                        .focused($searchFocused)
                    if !searchQuery.isEmpty {
                        Button { searchQuery = "" } label: {
                            Image(systemName: "xmark.circle.fill")
                                .font(.system(size: 14))
                                .foregroundStyle(palette.inkMuted)
                        }
                    }
                }
                .padding(.horizontal, 14)
                .padding(.vertical, 9)
                .background(palette.surface, in: Capsule())
                .overlay(Capsule().strokeBorder(palette.hairline, lineWidth: 0.5))
                .padding(.horizontal, 22)
                .transition(.opacity.combined(with: .move(edge: .top)))
            }

            PolaroidDeckView(
                games: deckGames,
                palette: palette,
                hasProgress: { engine.hasSavedProgress(for: $0) },
                onInsert: { game in
                    showSearch = false
                    searchQuery = ""
                    searchFocused = false
                    withAnimation(.spring(response: 0.42, dampingFraction: 0.86)) {
                        engine.launch(game: game)
                    }
                }
            )
        }
        .transition(.opacity.combined(with: .move(edge: .bottom)))
    }

    private var playingBottomSection: some View {
        Group {
            if showFullKeyboard {
                CompactKeyboardView(palette: palette) { engine.sendKey($0) }
                    .padding(.horizontal, 12)
                    .transition(.opacity.combined(with: .move(edge: .bottom)))
            } else {
                VStack(spacing: 24) {
                    HStack(alignment: .center, spacing: 10) {
                        PhysicalSlidingDPad(palette: palette) { dirKey in
                            if let key = dirKey {
                                engine.setHoldKey(key, down: true)
                            } else {
                                engine.clearKeys()
                            }
                        }

                        Spacer(minLength: 4)

                        VStack(spacing: 12) {
                            HStack {
                                Spacer(minLength: 34)
                                PhysicalCircleKey(title: "输入", diameter: 76, isPrimary: true, palette: palette) {
                                    engine.sendKey(.enter)
                                }
                            }
                            HStack {
                                PhysicalCircleKey(title: "跳出", diameter: 66, isPrimary: false, palette: palette) {
                                    engine.sendKey(.exit)
                                }
                                Spacer(minLength: 34)
                            }
                        }
                        .frame(width: 152)
                    }

                    HStack(spacing: 10) {
                        PhysicalPillKey(label: "上页", palette: palette) { engine.sendKey(.pgUp) }
                        PhysicalPillKey(label: "下页", palette: palette) { engine.sendKey(.pgDn) }
                        PhysicalPillKey(label: "帮助", palette: palette) { engine.sendKey(.help) }
                        PhysicalPillKey(label: "空格", palette: palette) { engine.sendKey(.space) }
                    }
                }
                .padding(.horizontal, 16)
                .transition(.opacity.combined(with: .move(edge: .bottom)))
            }
        }
    }

    // MARK: - Helpers

    private func toggleAppearance() {
        impactLight.impactOccurred()
        withAnimation(.easeInOut(duration: 0.22)) {
            isDarkMode.toggle()
            syncDefaultLCDTheme()
        }
    }

    private func syncDefaultLCDTheme() {
        if engine.theme == .paperInk || engine.theme == .obsidianIvory {
            engine.theme = isDarkMode ? .obsidianIvory : .paperInk
        }
    }

    private func applyLaunchArgumentsIfPresent() {
        let args = ProcessInfo.processInfo.arguments
        if let idx = args.firstIndex(of: "--demo-theme"), idx + 1 < args.count {
            isDarkMode = (args[idx + 1] != "light")
        }
        if let idx = args.firstIndex(of: "--demo-lcd"), idx + 1 < args.count {
            switch args[idx + 1] {
            case "paper": engine.theme = .paperInk
            case "obsidian": engine.theme = .obsidianIvory
            case "green": engine.theme = .retroGreen
            case "blue": engine.theme = .iceBlue
            default: break
            }
        }
        if let idx = args.firstIndex(of: "--demo-game"), idx + 1 < args.count {
            let target = args[idx + 1]
            if let match = engine.games.first(where: { $0.name == target }) {
                engine.launch(game: match)
            }
        }
    }
}
