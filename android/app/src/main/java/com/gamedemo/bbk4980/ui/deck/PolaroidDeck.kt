package com.gamedemo.bbk4980.ui.deck

import android.view.HapticFeedbackConstants
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import com.gamedemo.bbk4980.domain.BBKGameItem
import com.gamedemo.bbk4980.domain.PixelGlyphKind
import com.gamedemo.bbk4980.ui.theme.AuspicePalette
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

private enum class DragAxis { NONE, HORIZONTAL, VERTICAL_UP }

@Composable
fun PolaroidDeckView(
    games: List<BBKGameItem>,
    palette: AuspicePalette,
    hasProgress: (BBKGameItem) -> Boolean,
    onInsert: (BBKGameItem) -> Unit
) {
    val view = LocalView.current
    val density = LocalDensity.current
    val scope = rememberCoroutineScope()

    var currentIndex by remember { mutableIntStateOf(0) }
    var dragCards by remember { mutableFloatStateOf(0f) }
    var liftPx by remember { mutableFloatStateOf(0f) }
    var dragAxis by remember { mutableStateOf(DragAxis.NONE) }
    var insertingId by remember { mutableStateOf<String?>(null) }
    var lastTickIndex by remember { mutableIntStateOf(0) }

    val cardStepPx = with(density) { 116.dp.toPx() }
    val safeIndex = if (games.isEmpty()) 0 else currentIndex.coerceIn(0, games.lastIndex)

    LaunchedEffect(games.size) {
        if (currentIndex >= games.size) {
            currentIndex = max(0, games.size - 1)
            lastTickIndex = currentIndex
        }
        dragCards = 0f
        liftPx = 0f
    }

    val targetPos = if (games.isEmpty()) 0f else {
        val raw = safeIndex + dragCards
        val maxPos = (games.size - 1).toFloat()
        when {
            raw < 0f -> raw * 0.28f
            raw > maxPos -> maxPos + (raw - maxPos) * 0.28f
            else -> raw
        }
    }

    val animatedPos by animateFloatAsState(
        targetValue = targetPos,
        animationSpec = if (dragAxis == DragAxis.HORIZONTAL) {
            spring(stiffness = Spring.StiffnessHigh)
        } else {
            spring(dampingRatio = 0.84f, stiffness = 360f)
        },
        label = "deckPos"
    )

    val centerInt = animatedPos.roundToInt().coerceIn(0, max(0, games.size - 1))
    val visibleRange = if (games.isEmpty()) IntRange.EMPTY else max(0, centerInt - 4)..min(games.lastIndex, centerInt + 4)

    fun triggerInsert(game: BBKGameItem) {
        if (insertingId != null) return
        view.performHapticFeedback(HapticFeedbackConstants.CONTEXT_CLICK)
        insertingId = game.id
        scope.launch {
            delay(180L)
            onInsert(game)
            insertingId = null
        }
    }

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(250.dp)
                .pointerInput(games, safeIndex, insertingId) {
                    var totalDx = 0f
                    var totalDy = 0f
                    detectDragGestures(
                        onDragStart = {
                            totalDx = 0f
                            totalDy = 0f
                            dragAxis = DragAxis.NONE
                        },
                        onDragCancel = {
                            dragAxis = DragAxis.NONE
                            dragCards = 0f
                            liftPx = 0f
                        },
                        onDragEnd = {
                            when (dragAxis) {
                                DragAxis.HORIZONTAL -> {
                                    val shift = (-totalDx / cardStepPx).coerceIn(-10f, 10f)
                                    val target = (safeIndex + shift).roundToInt().coerceIn(0, max(0, games.size - 1))
                                    currentIndex = target
                                    lastTickIndex = target
                                    dragCards = 0f
                                }
                                DragAxis.VERTICAL_UP -> {
                                    val thresholdPx = with(density) { 46.dp.toPx() }
                                    if (liftPx < -thresholdPx && games.isNotEmpty()) {
                                        val g = games[safeIndex]
                                        liftPx = 0f
                                        triggerInsert(g)
                                    } else {
                                        liftPx = 0f
                                    }
                                }
                                DragAxis.NONE -> Unit
                            }
                            dragAxis = DragAxis.NONE
                        }
                    ) { change, dragAmount ->
                        if (games.isEmpty() || insertingId != null) return@detectDragGestures
                        change.consume()
                        totalDx += dragAmount.x
                        totalDy += dragAmount.y

                        if (dragAxis == DragAxis.NONE) {
                            val adx = abs(totalDx)
                            val ady = abs(totalDy)
                            if (ady > adx * 1.15f && totalDy < -12f) {
                                dragAxis = DragAxis.VERTICAL_UP
                            } else if (adx >= 10f) {
                                dragAxis = DragAxis.HORIZONTAL
                            }
                        }

                        when (dragAxis) {
                            DragAxis.HORIZONTAL -> {
                                dragCards = -totalDx / cardStepPx
                                val nearest = (safeIndex + dragCards).roundToInt().coerceIn(0, games.lastIndex)
                                if (nearest != lastTickIndex) {
                                    lastTickIndex = nearest
                                    view.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK)
                                }
                            }
                            DragAxis.VERTICAL_UP -> {
                                liftPx = if (totalDy < 0f) max(-320f, totalDy) else totalDy * 0.15f
                            }
                            DragAxis.NONE -> Unit
                        }
                    }
                },
            contentAlignment = Alignment.Center
        ) {
            if (games.isEmpty()) {
                Text(
                    text = "没有匹配的游戏卡",
                    color = palette.inkMuted,
                    fontSize = 13.sp,
                    fontFamily = FontFamily.Serif
                )
            } else {
                for (idx in visibleRange) {
                    val game = games[idx]
                    val rel = idx - animatedPos
                    val absRel = abs(rel)
                    val isCenter = idx == safeIndex && dragAxis != DragAxis.HORIZONTAL
                    val isInserting = insertingId == game.id

                    val insertLift by animateFloatAsState(
                        targetValue = if (isInserting) -420f else 0f,
                        animationSpec = spring(dampingRatio = 0.82f, stiffness = 360f),
                        label = "insertLift"
                    )
                    val insertScale by animateFloatAsState(
                        targetValue = if (isInserting) 0.72f else 1f,
                        animationSpec = spring(dampingRatio = 0.82f, stiffness = 360f),
                        label = "insertScale"
                    )
                    val insertAlpha by animateFloatAsState(
                        targetValue = if (isInserting) 0f else 1f,
                        animationSpec = spring(dampingRatio = 0.82f, stiffness = 360f),
                        label = "insertAlpha"
                    )

                    val xPx = rel * cardStepPx
                    val arcYPx = with(density) { (absRel * absRel * 6.5f).dp.toPx() }
                    val finalYPx = if (isInserting) insertLift else arcYPx + (if (isCenter) min(0f, liftPx) else 0f)
                    val scale = max(0.80f, 1.03f - absRel * 0.11f) * insertScale
                    val alpha = max(0f, 1f - max(0f, absRel - 2.6f) * 0.85f) * insertAlpha
                    val z = 100f - absRel * 10f + if (isCenter && liftPx < 0f) 50f else 0f

                    PolaroidGameCard(
                        game = game,
                        index = idx,
                        palette = palette,
                        hasDot = hasProgress(game),
                        isFocused = absRel < 0.45f,
                        modifier = Modifier
                            .zIndex(z)
                            .width(152.dp)
                            .height(208.dp)
                            .graphicsLayer {
                                translationX = xPx
                                translationY = finalYPx
                                rotationZ = rel * 5.4f
                                scaleX = scale
                                scaleY = scale
                                this.alpha = alpha
                            }
                            .clickable(
                                interactionSource = remember { androidx.compose.foundation.interaction.MutableInteractionSource() },
                                indication = null
                            ) {
                                if (idx == safeIndex) {
                                    triggerInsert(game)
                                } else {
                                    view.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK)
                                    currentIndex = idx
                                    lastTickIndex = idx
                                    dragCards = 0f
                                }
                            }
                    )
                }
            }
        }

        if (games.size > 1) {
            AuspiceDeckScrubber(
                count = games.size,
                position = animatedPos,
                palette = palette,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 26.dp)
            ) { newIdx ->
                val clamped = newIdx.coerceIn(0, games.lastIndex)
                if (clamped != currentIndex) {
                    view.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK)
                    currentIndex = clamped
                    lastTickIndex = clamped
                    dragCards = 0f
                }
            }
        }
    }
}

