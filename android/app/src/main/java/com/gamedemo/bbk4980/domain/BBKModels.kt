package com.gamedemo.bbk4980.domain

import java.io.File

enum class BBKKey(val code: Int) {
    HOME_MENU(0x01),
    NUM_1(0x08), NUM_2(0x09), NUM_3(0x0a), NUM_4(0x0b), NUM_5(0x0c),
    NUM_6(0x0d), NUM_7(0x0e), NUM_8(0x0f), NUM_9(0x30), NUM_0(0x31),
    Q(0x10), W(0x11), E(0x12), R(0x13), T(0x14), Y(0x15), U(0x16), I(0x17), O(0x32), P(0x33),
    A(0x18), S(0x19), D(0x1a), F(0x1b), G(0x1c), H(0x1d), J(0x1e), K(0x1f), L(0x34),
    Z(0x21), X(0x22), C(0x23), V(0x24), B(0x25), N(0x26), M(0x27),
    ZY(0x28), HELP(0x29), SEARCH(0x2a), INSERT(0x2b), MODIFY(0x2c), DEL(0x2d),
    EXIT(0x2e), ENTER(0x2f), SPACE(0x36),
    UP(0x35), DOWN(0x38), LEFT(0x37), RIGHT(0x39),
    PG_UP(0x3a), PG_DN(0x3b)
}

enum class BBKLCDTheme(val index: Int, val title: String) {
    PAPER_INK(0, "宣纸墨"),
    OBSIDIAN_IVORY(1, "玄墨白"),
    RETRO_GREEN(2, "怀旧绿"),
    ICE_BLUE(3, "冷光蓝")
}

enum class PixelGlyphKind {
    TOWER, SWORD, CASTLE, MOUNTAIN, BOOK, CREST, SPARK
}

data class BBKGameItem(
    val id: String,
    val name: String,
    val file: File?,
    val fileSizeKB: Int,
    val isFeatured: Boolean
) {
    fun glyphKind(fallbackIndex: Int): PixelGlyphKind = when {
        id == SYSTEM_MENU.id -> PixelGlyphKind.BOOK
        name.contains("塔") -> PixelGlyphKind.TOWER
        name.contains("魔") || name.contains("剑") || name.contains("侠") || name.contains("仙") -> PixelGlyphKind.SWORD
        name.contains("三国") || name.contains("战") || name.contains("赤壁") -> PixelGlyphKind.CASTLE
        name.contains("英雄") || name.contains("金庸") || name.contains("江湖") -> PixelGlyphKind.MOUNTAIN
        fallbackIndex % 2 == 0 -> PixelGlyphKind.CREST
        else -> PixelGlyphKind.SPARK
    }

    companion object {
        val SYSTEM_MENU = BBKGameItem(
            id = "__system__",
            name = "词典系统",
            file = null,
            fileSizeKB = 0,
            isFeatured = true
        )

        val FEATURED_ORDER = listOf(
            "魔塔", "魔塔BT版", "魔塔超级版",
            "伏魔记", "伏魔记(有声版)", "伏魔记怀旧终曲v1.0(原版精修)",
            "伏魔记 加秘籍", "伏魔迷宫", "封魔录", "屠魔",
            "三国霸业", "英雄坛说", "英雄坛说终曲版",
            "金庸群侠传", "新仙剑奇侠传", "仙剑三",
            "赤壁之战 乱世枭雄", "侠客行", "一中传奇"
        )
    }
}
