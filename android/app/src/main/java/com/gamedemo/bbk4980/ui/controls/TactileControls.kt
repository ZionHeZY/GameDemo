package com.gamedemo.bbk4980.ui.controls

import android.view.HapticFeedbackConstants
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.gamedemo.bbk4980.domain.BBKKey
import com.gamedemo.bbk4980.ui.theme.AuspicePalette
import kotlin.math.abs
import kotlin.math.hypot

@Composable
fun PhysicalCircleKey(
    title: String,
    diameter: Dp,
    isPrimary: Boolean,
    palette: AuspicePalette,
    onPress: () -> Unit
) {
    val view = LocalView.current
    var isDown by remember { mutableStateOf(false) }

    val travel by animateDpAsState(
        targetValue = if (isDown) 3.5.dp else 0.dp,
        animationSpec = spring(dampingRatio = 0.72f, stiffness = 700f),
        label = "circleTravel"
    )
    val skirtDepth by animateDpAsState(
        targetValue = if (isDown) 0.5.dp else 4.dp,
        animationSpec = spring(dampingRatio = 0.72f, stiffness = 700f),
        label = "circleSkirt"
    )

    val capTop = when {
        isPrimary && palette.isDark -> Color(0xFFE65E40)
        isPrimary -> Color(0xFFD64A38)
        palette.isDark -> Color(0xFF373531)
        else -> Color(0xFFFDFBF5)
    }
    val capBottom = when {
        isPrimary && palette.isDark -> Color(0xFFB33824)
        isPrimary -> Color(0xFFA82B1F)
        palette.isDark -> Color(0xFF22211E)
        else -> Color(0xFFE7E1D6)
    }
    val skirtColor = when {
        isPrimary -> Color(0xFF7A1F14)
        palette.isDark -> Color(0xFF131210)
        else -> Color(0xFFC2B9AA)
    }
    val wellColor = if (palette.isDark) Color.Black.copy(alpha = 0.62f) else Color(0xFFC7BEAF).copy(alpha = 0.65f)

    Box(
        modifier = Modifier
            .size(diameter + 10.dp)
            .pointerInput(Unit) {
                awaitEachGesture {
                    awaitFirstDown(requireUnconsumed = false)
                    isDown = true
                    view.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY)
                    onPress()
                    waitForUpOrCancellation()
                    isDown = false
                }
            },
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .size(diameter + 6.dp)
                .clip(CircleShape)
                .background(wellColor)
                .border(
                    1.dp,
                    Brush.verticalGradient(listOf(Color.Black.copy(alpha = 0.28f), Color.White.copy(alpha = if (palette.isDark) 0.08f else 0.55f))),
                    CircleShape
                )
        )

        Box(
            modifier = Modifier
                .offset(y = skirtDepth)
                .size(diameter)
                .shadow(if (isDown) 2.dp else 9.dp, CircleShape)
                .clip(CircleShape)
                .background(skirtColor)
        )

        Box(
            modifier = Modifier
                .offset(y = travel)
                .size(diameter)
                .clip(CircleShape)
                .background(Brush.verticalGradient(if (isDown) listOf(capBottom, capTop) else listOf(capTop, capBottom)))
                .border(
                    1.dp,
                    Brush.verticalGradient(
                        listOf(
                            Color.White.copy(alpha = if (isDown) 0.08f else if (isPrimary) 0.34f else if (palette.isDark) 0.16f else 0.85f),
                            Color.Black.copy(alpha = if (isDown) 0.25f else 0.12f)
                        )
                    ),
                    CircleShape
                ),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = title,
                color = if (isPrimary) Color.White else palette.ink,
                fontSize = if (isPrimary) 17.sp else 15.sp,
                fontWeight = if (isPrimary) FontWeight.SemiBold else FontWeight.Medium,
                fontFamily = FontFamily.Serif
            )
        }
    }
}

