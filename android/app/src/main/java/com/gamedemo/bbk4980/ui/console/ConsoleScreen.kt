package com.gamedemo.bbk4980.ui.console

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.Eject
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.MoreHoriz
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.gamedemo.bbk4980.core.BBKCore
import com.gamedemo.bbk4980.domain.BBKKey
import com.gamedemo.bbk4980.domain.BBKLCDTheme
import com.gamedemo.bbk4980.engine.BBKEmulatorController
import com.gamedemo.bbk4980.ui.controls.CompactKeyboardView
import com.gamedemo.bbk4980.ui.controls.PhysicalCircleKey
import com.gamedemo.bbk4980.ui.controls.PhysicalPillKey
import com.gamedemo.bbk4980.ui.controls.PhysicalSlidingDPad
import com.gamedemo.bbk4980.ui.deck.PolaroidDeckView
import com.gamedemo.bbk4980.ui.theme.AuspicePalette

@Composable
fun ConsoleScreen(
    controller: BBKEmulatorController,
    isDarkMode: Boolean,
    onToggleDarkMode: () -> Unit
) {
    val palette = remember(isDarkMode) { AuspicePalette(isDarkMode) }
    val isPlaying = controller.currentGame != null

    var showFullKeyboard by remember { mutableStateOf(false) }
    var showSearch by remember { mutableStateOf(false) }
    var searchQuery by remember { mutableStateOf("") }
    var showMenu by remember { mutableStateOf(false) }

    val filePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenMultipleDocuments()
    ) { uris ->
        if (uris.isNotEmpty()) {
            controller.importFiles(uris)
        }
    }

    LaunchedEffect(isDarkMode) {
        if (controller.theme == BBKLCDTheme.PAPER_INK || controller.theme == BBKLCDTheme.OBSIDIAN_IVORY) {
            controller.updateTheme(if (isDarkMode) BBKLCDTheme.OBSIDIAN_IVORY else BBKLCDTheme.PAPER_INK)
        }
    }

    val filteredGames = remember(controller.games, searchQuery) {
        val q = searchQuery.trim()
        if (q.isEmpty()) controller.games else controller.games.filter { it.name.contains(q, ignoreCase = true) }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(palette.canvas)
            .safeDrawingPadding()
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Minimal Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp)
                    .height(32.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                val activeGame = controller.currentGame
                if (activeGame != null) {
                    Row(
                        modifier = Modifier
                            .clip(CircleShape)
                            .clickable {
                                showFullKeyboard = false
                                controller.ejectGame()
                            }
                            .padding(vertical = 4.dp, horizontal = 2.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Eject,
                            contentDescription = "退卡",
                            tint = palette.vermilion,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = activeGame.name,
                            color = palette.ink,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.SemiBold,
                            fontFamily = FontFamily.Serif,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                } else {
                    Text(
                        text = "GameDemo",
                        color = palette.ink,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.SemiBold,
                        fontFamily = FontFamily.Serif
                    )
                }

                Spacer(modifier = Modifier.weight(1f))

                if (isPlaying) {
                    if (showFullKeyboard) {
                        Text(
                            text = "手柄",
                            color = palette.vermilion,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium,
                            modifier = Modifier
                                .clickable { showFullKeyboard = false }
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                    Box {
                        Icon(
                            imageVector = Icons.Rounded.MoreHoriz,
                            contentDescription = "菜单",
                            tint = palette.inkSecondary,
                            modifier = Modifier
                                .size(30.dp)
                                .clickable { showMenu = true }
                                .padding(3.dp)
                        )
                        DropdownMenu(expanded = showMenu, onDismissRequest = { showMenu = false }) {
                            DropdownMenuItem(text = { Text("存档") }, onClick = { showMenu = false; controller.saveQuickState() })
                            DropdownMenuItem(
                                text = { Text("读档") },
                                enabled = controller.hasQuickSave,
                                onClick = { showMenu = false; controller.loadQuickState() }
                            )
                            HorizontalDivider()
                            DropdownMenuItem(
                                text = { Text(if (showFullKeyboard) "切回手柄" else "展开键盘") },
                                onClick = { showMenu = false; showFullKeyboard = !showFullKeyboard }
                            )
                            DropdownMenuItem(
                                text = { Text("词典目录") },
                                onClick = { showMenu = false; controller.sendKey(BBKKey.HOME_MENU) }
                            )
                            DropdownMenuItem(
                                text = { Text("速度 ${controller.speed.toInt()}×") },
                                onClick = { showMenu = false; controller.cycleSpeed() }
                            )
                            BBKLCDTheme.entries.forEach { lcd ->
                                DropdownMenuItem(
                                    text = { Text("墨色 · ${lcd.title}${if (controller.theme == lcd) " ✓" else ""}") },
                                    onClick = { showMenu = false; controller.updateTheme(lcd) }
                                )
                            }
                            DropdownMenuItem(
                                text = { Text(if (isDarkMode) "浅色宣纸" else "深色玄墨") },
                                onClick = { showMenu = false; onToggleDarkMode() }
                            )
                            HorizontalDivider()
                            DropdownMenuItem(text = { Text("重开") }, onClick = { showMenu = false; controller.restartCurrentGame() })
                        }
                    }
                } else {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.Add,
                            contentDescription = "导入",
                            tint = palette.inkSecondary,
                            modifier = Modifier
                                .size(28.dp)
                                .clickable { filePicker.launch(arrayOf("*/*")) }
                                .padding(4.dp)
                        )
                        Icon(
                            imageVector = if (showSearch) Icons.Rounded.Close else Icons.Rounded.Search,
                            contentDescription = "搜索",
                            tint = if (showSearch) palette.vermilion else palette.inkSecondary,
                            modifier = Modifier
                                .size(28.dp)
                                .clickable {
                                    showSearch = !showSearch
                                    if (!showSearch) searchQuery = ""
                                }
                                .padding(4.dp)
                        )
                        Icon(
                            imageVector = if (isDarkMode) Icons.Rounded.LightMode else Icons.Rounded.DarkMode,
                            contentDescription = "主题",
                            tint = palette.inkSecondary,
                            modifier = Modifier
                                .size(28.dp)
                                .clickable { onToggleDarkMode() }
                                .padding(4.dp)
                        )
                    }
                }
            }

            // Maximized Game Screen
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp)
                    .aspectRatio(BBKCore.LCD_WIDTH.toFloat() / BBKCore.LCD_HEIGHT.toFloat())
                    .shadow(10.dp, RoundedCornerShape(14.dp))
                    .clip(RoundedCornerShape(14.dp))
                    .background(if (isPlaying) palette.lcdBezel else palette.surface)
                    .border(0.6.dp, palette.hairline, RoundedCornerShape(14.dp))
                    .padding(4.dp),
                contentAlignment = Alignment.Center
            ) {
                if (isPlaying) {
                    val tick = controller.frameVersion
                    Canvas(
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(RoundedCornerShape(10.dp))
                    ) {
                        @Suppress("UNUSED_EXPRESSION")
                        tick
                        drawImage(
                            image = controller.frameBitmap.asImageBitmap(),
                            dstOffset = IntOffset.Zero,
                            dstSize = IntSize(size.width.toInt(), size.height.toInt()),
                            filterQuality = FilterQuality.None
                        )
                    }
                } else {
                    StandbyDotScreen(
                        palette = palette,
                        hasBIOS = controller.hasBIOS,
                        onImportClick = { filePicker.launch(arrayOf("*/*")) }
                    )
                }

                controller.statusBanner?.let { msg ->
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .padding(bottom = 10.dp)
                            .clip(CircleShape)
                            .background(palette.surface.copy(alpha = 0.92f))
                            .border(0.5.dp, palette.hairline, CircleShape)
                            .padding(horizontal = 12.dp, vertical = 5.dp)
                    ) {
                        Text(text = msg, color = palette.ink, fontSize = 11.sp, fontWeight = FontWeight.Medium)
                    }
                }
            }

            if (!isPlaying) {
                Box(
                    modifier = Modifier
                        .padding(top = 14.dp)
                        .width(68.dp)
                        .height(3.5.dp)
                        .clip(CircleShape)
                        .background(palette.inkMuted.copy(alpha = 0.34f))
                )
            }

            Spacer(modifier = Modifier.weight(1f))

            AnimatedContent(targetState = isPlaying, label = "bottomMorph") { playing ->
                if (playing) {
                    if (showFullKeyboard) {
                        Box(modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)) {
                            CompactKeyboardView(palette = palette) { controller.sendKey(it) }
                        }
                    } else {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 12.dp),
                            verticalArrangement = Arrangement.spacedBy(22.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                PhysicalSlidingDPad(palette = palette) { dir ->
                                    if (dir != null) controller.setHoldKey(dir, true) else controller.clearKeys()
                                }

                                Column(
                                    modifier = Modifier.width(152.dp),
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                                        PhysicalCircleKey("输入", 76.dp, true, palette) { controller.sendKey(BBKKey.ENTER) }
                                    }
                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Start) {
                                        PhysicalCircleKey("跳出", 66.dp, false, palette) { controller.sendKey(BBKKey.EXIT) }
                                    }
                                }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                PhysicalPillKey("上页", palette, Modifier.weight(1f)) { controller.sendKey(BBKKey.PG_UP) }
                                PhysicalPillKey("下页", palette, Modifier.weight(1f)) { controller.sendKey(BBKKey.PG_DN) }
                                PhysicalPillKey("帮助", palette, Modifier.weight(1f)) { controller.sendKey(BBKKey.HELP) }
                                PhysicalPillKey("空格", palette, Modifier.weight(1f)) { controller.sendKey(BBKKey.SPACE) }
                            }
                        }
                    }
                } else {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 10.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        if (showSearch) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 22.dp)
                                    .clip(CircleShape)
                                    .background(palette.surface)
                                    .border(0.5.dp, palette.hairline, CircleShape)
                                    .padding(horizontal = 14.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                BasicTextField(
                                    value = searchQuery,
                                    onValueChange = { searchQuery = it },
                                    singleLine = true,
                                    textStyle = TextStyle(color = palette.ink, fontSize = 14.sp),
                                    cursorBrush = SolidColor(palette.vermilion),
                                    modifier = Modifier.weight(1f),
                                    decorationBox = { inner ->
                                        if (searchQuery.isEmpty()) {
                                            Text("找一张卡...", color = palette.inkMuted, fontSize = 14.sp)
                                        }
                                        inner()
                                    }
                                )
                            }
                        }

                        PolaroidDeckView(
                            games = filteredGames,
                            palette = palette,
                            hasProgress = { controller.hasSavedProgress(it) },
                            onInsert = { game ->
                                showSearch = false
                                searchQuery = ""
                                controller.launch(game)
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun StandbyDotScreen(
    palette: AuspicePalette,
    hasBIOS: Boolean,
    onImportClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .clip(RoundedCornerShape(10.dp))
            .background(palette.lcdBezel),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val step = 28f
            val dotColor = palette.inkMuted.copy(alpha = if (palette.isDark) 0.18f else 0.24f)
            var y = step / 2f
            while (y < size.height) {
                var x = step / 2f
                while (x < size.width) {
                    drawRect(dotColor, Offset(x, y), Size(3f, 3f))
                    x += step
                }
                y += step
            }
        }

        if (hasBIOS) {
            Box(
                modifier = Modifier
                    .size(7.dp)
                    .clip(CircleShape)
                    .background(palette.vermilion.copy(alpha = 0.65f))
            )
        } else {
            Row(
                modifier = Modifier
                    .clip(CircleShape)
                    .background(palette.surface.copy(alpha = 0.92f))
                    .border(0.5.dp, palette.hairline, CircleShape)
                    .clickable { onImportClick() }
                    .padding(horizontal = 14.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(Icons.Rounded.Add, contentDescription = null, tint = palette.vermilion, modifier = Modifier.size(16.dp))
                Text("导入 8.BIN / E.BIN 与 .gam", color = palette.ink, fontSize = 13.sp, fontFamily = FontFamily.Serif)
            }
        }
    }
}
