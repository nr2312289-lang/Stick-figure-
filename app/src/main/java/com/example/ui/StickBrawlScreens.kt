package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.HelpOutline
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.SportsKabaddi
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.game.GameState
import com.example.game.PlayerId
import com.example.ui.theme.ArcadeGold
import com.example.ui.theme.ArcadeGoldBright
import com.example.ui.theme.ArenaBorder
import com.example.ui.theme.ArenaDeepNight
import com.example.ui.theme.ArenaSurface
import com.example.ui.theme.ArenaSurfaceElevated
import com.example.ui.theme.P1Blue
import com.example.ui.theme.P1BlueBright
import com.example.ui.theme.P2Red
import com.example.ui.theme.P2RedBright
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun StartScreenOverlay(
    isSoundEnabled: Boolean,
    onStartTwoPlayer: () -> Unit,
    onHowToPlay: () -> Unit,
    onToggleSound: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        ArenaDeepNight.copy(alpha = 0.72f),
                        ArenaDeepNight.copy(alpha = 0.45f),
                        ArenaDeepNight.copy(alpha = 0.85f)
                    )
                )
            )
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(20.dp)
    ) {
        IconButton(
            onClick = onToggleSound,
            colors = IconButtonDefaults.iconButtonColors(
                containerColor = ArenaSurface.copy(alpha = 0.85f),
                contentColor = TextPrimary
            ),
            modifier = Modifier
                .align(Alignment.TopEnd)
                .size(48.dp)
                .border(1.dp, ArenaBorder, CircleShape)
                .testTag("start_sound_button")
        ) {
            Icon(
                imageVector = if (isSoundEnabled) {
                    Icons.AutoMirrored.Rounded.VolumeUp
                } else {
                    Icons.AutoMirrored.Rounded.VolumeOff
                },
                contentDescription = stringResource(R.string.cd_sound_toggle)
            )
        }

        Column(
            modifier = Modifier
                .align(Alignment.Center)
                .widthIn(max = 520.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .clip(RoundedCornerShape(99.dp))
                    .background(ArenaSurfaceElevated.copy(alpha = 0.85f))
                    .border(1.dp, ArcadeGold.copy(alpha = 0.5f), RoundedCornerShape(99.dp))
                    .padding(horizontal = 14.dp, vertical = 5.dp)
            ) {
                Box(modifier = Modifier.size(10.dp).clip(CircleShape).background(P1BlueBright))
                Text(
                    text = stringResource(R.string.game_subtitle),
                    style = MaterialTheme.typography.labelSmall,
                    color = ArcadeGoldBright
                )
                Box(modifier = Modifier.size(10.dp).clip(CircleShape).background(P2RedBright))
            }

            Text(
                text = "STICK BRAWL",
                style = MaterialTheme.typography.displayLarge.copy(fontSize = 52.sp),
                color = TextPrimary,
                textAlign = TextAlign.Center
            )

            Text(
                text = "Best of 3 rounds on one device. Outsmart, block, and K.O. your rival.",
                style = MaterialTheme.typography.bodyLarge,
                color = TextSecondary,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(6.dp))

            Row(
                horizontalArrangement = Arrangement.spacedBy(14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Button(
                    onClick = onStartTwoPlayer,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = P1Blue,
                        contentColor = TextPrimary
                    ),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .height(54.dp)
                        .testTag("two_player_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.SportsKabaddi,
                        contentDescription = null,
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = stringResource(R.string.btn_two_player),
                        style = MaterialTheme.typography.titleLarge
                    )
                }

                OutlinedButton(
                    onClick = onHowToPlay,
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = TextPrimary),
                    modifier = Modifier
                        .height(54.dp)
                        .testTag("how_to_play_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.HelpOutline,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = stringResource(R.string.btn_how_to_play),
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }
        }
    }
}