@Composable
private fun AuspiceDeckScrubber(
    count: Int,
    position: Float,
    palette: AuspicePalette,
    modifier: Modifier = Modifier,
    onScrub: (Int) -> Unit
) {
    var widthPx by remember { mutableIntStateOf(1) }
    val progress = if (count <= 1) 0f else (position / (count - 1f)).coerceIn(0f, 1f)

    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(24.dp)
                .onSizeChanged { widthPx = max(1, it.width) }
                .pointerInput(count) {
                    detectTapGestures { offset ->
                        val ratio = (offset.x / max(1, widthPx)).coerceIn(0f, 1f)
                        onScrub((ratio * (count - 1)).roundToInt())
                    }
                }
                .pointerInput(count) {
                    detectHorizontalDragGestures { change, _ ->
                        change.consume()
                        val ratio = (change.position.x / max(1, widthPx)).coerceIn(0f, 1f)
                        onScrub((ratio * (count - 1)).roundToInt())
                    }
                },
            contentAlignment = Alignment.CenterStart
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                for (i in 0 until 31) {
                    val major = i % 5 == 0
                    Box(
                        modifier = Modifier
                            .width(1.dp)
                            .height(if (major) 9.dp else 5.dp)
                            .background(if (major) palette.inkMuted.copy(alpha = 0.75f) else palette.hairline)
                    )
                }
            }

            Box(
                modifier = Modifier
                    .offset { IntOffset(((widthPx - 6) * progress).roundToInt(), 0) }
                    .width(2.5.dp)
                    .height(15.dp)
                    .clip(CircleShape)
                    .background(palette.vermilion)
            )
        }

        Text(
            text = "${(position.roundToInt() + 1).coerceIn(1, count)} / $count",
            color = palette.inkMuted,
            fontSize = 10.sp,
            fontFamily = FontFamily.Monospace,
            fontWeight = FontWeight.Medium
        )
    }
}

