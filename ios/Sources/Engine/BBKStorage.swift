import Foundation

/// Manages BIOS firmware discovery, .gam ROM catalog (Bundle + Documents),
/// user file imports, and per-game SRAM / instant save-state persistence.
final class BBKStorage {
    struct ImportSummary {
        var biosImported: Int = 0
        var romsImported: Int = 0
    }

    private let fm = FileManager.default

    private var documentsURL: URL {
        fm.urls(for: .documentDirectory, in: .userDomainMask)[0]
    }

    var userBIOSParentURL: URL {
        documentsURL.appendingPathComponent("BIOS", isDirectory: true)
    }

    var userBIOSDirURL: URL {
        userBIOSParentURL.appendingPathComponent("gam4980", isDirectory: true)
    }

    var userROMsDirURL: URL {
        documentsURL.appendingPathComponent("ROMs", isDirectory: true)
    }

    private var savesDirURL: URL {
        documentsURL.appendingPathComponent("BBKSaves", isDirectory: true)
    }

    init() {
        ensureUserDirectories()
    }

    func ensureUserDirectories() {
        for dir in [userBIOSDirURL, userROMsDirURL, savesDirURL] {
            try? fm.createDirectory(at: dir, withIntermediateDirectories: true)
        }
    }

    /// Resolves a BIOS parent folder containing `gam4980/8.BIN` and `gam4980/E.BIN`.
    /// Checks user Documents first, then falls back to app Bundle.
    func resolveBIOSParentPath() -> String? {
        if hasValidBIOS(inParent: userBIOSParentURL) {
            return userBIOSParentURL.path
        }
        if let bundleBIOS = Bundle.main.resourceURL?.appendingPathComponent("BIOS"),
           hasValidBIOS(inParent: bundleBIOS) {
            return bundleBIOS.path
        }
        return nil
    }

    var hasBIOS: Bool {
        resolveBIOSParentPath() != nil
    }

    private func hasValidBIOS(inParent parent: URL) -> Bool {
        let dir = parent.appendingPathComponent("gam4980", isDirectory: true)
        let f8 = dir.appendingPathComponent("8.BIN").path
        let fe = dir.appendingPathComponent("E.BIN").path
        return fm.fileExists(atPath: f8) && fm.fileExists(atPath: fe)
    }

    /// Scans both user Documents/ROMs and Bundle/ROMs, deduplicates by filename,
    /// and orders featured classics first.
    func loadGameCatalog() -> [BBKGameItem] {
        var byName: [String: URL] = [:]

        if let bundleROMs = Bundle.main.resourceURL?.appendingPathComponent("ROMs") {
            collectGAMs(in: bundleROMs, into: &byName)
        }
        collectGAMs(in: userROMsDirURL, into: &byName)

        let featuredSet = Set(BBKGameItem.featuredOrder)
        let items: [BBKGameItem] = byName.map { name, url in
            let bytes = (try? url.resourceValues(forKeys: [.fileSizeKey]).fileSize) ?? 0
            return BBKGameItem(
                id: name,
                name: name,
                url: url,
                fileSizeKB: max(1, bytes / 1024),
                isFeatured: featuredSet.contains(name)
            )
        }.sorted { a, b in
            let ia = BBKGameItem.featuredOrder.firstIndex(of: a.name)
            let ib = BBKGameItem.featuredOrder.firstIndex(of: b.name)
            switch (ia, ib) {
            case let (x?, y?): return x < y
            case (_?, nil):    return true
            case (nil, _?):    return false
            default:           return a.name.localizedCompare(b.name) == .orderedAscending
            }
        }

        return items + [.systemMenu]
    }

    /// Imports user-selected `.gam`, `8.BIN`, or `E.BIN` files from the iOS Files picker.
    func importFiles(_ urls: [URL]) -> ImportSummary {
        ensureUserDirectories()
        var summary = ImportSummary()

        for url in urls {
            let scoped = url.startAccessingSecurityScopedResource()
            defer { if scoped { url.stopAccessingSecurityScopedResource() } }

            let upperName = url.lastPathComponent.uppercased()
            let ext = url.pathExtension.lowercased()

            if upperName == "8.BIN" || upperName == "E.BIN" {
                let dst = userBIOSDirURL.appendingPathComponent(upperName)
                if copyReplacing(from: url, to: dst) {
                    summary.biosImported += 1
                }
            } else if ext == "gam" {
                let dst = userROMsDirURL.appendingPathComponent(url.lastPathComponent)
                if copyReplacing(from: url, to: dst) {
                    summary.romsImported += 1
                }
            }
        }
        return summary
    }

    // MARK: - Saves

    func sramURL(for game: BBKGameItem) -> URL {
        savesDirURL.appendingPathComponent("\(safeID(game)).sram")
    }

    func stateURL(for game: BBKGameItem) -> URL {
        savesDirURL.appendingPathComponent("\(safeID(game)).state")
    }

    func hasQuickState(for game: BBKGameItem) -> Bool {
        fm.fileExists(atPath: stateURL(for: game).path)
    }

    func hasSavedProgress(for game: BBKGameItem) -> Bool {
        fm.fileExists(atPath: stateURL(for: game).path)
            || fm.fileExists(atPath: sramURL(for: game).path)
    }

    func loadSRAM(for game: BBKGameItem) -> Data? {
        try? Data(contentsOf: sramURL(for: game))
    }

    func saveSRAM(_ data: Data, for game: BBKGameItem) {
        try? data.write(to: sramURL(for: game), options: .atomic)
    }

    func loadState(for game: BBKGameItem) -> Data? {
        try? Data(contentsOf: stateURL(for: game))
    }

    func saveState(_ data: Data, for game: BBKGameItem) {
        try? data.write(to: stateURL(for: game), options: .atomic)
    }

    // MARK: - Helpers

    private func safeID(_ game: BBKGameItem) -> String {
        game.id.replacingOccurrences(of: "/", with: "_")
    }

    private func collectGAMs(in directory: URL, into map: inout [String: URL]) {
        guard let files = try? fm.contentsOfDirectory(
            at: directory,
            includingPropertiesForKeys: [.fileSizeKey],
            options: [.skipsHiddenFiles]
        ) else { return }

        for url in files where url.pathExtension.lowercased() == "gam" {
            let name = url.deletingPathExtension().lastPathComponent
            map[name] = url
        }
    }

    private func copyReplacing(from src: URL, to dst: URL) -> Bool {
        do {
            if fm.fileExists(atPath: dst.path) {
                try fm.removeItem(at: dst)
            }
            try fm.copyItem(at: src, to: dst)
            return true
        } catch {
            return false
        }
    }
}