@Composable
fun PhysicalPillKey(
    label: String,
    palette: AuspicePalette,
    modifier: Modifier = Modifier,
    height: Dp = 38.dp,
    isAccent: Boolean = false,
    onPress: () -> Unit
) {
    val view = LocalView.current
    var isDown by remember { mutableStateOf(false) }

    val travel by animateDpAsState(
        targetValue = if (isDown) 2.2.dp else 0.dp,
        animationSpec = spring(dampingRatio = 0.75f, stiffness = 760f),
        label = "pillTravel"
    )
    val wall by animateDpAsState(
        targetValue = if (isDown) 0.4.dp else 2.5.dp,
        animationSpec = spring(dampingRatio = 0.75f, stiffness = 760f),
        label = "pillWall"
    )

    val shape = RoundedCornerShape(11.dp)
    val topColor = when {
        isAccent -> palette.vermilion
        palette.isDark -> Color(0xFF302F2B)
        else -> Color(0xFFFCF9F3)
    }
    val bottomColor = when {
        isAccent -> palette.vermilion.copy(alpha = 0.84f)
        palette.isDark -> Color(0xFF22211F)
        else -> Color(0xFFEBE4D9)
    }
    val wallColor = when {
        isAccent -> Color(0xFF802417)
        palette.isDark -> Color.Black.copy(alpha = 0.65f)
        else -> Color(0xFFC4BDAD)
    }

    Box(
        modifier = modifier
            .height(height + 4.dp)
            .pointerInput(Unit) {
                awaitEachGesture {
                    awaitFirstDown(requireUnconsumed = false)
                    isDown = true
                    view.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP)
                    onPress()
                    waitForUpOrCancellation()
                    isDown = false
                }
            },
        contentAlignment = Alignment.TopCenter
    ) {
        Box(
            modifier = Modifier
                .offset(y = wall)
                .fillMaxWidth()
                .height(height)
                .clip(shape)
                .background(wallColor)
        )

        Box(
            modifier = Modifier
                .offset(y = travel)
                .fillMaxWidth()
                .height(height)
                .clip(shape)
                .background(Brush.verticalGradient(listOf(topColor, bottomColor)))
                .border(
                    0.8.dp,
                    Brush.verticalGradient(
                        listOf(
                            Color.White.copy(alpha = if (isDown) 0.06f else if (palette.isDark) 0.12f else 0.75f),
                            Color.Black.copy(alpha = 0.10f)
                        )
                    ),
                    shape
                ),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = label,
                color = if (isAccent) Color.White else palette.inkSecondary,
                fontSize = 12.sp,
                fontWeight = if (isAccent) FontWeight.SemiBold else FontWeight.Medium
            )
        }
    }
}

@Composable
fun PhysicalSlidingDPad(
    palette: AuspicePalette,
    onDirectionChange: (BBKKey?) -> Unit
) {
    val view = LocalView.current
    val density = LocalDensity.current
    val sizeDp = 172.dp
    val totalSizeDp = sizeDp + 10.dp
    val centerPx = with(density) { (totalSizeDp / 2).toPx() }
    val deadzonePx = with(density) { 12.dp.toPx() }

    var activeKey by remember { mutableStateOf<BBKKey?>(null) }

    val targetRotX = when (activeKey) {
        BBKKey.UP -> 11f
        BBKKey.DOWN -> -11f
        else -> 0f
    }
    val targetRotY = when (activeKey) {
        BBKKey.LEFT -> -11f
        BBKKey.RIGHT -> 11f
        else -> 0f
    }

    val rotX by animateFloatAsState(targetRotX, spring(dampingRatio = 0.72f, stiffness = 560f), label = "rotX")
    val rotY by animateFloatAsState(targetRotY, spring(dampingRatio = 0.72f, stiffness = 560f), label = "rotY")

    fun resolve(pos: Offset): BBKKey? {
        val dx = pos.x - centerPx
        val dy = pos.y - centerPx
        if (hypot(dx, dy) <= deadzonePx) return null
        return if (abs(dx) > abs(dy)) {
            if (dx > 0f) BBKKey.RIGHT else BBKKey.LEFT
        } else {
            if (dy > 0f) BBKKey.DOWN else BBKKey.UP
        }
    }

    val wellColor = if (palette.isDark) Color.Black.copy(alpha = 0.65f) else Color(0xFFC9C1B3).copy(alpha = 0.70f)
    val discTop = if (palette.isDark) Color(0xFF33312E) else Color(0xFFFBF8F2)
    val discBottom = if (palette.isDark) Color(0xFF201F1C) else Color(0xFFE4DED2)

    Box(
        modifier = Modifier
            .size(totalSizeDp)
            .pointerInput(Unit) {
                awaitEachGesture {
                    val down = awaitFirstDown(requireUnconsumed = false)
                    var last = resolve(down.position)
                    activeKey = last
                    if (last != null) {
                        view.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY)
                        onDirectionChange(last)
                    }
                    while (true) {
                        val event = awaitPointerEvent()
                        val change = event.changes.firstOrNull { it.id == down.id }
                        if (change == null || !change.pressed) break
                        change.consume()
                        val next = resolve(change.position)
                        if (next != last) {
                            last = next
                            activeKey = next
                            if (next != null) {
                                view.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK)
                            }
                            onDirectionChange(next)
                        }
                    }
                    if (activeKey != null) {
                        activeKey = null
                        onDirectionChange(null)
                    }
                }
            },
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .size(sizeDp + 8.dp)
                .clip(CircleShape)
                .background(wellColor)
                .border(
                    1.dp,
                    Brush.verticalGradient(listOf(Color.Black.copy(alpha = 0.30f), Color.White.copy(alpha = if (palette.isDark) 0.08f else 0.60f))),
                    CircleShape
                )
        )

        Box(
            modifier = Modifier
                .size(sizeDp)
                .graphicsLayer {
                    rotationX = rotX
                    rotationY = rotY
                    cameraDistance = 12f * density.density
                }
                .shadow(if (activeKey == null) 10.dp else 6.dp, CircleShape)
                .clip(CircleShape)
                .background(Brush.verticalGradient(listOf(discTop, discBottom)))
                .border(
                    1.dp,
                    Brush.verticalGradient(listOf(Color.White.copy(alpha = if (palette.isDark) 0.16f else 0.85f), Color.Black.copy(alpha = 0.14f))),
                    CircleShape
                ),
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .width(44.dp)
                    .height(sizeDp - 32.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(palette.well.copy(alpha = if (palette.isDark) 0.72f else 0.62f))
            )
            Box(
                modifier = Modifier
                    .width(sizeDp - 32.dp)
                    .height(44.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(palette.well.copy(alpha = if (palette.isDark) 0.72f else 0.62f))
            )

            DirectionGlyph(Icons.Rounded.KeyboardArrowUp, activeKey == BBKKey.UP, palette, Modifier.offset(y = (-54).dp))
            DirectionGlyph(Icons.Rounded.KeyboardArrowDown, activeKey == BBKKey.DOWN, palette, Modifier.offset(y = 54.dp))
            DirectionGlyph(Icons.AutoMirrored.Rounded.KeyboardArrowLeft, activeKey == BBKKey.LEFT, palette, Modifier.offset(x = (-54).dp))
            DirectionGlyph(Icons.AutoMirrored.Rounded.KeyboardArrowRight, activeKey == BBKKey.RIGHT, palette, Modifier.offset(x = 54.dp))

            Box(
                modifier = Modifier
                    .size(24.dp)
                    .clip(CircleShape)
                    .background(
                        Brush.verticalGradient(
                            listOf(
                                Color.Black.copy(alpha = if (palette.isDark) 0.32f else 0.10f),
                                Color.White.copy(alpha = if (palette.isDark) 0.06f else 0.65f)
                            )
                        )
                    )
            )
        }
    }
}

