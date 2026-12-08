package com.example.ui.game.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Book
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.MonetizationOn
import androidx.compose.material.icons.rounded.PhoneAndroid
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.R
import com.example.data.model.LevelState
import com.example.data.model.PuzzleLevel
import com.example.data.model.UserProfile
import com.example.data.puzzles.PuzzleCatalog
import com.example.ui.game.NkosiWordsViewModel
import com.example.ui.theme.DarkCocoaPill
import com.example.ui.theme.EmeraldFelt
import com.example.ui.theme.ErrorCoral
import com.example.ui.theme.FredokaFontFamily
import com.example.ui.theme.GoldCoin
import com.example.ui.theme.SoftCream
import com.example.ui.theme.SuccessMint
import com.example.ui.theme.TileBorderGold
import com.example.ui.theme.TileFaceBottom
import com.example.ui.theme.TileFaceTop
import com.example.ui.theme.TileInkDark
import com.example.ui.theme.WoodBoardSurface
import com.example.ui.theme.WoodFrameDark
import com.example.ui.theme.WoodFrameMid

@Composable
fun LevelCompleteDialog(
    level: PuzzleLevel,
    starsEarned: Int,
    coinsAwarded: Int,
    bonusCount: Int,
    onNextClick: () -> Unit,
    onReplayClick: () -> Unit,
    onDismiss: () -> Unit
) {
    val isFinalCampaign = !level.dailyChallenge && level.levelNumber >= PuzzleCatalog.campaignLevels.size
    val confettiProgress = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        confettiProgress.animateTo(1f, animationSpec = tween(durationMillis = 1600, easing = LinearEasing))
    }

    Dialog(onDismissRequest = onDismiss) {
        Box(
            modifier = Modifier.fillMaxWidth(),
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .shadow(20.dp, RoundedCornerShape(28.dp))
                    .clip(RoundedCornerShape(28.dp))
                    .background(Brush.verticalGradient(listOf(WoodFrameMid, WoodFrameDark)))
                    .padding(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(20.dp))
                        .background(Brush.verticalGradient(listOf(SoftCream, Color(0xFFF3DEC0))))
                        .border(2.dp, TileBorderGold, RoundedCornerShape(20.dp))
                ) {
                    Canvas(modifier = Modifier.matchParentSize()) {
                        val t = confettiProgress.value
                        val colors = listOf(GoldCoin, EmeraldFelt, TileBorderGold, SuccessMint)
                        for (i in 0 until 18) {
                            val x = ((i * 73 + 29) % 100) / 100f * size.width
                            val startY = -20f - (i % 4) * 35f
                            val y = startY + t * (size.height + 90f)
                            val radius = if (i % 2 == 0) 6f else 4.5f
                            val alpha = (1f - t * 0.85f).coerceIn(0f, 1f)
                            drawCircle(
                                color = colors[i % colors.size].copy(alpha = alpha),
                                radius = radius,
                                center = Offset(x, y)
                            )
                        }
                    }

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            repeat(3) { index ->
                                val earned = index < starsEarned
                                Icon(
                                    imageVector = Icons.Rounded.Star,
                                    contentDescription = null,
                                    tint = if (earned) GoldCoin else WoodFrameMid.copy(alpha = 0.25f),
                                    modifier = Modifier.size(if (index == 1) 46.dp else 36.dp)
                                )
                            }
                        }

                        Text(
                            text = when {
                                level.dailyChallenge -> stringResource(R.string.daily_complete_title)
                                isFinalCampaign -> stringResource(R.string.final_level_complete_title)
                                else -> stringResource(R.string.level_complete_title)
                            },
                            style = MaterialTheme.typography.headlineMedium,
                            color = TileInkDark,
                            textAlign = TextAlign.Center
                        )

                        Text(
                            text = level.title,
                            style = MaterialTheme.typography.titleMedium,
                            color = WoodFrameDark
                        )

                        Surface(
                            color = DarkCocoaPill,
                            shape = RoundedCornerShape(50)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 18.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.MonetizationOn,
                                    contentDescription = null,
                                    tint = GoldCoin,
                                    modifier = Modifier.size(20.dp)
                                )
                                Text(
                                    text = if (coinsAwarded > 0) "+$coinsAwarded coins earned"
                                    else "${level.placements.size} words • $bonusCount bonus",
                                    fontFamily = FredokaFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 15.sp,
                                    color = GoldCoin
                                )
                            }
                        }

                        Button(
                            onClick = onNextClick,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = EmeraldFelt,
                                contentColor = Color.White
                            ),
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp)
                                .testTag("next_level_button")
                        ) {
                            Text(
                                text = when {
                                    level.dailyChallenge -> stringResource(R.string.back_to_campaign_cta)
                                    isFinalCampaign -> stringResource(R.string.play_daily_cta)
                                    else -> stringResource(R.string.next_level_cta)
                                },
                                style = MaterialTheme.typography.titleMedium
                            )
                        }

                        OutlinedButton(
                            onClick = onReplayClick,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("replay_level_button")
                        ) {
                            Text(
                                text = stringResource(R.string.replay_level_cta),
                                color = WoodFrameDark
                            )
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DictionarySheet(
    level: PuzzleLevel,
    foundWords: Set<String>,
    bonusWords: Set<String>,
    onDismiss: () -> Unit
) {
    var selectedTab by remember { mutableIntStateOf(0) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = SoftCream
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Book,
                    contentDescription = null,
                    tint = EmeraldFelt,
                    modifier = Modifier.size(26.dp)
                )
                Text(
                    text = stringResource(R.string.dictionary_title),
                    style = MaterialTheme.typography.headlineMedium,
                    color = TileInkDark
                )
            }

            TabRow(
                selectedTabIndex = selectedTab,
                containerColor = Color.Transparent,
                contentColor = EmeraldFelt
            ) {
                Tab(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    text = {
                        Text(
                            stringResource(
                                R.string.board_words_tab,
                                foundWords.size,
                                level.placements.size
                            )
                        )
                    }
                )
                Tab(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    text = {
                        Text(stringResource(R.string.bonus_words_tab, bonusWords.size))
                    }
                )
            }

            val itemsList = remember(selectedTab, foundWords, bonusWords, level) {
                if (selectedTab == 0) {
                    level.placements
                        .filter { it.word in foundWords }
                        .map { it.word to it.definition }
                } else {
                    bonusWords.sorted().map { word ->
                        word to (level.bonusDictionary[word] ?: "Valid bonus dictionary word.")
                    }
                }
            }

            if (itemsList.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 28.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = if (selectedTab == 0) {
                            stringResource(R.string.dictionary_empty_board)
                        } else {
                            stringResource(R.string.dictionary_empty_bonus)
                        },
                        style = MaterialTheme.typography.bodyLarge,
                        color = WoodFrameDark.copy(alpha = 0.8f),
                        textAlign = TextAlign.Center
                    )
                }
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    contentPadding = PaddingValues(vertical = 8.dp),
                    modifier = Modifier.height(280.dp)
                ) {
                    items(itemsList, key = { it.first }) { (word, definition) ->
                        Surface(
                            color = Color(0xFFF6E7CE),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(1.dp, WoodBoardSurface, RoundedCornerShape(14.dp))
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = word,
                                    fontFamily = FredokaFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 18.sp,
                                    color = TileInkDark
                                )
                                Text(
                                    text = definition,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = WoodFrameDark
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LevelsAndDailySheet(
    profile: UserProfile,
    activeLevel: PuzzleLevel,
    allLevelStates: Map<String, LevelState>,
    onSelectLevel: (Int) -> Unit,
    onOpenDaily: () -> Unit,
    onDismiss: () -> Unit
) {
    val dailyId = NkosiWordsViewModel.dailyIdForToday()
    val dailySolved = allLevelStates[dailyId]?.completed == true
    val maxStars = PuzzleCatalog.campaignLevels.size * 3

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = SoftCream
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(R.string.levels_sheet_title),
                    style = MaterialTheme.typography.headlineMedium,
                    color = TileInkDark
                )
                Surface(
                    color = DarkCocoaPill,
                    shape = RoundedCornerShape(50)
                ) {
                    Text(
                        text = stringResource(
                            R.string.levels_stars_summary,
                            profile.totalStars.toInt(),
                            maxStars
                        ),
                        fontFamily = FredokaFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = GoldCoin,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }
            }

            Surface(
                onClick = {
                    onOpenDaily()
                    onDismiss()
                },
                shape = RoundedCornerShape(18.dp),
                color = EmeraldFelt,
                shadowElevation = 6.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("daily_challenge_card")
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(GoldCoin),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.AutoAwesome,
                                contentDescription = null,
                                tint = TileInkDark
                            )
                        }
                        Column {
                            Text(
                                text = stringResource(R.string.daily_card_title),
                                style = MaterialTheme.typography.titleMedium,
                                color = Color.White
                            )
                            Text(
                                text = stringResource(R.string.daily_card_subtitle, profile.dailyStreak),
                                style = MaterialTheme.typography.bodyMedium,
                                color = SoftCream.copy(alpha = 0.85f)
                            )
                        }
                    }

                    Surface(
                        color = if (dailySolved) SuccessMint else GoldCoin,
                        shape = RoundedCornerShape(50)
                    ) {
                        Text(
                            text = if (dailySolved) {
                                stringResource(R.string.daily_completed_pill)
                            } else {
                                stringResource(R.string.daily_play_pill)
                            },
                            fontFamily = FredokaFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            color = TileInkDark,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }
                }
            }

            LazyVerticalGrid(
                columns = GridCells.Fixed(4),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.height(310.dp)
            ) {
                items(PuzzleCatalog.campaignLevels, key = { it.levelNumber }) { lvl ->
                    val unlocked = lvl.levelNumber <= profile.highestLevelUnlocked.toInt()
                    val isCurrent = !activeLevel.dailyChallenge && activeLevel.levelNumber == lvl.levelNumber
                    val savedState = allLevelStates[NkosiWordsViewModel.levelIdForNumber(lvl.levelNumber)]
                    val stars = maxOf(savedState?.bestStars ?: 0L, savedState?.starsEarned ?: 0L).toInt()
                    val done = savedState?.completed == true

                    Box(
                        modifier = Modifier
                            .height(74.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(
                                when {
                                    isCurrent -> Brush.verticalGradient(listOf(GoldCoin, Color(0xFFE59D19)))
                                    unlocked -> Brush.verticalGradient(listOf(TileFaceTop, TileFaceBottom))
                                    else -> Brush.verticalGradient(listOf(Color(0xFFD8CCB8), Color(0xFFC2B49E)))
                                }
                            )
                            .border(
                                width = if (isCurrent) 2.5.dp else 1.dp,
                                color = if (isCurrent) EmeraldFelt else WoodFrameMid.copy(alpha = 0.5f),
                                shape = RoundedCornerShape(14.dp)
                            )
                            .clickable(enabled = unlocked) {
                                onSelectLevel(lvl.levelNumber)
                                onDismiss()
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            if (unlocked) {
                                Text(
                                    text = lvl.levelNumber.toString(),
                                    fontFamily = FredokaFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 20.sp,
                                    color = TileInkDark
                                )
                                Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                                    repeat(3) { s ->
                                        Icon(
                                            imageVector = if (done) Icons.Rounded.Star else Icons.Rounded.CheckCircle,
                                            contentDescription = null,
                                            tint = when {
                                                done && s < stars -> EmeraldFelt
                                                done -> TileInkDark.copy(alpha = 0.25f)
                                                else -> TileInkDark.copy(alpha = 0.18f)
                                            },
                                            modifier = Modifier.size(12.dp)
                                        )
                                    }
                                }
                            } else {
                                Icon(
                                    imageVector = Icons.Rounded.Lock,
                                    contentDescription = null,
                                    tint = WoodFrameDark.copy(alpha = 0.55f),
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileSettingsSheet(
    profile: UserProfile,
    onToggleSound: (Boolean) -> Unit,
    onResetProgress: () -> Unit,
    onDismiss: () -> Unit
) {
    var showResetConfirm by remember { mutableStateOf(false) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = SoftCream
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp)
                .padding(bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text(
                text = stringResource(R.string.profile_sheet_title),
                style = MaterialTheme.typography.headlineMedium,
                color = TileInkDark
            )

            Text(
                text = profile.displayName,
                style = MaterialTheme.typography.titleLarge,
                color = EmeraldFelt
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                StatChip(label = "Words", value = profile.totalWordsFound.toString(), modifier = Modifier.weight(1f))
                StatChip(label = "Bonus", value = profile.totalBonusWords.toString(), modifier = Modifier.weight(1f))
                StatChip(label = "Stars", value = profile.totalStars.toString(), modifier = Modifier.weight(1f))
                StatChip(label = "Streak", value = "${profile.dailyStreak}d", modifier = Modifier.weight(1f))
            }

            HorizontalDivider(color = WoodBoardSurface.copy(alpha = 0.6f))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                        contentDescription = null,
                        tint = WoodFrameDark
                    )
                    Text(
                        text = stringResource(R.string.sound_effects_label),
                        style = MaterialTheme.typography.titleMedium,
                        color = TileInkDark
                    )
                }
                Switch(
                    checked = profile.soundEnabled,
                    onCheckedChange = onToggleSound,
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = Color.White,
                        checkedTrackColor = EmeraldFelt
                    )
                )
            }

            Surface(
                color = EmeraldFelt.copy(alpha = 0.12f),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, EmeraldFelt.copy(alpha = 0.35f), RoundedCornerShape(14.dp))
                    .testTag("offline_status_badge")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.PhoneAndroid,
                        contentDescription = null,
                        tint = EmeraldFelt,
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = stringResource(R.string.offline_saved_badge),
                        style = MaterialTheme.typography.bodyMedium,
                        color = TileInkDark
                    )
                }
            }

            OutlinedButton(
                onClick = { showResetConfirm = true },
                colors = ButtonDefaults.outlinedButtonColors(contentColor = ErrorCoral),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("reset_progress_button")
            ) {
                Icon(
                    imageVector = Icons.Rounded.DeleteOutline,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(stringResource(R.string.reset_progress_cta))
            }
        }
    }

    if (showResetConfirm) {
        AlertDialog(
            onDismissRequest = { showResetConfirm = false },
            containerColor = SoftCream,
            title = {
                Text(
                    text = stringResource(R.string.reset_confirm_title),
                    style = MaterialTheme.typography.titleLarge,
                    color = TileInkDark
                )
            },
            text = {
                Text(
                    text = stringResource(R.string.reset_confirm_body),
                    style = MaterialTheme.typography.bodyMedium,
                    color = WoodFrameDark
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showResetConfirm = false
                        onDismiss()
                        onResetProgress()
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = ErrorCoral,
                        contentColor = Color.White
                    )
                ) {
                    Text(stringResource(R.string.reset_confirm_action))
                }
            },
            dismissButton = {
                TextButton(onClick = { showResetConfirm = false }) {
                    Text(
                        text = stringResource(R.string.cancel_action),
                        color = WoodFrameDark
                    )
                }
            }
        )
    }
}

@Composable
private fun StatChip(
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Surface(
        color = Color(0xFFF6E7CE),
        shape = RoundedCornerShape(14.dp),
        modifier = modifier.border(1.dp, WoodBoardSurface, RoundedCornerShape(14.dp))
    ) {
        Column(
            modifier = Modifier.padding(vertical = 12.dp, horizontal = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = value,
                fontFamily = FredokaFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp,
                color = TileInkDark
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = WoodFrameDark
            )
        }
    }
}
