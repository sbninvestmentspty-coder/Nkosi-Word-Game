package com.example.ui.game.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.MonetizationOn
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.BoardCell
import com.example.data.model.CellCoordinate
import com.example.data.model.PuzzleLevel
import com.example.data.puzzles.PuzzleEngine
import com.example.ui.theme.DarkCocoaPill
import com.example.ui.theme.EmeraldFelt
import com.example.ui.theme.ErrorCoral
import com.example.ui.theme.FredokaFontFamily
import com.example.ui.theme.GoldCoin
import com.example.ui.theme.GoldCoinRim
import com.example.ui.theme.SlotHintTint
import com.example.ui.theme.SlotRecessDark
import com.example.ui.theme.SlotRecessLight
import com.example.ui.theme.SoftCream
import com.example.ui.theme.SuccessMint
import com.example.ui.theme.TileBorderGold
import com.example.ui.theme.TileEdgeShadow
import com.example.ui.theme.TileFaceBottom
import com.example.ui.theme.TileFaceTop
import com.example.ui.theme.TileInkDark
import com.example.ui.theme.WoodBoardShadow
import com.example.ui.theme.WoodBoardSurface
import com.example.ui.theme.WoodFrameDark
import com.example.ui.theme.WoodFrameLight
import com.example.ui.theme.WoodFrameMid
import kotlin.math.roundToInt

