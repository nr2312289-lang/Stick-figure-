package com.example.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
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
import com.example.game.ArenaConfig
import com.example.game.FighterState
import com.example.game.GameState
import com.example.ui.theme.ArcadeGold
import com.example.ui.theme.ArcadeGoldBright
import com.example.ui.theme.ArenaDeepNight
import com.example.ui.theme.ArenaSurface
import com.example.ui.theme.P1Blue
import com.example.ui.theme.P1BlueBright
import com.example.ui.theme.P2Red
import com.example.ui.theme.P2RedBright
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import kotlin.math.ceil

@Composable
fun GameHud(
    gameState: GameState,
    onToggleSound: () -> Unit,
    onTogglePause: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(modifier = modifier.fillMaxSize()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Top + WindowInsetsSides.Horizontal))
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Player 1 Health & Round Wins
            FighterHealthPanel(
                fighter = gameState.p1,
                label = "P1 BLUE",
                barColor = P1Blue,
                brightColor = P1BlueBright,
                alignRightToLeft = false,
                modifier = Modifier.weight(1f)
            )

            // Center Timer, Round Badge & Action Icons
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    IconButton(
                        onClick = onToggleSound,
                        colors = IconButtonDefaults.iconButtonColors(
                            containerColor = ArenaSurface.copy(alpha = 0.85f),
                            contentColor = TextPrimary
                        ),
                        modifier = Modifier
                            .size(48.dp)
                            .border(1.dp, Color.White.copy(alpha = 0.16f), CircleShape)
                            .testTag("hud_sound_button")
                    ) {
                        Icon(
                            imageVector = if (gameState.isSoundEnabled) {
                                Icons.AutoMirrored.Rounded.VolumeUp
                            } else {
                                Icons.AutoMirrored.Rounded.VolumeOff
                            },
                            contentDescription = stringResource(R.string.cd_sound_toggle),
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    // Round & Timer Pill
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(ArenaSurface.copy(alpha = 0.92f))
                            .border(1.5.dp, ArcadeGold.copy(alpha = 0.7f), RoundedCornerShape(12.dp))
                            .padding(horizontal = 14.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = "R${gameState.roundNumber}",
                            style = MaterialTheme.typography.labelSmall,
                            color = ArcadeGoldBright
                        )
                        Text(
                            text = ceil(gameState.roundTimer).toInt().toString().padStart(2, '0'),
                            style = MaterialTheme.typography.headlineMedium.copy(
                                fontFeatureSettings = "tnum"
                            ),
                            color = if (gameState.roundTimer <= 10f) P2RedBright else TextPrimary
                        )
                    }

                    IconButton(
                        onClick = onTogglePause,
                        colors = IconButtonDefaults.iconButtonColors(
                            containerColor = ArenaSurface.copy(alpha = 0.85f),
                            contentColor = TextPrimary
                        ),
                        modifier = Modifier
                            .size(48.dp)
                            .border(1.dp, Color.White.copy(alpha = 0.16f), CircleShape)
                            .testTag("hud_pause_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Pause,
                            contentDescription = stringResource(R.string.cd_pause),
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }

            // Player 2 Health & Round Wins
            FighterHealthPanel(
                fighter = gameState.p2,
                label = "P2 RED",
                barColor = P2Red,
                brightColor = P2RedBright,
                alignRightToLeft = true,
                modifier = Modifier.weight(1f)
            )
        }

        // Center Round Intro / K.O. Banner
        AnimatedVisibility(
            visible = gameState.bannerText.isNotEmpty() && gameState.phase != com.example.game.MatchPhase.MATCH_OVER,
            enter = fadeIn() + scaleIn(initialScale = 0.72f),
            exit = fadeOut() + scaleOut(targetScale = 1.15f),
            modifier = Modifier
                .align(Alignment.Center)
                .padding(bottom = 52.dp)
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .clip(RoundedCornerShape(18.dp))
                    .background(ArenaDeepNight.copy(alpha = 0.78f))
                    .border(2.dp, ArcadeGold.copy(alpha = 0.85f), RoundedCornerShape(18.dp))
                    .padding(horizontal = 32.dp, vertical = 14.dp)
            ) {
                Text(
                    text = gameState.bannerText,
                    style = MaterialTheme.typography.displayLarge.copy(fontSize = 46.sp),
                    color = if (gameState.bannerText == "K.O.!") P2RedBright else ArcadeGoldBright,
                    textAlign = TextAlign.Center
                )
                if (gameState.bannerSubtext.isNotEmpty()) {
                    Text(
                        text = gameState.bannerSubtext,
                        style = MaterialTheme.typography.titleLarge,
                        color = TextPrimary,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
    }
}

@Composable
private fun FighterHealthPanel(
    fighter: FighterState,
    label: String,
    barColor: Color,
    brightColor: Color,
    alignRightToLeft: Boolean,
    modifier: Modifier = Modifier
) {
    val hpFrac = (fighter.hp / ArenaConfig.MAX_HP).coerceIn(0f, 1f)
    val trailFrac = (fighter.trailingHp / ArenaConfig.MAX_HP).coerceIn(hpFrac, 1f)

    Column(
        modifier = modifier.padding(top = 4.dp),
        horizontalAlignment = if (alignRightToLeft) Alignment.End else Alignment.Start
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (!alignRightToLeft) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelLarge,
                    color = brightColor
                )
                RoundWinPips(
                    wins = fighter.roundWins,
                    activeColor = ArcadeGoldBright,
                    reverse = false
                )
            } else {
                RoundWinPips(
                    wins = fighter.roundWins,
                    activeColor = ArcadeGoldBright,
                    reverse = true
                )
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelLarge,
                    color = brightColor
                )
            }
        }

        Spacer(modifier = Modifier.height(4.dp))

        // Health Bar Track
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(20.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(ArenaDeepNight.copy(alpha = 0.85f))
                .border(1.5.dp, Color.White.copy(alpha = 0.28f), RoundedCornerShape(8.dp))
        ) {
            // Trailing damage ghost bar
            Box(
                modifier = Modifier
                    .fillMaxWidth(trailFrac)
                    .fillMaxHeight()
                    .align(if (alignRightToLeft) Alignment.CenterEnd else Alignment.CenterStart)
                    .background(ArcadeGoldBright.copy(alpha = 0.72f))
            )
            // Current HP bar
            Box(
                modifier = Modifier
                    .fillMaxWidth(hpFrac)
                    .fillMaxHeight()
                    .align(if (alignRightToLeft) Alignment.CenterEnd else Alignment.CenterStart)
                    .background(
                        Brush.horizontalGradient(
                            colors = if (alignRightToLeft) {
                                listOf(brightColor, barColor)
                            } else {
                                listOf(barColor, brightColor)
                            }
                        )
                    )
            )
            Text(
                text = "${fighter.hp.toInt()}",
                style = MaterialTheme.typography.labelSmall,
                color = Color.White,
                modifier = Modifier
                    .align(if (alignRightToLeft) Alignment.CenterStart else Alignment.CenterEnd)
                    .padding(horizontal = 8.dp)
            )
        }
    }
}

@Composable
private fun RoundWinPips(
    wins: Int,
    activeColor: Color,
    reverse: Boolean
) {
    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        val indices = if (reverse) listOf(1, 0) else listOf(0, 1)
        for (idx in indices) {
            val won = wins > idx
            Box(
                modifier = Modifier
                    .size(12.dp)
                    .clip(CircleShape)
                    .background(if (won) activeColor else TextSecondary.copy(alpha = 0.25f))
                    .border(
                        width = 1.5.dp,
                        color = if (won) Color.White else TextSecondary.copy(alpha = 0.5f),
                        shape = CircleShape
                    )
            )
        }
    }
}