@Composable
private fun DirectionGlyph(icon: ImageVector, active: Boolean, palette: AuspicePalette, modifier: Modifier) {
    Icon(
        imageVector = icon,
        contentDescription = null,
        tint = if (active) palette.vermilion else palette.inkSecondary,
        modifier = modifier.size(if (active) 26.dp else 24.dp)
    )
}

@Composable
fun CompactKeyboardView(
    palette: AuspicePalette,
    onKey: (BBKKey) -> Unit
) {
    val rows = remember {
        listOf(
            listOf("1" to BBKKey.NUM_1, "2" to BBKKey.NUM_2, "3" to BBKKey.NUM_3, "4" to BBKKey.NUM_4, "5" to BBKKey.NUM_5, "6" to BBKKey.NUM_6, "7" to BBKKey.NUM_7, "8" to BBKKey.NUM_8, "9" to BBKKey.NUM_9, "0" to BBKKey.NUM_0),
            listOf("Q" to BBKKey.Q, "W" to BBKKey.W, "E" to BBKKey.E, "R" to BBKKey.R, "T" to BBKKey.T, "Y" to BBKKey.Y, "U" to BBKKey.U, "I" to BBKKey.I, "O" to BBKKey.O, "P" to BBKKey.P),
            listOf("A" to BBKKey.A, "S" to BBKKey.S, "D" to BBKKey.D, "F" to BBKKey.F, "G" to BBKKey.G, "H" to BBKKey.H, "J" to BBKKey.J, "K" to BBKKey.K, "L" to BBKKey.L),
            listOf("中英" to BBKKey.ZY, "Z" to BBKKey.Z, "X" to BBKKey.X, "C" to BBKKey.C, "V" to BBKKey.V, "B" to BBKKey.B, "N" to BBKKey.N, "M" to BBKKey.M, "删" to BBKKey.DEL),
            listOf("跳出" to BBKKey.EXIT, "上页" to BBKKey.PG_UP, "↑" to BBKKey.UP, "↓" to BBKKey.DOWN, "←" to BBKKey.LEFT, "→" to BBKKey.RIGHT, "空格" to BBKKey.SPACE, "输入" to BBKKey.ENTER)
        )
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(palette.surface)
            .border(0.5.dp, palette.hairline, RoundedCornerShape(18.dp))
            .padding(10.dp),
        verticalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        rows.forEach { row ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                row.forEach { (label, key) ->
                    PhysicalPillKey(
                        label = label,
                        palette = palette,
                        modifier = Modifier.weight(1f),
                        height = 38.dp,
                        isAccent = key == BBKKey.ENTER
                    ) {
                        onKey(key)
                    }
                }
            }
        }
    }
}