@Composable
fun WoodenCrosswordBoard(
    level: PuzzleLevel,
    foundWords: Set<String>,
    revealedCells: Set<String>,
    pulseWord: String?,
    completed: Boolean = false,
    onReplayClick: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val grid = remember(level) { PuzzleEngine.buildBoardGrid(level) }

    Box(
        modifier = modifier
            .shadow(14.dp, RoundedCornerShape(22.dp))
            .clip(RoundedCornerShape(22.dp))
            .background(
                Brush.verticalGradient(
                    colors = listOf(WoodFrameLight, WoodFrameMid, WoodFrameDark)
                )
            )
            .border(2.dp, TileBorderGold.copy(alpha = 0.45f), RoundedCornerShape(22.dp))
            .padding(8.dp)
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(
                    Brush.verticalGradient(
                        colors = listOf(WoodBoardSurface, Color(0xFFD79C4D), WoodBoardShadow)
                    )
                )
                .border(1.5.dp, WoodFrameDark.copy(alpha = 0.55f), RoundedCornerShape(16.dp))
                .padding(horizontal = 12.dp, vertical = 12.dp),
            contentAlignment = Alignment.Center
        ) {
            val spacing = 6.dp
            val maxTileW = (maxWidth - spacing * (level.cols - 1)) / level.cols
            val maxTileH = (maxHeight - 28.dp - spacing * (level.rows - 1)) / level.rows
            val tileSize = minOf(maxTileW, maxTileH, 52.dp).coerceAtLeast(26.dp)

            Column(
                verticalArrangement = Arrangement.spacedBy(8.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = level.title,
                        style = MaterialTheme.typography.labelLarge,
                        color = TileInkDark.copy(alpha = 0.85f)
                    )

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        if (completed) {
                            Surface(
                                onClick = onReplayClick,
                                color = EmeraldFelt,
                                shape = RoundedCornerShape(50),
                                modifier = Modifier.testTag("board_replay_chip")
                            ) {
                                Text(
                                    text = stringResource(R.string.replay_board_chip),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                        }

                        Surface(
                            color = DarkCocoaPill.copy(alpha = 0.82f),
                            shape = RoundedCornerShape(50)
                        ) {
                            Text(
                                text = stringResource(
                                    R.string.board_progress_label,
                                    foundWords.size,
                                    level.placements.size
                                ),
                                style = MaterialTheme.typography.labelSmall,
                                color = GoldCoin,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }
                }

                Column(
                    verticalArrangement = Arrangement.spacedBy(spacing),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    for (r in 0 until level.rows) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(spacing),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            for (c in 0 until level.cols) {
                                val cell = grid[CellCoordinate(r, c)]
                                if (cell == null) {
                                    Spacer(modifier = Modifier.size(tileSize))
                                } else {
                                    BoardTileCell(
                                        cell = cell,
                                        isWordSolved = cell.belongsToWords.any { it in foundWords },
                                        isHintRevealed = CellCoordinate(r, c).key in revealedCells,
                                        shouldPulse = pulseWord != null && pulseWord in cell.belongsToWords,
                                        tileSize = tileSize
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun BoardTileCell(
    cell: BoardCell,
    isWordSolved: Boolean,
    isHintRevealed: Boolean,
    shouldPulse: Boolean,
    tileSize: Dp
) {
    val popScale by animateFloatAsState(
        targetValue = if (shouldPulse) 1.12f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "tilePop"
    )
    val fontSize = (tileSize.value * 0.52f).sp
    val cornerRadius = (tileSize.value * 0.22f).dp

    when {
        isWordSolved -> {
            Box(
                modifier = Modifier
                    .size(tileSize)
                    .scale(popScale)
                    .shadow(5.dp, RoundedCornerShape(cornerRadius))
                    .clip(RoundedCornerShape(cornerRadius))
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(TileFaceTop, TileFaceBottom)
                        )
                    )
                    .border(1.5.dp, TileBorderGold, RoundedCornerShape(cornerRadius)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = cell.letter.toString(),
                    fontFamily = FredokaFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = fontSize,
                    color = TileInkDark
                )
            }
        }
        isHintRevealed -> {
            Box(
                modifier = Modifier
                    .size(tileSize)
                    .clip(RoundedCornerShape(cornerRadius))
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(SlotHintTint, Color(0xFFE7BD6F))
                        )
                    )
                    .border(1.5.dp, GoldCoin, RoundedCornerShape(cornerRadius)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = cell.letter.toString(),
                    fontFamily = FredokaFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = fontSize,
                    color = TileInkDark.copy(alpha = 0.85f)
                )
            }
        }
        else -> {
            Box(
                modifier = Modifier
                    .size(tileSize)
                    .clip(RoundedCornerShape(cornerRadius))
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(SlotRecessDark, SlotRecessLight)
                        )
                    )
                    .border(1.dp, WoodFrameDark.copy(alpha = 0.65f), RoundedCornerShape(cornerRadius))
            )
        }
    }
}

@Composable
fun WordPreviewPill(
    tracedLetters: String,
    shakeTrigger: Int,
    feedbackText: String?,
    feedbackPositive: Boolean,
    onSubmitTap: () -> Unit,
    onClearTap: () -> Unit,
    modifier: Modifier = Modifier
) {
    val shakeOffset = remember { Animatable(0f) }
    LaunchedEffect(shakeTrigger) {
        if (shakeTrigger > 0) {
            listOf(-18f, 18f, -12f, 12f, -6f, 0f).forEach { target ->
                shakeOffset.animateTo(target, spring(stiffness = Spring.StiffnessHigh))
            }
        }
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Box(
            modifier = Modifier
                .offset { IntOffset(shakeOffset.value.roundToInt(), 0) }
                .height(50.dp)
                .shadow(6.dp, RoundedCornerShape(25.dp))
                .clip(RoundedCornerShape(25.dp))
                .background(DarkCocoaPill)
                .border(1.5.dp, WoodFrameLight.copy(alpha = 0.7f), RoundedCornerShape(25.dp))
                .clickable(enabled = tracedLetters.length >= 3, onClick = onSubmitTap)
                .padding(horizontal = 14.dp),
            contentAlignment = Alignment.Center
        ) {
            AnimatedContent(
                targetState = tracedLetters,
                transitionSpec = {
                    (fadeIn() + scaleIn(initialScale = 0.92f)) togetherWith fadeOut()
                },
                label = "previewLetters"
            ) { letters ->
                if (letters.isEmpty()) {
                    Text(
                        text = feedbackText ?: stringResource(R.string.swipe_prompt),
                        style = MaterialTheme.typography.labelLarge,
                        color = when {
                            feedbackText == null -> SoftCream.copy(alpha = 0.7f)
                            feedbackPositive -> GoldCoin
                            else -> ErrorCoral.copy(alpha = 0.95f)
                        }
                    )
                } else {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        letters.forEach { ch ->
                            Box(
                                modifier = Modifier
                                    .size(30.dp)
                                    .clip(RoundedCornerShape(7.dp))
                                    .background(
                                        Brush.verticalGradient(
                                            colors = listOf(TileFaceTop, TileFaceBottom)
                                        )
                                    )
                                    .border(1.dp, TileBorderGold, RoundedCornerShape(7.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = ch.toString(),
                                    fontFamily = FredokaFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 17.sp,
                                    color = TileInkDark
                                )
                            }
                        }

                        Spacer(modifier = Modifier.width(4.dp))

                        if (letters.length >= 3) {
                            IconButton(
                                onClick = onSubmitTap,
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(CircleShape)
                                    .background(SuccessMint)
                                    .testTag("submit_word_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Check,
                                    contentDescription = stringResource(R.string.submit_word_cd),
                                    tint = Color.White,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }

                        IconButton(
                            onClick = onClearTap,
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.16f))
                                .testTag("clear_word_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = stringResource(R.string.clear_word_cd),
                                tint = SoftCream,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun CoinPillBadge(
    coins: Long,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        color = DarkCocoaPill.copy(alpha = 0.9f),
        shape = RoundedCornerShape(50),
        shadowElevation = 6.dp,
        modifier = modifier
            .border(1.5.dp, GoldCoin.copy(alpha = 0.7f), RoundedCornerShape(50))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(22.dp)
                    .clip(CircleShape)
                    .background(Brush.radialGradient(listOf(GoldCoin, GoldCoinRim))),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.MonetizationOn,
                    contentDescription = stringResource(R.string.coins_cd),
                    tint = TileInkDark,
                    modifier = Modifier.size(16.dp)
                )
            }
            Text(
                text = coins.toString(),
                fontFamily = FredokaFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp,
                color = GoldCoin
            )
        }
    }
}

@Composable
fun LevelBannerPill(
    levelNumber: Int,
    title: String,
    isDaily: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        color = DarkCocoaPill.copy(alpha = 0.9f),
        shape = RoundedCornerShape(50),
        shadowElevation = 6.dp,
        modifier = modifier
            .border(1.5.dp, WoodFrameLight.copy(alpha = 0.8f), RoundedCornerShape(50))
            .testTag("level_selector_pill")
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            if (isDaily) {
                Icon(
                    imageVector = Icons.Rounded.AutoAwesome,
                    contentDescription = null,
                    tint = GoldCoin,
                    modifier = Modifier.size(16.dp)
                )
            }
            Text(
                text = if (isDaily) title else stringResource(R.string.level_label, levelNumber),
                fontFamily = FredokaFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp,
                color = SoftCream
            )
        }
    }
}

@Composable
fun FeltActionCircleButton(
    onClick: () -> Unit,
    contentDescription: String,
    badgeText: String? = null,
    testTag: String,
    modifier: Modifier = Modifier,
    icon: @Composable () -> Unit
) {
    Box(modifier = modifier) {
        Box(
            modifier = Modifier
                .size(54.dp)
                .shadow(8.dp, CircleShape)
                .clip(CircleShape)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(Color(0xFF47C472), EmeraldFelt)
                    )
                )
                .border(2.dp, GoldCoin.copy(alpha = 0.85f), CircleShape)
                .clickable(onClick = onClick)
                .testTag(testTag),
            contentAlignment = Alignment.Center
        ) {
            icon()
        }
        if (badgeText != null) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .offset(x = 4.dp, y = (-4).dp)
                    .clip(RoundedCornerShape(50))
                    .background(GoldCoin)
                    .border(1.dp, TileEdgeShadow, RoundedCornerShape(50))
                    .padding(horizontal = 6.dp, vertical = 1.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = badgeText,
                    fontFamily = FredokaFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 11.sp,
                    color = TileInkDark
                )
            }
        }
    }
}
