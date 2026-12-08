package com.example.ui.game

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Book
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.ui.game.components.CoinPillBadge
import com.example.ui.game.components.DictionarySheet
import com.example.ui.game.components.FeltActionCircleButton
import com.example.ui.game.components.LetterWheel
import com.example.ui.game.components.LevelBannerPill
import com.example.ui.game.components.LevelCompleteDialog
import com.example.ui.game.components.LevelsAndDailySheet
import com.example.ui.game.components.ProfileSettingsSheet
import com.example.ui.game.components.WordPreviewPill
import com.example.ui.game.components.WoodenCrosswordBoard
import com.example.ui.theme.DarkCocoaPill
import com.example.ui.theme.EmeraldBright
import com.example.ui.theme.EmeraldDeep
import com.example.ui.theme.EmeraldFelt
import com.example.ui.theme.GoldCoin
import com.example.ui.theme.SoftCream
import com.example.ui.theme.TileInkDark
import kotlinx.coroutines.delay

@Composable
fun GameScreen(
    viewModel: NkosiWordsViewModel
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    var showDictionary by remember { mutableStateOf(false) }
    var showLevelsSheet by remember { mutableStateOf(false) }
    var showProfileSheet by remember { mutableStateOf(false) }
    val haptics = LocalHapticFeedback.current

    val readyState = state as? GameUiState.Ready
    BackHandler(enabled = readyState?.activeLevel?.dailyChallenge == true) {
        viewModel.exitDailyToCampaign()
    }

    // Auto-clear transient feedback banners cleanly & trigger haptics on positive feedback
    LaunchedEffect(readyState?.feedbackBanner?.id) {
        val banner = readyState?.feedbackBanner
        if (banner != null) {
            if (banner.isPositive) {
                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
            }
            delay(2000L)
            viewModel.clearFeedbackBanner()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.radialGradient(
                    colors = listOf(EmeraldBright, EmeraldFelt, EmeraldDeep),
                    radius = 1500f
                )
            )
            .safeDrawingPadding()
    ) {
        // Decorative emerald felt stars
        Canvas(modifier = Modifier.fillMaxSize()) {
            val dots = listOf(
                Offset(size.width * 0.12f, size.height * 0.42f) to 5f,
                Offset(size.width * 0.88f, size.height * 0.45f) to 6f,
                Offset(size.width * 0.22f, size.height * 0.62f) to 4f,
                Offset(size.width * 0.78f, size.height * 0.60f) to 5f,
                Offset(size.width * 0.08f, size.height * 0.85f) to 7f,
                Offset(size.width * 0.91f, size.height * 0.86f) to 6f
            )
            dots.forEach { (pt, r) ->
                drawCircle(GoldCoin.copy(alpha = 0.2f), radius = r * 2.3f, center = pt)
                drawCircle(GoldCoin.copy(alpha = 0.65f), radius = r, center = pt)
            }
        }

        when (val ui = state) {
            GameUiState.Loading -> {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    CircularProgressIndicator(color = GoldCoin)
                    Spacer(modifier = Modifier.height(14.dp))
                    Text(
                        text = stringResource(R.string.loading_game),
                        style = MaterialTheme.typography.titleMedium,
                        color = SoftCream
                    )
                }
            }

            is GameUiState.Error -> {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Surface(
                        color = DarkCocoaPill,
                        shape = RoundedCornerShape(20.dp),
                        modifier = Modifier.widthIn(max = 420.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Text(
                                text = ui.message,
                                style = MaterialTheme.typography.bodyLarge,
                                color = SoftCream,
                                textAlign = TextAlign.Center
                            )
                            Button(
                                onClick = viewModel::retryLoad,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = GoldCoin,
                                    contentColor = TileInkDark
                                )
                            ) {
                                Text(stringResource(R.string.retry_cta))
                            }
                        }
                    }
                }
            }

            is GameUiState.Ready -> {
                val tracedWord = remember(ui.selectedIndices, ui.wheelLetters) {
                    ui.selectedIndices.mapNotNull { ui.wheelLetters.getOrNull(it) }.joinToString("")
                }

                BoxWithConstraints(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 16.dp, vertical = 10.dp)
                ) {
                    val isWideScreen = maxWidth >= 680.dp && maxWidth > maxHeight

                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .widthIn(max = 960.dp)
                            .align(Alignment.Center),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        // Top Bar: Levels, Active Level Pill, Coins, Profile
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                IconButton(
                                    onClick = { showLevelsSheet = true },
                                    modifier = Modifier
                                        .size(48.dp)
                                        .clip(CircleShape)
                                        .background(DarkCocoaPill.copy(alpha = 0.85f))
                                        .testTag("open_levels_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.GridView,
                                        contentDescription = stringResource(R.string.levels_cd),
                                        tint = SoftCream
                                    )
                                }

                                LevelBannerPill(
                                    levelNumber = ui.activeLevel.levelNumber,
                                    title = ui.activeLevel.title,
                                    isDaily = ui.activeLevel.dailyChallenge,
                                    onClick = { showLevelsSheet = true }
                                )
                            }

                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                CoinPillBadge(
                                    coins = ui.profile.coins,
                                    onClick = { showDictionary = true }
                                )

                                IconButton(
                                    onClick = { showProfileSheet = true },
                                    modifier = Modifier
                                        .size(48.dp)
                                        .clip(CircleShape)
                                        .background(DarkCocoaPill.copy(alpha = 0.85f))
                                        .testTag("open_profile_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Person,
                                        contentDescription = stringResource(R.string.settings_cd),
                                        tint = SoftCream
                                    )
                                }
                            }
                        }

                        if (isWideScreen) {
                            // Expanded / Tablet Side-by-Side Layout
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .weight(1f),
                                horizontalArrangement = Arrangement.spacedBy(24.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxHeight(),
                                    verticalArrangement = Arrangement.Center,
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    WoodenCrosswordBoard(
                                        level = ui.activeLevel,
                                        foundWords = ui.foundWords,
                                        revealedCells = ui.revealedCells,
                                        pulseWord = ui.pulseWord,
                                        completed = ui.completed,
                                        onReplayClick = viewModel::replayCurrentLevel,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .weight(1f, fill = false)
                                    )
                                    Spacer(modifier = Modifier.height(12.dp))
                                    WordPreviewPill(
                                        tracedLetters = tracedWord,
                                        shakeTrigger = ui.shakeTrigger,
                                        feedbackText = ui.feedbackBanner?.text,
                                        feedbackPositive = ui.feedbackBanner?.isPositive ?: true,
                                        onSubmitTap = viewModel::submitSelection,
                                        onClearTap = viewModel::clearSelection
                                    )
                                }

                                WheelControlCluster(
                                    ui = ui,
                                    onSelectionChanged = viewModel::updateSelection,
                                    onSelectionComplete = viewModel::submitSelection,
                                    onTileTapped = viewModel::toggleTapTile,
                                    onOpenDictionary = { showDictionary = true },
                                    onOpenDaily = viewModel::openDailyChallenge,
                                    onShuffle = viewModel::shuffleWheel,
                                    onHint = viewModel::useHint,
                                    modifier = Modifier
                                        .weight(0.95f)
                                        .fillMaxHeight()
                                )
                            }
                        } else {
                            // Classic Vertical Handheld Layout (matching reference screenshot)
                            WoodenCrosswordBoard(
                                level = ui.activeLevel,
                                foundWords = ui.foundWords,
                                revealedCells = ui.revealedCells,
                                pulseWord = ui.pulseWord,
                                completed = ui.completed,
                                onReplayClick = viewModel::replayCurrentLevel,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .weight(1.05f)
                            )

                            WordPreviewPill(
                                tracedLetters = tracedWord,
                                shakeTrigger = ui.shakeTrigger,
                                feedbackText = ui.feedbackBanner?.text,
                                feedbackPositive = ui.feedbackBanner?.isPositive ?: true,
                                onSubmitTap = viewModel::submitSelection,
                                onClearTap = viewModel::clearSelection
                            )

                            WheelControlCluster(
                                ui = ui,
                                onSelectionChanged = viewModel::updateSelection,
                                onSelectionComplete = viewModel::submitSelection,
                                onTileTapped = viewModel::toggleTapTile,
                                onOpenDictionary = { showDictionary = true },
                                onOpenDaily = viewModel::openDailyChallenge,
                                onShuffle = viewModel::shuffleWheel,
                                onHint = viewModel::useHint,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .weight(1.1f)
                            )
                        }
                    }
                }

                if (ui.showCompletionModal) {
                    LevelCompleteDialog(
                        level = ui.activeLevel,
                        starsEarned = ui.starsEarned,
                        coinsAwarded = ui.lastCompletionCoinsAwarded,
                        bonusCount = ui.bonusWords.size,
                        onNextClick = viewModel::advanceToNextLevel,
                        onReplayClick = viewModel::replayCurrentLevel,
                        onDismiss = viewModel::dismissCompletionModal
                    )
                }

                if (showDictionary) {
                    DictionarySheet(
                        level = ui.activeLevel,
                        foundWords = ui.foundWords,
                        bonusWords = ui.bonusWords,
                        onDismiss = { showDictionary = false }
                    )
                }

                if (showLevelsSheet) {
                    LevelsAndDailySheet(
                        profile = ui.profile,
                        activeLevel = ui.activeLevel,
                        allLevelStates = ui.allLevelStates,
                        onSelectLevel = viewModel::selectCampaignLevel,
                        onOpenDaily = viewModel::openDailyChallenge,
                        onDismiss = { showLevelsSheet = false }
                    )
                }

                if (showProfileSheet) {
                    ProfileSettingsSheet(
                        profile = ui.profile,
                        onToggleSound = viewModel::toggleSound,
                        onResetProgress = viewModel::resetAllProgress,
                        onDismiss = { showProfileSheet = false }
                    )
                }
            }
        }
    }
}

