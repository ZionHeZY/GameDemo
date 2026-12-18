import Foundation
import CoreGraphics
import QuartzCore

@Observable
final class BBKEmulatorEngine {
    let storage: BBKStorage

    var games: [BBKGameItem] = []
    var currentGame: BBKGameItem?
    var screenImage: CGImage?
    var statusBanner: String?
    var hasBIOS: Bool = false
    var isRunning: Bool = false
    var hasQuickSave: Bool = false

    var theme: BBKLCDTheme = .obsidianIvory {
        didSet { bbk_set_theme(Int32(theme.rawValue)) }
    }

    var speed: Float = 1.0 {
        didSet { bbk_set_speed(speed) }
    }

    private var displayLink: CADisplayLink?
    private var pixelBuffer = [UInt32](repeating: 0, count: Int(BBK_LCD_WIDTH * BBK_LCD_HEIGHT))
    private let colorSpace = CGColorSpaceCreateDeviceRGB()
    private var bannerTask: Task<Void, Never>?

    init(storage: BBKStorage = BBKStorage()) {
        self.storage = storage
        refreshCatalog()
    }

    deinit {
        stopLoop()
    }

    func refreshCatalog() {
        hasBIOS = storage.hasBIOS
        games = storage.loadGameCatalog()
    }

    func importFiles(_ urls: [URL]) {
        let result = storage.importFiles(urls)
        refreshCatalog()
        if result.biosImported > 0 || result.romsImported > 0 {
            var parts: [String] = []
            if result.biosImported > 0 { parts.append("BIOS ×\(result.biosImported)") }
            if result.romsImported > 0 { parts.append("ROM ×\(result.romsImported)") }
            showBanner("已导入 \(parts.joined(separator: " · "))")
        } else {
            showBanner("请选择 8.BIN、E.BIN 或 .gam 文件")
        }
    }

    func hasSavedProgress(for game: BBKGameItem) -> Bool {
        storage.hasSavedProgress(for: game)
    }

    func launch(game: BBKGameItem) {
        persistCurrentSRAM()
        stopLoop()
        bbk_clear_keys()

        guard let biosPath = storage.resolveBIOSParentPath() else {
            showBanner("请先导入 8.BIN 与 E.BIN")
            return
        }

        let ok: Bool
        if let url = game.url {
            guard let data = try? Data(contentsOf: url) else {
                showBanner("读取 ROM 失败")
                return
            }
            ok = data.withUnsafeBytes { raw in
                bbk_boot(biosPath, raw.bindMemory(to: UInt8.self).baseAddress, data.count)
            }
        } else {
            ok = bbk_boot(biosPath, nil, 0)
        }

        guard ok else {
            showBanner("启动失败：请检查 BIOS 固件")
            return
        }

        bbk_set_theme(Int32(theme.rawValue))
        bbk_set_speed(speed)

        if let sramData = storage.loadSRAM(for: game), !sramData.isEmpty {
            sramData.withUnsafeBytes { raw in
                if let ptr = raw.bindMemory(to: UInt8.self).baseAddress {
                    bbk_set_sram(ptr, sramData.count)
                }
            }
        }

        currentGame = game
        hasQuickSave = storage.hasQuickState(for: game)
        isRunning = true
        startLoop()
    }

    func ejectGame() {
        persistCurrentSRAM()
        stopLoop()
        bbk_clear_keys()
        isRunning = false
        currentGame = nil
        screenImage = nil
        hasQuickSave = false
    }

    func restartCurrentGame() {
        guard let game = currentGame else { return }
        launch(game: game)
        showBanner("已重开")
    }

    func sendKey(_ key: BBKKey) {
        bbk_send_key(key.rawValue)
    }

    func setHoldKey(_ key: BBKKey, down: Bool) {
        bbk_set_hold_key(key.rawValue, down)
    }

    func clearKeys() {
        bbk_clear_keys()
    }

    func cycleSpeed() {
        if speed < 1.5 {
            speed = 2.0
        } else if speed < 3.0 {
            speed = 4.0
        } else {
            speed = 1.0
        }
        showBanner("速度 \(Int(speed))×")
    }

    func saveQuickState() {
        guard let game = currentGame else { return }
        let size = bbk_state_size()
        guard size > 0 else { return }

        var data = Data(count: size)
        let ok = data.withUnsafeMutableBytes { raw in
            guard let ptr = raw.bindMemory(to: UInt8.self).baseAddress else { return false }
            return bbk_save_state(ptr, size)
        }
        guard ok else {
            showBanner("存档失败")
            return
        }
        storage.saveState(data, for: game)
        persistCurrentSRAM()
        hasQuickSave = true
        showBanner("已存档")
    }

    func loadQuickState() {
        guard let game = currentGame,
              let data = storage.loadState(for: game),
              !data.isEmpty else {
            showBanner("暂无存档")
            return
        }

        let ok = data.withUnsafeBytes { raw in
            guard let ptr = raw.bindMemory(to: UInt8.self).baseAddress else { return false }
            return bbk_load_state(ptr, data.count)
        }
        if ok {
            if !isRunning {
                isRunning = true
                startLoop()
            }
            showBanner("已读档")
        } else {
            showBanner("读档失败")
        }
    }

    func persistCurrentSRAM() {
        guard let game = currentGame else { return }
        var size: Int = 0
        guard let ptr = bbk_get_sram(&size), size > 0 else { return }
        storage.saveSRAM(Data(bytes: ptr, count: size), for: game)
    }

    func pauseForBackground() {
        bbk_clear_keys()
        persistCurrentSRAM()
        stopLoop()
    }

    func resumeFromBackground() {
        guard isRunning, currentGame != nil else { return }
        startLoop()
    }

    // MARK: - 60Hz Frame Loop

    private func startLoop() {
        stopLoop()
        let link = CADisplayLink(target: self, selector: #selector(tickFrame))
        link.preferredFrameRateRange = CAFrameRateRange(minimum: 60, maximum: 60, preferred: 60)
        link.add(to: .main, forMode: .common)
        displayLink = link
    }

    private func stopLoop() {
        displayLink?.invalidate()
        displayLink = nil
    }

    @objc private func tickFrame() {
        if bbk_is_shutdown() {
            persistCurrentSRAM()
            stopLoop()
            isRunning = false
            showBanner("游戏已退出")
            return
        }

        let w = Int(BBK_LCD_WIDTH)
        let h = Int(BBK_LCD_HEIGHT)

        pixelBuffer.withUnsafeMutableBufferPointer { buf in
            bbk_step_frame(buf.baseAddress)
        }

        let rawData = pixelBuffer.withUnsafeBytes { Data($0) }
        guard let provider = CGDataProvider(data: rawData as CFData) else { return }

        let bitmapInfo = CGBitmapInfo(rawValue: CGImageAlphaInfo.noneSkipLast.rawValue)
        if let cg = CGImage(
            width: w,
            height: h,
            bitsPerComponent: 8,
            bitsPerPixel: 32,
            bytesPerRow: w * 4,
            space: colorSpace,
            bitmapInfo: bitmapInfo,
            provider: provider,
            decode: nil,
            shouldInterpolate: false,
            intent: .defaultIntent
        ) {
            screenImage = cg
        }
    }

    private func showBanner(_ text: String) {
        statusBanner = text
        bannerTask?.cancel()
        bannerTask = Task { @MainActor in
            try? await Task.sleep(nanoseconds: 1_800_000_000)
            if !Task.isCancelled {
                statusBanner = nil
            }
        }
    }
}
