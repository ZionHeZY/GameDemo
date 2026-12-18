package com.gamedemo.bbk4980.engine

import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import com.gamedemo.bbk4980.domain.BBKGameItem
import java.io.File

class BBKStorage(private val context: Context) {
    data class ImportSummary(var biosImported: Int = 0, var romsImported: Int = 0)

    private val biosParentDir = File(context.filesDir, "BIOS")
    private val biosDir = File(biosParentDir, "gam4980")
    private val romsDir = File(context.filesDir, "ROMs")
    private val savesDir = File(context.filesDir, "BBKSaves")

    init {
        ensureDirectories()
        syncBundledAssetsIfPresent()
    }

    private fun ensureDirectories() {
        biosDir.mkdirs()
        romsDir.mkdirs()
        savesDir.mkdirs()
    }

    /// Optional local dev convenience: copies BIOS/ROMs from assets/ if bundled.
    private fun syncBundledAssetsIfPresent() {
        runCatching {
            context.assets.list("BIOS/gam4980")?.forEach { name ->
                val upper = name.uppercase()
                if (upper == "8.BIN" || upper == "E.BIN") {
                    val dst = File(biosDir, upper)
                    if (!dst.exists()) {
                        context.assets.open("BIOS/gam4980/$name").use { input ->
                            dst.outputStream().use { input.copyTo(it) }
                        }
                    }
                }
            }
            context.assets.list("ROMs")?.forEach { name ->
                if (name.endsWith(".gam", ignoreCase = true)) {
                    val dst = File(romsDir, name)
                    if (!dst.exists()) {
                        context.assets.open("ROMs/$name").use { input ->
                            dst.outputStream().use { input.copyTo(it) }
                        }
                    }
                }
            }
        }
    }

    val hasBIOS: Boolean
        get() = File(biosDir, "8.BIN").exists() && File(biosDir, "E.BIN").exists()

    fun resolveBIOSParentPath(): String? = if (hasBIOS) biosParentDir.absolutePath else null

    fun loadGameCatalog(): List<BBKGameItem> {
        val featuredSet = BBKGameItem.FEATURED_ORDER.toSet()
        val items = romsDir.listFiles()
            .orEmpty()
            .filter { it.isFile && it.extension.equals("gam", ignoreCase = true) }
            .map { file ->
                val name = file.nameWithoutExtension
                BBKGameItem(
                    id = name,
                    name = name,
                    file = file,
                    fileSizeKB = maxOf(1, (file.length() / 1024L).toInt()),
                    isFeatured = name in featuredSet
                )
            }
            .sortedWith { a, b ->
                val ia = BBKGameItem.FEATURED_ORDER.indexOf(a.name)
                val ib = BBKGameItem.FEATURED_ORDER.indexOf(b.name)
                when {
                    ia >= 0 && ib >= 0 -> ia.compareTo(ib)
                    ia >= 0 -> -1
                    ib >= 0 -> 1
                    else -> a.name.compareTo(b.name)
                }
            }
        return items + BBKGameItem.SYSTEM_MENU
    }

    fun importUris(uris: List<Uri>): ImportSummary {
        ensureDirectories()
        val summary = ImportSummary()
        val resolver = context.contentResolver

        for (uri in uris) {
            val fileName = queryDisplayName(uri) ?: continue
            val upper = fileName.uppercase()
            val target: File? = when {
                upper == "8.BIN" || upper == "E.BIN" -> File(biosDir, upper)
                fileName.endsWith(".gam", ignoreCase = true) -> File(romsDir, fileName)
                else -> null
            }
            if (target != null) {
                val ok = runCatching {
                    resolver.openInputStream(uri)?.use { input ->
                        target.outputStream().use { input.copyTo(it) }
                    } != null
                }.getOrDefault(false)

                if (ok) {
                    if (upper == "8.BIN" || upper == "E.BIN") summary.biosImported++ else summary.romsImported++
                }
            }
        }
        return summary
    }

    private fun queryDisplayName(uri: Uri): String? {
        context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { cursor ->
            if (cursor.moveToFirst()) {
                val idx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                if (idx >= 0) return cursor.getString(idx)
            }
        }
        return uri.lastPathSegment?.substringAfterLast('/')
    }

    private fun safeId(game: BBKGameItem): String = game.id.replace("/", "_")

    private fun sramFile(game: BBKGameItem) = File(savesDir, "${safeId(game)}.sram")
    private fun stateFile(game: BBKGameItem) = File(savesDir, "${safeId(game)}.state")

    fun hasQuickState(game: BBKGameItem): Boolean = stateFile(game).exists()
    fun hasSavedProgress(game: BBKGameItem): Boolean = stateFile(game).exists() || sramFile(game).exists()

    fun loadSRAM(game: BBKGameItem): ByteArray? = sramFile(game).takeIf { it.exists() }?.readBytes()
    fun saveSRAM(game: BBKGameItem, bytes: ByteArray) { runCatching { sramFile(game).writeBytes(bytes) } }

    fun loadState(game: BBKGameItem): ByteArray? = stateFile(game).takeIf { it.exists() }?.readBytes()
    fun saveState(game: BBKGameItem, bytes: ByteArray) { runCatching { stateFile(game).writeBytes(bytes) } }
}
