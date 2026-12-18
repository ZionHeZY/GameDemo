package com.gamedemo.bbk4980.core

import android.graphics.Bitmap

object BBKCore {
    const val LCD_WIDTH = 159
    const val LCD_HEIGHT = 96

    init {
        System.loadLibrary("bbkcore")
    }

    external fun nativeBoot(biosParentDir: String, gamData: ByteArray?): Boolean
    external fun nativeStepFrame(bitmap: Bitmap)
    external fun nativeSendKey(keyCode: Int)
    external fun nativeSetHoldKey(keyCode: Int, down: Boolean)
    external fun nativeClearKeys()
    external fun nativeSetTheme(themeIndex: Int)
    external fun nativeSetSpeed(rate: Float)
    external fun nativeIsShutdown(): Boolean
    external fun nativeSaveState(): ByteArray?
    external fun nativeLoadState(stateData: ByteArray): Boolean
    external fun nativeGetSram(): ByteArray?
    external fun nativeSetSram(data: ByteArray)
}