@Composable
private fun PolaroidGameCard(
    game: BBKGameItem,
    index: Int,
    palette: AuspicePalette,
    hasDot: Boolean,
    isFocused: Boolean,
    modifier: Modifier = Modifier
) {
    val glyph = remember(game.id, index) { game.glyphKind(index) }
    val paperTop = if (palette.isDark) Color(0xFFF5F0E7) else Color(0xFFFEFCF7)
    val paperBottom = if (palette.isDark) Color(0xFFE9E3D8) else Color(0xFFF5F2EA)
    val paperInk = Color(0xFF201D19)

    val artBg = when (glyph) {
        PixelGlyphKind.TOWER -> Color(0xFF1E1D1B)
        PixelGlyphKind.SWORD -> Color(0xFF221F1E)
        PixelGlyphKind.CASTLE -> Color(0xFF1D2120)
        PixelGlyphKind.MOUNTAIN -> Color(0xFF1E2025)
        PixelGlyphKind.BOOK -> Color(0xFF24221F)
        PixelGlyphKind.CREST -> Color(0xFF201F1D)
        PixelGlyphKind.SPARK -> Color(0xFF1F211F)
    }

    val shape = RoundedCornerShape(12.dp)
    Column(
        modifier = modifier
            .shadow(
                elevation = if (isFocused) 16.dp else 6.dp,
                shape = shape,
                ambientColor = Color.Black.copy(alpha = if (palette.isDark) 0.7f else 0.25f),
                spotColor = Color.Black.copy(alpha = if (palette.isDark) 0.7f else 0.25f)
            )
            .clip(shape)
            .background(Brush.verticalGradient(listOf(paperTop, paperBottom)))
            .border(0.6.dp, Color.White.copy(alpha = 0.65f), shape)
    ) {
        Box(
            modifier = Modifier
                .padding(start = 9.dp, end = 9.dp, top = 9.dp)
                .fillMaxWidth()
                .aspectRatio(1f)
                .clip(RoundedCornerShape(6.dp))
                .background(artBg)
                .border(0.5.dp, Color.Black.copy(alpha = 0.14f), RoundedCornerShape(6.dp))
        ) {
            PixelCoverGlyph(
                kind = glyph,
                accent = palette.vermilion,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(18.dp)
            )
        }

        Spacer(modifier = Modifier.weight(1f))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 12.dp, end = 12.dp, bottom = 13.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = game.name,
                color = paperInk,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                fontFamily = FontFamily.Serif,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Box(
                modifier = Modifier
                    .size(6.dp)
                    .clip(CircleShape)
                    .background(if (hasDot) palette.vermilion else paperInk.copy(alpha = 0.15f))
            )
        }
    }
}

