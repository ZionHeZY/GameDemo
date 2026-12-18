import Foundation

/// Hardware keycodes for BBK Longman 4980 / 4988 (61-key interrupt keyboard).
enum BBKKey: UInt8 {
    case onOff     = 0x00
    case homeMenu  = 0x01
    case ecSj      = 0x02
    case ecSw      = 0x03
    case ce        = 0x04
    case dlg       = 0x05
    case download  = 0x06
    case spk       = 0x07

    case num1      = 0x08
    case num2      = 0x09
    case num3      = 0x0a
    case num4      = 0x0b
    case num5      = 0x0c
    case num6      = 0x0d
    case num7      = 0x0e
    case num8      = 0x0f
    case num9      = 0x30
    case num0      = 0x31

    case q         = 0x10
    case w         = 0x11
    case e         = 0x12
    case r         = 0x13
    case t         = 0x14
    case y         = 0x15
    case u         = 0x16
    case i         = 0x17
    case o         = 0x32
    case p         = 0x33

    case a         = 0x18
    case s         = 0x19
    case d         = 0x1a
    case f         = 0x1b
    case g         = 0x1c
    case h         = 0x1d
    case j         = 0x1e
    case k         = 0x1f
    case l         = 0x34

    case input     = 0x20
    case z         = 0x21
    case x         = 0x22
    case c         = 0x23
    case v         = 0x24
    case b         = 0x25
    case n         = 0x26
    case m         = 0x27
    case zy        = 0x28

    case help      = 0x29
    case search    = 0x2a
    case insert    = 0x2b
    case modify    = 0x2c
    case del       = 0x2d
    case exit      = 0x2e
    case enter     = 0x2f

    case space     = 0x36
    case up        = 0x35
    case down      = 0x38
    case left      = 0x37
    case right     = 0x39
    case pgUp      = 0x3a
    case pgDn      = 0x3b
}

enum BBKLCDTheme: Int, CaseIterable, Identifiable {
    case paperInk = 0
    case obsidianIvory = 1
    case retroGreen = 2
    case iceBlue = 3

    var id: Int { rawValue }

    var title: String {
        switch self {
        case .paperInk:      return "宣纸墨"
        case .obsidianIvory: return "玄墨白"
        case .retroGreen:    return "怀旧绿"
        case .iceBlue:       return "冷光蓝"
        }
    }
}
