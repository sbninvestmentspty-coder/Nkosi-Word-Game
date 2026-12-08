package com.example.ui.game.components

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.FredokaFontFamily
import com.example.ui.theme.GoldCoin
import com.example.ui.theme.RibbonCore
import com.example.ui.theme.RibbonGlow
import com.example.ui.theme.TileBorderGold
import com.example.ui.theme.TileFaceBottom
import com.example.ui.theme.TileFaceTop
import com.example.ui.theme.TileInkDark
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.roundToInt
import kotlin.math.sin

@Composable
fun LetterWheel(
    letters: List<Char>,
    selectedIndices: List<Int>,
    onSelectionChanged: (List<Int>) -> Unit,
    onSelectionComplete: () -> Unit,
    onTileTapped: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val latestLetters by rememberUpdatedState(letters)
    val latestSelected by rememberUpdatedState(selectedIndices)
    val latestOnSelectionChanged by rememberUpdatedState(onSelectionChanged)
    val latestOnSelectionComplete by rememberUpdatedState(onSelectionComplete)
    val latestOnTileTapped by rememberUpdatedState(onTileTapped)

    var activePointer by remember { mutableStateOf<Offset?>(null) }
    val haptics = LocalHapticFeedback.current

    BoxWithConstraints(
        modifier = modifier,
        contentAlignment = Alignment.Center
    ) {
        val density = LocalDensity.current
        val diameterPx = with(density) { minOf(maxWidth, maxHeight).toPx() }
        val center = Offset(diameterPx / 2f, diameterPx / 2f)
        val tileSizeDp = if (letters.size >= 7) 52.dp else if (letters.size >= 6) 56.dp else 62.dp
        val tileSizePx = with(density) { tileSizeDp.toPx() }
        val orbitRadiusPx = (diameterPx / 2f) - (tileSizePx * 0.62f)
        val hitRadiusPx = tileSizePx * 0.68f

        val tileCenters = remember(letters.size, diameterPx) {
            letters.indices.map { index ->
                val angle = -PI / 2.0 + (2.0 * PI * index / letters.size.coerceAtLeast(1))
                Offset(
                    x = center.x + (orbitRadiusPx * cos(angle)).toFloat(),
                    y = center.y + (orbitRadiusPx * sin(angle)).toFloat()
                )
            }
        }

        // Subtle tilted tile angles mimicking the tactile hand-placed wooden tiles in the screenshot
        val tiltAngles = remember(letters.size) {
            letters.indices.map { idx ->
                when (idx % 4) {
                    0 -> -6f
                    1 -> 8f
                    2 -> -5f
                    else -> 7f
                }
            }
        }

        Box(
            modifier = Modifier
                .size(with(density) { diameterPx.toDp() })
                .pointerInput(letters, diameterPx) {
                    detectDragGestures(
                        onDragStart = { startOffset ->
                            activePointer = startOffset
                            val hitIdx = findNearestTile(startOffset, tileCenters, hitRadiusPx)
                            if (hitIdx != null) {
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                latestOnSelectionChanged(listOf(hitIdx))
                            }
                        },
                        onDrag = { change, _ ->
                            change.consume()
                            val pos = change.position
                            activePointer = pos
                            val hitIdx = findNearestTile(pos, tileCenters, hitRadiusPx)
                            if (hitIdx != null) {
                                val current = latestSelected
                                when {
                                    current.isEmpty() -> {
                                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        latestOnSelectionChanged(listOf(hitIdx))
                                    }
                                    current.size >= 2 && hitIdx == current[current.size - 2] -> {
                                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        latestOnSelectionChanged(current.dropLast(1))
                                    }
                                    hitIdx !in current -> {
                                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        latestOnSelectionChanged(current + hitIdx)
                                    }
                                }
                            }
                        },
                        onDragEnd = {
                            activePointer = null
                            if (latestSelected.isNotEmpty()) {
                                latestOnSelectionComplete()
                            }
                        },
                        onDragCancel = {
                            activePointer = null
                            latestOnSelectionChanged(emptyList())
                        }
                    )
                }
                .pointerInput(letters, diameterPx) {
                    detectTapGestures { tapOffset ->
                        val hitIdx = findNearestTile(tapOffset, tileCenters, hitRadiusPx)
                        if (hitIdx != null) {
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            latestOnTileTapped(hitIdx)
                        }
                    }
                }
        ) {
            // Wheel felt ring + glowing white swipe ribbon
            Canvas(modifier = Modifier.fillMaxSize()) {
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            Color.White.copy(alpha = 0.14f),
                            Color.White.copy(alpha = 0.05f),
                            Color.Transparent
                        ),
                        center = center,
                        radius = diameterPx * 0.48f
                    ),
                    radius = diameterPx * 0.48f,
                    center = center
                )

                drawCircle(
                    color = GoldCoin.copy(alpha = 0.22f),
                    radius = orbitRadiusPx,
                    center = center,
                    style = Stroke(width = 3.dp.toPx())
                )

                if (selectedIndices.isNotEmpty()) {
                    val path = Path()
                    val firstCenter = tileCenters.getOrNull(selectedIndices.first())
                    if (firstCenter != null) {
                        path.moveTo(firstCenter.x, firstCenter.y)
                        selectedIndices.drop(1).forEach { idx ->
                            tileCenters.getOrNull(idx)?.let { pt ->
                                path.lineTo(pt.x, pt.y)
                            }
                        }
                        activePointer?.let { pointer ->
                            path.lineTo(pointer.x, pointer.y)
                        }

                        // Soft outer glow stroke
                        drawPath(
                            path = path,
                            color = RibbonGlow.copy(alpha = 0.45f),
                            style = Stroke(
                                width = 14.dp.toPx(),
                                cap = StrokeCap.Round,
                                join = StrokeJoin.Round
                            )
                        )
                        // Crisp white inner ribbon
                        drawPath(
                            path = path,
                            color = RibbonCore,
                            style = Stroke(
                                width = 6.dp.toPx(),
                                cap = StrokeCap.Round,
                                join = StrokeJoin.Round
                            )
                        )
                    }
                }
            }

            // Wooden Letter Tiles around the wheel
            letters.forEachIndexed { index, ch ->
                val pt = tileCenters[index]
                val isSelected = index in selectedIndices
                val scale by animateFloatAsState(
                    targetValue = if (isSelected) 1.14f else 1f,
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioMediumBouncy,
                        stiffness = Spring.StiffnessMedium
                    ),
                    label = "wheelTileScale"
                )
                val rotation by animateFloatAsState(
                    targetValue = if (isSelected) 0f else tiltAngles[index],
                    animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
                    label = "wheelTileTilt"
                )

                Box(
                    modifier = Modifier
                        .offset {
                            IntOffset(
                                x = (pt.x - tileSizePx / 2f).roundToInt(),
                                y = (pt.y - tileSizePx / 2f).roundToInt()
                            )
                        }
                        .size(tileSizeDp)
                        .scale(scale)
                        .rotate(rotation)
                        .shadow(if (isSelected) 12.dp else 7.dp, RoundedCornerShape(14.dp))
                        .clip(RoundedCornerShape(14.dp))
                        .background(
                            Brush.verticalGradient(
                                colors = if (isSelected) {
                                    listOf(Color(0xFFFFF4C7), GoldCoin)
                                } else {
                                    listOf(TileFaceTop, TileFaceBottom)
                                }
                            )
                        )
                        .border(
                            width = if (isSelected) 2.5.dp else 1.5.dp,
                            color = if (isSelected) Color.White else TileBorderGold,
                            shape = RoundedCornerShape(14.dp)
                        )
                        .testTag("wheel_tile_$index"),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = ch.toString(),
                        fontFamily = FredokaFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = (tileSizeDp.value * 0.50f).sp,
                        color = TileInkDark
                    )
                }
            }
        }
    }
}

private fun findNearestTile(
    pointer: Offset,
    centers: List<Offset>,
    hitRadiusPx: Float
): Int? {
    var bestIdx: Int? = null
    var bestDist = hitRadiusPx
    centers.forEachIndexed { idx, center ->
        val dist = hypot(pointer.x - center.x, pointer.y - center.y)
        if (dist <= bestDist) {
            bestDist = dist
            bestIdx = idx
        }
    }
    return bestIdx
}