@Composable
private fun WheelControlCluster(
    ui: GameUiState.Ready,
    onSelectionChanged: (List<Int>) -> Unit,
    onSelectionComplete: () -> Unit,
    onTileTapped: (Int) -> Unit,
    onOpenDictionary: () -> Unit,
    onOpenDaily: () -> Unit,
    onShuffle: () -> Unit,
    onHint: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier.padding(horizontal = 4.dp, vertical = 4.dp),
        contentAlignment = Alignment.Center
    ) {
        // Top-Left: Dictionary & Bonus Words Button
        FeltActionCircleButton(
            onClick = onOpenDictionary,
            contentDescription = stringResource(R.string.dictionary_cd),
            badgeText = if (ui.bonusWords.isNotEmpty()) ui.bonusWords.size.toString() else "D",
            testTag = "dictionary_button",
            modifier = Modifier.align(Alignment.TopStart)
        ) {
            Icon(
                imageVector = Icons.Rounded.Book,
                contentDescription = stringResource(R.string.dictionary_cd),
                tint = Color.White,
                modifier = Modifier.size(26.dp)
            )
        }

        // Top-Right: Daily Challenge Quick Launch Button
        FeltActionCircleButton(
            onClick = onOpenDaily,
            contentDescription = stringResource(R.string.daily_badge_label),
            badgeText = if (ui.profile.dailyStreak > 0) "${ui.profile.dailyStreak}d" else "Daily",
            testTag = "daily_button",
            modifier = Modifier.align(Alignment.TopEnd)
        ) {
            Icon(
                imageVector = Icons.Rounded.AutoAwesome,
                contentDescription = stringResource(R.string.daily_badge_label),
                tint = GoldCoin,
                modifier = Modifier.size(26.dp)
            )
        }

        // Center: Interactive Swipeable Letter Wheel
        LetterWheel(
            letters = ui.wheelLetters,
            selectedIndices = ui.selectedIndices,
            onSelectionChanged = onSelectionChanged,
            onSelectionComplete = onSelectionComplete,
            onTileTapped = onTileTapped,
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 30.dp, vertical = 6.dp)
        )

        // Bottom-Left: Shuffle Wheel Button
        FeltActionCircleButton(
            onClick = onShuffle,
            contentDescription = stringResource(R.string.shuffle_cd),
            testTag = "shuffle_button",
            modifier = Modifier.align(Alignment.BottomStart)
        ) {
            Icon(
                imageVector = Icons.Rounded.Shuffle,
                contentDescription = stringResource(R.string.shuffle_cd),
                tint = Color.White,
                modifier = Modifier.size(26.dp)
            )
        }

        // Bottom-Right: Hint Lightbulb Button (25 coins)
        FeltActionCircleButton(
            onClick = onHint,
            contentDescription = stringResource(R.string.hint_cd),
            badgeText = stringResource(R.string.hint_cost_label),
            testTag = "hint_button",
            modifier = Modifier.align(Alignment.BottomEnd)
        ) {
            Icon(
                imageVector = Icons.Rounded.Lightbulb,
                contentDescription = stringResource(R.string.hint_cd),
                tint = GoldCoin,
                modifier = Modifier.size(26.dp)
            )
        }
    }
}
