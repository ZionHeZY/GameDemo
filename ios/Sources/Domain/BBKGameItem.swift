import Foundation

enum PixelGlyphKind {
    case tower, sword, castle, mountain, book, crest, spark
}

struct BBKGameItem: Identifiable, Hashable {
    let id: String
    let name: String
    let url: URL?
    let fileSizeKB: Int
    let isFeatured: Bool

    static let systemMenu = BBKGameItem(
        id: "__system__",
        name: "词典系统",
        url: nil,
        fileSizeKB: 0,
        isFeatured: true
    )

    static let featuredOrder: [String] = [
        "魔塔",
        "魔塔BT版",
        "魔塔超级版",
        "伏魔记",
        "伏魔记(有声版)",
        "伏魔记怀旧终曲v1.0(原版精修)",
        "伏魔记 加秘籍",
        "伏魔迷宫",
        "封魔录",
        "屠魔",
        "三国霸业",
        "英雄坛说",
        "英雄坛说终曲版",
        "金庸群侠传",
        "新仙剑奇侠传",
        "仙剑三",
        "赤壁之战 乱世枭雄",
        "侠客行",
        "一中传奇"
    ]

    func glyphKind(fallbackIndex: Int) -> PixelGlyphKind {
        if id == Self.systemMenu.id { return .book }
        if name.contains("塔") { return .tower }
        if name.contains("魔") || name.contains("剑") || name.contains("侠") || name.contains("仙") { return .sword }
        if name.contains("三国") || name.contains("战") || name.contains("赤壁") { return .castle }
        if name.contains("英雄") || name.contains("金庸") || name.contains("江湖") { return .mountain }
        return fallbackIndex.isMultiple(of: 2) ? .crest : .spark
    }
}