@Composable
fun HowToPlayScreen(
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ArenaDeepNight.copy(alpha = 0.92f))
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(horizontal = 24.dp, vertical = 14.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 860.dp)
                .align(Alignment.Center)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "HOW TO PLAY",
                    style = MaterialTheme.typography.displayMedium,
                    color = ArcadeGoldBright
                )
                OutlinedButton(
                    onClick = onBack,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("how_to_play_back_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = stringResource(R.string.btn_back),
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .verticalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                InfoCard(
                    title = "PLAYER 1 (BLUE)",
                    accent = P1BlueBright,
                    items = listOf(
                        "Touch Pad: Bottom-Left controls",
                        "Move & Jump: <  >  and JUMP",
                        "Attacks: PUNCH (fast) & KICK (heavy)",
                        "Guard: Hold BLK to cut damage 80%",
                        "Keyboard: A / D move, W jump, F punch, E or S kick, G block"
                    ),
                    modifier = Modifier.weight(1f)
                )

                InfoCard(
                    title = "PLAYER 2 (RED)",
                    accent = P2RedBright,
                    items = listOf(
                        "Touch Pad: Bottom-Right controls",
                        "Both pads support simultaneous multi-touch!",
                        "Move & Jump: <  >  and JUMP",
                        "Attacks: PUNCH (10 dmg) & KICK (16 dmg)",
                        "Keyboard: Arrows move/jump, K punch, J or Down kick, L block"
                    ),
                    modifier = Modifier.weight(1f)
                )

                InfoCard(
                    title = "MATCH RULES",
                    accent = ArcadeGoldBright,
                    items = listOf(
                        "Best of 3 rounds (first to 2 wins)",
                        "60-second timer per round",
                        "Drop rival HP to 0 for an instant K.O.!",
                        "On Time Up, higher remaining HP wins"
                    ),
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun InfoCard(
    title: String,
    accent: Color,
    items: List<String>,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(ArenaSurface)
            .border(1.5.dp, accent.copy(alpha = 0.45f), RoundedCornerShape(16.dp))
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge,
            color = accent
        )
        items.forEach { line ->
            Text(
                text = "• $line",
                style = MaterialTheme.typography.bodyMedium,
                color = TextPrimary.copy(alpha = 0.9f)
            )
        }
    }
}

@Composable
fun PauseOverlay(
    isSoundEnabled: Boolean,
    onResume: () -> Unit,
    onRestart: () -> Unit,
    onToggleSound: () -> Unit,
    onMainMenu: () -> Unit
) {
    BackHandler(onBack = onResume)

    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .fillMaxSize()
            .background(ArenaDeepNight.copy(alpha = 0.78f))
            .padding(16.dp)
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier
                .widthIn(max = 360.dp)
                .clip(RoundedCornerShape(20.dp))
                .background(ArenaSurface)
                .border(2.dp, ArcadeGold.copy(alpha = 0.6f), RoundedCornerShape(20.dp))
                .padding(22.dp)
        ) {
            Text(
                text = "PAUSED",
                style = MaterialTheme.typography.displayMedium,
                color = ArcadeGoldBright
            )

            Button(
                onClick = onResume,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("pause_resume_button")
            ) {
                Icon(Icons.Rounded.PlayArrow, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text(stringResource(R.string.btn_resume), style = MaterialTheme.typography.labelLarge)
            }

            OutlinedButton(
                onClick = onRestart,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("pause_restart_button")
            ) {
                Icon(Icons.Rounded.Refresh, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text(stringResource(R.string.btn_restart), style = MaterialTheme.typography.labelLarge)
            }

            OutlinedButton(
                onClick = onToggleSound,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("pause_sound_button")
            ) {
                Icon(
                    imageVector = if (isSoundEnabled) Icons.AutoMirrored.Rounded.VolumeUp else Icons.AutoMirrored.Rounded.VolumeOff,
                    contentDescription = null
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = if (isSoundEnabled) "SOUND: ON" else "SOUND: OFF",
                    style = MaterialTheme.typography.labelLarge
                )
            }

            OutlinedButton(
                onClick = onMainMenu,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("pause_menu_button")
            ) {
                Icon(Icons.Rounded.Home, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text(stringResource(R.string.btn_main_menu), style = MaterialTheme.typography.labelLarge)
            }
        }
    }
}

@Composable
fun WinnerOverlay(
    gameState: GameState,
    onRematch: () -> Unit,
    onMainMenu: () -> Unit
) {
    BackHandler(onBack = onMainMenu)

    val isP1 = gameState.matchWinner == PlayerId.P1
    val winnerColor = if (isP1) P1BlueBright else P2RedBright
    val winnerTitle = if (isP1) "PLAYER 1 WINS!" else "PLAYER 2 WINS!"

    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .fillMaxSize()
            .background(ArenaDeepNight.copy(alpha = 0.80f))
            .padding(16.dp)
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier
                .widthIn(max = 460.dp)
                .clip(RoundedCornerShape(22.dp))
                .background(ArenaSurface)
                .border(2.dp, winnerColor.copy(alpha = 0.85f), RoundedCornerShape(22.dp))
                .padding(24.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.EmojiEvents,
                contentDescription = null,
                tint = ArcadeGoldBright,
                modifier = Modifier.size(44.dp)
            )
            Text(
                text = winnerTitle,
                style = MaterialTheme.typography.displayMedium,
                color = winnerColor,
                textAlign = TextAlign.Center
            )
            Text(
                text = "FINAL SCORE  ${gameState.p1.roundWins}  -  ${gameState.p2.roundWins}",
                style = MaterialTheme.typography.titleLarge,
                color = TextPrimary
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(ArenaSurfaceElevated)
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("P1 BLUE", style = MaterialTheme.typography.labelSmall, color = P1BlueBright)
                    Text(
                        "${gameState.p1.hitsLanded} Hits • ${gameState.p1.blocksLanded} Blocks",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary
                    )
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("P2 RED", style = MaterialTheme.typography.labelSmall, color = P2RedBright)
                    Text(
                        "${gameState.p2.hitsLanded} Hits • ${gameState.p2.blocksLanded} Blocks",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Button(
                    onClick = onRematch,
                    colors = ButtonDefaults.buttonColors(containerColor = winnerColor, contentColor = ArenaDeepNight),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp)
                        .testTag("rematch_button")
                ) {
                    Icon(Icons.Rounded.Refresh, contentDescription = null)
                    Spacer(Modifier.width(6.dp))
                    Text(stringResource(R.string.btn_rematch), style = MaterialTheme.typography.labelLarge)
                }

                OutlinedButton(
                    onClick = onMainMenu,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp)
                        .testTag("winner_menu_button")
                ) {
                    Icon(Icons.Rounded.Home, contentDescription = null)
                    Spacer(Modifier.width(6.dp))
                    Text(stringResource(R.string.btn_main_menu), style = MaterialTheme.typography.labelLarge)
                }
            }
        }
    }
}