@Composable
private fun PixelCoverGlyph(kind: PixelGlyphKind, accent: Color, modifier: Modifier = Modifier) {
    val pattern = remember(kind) {
        when (kind) {
            PixelGlyphKind.TOWER -> listOf(
                "....2....", "...222...", "..11111..", "...101...", "..11111..",
                ".1110111.", "..11111..", ".1110111.", "111000111"
            )
            PixelGlyphKind.SWORD -> listOf(
                ".......2.", "......21.", ".....11..", "....11...", ".1.11....",
                "..11.....", ".11.1....", "21.......", "2........"
            )
            PixelGlyphKind.CASTLE -> listOf(
                "....2....", "....22...", "1.1.1.1.1", "111111111", ".1111111.",
                ".1100011.", ".1100011.", "111000111", "111000111"
            )
            PixelGlyphKind.MOUNTAIN -> listOf(
                "......22.", "......22.", ".........", "...1.....", "..111....",
                ".11111.1.", "111111111", "111111111", "111111111"
            )
            PixelGlyphKind.BOOK -> listOf(
                ".1111111.", "110000011", "110222011", "110000011", "110111011",
                "110110011", "110000011", "111111111", ".1111111."
            )
            PixelGlyphKind.CREST -> listOf(
                "....1....", "...111...", "..11211..", ".1122211.", "112202211",
                ".1122211.", "..11211..", "...111...", "....1...."
            )
            PixelGlyphKind.SPARK -> listOf(
                "....1....", "....1....", "..1.1.1..", "...121...", "111222111",
                "...121...", "..1.1.1..", "....1....", "....1...."
            )
        }
    }

    Canvas(modifier = modifier) {
        val rows = pattern.size
        val cols = pattern[0].length
        val cell = min(size.width / cols, size.height / rows)
        val ox = (size.width - cell * cols) / 2f
        val oy = (size.height - cell * rows) / 2f
        val ivory = Color(0xFFE9E3D7)

        for (r in 0 until rows) {
            val line = pattern[r]
            for (c in 0 until cols) {
                val ch = line[c]
                if (ch == '1' || ch == '2') {
                    drawRect(
                        color = if (ch == '2') accent else ivory,
                        topLeft = Offset(ox + c * cell + 1f, oy + r * cell + 1f),
                        size = Size(max(1f, cell - 2f), max(1f, cell - 2f))
                    )
                }
            }
        }
    }
}
