package com.gamedemo.bbk4980.engine

import android.content.Context
import android.graphics.Bitmap
import android.net.Uri
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.gamedemo.bbk4980.core.BBKCore
import com.gamedemo.bbk4980.domain.BBKGameItem
import com.gamedemo.bbk4980.domain.BBKKey
import com.gamedemo.bbk4980.domain.BBKLCDTheme
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

class BBKEmulatorController(context: Context) {
    val storage = BBKStorage(context)

    var games by mutableStateOf<List<BBKGameItem>>(emptyList())
        private set
    var currentGame by mutableStateOf<BBKGameItem?>(null)
        private set
    var hasBIOS by mutableStateOf(false)
        private set
    var hasQuickSave by mutableStateOf(false)
        private set
    var statusBanner by mutableStateOf<String?>(null)
        private set
    var frameVersion by mutableLongStateOf(0L)
        private set

    var theme by mutableStateOf(BBKLCDTheme.OBSIDIAN_IVORY)
        private set
    var speed by mutableFloatStateOf(1f)
        private set

    val frameBitmap: Bitmap = Bitmap.createBitmap(
        BBKCore.LCD_WIDTH,
        BBKCore.LCD_HEIGHT,
        Bitmap.Config.ARGB_8888
    )

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private var loopJob: Job? = null
    private var bannerJob: Job? = null

    init {
        refreshCatalog()
    }

    fun refreshCatalog() {
        hasBIOS = storage.hasBIOS
        games = storage.loadGameCatalog()
    }

    fun importFiles(uris: List<Uri>) {
        val summary = storage.importUris(uris)
        refreshCatalog()
        if (summary.biosImported > 0 || summary.romsImported > 0) {
            val parts = buildList {
                if (summary.biosImported > 0) add("BIOS ×${summary.biosImported}")
                if (summary.romsImported > 0) add("ROM ×${summary.romsImported}")
            }
            showBanner("已导入 ${parts.joinToString(" · ")}")
        } else {
            showBanner("请选择 8.BIN、E.BIN 或 .gam 文件")
        }
    }

    fun hasSavedProgress(game: BBKGameItem): Boolean = storage.hasSavedProgress(game)

    fun launch(game: BBKGameItem) {
        persistCurrentSRAM()
        stopLoop()
        BBKCore.nativeClearKeys()

        val biosParent = storage.resolveBIOSParentPath()
        if (biosParent == null) {
            showBanner("请先导入 8.BIN 与 E.BIN")
            return
        }

        val gamBytes = game.file?.let { file ->
            runCatching { file.readBytes() }.getOrNull() ?: run {
                showBanner("读取 ROM 失败")
                return
            }
        }

        val ok = BBKCore.nativeBoot(biosParent, gamBytes)
        if (!ok) {
            showBanner("启动失败：请检查 BIOS 固件")
            return
        }

        BBKCore.nativeSetTheme(theme.index)
        BBKCore.nativeSetSpeed(speed)

        storage.loadSRAM(game)?.takeIf { it.isNotEmpty() }?.let {
            BBKCore.nativeSetSram(it)
        }

        currentGame = game
        hasQuickSave = storage.hasQuickState(game)
        startLoop()
    }

    fun ejectGame() {
        persistCurrentSRAM()
        stopLoop()
        BBKCore.nativeClearKeys()
        currentGame = null
        hasQuickSave = false
    }

    fun restartCurrentGame() {
        val game = currentGame ?: return
        launch(game)
        showBanner("已重开")
    }

    fun updateTheme(newTheme: BBKLCDTheme) {
        theme = newTheme
        BBKCore.nativeSetTheme(newTheme.index)
    }

    fun cycleSpeed() {
        speed = when {
            speed < 1.5f -> 2f
            speed < 3.0f -> 4f
            else -> 1f
        }
        BBKCore.nativeSetSpeed(speed)
        showBanner("速度 ${speed.toInt()}×")
    }

    fun sendKey(key: BBKKey) = BBKCore.nativeSendKey(key.code)
    fun setHoldKey(key: BBKKey, down: Boolean) = BBKCore.nativeSetHoldKey(key.code, down)
    fun clearKeys() = BBKCore.nativeClearKeys()

    fun saveQuickState() {
        val game = currentGame ?: return
        val bytes = BBKCore.nativeSaveState()
        if (bytes != null && bytes.isNotEmpty()) {
            storage.saveState(game, bytes)
            persistCurrentSRAM()
            hasQuickSave = true
            showBanner("已存档")
        } else {
            showBanner("存档失败")
        }
    }

    fun loadQuickState() {
        val game = currentGame ?: return
        val bytes = storage.loadState(game)
        if (bytes == null || bytes.isEmpty()) {
            showBanner("暂无存档")
            return
        }
        if (BBKCore.nativeLoadState(bytes)) {
            if (loopJob == null) startLoop()
            showBanner("已读档")
        } else {
            showBanner("读档失败")
        }
    }

    fun persistCurrentSRAM() {
        val game = currentGame ?: return
        BBKCore.nativeGetSram()?.takeIf { it.isNotEmpty() }?.let {
            storage.saveSRAM(game, it)
        }
    }

    fun onPause() {
        BBKCore.nativeClearKeys()
        persistCurrentSRAM()
        stopLoop()
    }

    fun onResume() {
        if (currentGame != null && loopJob == null) {
            startLoop()
        }
    }

    fun dispose() {
        persistCurrentSRAM()
        stopLoop()
        scope.cancel()
    }

    private fun startLoop() {
        stopLoop()
        loopJob = scope.launch {
            while (isActive) {
                if (BBKCore.nativeIsShutdown()) {
                    persistCurrentSRAM()
                    stopLoop()
                    showBanner("游戏已退出")
                    break
                }
                BBKCore.nativeStepFrame(frameBitmap)
                frameVersion++
                delay(16L)
            }
        }
    }

    private fun stopLoop() {
        loopJob?.cancel()
        loopJob = null
    }

    private fun showBanner(text: String) {
        statusBanner = text
        bannerJob?.cancel()
        bannerJob = scope.launch {
            delay(1800L)
            statusBanner = null
        }
    }
}
